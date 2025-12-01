package com.candles.backend.domain;

public record TradeEvent(String symbol, double price, double volume, long timestampSeconds) {}