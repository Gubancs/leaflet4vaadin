#!/usr/bin/env bash
# Retry rate limits and transient repository errors only. Test failures must fail immediately.
set -euo pipefail
log=$(mktemp)
trap 'rm -f "$log"' EXIT
for delay in 10 30 0; do
    if mvn -B -ntp -U clean verify -Pdirectory "$@" 2>&1 | tee "$log"; then exit 0; fi
    if [[ $delay == 0 ]] || ! grep -Eq 'status code: (429|502|503|504)' "$log"; then exit 1; fi
    sleep "$delay"
done
