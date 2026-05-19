/**
 * Naive recursive solution for the Longest Common Subsequence problem.
 *
 * This implementation intentionally does not memoize subproblems. It is useful
 * as a correctness baseline and for observing exponential growth on small input
 * sizes. The caller should avoid running it on large pairs.
 */
public final class BruteForceLCS {
    private long comparisonCount;

    public LCSResult getLCS(String first, String second) {
        validateInput(first, second);
        comparisonCount = 0;

        long start = System.nanoTime();
        String lcs = solve(first, second, first.length(), second.length());
        long elapsed = System.nanoTime() - start;

        return new LCSResult(lcs, comparisonCount, elapsed);
    }

    private String solve(String first, String second, int firstLength, int secondLength) {
        if (firstLength == 0 || secondLength == 0) {
            return "";
        }

        comparisonCount++;

        if (first.charAt(firstLength - 1) == second.charAt(secondLength - 1)) {
            return solve(first, second, firstLength - 1, secondLength - 1)
                + first.charAt(firstLength - 1);
        }

        String withoutFirstLast = solve(first, second, firstLength - 1, secondLength);
        String withoutSecondLast = solve(first, second, firstLength, secondLength - 1);

        return withoutFirstLast.length() > withoutSecondLast.length()
            ? withoutFirstLast
            : withoutSecondLast;
    }

    private static void validateInput(String first, String second) {
        if (first == null || second == null) {
            throw new IllegalArgumentException("Input strings must not be null.");
        }
    }
}
