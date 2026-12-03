package com.latamairlines.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// ENTIDAD PERSISTENTE Y MAPEO OBJETO-RELACIONAL (ORM)
@Entity // Reconoce la clase como entidad JPA
@Table(name = "tb_vuelo") // Vincula la entidad con la tabla
public class Vuelo {

    // IDENTIFICADOR AUTOMATICO
    @Id // Define la clave primaria
    @GeneratedValue( // Generacion automatica del ID
        strategy = GenerationType.SEQUENCE,
        generator = "vuelo_generator"
    )
    @SequenceGenerator( // Configuracion de la secuencia
        name = "vuelo_generator",
        sequenceName = "tb_vuelo_seq",
        allocationSize = 1 // Reserva IDs de uno en uno
    )
    @Column(name = "vu_id", nullable = false)
    private Integer id;

    // ATRIBUTOS: MAPEO CON LAS COLUMNAS DE LA TABLA
    // nullable = false: No permite valores nulos

    @Column(name = "vu_codigo", nullable = false)
    private String codigo;

    @Column(name = "vu_origen", nullable = false)
    private String origen;

    @Column(name = "vu_destino", nullable = false)
    private String destino;

    // LocalDateTime: Representa fecha y hora sin zona horaria
    @Column(name = "vu_fechaSalida", nullable = false)
    private LocalDateTime fechaSalida;

    /////// UN VUELO PUEDE TENER VARIAS RESERVAS ///////
    // Relacion de UNO A MUCHOS
    @OneToMany(mappedBy = "vuelo")
    private List<Reserva> reservas = new ArrayList<>();

    // CONSTRUCTOR VACIO: Requerido por JPA
    public Vuelo() {
    }

    // CONSTRUCTOR PARAMETRIZADO: Inicializa los atributos
    public Vuelo(String codigo, String origen,
                 String destino, LocalDateTime fechaSalida) {
        this.codigo = codigo;
        this.origen = origen;
        this.destino = destino;
        this.fechaSalida = fechaSalida;
    }

    // GETTERS: Obtener los valores de los atributos
    public Integer getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getOrigen() {
        return origen;
    }

    public String getDestino() {
        return destino;
    }

    public LocalDateTime getFechaSalida() {
        return fechaSalida;
    }

    public List<Reserva> getReservas() {
        return reservas;
    }

    // SETTERS: Modificar los valores de los atributos
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public void setFechaSalida(LocalDateTime fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public void setReservas(List<Reserva> reservas) {
        this.reservas = reservas;
    }
}