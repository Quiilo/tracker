package com.habit.tracker.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.habit.tracker.dto.CompletionResponse;
import com.habit.tracker.dto.CreateCompletionRequest;
import com.habit.tracker.exception.InvalidRequestException;
import com.habit.tracker.service.CompletionService;

@RestController
@RequestMapping("/api/habits/{habitId}/completions")
public class CompletionController {

	private final CompletionService completionService;

	public CompletionController(CompletionService completionService) {
		this.completionService = completionService;
	}

	@GetMapping
	public List<CompletionResponse> findCompletions(
			@PathVariable Long habitId,
			@RequestParam(required = false) LocalDate start,
			@RequestParam(required = false) LocalDate end) {
		if ((start == null) != (end == null)) {
			throw new InvalidRequestException("Both start and end dates must be provided.");
		}
		return start == null
				? completionService.findCompletions(habitId)
				: completionService.findCompletions(habitId, start, end);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CompletionResponse addCompletion(
			@PathVariable Long habitId,
			@RequestBody(required = false) CreateCompletionRequest request) {
		return request == null || request.completedOn() == null
				? completionService.addCompletion(habitId)
				: completionService.addCompletion(habitId, request.completedOn());
	}

	@DeleteMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteCompletion(@PathVariable Long habitId, @RequestParam LocalDate date) {
		completionService.deleteCompletion(habitId, date);
	}
}
