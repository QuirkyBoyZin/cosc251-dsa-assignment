package datastructure.graph;

import java.util.List;

public class Benchmark {

    // Runs a single test case, verifies correctness, and prints measured runtime in ms
    private static void runTest(String id, String name, UndirectedGraph g, int edges, boolean expected) {
        long start = System.nanoTime();
        List<Integer> path = HCPSolver.hamiltonianCyclePath(g);
        boolean actual = HCPSolver.verifyHamiltonianCycle(path);
        long end = System.nanoTime();

        double ms = (end - start) / 1_000_000.0;
        String status = (actual == expected) ? "PASS" : "FAIL";
        String pathPreview = path.isEmpty()
                ? "[]"
                : (path.size() <= 10 ? path.toString() : "[len=" + path.size() + "]");

        System.out.printf("%-5s | %-34s | V=%2d | E=%3d | Exp=%-5s | Act=%-5s | %-4s | %9.4f ms | %s%n",
                id, name, g.getNumVertices(), edges, expected, actual, status, ms, pathPreview);
    }

    // Helper to build a graph from an explicit edge list
    private static UndirectedGraph buildGraph(int n, int[][] edges) {
        UndirectedGraph g = new UndirectedGraph(); // If your constructor requires capacity, use new UndirectedGraph(n)
        for (int i = 0; i < n; i++) {
            g.addVertex(i);
        }
        for (int[] e : edges) {
            g.addEdge(e[0], e[1]);
        }
        return g;
    }

    // Helper: Cycle + 2-hop chords (Hamiltonian, |V| = n, |E| = 2n for n >= 5)
    private static UndirectedGraph buildCyclePlusChords(int n) {
        UndirectedGraph g = new UndirectedGraph();
        for (int i = 0; i < n; i++) {
            g.addVertex(i);
        }
        for (int i = 0; i < n; i++) {
            g.addEdge(i, (i + 1) % n);
            g.addEdge(i, (i + 2) % n);
        }
        return g;
    }

    // Helper: Unequal Complete Bipartite K_{a,b} (a != b => passes pre-checks, guaranteed NO HC)
    private static UndirectedGraph buildUnequalBipartite(int a, int b) {
        UndirectedGraph g = new UndirectedGraph();
        for (int i = 0; i < a + b; i++) {
            g.addVertex(i);
        }
        for (int u = 0; u < a; u++) {
            for (int v = a; v < a + b; v++) {
                g.addEdge(u, v);
            }
        }
        return g;
    }

    // Warm up JVM/JIT before recording timings
    private static void warmUp() {
        UndirectedGraph g = buildCyclePlusChords(8);
        for (int i = 0; i < 200; i++) {
            List<Integer> p = HCPSolver.hamiltonianCyclePath(g);
            HCPSolver.verifyHamiltonianCycle(p);
        }
    }

    public static void main(String[] args) {
        warmUp();

        System.out.println("==================================================================================================================");
        System.out.printf("%-5s | %-34s | %-4s | %-5s | %-9s | %-9s | %-4s | %-12s | %s%n",
                "ID", "Test Case", "|V|", "|E|", "Expected", "Actual", "Stat", "Time", "Path");
        System.out.println("==================================================================================================================");

        // TC-1: Minimal Triangle K3 (V=3, E=3) -> true
        int[][] k3 = {{0, 1}, {1, 2}, {2, 0}};
        runTest("TC-1", "Minimal Triangle (K3)", buildGraph(3, k3), k3.length, true);

        // TC-2: Degree-1 Pendant Vertex (V=5, E=5) -> false (rejected by degree pre-check)
        int[][] deg1 = {{0, 1}, {1, 2}, {2, 0}, {2, 3}, {3, 4}};
        runTest("TC-2", "Degree-1 Pendant Vertex", buildGraph(5, deg1), deg1.length, false);

        // TC-3: Disconnected Two Triangles (V=6, E=6) -> false (rejected by isConnectedDFS)
        int[][] disconn = {{0, 1}, {1, 2}, {2, 0}, {3, 4}, {4, 5}, {5, 3}};
        runTest("TC-3", "Disconnected Graph (Two K3)", buildGraph(6, disconn), disconn.length, false);

        // TC-4: Report 8-Vertex Tracing Graph (V=8, E=11) -> true
        int[][] report8 = {
                {0, 1}, {0, 2}, {0, 4}, {1, 5}, {5, 6}, {6, 7},
                {7, 3}, {4, 3}, {4, 5}, {2, 3}, {4, 7}
        };
        runTest("TC-4", "Report 8-Vertex Tracing Graph", buildGraph(8, report8), report8.length, true);

        // TC-5: Petersen Graph (V=10, E=15) -> false (3-regular, connected, NO HC)
        int[][] petersen = {
                {0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 0},
                {5, 7}, {7, 9}, {9, 6}, {6, 8}, {8, 5},
                {0, 5}, {1, 6}, {2, 7}, {3, 8}, {4, 9}
        };
        runTest("TC-5", "Petersen Graph (3-Regular)", buildGraph(10, petersen), petersen.length, false);

        // Non-Hamiltonian Scaling: Unequal Complete Bipartite K_{a,b}
        runTest("TC-6a", "Unequal Bipartite K(4,6)", buildUnequalBipartite(4, 6), 4 * 6, false);
        runTest("TC-6b", "Unequal Bipartite K(5,7)", buildUnequalBipartite(5, 7), 5 * 7, false);
        runTest("TC-6c", "Unequal Bipartite K(6,8)", buildUnequalBipartite(6, 8), 6 * 8, false);
        // Optional: uncomment only after checking how fast K(6,8) runs (K(7,9) can take much longer)
        // runTest("TC-6d", "Unequal Bipartite K(7,9)", buildUnequalBipartite(7, 9), 7 * 9, false);

        // Hamiltonian Scaling: Cycle + Chords
        runTest("TC-7a", "Cycle + Chords (V=15)", buildCyclePlusChords(15), 30, true);
        runTest("TC-7b", "Cycle + Chords (V=25)", buildCyclePlusChords(25), 50, true);
        runTest("TC-7c", "Cycle + Chords (V=40)", buildCyclePlusChords(40), 80, true);

        System.out.println("==================================================================================================================");
    }
}