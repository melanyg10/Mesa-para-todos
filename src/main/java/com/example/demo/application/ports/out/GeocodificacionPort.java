package com.example.demo.application.ports.out;

import com.example.demo.domain.CoordenadasGeograficas;
import java.util.Optional;

public interface GeocodificacionPort {

    Optional<CoordenadasGeograficas> geocodificarDireccion(String direccion);
}
