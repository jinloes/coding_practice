# SWE Interview Prep

A software engineering interview preparation repository in Java covering algorithms and data structures, system design, concurrency, cryptography, and Java platform explorations. Algorithm, data structure, and object-design problems live in the IntelliJ practice plugin (`practice-plugin`); system design pattern guides, reference implementations, and labs live in `system-design`, paired with interactive mock interviews in the System Design Practice plugin (`system-design-plugin`).

## What Is In This Repository

The project is organized as independent Gradle submodules so each topic can evolve separately while still sharing common dependency management and test conventions.

### Algorithm And Data Structure Practice

All algorithm, data structure, and object-design problems live in the IntelliJ practice plugin under `practice-plugin`. Each exercise is tagged with a topic and difficulty, grouped by technique in study guides, and collected into curated practice tracks. Start with the [DSA Interview Study Guide](practice-plugin/docs/README.md) (45-minute playbook, pattern/complexity cheat sheet, and 4-/8-week study plans) and [practice-plugin/README.md](practice-plugin/README.md).

### Java Platform Modules

- `concurrency` — Java concurrency examples and tests paired with a [Java Concurrency & Multithreading Study Guide](concurrency/README.md) (JMM, locks, lock-free atomics, `CompletableFuture`, virtual threads, and classic interview problems).
- `reflection` — Java reflection API examples and tests.

### Regex Module

- `regex`

This module experiments with regex engines beyond the JDK implementation and includes PCRE2 integration through `pcre4j`.

### Cryptography And Key Management Study Guide

- `cryptography`

A four-week study plan for key management, cryptography, secrets management, and PKI, with JDK-only reference implementations (AES-GCM, HKDF, envelope encryption, an in-memory KMS, Ed25519/X25519, Shamir secret sharing) and tests. Start at [cryptography/README.md](cryptography/README.md).

### System Design Patterns, Reference Code & Labs

- `system-design`

A pattern-first system design study guide (`docs/foundations.md`, `docs/interview-playbook.md`, 13 composable pattern deep-dives, and 8 worked post-attempt case studies), JDK-only reference implementations (token-bucket and sliding-window rate limiters, consistent hash ring, circuit breaker, transactional outbox + idempotent inbox, fenced leadership leases, and orchestrated sagas), and a Docker Compose PostgreSQL/Debezium/Kafka/Elasticsearch Change Data Capture lab (`labs/change-data-capture/`). Start at [system-design/README.md](system-design/README.md).

### System Design Interview Practice

- `system-design-plugin`

All system design interview problems live in the standalone JetBrains plugin under `system-design-plugin`. It presents original problems, lets you answer with an Excalidraw diagram and notes, and grades your answer like an interviewer through your own GitHub Copilot CLI. See [system-design-plugin/README.md](system-design-plugin/README.md).

## Tech Stack

- Java 17 for most root modules
- Java 21 for `regex`
- Java 25 toolchain for `practice-plugin` and `system-design-plugin` (and for the root Gradle daemon)
- Gradle 9.3.1 multi-module + composite build (`includeBuild`)
- JUnit Jupiter and AssertJ for tests

## Build And Test

Open the repository root in IntelliJ IDEA (using JDK 25 as the Gradle JVM) to work across all modules and both plugins in a single window, with shared sandbox run configurations in `.run/`.

Run commands from the repository root with `./gradlew`:

```bash
./gradlew check
./gradlew :regex:test
./gradlew :regex:test --tests "com.jinloes.regex.PCRE2EngineTest"
./gradlew :practice-plugin:test -Pfast
./gradlew :practice-plugin:check
python3 practice-plugin/scripts/catalog_tool.py validate
./gradlew :system-design-plugin:check
```

The **Root Modules** CI workflow covers root-module, root-build, and wrapper
changes on pull requests and pushes to main/master. Its local equivalent is:

```bash
bash ./gradlew :concurrency:check :cryptography:check :reflection:check :regex:check :system-design:check --no-daemon --console=plain
```

Use JDK 25 and a working native PCRE2 library; Ubuntu CI installs
`libpcre2-8-0`. The two standalone plugin workflows remain separate.

## Notes About `regex`

- Uses `pcre4j` with the JNA backend
- On macOS, tests expect `libpcre2-8.dylib` from Homebrew; Linux and Windows
  also require a compatible native PCRE2 library available to JNA.
- `checkPcre2` provisions Homebrew PCRE2 only on macOS. Skipping native tests
  is not equivalent to passing the root-module CI gate.

## IntelliJ Practice Plugin

[`practice-plugin/`](practice-plugin/README.md) is an isolated IntelliJ IDEA
plugin build included in root `settings.gradle` via `includeBuild("practice-plugin")`.
It presents problems, study guides, curated tracks, and hints, creates durable
managed Java attempts that work from any open project, supports local
correctness checks, complexity probes, native debugging, saved progress, and an
opt-in post-submission AI Coach powered by the user's Copilot CLI. Existing
plugin-created practice projects can be imported without changing their files.
Run it from root (`./gradlew :practice-plugin:runIde` or the shared **Algorithm
Practice Sandbox (runIde)** configuration) or standalone from `practice-plugin/`.

## System Design Practice Plugin

[`system-design-plugin/`](system-design-plugin/README.md) is an isolated
JetBrains plugin build included in root `settings.gradle` via
`includeBuild("system-design-plugin")`. It works in any JetBrains IDE with JCEF,
stores durable attempts (an Excalidraw diagram plus `notes.md`), and requests
interviewer-style feedback through the user's installed Copilot CLI with every
tool disabled. Run it from root (`./gradlew :system-design-plugin:runLocalIde`
or the shared **System Design Sandbox (runLocalIde)** configuration) or standalone from
`system-design-plugin/`.

## Project Layout

- Root `build.gradle` centralizes shared dependency management and test configuration for root submodules
- Root `gradle/libs.versions.toml` centralizes shared dependency and plugin versions for `practice-plugin` and `system-design-plugin`
- Root `settings.gradle` defines the root submodules and links `practice-plugin` and `system-design-plugin` via `includeBuild`
- Root `.run/` provides shared IntelliJ Gradle sandbox run configurations for both plugins
- Each module owns its own source and test code under `src/main/java` and `src/test/java`
