package com.candles.backend.ingest;

import com.candles.backend.aggregation.CandleAggregator;
import com.candles.backend.domain.CandleUpdate;
import com.candles.backend.domain.Interval;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
public class Publisher {
    private final Sinks.Many<CandleUpdate> candleSink =
            Sinks.many().replay().latest();
    public Publisher(TradeFeed tradeFeed, CandleAggregator agg) {
        tradeFeed.trades().subscribe(trade -> {
            candleSink.tryEmitNext(agg.aggregate(trade, Interval.S5));
            candleSink.tryEmitNext(agg.aggregate(trade, Interval.S10));
            candleSink.tryEmitNext(agg.aggregate(trade, Interval.M1));
            candleSink.tryEmitNext(agg.aggregate(trade, Interval.M15));
            candleSink.tryEmitNext(agg.aggregate(trade, Interval.H1));
        });
    }

    public Flux<CandleUpdate> candles() {
        return candleSink.asFlux();
    }
}
