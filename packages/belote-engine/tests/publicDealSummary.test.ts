import { describe, expect, it } from "vitest";
import { applyMatchBiddingAction, applyMatchCardPlay, createMatchMachine, createPlayerClientSnapshot,
  createPlayerClientSnapshotDocument, createMatchReplayDocument, replayMatchDocument, getLegalCards,
  withDealSummary, parsePublicDealSummary, parsePlayerClientSnapshotDocument, createDealMachine,
  LEGACY_MATCH_RULES_VERSION, CURRENT_MATCH_RULES_VERSION, type MatchMachineState } from "../src/index.js";

function finishDeal(initial: MatchMachineState) {
  let state = applyMatchBiddingAction(initial, { type: "TAKE", player: initial.currentDeal.bidding.currentPlayer,
    suit: initial.currentDeal.initialDeal.turnUpCard.suit });
  for (let n = 0; n < 32; n++) {
    const deal = state.currentDeal;
    const sequence = deal.trickSequence!;
    const player = sequence.currentTrick.currentPlayer;
    const card = getLegalCards(sequence.hands[player], player, sequence.currentTrick.plays, deal.trumpSuit!)[0]!;
    const result = applyMatchCardPlay(state, player, card);
    if (n === 31) return { state: result.state, resolution: result.dealPlay.state.resolution! };
    state = result.state;
  }
  throw new Error("Missing completed deal");
}

describe("public last deal summary", () => {
  it.each([
    { seed: 1, status: "CONTRACT_FAILED", awarded: { TEAM_0: 162, TEAM_1: 20 }, pending: 0, capot: null, belote: "TEAM_1" },
    { seed: 70, status: "CONTRACT_MADE", awarded: { TEAM_0: 0, TEAM_1: 252 }, pending: 0, capot: "TEAM_1", belote: null },
    { seed: 174, status: "LITIGE", awarded: { TEAM_0: 81, TEAM_1: 0 }, pending: 81, capot: null, belote: null },
  ])("captures a real $status deal, including capot or imprenable Belote, for seed $seed", ({ seed, status, awarded, pending, capot, belote }) => {
    const { state } = finishDeal(createMatchMachine({ baseSeed: seed }));
    expect(state.lastDealSummary).toMatchObject({ status, awardedPoints: awarded, pendingLitigePoints: pending,
      capotTeam: capot, beloteTeam: belote });
  });

  it.each([CURRENT_MATCH_RULES_VERSION, LEGACY_MATCH_RULES_VERSION] as const)("reports the actual previous-litige recipient under %s without changing its award", (rulesVersion) => {
    const initial = createMatchMachine({ baseSeed: 1, rulesVersion });
    const { state } = finishDeal({ ...initial, litigeState: { pendingPoints: 81 },
      currentDeal: { ...initial.currentDeal, litigeState: { pendingPoints: 81 } } });
    expect(state.lastDealSummary).toMatchObject({ status: "CONTRACT_FAILED", carriedLitigePoints: 81, pendingLitigePoints: 0,
      awardedPoints: rulesVersion === CURRENT_MATCH_RULES_VERSION ? { TEAM_0: 243, TEAM_1: 20 } : { TEAM_0: 162, TEAM_1: 101 } });
  });

  it("keeps the legacy public shape and exposes no result before a deal completes", () => {
    const state = createMatchMachine({ baseSeed: 1000 });
    const snapshot = createPlayerClientSnapshot(state, "PLAYER_0");
    expect(snapshot.match.public).not.toHaveProperty("lastDealSummary");
    expect(withDealSummary(snapshot, state).match.public.lastDealSummary).toBeNull();
    expect(snapshot.match.public).not.toHaveProperty("lastDealSummary");
  });

  it.each([CURRENT_MATCH_RULES_VERSION, LEGACY_MATCH_RULES_VERSION] as const)("retains the exact resolved awards and reconstructs them from %s replay", (rulesVersion) => {
    const { state, resolution } = finishDeal(createMatchMachine({ baseSeed: 1000, targetScore: 1000, rulesVersion }));
    expect(state.dealNumber).toBe(2);
    expect(state.lastDealSummary).toMatchObject({ dealNumber: 1, status: resolution.dealResult.status,
      awardedPoints: resolution.finalAwardedPoints, comparisonPoints: resolution.dealResult.comparisonPoints,
      beloteTeam: resolution.dealResult.beloteBonus?.team ?? null, capotTeam: resolution.capot.team });
    const replay = createMatchReplayDocument(state);
    expect(replay).not.toHaveProperty("lastDealSummary");
    const restored = replayMatchDocument(replay);
    expect(restored).toEqual(state);
    const snapshot = withDealSummary(createPlayerClientSnapshot(state, "PLAYER_0"), state);
    const document = { ...createPlayerClientSnapshotDocument(state, "PLAYER_0"), snapshot };
    expect(parsePlayerClientSnapshotDocument(JSON.stringify(document))).toEqual(document);
    const publicJson = JSON.stringify(snapshot.match.public.lastDealSummary);
    expect(publicJson).not.toMatch(/seed|hands|history|shuffledDeck|token/i);
    expect(Object.isFrozen(snapshot.match.public.lastDealSummary!.awardedPoints)).toBe(true);
    const next = applyMatchBiddingAction(state, { type: "PASS", player: state.currentDeal.bidding.currentPlayer });
    expect(next.lastDealSummary).toEqual(state.lastDealSummary);
  });

  it("keeps the last deal result when that deal finishes the match", () => {
    const { state, resolution } = finishDeal(createMatchMachine({ baseSeed: 1000, targetScore: 1 }));
    expect(state.score.completed).toBe(true);
    expect(state.lastDealSummary?.dealNumber).toBe(state.dealNumber);
    expect(state.lastDealSummary?.awardedPoints).toEqual(resolution.finalAwardedPoints);
  });

  it("reports eight passes without awarding or consuming an existing litige", () => {
    let state: MatchMachineState = createMatchMachine({ baseSeed: 1000 });
    state = { ...state, litigeState: { pendingPoints: 81 },
      currentDeal: createDealMachine({ seed: 1000, dealer: state.dealer, litigeState: { pendingPoints: 81 } }) };
    for (let i = 0; i < 8; i++) state = applyMatchBiddingAction(state, { type: "PASS", player: state.currentDeal.bidding.currentPlayer });
    expect(state.lastDealSummary).toEqual({ dealNumber: 1, status: "ALL_PASSED", taker: null, trumpSuit: null,
      comparisonPoints: { TEAM_0: 0, TEAM_1: 0 }, awardedPoints: { TEAM_0: 0, TEAM_1: 0 },
      beloteTeam: null, capotTeam: null, carriedLitigePoints: 0, pendingLitigePoints: 81 });
    expect(state.score.scores).toEqual({ TEAM_0: 0, TEAM_1: 0 });
  });

  it("rejects malformed optional metadata rather than exposing unknown fields or invalid numbers", () => {
    const valid = finishDeal(createMatchMachine({ baseSeed: 1000 })).state.lastDealSummary!;
    for (const value of [{ ...valid, seed: 10 }, { ...valid, status: "VICTORY" }, { ...valid, dealNumber: 0 },
      { ...valid, pendingLitigePoints: -1 }, { ...valid, carriedLitigePoints: 1.5 }, { ...valid, beloteTeam: "TEAM_2" },
      { ...valid, awardedPoints: { TEAM_0: -1, TEAM_1: 162 } }, { ...valid, awardedPoints: { TEAM_0: 2 ** 32, TEAM_1: 0 } }]) {
      expect(() => parsePublicDealSummary(value)).toThrow();
    }
  });
});
