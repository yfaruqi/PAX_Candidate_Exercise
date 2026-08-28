# Environment Promotion Engine

A REST service that manages the lifecycle of identity platform configurations across multiple
environments (e.g. dev, staging, production). Given a source environment and a target
environment, the service can capture a point-in-time snapshot of either environment's
configuration and compute an ordered promotion plan — a sequence of operations that, when
applied to the target, will make it identical to the source.

You are encouraged to use AI coding tools throughout this exercise.

---

## Domain model

An environment contains four types of entity:

| Entity type | Fields | Depends on |
|---|---|---|
| `Application` | `id`, `name`, `type`, `protocol` | — |
| `Connection` | `id`, `name`, `connectorId` | — |
| `AuthenticationPolicy` | `id`, `name`, `applicationIds` | Applications (via `applicationIds`) |
| `Flow` | `id`, `name`, `connectionIds` | Connections (via `connectionIds`) |

`AuthenticationPolicy` and `Flow` are **dependent** entities: they reference other entities
by ID and cannot exist without them.

### Variables

An environment can declare a `variables` map of key/value string pairs. Entity string fields
may contain `${variableName}` placeholders that are resolved at promotion time. This lets the
same logical configuration exist across environments while allowing environment-specific values
(connector IDs, URLs, etc.) to differ.

The available environments and their configurations are defined in `resources/environments.json`.

---

## REST API

### POST /snapshot

Captures the current configuration of an environment.

```shell
curl --location --request POST 'http://localhost:8080/snapshot' \
  --header 'Content-Type: application/json' \
  --data-raw '{"environmentId": "env-dev"}'
```

Example response:
```json
{
  "environmentId": "env-dev",
  "variables": { "authConnectorId": "pingOneAuth-dev-connector" },
  "applications": [
    { "id": "app-1", "name": "Customer Portal", "type": "WEB_APP", "protocol": "OPENID_CONNECT" }
  ],
  "connections": [
    { "id": "conn-1", "name": "PingOne Auth", "connectorId": "${authConnectorId}" }
  ],
  "authenticationPolicies": [...],
  "flows": [...]
}
```

### POST /promote

Computes an ordered promotion plan from a source environment to a target environment.

```shell
curl --location --request POST 'http://localhost:8080/promote' \
  --header 'Content-Type: application/json' \
  --data-raw '{"sourceEnvironmentId": "env-dev", "targetEnvironmentId": "env-prod"}'
```

Example response:
```json
{
  "sourceEnvironmentId": "env-dev",
  "targetEnvironmentId": "env-prod",
  "operations": [
    { "operationType": "CREATE", "entityType": "APPLICATION",           "entityId": "app-3",    "payload": { ... }, "similarityScore": null   },
    { "operationType": "UPDATE", "entityType": "APPLICATION",           "entityId": "app-2",    "payload": { ... }, "similarityScore": 0.5    },
    { "operationType": "CREATE", "entityType": "AUTHENTICATION_POLICY", "entityId": "policy-2", "payload": { ... }, "similarityScore": null   },
    { "operationType": "DELETE", "entityType": "AUTHENTICATION_POLICY", "entityId": "policy-3", "payload": null,    "similarityScore": null   },
    { "operationType": "DELETE", "entityType": "APPLICATION",           "entityId": "app-4",    "payload": null,    "similarityScore": null   }
  ]
}
```

Each operation is one of:

- `CREATE` — entity exists in source but not in target
- `UPDATE` — entity exists in both environments but their resolved configurations differ
- `DELETE` — entity exists in target but not in source

**The order of operations matters.** Because some entities depend on others, the plan must be
sequenced correctly.

---

## What needs to be implemented

Four service classes have stub implementations that throw `UnsupportedOperationException`.
Implement them in the order listed below — each builds on the previous.

### 1. `SnapshotServiceImpl.snapshot(String environmentId)`

Load the environment from `EnvironmentRepository` and return a fully populated `Snapshot`.

- Throw `IllegalArgumentException` if the environment does not exist.
- Populate `snapshot.variables` from the environment's variable map.
- Consider that `snapshot()` may be called multiple times for the same environment within a
  single workflow. What is the cost of calling the repository repeatedly, and how can you
  avoid it?

### 2. `VariableSubstitutionServiceImpl`

Implement the four `resolve()` methods. Each method must return a **new** entity instance (do
not mutate the original) where `${key}` placeholders in string configuration fields are
replaced by the corresponding value from the supplied variables map.

- If a placeholder has no matching key in the map, leave it unchanged.
- Entity IDs are primary keys and must **never** be substituted.
- `applicationIds` and `connectionIds` are entity references, not configuration fields —
  do not substitute them.

### 3. `EntitySimilarityScorerImpl`

Implement the four `score()` methods. Return a value in **[0.0, 1.0]** computed as:

```
score = (sum of weights for matching attributes) / (sum of all attribute weights)
```

The id field is excluded. Attribute weights per entity type:

| Entity | Attribute | Weight |
|---|---|---|
| Application | name | 3 |
| Application | type | 2 |
| Application | protocol | 1 |
| Connection | name | 3 |
| Connection | connectorId | 1 |
| AuthenticationPolicy | name | 3 |
| AuthenticationPolicy | applicationIds | 1 |
| Flow | name | 3 |
| Flow | connectionIds | 1 |

Example — Application where name and type match but protocol differs:
- matched = 3 (name) + 2 (type) = 5
- total   = 3 + 2 + 1 = 6
- score   = 5.0 / 6.0 ≈ 0.833

### 4. `PromotionPlanServiceImpl.buildPromotionPlan(String sourceEnvironmentId, String targetEnvironmentId)`

Snapshot both environments and produce a `PromotionPlan` with an ordered list of
`PromotionOperation` objects.

**Variable resolution:** for each source entity, resolve `${variable}` placeholders using
the **target** environment's variables before comparing. This prevents spurious UPDATE
operations for attributes that are logically the same across environments but stored under
different literal values in each env.

**Diff logic:** compare the resolved source entities against the target:
- `CREATE` — resolved entity exists in source but not in target (matched by id)
- `UPDATE` — resolved entity exists in both but they differ (full equality check)
- `DELETE` — entity exists in target but not in source (matched by id)

**Similarity scores:** for UPDATE operations, compute a score via `EntitySimilarityScorer`
(pass the resolved source entity and the target entity). Store it on the `PromotionOperation`.
CREATE and DELETE operations must have `null` `similarityScore`.

**Operation ordering:**
- For `CREATE` and `UPDATE`: independent entities (`Application`, `Connection`) before
  dependent entities (`AuthenticationPolicy`, `Flow`)
- For `DELETE`: dependent entities (`AuthenticationPolicy`, `Flow`) before the entities
  they reference (`Application`, `Connection`)

---

## Running the application

```shell
mvn clean spring-boot:run
```

## Running the tests

```shell
mvn test
```

The two controller tests (`SnapshotControllerTest`, `PromotionControllerTest`) pass
immediately — they mock the service layer and verify HTTP wiring. The remaining 60 tests
cover the four service implementations and will pass once you complete them.

A summary of which tests cover each task:

| Tests | Requires |
|---|---|
| `SnapshotServiceTest` (10 tests) | `SnapshotServiceImpl` |
| `VariableSubstitutionServiceTest` (14 tests) | `VariableSubstitutionServiceImpl` |
| `EntitySimilarityScorerTest` (14 tests) | `EntitySimilarityScorerImpl` |
| `PromotionPlanServiceTest` (22 tests) | All four implementations |
