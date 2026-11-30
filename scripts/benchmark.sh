#!/usr/bin/env bash
set -euo pipefail

# ---------------------------------------------------------------------------
# Reproducible Maven CI Benchmark Runner (GitLab CI, GitHub Actions, Local)
# ---------------------------------------------------------------------------
BENCHMARK_MODE="${BENCHMARK_MODE:-phased}"          # phased | single
BENCHMARK_SCALE="${BENCHMARK_SCALE:-1}"             # integer >= 1
MAVEN_THREADS="${MAVEN_THREADS:-1C}"                # e.g. 1C, 2, 1
JUNIT_PARALLEL="${JUNIT_PARALLEL:-true}"            # true | false
CACHE_MODE="${CACHE_MODE:-warm}"                    # warm | cold
MAVEN_REPO_LOCAL="${MAVEN_REPO_LOCAL:-}"            # optional custom .m2 path
OUTPUT_DIR="${OUTPUT_DIR:-benchmark-results}"
RUN_LABEL="${RUN_LABEL:-default}"

mkdir -p "${OUTPUT_DIR}"

now_ms() {
  if date +%s%3N 2>/dev/null | grep -Eq '^[0-9]{13,}$'; then
    date +%s%3N
  elif command -v python3 >/dev/null 2>&1; then
    python3 -c 'import time; print(int(time.time() * 1000))'
  else
    echo "$(($(date +%s) * 1000))"
  fi
}

fmt_sec() {
  local ms="$1"
  awk -v ms="${ms}" 'BEGIN { printf "%.2f", ms / 1000.0 }'
}

detect_env() {
  OS_NAME="$(uname -s) $(uname -m)"
  if command -v nproc >/dev/null 2>&1; then
    CPU_CORES="$(nproc)"
  elif command -v sysctl >/dev/null 2>&1; then
    CPU_CORES="$(sysctl -n hw.ncpu 2>/dev/null || echo unknown)"
  else
    CPU_CORES="unknown"
  fi

  if [ -r /proc/cpuinfo ]; then
    CPU_MODEL="$(awk -F: '/model name|Hardware/ {gsub(/^[ \t]+/, "", $2); print $2; exit}' /proc/cpuinfo)"
  elif command -v sysctl >/dev/null 2>&1; then
    CPU_MODEL="$(sysctl -n machdep.cpu.brand_string 2>/dev/null || echo unknown)"
  else
    CPU_MODEL="unknown"
  fi
  CPU_MODEL="${CPU_MODEL:-unknown}"

  if [ -r /proc/meminfo ]; then
    RAM_GB="$(awk '/MemTotal/ { printf "%.1f GiB", $2 / 1024 / 1024 }' /proc/meminfo)"
  elif command -v sysctl >/dev/null 2>&1; then
    RAM_GB="$(sysctl -n hw.memsize 2>/dev/null | awk '{ printf "%.1f GiB", $1 / 1024 / 1024 / 1024 }')"
  else
    RAM_GB="unknown"
  fi

  JAVA_VER="$(java -version 2>&1 | head -n 1 | tr -d '\r')"

  if [ -n "${GITLAB_CI:-}" ]; then
    CI_PLATFORM="GitLab CI"
    RUNNER_NAME="${CI_RUNNER_DESCRIPTION:-${CI_RUNNER_ID:-unknown}}"
  elif [ -n "${GITHUB_ACTIONS:-}" ]; then
    CI_PLATFORM="GitHub Actions"
    RUNNER_NAME="${RUNNER_NAME:-${ImageOS:-unknown}}"
  else
    CI_PLATFORM="Local"
    RUNNER_NAME="$(hostname)"
  fi
}

MVN_BASE_ARGS=("-B" "--no-transfer-progress")
if [ -n "${MAVEN_REPO_LOCAL}" ]; then
  if [ "${CACHE_MODE}" = "cold" ]; then
    rm -rf "${MAVEN_REPO_LOCAL}"
  fi
  mkdir -p "${MAVEN_REPO_LOCAL}"
  MVN_BASE_ARGS+=("-Dmaven.repo.local=${MAVEN_REPO_LOCAL}")
elif [ "${CACHE_MODE}" = "cold" ]; then
  TEMP_REPO="${OUTPUT_DIR}/cold-m2-repo"
  rm -rf "${TEMP_REPO}"
  mkdir -p "${TEMP_REPO}"
  MVN_BASE_ARGS+=("-Dmaven.repo.local=${TEMP_REPO}")
fi

run_phase() {
  local phase_name="$1"
  shift
  echo ""
  echo "========================================================================"
  echo "[BENCHMARK] Phase: ${phase_name}"
  echo "[BENCHMARK] Cmd:   $*"
  echo "========================================================================"
  local start_ms end_ms elapsed_ms
  start_ms="$(now_ms)"
  "$@"
  end_ms="$(now_ms)"
  elapsed_ms=$((end_ms - start_ms))
  echo "[BENCHMARK] Completed '${phase_name}' in $(fmt_sec "${elapsed_ms}")s (${elapsed_ms} ms)"
  LAST_PHASE_MS="${elapsed_ms}"
}

detect_env

echo "========================================================================"
echo "Spring Boot 4 / Java 25 CI Pipeline Benchmark"
echo "------------------------------------------------------------------------"
echo "Platform:       ${CI_PLATFORM} (${RUNNER_NAME})"
echo "OS / Arch:      ${OS_NAME}"
echo "CPU:            ${CPU_CORES} cores (${CPU_MODEL})"
echo "RAM:            ${RAM_GB}"
echo "Java:           ${JAVA_VER}"
echo "Mode:           ${BENCHMARK_MODE} | Cache: ${CACHE_MODE} | Scale: ${BENCHMARK_SCALE}"
echo "Maven Threads:  ${MAVEN_THREADS} | JUnit Parallel: ${JUNIT_PARALLEL}"
echo "========================================================================"

TOTAL_START_MS="$(now_ms)"

# Phase 1: Resolve all external dependencies & Maven plugins (online)
run_phase "1_dependencies" \
  ./mvnw "${MVN_BASE_ARGS[@]}" \
  dependency:go-offline -DexcludeReactor=true -DexcludeGroupIds=com.benchmark
DEPS_MS="${LAST_PHASE_MS}"

COMPILE_MS=0
UNIT_TEST_MS=0
INTEGRATION_TEST_MS=0
PACKAGE_MS=0
SINGLE_PASS_MS=0

if [ "${BENCHMARK_MODE}" = "single" ]; then
  run_phase "2_clean_verify" \
    ./mvnw "${MVN_BASE_ARGS[@]}" -o -T "${MAVEN_THREADS}" \
    clean verify \
    "-Dbenchmark.scale=${BENCHMARK_SCALE}" \
    "-Dbenchmark.junit.parallel=${JUNIT_PARALLEL}"
  SINGLE_PASS_MS="${LAST_PHASE_MS}"
  OFFLINE_BUILD_MS="${SINGLE_PASS_MS}"
else
  # Phase 2: Clean + Compile + Annotation Processing (Lombok + MapStruct)
  run_phase "2_compile" \
    ./mvnw "${MVN_BASE_ARGS[@]}" -o -T "${MAVEN_THREADS}" \
    clean test-compile
  COMPILE_MS="${LAST_PHASE_MS}"

  # Phase 3: Unit Tests (Deterministic CPU workloads, Surefire)
  run_phase "3_unit_tests" \
    ./mvnw "${MVN_BASE_ARGS[@]}" -o -T "${MAVEN_THREADS}" \
    test \
    -Dmaven.compiler.skip=true \
    -DskipITs=true \
    "-Dbenchmark.scale=${BENCHMARK_SCALE}" \
    "-Dbenchmark.junit.parallel=${JUNIT_PARALLEL}"
  UNIT_TEST_MS="${LAST_PHASE_MS}"

  # Phase 4: Integration Tests (Spring Boot Contexts, Hibernate/H2, MockMvc, Failsafe)
  run_phase "4_integration_tests" \
    ./mvnw "${MVN_BASE_ARGS[@]}" -o \
    verify \
    -Dmaven.compiler.skip=true \
    -DskipUTs=true \
    -Dspring-boot.repackage.skip=true \
    -Djacoco.skip=true \
    "-Dbenchmark.scale=${BENCHMARK_SCALE}"
  INTEGRATION_TEST_MS="${LAST_PHASE_MS}"

  # Phase 5: Package Fat JAR + JaCoCo Reports (Disk I/O + Compression)
  run_phase "5_package" \
    ./mvnw "${MVN_BASE_ARGS[@]}" -o \
    package \
    -Dmaven.compiler.skip=true \
    -DskipUTs=true \
    -DskipITs=true
  PACKAGE_MS="${LAST_PHASE_MS}"

  OFFLINE_BUILD_MS=$((COMPILE_MS + UNIT_TEST_MS + INTEGRATION_TEST_MS + PACKAGE_MS))
fi

TOTAL_END_MS="$(now_ms)"
TOTAL_MS=$((TOTAL_END_MS - TOTAL_START_MS))

FAT_JAR_SIZE="n/a"
if [ -f benchmark-app/target/benchmark-app-1.0.0-SNAPSHOT.jar ]; then
  FAT_JAR_SIZE="$(du -h benchmark-app/target/benchmark-app-1.0.0-SNAPSHOT.jar | awk '{print $1}')"
fi

SUMMARY_MD="${OUTPUT_DIR}/summary-${RUN_LABEL}.md"
SUMMARY_JSON="${OUTPUT_DIR}/summary-${RUN_LABEL}.json"

{
  echo "### CI Pipeline Benchmark Results (\`${RUN_LABEL}\`)"
  echo ""
  echo "| Environment | Value |"
  echo "| :--- | :--- |"
  echo "| Platform / Runner | ${CI_PLATFORM} (\`${RUNNER_NAME}\`) |"
  echo "| OS / Architecture | ${OS_NAME} |"
  echo "| CPU | ${CPU_CORES} cores (${CPU_MODEL}) |"
  echo "| RAM | ${RAM_GB} |"
  echo "| Java | \`${JAVA_VER}\` |"
  echo "| Config | mode=\`${BENCHMARK_MODE}\`, cache=\`${CACHE_MODE}\`, scale=\`${BENCHMARK_SCALE}\`, threads=\`${MAVEN_THREADS}\`, junitParallel=\`${JUNIT_PARALLEL}\` |"
  echo "| Fat JAR Size | ${FAT_JAR_SIZE} |"
  echo ""
  echo "| Phase | Duration (s) | Duration (ms) |"
  echo "| :--- | ---: | ---: |"
  echo "| 1. Dependencies (\`go-offline\`) | $(fmt_sec "${DEPS_MS}") | ${DEPS_MS} |"
  if [ "${BENCHMARK_MODE}" = "single" ]; then
    echo "| 2. Offline \`clean verify\` | $(fmt_sec "${SINGLE_PASS_MS}") | ${SINGLE_PASS_MS} |"
  else
    echo "| 2. Compile + Lombok/MapStruct | $(fmt_sec "${COMPILE_MS}") | ${COMPILE_MS} |"
    echo "| 3. Unit Tests (CPU) | $(fmt_sec "${UNIT_TEST_MS}") | ${UNIT_TEST_MS} |"
    echo "| 4. Integration Tests (Spring + JPA + MVC) | $(fmt_sec "${INTEGRATION_TEST_MS}") | ${INTEGRATION_TEST_MS} |"
    echo "| 5. Package (Fat JAR + JaCoCo) | $(fmt_sec "${PACKAGE_MS}") | ${PACKAGE_MS} |"
  fi
  echo "| **Offline Build Subtotal** | **$(fmt_sec "${OFFLINE_BUILD_MS}")** | **${OFFLINE_BUILD_MS}** |"
  echo "| **Total Wall Time** | **$(fmt_sec "${TOTAL_MS}")** | **${TOTAL_MS}** |"
} > "${SUMMARY_MD}"

cat > "${SUMMARY_JSON}" <<EOF
{
  "runLabel": "${RUN_LABEL}",
  "timestampUtc": "$(date -u +"%Y-%m-%dT%H:%M:%SZ")",
  "platform": "${CI_PLATFORM}",
  "runner": "${RUNNER_NAME}",
  "os": "${OS_NAME}",
  "cpuCores": "${CPU_CORES}",
  "cpuModel": "${CPU_MODEL}",
  "ram": "${RAM_GB}",
  "javaVersion": "${JAVA_VER}",
  "config": {
    "mode": "${BENCHMARK_MODE}",
    "cacheMode": "${CACHE_MODE}",
    "scale": ${BENCHMARK_SCALE},
    "mavenThreads": "${MAVEN_THREADS}",
    "junitParallel": ${JUNIT_PARALLEL}
  },
  "fatJarSize": "${FAT_JAR_SIZE}",
  "timingsMs": {
    "dependencies": ${DEPS_MS},
    "compile": ${COMPILE_MS},
    "unitTests": ${UNIT_TEST_MS},
    "integrationTests": ${INTEGRATION_TEST_MS},
    "package": ${PACKAGE_MS},
    "singlePass": ${SINGLE_PASS_MS},
    "offlineBuildTotal": ${OFFLINE_BUILD_MS},
    "wallTotal": ${TOTAL_MS}
  }
}
EOF

echo ""
cat "${SUMMARY_MD}"

if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then
  cat "${SUMMARY_MD}" >> "${GITHUB_STEP_SUMMARY}"
fi
