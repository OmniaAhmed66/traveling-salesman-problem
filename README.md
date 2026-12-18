# Traveling Salesman Problem (TSP)

Find the shortest route that visits every city once and returns to the start.

## Run
    javac -encoding UTF-8 TSP.java
    java TSP        # menu: solved example, your own cities, or random cities
Requires JDK 8 or newer. No other libraries.

## Algorithms
- **Held-Karp (dynamic programming):** always optimal. `C(S, j)` is the shortest path that starts at A, visits the set S and ends at j:
  `C(S, j) = min over i in S-{j} of C(S-{j}, i) + d(i, j)`
- **Nearest Neighbor + 2-opt (heuristic):** fast, not guaranteed optimal.

## Solved example
|   | A | B | C | D |
|---|---|---|---|---|
| A | 0 |10 |15 |20 |
| B |10 | 0 |35 |25 |
| C |15 |35 | 0 |30 |
| D |20 |25 |30 | 0 |

**Step 1, one city:** C({B},B)=10, C({C},C)=15, C({D},D)=20

**Step 2, two cities:**

| Set | End | Calculation | Cost |
|---|---|---|---|
| {B,C} | C | 10+35 | 45 |
| {B,C} | B | 15+35 | 50 |
| {B,D} | D | 10+25 | 35 |
| {B,D} | B | 20+25 | 45 |
| {C,D} | D | 15+30 | 45 |
| {C,D} | C | 20+30 | 50 |

**Step 3, set {B,C,D}:**
- End B: min(50+35, 45+25) = 70 (from D)
- End C: min(45+35, 35+30) = 65 (from D)
- End D: min(50+25, 45+30) = 75 (from C)

**Step 4, return to A:** min(70+10, 65+15, 75+20) = **80**

**Step 5, backtrack:** ending at B gives A → C → D → B → A = 15+30+25+10 = **80**.
The same cycle reversed, A → B → D → C → A, is equally optimal.

**Heuristic on the same data:** A → B (10) → D (25) → C (30) → A (15) = 80. 2-opt finds no improvement.

## Complexity (n = number of cities)
| Part | Time | Space |
|---|---|---|
| Distance matrix | O(n²) | O(n²) |
| Held-Karp | O(n²·2ⁿ) | O(n·2ⁿ) |
| Nearest Neighbor | O(n²) | O(n) extra |
| 2-opt | O(n²) per pass, O(p·n²) for p passes | O(n) extra |

**Why O(n²·2ⁿ)?** There are 2ⁿ⁻¹ subsets, up to n end cities for each, and up to n next cities to try from each state.
The table stores one value per (subset, end city), hence O(n·2ⁿ) space.

Brute force would be O(n!). The program limits exact solving to 16 cities because time and memory grow exponentially.
