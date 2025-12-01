package com.candles.backend.domain;

public record BidAskEvent(String symbol, double bid, double ask, long timestampSeconds) {}