CC ?= cc
JAVAC ?= javac
JAVA ?= java

SRC := MemoryAllocation.java
CLASSES := MemoryAllocation.class
TEST_SRC := MemoryAllocationTest.java
TEST_CLASS := MemoryAllocationTest

.PHONY: all build run test clean sample

all: build

build: $(SRC)
	$(JAVAC) $(SRC)

run: build
	$(JAVA) MemoryAllocation

test: build
	$(JAVAC) $(TEST_SRC)
	$(JAVA) $(TEST_CLASS)

sample: build
	$(JAVA) MemoryAllocation < examples/sample-input.txt

clean:
	rm -f *.class
