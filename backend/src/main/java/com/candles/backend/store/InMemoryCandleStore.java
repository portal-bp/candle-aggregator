package com.candles.backend.store;

import com.candles.backend.aggregation.Key;
import com.candles.backend.domain.Candle;
import com.candles.backend.domain.Interval;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// stores trades
public class InMemoryCandleStore {
    private final ConcurrentHashMap<Key, Candle> storage = new ConcurrentHashMap<>();

    public void upsert(String symbol, Interval interval, Candle candle) {
        storage.put(new Key(symbol, interval, candle.timeSeconds()), candle);
    }

    public List<Candle> query(String symbol, Interval interval, long fromInclusive, long toInclusive) {
        return storage.entrySet().stream()
                .filter(e -> e.getKey().symbol().equals(symbol)
                        && e.getKey().interval().equals(interval)
                        && e.getKey().bucketStart() >= fromInclusive
                        && e.getKey().bucketStart() <= toInclusive)
                .sorted(Comparator.comparingLong(e -> e.getKey().bucketStart()))
                .map(Map.Entry::getValue)
                .toList();
    }
}