#!/bin/bash
set -e

echo "Checking databases..."

for DB in fcm_identify fcm_notification fcm_club fcm_event fcm_post
do
  if ! psql -U "$POSTGRES_USER" -tAc "SELECT 1 FROM pg_database WHERE datname='${DB}'" | grep -q 1; then
    echo "Creating database: $DB"
    psql -U "$POSTGRES_USER" -c "CREATE DATABASE ${DB};"
  else
    echo "Database $DB already exists."
  fi
done

echo "Database check finished."