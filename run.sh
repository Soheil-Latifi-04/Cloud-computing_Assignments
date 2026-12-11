#!/usr/bin/env bash
# Compile and run any part of the assignment without Maven.
# Usage: ./run.sh <MainClass> [args...]
#   e.g. ./run.sh Exe2
#        ./run.sh Part1 time
#        ./run.sh Part1 space
#        ./run.sh Part1 personal
#        ./run.sh Part2
#        ./run.sh Part3
#        ./run.sh Part4
set -e
cd "$(dirname "$0")"

mkdir -p bin logs results
CP="lib/cloudsim-3.0.3.jar:lib/commons-math3-3.5.jar:bin"

# compile all sources (fast, ~2 seconds)
find src/main/java -name "*.java" > bin/sources.txt
javac -encoding UTF-8 -d bin -cp "$CP" @bin/sources.txt

echo ">>> Running org.cloudbus.cloudsim.examples.$1 ${*:2}"
java -cp "$CP" "org.cloudbus.cloudsim.examples.$1" "${@:2}"
