package com.candles.backend.api;

import com.candles.backend.aggregation.CandleAggregator;
import com.candles.backend.domain.Candle;
import com.candles.backend.domain.Interval;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/history")
public class HistoryController {
    private final CandleAggregator agg;
    public HistoryController(CandleAggregator agg) { this.agg = agg; }

    @GetMapping
    public ResponseEntity<?> history(
            @RequestParam("symbol") String symbol,
            @RequestParam("interval") String interval,
            @RequestParam("from") long from,
            @RequestParam("to") long to) {

        Interval iv;
        try { iv = Interval.parse(interval); }
        catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("s", "error", "errmsg", ex.getMessage()));
        }
        List<Candle> candles = agg.getRange(symbol, iv, from, to);

        Map<String, Object> body = new HashMap<>();
        body.put("s", "ok");
        body.put("t", candles.stream().map(Candle::timeSeconds).toList());
        body.put("o", candles.stream().map(Candle::open).toList());
        body.put("h", candles.stream().map(Candle::high).toList());
        body.put("l", candles.stream().map(Candle::low).toList());
        body.put("c", candles.stream().map(Candle::close).toList());
        body.put("v", candles.stream().map(Candle::volume).toList());
        return ResponseEntity.ok(body);
    }
}