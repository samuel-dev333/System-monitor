import dev.samuel.systemmonitor.MetricFormatter;

public final class MetricFormatterTest {
    public static void main(String[] args) {
        require("512 / 1024 MB".equals(MetricFormatter.formatMemory(512, 1024)), "normal memory formatting");
        require("0 / 0 MB".equals(MetricFormatter.formatMemory(-1, 0)), "invalid memory values");
        require("100 / 100 MB".equals(MetricFormatter.formatMemory(120, 100)), "used memory clamp");
        require(MetricFormatter.percentage(1, 4) == 25, "percentage");
        require(MetricFormatter.percentage(1, 0) == 0, "zero denominator");
        System.out.println("Java metrics formatter tests passed.");
    }

    private static void require(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }
}
