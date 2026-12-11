#!/usr/bin/env bash
# ==============================================================================
# SCRIPT: run_jmh.sh
# SCOPO: Esegue un singolo microbenchmark JMH e genera i metadati hardware.
# USO:   ./JMH/run_jmh.sh <benchmark_class> <base-output-dir>
# ==============================================================================
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
JMH_JAR="$PROJECT_ROOT/target/benchmarks.jar"

if [ -z "$1" ] || [ -z "$2" ]; then
  echo "Errore: Parametri mancanti."
  echo "Uso: ./JMH/run_jmh.sh <benchmark_class> <base-output-dir>"
  exit 1
fi

BENCHMARK_CLASS="$1"
BENCH_NAME="${BENCHMARK_CLASS##*.}"
BASE_OUTPUT_DIR="$2"
OUTPUT_DIR="$BASE_OUTPUT_DIR/$BENCH_NAME"

mkdir -p "$OUTPUT_DIR"

if [ ! -f "$JMH_JAR" ]; then
  echo "Errore: JAR dei benchmark non trovato in: $JMH_JAR"
  echo "Ricordati di compilare con: mvn clean package -P jmh -DskipTests"
  exit 1
fi

META_FILE="$OUTPUT_DIR/metadata.txt"
RESULTS_FILE="$OUTPUT_DIR/results.json"
STDOUT_FILE="$OUTPUT_DIR/jmh.log"

# Raccoglie i metadati (fix per Ubuntu in italiano)
CPU_MODEL=$(lscpu | grep -E "Model name|Nome modello" | sed -E 's/(Model name|Nome modello):\s*//')
CPU_CORES=$(nproc)
TOTAL_MEM=$(free -h | awk '/Mem:/ {print $2}')
OS_INFO=$(uname -a)
JAVA_VERSION=$(java -version 2>&1 | head -n 1)

echo "Avvio JMH per: $BENCH_NAME..."
START_TIME=$(date +"%Y-%m-%d %H:%M:%S")

# Esecuzione di JMH
java -cp "$JMH_JAR" org.openjdk.jmh.Main "$BENCHMARK_CLASS" \
  -rf json -rff "$RESULTS_FILE" | tee "$STDOUT_FILE"

END_TIME=$(date +"%Y-%m-%d %H:%M:%S")

# Salvataggio Metadati
{
  echo "System Metadata"
  echo "-------------------------"
  echo "CPU Model:      $CPU_MODEL"
  echo "CPU Cores:      $CPU_CORES"
  echo "Total Memory:   $TOTAL_MEM"
  echo "OS:             $OS_INFO"
  echo "Java Version:   $JAVA_VERSION"
  echo ""
  echo "JMH Benchmark Metadata"
  echo "-------------------------"
  echo "Benchmark class: $BENCHMARK_CLASS"
  echo "Start time:      $START_TIME"
  echo "End time:        $END_TIME"
} > "$META_FILE"

echo "Completato. Report in: $OUTPUT_DIR"