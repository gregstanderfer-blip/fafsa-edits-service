# FAFSA Edit Rule Processor

A small Spring Boot service that applies validation rules ("edits") to FAFSA
application data and reports any violations. Submit an application over HTTP and
the service runs every configured edit rule against it, returning the full list
of problems in a single response.

## Tech stack

- **Java 21**
- **Spring Boot 4.0.6** (Spring Web MVC)
- **Maven** (via the bundled wrapper, `./mvnw`)
- **JUnit 5** + Spring MockMvc + AssertJ for tests

## Prerequisites

You need a **JDK 21**. Verify with:

```bash
java -version
```

If your default `java` is an older version, point the build at a JDK 21
explicitly via `JAVA_HOME`. For example, with a Homebrew install on macOS:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
```

(You can prefix any single command with `JAVA_HOME=... ` instead of exporting it.)

## Build

```bash
./mvnw clean package
```

## Test

```bash
./mvnw test
```

This runs the full suite: a unit test per edit rule (covering boundaries and
edge cases) plus end-to-end controller tests, including one that posts a fully
invalid application and asserts every rule fires at once.

## Run

```bash
./mvnw spring-boot:run
```

The service starts on **http://localhost:8080**. Wait for the
`Started FafsaEditsServiceApplication` log line, then `Ctrl+C` to stop.

If you need the explicit JDK, prefix the command:

```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home ./mvnw spring-boot:run
```

## API

### `POST /v1/application`

Accepts a FAFSA application as JSON and returns the validation result.

**Request body**

```json
{
  "studentInfo": {
    "firstName": "Jane",
    "lastName": "Smith",
    "ssn": "123456789",
    "dateOfBirth": "2003-05-15"
  },
  "dependencyStatus": "dependent",
  "maritalStatus": "single",
  "spouseInfo": null,
  "household": { "numberInHousehold": 4, "numberInCollege": 1 },
  "income": { "studentIncome": 5000, "parentIncome": 65000 },
  "stateOfResidence": "CA"
}
```

**Response**

```json
{
  "success": true,
  "violations": []
}
```

`success` is `true` only when there are no `ERROR`-severity violations.
`violations` lists every failed rule, sorted by severity and then rule id.

### Example: a valid application

```bash
curl -s -X POST http://localhost:8080/v1/application \
  -H "Content-Type: application/json" \
  -d '{
    "studentInfo": {"firstName":"Jane","lastName":"Smith","ssn":"123456789","dateOfBirth":"2003-05-15"},
    "dependencyStatus": "dependent",
    "maritalStatus": "single",
    "household": {"numberInHousehold":4,"numberInCollege":1},
    "income": {"studentIncome":5000,"parentIncome":65000},
    "stateOfResidence": "CA"
  }'
```

```json
{ "success": true, "violations": [] }
```

### Example: an invalid application

```bash
curl -s -X POST http://localhost:8080/v1/application \
  -H "Content-Type: application/json" \
  -d '{
    "studentInfo": {"firstName":"John","lastName":"Doe","ssn":"invalid","dateOfBirth":"2015-01-01"},
    "dependencyStatus": "dependent",
    "maritalStatus": "married",
    "household": {"numberInHousehold":2,"numberInCollege":5},
    "income": {"studentIncome":-1000},
    "stateOfResidence": "XX"
  }'
```

```json
{
  "success": false,
  "violations": [
    { "ruleId": "DEPENDENT_PARENT_INCOME", "severity": "ERROR", "message": "Parent income is required when dependency status is dependent." },
    { "ruleId": "HOUSEHOLD", "severity": "ERROR", "message": "Number in college cannot exceed number in household." },
    { "ruleId": "INCOME_NON_NEGATIVE", "severity": "ERROR", "message": "Student income cannot be negative." },
    { "ruleId": "MARITAL_STATUS_SPOUSE", "severity": "ERROR", "message": "Spouse information is required when marital status is married." },
    { "ruleId": "SSN_FORMAT", "severity": "ERROR", "message": "Social Security Number must be exactly 9 digits." },
    { "ruleId": "STATE_CODE", "severity": "ERROR", "message": "State of legal residence must be a valid U.S. state, territory, or military code." },
    { "ruleId": "STUDENT_AGE", "severity": "ERROR", "message": "Student must be at least 14 years old." }
  ]
}
```

## Monitoring

Spring Boot Actuator exposes operational endpoints, including metrics:

```bash
curl -s http://localhost:8080/actuator/metrics/fafsa.applications.validated
curl -s http://localhost:8080/actuator/metrics/fafsa.rule.violations
curl -s http://localhost:8080/actuator/metrics/fafsa.validation.duration
```

| Metric | Type | Tags | Meaning |
|---|---|---|---|
| `fafsa.applications.validated` | counter | `outcome` = valid \| invalid | Applications processed, by outcome |
| `fafsa.rule.violations` | counter | `rule` = rule id | Violations raised, by rule |
| `fafsa.validation.duration` | timer | — | Time to evaluate all rules per request |

The application payload is never logged: it contains PII (SSN, date of birth,
names). Only non-sensitive outcomes (counts and rule ids) are logged.

## Edit rules

| Rule id | Description |
|---|---|
| `STUDENT_AGE` | Student must be at least 14 (date of birth required). |
| `SSN_FORMAT` | Student SSN must be 9 digits (separators are normalized away). |
| `MARITAL_STATUS_SPOUSE` | If married, spouse name and SSN are required. |
| `DEPENDENT_PARENT_INCOME` | If dependent, parent income is required. |
| `INCOME_NON_NEGATIVE` | Income cannot be negative (parent income only for dependents). |
| `STATE_CODE` | State of legal residence must be a valid FAFSA code. |
| `HOUSEHOLD` | Household counts are required and number in college cannot exceed number in household. |

Each rule is a self-contained class implementing `EditRule` and is discovered
automatically by Spring, so adding a rule is just adding one class. See
[DECISIONS.md](DECISIONS.md) for the design rationale and trade-offs.

## Project structure

```
src/main/java/com/gregstanderfer/fafsa_edits_service/
  api/        REST controller and HTTP entry point
  model/      Application request payload (immutable records)
  rules/      EditRule contract, RuleEngine, result types
  rules/edits/ The seven edit rules
  config/     Clock bean (injected for testable age checks)
```
