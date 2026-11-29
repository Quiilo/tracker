package com.habit.tracker.dto;

import java.time.LocalDate;

public record CompletionResponse(Long id, Long habitId, LocalDate completedOn) {
}
