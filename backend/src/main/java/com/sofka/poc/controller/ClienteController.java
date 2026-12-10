package com.sofka.poc.controller;

import com.sofka.poc.model.Cliente;
import com.sofka.poc.service.TiendaService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*")
public class ClienteController {

    private final TiendaService tiendaService;

    public ClienteController(TiendaService tiendaService) {
        this.tiendaService = tiendaService;
    }

    @PostMapping
    public Cliente registrar(@RequestBody Cliente cliente) {
        return tiendaService.registrarCliente(cliente);
    }

    @GetMapping
    public List<Cliente> listar() {
        return tiendaService.listarClientes();
    }
}
