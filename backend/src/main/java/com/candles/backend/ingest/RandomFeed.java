package com.candles.backend.ingest;

import com.candles.backend.aggregation.CandleAggregator;
import com.candles.backend.configuration.FeedProperties;
import com.candles.backend.domain.BidAskEvent;
import com.candles.backend.domain.Interval;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
public class RandomFeed {
    private final CandleAggregator agg;
    private final Clock clock;
    private final FeedProperties feedProps;
    private final Random rnd = new Random();
    private final Map<String, Double> lastCloses = new HashMap<>();

    private final List<String> symbols = List.of("BTC-USD", "ETH-USD");
    private final List<Interval> intervals = List.of(Interval.S5, Interval.S10, Interval.M1, Interval.M15, Interval.H1);

    private final Sinks.Many<BidAskEvent> quoteSink =
            Sinks.many().multicast().onBackpressureBuffer();

    public RandomFeed(CandleAggregator agg, Clock clock, FeedProperties feedProps) {
        this.agg = agg;
        this.clock = clock;
        this.feedProps = feedProps;
    }

    @Scheduled(fixedRate = 1000)
    public void tick() {
        long ts = Instant.now(clock).getEpochSecond();

        for (String sym : symbols) {
            double open = lastCloses.computeIfAbsent(sym,
                    s -> feedProps.getBasePrices().getOrDefault(s, 29500.0));

            double close = open + rnd.nextGaussian() * feedProps.getVolatility().getOrDefault(sym, 20.0);
            double spread = Math.abs(rnd.nextGaussian());

            lastCloses.put(sym, close);
            BidAskEvent bae = new BidAskEvent(sym, close - spread, close + spread, ts);
            agg.onEvent(bae, intervals);
            quoteSink.tryEmitNext(bae);
        }
    }

    public Flux<BidAskEvent> quotes() {
        return quoteSink.asFlux();
    }
}
