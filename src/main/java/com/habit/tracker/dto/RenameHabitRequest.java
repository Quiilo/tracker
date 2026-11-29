package com.habit.tracker.dto;

import jakarta.validation.constraints.NotBlank;

public record RenameHabitRequest(@NotBlank String name) {
}
