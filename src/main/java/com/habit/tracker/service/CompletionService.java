package com.habit.tracker.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.habit.tracker.dto.CompletionResponse;
import com.habit.tracker.entity.Completion;
import com.habit.tracker.entity.Frequency;
import com.habit.tracker.entity.Habit;
import com.habit.tracker.exception.DuplicateCompletionException;
import com.habit.tracker.repository.CompletionRepository;
import com.habit.tracker.repository.HabitRepository;

@Service
public class CompletionService {

	private final HabitRepository habitRepository;
	private final CompletionRepository completionRepository;
	private final Clock clock;

	public CompletionService(
			HabitRepository habitRepository,
			CompletionRepository completionRepository,
			Clock clock) {
		this.habitRepository = habitRepository;
		this.completionRepository = completionRepository;
		this.clock = clock;
	}

	@Transactional
	public CompletionResponse addCompletion(Long habitId) {
		return addCompletion(habitId, LocalDate.now(clock));
	}

	@Transactional
	public CompletionResponse addCompletion(Long habitId, LocalDate completedOn) {
		Objects.requireNonNull(completedOn, "completedOn");
		Habit habit = habitRepository.findById(habitId)
				.orElseThrow(() -> new EntityNotFoundException("Habit not found: " + habitId));

		LocalDate periodStart = habit.getFrequency() == Frequency.WEEKLY
				? Habit.weekStart(completedOn)
				: completedOn;
		LocalDate periodEnd = habit.getFrequency() == Frequency.WEEKLY
				? periodStart.plusDays(6)
				: completedOn;

		if (completionRepository.existsByHabit_IdAndCompletedOnBetween(habitId, periodStart, periodEnd)) {
			throw new DuplicateCompletionException("This habit already has a completion in that period.");
		}

		Completion completion = new Completion(completedOn);
		completion.setHabit(habit);
		Completion saved = completionRepository.save(completion);
		return toResponse(saved);
	}

	@Transactional(readOnly = true)
	public List<CompletionResponse> findCompletions(Long habitId, LocalDate start, LocalDate end) {
		requireHabit(habitId);
		if (start.isAfter(end)) {
			throw new IllegalArgumentException("Start date must not be after end date.");
		}
		return completionRepository.findByHabit_IdAndCompletedOnBetween(habitId, start, end)
				.stream()
				.map(CompletionService::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<CompletionResponse> findCompletions(Long habitId) {
		requireHabit(habitId);
		return completionRepository.findByHabit_Id(habitId)
				.stream()
				.map(CompletionService::toResponse)
				.toList();
	}

	@Transactional
	public void deleteCompletions(Long habitId) {
		requireHabit(habitId);
		completionRepository.deleteByHabit_Id(habitId);
	}

	private Habit requireHabit(Long habitId) {
		return habitRepository.findById(habitId)
				.orElseThrow(() -> new EntityNotFoundException("Habit not found: " + habitId));
	}

	private static CompletionResponse toResponse(Completion completion) {
		return new CompletionResponse(completion.getId(), completion.getHabit().getId(), completion.getCompletedOn());
	}
}
