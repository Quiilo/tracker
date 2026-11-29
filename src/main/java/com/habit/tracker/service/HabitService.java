package com.habit.tracker.service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.habit.tracker.entity.Completion;
import com.habit.tracker.entity.Frequency;
import com.habit.tracker.entity.Habit;
import com.habit.tracker.repository.CompletionRepository;
import com.habit.tracker.repository.HabitRepository;

@Service
public class HabitService {

	private final HabitRepository habitRepository;
	private final CompletionRepository completionRepository;

	public HabitService(HabitRepository habitRepository, CompletionRepository completionRepository) {
		this.habitRepository = habitRepository;
		this.completionRepository = completionRepository;
	}

	@Transactional
	public Habit changeFrequency(Long habitId, Frequency frequency) {
		Objects.requireNonNull(frequency, "frequency");
		Habit habit = habitRepository.findById(habitId)
				.orElseThrow(() -> new EntityNotFoundException("Habit not found: " + habitId));

		if (frequency == Frequency.WEEKLY && habit.getFrequency() != Frequency.WEEKLY) {
			Set<LocalDate> completionWeeks = new HashSet<>();
			for (Completion completion : completionRepository.findByHabit_Id(habitId)) {
				if (!completionWeeks.add(Habit.weekStart(completion.getCompletedOn()))) {
					throw new IllegalArgumentException(
							"A weekly habit cannot have multiple completions in the same week.");
				}
			}
		}

		habit.setFrequency(frequency);
		return habitRepository.save(habit);
	}

	@Transactional
	public Habit archiveHabit(Long habitId) {
		Habit habit = habitRepository.findById(habitId)
				.orElseThrow(() -> new EntityNotFoundException("Habit not found: " + habitId));
		habit.setArchived(true);
		return habitRepository.save(habit);
	}
}
