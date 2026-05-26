package com.inkart.studio.repository;

import com.inkart.studio.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    @Query("""
        SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END
        FROM Cita c
        WHERE c.tatuador.id = :tid AND c.fecha = :fecha
          AND c.inicio < :finEx
          AND c.fin > :inicio
        """)
    boolean existeSolape(
            @Param("tid") Long tatuadorId,
            @Param("fecha") LocalDate fecha,
            @Param("inicio") LocalTime inicio,
            @Param("finEx") LocalTime finExclusivo);

    @Query("""
        SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END
        FROM Cita c
        WHERE c.tatuador.id = :tid AND c.fecha = :fecha AND c.id <> :ex
          AND c.inicio < :finEx
          AND c.fin > :inicio
        """)
    boolean existeSolapeExcluyendo(
            @Param("tid") Long tatuadorId,
            @Param("fecha") LocalDate fecha,
            @Param("inicio") LocalTime inicio,
            @Param("finEx") LocalTime finExclusivo,
            @Param("ex") Long excluirCitaId);

    @Query("""
        SELECT c FROM Cita c
        WHERE c.tatuador.id = :tid AND c.fecha = :fecha
          AND c.inicio < :hasta
          AND c.fin > :desde
        ORDER BY c.inicio
        """)
    List<Cita> findEnDiaQueCruzanRango(
            @Param("tid") Long tatuadorId,
            @Param("fecha") LocalDate fecha,
            @Param("desde") LocalTime desde,
            @Param("hasta") LocalTime hasta);

    List<Cita> findAllByOrderByFechaAscInicioAsc();

    boolean existsByServicioId(Long servicioId);
}
