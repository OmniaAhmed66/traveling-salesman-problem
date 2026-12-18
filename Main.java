import java.util.Random;
import java.util.Scanner;

public class Main {

    static void printResult(String title, double[][] dist, int[] tour, long nanos) {
        System.out.println(title);
        System.out.print("  Route : ");
        for (int city : tour) {
            System.out.print((city + 1) + " -> ");
        }
        System.out.println(tour[0] + 1);
        System.out.printf("  Length: %.2f%n", TSP.tourLength(dist, tour));
        System.out.printf("  Time  : %.3f ms%n%n", nanos / 1000000.0);
    }

    static void solve(double[][] dist) {
        if (dist.length <= 16) {
            long start = System.nanoTime();
            int[] best = TSP.heldKarp(dist);
            printResult("Held-Karp (exact)", dist, best, System.nanoTime() - start);
        } else {
            System.out.println("Held-Karp skipped: more than 16 cities.\n");
        }

        long start = System.nanoTime();
        int[] tour = TSP.nearestNeighbor(dist);
        TSP.twoOpt(dist, tour);
        printResult("Nearest Neighbor + 2-opt (heuristic)", dist, tour, System.nanoTime() - start);
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        while (true) {
            System.out.print("1) Solved example  2) Enter cities  3) Random cities  0) Exit: ");
            int choice = in.nextInt();
            if (choice == 0) break;

            if (choice == 1) {
                double[][] dist = {
                        {0, 10, 15, 20},
                        {10, 0, 35, 25},
                        {15, 35, 0, 30},
                        {20, 25, 30, 0}
                };
                solve(dist);
                continue;
            }

            System.out.print("Number of cities (at least 3): ");
            int n = in.nextInt();
            if (n < 3) {
                System.out.println("Need at least 3 cities.\n");
                continue;
            }

            double[][] points = new double[n][2];
            Random random = new Random();
            for (int i = 0; i < n; i++) {
                if (choice == 2) {
                    System.out.print("City " + (i + 1) + " (x y): ");
                    points[i][0] = in.nextDouble();
                    points[i][1] = in.nextDouble();
                } else {
                    points[i][0] = random.nextInt(100);
                    points[i][1] = random.nextInt(100);
                    System.out.println("City " + (i + 1) + ": (" + (int) points[i][0] + ", " + (int) points[i][1] + ")");
                }
            }

            System.out.println();
            solve(TSP.makeDistances(points));
        }
    }
}
