package com.sofka.poc.controller;

import com.sofka.poc.model.Producto;
import com.sofka.poc.service.TiendaService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    private final TiendaService tiendaService;

    public ProductoController(TiendaService tiendaService) {
        this.tiendaService = tiendaService;
    }

    @GetMapping
    public List<Producto> listar() {
        return tiendaService.listarProductos();
    }
}
