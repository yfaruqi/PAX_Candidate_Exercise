# Repository Guidelines

## Project Structure & Module Organization

This Maven/Spring Boot service promotes identity-platform configuration between environments. Production code is under `src/main/java/com/ping/envpromotion`:

- `controller/` exposes the `/snapshot` and `/promote` HTTP endpoints.
- `service/` contains the snapshot, substitution, similarity, and promotion-plan logic.
- `model/` defines domain and request/response objects.
- `repository/` loads environment data; `src/main/resources/environments.json` is the sample data source.

Tests mirror the production packages in `src/test/java/com/ping/envpromotion`. Keep generated Maven output in `target/` out of commits.

## Build, Test, and Development Commands

- `mvn test` compiles the project and runs the JUnit test suite.
- `mvn clean test` removes prior build output, then runs a clean verification.
- `mvn clean spring-boot:run` starts the service locally on the configured Spring Boot port (normally `8080`).
- `mvn package` produces the runnable application artifact after tests pass.

Use Java 21, as specified in `pom.xml`. There is no configured standalone formatter or linter; rely on the existing Maven build and IDE Java formatting.

## Coding Style & Naming Conventions

Follow the established Java style: four-space indentation, braces on the declaration line, and one public class per file. Use `PascalCase` for classes, `camelCase` for methods, fields, and local variables, and descriptive service names such as `PromotionPlanServiceImpl`. Keep packages rooted at `com.ping.envpromotion`.

Preserve domain behavior: entity IDs and dependency-reference lists are identifiers, while only documented configuration strings participate in variable resolution. Prefer immutable copies or new model instances when transforming data; do not mutate source snapshots.

## Testing Guidelines

Tests use JUnit Jupiter and Mockito through `spring-boot-starter-test`. Name test classes `*Test` and test methods as behavior statements, e.g. `snapshotThrowsForUnknownEnvironment`. Add focused unit tests beside the affected service or controller, including edge cases such as missing environments, unresolved variables, and dependency ordering. Run `mvn test` before submitting changes.

## Commit & Pull Request Guidelines

The existing history uses short feature-oriented subjects, often referencing an issue tracker (for example, `Feature 2 //reference to Issue tracker`). Write concise imperative subjects that identify the feature or fix and include the relevant issue reference when available.

Pull requests should explain the behavior change, identify affected endpoints or services, link the issue, and state test results. Include request/response examples or screenshots only when HTTP behavior or UI-visible output changes.
