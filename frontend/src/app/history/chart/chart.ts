import {Component, ElementRef, ViewChild, AfterViewInit, OnDestroy, OnInit} from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  createChart,
  CandlestickData,
  UTCTimestamp,
  IChartApi,
  ISeriesApi, HistogramData,
} from 'lightweight-charts';
import {CandleUpdate, FeedService} from '../feed';
import {Subscription} from 'rxjs';
import {HistoryService} from '../history';

@Component({
  selector: 'app-chart',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './chart.html',
  styleUrls: ['./chart.scss'],
})
export class ChartComponent implements OnDestroy, AfterViewInit, OnInit {
  @ViewChild('chartContainer') chartContainer!: ElementRef;
  private chart!: IChartApi;
  private candleSeries!: ISeriesApi<'Candlestick'>;
  private volumeSeries!: ISeriesApi<'Histogram'>;
  private subscription!: Subscription;
  protected activeInterval: string = 'M1'; // default
  protected activeIntervalLabel: string = '1m'; // default
  private symbol: string = 'BTC-USD'; // default


  constructor(private feed: FeedService, private historyService: HistoryService) {}

  ngOnInit(): void {
    //load history on refresh
    this.loadHistory(this.activeIntervalLabel);

    this.subscription = this.feed.listen().subscribe((update: CandleUpdate) => {
      if (update.symbol !== this.symbol || update.interval !== this.activeInterval) return;
      if (!this.candleSeries) return;

      const data = this.candleSeries.data();
      const last = data[data.length - 1];
      const t = Number(update.time) as UTCTimestamp;
      const lt = last?.time as UTCTimestamp;

      // Only accept equal or newer timestamps
      if (!last || t >= lt) {
        this.candleSeries.update({
          time: t,
          open: update.open,
          high: update.high,
          low: update.low,
          close: update.close,
        });
      } else {
        console.debug('[Chart] Ignored stale update', update);
      }
    });
  }

  ngAfterViewInit() {
    this.chart = createChart(this.chartContainer.nativeElement, {
      width: this.chartContainer.nativeElement.clientWidth,
      height: this.chartContainer.nativeElement.clientHeight,
      timeScale: {
        rightOffset: 10,
        barSpacing: 6,
        fixLeftEdge: false,
        fixRightEdge: false,
        timeVisible: true,
        secondsVisible: true,
        tickMarkFormatter: (time: UTCTimestamp, tickMarkType: any, locale: string) => {
          const date = new Date(time * 1000);
          return date.toLocaleTimeString(locale, {
            hour: '2-digit',
            minute: '2-digit',
            second: '2-digit'
          });
        }
      }
    });

    this.candleSeries = this.chart.addCandlestickSeries();

    this.volumeSeries = this.chart.addHistogramSeries({
      priceFormat: { type: 'volume' },
      priceScaleId: 'vol', // separate scale
      color: '#26a69a',
      baseLineWidth: 2,
    });

    this.chart.priceScale('right').applyOptions({
      scaleMargins: {
        top: 0,
        bottom: 0.2, // leave 20% at bottom for volume
      },
    });

    this.chart.priceScale('vol').applyOptions({
      scaleMargins: {
        top: 0.8,   // candles take top 80%
        bottom: 0,  // volume takes bottom 20%
      },
    });
  }

  ngOnDestroy() {
    this.subscription?.unsubscribe();
    this.chart.remove();
  }

  loadHistory(interval: string) {

    const now = Math.floor(Date.now() / 1000);
    const from = now - this.lookbackSeconds(interval);

    this.historyService.getHistory(this.symbol, interval, from, now).subscribe((res) => {
      // Candles
      const candles: CandlestickData[] = res.t.map((time, i) => ({
        time: Number(time) as UTCTimestamp,
        open: res.o[i],
        high: res.h[i],
        low: res.l[i],
        close: res.c[i],
      }));
      this.candleSeries.setData(candles);

      // Volumes
      const volumes: HistogramData<UTCTimestamp>[] = res.t.map((time, i) => ({
        time: Number(time) as UTCTimestamp,
        value: res.v[i],
        color: res.c[i] >= res.o[i] ? '#26a69a' : '#ef5350',
      }));
      this.volumeSeries.setData(volumes);
    });
  }

  private lookbackSeconds(interval: string): number {
    switch (interval) {
      case '5s': return 300;
      case '10s': return 600;
      case '1m': return 3600;
      case '15m': return 21600;
      case '1h': return 86400;
      default: return 3600;
    }
  }

  private lookbackInterval(interval: string): string {
    switch (interval) {
      case '5s': return 'S5';
      case '10s': return 'S10';
      case '1m': return 'M1';
      case '15m': return 'M15';
      case '1h': return 'H1';
      default: return 'M1';
    }
  }

  loadHistoryFromButton(event: Event) {
    const interval = (event.target as HTMLButtonElement).innerText.trim();
    this.activeIntervalLabel = interval;
    this.activeInterval = this.lookbackInterval(this.activeIntervalLabel);
    this.loadHistory(interval);
  }

  onSymbolChange(event: Event) {
    const input = event.target as HTMLInputElement;
    this.symbol = input.value;
    this.loadHistory(this.activeIntervalLabel);
  }
}
