package com.habit.tracker.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.habit.tracker.entity.Completion;
import com.habit.tracker.entity.Frequency;
import com.habit.tracker.entity.Habit;
import com.habit.tracker.repository.CompletionRepository;
import com.habit.tracker.repository.HabitRepository;

@Service
public class CompletionService {

	private final HabitRepository habitRepository;
	private final CompletionRepository completionRepository;

	public CompletionService(HabitRepository habitRepository, CompletionRepository completionRepository) {
		this.habitRepository = habitRepository;
		this.completionRepository = completionRepository;
	}

	@Transactional
	public Completion addCompletion(Long habitId, LocalDate completedOn) {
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
			throw new IllegalArgumentException("This habit already has a completion in that period.");
		}

		Completion completion = new Completion(completedOn);
		completion.setHabit(habit);
		return completionRepository.save(completion);
	}

	@Transactional(readOnly = true)
	public List<Completion> findCompletions(Long habitId, LocalDate start, LocalDate end) {
		return completionRepository.findByHabit_IdAndCompletedOnBetween(habitId, start, end);
	}

	@Transactional
	public void deleteCompletions(Long habitId) {
		completionRepository.deleteByHabit_Id(habitId);
	}
}
