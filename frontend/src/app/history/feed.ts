import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface CandleUpdate {
  symbol: string;
  interval: string;
  time: number;
  open: number;
  high: number;
  low: number;
  close: number;
  volume: number;
}

@Injectable({ providedIn: 'root' })
export class FeedService {
  listen(): Observable<CandleUpdate> {
    return new Observable<CandleUpdate>((observer) => {
      const es = new EventSource('http://localhost:8080/stream/candles');

      es.onmessage = (evt) => {
        observer.next(JSON.parse(evt.data));
      };

      es.onerror = (err) => {
        console.warn('SSE error, browser will retry automatically', err);
      };

      es.onopen = () => {
        console.info('SSE connection established');
      };

      return () => {
        es.close();
      };
    });
  }
}


