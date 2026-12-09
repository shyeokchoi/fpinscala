# Referential transparency with explicit state

- Pass the current state as input and return the result together with the next state, leaving the input state unchanged.
- In a pure random number generator, `rng.nextInt` returns `(n, nextRng)`. Calling `rng.nextInt` again with the same `rng` returns the same pair. Use `nextRng.nextInt` to advance the generator.
- This separates computing the next state from communicating it to the caller.
  - `nextInt` communicates the next state by returning it. The caller decides whether and when to use it.
  - A mutable RNG couples computing the next state with communicating it by writing the computed state into the shared RNG before returning.
