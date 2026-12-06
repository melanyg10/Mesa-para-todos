package com.example.demo.infrastructure.adapter.out;

import java.util.List;
import java.time.LocalDateTime;
import com.example.demo.domain.Reserva.Estado;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepository
        extends JpaRepository<ReservaEntity, Long> {

    List<ReservaEntity> findByUsuario_IdOrderByCreadaEnDesc(Long usuarioId);

    List<ReservaEntity> findByOferta_Restaurante_IdOrderByCreadaEnDesc(Long restauranteId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select reserva from ReservaEntity reserva where reserva.estado = :estado and reserva.expiraEn <= :hasta order by reserva.expiraEn")
    List<ReservaEntity> findConfirmadasVencidasForUpdate(
            @Param("estado") Estado estado,
            @Param("hasta") LocalDateTime hasta);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select reserva from ReservaEntity reserva where reserva.id = :id")
    Optional<ReservaEntity> findByIdForUpdate(@Param("id") Long id);
}
