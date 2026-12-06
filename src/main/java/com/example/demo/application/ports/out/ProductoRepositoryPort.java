package com.example.demo.application.ports.out;

import com.example.demo.domain.Producto;
import java.util.List;

public interface ProductoRepositoryPort {

    Producto buscarPorId(Long id);

    List<Producto> listarTodos();

    Producto guardar(Producto producto);

    boolean estaEnUso(Long id);

    void eliminar(Long id);
}
