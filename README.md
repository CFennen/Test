# Spring Boot 4 / Java 25 CI Pipeline Benchmark

Reproduzierbares Multi-Module-Maven-Projekt (**Java 25**, **Spring Boot 4.2.0**, **Maven Wrapper 3.10.2**) zum objektiven Performance-Vergleich von **GitLab CI Runnern** und **GitHub Actions Runnern**.

## Projektstruktur (5 Maven-Module)

- `benchmark-common` – Deterministische CPU- & RAM-Workloads (PBKDF2, SHA-256, Primzahlsieb, Matrixmultiplikation, Sorting, Jackson-3-Serialisierung)
- `benchmark-domain` – 20 Domain-Vertikalen (Models, Request/Summary/Detail-DTOs, Bean Validation, Lombok + MapStruct-Mapper)
- `benchmark-persistence` – 20 JPA-Entities, 20 Spring-Data-Repositories, 20 Entity-Mapper (Hibernate-Metamodel & H2-DDL)
- `benchmark-service` – 20 transaktionale Services + `BenchmarkOrchestrationService`
- `benchmark-app` – Spring Boot 4 WebMVC + Actuator + Fat-JAR (`spring-boot:repackage`) + Integration-Tests (`*IT.java`)

## Gemessene Benchmark-Phasen

Sowohl GitLab CI ([`.gitlab-ci.yml`](.gitlab-ci.yml)) als auch GitHub Actions ([`.github/workflows/ci-benchmark.yml`](.github/workflows/ci-benchmark.yml)) führen identisch [`scripts/benchmark.sh`](scripts/benchmark.sh) aus:

| Phase | Maven-Aufruf | Misst primär |
| :--- | :--- | :--- |
| **1. Dependencies** | `dependency:go-offline` | Netzwerk, Maven-Cache-Hit/Miss |
| **2. Compile** | `-o clean test-compile` | `javac`, Lombok + MapStruct Annotation Processing, kleine Dateien (Disk I/O) |
| **3. Unit-Tests** | `-o test` (Surefire, parallel) | Single-Core vs. Multi-Core CPU & JIT |
| **4. Integration-Tests** | `-o verify` (Failsafe, 4× `@SpringBootTest`, `@DataJpaTest`, `@WebMvcTest`) | Spring-Startup, Hibernate/H2, MockMvc, RAM/GC |
| **5. Package** | `-o package` (`spring-boot:repackage` + JaCoCo) | Disk I/O & JAR-Kompression |

Am Ende jedes Laufs werden Hardware-Infos (CPU, RAM, OS, Java, Runner) sowie eine Markdown-Tabelle und JSON-Datei unter `benchmark-results/` erzeugt (in GitHub Actions zusätzlich direkt als Job-Summary).

## Lokale Ausführung & Parameter

```bash
# Standard (phased, warm cache, parallel)
./scripts/benchmark.sh

# Stärkere Last (Faktor 2)
BENCHMARK_SCALE=2 ./scripts/benchmark.sh

# Single-Core-Vergleich
MAVEN_THREADS=1 JUNIT_PARALLEL=false ./scripts/benchmark.sh

# Ein einziger durchgehender Offline-Build (clean verify)
BENCHMARK_MODE=single ./scripts/benchmark.sh

# Cold Cache (leeres lokales Maven-Repository)
CACHE_MODE=cold ./scripts/benchmark.sh
```

## CI-Pipelines

- **GitLab CI (`.gitlab-ci.yml`):** Nutzt `eclipse-temurin:25-jdk-noble`, `.m2/repository`-Caching und `resource_group: ci-benchmark-runner` (verhindert parallele CPU-Konkurrenz auf demselben Runner). Enthält den Standard-Job `benchmark:warm-parallel` sowie manuelle Jobs für `benchmark:warm-single-core` und `benchmark:cold-cache`.
- **GitHub Actions (`.github/workflows/ci-benchmark.yml`):** Nutzt `ubuntu-latest` + `actions/setup-java@v4` (Temurin 25, Maven-Cache) und unterstützt `workflow_dispatch`-Parameter (`benchmark_mode`, `benchmark_scale`, `cache_mode`, `maven_threads`, `junit_parallel`).
