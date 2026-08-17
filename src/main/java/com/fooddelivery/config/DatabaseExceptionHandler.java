package com.fooddelivery.config;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class DatabaseExceptionHandler {

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String handleDataAccessException(DataAccessException ex, Model model) {
        model.addAttribute("errorMessage", "Database is currently unavailable. Please try again shortly.");
        model.addAttribute("details", ex.getMostSpecificCause().getMessage());
        return "error";
    }
}
