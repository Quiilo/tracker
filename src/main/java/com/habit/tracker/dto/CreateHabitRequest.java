package com.habit.tracker.dto;

import com.habit.tracker.entity.Frequency;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateHabitRequest(
		@NotBlank String name,
		@Size(max = 2000) String description,
		Frequency frequency) {
}
