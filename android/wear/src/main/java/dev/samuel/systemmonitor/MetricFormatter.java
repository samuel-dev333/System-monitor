package dev.samuel.systemmonitor;

import java.util.Locale;

/** Java formatting boundary shared by the Wear OS Kotlin presentation layer. */
public final class MetricFormatter {
    private MetricFormatter() {}

    public static String formatMemory(long usedMb, long totalMb) {
        long safeTotal = Math.max(0L, totalMb);
        long safeUsed = Math.max(0L, Math.min(usedMb, safeTotal));
        return String.format(Locale.ROOT, "%d / %d MB", safeUsed, safeTotal);
    }

    public static int percentage(long part, long total) {
        if (total <= 0L) return 0;
        return (int) Math.max(0L, Math.min(100L, (part * 100L) / total));
    }
}
