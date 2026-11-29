package com.habit.tracker.dto;

import java.time.LocalDate;

public record CreateCompletionRequest(LocalDate completedOn) {
}
