package com.candles.backend.aggregation;

import com.candles.backend.domain.*;
import com.candles.backend.store.InMemoryCandleStore;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CandleAggregator {

    private final ConcurrentHashMap<Key, CandleState> states = new ConcurrentHashMap<>();
    private final InMemoryCandleStore store = new InMemoryCandleStore();

    public CandleUpdate aggregate(TradeEvent e, Interval iv) {
        long bucket = iv.bucketStart(e.timestampSeconds());
        Key key = new Key(e.symbol(), iv, bucket);

        CandleState state = states.compute(key, (k, s) -> {
            if (s == null) return new CandleState(e.price(), bucket, e.volume());
            s.update(e.price(), e.volume());
            return s;
        });

        Candle snap = state.snapshot();
        store.upsert(e.symbol(), iv, snap);
        return new CandleUpdate(e.symbol(), iv.name(), snap.timeSeconds(),
                snap.open(), snap.high(), snap.low(), snap.close(), snap.volume());
    }


    public void onEvent(BidAskEvent e, Collection<Interval> intervals) {
        double mid = (e.bid() + e.ask()) / 2.0;
        for (Interval iv : intervals) {
            long bucket = iv.bucketStart(e.timestampSeconds());
            Key key = new Key(e.symbol(), iv, bucket);

            CandleState state = states.compute(key, (k, s) -> {
                if (s == null) {
                    return new CandleState(mid, bucket, 0); // volume = 0, no trade
                } else {
                    s.update(mid, 0);
                    return s;
                }
            });
        }
    }

    public List<Candle> getRange(String symbol, Interval interval, long from, long to) {
        long fromBucket = interval.bucketStart(from);
        long toBucket   = interval.bucketStart(to);
        return store.query(symbol, interval, fromBucket, toBucket);
    }

    public ConcurrentHashMap<Key, CandleState> getStates() {
        return states;
    }
}
