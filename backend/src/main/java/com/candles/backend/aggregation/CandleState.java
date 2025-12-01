package com.candles.backend.aggregation;

import com.candles.backend.domain.Candle;

public class CandleState {
    private final long bucketStart;
    private final double open;
    private double high;
    private double low;
    private double close;
    private double volume;

    public CandleState(double price, long bucketStart, double initialVolume) {
        this.bucketStart = bucketStart;
        this.open = price;
        this.high = price;
        this.low = price;
        this.close = price;
        this.volume = initialVolume;
    }

    public void update(double price, double tradeVolume) {
        this.high = Math.max(this.high, price);
        this.low = Math.min(this.low, price);
        this.close = price;
        this.volume += tradeVolume;
    }

    public Candle snapshot() {
        return new Candle(bucketStart, open, high, low, close, volume);
    }
}
