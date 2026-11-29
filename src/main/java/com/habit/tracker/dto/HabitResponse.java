package com.habit.tracker.dto;

import java.time.Instant;

import com.habit.tracker.entity.Frequency;

public record HabitResponse(
		Long id,
		String name,
		String description,
		Frequency frequency,
		Instant createdAt,
		boolean archived) {
}
