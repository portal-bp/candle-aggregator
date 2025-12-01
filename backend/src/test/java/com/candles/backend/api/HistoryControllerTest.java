package com.candles.backend.api;

import com.candles.backend.aggregation.CandleAggregator;
import com.candles.backend.domain.Interval;
import com.candles.backend.domain.TradeEvent;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class HistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CandleAggregator agg;

    @ParameterizedTest
    @EnumSource(value = Interval.class, names = {"M1", "M15"})
    void historyEndpointReturnsCandlesFromTrades(Interval interval) throws Exception {
        Clock fixedClock = Clock.fixed(Instant.ofEpochSecond(1_700_000_000L), ZoneOffset.UTC);
        long t = Instant.now(fixedClock).getEpochSecond();

        var intervals = List.of(interval);

        // Feed 3 trades into aggregator
        agg.aggregate(new TradeEvent("BTC-USD", 100.5, 1.0, t), interval);       // open
        agg.aggregate(new TradeEvent("BTC-USD", 99.5, 2.0, t + 10), interval);   // low
        agg.aggregate(new TradeEvent("BTC-USD", 102.5, 3.0, t + 20), interval);  // high/close

        long expectedBucket = interval.bucketStart(t);

        var request = mockMvc.perform(get("/history")
                        .param("symbol", "BTC-USD")
                        .param("interval", interval.label)
                        .param("from", String.valueOf(t))
                        .param("to", String.valueOf(t + 60)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.s").value("ok"))
                .andExpect(jsonPath("$.t[0]").value(expectedBucket));

            // All trades aggregated in same bucket
            request.andExpect(jsonPath("$.o[0]").value(100.5))
                    .andExpect(jsonPath("$.h[0]").value(102.5))
                    .andExpect(jsonPath("$.l[0]").value(99.5))
                    .andExpect(jsonPath("$.c[0]").value(102.5))
                    .andExpect(jsonPath("$.v[0]").value(6.0)); // sum of volumes

    }
}