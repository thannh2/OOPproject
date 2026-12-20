#!/bin/sh
set -eu
cd "$(dirname "$0")"
./gradlew jar
exec java -jar build/libs/dragon-smash-ball.jar
