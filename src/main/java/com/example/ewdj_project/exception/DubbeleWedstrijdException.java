package com.example.ewdj_project.exception;

public class DubbeleWedstrijdException extends RuntimeException {
    public DubbeleWedstrijdException() {
        super("Er bestaat al een wedstrijd op hetzelfde moment in dezelfde locatie.");
    }
}