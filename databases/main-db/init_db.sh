#!/bin/bash
set -e

if [ -z "$POSTGRES_USER" ] || [ -z "$POSTGRES_PASSWORD" ] || [ -z "$POSTGRES_DB" ] || [ -z "$POSTGRES_USER_TEST" ] || [ -z "$POSTGRES_TEST_DB" ]; then
  echo "ERROR: One or more environment variables are not set."
  echo "Please set POSTGRES_USER, POSTGRES_PASSWORD, POSTGRES_DB, POSTGRES_USER_TEST, and POSTGRES_TEST_DB."
  exit 1
fi

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres <<EOSQL
CREATE ROLE $POSTGRES_USER_TEST WITH LOGIN PASSWORD '$POSTGRES_PASSWORD';
CREATE DATABASE $POSTGRES_TEST_DB OWNER $POSTGRES_USER_TEST;
EOSQL