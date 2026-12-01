package com.habit.tracker.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.habit.tracker.dto.HabitResponse;
import com.habit.tracker.dto.StreakResponse;
import com.habit.tracker.entity.Completion;
import com.habit.tracker.entity.Frequency;
import com.habit.tracker.entity.Habit;
import com.habit.tracker.exception.InvalidRequestException;
import com.habit.tracker.repository.CompletionRepository;
import com.habit.tracker.repository.HabitRepository;

@Service
public class HabitService {

	private final HabitRepository habitRepository;
	private final CompletionRepository completionRepository;
	private final Clock clock;

	public HabitService(HabitRepository habitRepository, CompletionRepository completionRepository, Clock clock) {
		this.habitRepository = habitRepository;
		this.completionRepository = completionRepository;
		this.clock = clock;
	}

	@Transactional
	public HabitResponse createHabit(String name, String description, Frequency frequency) {
		Habit habit = new Habit(name, description, frequency == null ? Frequency.DAILY : frequency);
		return toResponse(habitRepository.save(habit));
	}

	@Transactional
	public HabitResponse renameHabit(Long habitId, String name) {
		Habit habit = requireHabit(habitId);
		habit.setName(name);
		return toResponse(habitRepository.save(habit));
	}

	@Transactional(readOnly = true)
	public HabitResponse findHabit(Long habitId) {
		return toResponse(requireHabit(habitId));
	}

	@Transactional(readOnly = true)
	public StreakResponse findStreak(Long habitId) {
		Habit habit = requireHabit(habitId);
		List<LocalDate> completionDates = completionRepository.findByHabit_Id(habitId).stream()
				.map(Completion::getCompletedOn)
				.toList();
		return StreakCalculator.calculate(completionDates, habit.getFrequency(), LocalDate.now(clock));
	}

	@Transactional(readOnly = true)
	public List<HabitResponse> findHabits() {
		return habitRepository.findByArchivedFalse().stream()
				.map(HabitService::toResponse)
				.toList();
	}

	@Transactional
	public HabitResponse changeFrequency(Long habitId, Frequency frequency) {
		Objects.requireNonNull(frequency, "frequency");
		Habit habit = requireHabit(habitId);

		if (frequency == Frequency.WEEKLY && habit.getFrequency() != Frequency.WEEKLY) {
			Set<LocalDate> completionWeeks = new HashSet<>();
			for (Completion completion : completionRepository.findByHabit_Id(habitId)) {
				if (!completionWeeks.add(Habit.weekStart(completion.getCompletedOn()))) {
					throw new InvalidRequestException(
							"A weekly habit cannot have multiple completions in the same week.");
				}
			}
		}

		habit.setFrequency(frequency);
		return toResponse(habitRepository.save(habit));
	}

	@Transactional
	public HabitResponse archiveHabit(Long habitId) {
		Habit habit = requireHabit(habitId);
		habit.setArchived(true);
		return toResponse(habitRepository.save(habit));
	}

	private Habit requireHabit(Long habitId) {
		return habitRepository.findById(habitId)
				.orElseThrow(() -> new EntityNotFoundException("Habit not found: " + habitId));
	}

	private static HabitResponse toResponse(Habit habit) {
		return new HabitResponse(
				habit.getId(),
				habit.getName(),
				habit.getDescription(),
				habit.getFrequency(),
				habit.getCreatedAt(),
				habit.isArchived());
	}
}
