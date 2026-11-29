import type { BiddingAction } from "./bidding.js";
import type { Card } from "./cards.js";
import { createPublicDealSummary, type PublicDealSummary } from "./publicDealSummary.js";
import {
  applyDealMachineBiddingAction,
  applyDealMachineCardPlay,
  createDealMachine,
  type DealMachineCardPlayResult,
  type DealMachineState,
} from "./dealMachine.js";
import {
  createLitigeState,
  type LitigeState,
} from "./litige.js";
import {
  appendBiddingHistoryEvent,
  appendCardPlayHistoryEvent,
  createMatchHistory,
  type MatchHistory,
} from "./matchHistory.js";
import {
  addDealPointsToMatch,
  createMatchScoreState,
  type MatchScoreState,
} from "./matchScore.js";
import {
  nextPlayer,
  type PlayerPosition,
} from "./players.js";
import {
  CURRENT_MATCH_RULES_VERSION,
  LEGACY_MATCH_RULES_VERSION,
  resolveMatchRulesVersion,
  type MatchRulesVersion,
} from "./matchRulesVersion.js";

export interface MatchMachineState {
  readonly lastDealSummary?: PublicDealSummary;
  readonly rulesVersion?: MatchRulesVersion;
  readonly baseSeed: number;
  readonly firstDealer: PlayerPosition;
  readonly dealNumber: number;
  readonly dealer: PlayerPosition;
  readonly score: MatchScoreState;
  readonly litigeState: LitigeState;
  readonly currentDeal: DealMachineState;
  readonly history: MatchHistory;
}

export interface CreateMatchMachineOptions {
  readonly rulesVersion?: MatchRulesVersion;
  readonly baseSeed: number;
  readonly firstDealer?: PlayerPosition;
  readonly targetScore?: number;
}

export interface MatchMachineCardPlayResult {
  readonly state: MatchMachineState;
  readonly dealPlay: DealMachineCardPlayResult;
}

function assertBaseSeed(baseSeed: number): void {
  if (!Number.isInteger(baseSeed)) {
    throw new Error(
      "Match machine base seed must be an integer.",
    );
  }
}

function getDealSeed(
  baseSeed: number,
  dealNumber: number,
): number {
  return baseSeed + dealNumber - 1;
}

function finalizeFinishedDeal(
  state: MatchMachineState,
  finishedDeal: DealMachineState,
): MatchMachineState {
  if (finishedDeal.phase !== "FINISHED") {
    throw new Error(
      "Only a finished deal can be finalized.",
    );
  }

  let score = state.score;

  if (finishedDeal.resolution !== null) {
    score = addDealPointsToMatch(
      score,
      finishedDeal.resolution.finalAwardedPoints,
    );
  }

  const litigeState = finishedDeal.litigeState;
  const lastDealSummary = createPublicDealSummary(state.dealNumber, finishedDeal, state.litigeState.pendingPoints);

  if (score.completed) {
    return Object.freeze({
      ...state,
      lastDealSummary,
      score,
      litigeState,
      currentDeal: finishedDeal,
    });
  }

  const dealNumber = state.dealNumber + 1;
  const dealer = nextPlayer(state.dealer);

  const currentDeal = createDealMachine({
    seed: getDealSeed(
      state.baseSeed,
      dealNumber,
    ),
    dealer,
    litigeState,
  });

  return Object.freeze({
    ...state,
    lastDealSummary,
    dealNumber,
    dealer,
    score,
    litigeState,
    currentDeal,
  });
}

export function createMatchMachine(
  options: CreateMatchMachineOptions,
): MatchMachineState {
  assertBaseSeed(options.baseSeed);
  const rulesVersion = options.rulesVersion === undefined
    ? CURRENT_MATCH_RULES_VERSION
    : resolveMatchRulesVersion(options.rulesVersion);

  const firstDealer =
  options.firstDealer ?? "PLAYER_0";

const dealer = firstDealer;

  const score = createMatchScoreState(
    options.targetScore ?? 1000,
  );

  const litigeState = createLitigeState();
  const dealNumber = 1;

  const currentDeal = createDealMachine({
    seed: getDealSeed(
      options.baseSeed,
      dealNumber,
    ),
    dealer,
    litigeState,
  });

  const history = createMatchHistory();

  return Object.freeze({
    ...(rulesVersion === LEGACY_MATCH_RULES_VERSION ? {} : { rulesVersion }),
    baseSeed: options.baseSeed,
    firstDealer,
    dealNumber,
    dealer,
    score,
    litigeState,
    currentDeal,
    history,
  });
}

export function applyMatchBiddingAction(
  state: MatchMachineState,
  action: BiddingAction,
): MatchMachineState {
  resolveMatchRulesVersion(state.rulesVersion);
  if (state.score.completed) {
    throw new Error(
      "Match is already completed.",
    );
  }

  const currentDeal =
    applyDealMachineBiddingAction(
      state.currentDeal,
      action,
    );

  const history =
    appendBiddingHistoryEvent(
      state.history,
      state.dealNumber,
      action,
    );

  const stateWithAction =
    Object.freeze({
      ...state,
      currentDeal,
      history,
    });

  if (currentDeal.phase === "FINISHED") {
    return finalizeFinishedDeal(
      stateWithAction,
      currentDeal,
    );
  }

  return stateWithAction;
}

export function applyMatchCardPlay(
  state: MatchMachineState,
  player: PlayerPosition,
  card: Card,
): MatchMachineCardPlayResult {
  if (state.score.completed) {
    throw new Error(
      "Match is already completed.",
    );
  }

  const dealPlay =
    applyDealMachineCardPlay(
      state.currentDeal,
      player,
      card,
      resolveMatchRulesVersion(state.rulesVersion),
    );

  const history =
    appendCardPlayHistoryEvent(
      state.history,
      state.dealNumber,
      player,
      card,
    );

  const stateWithAction =
    Object.freeze({
      ...state,
      currentDeal: dealPlay.state,
      history,
    });

  const nextState =
    dealPlay.state.phase === "FINISHED"
      ? finalizeFinishedDeal(
          stateWithAction,
          dealPlay.state,
        )
      : stateWithAction;

  return Object.freeze({
    state: nextState,
    dealPlay,
  });
}

export function advanceMatchToNextDeal(
  state: MatchMachineState,
): MatchMachineState {
  if (state.currentDeal.phase !== "FINISHED") {
    throw new Error(
      "Current deal must be finished before starting the next deal.",
    );
  }

  if (state.score.completed) {
    throw new Error(
      "Match is already completed.",
    );
  }

  return finalizeFinishedDeal(
    state,
    state.currentDeal,
  );
}
