#!/bin/bash

CLEAN=false
DEBUG=false

# Parse arguments
for arg in "$@"; do
  case $arg in
    --clean)
      CLEAN=true
      ;;
    --debug)
      DEBUG=true
      ;;
  esac
done

# Build command args
RUN_ARGS=""
if [ "$DEBUG" = true ]; then
  RUN_ARGS="-Dspring-boot.run.arguments=--debug"
fi

# Clean if requested
if [ "$CLEAN" = true ]; then
  mvn clean install -U
  echo "Project cleaned and built successfully."
fi

# Run app
mvn spring-boot:run $RUN_ARGS
