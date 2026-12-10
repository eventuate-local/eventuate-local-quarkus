#! /bin/bash

# Temporary: runs the second pass of build-and-test-all-mssql.sh, with database IDs, in which
# JdbcEventMetadataIntegrationSyncTest fails in CircleCI, and dumps eventuate.events if it fails.

set -e

export database=mssql
export EVENTUATEDATABASE=mssql
export QUARKUS_PROFILE=mssql
export QUARKUS_TEST_PROFILE=mssql
export EVENTUATE_EVENT_TRACKER_ITERATIONS=160

./gradlew testClasses -Dquarkus.profile=${QUARKUS_PROFILE} -Dquarkus.test.profile=${QUARKUS_PROFILE}

# The second pass of _build-and-test-all.sh, in which the metadata test fails
export USE_DB_ID=true
export EVENTUATE_OUTBOX_ID=1

./gradlew mssqlComposeDown
./gradlew mssqlComposeUp

if ! ./gradlew cleanTest build ; then
  # shellcheck disable=SC2016 # expanded in the container
  docker exec "$(docker ps -q --filter name=mssql | sed -n 1p)" bash -c \
    'SQLCMD=$(ls /opt/mssql-tools*/bin/sqlcmd | sed -n 1p) ; $SQLCMD -C -S localhost -U sa -P "$SA_PASSWORD" -d eventuate -W -Q "select id, event_id, entity_type, entity_id, event_type, published from eventuate.events order by event_id"'
  exit 1
fi

./gradlew mssqlComposeDown
