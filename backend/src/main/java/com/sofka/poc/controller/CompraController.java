package com.sofka.poc.controller;

import com.sofka.poc.model.Compra;
import com.sofka.poc.model.CompraRequest;
import com.sofka.poc.service.TiendaService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/compras")
@CrossOrigin(origins = "*")
public class CompraController {

    private final TiendaService tiendaService;

    public CompraController(TiendaService tiendaService) {
        this.tiendaService = tiendaService;
    }

    @PostMapping
    public Compra registrar(@RequestBody CompraRequest solicitud) {
        return tiendaService.registrarCompra(solicitud);
    }

    @GetMapping
    public List<Compra> listar() {
        return tiendaService.listarCompras();
    }
}
