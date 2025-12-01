import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface HistoryResponse {
  s: string;
  t: number[];
  o: number[];
  h: number[];
  l: number[];
  c: number[];
  v: number[];
}

@Injectable({ providedIn: 'root' })
export class HistoryService {
  private baseUrl = 'http://localhost:8080/history';

  constructor(private http: HttpClient) {}

  getHistory(symbol: string, interval: string, from: number, to: number): Observable<HistoryResponse> {
    return this.http.get<HistoryResponse>(this.baseUrl, {
      params: { symbol, interval, from, to }
    });
  }
}
