package com.candles.backend.api;

import com.candles.backend.domain.CandleUpdate;
import com.candles.backend.ingest.Publisher;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/stream")
public class CandleStreamController {
    private final Publisher publisher;

    public CandleStreamController(Publisher publisher) {
        this.publisher = publisher;
    }

    @GetMapping(value = "/candles", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<CandleUpdate> stream() {
        return publisher.candles()
                .doOnSubscribe(sub -> System.out.println("Client connected"))
                .doOnCancel(() -> System.out.println("Client disconnected"));
    }
}
