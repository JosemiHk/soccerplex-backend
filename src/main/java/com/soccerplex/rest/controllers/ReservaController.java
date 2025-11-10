package com.soccerplex.rest.controllers;

import com.soccerplex.rest.entities.Cliente;
import com.soccerplex.rest.entities.Reserva;
import com.soccerplex.rest.repositories.ClienteRepository;
import com.soccerplex.rest.repositories.ReservaRepository;
import com.soccerplex.rest.services.ReservaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/reservas")
@CrossOrigin(origins = "*")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;
    @Autowired
    private ClienteRepository clienteRepository;

    // 🔹 Registrar nueva reserva
    @PostMapping("/registrar")
    public ResponseEntity<Reserva> registrarReserva(@RequestBody Reserva reserva) {
        // Buscar cliente por ID
        Optional<Cliente> clienteOpt = clienteRepository.findById(reserva.getCliente().getId());
        if (clienteOpt.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        // Asociar cliente completo a la reserva
        reserva.setCliente(clienteOpt.get());

        // Guardar usando el service (que genera código y estado)
        Reserva nueva = reservaService.registrar(reserva);

        // Retornar la reserva completa
        return ResponseEntity.ok(nueva);
    }



    // 🔹 Listar reservas de un cliente
    @GetMapping("/cliente/{clienteId}")
    public List<Reserva> listarPorCliente(@PathVariable Long clienteId) {
        return reservaService.listarPorCliente(clienteId);
    }

    // 🔹 Buscar reserva por ID
    @GetMapping("/{id}")
    public Optional<Reserva> buscarPorId(@PathVariable Long id) {
        return reservaService.buscarPorId(id);
    }

    // 🔹 Actualizar (por ejemplo, confirmar o cambiar fecha)
    @PutMapping("/actualizar")
    public Reserva actualizar(@RequestBody Reserva reserva) {
        return reservaService.actualizar(reserva);
    }

    // 🔹 Cancelar reserva
    @DeleteMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        reservaService.eliminar(id);
        return "Reserva eliminada correctamente";
    }
 // 🔹 Listar todas las reservas
    @GetMapping
    public List<Reserva> listarTodas() {
        return reservaService.listarTodas();
    }
}
