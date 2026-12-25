import http from 'k6/http';
import { check } from 'k6';

// MIXED scenario: reads plus writes on both entities (1 KB payloads)
const BASE = __ENV.BASE;
const MODE = __ENV.MODE;

export const options = {
  stages: [
    { duration: '15s', target: 50 },
    { duration: '45s', target: 50 },
    { duration: '15s', target: 0 },
  ],
  summaryTrendStats: ['avg', 'med', 'p(95)', 'p(99)', 'max'],
};

function jsonHeaders() { return { 'Content-Type': 'application/json' }; }

export default function () {
  const r = Math.random();
  if (r < 0.4) {
    http.get(`${BASE}/items?page=${Math.floor(Math.random() * 50)}&size=20`);
  } else if (r < 0.6) {
    const sku = 'SKU-MIX-' + Math.floor(Math.random() * 100000000);
    const cid = 1 + Math.floor(Math.random() * 2000);
    const body = JSON.stringify({
      sku: sku, name: 'Mixed item', price: 12.5, stock: 5,
      description: 'x'.repeat(900), categoryId: cid,
    });
    const url = MODE === 'D' ? `${BASE}/items` : `${BASE}/items`;
    if (MODE === 'D') {
      // Spring Data REST expects the category as a URI
      const payload = JSON.stringify({ sku: sku, name: 'Mixed item', price: 12.5, stock: 5, category: `${BASE}/categories/${cid}` });
      http.post(url, payload, { headers: jsonHeaders() });
    } else {
      http.post(url, body, { headers: jsonHeaders() });
    }
  } else if (r < 0.7) {
    http.get(`${BASE}/categories?page=${Math.floor(Math.random() * 20)}&size=20`);
  } else if (r < 0.8) {
    const cid = 1 + Math.floor(Math.random() * 2000);
    const payload = JSON.stringify({ code: 'CAT-MIX-' + Math.floor(Math.random() * 100000000), name: 'Mixed category' });
    http.post(`${BASE}/categories`, payload, { headers: jsonHeaders() });
  } else {
    http.get(`${BASE}/items/1`);
  }
}