package com.candles.backend.ingest;

import com.candles.backend.domain.BidAskEvent;
import com.candles.backend.domain.TradeEvent;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.Optional;
import java.util.Random;

@Component
public class TradeFeed {
    private final Random random = new Random();
    private final double tradeProbability = 0.5;
    private final double minVolume = 0.01;
    private final double maxVolume = 2.0;

    private final Sinks.Many<TradeEvent> tradeSink =
            Sinks.many().multicast().onBackpressureBuffer();

    public TradeFeed(RandomFeed randomFeed) {
        randomFeed.quotes().subscribe(quote -> {
            if (random.nextDouble() < tradeProbability) {
                // emulate price of trade
                double mid = (quote.bid() + quote.ask()) / 2.0;
                // emulate volume
                double volume = minVolume + random.nextDouble() * (maxVolume - minVolume);
                TradeEvent trade = new TradeEvent(quote.symbol(), mid, volume, quote.timestampSeconds());
                tradeSink.tryEmitNext(trade);
            }
        });
    }

    public Flux<TradeEvent> trades() {
        return tradeSink.asFlux();
    }
}
