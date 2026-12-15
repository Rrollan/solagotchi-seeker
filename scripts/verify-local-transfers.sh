#!/usr/bin/env bash
# From the repository root with solders 0.29.0 in an active virtual environment.
# The deterministic keys are public test vectors. Never fund them.
set -euo pipefail
export LOCAL_TEST_BLOCKHASH
LOCAL_TEST_BLOCKHASH=$(python3 -c 'from solders.litesvm import LiteSVM; print(LiteSVM().latest_blockhash())')
./gradlew --no-build-cache :app:testDebugUnitTest --rerun-tasks --tests '*PayWireTest' --tests '*PocketTest'
python3 scripts/verify-local-transfers.py
