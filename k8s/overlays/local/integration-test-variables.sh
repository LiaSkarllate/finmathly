# The settings that the integration tests read (./mvnw verify), taken from
# the .env of the local environment. Load them into the current shell with:
#
#   . k8s/overlays/local/integration-test-variables.sh

set -a
. "$(dirname "${BASH_SOURCE[0]:-$0}")/.env"
set +a

export TEST_JDBC_DATABASE_URL=jdbc:postgresql://localhost:5432/finmathly_test
export TEST_JDBC_DATABASE_USERNAME="$POSTGRES_USER"
export TEST_JDBC_DATABASE_PASSWORD="$POSTGRES_PASSWORD"
export TEST_SQS_ENDPOINT=http://localhost:9324
export TEST_DYNAMODB_ENDPOINT=http://localhost:8000
