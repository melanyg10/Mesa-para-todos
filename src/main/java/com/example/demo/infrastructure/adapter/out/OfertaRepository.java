package com.example.demo.infrastructure.adapter.out;

import com.example.demo.domain.Oferta.Estado;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfertaRepository extends JpaRepository<OfertaEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select oferta from OfertaEntity oferta where oferta.id = :id")
    Optional<OfertaEntity> findByIdForUpdate(@Param("id") Long id);

    List<OfertaEntity> findByEstadoAndCantidadDisponibleGreaterThanAndVenceEnAfterAndRecogidaHastaAfter(
            Estado estado,
            int cantidadDisponible,
            LocalDateTime venceEn,
            LocalDateTime recogidaHasta);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<OfertaEntity> findByEstadoInAndVenceEnLessThanEqualOrderByVenceEnAsc(
            List<Estado> estados,
            LocalDateTime ahora);

    List<OfertaEntity> findByRestaurante_IdOrderByIdDesc(Long restauranteId);

    boolean existsByProducto_Id(Long productoId);

}
