package com.soccerplex.rest.controllers;

import com.soccerplex.rest.entities.Cliente;
import com.soccerplex.rest.services.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;
    
    // 🔹 Registrar nuevo cliente
    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody Cliente cliente) {
        try {
            return ResponseEntity.ok(clienteService.registrar(cliente));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // 🔹 Buscar cliente por correo
    @GetMapping("/buscar/{correo}")
    public Optional<Cliente> buscarPorCorreo(@PathVariable String correo) {
        return clienteService.buscarPorCorreo(correo);
    }

    // 🔹 Iniciar sesión con validación de estado y contraseña encriptada
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Cliente cliente) {
        Optional<Cliente> encontrado = clienteService.login(cliente.getCorreo(), cliente.getPassword());

        if (encontrado.isPresent()) {
            return ResponseEntity.ok(encontrado.get());
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Credenciales incorrectas o usuario inactivo");
        }
    }

    // 🔹 Actualizar cliente
    @PutMapping("/actualizar/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Cliente cliente) {
        try {
            return ResponseEntity.ok(clienteService.actualizar(id, cliente));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // 🔹 Eliminar cliente
    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        clienteService.eliminar(id);
        return ResponseEntity.ok("Cliente eliminado correctamente");
    }
}
