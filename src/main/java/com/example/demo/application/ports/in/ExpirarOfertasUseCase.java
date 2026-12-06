package com.example.demo.application.ports.in;

import java.time.LocalDateTime;

public interface ExpirarOfertasUseCase {

    void expirarPublicadas(LocalDateTime ahora);
}
