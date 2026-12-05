---
name: retry-exercises
description: Manage the fpinscala retry list and reset an exercise for a fresh attempt on request.
---

# Retry Exercises

- Edit the root `RETRY_EXERCISES.md` table. Write dates as `YYYY-MM-DD`.
- Add each exercise once with its number, a relative source link without a line anchor, `Retry Count` set to `0`, and the registration date in `Created At`. Leave `Last Retry` blank.
- When the user asks to retry an exercise, find its definition under `src/main/scala/fpinscala/exercises/`. Keep the declaration, replace only its body with `???`, and remove any commented solutions for that same definition alongside it. Preserve other exercises, tests, and answer files. Confirm the reset without showing the old solution.
- For each reported retry, increment `Retry Count` and set `Last Retry` to the retry date. Running tests alone does not count.
- Ask which exercise if unclear. Remove entries only on request.
