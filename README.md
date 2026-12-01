# Habit Tracker

Spring Boot REST api for a simple habbit tracker application based around two entites with a one to many link Habbit -> Completions

The API starts on port `8082`. H2 console is enabled

## Main endpoints

- `POST /api/habits` - create a habit
- `GET /api/habits/{habitId}` - get a habit
- `PATCH /api/habits/{habitId}/frequency` - change daily/weekly frequency
- `POST /api/habits/{habitId}/completions` - add a completion
- `GET /api/habits/{habitId}/completions` - list completions
- `DELETE /api/habits/{habitId}/completions?date=YYYY-MM-DD` - delete a completion
- `GET /api/habits/{habitId}/streak` - get current and longest streaks