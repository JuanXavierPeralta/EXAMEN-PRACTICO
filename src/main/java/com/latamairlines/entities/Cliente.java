package com.latamairlines.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

// ENTIDAD PERSISTENTE Y MAPEO OBJETO-RELACIONAL (ORM)
@Entity // Reconoce la clase como entidad JPA
@Table(name = "tb_cliente") // Vincula la entidad con la tabla
public class Cliente {

    // IDENTIFICADOR AUTOMATICO
    @Id // Define la clave primaria
    @GeneratedValue( // Generacion automatica del ID
        strategy = GenerationType.SEQUENCE,
        generator = "cliente_generator"
    )
    @SequenceGenerator( // Configuracion de la secuencia
        name = "cliente_generator",
        sequenceName = "tb_cliente_seq",
        allocationSize = 1 // Generacion de uno en uno
    )
    @Column(name = "cl_id", nullable = false)
    private Integer id;

    // ATRIBUTOS: MAPEO CON LAS COLUMNAS DE LA TABLA
    // nullable = false: Campo obligatorio
    // unique = true: No permite valores duplicados

    @Column(name = "cl_nombre", nullable = false)
    private String nombre;

    @Column(name = "cl_identificacion", nullable = false, unique = true)
    private String identificacion;

    @Column(name = "cl_correo", nullable = false)
    private String correo;

    ////// UN CLIENTE PUEDE TENER VARIAS RESERVAS ///////
    // Relacion de UNO A MUCHOS
    @OneToMany(mappedBy = "cliente")
    private List<Reserva> reservas = new ArrayList<>();

    // CONSTRUCTOR VACIO: Requerido por JPA
    public Cliente() {
    }

    // CONSTRUCTOR PARAMETRIZADO: Inicializa los atributos
    public Cliente(String nombre, String identificacion,
                   String correo) {
        this.nombre = nombre;
        this.identificacion = identificacion;
        this.correo = correo;
    }

    // GETTERS: Obtener los valores de los atributos
    public Integer getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public String getCorreo() {
        return correo;
    }

    public List<Reserva> getReservas() {
        return reservas;
    }

    // SETTERS: Modificar los valores de los atributos
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public void setReservas(List<Reserva> reservas) {
        this.reservas = reservas;
    }
}