package com.latamairlines.dao;

import com.latamairlines.entities.Equipaje;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.math.BigDecimal;
import java.util.List;

// DAO (Data Access Object): Gestiona el acceso a los datos
public class EquipajeDAO {

    // FACTORIA ENCARGADA DE CREAR ENTITYMANAGERS
    // LatamAirlinesPU: Unidad de persistencia definida en persistence.xml
    private final EntityManagerFactory emf
            = Persistence.createEntityManagerFactory("LatamAirlinesPU");

    ////////// CONSULTA JPQL 3: EQUIPAJES POR PESO CON PAGINACION //////////
    public List<Equipaje> consultarPorPeso(
            BigDecimal pesoMinimo, int pagina, int tamanoPagina) {

        // VALIDAR PESO MINIMO
        // compareTo(): Compara valores BigDecimal
        if (pesoMinimo == null
                || pesoMinimo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "El peso minimo no puede ser negativo");
        }

        // VALIDAR PARAMETROS DE PAGINACION
        if (pagina < 1 || tamanoPagina < 1) {
            throw new IllegalArgumentException(
                    "La pagina y su tamaño deben ser mayores a cero");
        }

        // EntityManager: Gestiona entidades y operaciones de persistencia
        EntityManager em = emf.createEntityManager();

        try {

            // JPQL: Consulta entidades y atributos
            // JOIN FETCH: Recupera tambien la reserva asociada
            // Evita consultas adicionales al acceder a la reserva
            // WHERE: Filtra los equipajes por peso minimo
            // ORDER BY: Garantiza un orden estable para la paginacion
            // ASC: Orden ascendente

            return em.createQuery(
                    "SELECT e FROM Equipaje e "
                    + "JOIN FETCH e.reserva "
                    + "WHERE e.pesoKg >= :pesoMinimo "
                    + "ORDER BY e.pesoKg ASC, e.id ASC",
                    Equipaje.class
            )
                    // Asignar el valor al parametro de la consulta
                    .setParameter("pesoMinimo", pesoMinimo)

                    // PAGINACION: Posicion inicial de los resultados (OFFSET)
                    .setFirstResult((pagina - 1) * tamanoPagina)

                    // PAGINACION: Cantidad maxima de registros (LIMIT)
                    .setMaxResults(tamanoPagina)

                    // Ejecutar consulta y devolver lista de equipajes
                    .getResultList();

        } finally {

            // Liberar los recursos del EntityManager
            em.close();
        }
    }

    ////////// CERRAR RECURSOS //////////
    // Cerrar la factoria cuando ya no se necesita el DAO
    public void cerrar() {
        if (emf.isOpen()) {
            emf.close();
        }
    }
}