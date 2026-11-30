package com.habit.tracker.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.habit.tracker.entity.Completion;

public interface CompletionRepository extends JpaRepository<Completion, Long> {

	boolean existsByHabit_IdAndCompletedOnBetween(Long habitId, LocalDate start, LocalDate end);

	List<Completion> findByHabit_IdAndCompletedOnBetween(Long habitId, LocalDate start, LocalDate end);

	List<Completion> findByHabit_Id(Long habitId);

	long deleteByHabit_IdAndCompletedOn(Long habitId, LocalDate completedOn);
}
