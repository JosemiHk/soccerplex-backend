package com.soccerplex.rest.repositories;

import com.soccerplex.rest.entities.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByClienteId(Long clienteId);

    List<Reserva> findByFecha(LocalDate fecha);

    // 🔹 Buscar reservas que se solapen en la misma cancha y fecha
    List<Reserva> findByCanchaAndFechaAndHoraInicioLessThanAndHoraFinGreaterThan(
            String cancha, LocalDate fecha, LocalTime horaFin, LocalTime horaInicio
    );
}
