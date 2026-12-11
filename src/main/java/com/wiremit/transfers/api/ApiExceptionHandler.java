package com.wiremit.transfers.api;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Turns request failures into a JSON message.
@RestControllerAdvice
public class ApiExceptionHandler {

	// Sends the status and message from an ApiException.
	@ExceptionHandler(ApiException.class)
	public ResponseEntity<Map<String, String>> handle(ApiException exception) {
		return ResponseEntity.status(exception.status()).body(Map.of("message", exception.getMessage()));
	}

	// Sends 400 with the first validation message.
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleInvalid(MethodArgumentNotValidException exception) {
		String message = exception.getBindingResult().getFieldErrors().stream()
			.map(error -> error.getDefaultMessage())
			.filter(text -> text != null && !text.isBlank())
			.findFirst()
			.orElse("Invalid input");
		return ResponseEntity.badRequest().body(Map.of("message", message));
	}
}
