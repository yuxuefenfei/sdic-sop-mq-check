#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APP_HOME="$(cd "${SCRIPT_DIR}/" && pwd)"

# ======================== Server configuration ======================
# Edit these values on each server, then run this script directly.
# Values passed from the shell still have higher priority, for example:
#   ROCKETMQ_NAME_SERVER=10.0.0.1:9876 ./scripts/start.sh
# ====================================================================

DEFAULT_ROCKETMQ_NAME_SERVER="127.0.0.1:9876"
DEFAULT_JAVA_OPTS=""

# ======================== Runtime configuration =====================
: "${JAVA_BIN:=java}"
if [[ -z "${JAR_FILE:-}" ]]; then
  if [[ -f "${APP_HOME}/target/sdic-sop-mq-check.jar" ]]; then
    JAR_FILE="${APP_HOME}/target/sdic-sop-mq-check.jar"
  elif [[ -f "${APP_HOME}/sdic-sop-mq-check.jar" ]]; then
    JAR_FILE="${APP_HOME}/sdic-sop-mq-check.jar"
  else
    JAR_FILE="${SCRIPT_DIR}/sdic-sop-mq-check.jar"
  fi
fi

: "${ROCKETMQ_NAME_SERVER:=${DEFAULT_ROCKETMQ_NAME_SERVER}}"
: "${JAVA_OPTS:=${DEFAULT_JAVA_OPTS}}"

export ROCKETMQ_NAME_SERVER

if [[ ! -f "${JAR_FILE}" ]]; then
  echo "Jar file not found: ${JAR_FILE}" >&2
  echo "Build it first with: mvn -q -DskipTests package" >&2
  exit 1
fi

echo "Starting sdic-sop-mq-check"
echo "  JAR_FILE=${JAR_FILE}"
echo "  ROCKETMQ_NAME_SERVER=${ROCKETMQ_NAME_SERVER}"

exec "${JAVA_BIN}" ${JAVA_OPTS} -jar "${JAR_FILE}" "$@"
