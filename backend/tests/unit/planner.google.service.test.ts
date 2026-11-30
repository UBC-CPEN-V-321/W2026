import { computeRouteDetails } from '../../src/services/planner.google.service';

const POLYLINE = '_p~iF~ps|U_ulLnnqC_mqNvxq`@';
const origin = { label: 'Origin', lat: 49.21, lng: -123.13, placeId: null };
const destination = { label: 'UBC', lat: 49.26, lng: -123.25, placeId: null };

function step(mode: 'WALK' | 'TRANSIT', seconds: number, times?: { departureTime: string; arrivalTime: string }): object {
  return {
    travelMode: mode,
    staticDuration: `${seconds}s`,
    distanceMeters: 100,
    polyline: { encodedPolyline: POLYLINE },
    startLocation: { latLng: { latitude: 49.21, longitude: -123.13 } },
    endLocation: { latLng: { latitude: 49.26, longitude: -123.25 } },
    ...(mode === 'TRANSIT'
      ? {
        transitDetails: {
          headsign: 'UBC',
          stopDetails: { departureStop: { name: 'W 41 Ave @ Granville' }, arrivalStop: { name: 'UBC Exchange' }, ...times },
          transitLine: { name: 'R4 41st Ave', nameShort: 'R4', vehicle: { type: 'BUS' } },
        },
      }
      : {}),
  };
}

function google(steps: object[], duration = '3000s'): void {
  // a new Response per call, since a body can only be read once
  jest.spyOn(globalThis, 'fetch').mockImplementation(() => Promise.resolve(new Response(JSON.stringify({
    routes: [{ duration, distanceMeters: 9000, polyline: { encodedPolyline: POLYLINE }, legs: [{ steps }] }],
  }), { status: 200 })));
}

afterEach(() => jest.restoreAllMocks());

describe('computeRouteDetails times', () => {
  // Input: asked to leave at 08:00; a 5 min walk, the R4 timetabled 08:20–08:50, then a 2 min walk
  // Expected: the route leaves at 08:15 (bus less walk) and arrives at 08:52 (bus plus walk), not 08:00 + duration
  test('takes departure and arrival from the timetable plus the walks around it', async () => {
    google([
      step('WALK', 300),
      step('TRANSIT', 1800, { departureTime: '2026-11-30T15:20:00Z', arrivalTime: '2026-11-30T15:50:00Z' }),
      step('WALK', 120),
    ]);

    const [route] = await computeRouteDetails(origin, destination, 'TRANSIT', { departureTime: '2026-11-30T15:00:00Z' });

    expect(route?.departAt).toBe('2026-11-30T15:15:00.000Z');
    expect(route?.arriveAt).toBe('2026-11-30T15:52:00.000Z');
    expect(route?.steps.map(({ departAt, arriveAt }) => [departAt, arriveAt])).toStrictEqual([
      ['2026-11-30T15:15:00.000Z', '2026-11-30T15:20:00.000Z'],
      ['2026-11-30T15:20:00.000Z', '2026-11-30T15:50:00.000Z'],
      ['2026-11-30T15:50:00.000Z', '2026-11-30T15:52:00.000Z'],
    ]);
  });

  // Input: the same route without timetable times, asked to leave at 08:00 and arrive by 09:00
  // Expected: the old calculation, the requested time and the route's 50 min duration
  test('falls back to the requested time and duration without a timetable', async () => {
    google([step('WALK', 300), step('TRANSIT', 1800), step('WALK', 120)]);

    const [leaving] = await computeRouteDetails(origin, destination, 'TRANSIT', { departureTime: '2026-11-30T15:00:00Z' });
    const [arriving] = await computeRouteDetails(origin, destination, 'TRANSIT', { arrivalTime: '2026-11-30T16:00:00Z' });

    expect([leaving?.departAt, leaving?.arriveAt]).toStrictEqual(['2026-11-30T15:00:00.000Z', '2026-11-30T15:50:00.000Z']);
    expect([arriving?.departAt, arriving?.arriveAt]).toStrictEqual(['2026-11-30T15:10:00.000Z', '2026-11-30T16:00:00.000Z']);
  });
});
