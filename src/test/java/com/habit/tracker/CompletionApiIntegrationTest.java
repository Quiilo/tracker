package com.habit.tracker;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.habit.tracker.entity.Completion;
import com.habit.tracker.entity.Frequency;
import com.habit.tracker.entity.Habit;
import com.habit.tracker.repository.CompletionRepository;
import com.habit.tracker.repository.HabitRepository;

@SpringBootTest
@AutoConfigureMockMvc
class CompletionApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private HabitRepository habitRepository;

	@Autowired
	private CompletionRepository completionRepository;

	@BeforeEach
	void clearData() {
		completionRepository.deleteAll();
		habitRepository.deleteAll();
	}

	@Test
	void addingCompletionTwiceOnSameDayReturnsConflict() throws Exception {
		Habit habit = createHabit(false);
		String request = "{\"completedOn\":\"" + LocalDate.now().minusDays(1) + "\"}";

		mockMvc.perform(post("/api/habits/{habitId}/completions", habit.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content(request))
				.andExpect(status().isCreated());
		mockMvc.perform(post("/api/habits/{habitId}/completions", habit.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content(request))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void futureCompletionReturnsApiError400() throws Exception {
		Habit habit = createHabit(false);

		mockMvc.perform(post("/api/habits/{habitId}/completions", habit.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"completedOn\":\"" + LocalDate.now().plusDays(1) + "\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.message").value("Completion date must not be in the future."));
	}

	@Test
	void archivedHabitCompletionReturnsApiError409() throws Exception {
		Habit habit = createHabit(true);

		mockMvc.perform(post("/api/habits/{habitId}/completions", habit.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"completedOn\":\"" + LocalDate.now() + "\"}"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void invalidCalendarDateReturnsApiError400() throws Exception {
		Habit habit = createHabit(false);

		mockMvc.perform(post("/api/habits/{habitId}/completions", habit.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"completedOn\":\"2026-13-45\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.message").value("Malformed request body."));
	}

	@Test
	void malformedQueryDateReturnsApiError400() throws Exception {
		mockMvc.perform(get("/api/habits/{habitId}/completions", 1L)
				.param("start", "abc")
				.param("end", "2025-01-10"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.message", containsString("start")));
	}

	@Test
	void deletingMissingCompletionReturnsApiError404() throws Exception {
		Habit habit = createHabit(false);

		mockMvc.perform(delete("/api/habits/{habitId}/completions", habit.getId())
				.param("date", "2025-01-10"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.path").value(
						"/api/habits/" + habit.getId() + "/completions"));
	}

	@Test
	void deletingByDateRemovesOnlyThatCompletion() throws Exception {
		Habit habit = createHabit(false);
		saveCompletion(habit, LocalDate.of(2025, 1, 10));
		saveCompletion(habit, LocalDate.of(2025, 1, 11));

		mockMvc.perform(delete("/api/habits/{habitId}/completions", habit.getId())
				.param("date", "2025-01-10"))
				.andExpect(status().isNoContent());

		org.assertj.core.api.Assertions.assertThat(completionRepository.findByHabit_Id(habit.getId()))
				.extracting(Completion::getCompletedOn)
				.containsExactly(LocalDate.of(2025, 1, 11));
	}

	private Habit createHabit(boolean archived) {
		Habit habit = new Habit("Test habit", Frequency.DAILY);
		habit.setArchived(archived);
		return habitRepository.save(habit);
	}

	private void saveCompletion(Habit habit, LocalDate completedOn) {
		Completion completion = new Completion(completedOn);
		completion.setHabit(habit);
		completionRepository.save(completion);
	}
}
