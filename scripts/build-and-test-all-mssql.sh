#! /bin/bash

set -e

export database=mssql
export QUARKUS_PROFILE=mssql

./scripts/_build-and-test-all.sh mssql "$@"