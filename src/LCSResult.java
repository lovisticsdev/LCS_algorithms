/**
 * Immutable result object for one Longest Common Subsequence algorithm run.
 */
public final class LCSResult {
    private final String lcsContent;
    private final long comparisonCount;
    private final long executionTimeNanos;

    public LCSResult(String lcsContent, long comparisonCount, long executionTimeNanos) {
        this.lcsContent = lcsContent == null ? "" : lcsContent;
        this.comparisonCount = comparisonCount;
        this.executionTimeNanos = executionTimeNanos;
    }

    public String getLcsContent() {
        return lcsContent;
    }

    public int getLcsLength() {
        return lcsContent.length();
    }

    public long getComparisonCount() {
        return comparisonCount;
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    public double getExecutionTimeMillis() {
        return executionTimeNanos / 1_000_000.0;
    }

    @Override
    public String toString() {
        return new StringBuilder()
            .append("LCS: ").append(lcsContent).append(System.lineSeparator())
            .append("LCS Length: ").append(getLcsLength()).append(System.lineSeparator())
            .append("Comparisons: ").append(comparisonCount).append(System.lineSeparator())
            .append("Execution Time: ").append(executionTimeNanos).append(" ns")
            .append(String.format(" (%.6f ms)", getExecutionTimeMillis()))
            .toString();
    }
}
