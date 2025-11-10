package com.soccerplex.rest.services;

import com.soccerplex.rest.entities.Reserva;
import com.soccerplex.rest.repositories.ReservaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Service
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    public Reserva registrar(Reserva reserva) {
        // Validar disponibilidad de la cancha en esa fecha y hora
        List<Reserva> ocupadas = reservaRepository.findByFecha(reserva.getFecha());
        boolean overlap = ocupadas.stream().anyMatch(r ->
            r.getCancha().equals(reserva.getCancha()) &&
            !(reserva.getHoraFin().isBefore(r.getHoraInicio()) ||
              reserva.getHoraInicio().isAfter(r.getHoraFin()))
        );
        if (overlap) {
            throw new RuntimeException("La cancha ya está ocupada en ese horario");
        }

        // Generar código único
        reserva.setCodigo(UUID.randomUUID().toString().substring(0, 8).toUpperCase());


        // Estado inicial
        reserva.setEstado("PENDIENTE");

        return reservaRepository.save(reserva);
    }

    // 🔹 Listar reservas de un cliente
    public List<Reserva> listarPorCliente(Long clienteId) {
        return reservaRepository.findByClienteId(clienteId);
    }

    // 🔹 Buscar reserva por ID
    public Optional<Reserva> buscarPorId(Long id) {
        return reservaRepository.findById(id);
    }

    // 🔹 Actualizar reserva con validación
    public Reserva actualizar(Reserva reserva) {
        Reserva existente = reservaRepository.findById(reserva.getId())
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        // Solo validar si cambió cancha, fecha u horario
        if (!existente.getCancha().equals(reserva.getCancha()) ||
            !existente.getFecha().equals(reserva.getFecha()) ||
            !existente.getHoraInicio().equals(reserva.getHoraInicio()) ||
            !existente.getHoraFin().equals(reserva.getHoraFin())) {

            List<Reserva> ocupadas = reservaRepository.findByCanchaAndFechaAndHoraInicioLessThanAndHoraFinGreaterThan(
                    reserva.getCancha(),
                    reserva.getFecha(),
                    reserva.getHoraFin(),
                    reserva.getHoraInicio()
            );

            // Excluir la misma reserva de la búsqueda
            ocupadas.removeIf(r -> r.getId().equals(reserva.getId()));

            if (!ocupadas.isEmpty()) {
                throw new RuntimeException("La cancha ya está ocupada en ese horario");
            }
        }

        // Actualizar campos
        existente.setCancha(reserva.getCancha());
        existente.setFecha(reserva.getFecha());
        existente.setHoraInicio(reserva.getHoraInicio());
        existente.setHoraFin(reserva.getHoraFin());
        existente.setPrecio(reserva.getPrecio());
        existente.setEstado(reserva.getEstado());

        return reservaRepository.save(existente);
    }

    // 🔹 Eliminar reserva
    public void eliminar(Long id) {
        reservaRepository.deleteById(id);
    }
    public List<Reserva> listarTodas() {
        return reservaRepository.findAll();
    }
}
