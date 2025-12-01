package com.candles.backend.domain;

public record Candle(long timeSeconds, double open, double high, double low, double close, double volume) {}