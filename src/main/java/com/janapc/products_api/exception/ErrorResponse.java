package com.janapc.products_api.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;
import java.util.Optional;

public record ErrorResponse(HttpStatus status, String message, Optional<Map<String,String>> details) {
}
