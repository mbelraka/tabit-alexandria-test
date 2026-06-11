# Alexandria - Board Game Simulation

Solution for the Tabit programming exam: a working game engine for the "Alexandria" board game,
implemented against the provided `IAlexandriaGameEngine` API and playable end to end with the
provided console simulation.

## How to run

Requirements: JDK 8+ and Maven (CI uses `maven:3.8.6-openjdk-8`).

```bash
# build, run all tests and quality gates
mvn verify

# play the game interactively
mvn compile
java -cp target/classes de.tabit.test.alexandria.simulation.AlexandriaSimulation
```

You will be asked for the number of players (2-4) and then, turn by turn, for the dice number
(1-6) of the player the engine announces. The engine reports everything that happens: movements,
activated bonus/trap fields, jokers, skipped rounds, all current positions and the winner.

## Game rules implemented

* Straight road of 30 fields; the first player to *pass* field 30 wins.
* 2-4 players; the engine tracks turn order and decides who is next.
* 5 bonus and 5 trap fields, distributed randomly at game start without overlaps; the locations
  stay fixed for the whole game, the concrete type is picked randomly on every activation.
* Bonus types: (1) move 2 fields forward, (2) all other players go back 2 fields, (3) joker that
  absorbs the holder's next trap (max one per player).
* Trap types: (1) move 2 fields back, (2) all other players move 2 fields forward, (3) skip the
  next round.
* Special fields activate at most once per player turn: movement caused by an effect never
  triggers another field, in any direction.

### Documented interpretations (where the spec leaves room)

* "Passing the 30th field" means strictly beyond field 30; landing exactly on field 30 does not
  win (matches the API Javadoc wording "passed").
* Players start off the board (position 0); backward movement clamps at the start.
* Special fields may occupy any field from 1 to 30.
* A player pushed past field 30 by a trap of type 2 wins immediately; if several players pass it
  at once, the one earliest in seating order wins.
* A held joker absorbs the next trap the holder activates regardless of trap type and is consumed;
  jokers do not stack.
* Calling `startGame` again starts a fresh game.

## Architecture and design decisions

```
simulation (console UI)  --->  engine.api (provided interface)  <---  engine.impl (this solution)
```

### Layering and API boundary

* The simulation talks to the engine **only** through the provided `IAlexandriaGameEngine`
  interface; the implementation lives in its own `engine.impl` package with package-private
  classes, so nothing but the engine itself leaks out (interface segregation, information hiding).
* This layering is not just convention: it is enforced by executable ArchUnit rules
  (`ArchitectureTest`), so a violating import fails the build.

### Domain model

* `AlexandriaGameEngine` is a pure orchestrator: lifecycle, input validation at the API boundary
  (fail fast with `IllegalArgumentException`/`IllegalStateException`), turn algorithm and message
  composition. All domain knowledge lives in the model classes below (single responsibility).
* `Board` is an **immutable** special-field layout (`Map<Integer, FieldKind>` behind an
  unmodifiable view). Bonus and trap fields cannot overlap *by construction*, because one field
  number maps to exactly one kind. `Board.distributeRandomly(Random)` shuffles fields 1-30 and
  takes 5 + 5 disjoint fields, so the no-overlap rule needs no runtime checking.
* `Player` encapsulates position, joker and skip-round state behind intention-revealing behavior
  methods (`grantJoker`, `useJoker`, `consumeSkipIfMarked`, clamped `moveBackwardBy`) - no bare
  setters, invalid states are unrepresentable from outside.
* `GameState` (`NOT_STARTED` / `RUNNING` / `FINISHED`) makes the lifecycle an explicit type
  instead of boolean flags.

### Effects as types (open/closed principle)

* `BonusType` and `TrapType` use the **enum-as-strategy** pattern: every effect type carries its
  own behavior in `apply(...)`. Adding an effect means adding an enum constant - the engine does
  not change.
* Both effect families share the `FieldEffect` interface (type number, `apply`, shared random
  pick), so the engine handles any effect uniformly and the two enums stay free of duplicated
  scaffolding (DRY).
* `FieldKind` (`BONUS` / `TRAP`) owns the per-kind knowledge: which effect family it draws from
  (`pickEffect`), how the picked type is announced (`effectAnnouncement`) and whether a held joker
  absorbs it (`isAbsorbedByJoker`). The engine's field activation is therefore branch-free over
  kinds - a new field kind is again just a new constant.

### No magic values

* `GameConfig` is the single point of truth for every tunable value: board size, special field
  counts, player limits, dice range, effect strengths. Changing a rule parameter is a one-line
  change.
* `Messages` (game output) and `Errors` (validation texts) centralize every string template; both
  implement the shared `MessageTemplate` interface that provides the `with(args...)` rendering.
  No string literals in the game logic, and a natural seam for localization.

### Determinism and testability

* Randomness is injected: the engine takes a `BoardFactory` (functional interface) and a `Random`
  via a package-private constructor. Tests inject fixed layouts and a `ScriptedRandom` to pin
  down every effect type deterministically; production uses the public no-arg constructor with
  real randomness. No global state, no static mutability.

### Strong typing

* Enums (`GameState`, `FieldKind`, `BonusType`, `TrapType`) instead of strings or ints for all
  domain concepts; `Optional<FieldKind>` instead of null for standard fields.
* The boxed `Integer` parameters required by the API are validated and unboxed once at the
  boundary; everything inside the engine works with primitives and non-null references.

## Tests

46 JUnit 5 + AssertJ tests cover the board distribution, player state, engine lifecycle and
validation, turn rotation, every bonus and trap type (including no-chaining, clamping at the
start, joker consumption, skip-round bookkeeping and win-by-push), win semantics, and a full
seeded end-to-end game. Run with `mvn test`.

## Quality toolchain

All bound to `mvn verify` and enforced in CI (versions pinned to the last JDK 8 compatible
releases): Spotless (import order, unused imports), SpotBugs, PMD + CPD, Error Prone (via a
JDK 8 activated profile), ArchUnit and an `.editorconfig` baseline.
