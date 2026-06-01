# Design Decisions

How the service is structured, why, and the assumptions made.

## Guiding idea

Each edit is a small, self contained, stateless rule behind a common interface.
The engine runs every rule against an application and aggregates the results.
This keeps each rule independently understandable and testable, makes adding a
rule a single class change, and makes the whole thing trivially safe under
concurrency.  This is safe because everything is stateless and the rules are
created at runtime with @beans.  This allows for horizontal scaling of hosts
and connections to the api to run without interfering with eachother.

## Rule representation

**Decision: rules are code (one class per rule implementing `EditRule`),
discovered automatically by Spring.**

Each rule is a `@Component`; Spring injects all of them as a `List<EditRule>`
into the `RuleEngine`. Adding a rule means adding a class but it requires no registration, no
change to the engine or controller.

Alternatives considered:

- **Config / DSL-driven rules** (rules expressed in JSON/YAML, interpreted by a
  generic engine). This is the stronger answer to "rules change during the
  year" because rules could change without a redeploy. But it means building and
  testing a small rule interpreter, which is a lot of surface area for the time
  budget and easy to get subtly wrong.  This was suppose to be a quick 2 hour 
  project and long term this would be the smarter choice.  I also wasn't told
  how quickly things would change, so pushing code changes that are easily 
  testable could be valid for rules changes and allow for better SIM/GIT control
  over what decisions were made on rules and better rollbacks.  I also was
  able to catch a lot more edge cases with code.
- **Database-driven rules.** Most dynamic, but needs persistence and admin
  tooling and felt like overkill here.

Code-based rules were chosen because they best satisfy "easy to add a rule" and
"applied consistently," and are the most testable. The clean `EditRule` seam
means the *source* of rules could later change (externalised thresholds first,
then a DSL) without touching the engine. That is the natural next evolution if
non-engineers needed to edit rules, if that is ever a requirment in the future.

## The `EditRule` contract

```java
Optional<Violation> evaluate(FafsaApplication application);
```

- **Returns `Optional`** — empty means "passed" (or "does not apply").
- **Conditional rules fold in naturally.** A rule like "parent income required
  when dependent" returns empty when the student is not dependent. "Does not
  apply" and "passed" are the same outcome: no violation.
- **Rules are stateless and side-effect free.** They only read the application.
  This is what makes order irrelevant and concurrency safe (see Performance).

## Rule conflicts

**Structurally impossible.** Rules only *report* problems; they never *modify*
the application. Two rules therefore cannot contradict each other. The worst
case is two rules flagging the same field, and reporting both is correct.  At least thats
what I saw from the rules or how I reasoned this.   

## Severity and overall status

Violations carry a `Severity` (`ERROR` or `WARNING`). `success` is `true` only
when there are no `ERROR`s; warnings are reported but do not fail the
application. All seven rules are `ERROR`s today because none seem like `WARNING` to me.

## One violation per rule

A rule returns at most one violation. A rule guarding several fields (e.g.
spouse info) checks them in priority order and reports the first problem.

Trade-off: an applicant missing several fields fixes them over multiple rounds.
Returning `List<Violation>` per rule would report all gaps at once; most rules
produce 0–1 violations, so the simpler contract was kept.

## Normalization philosophy: judge the value, not the formatting

Input is normalized before validation, so rules judge the value, not its
formatting:

- SSN: spaces and hyphens stripped, so `123-45-6789` is accepted.
- Marital and dependency status: case-insensitive and trimmed.
- State code: trimmed and upper-cased, so `ca` is accepted.

I would need to talk to the customer/PM more about what we expected from this, but I decided to 
be more broad since I was thinking of multiple apis using this and these usually are standard and
ok.

## Presence vs value, and required-field decisions

I had to add some required fields that aren't technically in the required rules.  By
default everything is nullable but some things felt they needed to be requried.

## Performance and scaling

- Rules and the engine are Spring singletons, created once at startup.
- They are stateless, so concurrent requests share no mutable state and need no
  locks.

## Testability

The age rule depends on "today." A `java.time.Clock` is injected — the system
clock in production, a fixed clock in tests — so the age boundary (passes on the
14th birthday, fails the day before) is deterministic and not a pain to code.

Also made a unit test for each rule to catch edge cases.

## Observability and privacy

- **Metrics** (Micrometer/Actuator): applications counted by outcome, violations
  tallied by rule, and evaluation timed. See the README for endpoint names.
- **Logging**: request receipt and outcome (violation count and rule ids).
- **PII**: the application payload contains SSN, date of birth and names and is
  deliberately never logged since this is sensitive info.

## Data model

- **Immutable Java `record`s** for the request payload and result types: concise,
  immutable, and deserialized natively by Jackson.
- **`BigDecimal`** for income (monetary amounts; exact comparison via
  `compareTo`, so `0` vs `0.00` does not matter).
- **`LocalDate`** for date of birth.
- **Nullable fields** so "missing" is distinguishable from "present but invalid"
  when rules evaluate.

## Assumptions

- SSN is validated as nine digits after stripping separators; full SSN issuance
  rules (area/group/serial validity) are out of scope.
- The valid state set is the full FAFSA code list: 50 states, DC, territories
  and freely associated states, and military (APO/FPO) codes.  Felt like a lot of military
  apply with the GI bill
- That if they are dependent parents MUST have an income.  But students don't need an
income either way since they could not be working.

## Possible extensions

- Externalise rule thresholds (e.g. minimum age) to configuration, then a DSL.
- Broaden the contract to `List<Violation>` per rule if multi-gap reporting is
  wanted.  Right now we kind of cram multiple things into a rule for errors, but
  it makes sense for the time limitations and not creating too many rules
- Determine a rule that COULD be a warning.  Right now, these all seem like pretty
big errors to applications.  I would need to talk to business more on which ones
they actually think are warnings.
- Normalize input once at the edge rather than per rule.  I am inferring a bad user
to this system and handling lots of bad data on the application
- A batch endpoint for validating many applications in one call.  Right now that seems unlikely since this is pretty easy to scale and not that large for the data and processing.

## Time spent

1.5 hours
