package com.latamairlines.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.math.BigDecimal;

// ENTIDAD PERSISTENTE Y MAPEO OBJETO-RELACIONAL (ORM)
@Entity // Reconoce la clase como entidad JPAF
@Table(name = "tb_equipaje") // Vincula la entidad con la tabla
public class Equipaje {

    // IDENTIFICADOR AUTOMATICO
    @Id // Define la clave primaria
    @GeneratedValue( // Generacion automatica del ID
        strategy = GenerationType.SEQUENCE,
        generator = "equipaje_generator"
    )
    @SequenceGenerator( // Configuracion de la secuencia
        name = "equipaje_generator",
        sequenceName = "tb_equipaje_seq",
        allocationSize = 1 // Reserva IDs de uno en uno
    )
    @Column(name = "eq_id", nullable = false)
    private Integer id;

    // ATRIBUTOS: MAPEO CON LAS COLUMNAS DE LA TABLA
    // nullable = false: No permite valores nulos

    @Column(name = "eq_tipo", nullable = false)
    private String tipo;

    // BigDecimal: Precision en valores decimales
    @Column(name = "eq_pesoKg",
            nullable = false,
            precision = 6, // Cantidad total de digitos
            scale = 2) // Cantidad de digitos decimales
    private BigDecimal pesoKg;

    /////// MUCHOS EQUIPAJES PUEDEN PERTENECER A UNA SOLA RESERVA ///////
    // Relacion MUCHOS A UNO
    // optional = false: Relacion obligatoria
    @ManyToOne(optional = false)
    @JoinColumn(name = "eq_reserva", nullable = false)
    private Reserva reserva;

    // CONSTRUCTOR VACIO: Requerido por JPA
    public Equipaje() {
    }

    // CONSTRUCTOR PARAMETRIZADO: Inicializa los atributos
    public Equipaje(String tipo, BigDecimal pesoKg,
                    Reserva reserva) {
        this.tipo = tipo;
        this.pesoKg = pesoKg;
        this.reserva = reserva;
    }

    // GETTERS: Obtener los valores de los atributos
    public Integer getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public BigDecimal getPesoKg() {
        return pesoKg;
    }

    public Reserva getReserva() {
        return reserva;
    }

    // SETTERS: Modificar los valores de los atributos
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setPesoKg(BigDecimal pesoKg) {
        this.pesoKg = pesoKg;
    }

    public void setReserva(Reserva reserva) {
        this.reserva = reserva;
    }
}