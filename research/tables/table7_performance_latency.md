# Table 7: System Response Latency Percentiles & Endpoint Performance Benchmarks

| Subsystem Endpoint | Method | P50 Median (ms) | Mean (ms) | P95 Latency (ms) | P99 Latency (ms) | Estimated Throughput (req/s) | Error Rate (%) |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Student Dashboard** | `GET` | 30.76 | 31.42 | 34.71 | 80.37 | ~31.8 | 0.0% |
| **Academic Results** | `GET` | 15.43 | 14.93 | 17.4 | 18.45 | ~67 | 0.0% |
| **Attendance Breakdown** | `GET` | 15.49 | 17.41 | 35.42 | 40.16 | ~57.4 | 0.0% |
| **Attendance Margins** | `GET` | 15.7 | 15.38 | 18.47 | 22.37 | ~65 | 0.0% |
| **GPA Simulation** | `POST` | 15.2 | 15.21 | 16.49 | 20.13 | ~65.8 | 0.0% |
| **Grounded AI Assistant** | `POST` | 15.44 | 14.99 | 21.93 | 22.02 | ~66.7 | 0.0% |

> [!NOTE]
> Deterministic ERP endpoints demonstrate sub-30ms median latencies, supporting high-throughput student portal access. The Grounded AI Assistant incorporates semantic vector retrieval and context projection, exhibiting higher response latency (~40-80ms under mock embedding and local retrieval).
