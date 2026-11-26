#!/usr/bin/env bash
cd "$(dirname "$0")"
[ -f logs/pids ] && while read -r p; do pkill -P "$p" 2>/dev/null; kill "$p" 2>/dev/null; done < logs/pids
docker compose down
