package com.soccerplex.rest.services;

import com.soccerplex.rest.entities.Cliente;
import com.soccerplex.rest.repositories.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Cliente registrar(Cliente cliente) {
        // Validar si el correo ya existe
        if (clienteRepository.findByCorreo(cliente.getCorreo()).isPresent()) {
            throw new RuntimeException("El correo ya está registrado");
        }

        // Encriptar contraseña
        cliente.setPassword(passwordEncoder.encode(cliente.getPassword()));
        cliente.setEstado("ACTIVO");
        return clienteRepository.save(cliente);
    }

    public Optional<Cliente> buscarPorCorreo(String correo) {
        return clienteRepository.findByCorreo(correo);
    }

    // Verificar login
    public Optional<Cliente> login(String correo, String password) {
        Optional<Cliente> clienteOpt = clienteRepository.findByCorreo(correo);

        if (clienteOpt.isPresent()) {
            Cliente cliente = clienteOpt.get();
            if (cliente.getEstado().equalsIgnoreCase("ACTIVO") &&
                passwordEncoder.matches(password, cliente.getPassword())) {
                return Optional.of(cliente);
            }
        }
        return Optional.empty();
    }

    // Modificar cliente
    public Cliente actualizar(Long id, Cliente nuevosDatos) {
        Cliente existente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        existente.setNombre(nuevosDatos.getNombre());
        existente.setTelefono(nuevosDatos.getTelefono());
        existente.setCorreo(nuevosDatos.getCorreo());

        if (nuevosDatos.getPassword() != null && !nuevosDatos.getPassword().isEmpty()) {
            existente.setPassword(passwordEncoder.encode(nuevosDatos.getPassword()));
        }

        return clienteRepository.save(existente);
    }

    // Eliminar cliente
    public void eliminar(Long id) {
        clienteRepository.deleteById(id);
    }
}
