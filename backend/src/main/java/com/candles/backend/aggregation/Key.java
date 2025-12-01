package com.candles.backend.aggregation;

import com.candles.backend.domain.Interval;

public record Key(String symbol, Interval interval, long bucketStart) {}