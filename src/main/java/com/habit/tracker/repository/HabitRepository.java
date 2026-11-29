package com.habit.tracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.habit.tracker.entity.Habit;

public interface HabitRepository extends JpaRepository<Habit, Long> {
}
