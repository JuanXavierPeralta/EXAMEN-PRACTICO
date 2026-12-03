package com.latamairlines.dao;

import com.latamairlines.entities.Reserva;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import com.latamairlines.entities.Pago;

// DAO (Data Access Object): Gestiona el acceso a los datos
public class PagoDAO {

    // FACTORIA ENCARGADA DE CREAR ENTITYMANAGERS
    // LatamAirlinesPU: Unidad de persistencia definida en persistence.xml
    private final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("LatamAirlinesPU");

    ////////////// CREATE - CREAR PAGO //////////////
    public void crearPago(Pago pago) {

        // VALIDAR QUE EL OBJETO EXISTA
        if (pago == null) {
            throw new IllegalArgumentException("El pago es obligatorio");
        }

        // EL ID SE GENERA AUTOMATICAMENTE
        if (pago.getId() != null) {
            throw new IllegalArgumentException("El pago ya tiene un ID");
        }

        // VALIDAR ATRIBUTOS OBLIGATORIOS
        validarDatos(
                pago.getMonto(),
                pago.getFechaPago(),
                pago.getMetodoPago()
        );

        // VALIDAR QUE EL PAGO TENGA UNA RESERVA ASOCIADA
        if (pago.getReserva() == null
                || pago.getReserva().getId() == null) {
            throw new IllegalArgumentException(
                    "Seleccione una reserva registrada"
            );
        }

        // EntityManager: Gestiona entidades y operaciones de persistencia
        EntityManager em = emf.createEntityManager();

        try {
            // INICIAR TRANSACCION
            em.getTransaction().begin();

            // Recuperar la reserva como entidad administrada (Managed)
            Reserva reserva = em.find(
                    Reserva.class, pago.getReserva().getId()
            );

            if (reserva == null) {
                throw new IllegalArgumentException("Reserva no encontrada");
            }

            // INTEGRIDAD DE LA RELACION ONETOONE
            // Una reserva solo puede tener un pago
            if (reserva.getPago() != null) {
                throw new IllegalArgumentException(
                        "La reserva ya tiene un pago registrado"
                );
            }

            // VINCULAR AMBOS LADOS DE LA RELACION BIDIRECCIONAL
            // Pago: Lado propietario de la relacion
            // Reserva: Lado inverso de la relacion
            pago.setReserva(reserva);
            reserva.setPago(pago);

            // ESTANDARIZAR EL MONTO A DOS DECIMALES SIN REDONDEAR
            pago.setMonto(
                    pago.getMonto().setScale(2, RoundingMode.UNNECESSARY)
            );

            // Eliminar espacios al inicio y al final
            pago.setMetodoPago(pago.getMetodoPago().trim());

            // Registrar nueva entidad
            em.persist(pago);

            // Confirmar cambios en la base de datos
            em.getTransaction().commit();

            System.out.println("Pago creado correctamente");

        } catch (Exception e) {

            // Revertir cambios no confirmados
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;

        } finally {

            // Liberar recursos del EntityManager
            em.close();
        }
    }

    ////////////// READ - BUSCAR PAGO POR ID //////////////
    public Pago buscarPorId(int id) {

        EntityManager em = emf.createEntityManager();

        try {

            // JPQL: Consulta entidades y atributos
            // JOIN FETCH: Recupera el pago y su reserva asociada
            // WHERE: Filtra por la clave primaria del pago
            List<Pago> resultados = em.createQuery(
                    "SELECT p FROM Pago p "
                    + "JOIN FETCH p.reserva "
                    + "WHERE p.id = :id",
                    Pago.class
            )
                    // Asignar el valor al parametro
                    .setParameter("id", id)

                    // Ejecutar consulta y devolver una lista
                    .getResultList();

            // Devolver null si no existen resultados
            return resultados.isEmpty() ? null : resultados.get(0);

        } finally {
            em.close();
        }
    }

    ////////////// READ - BUSCAR PAGO POR RESERVA //////////////
    public Pago buscarPorReserva(int reservaId) {

        EntityManager em = emf.createEntityManager();

        try {

            // JOIN FETCH: Carga anticipadamente la reserva asociada
            // WHERE: Filtra por el ID de la reserva, no del pago
            List<Pago> resultados = em.createQuery(
                    "SELECT p FROM Pago p "
                    + "JOIN FETCH p.reserva "
                    + "WHERE p.reserva.id = :reservaId",
                    Pago.class
            )
                    .setParameter("reservaId", reservaId)
                    .getResultList();

            // La relacion OneToOne permite como maximo un pago
            return resultados.isEmpty() ? null : resultados.get(0);

        } finally {
            em.close();
        }
    }

    ////////////// READ - LISTAR PAGOS //////////////
    public List<Pago> listarPagos() {

        EntityManager em = emf.createEntityManager();

        try {

            // Recuperar todos los pagos y sus reservas
            // ORDER BY: Ordenar por fecha e ID
            // DESC: Orden descendente, del mas reciente al mas antiguo
            return em.createQuery(
                    "SELECT p FROM Pago p "
                    + "JOIN FETCH p.reserva "
                    + "ORDER BY p.fechaPago DESC, p.id DESC",
                    Pago.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    ////////////// UPDATE - ACTUALIZAR PAGO //////////////
    // Modificar los atributos sin cambiar la reserva asociada
    public void actualizarPago(int id, BigDecimal monto,
                               LocalDateTime fechaPago,
                               String metodoPago) {

        validarDatos(monto, fechaPago, metodoPago);

        EntityManager em = emf.createEntityManager();

        try {
            // INICIAR TRANSACCION
            em.getTransaction().begin();

            // Recuperar entidad administrada por JPA (Managed)
            Pago pago = em.find(Pago.class, id);

            if (pago == null) {
                throw new IllegalArgumentException("Pago no encontrado");
            }

            // DIRTY CHECKING: JPA detecta automaticamente los cambios
            // No es necesario utilizar persist() ni merge()
            pago.setMonto(
                    monto.setScale(2, RoundingMode.UNNECESSARY)
            );
            pago.setFechaPago(fechaPago);
            pago.setMetodoPago(metodoPago.trim());

            // Sincronizar y confirmar los cambios
            em.getTransaction().commit();

            System.out.println("Pago actualizado correctamente");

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

    ////////////// DELETE - ELIMINAR PAGO //////////////
    public void eliminarPago(int id) {

        EntityManager em = emf.createEntityManager();

        try {
            // INICIAR TRANSACCION
            em.getTransaction().begin();

            // Buscar pago por su clave primaria
            Pago pago = em.find(Pago.class, id);

            if (pago == null) {
                throw new IllegalArgumentException("Pago no encontrado");
            }

            // ACTUALIZAR EL LADO INVERSO DE LA RELACION
            // La reserva se conserva, pero queda sin pago
            Reserva reserva = pago.getReserva();
            reserva.setPago(null);

            // Marcar entidad para su eliminacion
            em.remove(pago);

            // Confirmar eliminacion
            em.getTransaction().commit();

            System.out.println("Pago eliminado correctamente");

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

    ////////////// CONSULTA JPQL DE AGREGACION //////////////
    // Calcular el total de los pagos registrados
    public BigDecimal calcularTotalPagos() {

        EntityManager em = emf.createEntityManager();

        try {

            // SUM(): Funcion de agregacion que suma valores
            // getSingleResult(): Devuelve un unico resultado
            BigDecimal total = em.createQuery(
                    "SELECT SUM(p.monto) FROM Pago p",
                    BigDecimal.class
            ).getSingleResult();

            // Si no existen pagos, devolver 0.00 en lugar de null
            return total != null ? total : new BigDecimal("0.00");

        } finally {
            em.close();
        }
    }

    ////////////// VALIDACION DE DATOS //////////////
    private void validarDatos(BigDecimal monto,
                              LocalDateTime fechaPago,
                              String metodoPago) {

        // BigDecimal: Precision decimal para valores monetarios
        // compareTo(): Comparar valores numericos
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "El monto debe ser mayor a cero"
            );
        }

        // VALIDAR LIMITE DE ALMACENAMIENTO
        // precision = 12: Doce digitos en total
        // scale = 2: Dos digitos decimales
        if (monto.compareTo(new BigDecimal("9999999999.99")) > 0) {
            throw new IllegalArgumentException(
                    "El monto supera el máximo permitido"
            );
        }

        // UNNECESSARY: No permite realizar redondeos
        // Genera una excepcion si se pierde precision
        try {
            monto.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    "El monto debe tener como máximo dos decimales"
            );
        }

        // VALIDAR FECHA Y HORA OBLIGATORIAS
        if (fechaPago == null) {
            throw new IllegalArgumentException(
                    "La fecha y hora del pago son obligatorias"
            );
        }

        // VALIDAR METODO DE PAGO OBLIGATORIO
        if (metodoPago == null || metodoPago.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El método de pago es obligatorio"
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