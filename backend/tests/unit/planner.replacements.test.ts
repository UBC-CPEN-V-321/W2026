import type { CandidateRoute } from '../../src/services/planner.core';
import { replacementsFor } from '../../src/services/planner.service';

function candidate(id: string, costCents: number, lateByMinutes = 0): CandidateRoute {
  return {
    spotId: id,
    label: 'BALANCED',
    leaveAt: new Date('2026-11-30T16:00:00Z'),
    arriveAt: new Date('2026-11-30T17:00:00Z'),
    lateByMinutes,
    parkedFromAt: new Date('2026-11-30T16:00:00Z'),
    overnightAllowed: true,
    transferPoint: null,
    walkSeconds: 0,
    totalDurationSeconds: 3600,
    totalDistanceMeters: 1000,
    totalCostCents: costCents,
    costBreakdown: { fuelCents: 0, parkingCents: 0, fareCents: costCents },
    costEstimated: false,
    score: costCents,
  };
}

describe('replacementsFor', () => {
  // Input: seven candidates, one already tried and one late, for a Cheapest pick that failed
  // Expected: the three cheapest of the rest, so a plan's detailed-route calls stay bounded
  test('tries at most three untried, on-time candidates, best for the label first', () => {
    const candidates = [700, 100, 600, 200, 500, 300, 400].map((cost) => candidate(`c${cost}`, cost));
    candidates.push(candidate('late', 50, 5));

    const picked = replacementsFor(candidates, new Set(['c100']), 'CHEAPEST');

    expect(picked.map(({ spotId }) => spotId)).toStrictEqual(['c200', 'c300', 'c400']);
  });
});
