package com.habit.tracker.controller;

import java.time.Instant;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.habit.tracker.dto.ApiError;
import com.habit.tracker.exception.ArchivedHabitException;
import com.habit.tracker.exception.DuplicateCompletionException;
import com.habit.tracker.exception.InvalidRequestException;

import jakarta.persistence.EntityNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(EntityNotFoundException.class)
	public ResponseEntity<ApiError> handleNotFound(EntityNotFoundException exception, WebRequest request) {
		return error(HttpStatus.NOT_FOUND, exception.getMessage(), request);
	}

	@ExceptionHandler({
			DuplicateCompletionException.class,
			ArchivedHabitException.class,
			DataIntegrityViolationException.class
	})
	public ResponseEntity<ApiError> handleConflict(RuntimeException exception, WebRequest request) {
		String message = exception instanceof DuplicateCompletionException
				|| exception instanceof ArchivedHabitException
				? exception.getMessage()
				: "The request conflicts with existing data.";
		return error(HttpStatus.CONFLICT, message, request);
	}

	@ExceptionHandler({
			InvalidRequestException.class,
			MethodArgumentNotValidException.class,
			HttpMessageNotReadableException.class,
			MethodArgumentTypeMismatchException.class,
			MissingServletRequestParameterException.class
	})
	public ResponseEntity<ApiError> handleBadRequest(Exception exception, WebRequest request) {
		String message;
		if (exception instanceof MethodArgumentNotValidException validationException) {
			message = validationException.getBindingResult().getFieldErrors().stream()
						.findFirst()
						.map(fieldError -> fieldError.getField() + " " + fieldError.getDefaultMessage())
						.orElse("Request validation failed.");
		} else if (exception instanceof MethodArgumentTypeMismatchException mismatchException) {
			message = "Invalid value for parameter '" + mismatchException.getName() + "'.";
		} else if (exception instanceof MissingServletRequestParameterException missingParameterException) {
			message = "Required parameter '" + missingParameterException.getParameterName() + "' is missing.";
		} else if (exception instanceof HttpMessageNotReadableException) {
			message = "Malformed request body.";
		} else {
			message = exception.getMessage();
		}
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
