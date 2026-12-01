package com.habit.tracker.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.habit.tracker.dto.StreakResponse;
import com.habit.tracker.entity.Frequency;

class StreakCalculatorTest {

	@Test
	void noCompletionsReturnsZeroStreaks() {
		assertThat(StreakCalculator.calculate(
				List.of(),
				Frequency.DAILY,
				LocalDate.of(2025, 1, 10)))
				.isEqualTo(new StreakResponse(0, 0));
	}

	@Test
	void longestStreakHandlesSeparatedRunsAndGaps() {
		List<LocalDate> completions = List.of(
				LocalDate.of(2025, 1, 1),
				LocalDate.of(2025, 1, 2),
				LocalDate.of(2025, 1, 4),
				LocalDate.of(2025, 1, 5),
				LocalDate.of(2025, 1, 6));

		assertThat(StreakCalculator.calculate(completions, Frequency.DAILY,
				LocalDate.of(2025, 1, 10)))
				.isEqualTo(new StreakResponse(0, 3));
	}

	@Test
	void unfinishedCurrentPeriodDoesNotBreakCurrentStreak() {
		LocalDate today = LocalDate.of(2025, 1, 9);
		List<LocalDate> completions = List.of(
				LocalDate.of(2025, 1, 6),
				LocalDate.of(2025, 1, 7),
				LocalDate.of(2025, 1, 8));

		assertThat(StreakCalculator.calculate(completions, Frequency.DAILY, today))
				.isEqualTo(new StreakResponse(3, 3));
	}

	@Test
	void missedPreviousPeriodBreaksCurrentStreak() {
		LocalDate today = LocalDate.of(2025, 1, 10);
		List<LocalDate> completions = List.of(
				LocalDate.of(2025, 1, 6),
				LocalDate.of(2025, 1, 7),
				LocalDate.of(2025, 1, 8));

		assertThat(StreakCalculator.calculate(completions, Frequency.DAILY, today))
				.isEqualTo(new StreakResponse(0, 3));
	}

	@Test
	void longestStreakScansHistoryAndDeduplicatesPeriods() {
		LocalDate today = LocalDate.of(2025, 1, 2);
		List<LocalDate> completions = List.of(
				LocalDate.of(2024, 12, 25),
				LocalDate.of(2024, 12, 26),
				LocalDate.of(2024, 12, 29),
				LocalDate.of(2024, 12, 30),
				LocalDate.of(2024, 12, 30),
				LocalDate.of(2024, 12, 31));

		assertThat(StreakCalculator.calculate(completions, Frequency.DAILY, today))
				.isEqualTo(new StreakResponse(0, 3));
	}

	@Test
	void weeklyStreakUsesWeekStartsAcrossYearBoundary() {
		LocalDate today = LocalDate.of(2021, 1, 5);
		List<LocalDate> completions = List.of(
				LocalDate.of(2020, 12, 30),
				LocalDate.of(2021, 1, 3),
				LocalDate.of(2021, 1, 4));

		assertThat(StreakCalculator.calculate(completions, Frequency.WEEKLY, today))
				.isEqualTo(new StreakResponse(2, 2));
	}
}
