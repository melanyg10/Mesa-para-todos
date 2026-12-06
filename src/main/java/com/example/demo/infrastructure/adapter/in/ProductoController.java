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
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.example.demo.application.ports.in.EliminarProductoUseCase;

@Controller
@ResponseBody
@RequestMapping("/api/productos")
public class ProductoController {

    private final CrearProductoUseCase crearProductoUseCase;
    private final ListarProductosUseCase listarProductosUseCase;
    private final EliminarProductoUseCase eliminarProductoUseCase;

    public ProductoController(
            CrearProductoUseCase crearProductoUseCase,
            ListarProductosUseCase listarProductosUseCase,
            EliminarProductoUseCase eliminarProductoUseCase) {
        this.crearProductoUseCase = crearProductoUseCase;
        this.listarProductosUseCase = listarProductosUseCase;
        this.eliminarProductoUseCase = eliminarProductoUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crear(
            @Valid @RequestBody CrearProductoRequest request,
            Authentication autenticacion) {
        return crearProductoUseCase.crear(
                autenticacion.getName(),
                request.getNombre(),
                request.getCategoria(),
                request.getDescripcion());
    }

    @GetMapping
    public List<Producto> listarTodos() {
        return listarProductosUseCase.listarTodos();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, Authentication autenticacion) {
        eliminarProductoUseCase.eliminar(autenticacion.getName(), id);
    }
}
