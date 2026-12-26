# This file is intended to be sourced, not executed directly.
# Usage: source scripts/my-functions.sh

TIMEOUT=120

# -- wait_for_container_log --
# $1: docker container name
# $2: string value to wait to appear in container logs
function wait_for_container_log() {
  local container="$1"
  local search="$2"
  local log
  local log_waiting="Waiting for string '$search' in the $container logs ..."
  echo "${log_waiting} It will timeout in ${TIMEOUT}s"
  SECONDS=0

  while true ; do
    log=$(docker logs "$container" 2>&1 | grep "$search") || true
    if [ -n "$log" ] ; then
      echo "$log"
      break
    fi

    if [ "$SECONDS" -ge "$TIMEOUT" ] ; then
      echo "${log_waiting} TIMEOUT"
      break
    fi
    sleep 1
  done
}

# -- check_script_input_parameter --
# $1: input parameter
function check_script_input_parameter() {
  if [ "$1" != "all" ] &&
     [ "$1" != "spring-vault-approle-mysql" ] &&
     [ "$1" != "spring-vault-approle-multi-datasources-mysql" ] &&
     [ "$1" != "spring-cloud-vault-approle-mysql" ] &&
     [ "$1" != "spring-cloud-vault-approle-cassandra" ];
  then
    printf "Invalid example name provided!"
    printf "\nValid Parameters:"

    printf "\n\tall"
    printf "\n\tspring-vault-approle-mysql"

    printf "\n\tspring-vault-approle-multi-datasources-mysql"
    printf "\n\tspring-cloud-vault-approle-mysql"
    printf "\n\tspring-cloud-vault-approle-cassandra"

    printf "\n"
    exit 1
  fi
}
