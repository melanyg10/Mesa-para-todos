package com.example.demo.application.ports.in;

import com.example.demo.domain.Producto;
import java.util.List;

public interface ListarProductosUseCase {

    List<Producto> listarTodos();
}