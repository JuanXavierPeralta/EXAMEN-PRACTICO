package com.latamairlines.dao;

import com.latamairlines.entities.Cliente;
import com.latamairlines.entities.Reserva;
import com.latamairlines.entities.Vuelo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.List;
import java.math.BigDecimal;

// DAO (Data Access Object): Gestiona el acceso a los datos
public class ReservaDAO {

    // FACTORIA ENCARGADA DE CREAR ENTITYMANAGERS
    // LatamAirlinesPU: Unidad de persistencia definida en persistence.xml
    private final EntityManagerFactory emf
            = Persistence.createEntityManagerFactory("LatamAirlinesPU");

    ////////////// CREATE - CREAR RESERVA //////////////
    public void crearReserva(Reserva reserva) {

        // VALIDAR QUE EL OBJETO EXISTA
        if (reserva == null) {
            throw new IllegalArgumentException("La reserva es obligatoria");
        }

        // EL ID SE GENERA AUTOMATICAMENTE
        if (reserva.getId() != null) {
            throw new IllegalArgumentException("La reserva ya tiene un ID");
        }

        // VALIDAR ATRIBUTOS Y RELACIONES OBLIGATORIAS
        validarDatos(
                reserva.getCliente(),
                reserva.getVuelo(),
                reserva.getNumeroPasajeros()
        );

        // EntityManager: Gestiona entidades y operaciones de persistencia
        EntityManager em = emf.createEntityManager();

        try {
            // INICIAR TRANSACCION
            em.getTransaction().begin();

            // BUSCAR CLIENTE Y VUELO EN LA BASE DE DATOS
            // Un EntityManager puede gestionar diferentes entidades
            Cliente cliente = em.find(
                    Cliente.class, reserva.getCliente().getId()
            );

            Vuelo vuelo = em.find(
                    Vuelo.class, reserva.getVuelo().getId()
            );

            // COMPROBAR QUE LAS ENTIDADES RELACIONADAS EXISTAN
            if (cliente == null) {
                throw new IllegalArgumentException("Cliente no encontrado");
            }

            if (vuelo == null) {
                throw new IllegalArgumentException("Vuelo no encontrado");
            }

            // ASOCIAR OBJETOS ADMINISTRADOS POR JPA (Managed)
            // Establecer relaciones ManyToOne
            reserva.setCliente(cliente);
            reserva.setVuelo(vuelo);

            // Registrar nueva entidad
            em.persist(reserva);

            // Confirmar cambios en la base de datos
            em.getTransaction().commit();

            System.out.println("Reserva creada correctamente");

        } catch (Exception e) {

            // Revertir cambios no confirmados
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            // Propagar la excepcion
            throw e;

        } finally {

            // Liberar recursos del EntityManager
            em.close();
        }
    }

    ////////////// READ - BUSCAR RESERVA POR ID //////////////
    public Reserva buscarPorId(int id) {

        EntityManager em = emf.createEntityManager();

        try {

            // JPQL: Consulta entidades y atributos
            // JOIN FETCH: Recupera las entidades relacionadas
            // LEFT JOIN FETCH: Incluye reservas sin pago
            // WHERE: Filtra por la clave primaria

            List<Reserva> resultados = em.createQuery(
                    "SELECT r FROM Reserva r "
                    + "JOIN FETCH r.cliente "
                    + "JOIN FETCH r.vuelo "
                    + "LEFT JOIN FETCH r.pago "
                    + "WHERE r.id = :id",
                    Reserva.class
            )
                    // Asignar valor al parametro
                    .setParameter("id", id)

                    // Ejecutar consulta y devolver una lista
                    .getResultList();

            // Devolver null si no existen resultados
            return resultados.isEmpty() ? null : resultados.get(0);

        } finally {
            em.close();
        }
    }

    ////////////// READ - LISTAR RESERVAS //////////////
    public List<Reserva> listarReservas() {

        EntityManager em = emf.createEntityManager();

        try {

            // Recuperar reservas con cliente, vuelo y pago
            // JOIN FETCH: Carga anticipada de relaciones
            // Reduce consultas adicionales y evita problemas N+1
            // LEFT JOIN FETCH: Conserva reservas sin pago
            // ORDER BY: Ordenar por ID
            // Esta consulta no utiliza paginacion

            return em.createQuery(
                    "SELECT r FROM Reserva r "
                    + "JOIN FETCH r.cliente "
                    + "JOIN FETCH r.vuelo "
                    + "LEFT JOIN FETCH r.pago "
                    + "ORDER BY r.id",
                    Reserva.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    ////////////// UPDATE - ACTUALIZAR RESERVA //////////////
    public void actualizarReserva(int id, Cliente cliente,
            Vuelo vuelo, int pasajeros) {

        // VALIDAR NUEVOS DATOS
        validarDatos(cliente, vuelo, pasajeros);

        EntityManager em = emf.createEntityManager();

        try {
            // INICIAR TRANSACCION
            em.getTransaction().begin();

            // Recuperar entidad administrada por JPA (Managed)
            Reserva reserva = em.find(Reserva.class, id);

            if (reserva == null) {
                throw new IllegalArgumentException("Reserva no encontrada");
            }

            // RECUPERAR ENTIDADES RELACIONADAS
            Cliente clienteRegistrado = em.find(
                    Cliente.class, cliente.getId()
            );

            Vuelo vueloRegistrado = em.find(
                    Vuelo.class, vuelo.getId()
            );

            // VALIDAR EXISTENCIA DE CLIENTE Y VUELO
            if (clienteRegistrado == null) {
                throw new IllegalArgumentException("Cliente no encontrado");
            }

            if (vueloRegistrado == null) {
                throw new IllegalArgumentException("Vuelo no encontrado");
            }

            // DIRTY CHECKING: JPA detecta automaticamente los cambios
            // No es necesario utilizar persist() ni merge()
            reserva.setCliente(clienteRegistrado);
            reserva.setVuelo(vueloRegistrado);
            reserva.setNumeroPasajeros(pasajeros);

            // Sincronizar y confirmar los cambios
            em.getTransaction().commit();

            System.out.println("Reserva actualizada correctamente");

        } catch (Exception e) {

            // Revertir cambios no confirmados
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;

        } finally {
            em.close();
        }
    }

    ////////////// DELETE - ELIMINAR RESERVA //////////////
    public void eliminarReserva(int id) {

        EntityManager em = emf.createEntityManager();

        try {
            // INICIAR TRANSACCION
            em.getTransaction().begin();

            // Buscar reserva por clave primaria
            Reserva reserva = em.find(Reserva.class, id);

            if (reserva == null) {
                throw new IllegalArgumentException("Reserva no encontrada");
            }

            // INTEGRIDAD REFERENCIAL
            // Evitar eliminar una reserva con pago registrado
            if (reserva.getPago() != null) {
                throw new IllegalArgumentException(
                        "No se puede eliminar una reserva con pago registrado"
                );
            }

            // Marcar entidad para su eliminacion
            em.remove(reserva);

            // Confirmar eliminacion
            em.getTransaction().commit();

            System.out.println("Reserva eliminada correctamente");

        } catch (Exception e) {

            // Revertir cambios no confirmados
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;

        } finally {
            em.close();
        }
    }

    ////////////// VALIDACION DE DATOS //////////////
    private void validarDatos(Cliente cliente, Vuelo vuelo,
            Integer pasajeros) {

        // VALIDAR CLIENTE ASOCIADO
        if (cliente == null || cliente.getId() == null) {
            throw new IllegalArgumentException(
                    "Seleccione un cliente registrado"
            );
        }

        // VALIDAR VUELO ASOCIADO
        if (vuelo == null || vuelo.getId() == null) {
            throw new IllegalArgumentException(
                    "Seleccione un vuelo registrado"
            );
        }

        // VALIDAR NUMERO DE PASAJEROS
        if (pasajeros == null || pasajeros <= 0) {
            throw new IllegalArgumentException(
                    "El número de pasajeros debe ser mayor a cero"
            );
        }
    }

    ////////// CONSULTA JPQL 1: RESERVAS POR DESTINO CON PAGINACION //////////
    public List<Reserva> consultarPorDestino(
            String destino, int pagina, int tamanoPagina) {

        // VALIDAR FILTRO DE BUSQUEDA
        if (destino == null || destino.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Ingrese un destino");
        }

        // VALIDAR PARAMETROS DE PAGINACION
        if (pagina < 1 || tamanoPagina < 1) {
            throw new IllegalArgumentException(
                    "La pagina y su tamaño deben ser mayores a cero");
        }

        EntityManager em = emf.createEntityManager();

        try {

            // JPQL: Consulta entidades y atributos
            // JOIN FETCH: Recupera cliente y vuelo asociados
            // LOWER: Convierte el texto a minusculas
            // LIKE: Permite buscar coincidencias parciales
            // ORDER BY: Mantiene un orden estable para la paginacion
            // ASC: Orden ascendente

            return em.createQuery(
                    "SELECT r FROM Reserva r "
                    + "JOIN FETCH r.cliente "
                    + "JOIN FETCH r.vuelo "
                    + "WHERE LOWER(r.vuelo.destino) LIKE :destino "
                    + "ORDER BY r.id ASC",
                    Reserva.class
            )
                    // Asignar filtro sin distinguir mayusculas y minusculas
                    // %: Permite coincidencias antes y despues del texto
                    .setParameter(
                            "destino",
                            "%" + destino.trim().toLowerCase(
                                    java.util.Locale.ROOT) + "%"
                    )

                    // PAGINACION: Posicion inicial (OFFSET)
                    .setFirstResult((pagina - 1) * tamanoPagina)

                    // PAGINACION: Cantidad maxima de registros (LIMIT)
                    .setMaxResults(tamanoPagina)

                    // Ejecutar consulta y devolver lista de reservas
                    .getResultList();

        } finally {
            em.close();
        }
    }

    ////////// CONSULTA JPQL 2: RESERVAS POR MONTO PAGADO CON PAGINACION //////////
    public List<Reserva> consultarPorMontoPagado(
            BigDecimal montoMinimo, int pagina, int tamanoPagina) {

        // VALIDAR MONTO MINIMO
        // compareTo(): Comparar valores BigDecimal
        if (montoMinimo == null
                || montoMinimo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "El monto minimo no puede ser negativo");
        }

        // VALIDAR PARAMETROS DE PAGINACION
        if (pagina < 1 || tamanoPagina < 1) {
            throw new IllegalArgumentException(
                    "La pagina y su tamaño deben ser mayores a cero");
        }

        EntityManager em = emf.createEntityManager();

        try {

            // JOIN FETCH: Recupera cliente, vuelo y pago asociados
            // JOIN FETCH r.pago: Excluye reservas sin pago
            // WHERE: Filtra por monto mayor o igual al minimo
            // ORDER BY: Mantiene un orden estable para la paginacion

            return em.createQuery(
                    "SELECT r FROM Reserva r "
                    + "JOIN FETCH r.cliente "
                    + "JOIN FETCH r.vuelo "
                    + "JOIN FETCH r.pago "
                    + "WHERE r.pago.monto >= :montoMinimo "
                    + "ORDER BY r.id ASC",
                    Reserva.class
            )
                    // Asignar valor al parametro
                    .setParameter("montoMinimo", montoMinimo)

                    // PAGINACION: Posicion inicial (OFFSET)
                    .setFirstResult((pagina - 1) * tamanoPagina)

                    // PAGINACION: Cantidad maxima de registros (LIMIT)
                    .setMaxResults(tamanoPagina)

                    // Ejecutar consulta y devolver lista de reservas
                    .getResultList();

        } finally {
            em.close();
        }
    }

    ////////////// CERRAR RECURSOS //////////////
    // Cerrar la factoria cuando ya no se necesita el DAO
    public void cerrar() {
        if (emf.isOpen()) {
            emf.close();
        }
    }
}