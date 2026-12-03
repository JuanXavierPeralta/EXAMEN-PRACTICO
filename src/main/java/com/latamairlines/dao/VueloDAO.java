package com.latamairlines.dao;

import com.latamairlines.entities.Vuelo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.time.LocalDateTime;
import java.util.List;

// DAO (Data Access Object): Gestiona el acceso a los datos
public class VueloDAO {

    // FACTORIA ENCARGADA DE CREAR ENTITYMANAGERS
    // LatamAirlinesPU: Unidad de persistencia definida en persistence.xml
    private final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("LatamAirlinesPU");

    ////////////// CREATE - CREAR VUELO //////////////
    public void crearVuelo(Vuelo vuelo) {

        // VALIDAR QUE EL OBJETO EXISTA
        if (vuelo == null) {
            throw new IllegalArgumentException("El vuelo es obligatorio");
        }

        // EL ID SE GENERA AUTOMATICAMENTE
        if (vuelo.getId() != null) {
            throw new IllegalArgumentException("El vuelo ya tiene un ID");
        }

        // VALIDAR ATRIBUTOS OBLIGATORIOS
        validarDatos(
                vuelo.getCodigo(),
                vuelo.getOrigen(),
                vuelo.getDestino(),
                vuelo.getFechaSalida()
        );

        // EntityManager: Gestiona entidades y operaciones de persistencia
        EntityManager em = emf.createEntityManager();

        try {
            // INICIAR TRANSACCION
            em.getTransaction().begin();

            // Eliminar espacios al inicio y al final
            vuelo.setCodigo(vuelo.getCodigo().trim());
            vuelo.setOrigen(vuelo.getOrigen().trim());
            vuelo.setDestino(vuelo.getDestino().trim());

            // Registrar nueva entidad
            em.persist(vuelo);

            // Confirmar cambios en la base de datos
            em.getTransaction().commit();

            System.out.println("Vuelo creado correctamente");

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

    ////////////// READ - BUSCAR VUELO POR ID //////////////
    public Vuelo buscarPorId(int id) {

        EntityManager em = emf.createEntityManager();

        try {

            // find(): Busca una entidad por su clave primaria
            // Devuelve null si el registro no existe
            return em.find(Vuelo.class, id);

        } finally {
            em.close();
        }
    }

    ////////////// READ - LISTAR VUELOS //////////////
    public List<Vuelo> listarVuelos() {

        EntityManager em = emf.createEntityManager();

        try {

            // JPQL: Consulta entidades y atributos
            // Recuperar todos los vuelos registrados
            // ORDER BY: Ordenar por fecha de salida y luego por ID
            // Orden ascendente por defecto
            return em.createQuery(
                    "SELECT v FROM Vuelo v "
                    + "ORDER BY v.fechaSalida, v.id",
                    Vuelo.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    ////////////// READ - BUSCAR VUELOS POR DESTINO //////////////
    public List<Vuelo> buscarPorDestino(String destino) {

        // VALIDAR FILTRO DE BUSQUEDA
        if (destino == null || destino.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese un destino");
        }

        EntityManager em = emf.createEntityManager();

        try {

            // JPQL: Consulta parametrizada
            // WHERE: Filtra los vuelos por destino
            // LOWER(): Convierte el texto a minusculas
            // = : Busca coincidencias exactas
            // ORDER BY: Ordenar por fecha de salida e ID
            return em.createQuery(
                    "SELECT v FROM Vuelo v "
                    + "WHERE LOWER(v.destino) = LOWER(:destino) "
                    + "ORDER BY v.fechaSalida, v.id",
                    Vuelo.class
            )
                    // Asignar valor al parametro
                    .setParameter("destino", destino.trim())

                    // Ejecutar consulta y devolver una lista
                    .getResultList();

        } finally {
            em.close();
        }
    }

    ////////////// UPDATE - ACTUALIZAR VUELO //////////////
    public void actualizarVuelo(int id, String codigo,
                               String origen, String destino,
                               LocalDateTime fechaSalida) {

        // VALIDAR NUEVOS DATOS
        validarDatos(codigo, origen, destino, fechaSalida);

        EntityManager em = emf.createEntityManager();

        try {
            // INICIAR TRANSACCION
            em.getTransaction().begin();

            // Recuperar entidad administrada por JPA (Managed)
            Vuelo vuelo = em.find(Vuelo.class, id);

            if (vuelo == null) {
                throw new IllegalArgumentException("Vuelo no encontrado");
            }

            // DIRTY CHECKING: JPA detecta automaticamente los cambios
            // No es necesario utilizar persist() ni merge()
            vuelo.setCodigo(codigo.trim());
            vuelo.setOrigen(origen.trim());
            vuelo.setDestino(destino.trim());
            vuelo.setFechaSalida(fechaSalida);

            // Sincronizar y confirmar los cambios
            em.getTransaction().commit();

            System.out.println("Vuelo actualizado correctamente");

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

    ////////////// DELETE - ELIMINAR VUELO //////////////
    public void eliminarVuelo(int id) {

        EntityManager em = emf.createEntityManager();

        try {
            // INICIAR TRANSACCION
            em.getTransaction().begin();

            // Buscar vuelo por clave primaria
            Vuelo vuelo = em.find(Vuelo.class, id);

            if (vuelo == null) {
                throw new IllegalArgumentException("Vuelo no encontrado");
            }

            // INTEGRIDAD REFERENCIAL
            // Evitar eliminar vuelos con reservas asociadas
            // COUNT(): Funcion de agregacion que cuenta registros
            Long cantidadReservas = em.createQuery(
                    "SELECT COUNT(r) FROM Reserva r "
                    + "WHERE r.vuelo.id = :vueloId",
                    Long.class
            )
                    // Asignar el ID del vuelo al parametro
                    .setParameter("vueloId", id)

                    // getSingleResult(): Devuelve un unico resultado
                    .getSingleResult();

            // Bloquear eliminacion si existen reservas relacionadas
            if (cantidadReservas > 0) {
                throw new IllegalArgumentException(
                        "No se puede eliminar un vuelo con reservas registradas"
                );
            }

            // Marcar entidad para su eliminacion
            em.remove(vuelo);

            // Confirmar eliminacion
            em.getTransaction().commit();

            System.out.println("Vuelo eliminado correctamente");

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
    private void validarDatos(String codigo, String origen,
                              String destino, LocalDateTime fechaSalida) {

        // VALIDAR CODIGO OBLIGATORIO
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El código del vuelo es obligatorio"
            );
        }

        // VALIDAR ORIGEN OBLIGATORIO
        if (origen == null || origen.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El origen del vuelo es obligatorio"
            );
        }

        // VALIDAR DESTINO OBLIGATORIO
        if (destino == null || destino.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El destino del vuelo es obligatorio"
            );
        }

        // VALIDAR QUE ORIGEN Y DESTINO SEAN DIFERENTES
        // equalsIgnoreCase(): Compara textos sin distinguir mayusculas
        if (origen.trim().equalsIgnoreCase(destino.trim())) {
            throw new IllegalArgumentException(
                    "El origen y el destino deben ser diferentes"
            );
        }

        // VALIDAR FECHA Y HORA OBLIGATORIAS
        if (fechaSalida == null) {
            throw new IllegalArgumentException(
                    "La fecha y hora de salida son obligatorias"
            );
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