package com.example.demo.infrastructure.adapter.out;

import com.example.demo.application.exception.GeocodificacionNoDisponibleException;
import com.example.demo.application.ports.out.GeocodificacionPort;
import com.example.demo.domain.CoordenadasGeograficas;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class NominatimGeocodificacionAdapter implements GeocodificacionPort {

    private static final long INTERVALO_MINIMO_NANOS = TimeUnit.SECONDS.toNanos(1);
    private final RestClient restClient;
    private final Map<String, CoordenadasGeograficas> cache = new HashMap<>();
    private long ultimaSolicitudNanos;

    public NominatimGeocodificacionAdapter() {
        var httpClient = java.net.http.HttpClient.newBuilder()
                .connectTimeout(java.time.Duration.ofSeconds(5))
                .build();
        var requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(java.time.Duration.ofSeconds(10));
        this.restClient = RestClient.builder()
                .baseUrl("https://nominatim.openstreetmap.org")
                .requestFactory(requestFactory)
                .defaultHeader("User-Agent", "MesaParaTodos/1.0")
                .defaultHeader("Accept-Language", "es-CO,es;q=0.9")
                .build();
    }

    @Override
    public synchronized Optional<CoordenadasGeograficas> geocodificarDireccion(String direccion) {
        String clave = direccion.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        CoordenadasGeograficas guardadas = cache.get(clave);
        if (guardadas != null) {
            return Optional.of(guardadas);
        }

        esperarLimiteDeUso();
        try {
            List<ResultadoBusqueda> resultados = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/search")
                            .queryParam("format", "jsonv2")
                            .queryParam("q", direccion + ", Colombia")
                            .queryParam("countrycodes", "co")
                            .queryParam("limit", 1)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ResultadoBusqueda>>() { });

            if (resultados == null || resultados.isEmpty()) {
                return Optional.empty();
            }

            ResultadoBusqueda resultado = resultados.get(0);
            CoordenadasGeograficas coordenadas = new CoordenadasGeograficas(
                    new BigDecimal(resultado.lat()),
                    new BigDecimal(resultado.lon()));
            cache.put(clave, coordenadas);
            return Optional.of(coordenadas);
        } catch (RestClientException | NumberFormatException exception) {
            throw new GeocodificacionNoDisponibleException(
                    "No fue posible consultar el servicio de mapas. Intenta de nuevo en unos minutos.",
                    exception);
        }
    }

    private void esperarLimiteDeUso() {
        long transcurrido = System.nanoTime() - ultimaSolicitudNanos;
        long restante = INTERVALO_MINIMO_NANOS - transcurrido;
        if (ultimaSolicitudNanos != 0 && restante > 0) {
            try {
                TimeUnit.NANOSECONDS.sleep(restante);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new GeocodificacionNoDisponibleException(
                        "Se interrumpió la búsqueda de la dirección.", exception);
            }
        }
        ultimaSolicitudNanos = System.nanoTime();
    }

    private record ResultadoBusqueda(String lat, String lon) {
    }
}
