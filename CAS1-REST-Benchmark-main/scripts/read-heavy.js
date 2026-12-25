import http from 'k6/http';
import { check } from 'k6';

// READ-heavy scenario from the case study:
// 50% items page, 20% items by category, 20% category -> items, 10% categories
const BASE = __ENV.BASE;
const TARGET = __ENV.TARGET === 'D' ? BASE + '/items' : BASE + '/items';

export const options = {
  stages: [
    { duration: '20s', target: 50 },
    { duration: '60s', target: 50 },
    { duration: '20s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.05'],
  },
  summaryTrendStats: ['avg', 'min', 'med', 'p(95)', 'p(99)', 'max'],
};

export default function () {
  const r = Math.random();
  let res;
  if (r < 0.5) {
    res = http.get(`${TARGET}?page=${Math.floor(Math.random() * 50)}&size=50`);
  } else if (r < 0.7) {
    const cid = 1 + Math.floor(Math.random() * 2000);
    res = __ENV.MODE === 'D'
      ? http.get(`${TARGET}/search/findByCategoryId?categoryId=${cid}&size=50`)
      : http.get(`${TARGET}?categoryId=${cid}&size=50`);
  } else if (r < 0.9) {
    const cid = 1 + Math.floor(Math.random() * 2000);
    res = __ENV.MODE === 'D'
      ? http.get(`${BASE}/categories/${cid}/items?size=50`)
      : http.get(`${BASE}/categories/${cid}/items?page=0&size=50`);
  } else {
    res = http.get(`${BASE}/categories?page=${Math.floor(Math.random() * 20)}&size=20`);
  }
  check(res, { 'status is 200': (x) => x.status === 200 });
}