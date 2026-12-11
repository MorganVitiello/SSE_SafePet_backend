#!/usr/bin/env bash
# ==============================================================================
# SCRIPT: run_all_jmh.sh
# SCOPO: Esegue l'intera suite di benchmark con pause termiche di 10s.
# ==============================================================================
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
OUT_BASE="${1:-$PROJECT_ROOT/sse-reports/baseline/jmh}"

chmod +x "$SCRIPT_DIR/run_jmh.sh"

BENCHMARKS=(
    "it.safepet.backend.JwtUtilBenchmark"
    "it.safepet.backend.JwtAuthFilterBenchmark"
    "it.safepet.backend.CodeGenBenchmark"
    "it.safepet.backend.GeoAndOrariClinicheBenchmark"
    "it.safepet.backend.CartellaClinicaMapperBenchmark"
    "it.safepet.backend.LibrettoPetHtmlBuilderBenchmark"
)

echo "====================================================="
echo " AVVIO SUITE MICROBENCHMARK JMH - SAFEPET"
echo " Output: $OUT_BASE"
echo "====================================================="

for BENCH in "${BENCHMARKS[@]}"; do
    echo -e "\n--- Esecuzione: $BENCH ---"
    "$SCRIPT_DIR/run_jmh.sh" "$BENCH" "$OUT_BASE"
    echo "Pausa raffreddamento CPU (10s)..."
    sleep 10
done

echo "SUITE COMPLETATA CON SUCCESSO!"