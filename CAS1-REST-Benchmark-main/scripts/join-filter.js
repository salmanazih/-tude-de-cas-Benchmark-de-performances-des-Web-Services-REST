import http from 'k6/http';
import { check } from 'k6';

// JOIN-filter scenario: 70% items filtered by category, 30% single item
const BASE = __ENV.BASE;
const JOIN = __ENV.JOIN === 'true';

export const options = {
  stages: [
    { duration: '15s', target: 60 },
    { duration: '40s', target: 60 },
    { duration: '15s', target: 0 },
  ],
  summaryTrendStats: ['avg', 'med', 'p(95)', 'p(99)', 'max'],
};

export default function () {
  if (Math.random() < 0.7) {
    const cid = 1 + Math.floor(Math.random() * 2000);
    const url = JOIN
      ? `${BASE}/items?categoryId=${cid}&page=0&size=50&joinFetch=true`
      : `${BASE}/items?categoryId=${cid}&page=0&size=50`;
    check(http.get(url), { ok: (r) => r.status === 200 });
  } else {
    check(http.get(`${BASE}/items/${1 + Math.floor(Math.random() * 1000)}`), { ok: (r) => r.status === 200 });
  }
}