#!/bin/sh
set -eu
cd "$(dirname "$0")"
javac MemoryAllocation.java
java MemoryAllocation
