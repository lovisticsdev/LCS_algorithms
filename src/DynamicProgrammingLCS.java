/**
 * Bottom-up dynamic programming solution for the Longest Common Subsequence problem.
 *
 * Time complexity: O(m * n)
 * Space complexity: O(m * n), because the full table is retained for reconstruction.
 */
public final class DynamicProgrammingLCS {
    private long comparisonCount;

    public LCSResult getLCS(String first, String second) {
        validateInput(first, second);
        comparisonCount = 0;

        long start = System.nanoTime();
        String lcs = solve(first, second);
        long elapsed = System.nanoTime() - start;

        return new LCSResult(lcs, comparisonCount, elapsed);
    }

    private String solve(String first, String second) {
        int m = first.length();
        int n = second.length();
        int[][] table = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                comparisonCount++;

                if (first.charAt(i - 1) == second.charAt(j - 1)) {
                    table[i][j] = table[i - 1][j - 1] + 1;
                } else {
                    table[i][j] = Math.max(table[i - 1][j], table[i][j - 1]);
                }
            }
        }

        return reconstruct(first, second, table);
    }

    private String reconstruct(String first, String second, int[][] table) {
        StringBuilder reversed = new StringBuilder();
        int i = first.length();
        int j = second.length();

        while (i > 0 && j > 0) {
            if (first.charAt(i - 1) == second.charAt(j - 1)) {
                reversed.append(first.charAt(i - 1));
                i--;
                j--;
            } else if (table[i - 1][j] > table[i][j - 1]) {
                i--;
            } else {
                j--;
            }
        }

        return reversed.reverse().toString();
    }

    private static void validateInput(String first, String second) {
        if (first == null || second == null) {
            throw new IllegalArgumentException("Input strings must not be null.");
        }
    }
}
