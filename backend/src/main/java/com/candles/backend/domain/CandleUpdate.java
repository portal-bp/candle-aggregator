package com.candles.backend.domain;

public record CandleUpdate(
    String symbol,
    String interval,
    long time,
    double open,
    double high,
    double low,
    double close,
    double volume) {}
