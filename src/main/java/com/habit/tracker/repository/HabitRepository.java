package com.habit.tracker.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.habit.tracker.entity.Habit;

public interface HabitRepository extends JpaRepository<Habit, Long> {

	List<Habit> findByArchivedFalse();
}
