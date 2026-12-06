package com.example.demo.infrastructure.adapter.out;

import com.example.demo.domain.Oferta.Estado;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfertaRepository extends JpaRepository<OfertaEntity, Long> {

    List<OfertaEntity> findByEstadoAndCantidadDisponibleGreaterThanAndVenceEnAfterAndRecogidaHastaAfter(
            Estado estado,
            int cantidadDisponible,
            LocalDateTime venceEn,
            LocalDateTime recogidaHasta);

    List<OfertaEntity> findByEstadoInAndVenceEnLessThanEqualOrderByVenceEnAsc(
            List<Estado> estados,
            LocalDateTime ahora);

    List<OfertaEntity> findByRestaurante_IdOrderByIdDesc(Long restauranteId);

    boolean existsByProducto_Id(Long productoId);

}
