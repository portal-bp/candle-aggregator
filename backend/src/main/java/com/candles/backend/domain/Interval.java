package com.candles.backend.domain;

public enum Interval {
    S5(5, "5s"), S10(10, "10s"), M1(60, "1m"), M15(900, "15m"), H1(3600, "1h");

    public final int seconds;
    public final String label;

    Interval(int seconds, String label) { this.seconds = seconds; this.label = label; }

    // floor it
    public long bucketStart(long tsSeconds) { return (tsSeconds / seconds) * seconds; }

    public static Interval parse(String s) {
        return switch (s) {
            case "5s" -> S5;
            case "10s" -> S10;
            case "1m" -> M1;
            case "15m" -> M15;
            case "1h" -> H1;
            default -> throw new IllegalArgumentException("Unsupported interval: " + s);
        };
    }
}