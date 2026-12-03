package com.latamairlines.dao;

import com.latamairlines.entities.Cliente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.List;

// DAO (Data Access Object): Gestiona el acceso a los datos
public class ClienteDAO {

    // FACTORIA ENCARGADA DE CREAR ENTITYMANAGERS
    // LatamAirlinesPU: Unidad de persistencia definida en persistence.xml
    private final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("LatamAirlinesPU");

    ////////////// CREATE - CREAR CLIENTE //////////////
    public void crearCliente(Cliente cliente) {

        // VALIDAR QUE EL OBJETO EXISTA
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }

        // EL ID DE UNA NUEVA ENTIDAD SE GENERA AUTOMATICAMENTE
        if (cliente.getId() != null) {
            throw new IllegalArgumentException("El cliente ya tiene un ID");
        }

        // VALIDAR ATRIBUTOS OBLIGATORIOS
        validarDatos(
                cliente.getNombre(),
                cliente.getIdentificacion(),
                cliente.getCorreo()
        );

        // EntityManager: Gestiona entidades y operaciones de persistencia
        EntityManager em = emf.createEntityManager();

        try {
            // INICIAR TRANSACCION
            em.getTransaction().begin();

            // trim(): Elimina espacios al inicio y al final
            cliente.setNombre(cliente.getNombre().trim());
            cliente.setIdentificacion(cliente.getIdentificacion().trim());
            cliente.setCorreo(cliente.getCorreo().trim());

            // persist(): Registra una nueva entidad
            em.persist(cliente);

            // commit(): Confirma los cambios en la base de datos
            em.getTransaction().commit();

            System.out.println("Cliente creado correctamente");

        } catch (Exception e) {

            // rollback(): Revierte los cambios no confirmados
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            // Propagar el error al metodo que realizo la llamada
            throw e;

        } finally {

            // Liberar recursos independientemente del resultado
            em.close();
        }
    }

    ////////////// READ - BUSCAR CLIENTE POR ID //////////////
    public Cliente buscarPorId(int id) {

        EntityManager em = emf.createEntityManager();

        try {
            // find(): Busca una entidad por su clave primaria
            // Devuelve null si el registro no existe
            return em.find(Cliente.class, id);

        } finally {
            em.close();
        }
    }

    ////////////// READ - BUSCAR CLIENTE POR IDENTIFICACION //////////////
    public Cliente buscarPorIdentificacion(String identificacion) {

        // VALIDAR FILTRO DE BUSQUEDA
        if (identificacion == null || identificacion.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Ingrese la identificación del cliente"
            );
        }

        EntityManager em = emf.createEntityManager();

        try {

            // JPQL: Consulta entidades y atributos, no tablas y columnas
            // WHERE: Establece una condicion de busqueda
            // :identificacion: Parametro de la consulta
            List<Cliente> resultados = em.createQuery(
                    "SELECT c FROM Cliente c "
                    + "WHERE c.identificacion = :identificacion",
                    Cliente.class
            )
                    // Asignar el valor al parametro
                    .setParameter("identificacion", identificacion.trim())

                    // Ejecutar consulta y devolver una lista
                    .getResultList();

            // Devolver null si no existen resultados
            // Caso contrario, devolver el primer cliente encontrado
            return resultados.isEmpty() ? null : resultados.get(0);

        } finally {
            em.close();
        }
    }

    ////////////// READ - LISTAR CLIENTES //////////////
    public List<Cliente> listarClientes() {

        EntityManager em = emf.createEntityManager();

        try {

            // Consulta JPQL sin filtro: Recupera todos los clientes
            // ORDER BY: Ordena los resultados por nombre e ID
            return em.createQuery(
                    "SELECT c FROM Cliente c ORDER BY c.nombre, c.id",
                    Cliente.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    ////////////// UPDATE - ACTUALIZAR CLIENTE //////////////
    public void actualizarCliente(int id, String nombre,
                                  String identificacion, String correo) {

        validarDatos(nombre, identificacion, correo);

        EntityManager em = emf.createEntityManager();

        try {
            // INICIAR TRANSACCION
            em.getTransaction().begin();

            // Recuperar una entidad administrada por JPA (Managed)
            Cliente cliente = em.find(Cliente.class, id);

            if (cliente == null) {
                throw new IllegalArgumentException("Cliente no encontrado");
            }

            // DIRTY CHECKING: JPA detecta automaticamente los cambios
            // No es necesario utilizar persist() ni merge()
            cliente.setNombre(nombre.trim());
            cliente.setIdentificacion(identificacion.trim());
            cliente.setCorreo(correo.trim());

            // Sincronizar y confirmar los cambios
            em.getTransaction().commit();

            System.out.println("Cliente actualizado correctamente");

        } catch (Exception e) {

            // Revertir la transaccion si ocurre un error
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;

        } finally {
            em.close();
        }
    }

    ////////////// DELETE - ELIMINAR CLIENTE //////////////
    public void eliminarCliente(int id) {

        EntityManager em = emf.createEntityManager();

        try {
            // INICIAR TRANSACCION
            em.getTransaction().begin();

            // Buscar cliente por clave primaria
            Cliente cliente = em.find(Cliente.class, id);

            if (cliente == null) {
                throw new IllegalArgumentException("Cliente no encontrado");
            }

            // INTEGRIDAD REFERENCIAL
            // Evitar eliminar clientes con reservas asociadas
            // COUNT(): Funcion de agregacion que cuenta registros
            Long cantidadReservas = em.createQuery(
                    "SELECT COUNT(r) FROM Reserva r "
                    + "WHERE r.cliente.id = :clienteId",
                    Long.class
            )
                    .setParameter("clienteId", id)

                    // getSingleResult(): Devuelve un unico resultado
                    .getSingleResult();

            // Bloquear eliminacion si existen reservas relacionadas
            if (cantidadReservas > 0) {
                throw new IllegalArgumentException(
                        "No se puede eliminar un cliente con reservas registradas"
                );
            }

            // remove(): Marca la entidad para su eliminacion
            em.remove(cliente);

            // Confirmar eliminacion
            em.getTransaction().commit();

            System.out.println("Cliente eliminado correctamente");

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
    // Comprueba que los atributos obligatorios no sean nulos ni vacios
    private void validarDatos(String nombre, String identificacion,
                              String correo) {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre del cliente es obligatorio"
            );
        }

        if (identificacion == null || identificacion.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La identificación del cliente es obligatoria"
            );
        }

        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El correo del cliente es obligatorio"
            );
        }
    }

    ////////////// CERRAR RECURSOS //////////////
    public void cerrar() {
        if (emf.isOpen()) {
            emf.close();
        }
    }
}