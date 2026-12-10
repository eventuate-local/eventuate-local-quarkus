#! /bin/bash

# Temporary: runs eventuate-client-java-quarkus-jdbc's tests and then JdbcEventMetadataIntegrationSyncTest on MSSQL,
# as the full build does, to debug the metadata test's failure in CircleCI. Dumps eventuate.events if they fail.

set -e

export database=mssql
export EVENTUATEDATABASE=mssql
export QUARKUS_PROFILE=mssql
export QUARKUS_TEST_PROFILE=mssql
export EVENTUATE_EVENT_TRACKER_ITERATIONS=160

./gradlew testClasses -Dquarkus.profile=${QUARKUS_PROFILE} -Dquarkus.test.profile=${QUARKUS_PROFILE}

./gradlew mssqlComposeDown
./gradlew mssqlComposeUp

if ! ./gradlew :eventuate-client-java-quarkus-jdbc:cleanTest :eventuate-client-java-quarkus-jdbc:test \
               :eventuate-local-java-quarkus-jdbc-metadata-tests:cleanTest :eventuate-local-java-quarkus-jdbc-metadata-tests:test ; then
  # shellcheck disable=SC2016 # expanded in the container
  docker exec "$(docker ps -q --filter name=mssql | sed -n 1p)" bash -c \
    'SQLCMD=$(ls /opt/mssql-tools*/bin/sqlcmd | sed -n 1p) ; $SQLCMD -C -S localhost -U sa -P "$SA_PASSWORD" -d eventuate -W -Q "select event_id, entity_type, entity_id, event_type, published from eventuate.events order by event_id"'
  exit 1
fi

./gradlew mssqlComposeDown
