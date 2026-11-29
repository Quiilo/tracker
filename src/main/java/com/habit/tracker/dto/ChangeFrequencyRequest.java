package com.habit.tracker.dto;

import com.habit.tracker.entity.Frequency;

import jakarta.validation.constraints.NotNull;

public record ChangeFrequencyRequest(@NotNull Frequency frequency) {
}
