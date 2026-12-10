#! /bin/bash

# Temporary: runs only JdbcEventMetadataIntegrationSyncTest on MSSQL, to debug its failure in CircleCI

set -e

export database=mssql
export EVENTUATEDATABASE=mssql
export QUARKUS_PROFILE=mssql
export QUARKUS_TEST_PROFILE=mssql
export EVENTUATE_EVENT_TRACKER_ITERATIONS=160

./gradlew testClasses -Dquarkus.profile=${QUARKUS_PROFILE} -Dquarkus.test.profile=${QUARKUS_PROFILE}

./gradlew mssqlComposeDown
./gradlew mssqlComposeUp

./gradlew :eventuate-local-java-quarkus-jdbc-metadata-tests:cleanTest :eventuate-local-java-quarkus-jdbc-metadata-tests:test

./gradlew mssqlComposeDown
