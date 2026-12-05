# Repository notes

## Chapter branches

- Create each chapter branch from the latest `origin/second-edition` and name it `chapter-<number>`, such as `chapter-6`.
- Open chapter PRs against `second-edition` and squash-merge them. This fork has no `main` branch.

## Tests

- If Scala CLI hits Bloop cache permission errors, rerun from the repository root with `scala-cli test . --server=false -- '<test filter>'`.
- The unfiltered test run includes unfinished exercises with `???`, such as `Nonblocking.choiceN`. Check whether failures reproduce on the base branch before attributing them to the current chapter.

## Chapter Map

Use these folder names for exercise packages and their corresponding answer-key folders.

| Chapter | Folder |
| --- | --- |
| 2 | `gettingstarted` |
| 3 | `datastructures` |
| 4 | `errorhandling` |
| 5 | `laziness` |
| 6 | `state` |
| 7 | `parallelism` |
| 8 | `testing` |
| 9 | `parsing` |
| 10 | `monoids` |
| 11 | `monads` |
| 12 | `applicative` |
| 13 | `iomonad` |
| 14 | `localeffects` |
| 15 | `streamingio` |
