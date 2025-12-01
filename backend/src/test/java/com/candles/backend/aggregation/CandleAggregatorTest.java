package com.candles.backend.aggregation;

import com.candles.backend.domain.*;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CandleAggregatorTest {

    @Test
    void aggregatesOHLCFromQuotesReactive() {
        // given
        CandleAggregator aggregator = new CandleAggregator();
        Interval iv = Interval.S5; // 5-second bucket
        String symbol = "AAPL";

        // simulate a sequence of quotes (bid/ask events)
        BidAskEvent e1 = new BidAskEvent(symbol, 100.0, 102.0, 1L); // mid = 101
        BidAskEvent e2 = new BidAskEvent(symbol, 101.0, 103.0, 2L); // mid = 102
        BidAskEvent e3 = new BidAskEvent(symbol,  99.0, 101.0, 3L); // mid = 100
        BidAskEvent e4 = new BidAskEvent(symbol, 102.0, 104.0, 4L); // mid = 103

        // when: feed events into aggregator
        aggregator.onEvent(e1, Set.of(iv));
        aggregator.onEvent(e2, Set.of(iv));
        aggregator.onEvent(e3, Set.of(iv));
        aggregator.onEvent(e4, Set.of(iv));

        // then: inspect the in-memory CandleState snapshot
        long bucket = iv.bucketStart(1L);
        Key key = new Key(symbol, iv, bucket);
        CandleState state = aggregator.getStates().get(key);
        assertThat(state).isNotNull();

        Candle c = state.snapshot();
        assertThat(c.open()).isEqualTo(101.0);   // first mid
        assertThat(c.high()).isEqualTo(103.0);   // max mid
        assertThat(c.low()).isEqualTo(100.0);    // min mid
        assertThat(c.close()).isEqualTo(103.0);  // last mid
        assertThat(c.volume()).isEqualTo(0);     // quotes, not trades
    }
}