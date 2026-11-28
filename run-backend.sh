#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
set -a; source .env; set +a
export DB_PASSWORD="$POSTGRES_PASSWORD"

cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
