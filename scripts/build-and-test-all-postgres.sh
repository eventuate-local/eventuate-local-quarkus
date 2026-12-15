#! /bin/bash

set -e

export database=postgres
export QUARKUS_PROFILE=postgresql

./scripts/_build-and-test-all.sh postgres "$@"