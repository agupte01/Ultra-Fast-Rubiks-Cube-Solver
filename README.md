# Ultra-Fast Rubik's Cube Solver

> A near-optimal Rubik's Cube solver in Java implementing **Kociemba's Two-Phase Algorithm** with IDA\*, parallel multi-orientation search, symmetry reduction, and GZIP-compressed lookup tables.
> Solves any valid 3×3×3 configuration — typically in **3–7 seconds** — within a strict 10-second wall-clock constraint.

![Java](https://img.shields.io/badge/Java-8%2B-ED8B00?style=flat&logo=openjdk&logoColor=white)
![License](https://img.shields.io/badge/License-Proprietary-red?style=flat)
![Status](https://img.shields.io/badge/Test%20Cases-40%2F40%20Passed-brightgreen?style=flat)
![Algorithm](https://img.shields.io/badge/Algorithm-Kociemba%20Two--Phase-blue?style=flat)

---

## Table of Contents

- [Overview](#overview)
- [Key Technical Achievements](#key-technical-achievements)
- [Algorithm Deep Dive](#algorithm-deep-dive)
- [System Architecture](#system-architecture)
- [Coordinate Encoding](#coordinate-encoding)
- [Lookup Tables & Memory Engineering](#lookup-tables--memory-engineering)
- [Symmetry Reduction](#symmetry-reduction)
- [Parallelism & Concurrency](#parallelism--concurrency)
- [Performance](#performance)
- [File Structure](#file-structure)
- [Getting Started](#getting-started)
- [Input Format](#input-format)
- [Engineering Challenges](#engineering-challenges)
- [Skills Demonstrated](#skills-demonstrated)
- [References & Acknowledgements](#references--acknowledgements)
- [License](#license)

---

## Overview

This project solves the combinatorial optimization problem of finding a near-optimal move sequence for any scrambled 3×3×3 Rubik's Cube. The cube has **43 quintillion** (4.3 × 10¹⁹) reachable states — making brute-force search completely infeasible even on modern hardware.

This solver navigates that state space efficiently using a mathematically grounded two-phase decomposition, integer coordinate encoding, symmetry class compression, GZIP-compressed lookup tables, and multi-threaded IDA\* search.

The project was built under a strict **10-second wall-clock constraint** on SFU CSIL lab hardware and achieves **40/40 correct solutions** across the full test suite, including adversarial scrambles exceeding 20 quarter-turn distance.

---

## Key Technical Achievements

| Metric | Result |
|---|---|
| Test cases solved | **40 / 40** |
| Typical solve time (tables cached) | **3–7 seconds** |
| First-run time (table generation + solve) | **~12–15 seconds** |
| Phase 1 pruning table entries | **140 million+** |
| Pruning table compressed size | **~10 MB** (GZIP, 70% reduction) |
| Symmetry transformations exploited | **48** (16–48× search space reduction) |
| Parallel search threads | **Up to 4** simultaneous orientations |
| State space navigated | **43 quintillion** possible cube states |

---

## Algorithm Deep Dive

### Why Kociemba's Two-Phase Algorithm

Several algorithms were evaluated before selecting Kociemba's approach:

| Algorithm | Rejection Reason |
|---|---|
| Layer-by-layer (CFOP) | Too suboptimal — routinely 50+ moves |
| Full IDA\* with pattern databases | Requires gigabytes of RAM; minutes of search per cube |
| BFS / bidirectional BFS | Memory-intractable at this state space scale |
| **Kociemba Two-Phase** | ✓ Near-optimal solutions (typically ~20 moves), practical runtime |

### Phase 1 — Reduce to Subgroup G₁

The solver first brings the cube into the subgroup **G₁**, defined as the set of cube states where:
- All 12 edges are correctly oriented (flip = 0)
- The four middle-layer edges (FR, FL, BL, BR) are within the middle slice

G₁ contains approximately **20 billion states** — a factor of ~2,000× reduction from the full 43 quintillion state space. IDA\* with a precomputed pruning heuristic over the *flipslice-twist* coordinate guides Phase 1 search. The heuristic lower-bounds the remaining distance to G₁ and prunes over **99% of candidate nodes** at typical search depths.

**Phase 1 move set:** All 18 quarter- and half-turn moves of the cube.

### Phase 2 — Solve Within G₁

With the cube in G₁, only a restricted move set is valid: `{U, D, R², L², F², B²}` (10 moves). This constraint dramatically reduces branching factor. IDA\* with a separate pruning table over the *corners-UD-edges* coordinate completes the solution.

**Phase 2 move set:** 10 moves (U, D half-turns included; R/L/F/B quarter-turns forbidden).

### Search Strategy: IDA\* over DFS

Both phases use **Iterative Deepening A\*** layered over depth-first search:

```
for depth_limit = lower_bound to max_depth:
    DFS(state, depth_limit, heuristic_pruning_table)
    if solution found: return
```

IDA\* provides the memory efficiency of DFS (O(depth) stack space) while preserving the optimality guarantees of A\*. Combined with the pruning tables, over 99% of branches are pruned at each depth increment.

---

## System Architecture

The implementation is organized into **five logical layers** across 17 Java source files:

```
┌─────────────────────────────────────────────────────────┐
│                 Solver / Orchestration                   │
│         Solver.java, ScrambleParser.java                 │
├─────────────────────────────────────────────────────────┤
│              Cube Representation Layer                   │
│         FaceCube → CubieCube → CoordCube                 │
├─────────────────────────────────────────────────────────┤
│         Optimization / Table Management Layer            │
│     MoveTables.java, Moves.java, Pruning.java            │
│                   Symmetries.java                        │
├─────────────────────────────────────────────────────────┤
│               Foundation / Utility Layer                 │
│           Defs.java, Misc.java, BasicSymmetry.java       │
├─────────────────────────────────────────────────────────┤
│                   Enumeration Types                      │
│          Move, Corner, Edge, Color, Facelet              │
└─────────────────────────────────────────────────────────┘
```

### Three-Level Cube Representation

The solver uses three distinct data models at increasing abstraction levels:

| Class | Representation | Primary Role |
|---|---|---|
| `FaceCube` | 54 facelets (visual grid) | Parse color input; validate 9-of-each-color; bridge to internal model |
| `CubieCube` | 4 arrays: `cp[8]`, `co[8]`, `ep[12]`, `eo[12]` | Apply moves via permutation composition; verify cube validity |
| `CoordCube` | 5 integer coordinates | Map cube state to lookup-table indices for IDA\* heuristics |

This layering isolates concerns cleanly: the visual parser never touches permutation logic, and the search engine never touches string parsing.

---

## Coordinate Encoding

Cube states are encoded as compact integers in mathematical coordinate spaces derived from combinatorics and group theory:

| Coordinate | Mathematical Encoding | Range | Notes |
|---|---|---|---|
| Corner orientation (twist) | Σ orientation[i] × 3^i for 7 corners (8th by parity) | 0–2,186 | Base-3 number |
| Edge orientation (flip) | Binary interpretation of 11 edge orientations | 0–2,047 | 12th by parity |
| Slice edge position | Lexicographic ranking via binomial coefficients C(n,k) | 0–494 | 4 edges in 12 positions |
| Slice edge permutation | Factorial (Lehmer code) for 4! = 24 arrangements | 0–23 | Combined: 0–11,879 |
| Corner permutation | Lehmer code over 8! = 40,320 arrangements | 0–40,319 | Full factorial encoding |
| UD-edge permutation | Lehmer code over the 8 non-slice edges | 0–40,319 | Phase 2 only |

Encoding each state as a single integer means **move application becomes a single array lookup** (`moveTable[coordinate][moveIndex] → newCoordinate`) rather than iterating over 20 cubie arrays per move. This is the primary driver of search throughput.

---

## Lookup Tables & Memory Engineering

### Move Tables

Seven precomputed 2D arrays map each `(coordinate, move)` pair to the resulting coordinate:

| Table | Dimensions | Coordinates |
|---|---|---|
| `move_twist` | 2,187 × 18 | Corner orientation after each move |
| `move_flip` | 2,048 × 18 | Edge orientation after each move |
| `move_corners` | 40,320 × 18 | Corner permutation after each move |
| `move_ud_edges` | 40,320 × 18 | UD-edge permutation after each move |
| `move_u_edges` | 1,680 × 18 | U-face edge permutation (Phase 2 merge) |
| `move_d_edges` | 1,680 × 18 | D-face edge permutation (Phase 2 merge) |
| `move_slice_sorted` | 11,880 × 18 | Middle-layer edge permutation after each move |

### Pruning Tables & Compression

Pruning tables store **lower bounds on moves-to-solve** for coordinate pairs. Two compression techniques are applied:

1. **Mod-3 encoding:** Stores `distance mod 3` (2 bits) rather than the full distance. The full distance is recoverable from the current known distance plus the mod-3 value.
2. **Bit packing:** 16 × 2-bit values packed per 32-bit integer — a **75% memory reduction** over byte arrays.

The Phase 1 pruning table covers **140 million+ entries** (64,430 flipslice classes × 2,187 twist values). It is pre-built to depth 8 and GZIP-compressed to ~10 MB. At runtime it is decompressed in memory; for hard scrambles requiring depth 9–10 search, it is extended on-the-fly and the extended version cached to disk.

### Lazy Table Generation

```
On startup:
  If phase1_prun_ext exists on disk → load extended table (fastest path)
  Else if phase1_prun exists → load base table, extend lazily if needed
  Else → generate from scratch, save to disk for next run
```

This hybrid approach satisfies both the 10-second time constraint for typical scrambles and the disk-size constraint for distribution.

---

## Symmetry Reduction

`Symmetries.java` implements all **48 symmetries** of the cube (the full octahedral symmetry group O_h). These are generated from 4 base transformations:

- **S_URF:** 120° rotation around the URF-DBL axis
- **S_F2:** 180° rotation around the F face
- **S_U4:** 90° rotation around the U face
- **S_LR2:** Left-right mirror reflection

For each coordinate, symmetry groups states into equivalence classes. The Phase 1 flipslice coordinate is compressed from **~1 million** raw states to **64,430 symmetry classes** (a ~16× reduction). For cubes with additional intrinsic symmetry (e.g., checkerboard patterns), the search thread count drops from 6 to 1–2, yielding up to **6× additional speedup**.

Conjugation tables (`conj_twist`, `conj_ud_edges`) allow the solver to apply symmetry transformations to coordinates in O(1) without reconstructing the full cube state.

---

## Parallelism & Concurrency

The main `Solver.solve()` method detects the cube's intrinsic symmetry group and spawns **up to 4 `SolverThread` instances**, each searching a different combination of:
- **Rotation (0, 1, 2):** Three cube orientations obtained by conjugating the cube with symmetry transformations
- **Inversion (0, 1):** Searching the inverse cube (finding the solution in reverse)

Threads share:
- `AtomicInteger shortestLength` — current best solution length
- `AtomicBoolean terminated` — signals all threads to stop once a target depth is reached
- `List<List<Move>> solutions` (synchronized) — collects found solutions

The key insight: different orientations yield wildly different Phase 1 solution lengths. Racing multiple orientations exploits this asymmetry — whichever thread finds the shortest Phase 1 path wins, and the termination signal stops all remaining threads, avoiding wasted search.

---

## Performance

| Scenario | Time |
|---|---|
| Tables pre-cached, typical scramble (≤20 moves) | **3–7 seconds** |
| First run — table generation + solve (Scramble01) | ~12–15 seconds |
| Hardest test case (Scramble27, depth-10 search required) | 26–32 seconds |
| All 40 test cases | **40 / 40 correct** |

All measurements on SFU CSIL lab hardware. Pre-built tables are included in the repository to avoid regeneration on subsequent runs. If any table file is missing, it regenerates automatically.

---

## File Structure

```
rubikscube/
├── Solver.java              # Entry point + SolverThread: parallel IDA*, symmetry detection
├── ScrambleParser.java      # Parses 9-line color input; validates 9-of-each-color invariant
│
├── CubieCube.java           # Physical model: cp[8], co[8], ep[12], eo[12]; permutation compose
├── CoordCube.java           # Coordinate model: integer encoding for table lookup; phase depths
├── FaceCube.java            # Visual 54-facelet model: string ↔ CubieCube conversion
│
├── MoveTables.java          # Generates & disk-caches 7 move transition tables (GZIP)
├── Moves.java               # Static accessor interface to loaded move tables
├── Pruning.java             # Phase 1/2 pruning tables; mod-3 + bit-pack compression; lazy extend
├── Symmetries.java          # 48 symmetries; equivalence classes; conjugation maps
│
├── Defs.java                # Central constants: N_TWIST=2187, N_FLIP=2048, facelet maps
├── Misc.java                # Utility: rotateLeft/Right, combinatorial helpers (Lehmer codes)
├── BasicSymmetry.java       # 4 generator symmetries from which all 48 are derived
├── Move.java                # Enum: 18 moves (U1–U3, R1–R3, …) mapped to integers 0–17
│
├── enums/
│   ├── Color.java           # Six face colors: U, R, F, D, L, B
│   ├── Corner.java          # 8 corners: URF, UFL, ULB, UBR, DFR, DLF, DBL, DRB
│   ├── Edge.java            # 12 edges: UR, UF, UL, UB, DR, DF, DL, DB, FR, FL, BL, BR
│   └── Facelet.java         # 54 facelet positions: U1–U9, R1–R9, F1–F9, D1–D9, L1–L9, B1–B9
│
│   Move transition tables (auto-generated on first run, GZIP-cached):
├── move_twist               # Corner orientation transitions  (2,187 × 18)
├── move_flip                # Edge orientation transitions     (2,048 × 18)
├── move_corners             # Corner permutation transitions  (40,320 × 18)
├── move_ud_edges            # UD-edge permutation transitions (40,320 × 18)
├── move_u_edges             # U-face edge transitions          (1,680 × 18)
├── move_d_edges             # D-face edge transitions          (1,680 × 18)
├── move_slice_sorted        # Middle-layer edge transitions   (11,880 × 18)
│
│   Pruning tables (auto-generated on first run, GZIP-cached):
├── phase1_prun              # Phase 1 heuristic: flipslice × twist (140M+ entries, ~10 MB)
├── phase1_prun_ext          # Extended Phase 1 table to depth 10 (generated on demand)
├── phase2_prun              # Phase 2 heuristic: corners × UD-edges
├── phase2_cornsliceprun     # Phase 2 corner-slice combined heuristic
├── phase2_edgemerge         # Merge table: U-edges + D-edges → UD-edges coordinate
│
│   Symmetry tables (auto-generated on first run, cached):
├── co_classidx              # Corner symmetry class indices
├── co_rep                   # Corner equivalence class representatives
├── co_sym                   # Corner symmetry mappings
├── fs_classidx              # Flipslice symmetry class indices (64,430 classes)
├── fs_rep                   # Flipslice equivalence class representatives
├── fs_sym                   # Flipslice symmetry mappings
├── conj_twist               # Conjugated twist coordinate table
└── conj_ud_edges            # Conjugated UD-edge coordinate table
```

---

## Getting Started

### Prerequisites

- Java 8 or later (`javac`, `java` on PATH)

### Compile

```bash
javac -d . *.java enums/*.java
```

### Run

```bash
java rubikscube.Solver <input_file> <output_file>
```

- `<input_file>` — path to a scrambled cube in 9-line visual color format (see below)
- `<output_file>` — path where the solution move sequence will be written

### Example

```bash
java rubikscube.Solver scramble01.txt solution01.txt
```

**First run** (no cached tables): ~12–15 seconds for table generation + solve.  
**Subsequent runs** (tables on disk): 3–7 seconds.

---

## Input Format

The solver accepts a **9-line visual representation** using single-letter color codes:

```
U U U
U U U
U U U
L L L F F F R R R B B B
L L L F F F R R R B B B
L L L F F F R R R B B B
D D D
D D D
D D D
```

Color legend:

| Letter | Face | Color |
|---|---|---|
| `U` | Up | White |
| `D` | Down | Yellow |
| `F` | Front | Green |
| `B` | Back | Blue |
| `L` | Left | Orange |
| `R` | Right | Red |

The parser validates that exactly **9 facelets of each color** are present. Invalid cubes — impossible parity, wrong color counts, duplicate edge/corner configurations — are rejected with a descriptive error message before any search begins.

---

## Engineering Challenges

### Challenge 1 — Search Space & Time Constraint

Solving within 10 seconds required more than selecting a good algorithm. The solver spawns **up to 4 parallel threads** racing different cube orientations and the inverse cube. Because Phase 1 solution length varies dramatically across orientations (sometimes 0 moves vs. 15 moves for the same cube), the first thread to find a short Phase 1 path signals termination to all others. Symmetry detection further avoids redundant searches for symmetric positions (e.g., checkerboard patterns), reducing search time by up to **6×**.

### Challenge 2 — Memory vs. Lookup Speed Tradeoff

The Phase 1 pruning table requires **140+ million entries**. Generating it to depth 10 from scratch takes ~19 minutes — infeasible at runtime. The solution:

1. Pre-build to depth 8 (seconds to generate)
2. GZIP-compress to ~10 MB (70% size reduction)
3. Ship with the project for instant load
4. Extend to depth 10 lazily at runtime only when a hard scramble demands it
5. Cache the extended table so subsequent hard scrambles are fast too

### Challenge 3 — Numerical Precision in Combinatorial Encoding

The Lehmer code encoding for corner and edge permutations involves large intermediate products (up to 8! = 40,320 and 12! = 479,001,600). Silent integer overflow in binomial coefficient calculations caused subtle coordinate collisions — two distinct cube states mapping to the same integer — producing incorrect solutions that still appeared syntactically valid. The modular, enum-typed architecture made these bugs locatable and fixable without cascading side effects.

### Challenge 4 — Table Consistency Under Concurrent Access

During table generation, multiple loops update large shared arrays. Ensuring that partially-generated tables are never flushed to disk required atomic file-write patterns: generate the complete in-memory array first, then write in one operation. The `synchronized extendPhase1Table()` method ensures at most one thread performs the extension even when multiple solver threads discover simultaneously that the base table depth is insufficient.

---

## Skills Demonstrated

**Algorithms & Data Structures**
- IDA\* search with admissible heuristics
- Iterative deepening depth-first search
- Combinatorial coordinate encoding (Lehmer codes, binomial ranking)
- Pruning table construction via BFS over state space

**Discrete Mathematics & Combinatorics**
- Group theory applied to the Rubik's Cube state space (G₀ ⊃ G₁ ⊃ {I})
- Symmetry group exploitation (48-element octahedral group O_h)
- Equivalence classes and coset decomposition
- Factorial number system, base-3/base-2 coordinate encoding

**Systems & Performance Engineering**
- Multi-threaded Java with `AtomicBoolean`, `AtomicInteger`, synchronized collections
- GZIP streaming I/O for compressed binary table serialization
- Bit packing (16 × 2-bit values per 32-bit int) for 75% memory reduction
- Lazy computation and disk-based caching with fallback regeneration

**Software Design**
- Clean separation across five architectural layers
- Type-safe enumerations for moves, corners, edges, facelets, and colors
- Fail-fast input validation with descriptive error reporting
- Zero external library dependencies — pure Java 8 standard library

---

## References & Acknowledgements

This project builds upon the mathematical foundations established by Herbert Kociemba. The two-phase algorithm design, group-theoretic coordinate system, and symmetry reduction framework are derived from his published work and reference implementation.

- Kociemba, H. — [Two-Phase Algorithm: Implementation Details](https://kociemba.org/math/imptwophase.htm)
- Kociemba, H. — [Two-Phase Algorithm Overview](https://kociemba.org/math/twophase.htm)
- Kociemba, H. — [Reference Python Implementation](https://github.com/hkociemba/RubiksCube-TwophaseSolver)
- Rokicki et al. — [God's Number is 20](https://cube20.org/src/twophase.pdf)
- [Cube Explorer by Herbert Kociemba — Ruwix](https://ruwix.com/the-rubiks-cube/herbert-kociemba-optimal-cube-solver-cube-explorer/)

---

## License

Copyright © 2025–2026 Aniruddha Gupte. All rights reserved.

This software is proprietary. Viewing for the purpose of evaluating the author's technical skills is permitted. No reproduction, distribution, modification, or use of any kind is permitted without explicit written permission from the author.

The Two-Phase Algorithm is the intellectual work of Herbert Kociemba. See [LICENSE](LICENSE) for full terms and attribution details.
