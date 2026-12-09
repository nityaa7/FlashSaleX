# Load testing

## JMeter concurrency scenario

The initial JMX plan submits concurrent one-unit inventory reservation requests through the API Gateway.

Before a run:
1. Start the application stack.
2. Configure a product with a known starting stock using the inventory PUT endpoint.
3. Run JMeter 5.6.3 or newer.

Example (PowerShell):

```powershell
jmeter -n -t .\load-testing\jmeter\flashsalex-concurrency.jmx -Jusers=200 -Jramp=5 -JbaseUrl=http://localhost:8080 -JproductId=22222222-2222-2222-2222-222222222222 -Jresults=flashsalex-results.jtl
```

Inspect the JMeter Summary Report and aggregate report for throughput, error rate, median, p90, p95 and p99 latency.

## Important

This plan measures the inventory reservation endpoint only. It does not yet exercise the full order/payment Saga. Do not claim a latency target or successful oversell-prevention result until the run is executed and the final Redis/DB quantities are reconciled. Save environment details and raw JTL results with any published benchmark.
