package com.jinloes.practice_plugin.run;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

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
     *     dividing by its unit count; used to judge whether the call cleared timer resolution and
     *     to compute sub-nanosecond per-unit ratios when {@code units > 0}
     * @param units number of work units per call ({@code 0} when omitted by older reports)
     */
    public record Sample(int size, long nanos, long bytes, long rawNanos, long units) {
        public Sample {
            if (size <= 0) {
                throw new IllegalArgumentException("Sample size must be positive: " + size);
            }
        }

        public Sample(int size, long nanos, long bytes, long rawNanos) {
            this(size, nanos, bytes, rawNanos, 0);
        }

        /** Sub-nanosecond per-unit time when {@code units > 0}, otherwise the integer {@code nanos}. */
        double nanosPerUnit() {
            return units > 0 && rawNanos >= 0 ? (double) rawNanos / units : nanos;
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
                    sample.size(), time(sample), bytes(sample.bytes())));
        }
        text.append("\nTime:  ").append(timeClass).append(compare(timeClass, intendedTime, acceptedTime));
        String timeBasis = ratioBasis(timeClass, samples,
                samples.stream().map(Sample::nanosPerUnit).toList(), "runtime");
        if (!timeBasis.isEmpty()) {
            text.append("\nTime basis: ").append(timeBasis);
        }
        text.append("\nSpace: ").append(spaceClass).append(compare(spaceClass, intendedSpace, acceptedSpace));
        String spaceBasis = spaceBasis(spaceClass, samples);
        if (!spaceBasis.isEmpty()) {
            text.append("\nSpace basis: ").append(spaceBasis);
        }
        if (!note.isBlank()) {
            text.append("\n").append(note);
        }
        text.append("\nMeasured on this machine under load (empirical benchmark, not static code analysis); ")
                .append("it indicates growth, not proof of complexity. ")
                .append("Use Ask AI Coach for a line-by-line Big-O derivation.");
        return text.toString();
    }

    private static String spaceBasis(String spaceClass, List<Sample> samples) {
        if ("O(1)".equals(spaceClass)) {
            long peak = samples.stream().mapToLong(Sample::bytes).max().orElse(-1);
            if (peak >= 0 && peak < ComplexityAnalysis.CONSTANT_SPACE_BYTES) {
                return "peak allocation " + bytes(peak) + " is below the 8 KiB constant-space threshold";
            }
        }
        return ratioBasis(spaceClass, samples,
                samples.stream().map(sample -> (double) sample.bytes()).toList(), "allocation");
    }

    private static String ratioBasis(String growthClass, List<Sample> samples, List<Double> values, String metric) {
        String band = ComplexityAnalysis.growthBand(growthClass);
        if (band.isEmpty()) {
            return "";
        }
        List<Double> ratios = ComplexityAnalysis.doublingRatios(samples, values);
        if (ratios.size() < 2) {
            return "";
        }
        double median = ComplexityAnalysis.median(ratios);
        String joined = ratios.stream()
                .map(r -> String.format(Locale.ROOT, "%.2fx", r))
                .collect(Collectors.joining(", "));
        return String.format(Locale.ROOT,
                "doubling n scaled %s by %.2fx (ratios: %s; %s -> %s)",
                metric, median, joined, band, growthClass);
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

    private static String time(Sample sample) {
        if (sample.units() > 0 && sample.rawNanos() >= 0) {
            double perUnit = sample.nanosPerUnit();
            if (perUnit < 10.0) {
                return String.format(Locale.ROOT, "%.2f ns", perUnit);
            }
        }
        return time(sample.nanos());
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
