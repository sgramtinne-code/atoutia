import type { Suit } from "./cards.js";
import { SUITS } from "./cards.js";
import type { DealMachineState } from "./dealMachine.js";
import type { MatchMachineState } from "./matchMachine.js";
import type { PlayerClientSnapshot } from "./playerClientSnapshot.js";
import { PLAYER_POSITIONS, type PlayerPosition } from "./players.js";
import type { Team, TeamPoints } from "./scoring.js";

export const DEAL_SUMMARY_STATUSES = ["CONTRACT_MADE", "CONTRACT_FAILED", "LITIGE", "ALL_PASSED"] as const;
export interface PublicDealSummary {
  readonly dealNumber: number;
  readonly status: typeof DEAL_SUMMARY_STATUSES[number];
  readonly taker: PlayerPosition | null;
  readonly trumpSuit: Suit | null;
  readonly comparisonPoints: TeamPoints;
  readonly awardedPoints: TeamPoints;
  readonly beloteTeam: Team | null;
  readonly capotTeam: Team | null;
  readonly carriedLitigePoints: number;
  readonly pendingLitigePoints: number;
}

function record(value: unknown): value is Record<string, unknown> {
  return typeof value === "object" && value !== null && !Array.isArray(value);
}
function points(value: unknown): TeamPoints {
  if (!record(value) || Object.keys(value).sort().join(",") !== "TEAM_0,TEAM_1") throw new Error("Invalid deal summary points.");
  for (const number of Object.values(value)) if (!Number.isSafeInteger(number) || (number as number) < 0 || (number as number) > 2147483647) throw new Error("Invalid deal summary points.");
  return Object.freeze({ TEAM_0: value.TEAM_0 as number, TEAM_1: value.TEAM_1 as number });
}

/** Strict public projection, also used when loading optional metadata from an older room document. */
export function parsePublicDealSummary(value: unknown): PublicDealSummary {
  const keys = ["dealNumber", "status", "taker", "trumpSuit", "comparisonPoints", "awardedPoints", "beloteTeam", "capotTeam", "carriedLitigePoints", "pendingLitigePoints"];
  if (!record(value) || Object.keys(value).sort().join(",") !== keys.sort().join(",")) throw new Error("Invalid deal summary structure.");
  for (const key of ["dealNumber", "carriedLitigePoints", "pendingLitigePoints"]) {
    const number = value[key];
    if (!Number.isSafeInteger(number) || (number as number) < (key === "dealNumber" ? 1 : 0) || (number as number) > 2147483647) throw new Error("Invalid deal summary integer.");
  }
  if (!(DEAL_SUMMARY_STATUSES as readonly unknown[]).includes(value.status)) throw new Error("Invalid deal summary status.");
  const passed = value.status === "ALL_PASSED";
  if (passed ? value.taker !== null || value.trumpSuit !== null : !(PLAYER_POSITIONS as readonly unknown[]).includes(value.taker) || !(SUITS as readonly unknown[]).includes(value.trumpSuit)) throw new Error("Invalid deal summary contract.");
  for (const key of ["beloteTeam", "capotTeam"]) if (value[key] !== null && value[key] !== "TEAM_0" && value[key] !== "TEAM_1") throw new Error("Invalid deal summary team.");
  return Object.freeze({
    dealNumber: value.dealNumber as number, status: value.status as PublicDealSummary["status"],
    taker: value.taker as PlayerPosition | null, trumpSuit: value.trumpSuit as Suit | null,
    comparisonPoints: points(value.comparisonPoints), awardedPoints: points(value.awardedPoints),
    beloteTeam: value.beloteTeam as Team | null, capotTeam: value.capotTeam as Team | null,
    carriedLitigePoints: value.carriedLitigePoints as number, pendingLitigePoints: value.pendingLitigePoints as number,
  });
}

/** Capture the resolution before automatic progression discards the completed deal. No scoring rule is duplicated. */
export function createPublicDealSummary(dealNumber: number, deal: DealMachineState, previousPendingPoints: number): PublicDealSummary {
  const resolution = deal.resolution;
  if (deal.phase !== "FINISHED") throw new Error("Only a finished deal has a summary.");
  return parsePublicDealSummary({
    dealNumber,
    status: resolution?.dealResult.status ?? "ALL_PASSED",
    taker: deal.taker, trumpSuit: deal.trumpSuit,
    comparisonPoints: resolution?.dealResult.comparisonPoints ?? { TEAM_0: 0, TEAM_1: 0 },
    awardedPoints: resolution?.finalAwardedPoints ?? { TEAM_0: 0, TEAM_1: 0 },
    beloteTeam: resolution?.dealResult.beloteBonus?.team ?? null,
    capotTeam: resolution?.capot.team ?? null,
    carriedLitigePoints: resolution === null ? 0 : previousPendingPoints,
    pendingLitigePoints: deal.litigeState.pendingPoints,
  });
}

/** Optional extension: callers without this capability keep the exact legacy wire shape. */
export function withDealSummary(snapshot: PlayerClientSnapshot, state: MatchMachineState): PlayerClientSnapshot {
  const lastDealSummary = state.lastDealSummary == null ? null : parsePublicDealSummary(state.lastDealSummary);
  return Object.freeze({ ...snapshot, match: Object.freeze({ ...snapshot.match,
    public: Object.freeze({ ...snapshot.match.public, lastDealSummary }),
  }) });
}
