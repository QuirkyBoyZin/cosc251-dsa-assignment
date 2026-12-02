package datastructure.graph;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        UndirectedGraph graph;

        if (args.length > 0 && args[0].equals("--demo")) {
            graph = buildDemoGraph();
        } else if (args.length > 0) {
            try (Scanner fileScanner = new Scanner(new File(args[0]))) {
                graph = readGraphFromScanner(fileScanner, false);
            } catch (FileNotFoundException e) {
                System.err.println("Error: Input file not found: " + args[0]);
                return;
            }
        } else {
            Scanner stdinScanner = new Scanner(System.in);
            graph = readGraphFromScanner(stdinScanner, true);
        }

        if (graph == null) {
            return;
        }

        if (graph.getNumVertices() <= 25) {
            System.out.println("\nAdjacency Matrix:");
            graph.printGraph();
        } else {
            System.out.printf("%nGraph loaded: |V| = %d, |E| = %d%n",
                    graph.getNumVertices(), graph.getNumEdges());
        }

        boolean connected = HCPSolver.isConnectedDFS(graph);
        long startTime = System.nanoTime();
        List<Integer> hamiltonianCyclePath = HCPSolver.hamiltonianCyclePath(graph);
        boolean hasCycle = HCPSolver.verifyHamiltonianCycle(graph, hamiltonianCyclePath);
        long endTime = System.nanoTime();

        double elapsedMs = (endTime - startTime) / 1_000_000.0;

        System.out.println("Is the graph connected? " + connected);
        System.out.println("Hamiltonian Cycle Path: " + hamiltonianCyclePath);
        System.out.println("Does the graph have a Hamiltonian Cycle? " + hasCycle);
        System.out.printf("Execution Time: %.4f ms%n", elapsedMs);
    }

    private static UndirectedGraph buildDemoGraph() {
        System.out.println("Running built-in 8-vertex tracing example (--demo)...");
        UndirectedGraph graph = new UndirectedGraph(8);
        for (int i = 0; i <= 7; i++) {
            graph.addVertex(i);
        }

        int[][] edges = {
                {0, 1}, {0, 2}, {0, 4},
                {1, 5}, {5, 6}, {6, 7}, {7, 3},
                {4, 3}, {4, 5}, {2, 3}, {4, 7}
        };
        for (int[] e : edges) {
            graph.addEdge(e[0], e[1]);
        }
        return graph;
    }

    private static UndirectedGraph readGraphFromScanner(Scanner scanner, boolean interactive) {
        try {
            if (interactive) {
                System.out.println("=== Hamiltonian Cycle Problem Solver ===");
                System.out.println("Tip: Run with '--demo' for the built-in 8-vertex graph, or run Benchmark for all tests.");
                System.out.println("Enter number of vertices |V| and edges |E|:");
            }

            int numVertices = scanner.nextInt();
            int numEdges = scanner.nextInt();

            if (numVertices < 0 || numEdges < 0) {
                System.err.println("Error: Number of vertices and edges must be non-negative.");
                return null;
            }

            UndirectedGraph graph = new UndirectedGraph(numVertices);
            for (int i = 0; i < numVertices; i++) {
                graph.addVertex(i);
            }

            if (interactive && numEdges > 0) {
                System.out.println("Enter " + numEdges + " undirected edges (u v), with vertex IDs in [0, "
                        + (numVertices - 1) + "]:");
            }

            for (int i = 0; i < numEdges; i++) {
                int u = scanner.nextInt();
                int v = scanner.nextInt();

                if (u < 0 || u >= numVertices || v < 0 || v >= numVertices) {
                    System.err.println("Error: Vertex ID out of bounds in edge (" + u + ", " + v
                            + "). Expected range [0, " + (numVertices - 1) + "].");
                    return null;
                }
                graph.addEdge(u, v);
            }

            return graph;
        } catch (InputMismatchException e) {
            System.err.println("Error: Invalid integer input. Expected '|V| |E|' followed by '|E|' pairs of 'u v'.");
            return null;
        } catch (NoSuchElementException e) {
            System.err.println("Error: Incomplete input. Expected '|V| |E|' followed by '|E|' pairs of 'u v'.");
            return null;
        } catch (IllegalArgumentException e) {
            System.err.println("Input Error: " + e.getMessage());
            return null;
        }
    }
}