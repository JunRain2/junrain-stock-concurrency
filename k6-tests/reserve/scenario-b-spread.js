/**
 * 시나리오 B: 경합 분산 (분모)
 *
 * 상품 100개에 요청을 흩는다. 최고 rate 1200에서도 행당 12 RPS라
 * 같은 행에 요청이 겹칠 확률이 사실상 0이다. 경합을 뺀 순수 처리 비용.
 *
 * A와 나란히 놓기 위해 150/300/600을 공유한다.
 */

import http from 'k6/http';
import { buildOptions, report, RESERVE_URL, PARAMS } from './common.js';

const RATES = [300, 600, 800, 1000];
const PRODUCT_COUNT = 100;

export const options = buildOptions(RATES);

export default function () {
  const productId = Math.floor(Math.random() * PRODUCT_COUNT) + 1;
  const payload = JSON.stringify({
    items: [{ productId: productId, quantity: 1 }],
  });

  http.post(RESERVE_URL, payload, PARAMS);
}

export function handleSummary(data) {
  return {
    stdout: report('B: 경합 분산', RATES, data),
    'k6-tests/results/reserve/b-spread.json': JSON.stringify(data, null, 2),
  };
}
