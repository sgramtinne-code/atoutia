import { describe, expect, it } from "vitest";
import { applyMatchBiddingAction, applyMatchCardPlay, createMatchMachine, createPlayerClientSnapshot,
  createMatchReplayDocument, replayMatchDocument } from "../src/index.js";

describe("public completed trick readback", () => {
  it.each([1, 1000])("keeps the engine result through the eighth trick and replay at target %s", (targetScore) => {
    let state = createMatchMachine({ baseSeed: 37, firstDealer: "PLAYER_3", targetScore });
    expect(state.lastCompletedTrick).toBeUndefined();
    state = applyMatchBiddingAction(state, { type: "TAKE", player: "PLAYER_0", suit: state.currentDeal.initialDeal.turnUpCard.suit });
    for (let index = 0; index < 32; index++) {
      const before = state.lastCompletedTrick;
      const player = state.currentDeal.trickSequence!.currentTrick.currentPlayer;
      const card = createPlayerClientSnapshot(state, player).actions.legalCards[0]!;
      const result = applyMatchCardPlay(state, player, card);
      state = result.state;
      if (index % 4 !== 3) { expect(state.lastCompletedTrick).toBe(before); continue; }
      const authoritative = result.dealPlay.state.trickSequence!.completedTricks.at(-1)!;
      const summary = state.lastCompletedTrick!;
      expect(summary).toEqual({ dealNumber: 1, trickNumber: (index + 1) / 4,
        trumpSuit: result.dealPlay.state.trumpSuit, winner: authoritative.winner.player, plays: authoritative.trick.plays });
      expect(new Set(summary.plays.map((play) => play.player)).size).toBe(4);
      expect(Object.keys(summary).sort()).toEqual(["dealNumber", "plays", "trickNumber", "trumpSuit", "winner"]);
      expect(Object.isFrozen(summary)).toBe(true);
      expect(Object.isFrozen(summary.plays[0]!.card)).toBe(true);
      expect(JSON.stringify(summary)).not.toMatch(/hands|history|baseSeed/);
    }
    expect(state.lastCompletedTrick!.trickNumber).toBe(8);
    expect(state.score.completed).toBe(targetScore === 1);
    const replay = createMatchReplayDocument(state);
    expect(replay).not.toHaveProperty("lastCompletedTrick");
    expect(replayMatchDocument(replay)).toEqual(state);
    if (!state.score.completed) {
      const summary = state.lastCompletedTrick;
      for (let index = 0; index < 8; index++) state = applyMatchBiddingAction(state,
        { type: "PASS", player: state.currentDeal.bidding.currentPlayer });
      expect(state.lastCompletedTrick).toBe(summary);
      expect(replayMatchDocument(createMatchReplayDocument(state))).toEqual(state);
    }
  });
});
