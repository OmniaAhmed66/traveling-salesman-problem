# Traveling Salesman Problem (TSP)

Find the shortest route that visits every city once and returns to the start.

## Run
    javac -encoding UTF-8 *.java
    java Main

Requires JDK 8 or newer. The program prints cities as numbers (1 = A, 2 = B, 3 = C, 4 = D).

## Algorithms
- **Held-Karp (dynamic programming):** always finds the best route.
- **Nearest Neighbor + 2-opt:** fast, but not always the best route.

## Solved example
|   | A | B | C | D |
|---|---|---|---|---|
| A | 0 | 10 | 15 | 20 |
| B | 10 | 0 | 35 | 25 |
| C | 15 | 35 | 0 | 30 |
| D | 20 | 25 | 30 | 0 |

Start at A. For each set of visited cities and last city, keep the shortest cost so far.

- **1 city:** B = 10, C = 15, D = 20
- **2 cities:**
  - {B,C}: end C = 10+35 = 45, end B = 15+35 = 50
  - {B,D}: end D = 10+25 = 35, end B = 20+25 = 45
  - {C,D}: end D = 15+30 = 45, end C = 20+30 = 50
- **3 cities {B,C,D}:**
  - end B = min(50+35, 45+25) = 70
  - end C = min(45+35, 35+30) = 65
  - end D = min(50+25, 45+30) = 75
- **Return to A:** min(70+10, 65+15, 75+20) = **80**

Best route: A → B → D → C → A = 10+25+30+15 = **80**

## Complexity (n = number of cities)
| Algorithm | Time | Space |
|---|---|---|
| Held-Karp | O(n²·2ⁿ) | O(n·2ⁿ) |
| Nearest Neighbor + 2-opt | O(n²) per pass | O(n²) |

Held-Karp checks 2ⁿ subsets, with n end cities and n next cities each, so time is O(n²·2ⁿ). It stores one value per subset and end city, so space is O(n·2ⁿ). That's why the program only runs it for 16 cities or fewer. Brute force would be O(n!).
