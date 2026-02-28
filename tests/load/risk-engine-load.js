import http from "k6/http";
import { check, sleep } from "k6";

export const options = {
  vus: 200,
  duration: "2m",
  thresholds: {
    http_req_duration: ["p(95)<200"],
    http_req_failed: ["rate<0.01"],
  },
};

export default function () {
  const payload = JSON.stringify({
    eventId: `evt-${__VU}-${__ITER}`,
    transactionId: `tx-${__VU}-${__ITER}`,
    accountId: `acc-${__VU % 30}`,
    amount: 1499.9,
    velocity1m: 5,
    velocity5m: 9,
    amountDeviationScore: 2.8,
    newDevice: true,
    geolocationMismatch: false,
    occurredAt: new Date().toISOString(),
  });

  const response = http.post("http://localhost:8083/v1/risk/score", payload, {
    headers: { "Content-Type": "application/json" },
  });

  check(response, {
    "status is 200": (r) => r.status === 200,
    "contains decision": (r) => r.body.includes("decision"),
  });

  sleep(0.2);
}
