package com.example.demo.infrastructure.adapter.out;

import com.example.demo.domain.Oferta.Estado;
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
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ofertas")
public class OfertaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurante_id", nullable = false)
    private RestauranteEntity restaurante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private ProductoEntity producto;

    @Column(name = "cantidad_inicial", nullable = false)
    private int cantidadInicial;

    @Column(name = "cantidad_disponible", nullable = false)
    private int cantidadDisponible;

    @Column(nullable = false, length = 30)
    private String unidad;

    @Column(name = "precio_unitario", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "vence_en", nullable = false)
    private LocalDateTime venceEn;

    @Column(name = "recogida_desde", nullable = false)
    private LocalDateTime recogidaDesde;

    @Column(name = "recogida_hasta", nullable = false)
    private LocalDateTime recogidaHasta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado;

    protected OfertaEntity() {
        // Constructor requerido por JPA
    }

    public OfertaEntity(
            Long id,
            RestauranteEntity restaurante,
            ProductoEntity producto,
            int cantidadInicial,
            int cantidadDisponible,
            String unidad,
            BigDecimal precioUnitario,
            LocalDateTime venceEn,
            LocalDateTime recogidaDesde,
            LocalDateTime recogidaHasta,
            Estado estado) {
        this.id = id;
        this.restaurante = restaurante;
        this.producto = producto;
        this.cantidadInicial = cantidadInicial;
        this.cantidadDisponible = cantidadDisponible;
        this.unidad = unidad;
        this.precioUnitario = precioUnitario;
        this.venceEn = venceEn;
        this.recogidaDesde = recogidaDesde;
        this.recogidaHasta = recogidaHasta;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public RestauranteEntity getRestaurante() {
        return restaurante;
    }

    public ProductoEntity getProducto() {
        return producto;
    }

    public int getCantidadInicial() {
        return cantidadInicial;
    }

    public int getCantidadDisponible() {
        return cantidadDisponible;
    }

    public String getUnidad() {
        return unidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public LocalDateTime getVenceEn() {
        return venceEn;
    }

    public LocalDateTime getRecogidaDesde() {
        return recogidaDesde;
    }

    public LocalDateTime getRecogidaHasta() {
        return recogidaHasta;
    }

    public Estado getEstado() {
        return estado;
    }
}