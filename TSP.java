import java.util.*;

/** Exact (Held-Karp) and heuristic (Nearest Neighbor + 2-opt) TSP solvers. City 0 is the start. */
public class TSP {
    public static double length(double[][] d, int[] tour) {
        double sum = 0;
        for (int i = 0; i < tour.length; i++) sum += d[tour[i]][tour[(i + 1) % tour.length]];
        return sum;
    }

    /** Dynamic programming. Time O(n^2 * 2^n), space O(n * 2^n). Needs n >= 2. */
    public static int[] heldKarp(double[][] d) {
        int n = d.length, m = n - 1, full = (1 << m) - 1;
        double[][] cost = new double[1 << m][m];
        int[][] parent = new int[1 << m][m];
        for (double[] row : cost) Arrays.fill(row, Double.MAX_VALUE);
        for (int j = 0; j < m; j++) { cost[1 << j][j] = d[0][j + 1]; parent[1 << j][j] = -1; }
        for (int mask = 1; mask <= full; mask++)
            for (int j = 0; j < m; j++) {
                if ((mask & (1 << j)) == 0) continue;
                for (int k = 0; k < m; k++) {
                    if ((mask & (1 << k)) != 0) continue;
                    int next = mask | (1 << k);
                    double c = cost[mask][j] + d[j + 1][k + 1];
                    if (c < cost[next][k]) { cost[next][k] = c; parent[next][k] = j; }
                }
            }
        int last = 0;
        for (int j = 1; j < m; j++)
            if (cost[full][j] + d[j + 1][0] < cost[full][last] + d[last + 1][0]) last = j;
        int[] tour = new int[n];
        for (int i = n - 1, mask = full; i > 0; i--) {   // walk the parents back
            tour[i] = last + 1;
            int prev = parent[mask][last];
            mask ^= 1 << last;
            last = prev;
        }
        return tour;
    }

    /** Nearest Neighbor O(n^2), then 2-opt O(n^2) per pass. */
    public static int[] heuristic(double[][] d) {
        int n = d.length;
        int[] t = new int[n];
        boolean[] used = new boolean[n];
        used[0] = true;
        for (int i = 1; i < n; i++) {
            int best = -1;
            for (int c = 0; c < n; c++)
                if (!used[c] && (best < 0 || d[t[i - 1]][c] < d[t[i - 1]][best])) best = c;
            t[i] = best;
            used[best] = true;
        }
        boolean improved = true;
        while (improved) {
            improved = false;
            for (int i = 0; i < n - 1; i++)
                for (int j = i + 2; j < n; j++) {
                    int a = t[i], b = t[i + 1], c = t[j], e = t[(j + 1) % n];
                    if (a != e && d[a][c] + d[b][e] < d[a][b] + d[c][e] - 1e-9) {
                        for (int l = i + 1, r = j; l < r; l++, r--) { int x = t[l]; t[l] = t[r]; t[r] = x; }
                        improved = true;
                    }
                }
        }
        return t;
    }

    static String name(int c) { return c < 26 ? String.valueOf((char) ('A' + c)) : "C" + (c + 1); }

    static void report(String title, double[][] d, int[] tour, double ms) {
        StringBuilder path = new StringBuilder();
        for (int c : tour) path.append(name(c)).append(" -> ");
        System.out.printf("%s%n  Route : %s%s%n  Length: %.2f%n  Time  : %.3f ms%n%n",
                title, path, name(tour[0]), length(d, tour), ms);
    }

    static void solve(double[][] d) {
        long t = System.nanoTime();
        int[] best = d.length <= 16 ? heldKarp(d) : null;
        double exactMs = (System.nanoTime() - t) / 1e6;
        t = System.nanoTime();
        int[] fast = heuristic(d);
        double fastMs = (System.nanoTime() - t) / 1e6;
        if (best != null) report("Held-Karp (exact)", d, best, exactMs);
        else System.out.println("Held-Karp skipped: more than 16 cities.\n");
        report("Nearest Neighbor + 2-opt (heuristic)", d, fast, fastMs);
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.print("1) Solved example (A,B,C,D)  2) Enter cities  3) Random cities  0) Exit: ");
            String choice = in.next();
            if (choice.equals("0")) return;
            if (choice.equals("1")) {
                solve(new double[][]{{0, 10, 15, 20}, {10, 0, 35, 25}, {15, 35, 0, 30}, {20, 25, 30, 0}});
                continue;
            }
            System.out.print("Number of cities (at least 3): ");
            int n = in.nextInt();
            if (n < 3) { System.out.println("Need at least 3 cities.\n"); continue; }
            double[][] p = new double[n][2];
            Random r = new Random();
            for (int i = 0; i < n; i++) {
                if (choice.equals("2")) {
                    System.out.printf("City %d (x y): ", i + 1);
                    p[i][0] = in.nextDouble();
                    p[i][1] = in.nextDouble();
                } else {
                    p[i][0] = r.nextInt(100);
                    p[i][1] = r.nextInt(100);
                    System.out.printf("City %d: (%.0f, %.0f)%n", i + 1, p[i][0], p[i][1]);
                }
            }
            double[][] d = new double[n][n];
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++) d[i][j] = Math.hypot(p[i][0] - p[j][0], p[i][1] - p[j][1]);
            System.out.println();
            solve(d);
        }
    }
}
