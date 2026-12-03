package com.latamairlines.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;

// ENTIDAD PRINCIPAL Y MAPEO OBJETO-RELACIONAL (ORM)
@Entity // Reconoce la clase como entidad JPA
@Table(name = "tb_reserva") // Vincula la entidad con la tabla
public class Reserva {

    // IDENTIFICADOR AUTOMATICO
    @Id // Define la clave primaria
    @GeneratedValue( // Generacion automatica del ID
            strategy = GenerationType.SEQUENCE,
            generator = "reserva_generator"
    )
    @SequenceGenerator( // Configuracion de la secuencia
            name = "reserva_generator",
            sequenceName = "tb_reserva_seq",
            allocationSize = 1 // Reserva IDs de uno en uno
    )
    @Column(name = "pr_id", nullable = false)
    private Integer id;

    // ATRIBUTOS: MAPEO CON LAS COLUMNAS DE LA TABLA
    // nullable = false: No permite valores nulos
    @Column(name = "pr_numeroPasajeros", nullable = false)
    private Integer numeroPasajeros;

    ////// MUCHAS RESERVAS PUEDEN PERTENECER A UN CLIENTE //////
    // Relacion MUCHOS A UNO
    // optional = false: Relacion obligatoria
    @ManyToOne(optional = false)
    @JoinColumn(name = "pr_cliente", nullable = false)
    private Cliente cliente;

    ////// MUCHAS RESERVAS PUEDEN CORRESPONDER A UN VUELO //////
    // Relacion de MUCHOS A UNO
    @ManyToOne(optional = false)
    @JoinColumn(name = "pr_vuelo", nullable = false)
    private Vuelo vuelo;

    ////// UNA RESERVA PUEDE TENER UN PAGO //////
    // Relacion de UNO A UNO
    @OneToOne(mappedBy = "reserva")
    private Pago pago;

    ////// UNA RESERVA PUEDE TENER VARIOS EQUIPAJES //////
    // Relacion UNO A MUCHOS
    @OneToMany(mappedBy = "reserva")
    private List<Equipaje> equipajes = new ArrayList<>();

    // CONSTRUCTOR VACIO: Requerido por JPA
    public Reserva() {
    }

    // CONSTRUCTOR PARAMETRIZADO: Inicializa los atributos
    public Reserva(Cliente cliente, Vuelo vuelo,
            Integer numeroPasajeros) {
        this.cliente = cliente;
        this.vuelo = vuelo;
        this.numeroPasajeros = numeroPasajeros;
    }

    // GETTERS: Obtener los valores de los atributos
    public Integer getId() {
        return id;
    }

    public Integer getNumeroPasajeros() {
        return numeroPasajeros;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Vuelo getVuelo() {
        return vuelo;
    }

    public Pago getPago() {
        return pago;
    }

    // SETTERS: Modificar los valores de los atributos
    public void setNumeroPasajeros(Integer numeroPasajeros) {
        this.numeroPasajeros = numeroPasajeros;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public void setVuelo(Vuelo vuelo) {
        this.vuelo = vuelo;
    }

    public void setPago(Pago pago) {
        this.pago = pago;
    }

    public List<Equipaje> getEquipajes() {
        return equipajes;
    }

    public void setEquipajes(List<Equipaje> equipajes) {
        this.equipajes = equipajes;
    }
}