package com.jinloes.practice_plugin.run;

import java.util.List;
import java.util.Objects;

/**
 * A measured scaling profile for one solution. The measurement is empirical, so the classes it
 * reports are ranges that timing can actually distinguish, never a proof of complexity.
 */
public record ComplexityReport(
        String unit,
        String timeClass,
        String spaceClass,
        List<Sample> samples,
        String note
) {
    public static final String INCONCLUSIVE = "inconclusive";

    /**
     * @param nanos time per {@link #unit}, for display; can be legitimately tiny for fast operations
     * @param rawNanos the total wall-clock time this sample's measured call actually took, before
     *     dividing by its unit count; used only to judge whether {@code nanos} is trustworthy, since
     *     a tiny {@code nanos} value is fine when {@code rawNanos} was comfortably above timer
     *     resolution, and unreliable when it was not
     */
    public record Sample(int size, long nanos, long bytes, long rawNanos) {
        public Sample {
            if (size <= 0) {
                throw new IllegalArgumentException("Sample size must be positive: " + size);
            }
        }
    }

    public ComplexityReport {
        unit = Objects.requireNonNull(unit, "unit");
        timeClass = Objects.requireNonNull(timeClass, "timeClass");
        spaceClass = Objects.requireNonNull(spaceClass, "spaceClass");
        samples = List.copyOf(Objects.requireNonNull(samples, "samples"));
        note = Objects.requireNonNull(note, "note");
    }

    public String render(String intendedTime, String intendedSpace) {
        return render(intendedTime, intendedSpace, null, null);
    }

    public String render(String intendedTime, String intendedSpace, String acceptedTime, String acceptedSpace) {
        StringBuilder text = new StringBuilder("Measured scaling (per ").append(unit).append(")\n");
        text.append(String.format("%10s  %14s  %14s%n", "n", "time", "allocated"));
        for (Sample sample : samples) {
            text.append(String.format("%10d  %14s  %14s%n",
                    sample.size(), time(sample.nanos()), bytes(sample.bytes())));
        }
        text.append("\nTime:  ").append(timeClass).append(compare(timeClass, intendedTime, acceptedTime))
                .append("\nSpace: ").append(spaceClass).append(compare(spaceClass, intendedSpace, acceptedSpace));
        if (!note.isBlank()) {
            text.append("\n").append(note);
        }
        text.append("\nMeasured on this machine under load; it indicates growth, not proof of complexity.");
        return text.toString();
    }

    private static String compare(String measured, String intended, String accepted) {
        if (intended == null || intended.isBlank()) {
            return "";
        }
        if (INCONCLUSIVE.equals(measured)) {
            return " (intended " + intended + "; measurement was inconclusive)";
        }
        if (measured.contains(intended)) {
            return " (consistent with the intended " + intended + ")";
        }
        if (accepted != null && !accepted.isBlank() && measured.contains(accepted)) {
            return " (consistent with interview-accepted " + accepted + "; optimal is " + intended + ")";
        }
        return " (intended " + intended + ")";
    }

    private static String time(long nanos) {
        if (nanos < 0) {
            return "-";
        }
        if (nanos < 10_000) {
            return nanos + " ns";
        }
        if (nanos < 10_000_000) {
            return nanos / 1_000 + " us";
        }
        return nanos / 1_000_000 + " ms";
    }

    private static String bytes(long value) {
        if (value < 0) {
            return "-";
        }
        if (value < 10_240) {
            return value + " B";
        }
        if (value < 10_485_760) {
            return value / 1024 + " KiB";
        }
        return value / 1_048_576 + " MiB";
    }
}
