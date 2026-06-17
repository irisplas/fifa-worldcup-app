package com.example.ewdj_project.advice;

import com.example.ewdj_project.dto.response.ErrorResponse;
import com.example.ewdj_project.exception.WedstrijdNotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;

@RestControllerAdvice(annotations = RestController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class WedstrijdRestErrorAdvice {

    @ExceptionHandler(WedstrijdNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse wedstrijdNotFoundHandler(WedstrijdNotFoundException ex) {
        return new ErrorResponse(
                404,
                ex.getMessage(),
                LocalDateTime.now().toString()
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse typeMismatchHandler(MethodArgumentTypeMismatchException ex) {
        return new ErrorResponse(
                400,
                "Ongeldig parameter type: " + ex.getName(),
                LocalDateTime.now().toString()
        );
    }
}