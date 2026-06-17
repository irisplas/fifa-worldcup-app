package com.example.ewdj_project.exception;

public class WedstrijdNotFoundException extends RuntimeException {

    public WedstrijdNotFoundException(Long id) {
        super("Wedstrijd niet gevonden met id: " + id);
    }
}