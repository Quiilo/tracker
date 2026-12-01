package com.habit.tracker.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.habit.tracker.dto.ChangeFrequencyRequest;
import com.habit.tracker.dto.CreateHabitRequest;
import com.habit.tracker.dto.HabitResponse;
import com.habit.tracker.dto.RenameHabitRequest;
import com.habit.tracker.dto.StreakResponse;
import com.habit.tracker.service.HabitService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/habits")
public class HabitController {

	private final HabitService habitService;

	public HabitController(HabitService habitService) {
		this.habitService = habitService;
	}

	@GetMapping
	public List<HabitResponse> findHabits() {
		return habitService.findHabits();
	}

	@GetMapping("/{habitId}")
	public HabitResponse findHabit(@PathVariable Long habitId) {
		return habitService.findHabit(habitId);
	}

	@GetMapping("/{habitId}/streak")
	public StreakResponse findStreak(@PathVariable Long habitId) {
		return habitService.findStreak(habitId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public HabitResponse createHabit(@Valid @RequestBody CreateHabitRequest request) {
		return habitService.createHabit(request.name(), request.description(), request.frequency());
	}

	@PatchMapping("/{habitId}")
	public HabitResponse renameHabit(
			@PathVariable Long habitId,
			@Valid @RequestBody RenameHabitRequest request) {
		return habitService.renameHabit(habitId, request.name());
	}

	@PatchMapping("/{habitId}/frequency")
	public HabitResponse changeFrequency(
			@PathVariable Long habitId,
			@Valid @RequestBody ChangeFrequencyRequest request) {
		return habitService.changeFrequency(habitId, request.frequency());
	}

	@DeleteMapping("/{habitId}")
	public HabitResponse archiveHabit(@PathVariable Long habitId) {
		return habitService.archiveHabit(habitId);
	}
}
