import java.util.*;

public class TSP {

    static double tourLength(double[][] dist, int[] tour) {
        double total = 0;
        for (int i = 0; i < tour.length; i++) {
            int from = tour[i];
            int to = tour[(i + 1) % tour.length];
            total += dist[from][to];
        }
        return total;
    }

    static int[] heldKarp(double[][] dist) {
        int n = dist.length;
        int others = n - 1;
        int full = (1 << others) - 1;

        double[][] cost = new double[1 << others][others];
        int[][] from = new int[1 << others][others];
        for (double[] row : cost) {
            Arrays.fill(row, Double.MAX_VALUE);
        }

        for (int j = 0; j < others; j++) {
            cost[1 << j][j] = dist[0][j + 1];
            from[1 << j][j] = -1;
        }

        for (int mask = 1; mask <= full; mask++) {
            for (int last = 0; last < others; last++) {
                if ((mask & (1 << last)) == 0) continue;
                for (int next = 0; next < others; next++) {
                    if ((mask & (1 << next)) != 0) continue;
                    int newMask = mask | (1 << next);
                    double newCost = cost[mask][last] + dist[last + 1][next + 1];
                    if (newCost < cost[newMask][next]) {
                        cost[newMask][next] = newCost;
                        from[newMask][next] = last;
                    }
                }
            }
        }

        int last = 0;
        double best = Double.MAX_VALUE;
        for (int j = 0; j < others; j++) {
            double total = cost[full][j] + dist[j + 1][0];
            if (total < best) {
                best = total;
                last = j;
            }
        }

        int[] tour = new int[n];
        int mask = full;
        for (int i = n - 1; i >= 1; i--) {
            tour[i] = last + 1;
            int previous = from[mask][last];
            mask = mask - (1 << last);
            last = previous;
        }
        return tour;
    }

    static int[] nearestNeighbor(double[][] dist) {
        int n = dist.length;
        int[] tour = new int[n];
        boolean[] visited = new boolean[n];
        visited[0] = true;

        for (int i = 1; i < n; i++) {
            int current = tour[i - 1];
            int nearest = -1;
            for (int city = 0; city < n; city++) {
                if (visited[city]) continue;
                if (nearest == -1 || dist[current][city] < dist[current][nearest]) {
                    nearest = city;
                }
            }
            tour[i] = nearest;
            visited[nearest] = true;
        }
        return tour;
    }

    static void twoOpt(double[][] dist, int[] tour) {
        int n = tour.length;
        boolean improved = true;

        while (improved) {
            improved = false;
            for (int i = 0; i < n - 1; i++) {
                for (int j = i + 2; j < n; j++) {
                    int a = tour[i];
                    int b = tour[i + 1];
                    int c = tour[j];
                    int d = tour[(j + 1) % n];
                    if (a == d) continue;

                    double oldLength = dist[a][b] + dist[c][d];
                    double newLength = dist[a][c] + dist[b][d];
                    if (newLength < oldLength - 0.000001) {
                        reverse(tour, i + 1, j);
                        improved = true;
                    }
                }
            }
        }
    }

    static void reverse(int[] tour, int left, int right) {
        while (left < right) {
            int temp = tour[left];
            tour[left] = tour[right];
            tour[right] = temp;
            left++;
            right--;
        }
    }

    static double[][] makeDistances(double[][] points) {
        int n = points.length;
        double[][] dist = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double dx = points[i][0] - points[j][0];
                double dy = points[i][1] - points[j][1];
                dist[i][j] = Math.sqrt(dx * dx + dy * dy);
            }
        }
        return dist;
    }

    static void printResult(String title, double[][] dist, int[] tour, long nanos) {
        System.out.println(title);
        System.out.print("  Route : ");
        for (int city : tour) {
            System.out.print((city + 1) + " -> ");
        }
        System.out.println(tour[0] + 1);
        System.out.printf("  Length: %.2f%n", tourLength(dist, tour));
        System.out.printf("  Time  : %.3f ms%n%n", nanos / 1000000.0);
    }

    static void solve(double[][] dist) {
        if (dist.length <= 16) {
            long start = System.nanoTime();
            int[] best = heldKarp(dist);
            printResult("Held-Karp (exact)", dist, best, System.nanoTime() - start);
        } else {
            System.out.println("Held-Karp skipped: more than 16 cities.\n");
        }

        long start = System.nanoTime();
        int[] tour = nearestNeighbor(dist);
        twoOpt(dist, tour);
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
            solve(makeDistances(points));
        }
    }
}
