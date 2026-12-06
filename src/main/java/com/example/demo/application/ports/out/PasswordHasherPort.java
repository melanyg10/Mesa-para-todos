package com.example.demo.application.ports.out;

public interface PasswordHasherPort {

    String hash(String password);

    boolean coincide(String password, String passwordHash);
}
