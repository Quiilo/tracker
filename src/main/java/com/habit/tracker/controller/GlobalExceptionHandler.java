package com.habit.tracker.controller;

import java.time.Instant;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import com.habit.tracker.dto.ApiError;
import com.habit.tracker.exception.DuplicateCompletionException;

import jakarta.persistence.EntityNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(EntityNotFoundException.class)
	public ResponseEntity<ApiError> handleNotFound(EntityNotFoundException exception, WebRequest request) {
		return error(HttpStatus.NOT_FOUND, exception.getMessage(), request);
	}

	@ExceptionHandler({ DuplicateCompletionException.class, DataIntegrityViolationException.class })
	public ResponseEntity<ApiError> handleConflict(RuntimeException exception, WebRequest request) {
		String message = exception instanceof DuplicateCompletionException
				? exception.getMessage()
				: "The request conflicts with existing data.";
		return error(HttpStatus.CONFLICT, message, request);
	}

	@ExceptionHandler({ IllegalArgumentException.class, MethodArgumentNotValidException.class })
	public ResponseEntity<ApiError> handleBadRequest(Exception exception, WebRequest request) {
		String message = exception instanceof MethodArgumentNotValidException validationException
				? validationException.getBindingResult().getFieldErrors().stream()
						.findFirst()
						.map(fieldError -> fieldError.getField() + " " + fieldError.getDefaultMessage())
						.orElse("Request validation failed.")
				: exception.getMessage();
		return error(HttpStatus.BAD_REQUEST, message, request);
	}

	private ResponseEntity<ApiError> error(HttpStatus status, String message, WebRequest request) {
		ApiError body = new ApiError(
				Instant.now(),
				status.value(),
				status.getReasonPhrase(),
				message,
				request.getDescription(false).replace("uri=", ""));
		return ResponseEntity.status(status).body(body);
	}
}
