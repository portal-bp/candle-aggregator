```markdown
# Candle Aggregator Project

## Overview

This project is simple demo that visualizes candlestick and volume data for cryptocurrency markets in real-time. It combines:

- **Angular 21 (standalone components)** for the frontend charting interface.
- **Lightweight-Charts v4** for rendering candlestick and volume histograms.
- **Spring Boot (Java)** backend serving historical data and live updates via Server-Sent Events (SSE).

The application uses in-memory ConcurrentHashMap, but while running, loads historical candle data on refresh and continues with live updates without losing old data.

---

## Features

- Display candlestick chart with volume histogram below.
- Real-time updates using SSE feed.
- Aggregation of volumes per minute.
- Handles live updates without shrinking previous candle or volume bars.
- Supports reconnects and proper history loading.
- Extended to simulate trades
---

## Project Structure (most important)

```

frontend/
├─ src/app/history/        # Services for fetching historical data
├─ src/app/history/feed.ts # SSE feed service
└─ src/app/history/chart/  # Chart component using lightweight-charts
backend/
├─ src/main/java/com/candles/backend/
│   ├─ api/              # REST controllers (stream + history)
│   ├─ domain/           # DTOs (CandleUpdate)
│   └─ ingest/           # SSE publisher

````

---

## Frontend

### ChartComponent (Angular)

- **Chart setup**: Creates candlestick series and volume histogram series.
- **History loading**: Fetches different time range of candles and volumes.
- **Live feed handling simulated to trades via BidAsks**: Updates last candle and volume bar or adds new bars without modifying old bars.

* Ensures old candles and volumes are preserved during the live feeds.
* In memory Map for storing data.


---

### Services

* **HistoryService**: Fetches historical candle/volume data from backend.
* **FeedService**: Connects to backend SSE endpoint and listens for live candle updates.

---

## Backend

* **CandleStreamController**: SSE endpoint `/stream/candles` emitting `CandleUpdate` objects.
* **Publisher**: Publishes live candle updates to all subscribers.
* **History API**: Returns historical candle data for given time range.

---

## Technologies

* **Frontend**: Angular 17, RxJS, Lightweight-Charts v4
* **Backend**: Spring Boot 3, Reactor, SSE
* **Data flow**: REST API for history + SSE for live updates

---

## Setup & Run

### Backend

1. Build with Maven:

```bash
mvn clean install
```

2. Run Spring Boot:

```bash
mvn spring-boot:run
```

3. Backend exposes:

* `GET /history?symbol=BTC-USD&interval=1m&from=TS&to=TS` — historical candles
* `GET /stream/candles` — SSE live feed

### Frontend

1. Install dependencies:

```bash
npm install
```

2. Run Angular development server:

```bash
ng serve
```

3. Open browser at `http://localhost:4200`.

---

## Notes

* **Volumes** are aggregated per severeal ranges.
* **Lightweight-Charts v4**
* SSE reconnection logic can be enhanced in `FeedService`.

---

## Example Data Structure

```ts
interface CandleUpdate {
  symbol: string;
  interval: string;
  time: number;    // UTC timestamp in seconds
  open: number;
  high: number;
  low: number;
  close: number;
  volume: number;
}
```

---

## Author

* Ivan (2025)

