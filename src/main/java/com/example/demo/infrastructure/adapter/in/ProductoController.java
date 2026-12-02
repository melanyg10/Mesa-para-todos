package com.example.demo.infrastructure.adapter.in;

import com.example.demo.application.ports.in.CrearProductoUseCase;
import com.example.demo.domain.Producto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import com.example.demo.application.ports.in.ListarProductosUseCase;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@ResponseBody
@RequestMapping("/api/productos")
public class ProductoController {

    private final CrearProductoUseCase crearProductoUseCase;
    private final ListarProductosUseCase listarProductosUseCase;

    public ProductoController(
            CrearProductoUseCase crearProductoUseCase,
            ListarProductosUseCase listarProductosUseCase) {
        this.crearProductoUseCase = crearProductoUseCase;
        this.listarProductosUseCase = listarProductosUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crear(@Valid @RequestBody CrearProductoRequest request) {
        return crearProductoUseCase.crear(
                request.getNombre(),
                request.getCategoria(),
                request.getDescripcion());
    }

    @GetMapping
    public List<Producto> listarTodos() {
        return listarProductosUseCase.listarTodos();
    }
}