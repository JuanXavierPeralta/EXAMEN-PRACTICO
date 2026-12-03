package com.latamairlines.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// ENTIDAD PERSISTENTE Y MAPEO OBJETO-RELACIONAL (ORM)
@Entity // Reconoce la clase como entidad JPA
@Table(name = "tb_pago") // Vincula la entidad con la tabla
public class Pago {

    // IDENTIFICADOR AUTOMATICO
    @Id // Define la clave primaria
    @GeneratedValue( // Generacion automatica del ID
        strategy = GenerationType.SEQUENCE,
        generator = "pago_generator"
    )
    @SequenceGenerator( // Configuracion de la secuencia
        name = "pago_generator",
        sequenceName = "tb_pago_seq",
        allocationSize = 1 // Reserva IDs de uno en uno
    )
    @Column(name = "pa_id", nullable = false)
    private Integer id;

    // ATRIBUTOS: MAPEO CON LAS COLUMNAS DE LA TABLA
    // nullable = false: No permite valores nulos
    // BigDecimal: Precision en valores monetarios
    @Column(
        name = "pa_monto",
        nullable = false,
        precision = 12, // Cantidad total de digitos
        scale = 2 // Cantidad de digitos decimales
    )
    private BigDecimal monto;

    // LocalDateTime: Almacena fecha y hora
    @Column(name = "pa_fechaPago", nullable = false)
    private LocalDateTime fechaPago;

    @Column(name = "pa_metodoPago", nullable = false)
    private String metodoPago;

    //////// UN PAGO PUEDE PERTENECER A UNA SOLA RESERVA ////////
    // Relacion UNO A UNO
    // optional = false: Relacion obligatoria
    @OneToOne(optional = false)
    @JoinColumn(
        name = "pa_reserva",
        nullable = false, // Clave foranea obligatoria
        unique = true // Impide dos pagos para una misma reserva
    )
    private Reserva reserva;

    // CONSTRUCTOR VACIO: Requerido por JPA
    public Pago() {
    }

    // CONSTRUCTOR PARAMETRIZADO: Inicializa los atributos
    public Pago(BigDecimal monto, LocalDateTime fechaPago,
                String metodoPago, Reserva reserva) {
        this.monto = monto;
        this.fechaPago = fechaPago;
        this.metodoPago = metodoPago;
        this.reserva = reserva;
    }

    // GETTERS: Obtener los valores de los atributos
    public Integer getId() {
        return id;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public Reserva getReserva() {
        return reserva;
    }

    // SETTERS: Modificar los valores de los atributos
    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public void setFechaPago(LocalDateTime fechaPago) {
        this.fechaPago = fechaPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public void setReserva(Reserva reserva) {
        this.reserva = reserva;
    }
}