import type { AddressInfo } from "node:net";
import { describe, expect, it } from "vitest";
import { PLAYER_POSITIONS, createPlayerClientSnapshot, type LiveMatchRoomSnapshotDocument } from "@atoutia/belote-engine";
import { AuthService } from "../src/authService.js";
import { LiveRoomStore } from "../src/liveRoomStore.js";
import { createBackendServer } from "../src/server.js";
import { SQLiteAuthRepository } from "../src/sqliteAuthRepository.js";
import { SQLiteLiveRoomRepository } from "../src/sqliteLiveRoomRepository.js";
import { createParticipantIdForAccount } from "../src/participantIdentity.js";

async function fixture() {
  const authRepository = new SQLiteAuthRepository({ databasePath: ":memory:" });
  const repository = new SQLiteLiveRoomRepository({ databasePath: ":memory:" });
  const auth = new AuthService({ repository: authRepository });
  const store = new LiveRoomStore({ repository });
  let room = store.create({ mode: "PRIVATE" });
  const sessionId = room.managedRoom.room.session.sessionId;
  const identities = PLAYER_POSITIONS.map(() => {
    const account = auth.createAccount();
    return { token: auth.createSession(account.accountId).token, participantId: createParticipantIdForAccount(account.accountId) };
  });
  for (const [i, player] of PLAYER_POSITIONS.entries()) room = store.claimSeat({ sessionId, player,
    expectedRevision: room.revision, participantId: identities[i]!.participantId });
  store.start({ sessionId, expectedRevision: room.revision });
  const server = createBackendServer({ roomStore: store, authService: auth });
  await new Promise<void>((resolve) => server.listen(0, "127.0.0.1", resolve));
  const base = `http://127.0.0.1:${(server.address() as AddressInfo).port}/api/v1/rooms/${sessionId}`;
  const read = (capability?: string, token = identities[0]!.token) => fetch(base + "/snapshot", { method: "POST",
    headers: { authorization: `Bearer ${token}`, ...(capability === undefined ? {} : { "X-Atoutia-Deal-Summary": capability }) } });
  return { auth, store, repository, sessionId, identities, base, read, close: async () => {
    await new Promise<void>((resolve, reject) => server.close(error => error ? reject(error) : resolve()));
    repository.close(); authRepository.close();
  } };
}

describe("opt-in authoritative deal summary", () => {
  it("preserves the exact default public shape and only enables the recognized capability", async () => {
    const f = await fixture();
    try {
      for (const capability of [undefined, "0", "future"]) {
        const response = await f.read(capability);
        expect(response.status).toBe(200);
        const body = await response.json() as LiveMatchRoomSnapshotDocument;
        expect(body.game.match.public).not.toHaveProperty("lastDealSummary");
      }
      const enabled = await (await f.read("1")).json() as LiveMatchRoomSnapshotDocument;
      expect(enabled.game.match.public.lastDealSummary).toBeNull();
    } finally { await f.close(); }
  });

  it("returns the engine award after the last card, persists it in SQLite and preserves old-room fallback", async () => {
    const f = await fixture();
    try {
      let responseBody: LiveMatchRoomSnapshotDocument | undefined;
      for (let step = 0; step < 40; step++) {
        const room = f.store.get(f.sessionId)!;
        const state = room.managedRoom.room.session.state;
        if (state.dealNumber > 1) break;
        const player = state.currentDeal.phase === "BIDDING" ? state.currentDeal.bidding.currentPlayer : state.currentDeal.trickSequence!.currentTrick.currentPlayer;
        const actions = createPlayerClientSnapshot(state, player).actions;
        const take = actions.biddingActions.find(a => a.type === "TAKE");
        const command = take ? { type: "TAKE", suit: take.suit } : { type: "PLAY_CARD", card: actions.legalCards[0] };
        const response = await fetch(f.base + "/commands", { method: "POST", headers: {
          authorization: `Bearer ${f.identities[PLAYER_POSITIONS.indexOf(player)]!.token}`,
          "content-type": "application/json", "X-Atoutia-Deal-Summary": "1",
        }, body: JSON.stringify({ document: { formatVersion: 1, engineVersion: "0.1.0", sessionId: f.sessionId,
          expectedRevision: room.revision, command } }) });
        expect(response.status).toBe(200);
        responseBody = await response.json() as LiveMatchRoomSnapshotDocument;
        expect(responseBody.revision).toBe(room.revision + 1);
      }
      const state = f.store.get(f.sessionId)!.managedRoom.room.session.state;
      expect(state.dealNumber).toBe(2);
      expect(responseBody!.game.match.public.lastDealSummary).toEqual(state.lastDealSummary);
      const hydrated = new LiveRoomStore({ repository: f.repository });
      expect(hydrated.get(f.sessionId)!.managedRoom.room.session.state.lastDealSummary).toEqual(state.lastDealSummary);
      const extended = await (await f.read("1")).json() as LiveMatchRoomSnapshotDocument;
      expect(extended.game.match.public.lastDealSummary).toEqual(state.lastDealSummary);
      expect(JSON.stringify(extended.game.match.public.lastDealSummary)).not.toMatch(/seed|history|hands|token/i);
      const legacy = await (await f.read()).json() as LiveMatchRoomSnapshotDocument;
      expect(legacy.game.match.public).not.toHaveProperty("lastDealSummary");
      const oldDocument = JSON.parse(JSON.stringify(f.repository.get(f.sessionId)!));
      delete oldDocument.room.managedRoom.room.session.state.lastDealSummary;
      f.repository.save(oldDocument);
      const oldRoom = new LiveRoomStore({ repository: f.repository });
      expect(oldRoom.get(f.sessionId)!.managedRoom.room.session.state.lastDealSummary).toBeUndefined();
    } finally { await f.close(); }
  });

  it("does not turn the capability into permission to read another participant's snapshot", async () => {
    const f = await fixture();
    try {
      expect((await f.read("1", "atk1_invalid")).status).toBe(401);
      // A valid authenticated account which has not claimed a seat remains forbidden.
      const outsider = f.auth.createSession(f.auth.createAccount().accountId);
      expect((await f.read("1", outsider.token)).status).toBe(403);
      const response = await fetch(f.base + "/snapshot", { method: "POST", headers: { "X-Atoutia-Deal-Summary": "1" } });
      expect(response.status).toBe(401);
    } finally { await f.close(); }
  });
});
