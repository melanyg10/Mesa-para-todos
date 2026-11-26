package com.example.demo.infrastructure.adapter.out;

import com.example.demo.domain.Reserva.Estado;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservas")
public class ReservaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "oferta_id", nullable = false)
    private OfertaEntity oferta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private UsuarioEntity usuario;

    @Column(nullable = false)
    private int cantidad;

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn;

    @Column(name = "expira_en", nullable = false)
    private LocalDateTime expiraEn;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado;

    protected ReservaEntity() {
        // Constructor requerido por JPA
    }

    public ReservaEntity(
            Long id,
            OfertaEntity oferta,
            UsuarioEntity usuario,
            int cantidad,
            LocalDateTime creadaEn,
            LocalDateTime expiraEn,
            Estado estado) {
        this.id = id;
        this.oferta = oferta;
        this.usuario = usuario;
        this.cantidad = cantidad;
        this.creadaEn = creadaEn;
        this.expiraEn = expiraEn;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public OfertaEntity getOferta() {
        return oferta;
    }

    public UsuarioEntity getUsuario() {
        return usuario;
    }

    public int getCantidad() {
        return cantidad;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }

    public LocalDateTime getExpiraEn() {
        return expiraEn;
    }

    public Estado getEstado() {
        return estado;
    }
}