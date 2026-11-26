package com.example.demo.infrastructure.adapter.out;


import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepository
        extends JpaRepository<ReservaEntity, Long> {

        }