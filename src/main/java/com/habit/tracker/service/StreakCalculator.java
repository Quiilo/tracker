package com.habit.tracker.service;

import java.time.LocalDate;
import java.util.List;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.TreeSet;

import com.habit.tracker.dto.StreakResponse;
import com.habit.tracker.entity.Frequency;
import com.habit.tracker.entity.Habit;

public final class StreakCalculator {

	private StreakCalculator() {
	}

	public static StreakResponse calculate(List<LocalDate> completionDates, Frequency frequency, LocalDate today) {
		Objects.requireNonNull(completionDates, "completionDates");
		Objects.requireNonNull(frequency, "frequency");
		Objects.requireNonNull(today, "today");

		NavigableSet<LocalDate> periods = new TreeSet<>();
		for (LocalDate completionDate : completionDates) {
			periods.add(periodKey(Objects.requireNonNull(completionDate, "completionDate"), frequency));
		}

		LocalDate currentPeriod = periodKey(today, frequency);
		LocalDate previousPeriod = previousPeriod(currentPeriod, frequency);
		LocalDate streakStart = periods.contains(currentPeriod)
				? currentPeriod
				: periods.contains(previousPeriod) ? previousPeriod : null;

		int current = 0;
		while (streakStart != null && periods.contains(streakStart)) {
			current++;
			streakStart = previousPeriod(streakStart, frequency);
		}

		int longest = 0;
		int run = 0;
		LocalDate previous = null;
		for (LocalDate period : periods) {
			run = previous != null && nextPeriod(previous, frequency).equals(period) ? run + 1 : 1;
			longest = Math.max(longest, run);
			previous = period;
		}

		return new StreakResponse(current, longest);
	}

	private static LocalDate periodKey(LocalDate date, Frequency frequency) {
		return frequency == Frequency.WEEKLY ? Habit.weekStart(date) : date;
	}

	private static LocalDate previousPeriod(LocalDate date, Frequency frequency) {
		return frequency == Frequency.WEEKLY ? date.minusWeeks(1) : date.minusDays(1);
	}

	private static LocalDate nextPeriod(LocalDate date, Frequency frequency) {
		return frequency == Frequency.WEEKLY ? date.plusWeeks(1) : date.plusDays(1);
	}
}
