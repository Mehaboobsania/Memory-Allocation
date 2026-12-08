# Memory Allocation Simulator

A complete Java console project for the classic operating-system problem:
allocate processes to memory blocks using **First Fit**, **Best Fit**, and
**Worst Fit**, then display which process got which block or `Not Allocated`.

Original team project: `Mizbanausheen/Memory-Allocation` (read-only source;
original intent + algorithms + console output preserved). This copy lives in
your own `Mehaboobsania` account; **nothing was changed in the team repo.**
Original `Mizbanausheen/Memory-Allocation`, `readme.md`, `gitignore` contents
were reviewed; this repo ships an expanded `README.md`, `.gitignore`, tests,
examples, and run helpers. Original `MemoryAllocation.java` was verified to
contain first-fit / best-fit / worst-fit + console display; README previously
only had a truncated `javac` snippet.

---

## Requirements

- **JDK 11+** (Java 23 verified on this machine); no Maven / Gradle; no external
  libraries; no generated files committed.
- PowerShell / Bash / terminal; any OS.

## Build + run

```sh
javac MemoryAllocation.java
java MemoryAllocation
```

or

```sh
# if make is installed
make run
```

Windows:

```powershell
.\run.bat
```

```sh
# POSIX shell
./run.sh
```

Sample non-interactive run:

```sh
java MemoryAllocation < examples/sample-input.txt   # POSIX
```

PowerShell:

```powershell
Get-Content examples\sample-input.txt | java MemoryAllocation
```

See `examples/sample-input.txt` + `examples/sample-output.txt`.

### Input

1. Number of memory blocks `m` (`>= 1`)
2. `m` memory block sizes (integers `>= 0`), `B1...Bm`
3. Number of processes `n` (`>= 1`)
4. `n` process sizes (integers `>= 0`), `P1...Pn`

The CLI re-asks on non-numeric or out-of-range values instead of crashing; it
ends cleanly on EOF. Original `Scanner` numeric crashes were hardened.

### Output

For each algorithm, one row per process:

```
Process  Size  Block
P1       212   B2
P2       417   B5
P3       112   B2
P4       426   Not Allocated
```

`B1`, `B2`, … are 1-based block numbers. `-1` internally means unallocated;
`Not Allocated` is printed. 

## Algorithms

Let `blocks[]` start as original block sizes **freshly cloned per algorithm**;
each process is considered in input order. `allocation[i]` = block index for
process `i`, or `-1`. When a process is placed in a block, that block's current
remaining size is reduced; original input isn't mutated.

- **First Fit:** scan blocks in original order; choose the **first** block with
  remaining size `>= processSize`. (Not address-ordered inside contiguous
  memory; classic original block-based variant.)
- **Best Fit:** choose the **smallest currently-free block** that still fits
  (minimum remaining size that is `>= processSize`); ties pick lower block
  index. "Free" here means available size in a block, matching original team
  implementation, not contiguous-address relocation.
- **Worst Fit:** choose the **largest currently-free block** that still fits
  (maximum remaining size `>= processSize`); ties pick lower block index.
- Unallocated: no block has sufficient currently-available size.

Each algorithm runs independently on the original blocks. No `next-fit`,
`buddy`, paging, contiguous address map, coalescing, compaction, process
termination, or reclamation unless added — **not in original scope.**

### Pure reusable methods

```java
int[] firstFitAllocation(int[] blockSize, int[] processSize);
int[] bestFitAllocation(int[] blockSize, int[] processSize);
int[] worstFitAllocation(int[] blockSize, int[] processSize);
```

They return block indexes / `-1`, don't print, don't mutate `blockSize`, and
reject `null` or negative sizes. Original printing methods `firstFit`,
`bestFit`, `worstFit`, `display` remain.

## Tests

No JUnit needed:

```sh
javac MemoryAllocation.java MemoryAllocationTest.java
java MemoryAllocationTest
```

Coverage: first/best/worst correctness; single + multi process; unallocated;
block cloning + original-input immutability; zero sizes; negative + `null`
validation; display; printing headings. **24 checks passed on JDK 23.**

## Project structure

```
MemoryAllocation.java       simulator + CLI
MemoryAllocationTest.java   no-framework tests
README.md                   this file
.gitignore
Makefile                    javac/java/run/test/clean
run.sh                      POSIX runner
run.bat                     Windows runner
examples/
  sample-input.txt
  sample-output.txt         captured real output
```

---

*Team source attribution: `Mizbanausheen/Memory-Allocation`. No license was
present in source; none is invented here. Source repo is not modified.*
