#!/bin/bash
# wait-for-it.sh: 等待服务就绪再启动应用
# 用法: wait-for-it.sh host:port [-t timeout] [-- command args]

set -e

TIMEOUT=60
HOST=""
PORT=""

while [[ $# -gt 0 ]]; do
  case "$1" in
    -t|--timeout)
      TIMEOUT="$2"; shift 2 ;;
    --)
      shift; break ;;
    *)
      HOST="${1%%:*}"
      PORT="${1##*:}"
      shift
      ;;
  esac
done

if [ -z "$HOST" ] || [ -z "$PORT" ]; then
  echo "Usage: wait-for-it.sh host:port [-t timeout] [-- command args]"
  exit 1
fi

echo "Waiting for $HOST:$PORT (timeout ${TIMEOUT}s)..."

START_TIME=$(date +%s)

while :; do
  if echo > "/dev/tcp/$HOST/$PORT" 2>/dev/null; then
    echo "$HOST:$PORT is available"
    break
  fi

  ELAPSED=$(($(date +%s) - START_TIME))
  if [ "$ELAPSED" -ge "$TIMEOUT" ]; then
    echo "Timeout after ${TIMEOUT}s waiting for $HOST:$PORT"
    exit 1
  fi

  sleep 2
done

exec "$@"
