# Hamiltonian Cycle Problem (HCP) Solver

**Course:** COSC 251: Data Structures – Group Project  
**Authors:** Honghoua Ho & Lengang Tan  
**Algorithm:** Exact Recursive DFS Backtracking with Early Pruning  

---

## 1. Project Files

All source files live in the same directory (no package declaration required):

```text
.
├── README.md
├── UndirectedGraph.java   # Adjacency-matrix Graph ADT
├── HCPSolver.java         # Exact HCP backtracking solver & cycle verifier
├── Main.java              # Interactive / file / demo runner
└── Benchmark.java         # Automated correctness & scaling benchmark suite
```

---

## 2. Language, Version & Dependencies

* **Programming Language:** Java
* **Minimum Required Version:** **JDK 21 or higher** (uses Java 21 `SequencedCollection` methods: `getFirst()`, `getLast()`, and `removeLast()`).
* **External Dependencies:** None (Java Standard Library only).

Check your Java version:

```bash
java -version
javac -version
```

---

## 3. Compilation

Open a terminal inside the folder containing the `.java` files and compile everything:

```bash
javac *.java
```

---

## 4. How to Run & Provide Input (`File` vs. `Interactive Input` vs. `--demo`)

| Mode | Command | How Input Is Provided | Best For |
| :--- | :--- | :--- | :--- |
| **1. Interactive Input** | `java Main` | Prompts appear in the terminal; you type `|V| |E|` and each edge `u v` manually. | Live manual testing |
| **2. File Input** | `java Main input.txt` | Reads `|V| |E|` and edges directly from a `.txt` file (no prompts printed). | Testing larger or saved graphs |
| **3. Built-in Demo** | `java Main --demo` | No input needed; automatically loads the 8-vertex tracing graph from the report. | Quick demonstration |
| **4. Benchmark Suite** | `java Benchmark` | No input needed; runs all 11 built-in test cases (`TC-1` to `TC-7c`). | Performance & correctness testing |

*(Note: You can also pipe a file into standard input with `java Main < input.txt`, which feeds the file into interactive mode.)*

---

### Input Format Specification (For Modes 1 & 2)

Both interactive input and file input expect a simple undirected graph in this exact format:

1. **First line:** `|V| |E|` — total number of vertices and total number of edges.
2. **Next `|E|` lines:** `u v` — two space-separated integers representing an undirected edge between vertex `u` and vertex `v`.

**Rules:**
* Vertex IDs must be **0-indexed** from `0` to `|V| - 1`.
* Self-loops (`u == v`) and duplicate edges are not allowed.

---

## 5. Examples & Expected Outputs

### Mode 1: Interactive Input (`java Main`)

Run `java Main`, then follow the prompts in your terminal:

```text
$ java Main
=== Hamiltonian Cycle Problem Solver ===
Tip: Run with '--demo' for the built-in 8-vertex graph, or run Benchmark for all tests.
Enter number of vertices |V| and edges |E|:
5 5
Enter 5 undirected edges (u v), with vertex IDs in [0, 4]:
0 1
1 2
2 3
3 4
4 0

Adjacency Matrix:
      0  1  2  3  4
  0:  0  1  0  0  1
  1:  1  0  1  0  0
  2:  0  1  0  1  0
  3:  0  0  1  0  1
  4:  1  0  0  1  0
Is the graph connected? true
Hamiltonian Cycle Path: [0, 1, 2, 3, 4, 0]
Does the graph have a Hamiltonian Cycle? true
Execution Time: 0.0320 ms
```

*(Note: `Execution Time` will vary depending on your hardware.)*

---

### Mode 2: File Input (`java Main input.txt`)

Create a text file named `input.txt` in the same folder:

```text
5 5
0 1
1 2
2 3
3 4
4 0
```

Run:

```bash
java Main input.txt
```

**Expected Output** (no interactive prompts are printed):

```text
Adjacency Matrix:
      0  1  2  3  4
  0:  0  1  0  0  1
  1:  1  0  1  0  0
  2:  0  1  0  1  0
  3:  0  0  1  0  1
  4:  1  0  0  1  0
Is the graph connected? true
Hamiltonian Cycle Path: [0, 1, 2, 3, 4, 0]
Does the graph have a Hamiltonian Cycle? true
Execution Time: 0.0280 ms
```

---

### Mode 3: Built-in 8-Vertex Demo (`java Main --demo`)

Run:

```bash
java Main --demo
```

**Expected Output:**

```text
Running built-in 8-vertex tracing example (--demo)...

Adjacency Matrix:
      0  1  2  3  4  5  6  7
  0:  0  1  1  0  1  0  0  0
  1:  1  0  0  0  0  1  0  0
  2:  1  0  0  1  0  0  0  0
  3:  0  0  1  0  1  0  0  1
  4:  1  0  0  1  0  1  0  1
  5:  0  1  0  0  1  0  1  0
  6:  0  0  0  0  0  1  0  1
  7:  0  0  0  1  1  0  1  0
Is the graph connected? true
Hamiltonian Cycle Path: [0, 1, 5, 6, 7, 4, 3, 2, 0]
Does the graph have a Hamiltonian Cycle? true
Execution Time: 0.1390 ms
```

---

### Mode 4: Non-Hamiltonian Custom Input Example (Degree-1 Pendant Vertex)

**Input (`no_cycle.txt` or typed interactively):**

```text
5 5
0 1
1 2
2 0
2 3
3 4
```

**Expected Output:**

```text
Adjacency Matrix:
      0  1  2  3  4
  0:  0  1  1  0  0
  1:  1  0  1  0  0
  2:  1  1  0  1  0
  3:  0  0  1  0  1
  4:  0  0  0  1  0
Is the graph connected? true
Hamiltonian Cycle Path: []
Does the graph have a Hamiltonian Cycle? false
Execution Time: 0.0085 ms
```