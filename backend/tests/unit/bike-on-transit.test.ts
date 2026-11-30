import { bikeAboard, bikeBanReason, headsignDirection } from '../../src/services/bike-on-transit';

// B.C. is UTC-7 all year, so 08:00 in Vancouver is 15:00Z. 2026-11-30 is a Monday and 2026-12-05 a Saturday
const vancouver = (day: string, clock: string): string => {
  const [hours = 0, minutes = 0] = clock.split(':').map(Number);
  return new Date(Date.parse(`${day}T00:00:00Z`) + ((hours + 7) * 60 + minutes) * 60_000).toISOString();
};
const ride = (name: string, headsign: string, depart: string, arrive: string, day = '2026-11-30') => ({
  name, headsign, departAt: vancouver(day, depart), arriveAt: vancouver(day, arrive),
});

describe('headsignDirection', () => {
  // Input: the headsigns trains show, with and without "toward"
  // Expected: Waterfront and VCC-Clark westbound, the eastern termini eastbound, a short-turn unknown
  test('reads the direction from the terminus only when it is clear', () => {
    expect(headsignDirection('Waterfront')).toBe('WESTBOUND');
    expect(headsignDirection('toward VCC-Clark')).toBe('WESTBOUND');
    expect(headsignDirection('King George')).toBe('EASTBOUND');
    expect(headsignDirection('Production Way-University')).toBe('EASTBOUND');
    expect(headsignDirection('Lafarge Lake-Douglas')).toBe('EASTBOUND');
    expect(headsignDirection('Edmonds')).toBeNull();
    expect(headsignDirection('')).toBeNull();
  });
});

describe('bikeAboard', () => {
  // Input: Expo Line westbound at 08:10–08:30 on a Monday, and the same ride on a Saturday or at 09:05
  // Expected: banned on the weekday rush hour only
  test('bans bikes on westbound Expo and Millennium trains weekdays 7 to 9 a.m.', () => {
    expect(bikeAboard(ride('Expo Line', 'Waterfront', '08:10', '08:30')).kind).toBe('BANNED');
    expect(bikeAboard(ride('Millennium Line', 'VCC-Clark', '06:50', '07:05')).kind).toBe('BANNED');
    expect(bikeAboard(ride('Expo Line', 'Waterfront', '08:10', '08:30', '2026-12-05')).kind).toBe('ALLOWED');
    expect(bikeAboard(ride('Expo Line', 'Waterfront', '09:05', '09:30')).kind).toBe('ALLOWED');
  });

  // Input: eastbound at 16:30 and at 08:30, westbound at 16:30
  // Expected: only eastbound in the afternoon window is banned
  test('bans bikes on eastbound trains weekdays 4 to 6 p.m.', () => {
    expect(bikeAboard(ride('Expo Line', 'King George', '16:30', '16:50')).kind).toBe('BANNED');
    expect(bikeAboard(ride('Expo Line', 'King George', '08:30', '08:50')).kind).toBe('ALLOWED');
    expect(bikeAboard(ride('Expo Line', 'Waterfront', '16:30', '16:50')).kind).toBe('ALLOWED');
  });

  // Input: the Canada Line and a bus at rush hour, and an Expo short-turn or ride without times
  // Expected: allowed for the first two; unsure (so not filtered) when the direction or time is unknown
  test('allows other lines and is unsure without a clear direction or time', () => {
    expect(bikeAboard(ride('Canada Line', 'Waterfront', '08:10', '08:30')).kind).toBe('ALLOWED');
    expect(bikeAboard(ride('R4 41st Ave', 'UBC', '08:10', '08:30')).kind).toBe('ALLOWED');
    expect(bikeAboard(ride('Expo Line', 'Edmonds', '08:10', '08:30')).kind).toBe('UNSURE');
    expect(bikeAboard({ name: 'Expo Line', headsign: 'Waterfront', departAt: null, arriveAt: null }).kind).toBe('UNSURE');
  });

  // Input: a trip whose second ride is a banned Expo Line train
  // Expected: its reason names the line, direction and hours
  test('gives the first ban among several rides', () => {
    expect(bikeBanReason([
      ride('R4 41st Ave', 'Joyce', '07:30', '07:50'),
      ride('Expo Line', 'Waterfront', '07:55', '08:10'),
    ])).toBe('no bikes on Expo Line westbound trains weekdays 7–9 a.m.');
    expect(bikeBanReason([ride('Canada Line', 'Waterfront', '08:10', '08:30')])).toBeNull();
  });
});
