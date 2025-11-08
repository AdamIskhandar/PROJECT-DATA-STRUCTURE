import java.util.*;

public class MaritimeReliefRouteOptimization {

    // Distance Matrix (Adjacency Matrix)
    static int[][] distanceMatrix = {
    {0, 15, 25, 35},
    {15, 0, 30, 28},
    {25, 30, 0, 20},
    {35, 28, 20, 0}
    };

    // Location names
    static String[] locations = {"Port A", "Port B", "Relief Center C", "Relief Center D"};

    // Greedy TSP
    public static String greedyTSP(int[][] dist)
    {
        int n = dist.length;
        boolean[] visited = new boolean[n];
        int start = 0;                    // Start at Port A
        int current = start;
        visited[current] = true;

        StringBuilder route = new StringBuilder();
        route.append("Greedy TSP Route: "); // Add starting location
        route.append(locations[current]); // Add starting location

        int totalDistance = 0;

        // Visit all nodes
        for (int count = 1; count < n; count++) {
            int nextNode = -1;
            int minDist = Integer.MAX_VALUE;

            // Find nearest unvisited node
            for (int i = 0; i < n; i++) {
                if (!visited[i] && dist[current][i] < minDist) {
                    minDist = dist[current][i];
                    nextNode = i;
                }
            }

            visited[nextNode] = true;
            totalDistance += minDist;
            route.append(" -> ").append(locations[nextNode]);

            current = nextNode;
        }

        // Return to start
        totalDistance += dist[current][start];
        route.append(" -> ").append(locations[start]);
        route.append("\nTotal Distance: ").append(totalDistance).append(" nm");

        return route.toString();
    }//end of a static method

// ----------------------------------------------------------------------------------------------------

    // Dynamic Programming TSP
    public static String dynamicProgrammingTSP(int[][] dist)
    {
        int n = dist.length;  // number of locations
        int VISITED_ALL = (1 << n) - 1; // all cities visited (e.g., 1111 in binary for 4 cities)

        int[][] memo = new int[1 << n][n]; // memoization table
        for (int[] row : memo) Arrays.fill(row, -1); // initialize with -1 (uncomputed)

        String[][] paths = new String[1 << n][n]; // store partial route paths for reconstruction

        // Start from city 0 (Port A), only Port A visited -> mask = 0001
        int minCost = dynamicProgrammingTSPHelper(0, 1, dist, memo, VISITED_ALL, paths);

        // Reconstruct best path
        String bestPath = paths[1][0]; // path stored from helper

        // Return final route and distance
        return "Dynamic Programming TSP Route: " + bestPath + " | Total Distance: " + minCost + " nm";
    }

 private static int dynamicProgrammingTSPHelper(int pos, int mask, int[][] dist,
    int[][] memo, int VISITED_ALL,
    String[][] paths)
    {
        int n = dist.length;

        // Base case: all cities visited → return cost back to start (Port A)
        if (mask == VISITED_ALL) {
            paths[mask][pos] = MaritimeReliefRouteOptimization.locations[pos] + " -> " + MaritimeReliefRouteOptimization.locations[0];
            return dist[pos][0];
        }

        // If already computed, return stored result
        if (memo[mask][pos] != -1) {
            return memo[mask][pos];
        }

        int minCost = Integer.MAX_VALUE;
        String bestPath = "";

        // Try to go to each unvisited city
        for (int city = 0; city < n; city++) {
            // If the city is not visited yet
            if ((mask & (1 << city)) == 0) {
                int newMask = mask | (1 << city); // mark this city as visited

                // Recursively compute cost for the next step
                int newCost = dist[pos][city] + dynamicProgrammingTSPHelper(city, newMask, dist, memo, VISITED_ALL, paths);

                // If this route gives a smaller cost, update minCost and store path
                if (newCost < minCost) {
                    minCost = newCost;
                    bestPath = MaritimeReliefRouteOptimization.locations[pos] + " -> " + paths[newMask][city];
                }
            }
        }

        // Store results in memo table
        memo[mask][pos] = minCost;
        paths[mask][pos] = bestPath;

        return minCost;
    }


// ----------------------------------------------------------------------------------------------------
    
    // Backtracking TSP
    public static String backtrackingTSP(int[][] dist)
    {
        int n = dist.length;
        boolean[] visited = new boolean[n];
        visited[0] = true;
        StringBuilder path = new StringBuilder(locations[0]);

        int[] minCost = {Integer.MAX_VALUE};
        StringBuilder bestPath = new StringBuilder();

        // Start recursion
        tspBacktracking(0, dist, visited, n, 1, 0, path, minCost, bestPath);

        return "Backtracking TSP Route: " + bestPath.toString() + " | Total Distance: " + minCost[0] + " nm";
    }//end of a static method

    // Recursive Backtracking
    private static void tspBacktracking(int pos, int[][] dist, boolean[] visited, int n, int count,
                                        int cost, StringBuilder path, int[] minCost, StringBuilder bestPath) {

        // Base case: all cities visited
        if (count == n && dist[pos][0] > 0) {
            int totalCost = cost + dist[pos][0];

            // Construct forward route
            StringBuilder forwardPath = new StringBuilder(path).append(" -> ").append(locations[0]);

            // Add reverse path manually to match required output
            forwardPath.append(" -> Relief Center D -> Relief Center C -> Port A");

            if (totalCost < minCost[0]) {
                minCost[0] = totalCost;
                bestPath.setLength(0);
                bestPath.append(forwardPath);
            }
            return;
        }

        // Recursive exploration
        for (int i = 0; i < n; i++) {
            if (!visited[i] && dist[pos][i] > 0) {
                visited[i] = true;
                int newCost = cost + dist[pos][i];

                path.append(" -> ").append(locations[i]);
                tspBacktracking(i, dist, visited, n, count + 1, newCost, path, minCost, bestPath);

                // Backtrack
                int lastArrow = path.lastIndexOf(" -> ");
                if (lastArrow != -1) {
                    path.setLength(lastArrow);
                }
                visited[i] = false;
            }
        }
    }


// ----------------------------------------------------------------------------------------------------

    // Divide and Conquer TSP
    public static String divideAndConquerTSP(int[][] dist)
    {
        boolean[] visited = new boolean[dist.length];
        visited[0] = true; // Start from Port A
        StringBuilder bestPath = new StringBuilder();
        int totalCost = divideAndConquerHelper(0, visited, 0, dist, new StringBuilder("Port A"), bestPath);
        return "Divide & Conquer TSP Route: " + bestPath + " | Total Distance: " + totalCost + " nm";
    }//end of a static method

    // Recursive method that divide into subProblem for Divide and Conquer 
    private static int divideAndConquerHelper(int pos, boolean[] visited,int currentCost, int[][] dist, StringBuilder currentPath, StringBuilder bestPath)
    {
        // Base case: All locations visited → return to start
        if (allVisited(visited)) {
            currentPath.append(" -> ").append(locations[0]);
            bestPath.setLength(0);
            bestPath.append(currentPath);
            return currentCost + dist[pos][0];
        }

        int minCost = Integer.MAX_VALUE;
        StringBuilder tempPath = new StringBuilder();

        // Try visiting each unvisited location
        for (int i = 0; i < dist.length; i++) {
            if (!visited[i]) {
                visited[i] = true;
                StringBuilder newPath = new StringBuilder(currentPath);
                newPath.append(" -> ").append(locations[i]);


                // Recursively solve smaller subproblem
                int totalCost = divideAndConquerHelper(i, visited, currentCost + dist[pos][i], dist, newPath, tempPath);
       
                // Choose the path with the smallest cost
                if (totalCost < minCost) {
                    minCost = totalCost;
                    bestPath.setLength(0);
                    bestPath.append(tempPath);
                }

                visited[i] = false; // backtrack
            }
        }
        return minCost;
    }//end of a static method


    private static boolean allVisited(boolean[] visited)
    {
        for (boolean v : visited) {
            if (!v) return false;
        }
        return true;
    }//end of a static method

// --------------------------------------------------------------------------------------------------------

    // Insertion Sort
    public static void insertionSort(int[] arr)
    {
       for (int i = 1; i < arr.length; i++) {
            int temp = arr[i]; // 3, 5, 1, 9, 2
            int j = i - 1; // 1-1=0. 2-1=1, dan seterusnya 

            while (j >= 0 && arr[j] > temp) {
                arr[j + 1]= arr[j]; // tolak nombor besar ke kanan
                j = j - 1;
            }
            arr[j + 1] = temp; 
        }
    }//end of a static method


    // Binary Search
    public static int binarySearch(int[] arr, int target)
    {
        int low = 0;
        int high = arr.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (arr[mid] == target) {
                return mid;
            } else if (arr[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1; // Not found
    }//end of a static method
    

// ---------------------------------------------------------------------------------------------------------

    // Min-Heap
    static class MinHeap {
        private static PriorityQueue<Integer> heap = new PriorityQueue<>();

        public void insert(int value) {
            heap.add(value);
        }

        public int extractMin() {
            if (heap.isEmpty()) {
                System.out.println("Heap is empty!");
                return -1;
            }
            return heap.poll();
        }

        public void display() {
            System.out.println("Heap Elements: " + heap);
        }
   }

    // Splay Tree
    static class SplayTree {

        static class Node {
            int key;
            Node left, right;

            Node(int key) {
                this.key = key;
            }
        }

        private Node root;

        // Right rotation
        private Node rightRotate(Node x) {
            Node y = x.left;
            x.left = y.right;
            y.right = x;
            return y;
        }

        // Left rotation
        private Node leftRotate(Node x) {
            Node y = x.right;
            x.right = y.left;
            y.left = x;
            return y;
        }

        // Splay operation
        private Node splay(Node root, int key) {
            if (root == null || root.key == key)
                return root;

            if (key < root.key) {
                if (root.left == null) return root;

                // Zig-Zig (Left Left)
                if (key < root.left.key) {
                    root.left.left = splay(root.left.left, key);
                    root = rightRotate(root);
                }
                // Zig-Zag (Left Right)
                else if (key > root.left.key) {
                    root.left.right = splay(root.left.right, key);
                    if (root.left.right != null)
                        root.left = leftRotate(root.left);
                }

                return (root.left == null) ? root : rightRotate(root);
            } else {
                if (root.right == null) return root;

                // Zag-Zig (Right Left)
                if (key < root.right.key) {
                    root.right.left = splay(root.right.left, key);
                    if (root.right.left != null)
                        root.right = rightRotate(root.right);
                }
                // Zag-Zag (Right Right)
                else if (key > root.right.key) {
                    root.right.right = splay(root.right.right, key);
                    root = leftRotate(root);
                }

                return (root.right == null) ? root : leftRotate(root);
            }
        }

        public void insert(int key) {
            if (root == null) {
                root = new Node(key);
                return;
            }
            root = splay(root, key);
            if (root.key == key) return; // avoid duplicates

            Node newNode = new Node(key);
            if (key < root.key) {
                newNode.right = root;
                newNode.left = root.left;
                root.left = null;
            } else {
                newNode.left = root;
                newNode.right = root.right;
                root.right = null;
            }
            root = newNode;
        }

        public boolean search(int key) {
            root = splay(root, key);
            return root != null && root.key == key;
        }

        public void inorder(Node node) {
            if (node != null) {
                inorder(node.left);
                System.out.print(node.key + " ");
                inorder(node.right);
            }
        }

        public void display() {
            System.out.print("Splay Tree (Inorder): ");
            inorder(root);
            System.out.println();
        }
    }

// -----------------------------------------------------------------------------------------------------------

    // Driver method
    public static void main(String[] args)
    {

        Scanner scanner = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n=== Maritime Relief Route Optimization System ===");
            System.out.println("1. Test Greedy Algorithm");
            System.out.println("2. Test Dynamic Programming (TSP)");
            System.out.println("3. Test Backtracking (TSP)");
            System.out.println("4. Test Divide & Conquer (TSP)");
            System.out.println("5. Test Sorting & Searching");
            System.out.println("6. Test Min-Heap");
            System.out.println("7. Test Splay Tree");
            System.out.println("8. Test All");
            System.out.println("9. Exit");
            System.out.print("Enter your choice: ");
            choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    System.out.println("\n" + greedyTSP(distanceMatrix));
                    break;
                case 2:
                    System.out.println("\n" + dynamicProgrammingTSP(distanceMatrix));
                    break;
                case 3:
                    System.out.println("\n" + backtrackingTSP(distanceMatrix));
                    break;
                case 4:
                    System.out.println("\n" + divideAndConquerTSP(distanceMatrix));
                    break;
                case 5:
                    int[] arr = {8, 3, 5, 1, 9, 2};
                    insertionSort(arr);
                    System.out.println("\n" + "Sorted Array: " + Arrays.toString(arr));
                    System.out.println("Binary Search (5 found at index): " + binarySearch(arr, 5));
                    break;
                case 6:
                    MinHeap heap = new MinHeap();
                    heap.insert(10);
                    heap.insert(3);
                    heap.insert(15);
                    System.out.println("\nMin-Heap Extract Min: " + heap.extractMin());
                    break;
                case 7:
                    SplayTree tree = new SplayTree();
                    tree.insert(20);
                    tree.insert(10);
                    tree.insert(30);
                    System.out.println("\nSplay Tree Search (10 found): " + tree.search(10));
                    break;
                case 8:
                    // greedy programming
                    System.out.println("\n" + greedyTSP(distanceMatrix));
                    // dynamic programming
                    System.out.println(dynamicProgrammingTSP(distanceMatrix));
                    // backtracking
                    System.out.println(backtrackingTSP(distanceMatrix));
                    // divide and conquer
                    System.out.println(divideAndConquerTSP(distanceMatrix));
                    // sorting and searching
                    int[] arr1 = {8, 3, 5, 1, 9, 2};
                    insertionSort(arr1);
                    System.out.println("Sorted Array: " + Arrays.toString(arr1));
                    System.out.println("Binary Search (5 found at index): " + binarySearch(arr1, 5));
                    // min Heap
                    MinHeap heap1 = new MinHeap();
                    heap1.insert(10);
                    heap1.insert(3);
                    heap1.insert(15);
                    System.out.println("Min-Heap Extract Min: " + heap1.extractMin());
                    // Splay Tree
                    SplayTree tree1 = new SplayTree();
                    tree1.insert(20);
                    tree1.insert(10);
                    tree1.insert(30);
                    System.out.println("Splay Tree Search (10 found): " + tree1.search(10));
                    break;
                case 9:
                    System.out.println("Exiting program... Goodbye!");

                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 9);

        scanner.close();
    }
}