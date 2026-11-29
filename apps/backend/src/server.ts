import {
  createServer,
  type IncomingMessage,
  type Server,
  type ServerResponse,
} from "node:http";

import {
  BELOTE_ENGINE_VERSION,
  PLAYER_POSITIONS,
  getLiveMatchSeatParticipant,
  isMatchSessionId,
  parseLiveMatchRoomCommandDocument,
  withDealSummary,
  type LiveMatchRoomSnapshotDocument,
  type RevisionedLiveMatchRoom,
  type LiveMatchRoomCommandDocument,
  type PlayerPosition,
} from "@atoutia/belote-engine";

import {
  handleAuthHttpRequest,
} from "./authHttp.js";

import type {
  AuthService,
} from "./authService.js";

import {
  InvalidJsonBodyError,
  RequestBodyTooLargeError,
  readJsonBody,
  sendJson,
  sendMethodNotAllowed,
  sendNotFound,
} from "./http.js";

import {
  authenticateHttpParticipant,
} from "./httpAuthentication.js";

import {
  LiveRoomNotFoundError,
  LiveRoomStore,
} from "./liveRoomStore.js";

import {
  createMatchHistoryEntry,
} from "./matchHistoryEntry.js";

import type {
  MatchResultRepository,
} from "./matchResultRepository.js";

import {
  isMatchMode,
  type MatchMode,
} from "./matchMode.js";

export interface CreateBackendServerOptions {
  readonly roomStore?:
    LiveRoomStore;

  readonly authService?:
    AuthService;

  readonly matchResultRepository?:
    MatchResultRepository;
}

interface CreateRoomBody {
  readonly mode?:
    MatchMode;
}

interface SeatMutationBody {
  readonly participantId:
    string;

  readonly player:
    PlayerPosition;

  readonly expectedRevision:
    number;
}

interface AuthenticatedSeatMutationBody {
  readonly player:
    PlayerPosition;

  readonly expectedRevision:
    number;
}

interface StartRoomBody {
  readonly expectedRevision:
    number;
}

interface ParticipantBody {
  readonly participantId:
    string;
}

interface CommandBody {
  readonly participantId:
    string;

  readonly document:
    LiveMatchRoomCommandDocument;
}

interface AuthenticatedCommandBody {
  readonly document:
    LiveMatchRoomCommandDocument;
}

function getPathname(
  request:
    IncomingMessage,
): string {
  const url =
    new URL(
      request.url ??
        "/",

      "http://localhost",
    );

  return url.pathname;
}

function getRoomRouteParts(
  pathname:
    string,
):
  | readonly [
      string,
      string | null,
    ]
  | null {
  const prefix =
    "/api/v1/rooms/";

  if (
    !pathname.startsWith(
      prefix,
    )
  ) {
    return null;
  }

  const remaining =
    pathname.slice(
      prefix.length,
    );

  if (
    remaining.length ===
      0
  ) {
    return null;
  }

  const parts =
    remaining.split(
      "/",
    );

  if (
    parts.length ===
      1
  ) {
    return [
      parts[0] ??
        "",

      null,
    ];
  }

  if (
    parts.length ===
      2 &&
    parts[1] !==
      ""
  ) {
    return [
      parts[0] ??
        "",

      parts[1] ??
        null,
    ];
  }

  return null;
}

function isObject(
  value:
    unknown,
): value is Record<
  string,
  unknown
> {
  return (
    typeof value ===
      "object" &&
    value !==
      null &&
    !Array.isArray(
      value,
    )
  );
}

function hasExactKeys(
  value:
    Record<
      string,
      unknown
    >,

  keys:
    readonly string[],
): boolean {
  const actualKeys =
    Object.keys(
      value,
    ).sort();

  const expectedKeys =
    [
      ...keys,
    ].sort();

  return (
    actualKeys.length ===
      expectedKeys.length &&
    actualKeys.every(
      (
        key,
        index,
      ) =>
        key ===
        expectedKeys[
          index
        ],
    )
  );
}

function isPlayerPosition(
  value:
    unknown,
): value is PlayerPosition {
  return (
    typeof value ===
      "string" &&
    (
      PLAYER_POSITIONS as
        readonly string[]
    ).includes(
      value,
    )
  );
}

function isValidParticipantId(
  value:
    unknown,
): value is string {
  return (
    typeof value ===
      "string" &&
    value.trim().length >
      0 &&
    value ===
      value.trim() &&
    value.length <=
      128
  );
}

function isValidRevision(
  value:
    unknown,
): value is number {
  return (
    typeof value ===
      "number" &&
    Number.isSafeInteger(
      value,
    ) &&
    value >=
      0
  );
}

function parseCreateRoomBody(
  value:
    unknown,
):
  | CreateRoomBody
  | null {
  if (
    value ===
      null
  ) {
    return Object.freeze(
      {},
    );
  }

  if (
    !isObject(
      value,
    )
  ) {
    return null;
  }

  const keys =
    Object.keys(
      value,
    );

  if (
    keys.length ===
      0
  ) {
    return Object.freeze(
      {},
    );
  }

  if (
    !hasExactKeys(
      value,
      [
        "mode",
      ],
    ) ||
    !isMatchMode(
      value.mode,
    )
  ) {
    return null;
  }

  return Object.freeze({
    mode:
      value.mode,
  });
}

function parseSeatMutationBody(
  value:
    unknown,
):
  | SeatMutationBody
  | null {
  if (
    !isObject(
      value,
    )
  ) {
    return null;
  }

  if (
    !hasExactKeys(
      value,
      [
        "participantId",
        "player",
        "expectedRevision",
      ],
    )
  ) {
    return null;
  }

  if (
    !isValidParticipantId(
      value.participantId,
    ) ||
    !isPlayerPosition(
      value.player,
    ) ||
    !isValidRevision(
      value.expectedRevision,
    )
  ) {
    return null;
  }

  return Object.freeze({
    participantId:
      value.participantId,

    player:
      value.player,

    expectedRevision:
      value.expectedRevision,
  });
}

function parseAuthenticatedSeatMutationBody(
  value:
    unknown,
):
  | AuthenticatedSeatMutationBody
  | null {
  if (
    !isObject(
      value,
    )
  ) {
    return null;
  }

  if (
    !hasExactKeys(
      value,
      [
        "player",
        "expectedRevision",
      ],
    )
  ) {
    return null;
  }

  if (
    !isPlayerPosition(
      value.player,
    ) ||
    !isValidRevision(
      value.expectedRevision,
    )
  ) {
    return null;
  }

  return Object.freeze({
    player:
      value.player,

    expectedRevision:
      value.expectedRevision,
  });
}

function parseStartRoomBody(
  value:
    unknown,
):
  | StartRoomBody
  | null {
  if (
    !isObject(
      value,
    )
  ) {
    return null;
  }

  if (
    !hasExactKeys(
      value,
      [
        "expectedRevision",
      ],
    )
  ) {
    return null;
  }

  if (
    !isValidRevision(
      value.expectedRevision,
    )
  ) {
    return null;
  }

  return Object.freeze({
    expectedRevision:
      value.expectedRevision,
  });
}

function parseParticipantBody(
  value:
    unknown,
):
  | ParticipantBody
  | null {
  if (
    !isObject(
      value,
    )
  ) {
    return null;
  }

  if (
    !hasExactKeys(
      value,
      [
        "participantId",
      ],
    )
  ) {
    return null;
  }

  if (
    !isValidParticipantId(
      value.participantId,
    )
  ) {
    return null;
  }

  return Object.freeze({
    participantId:
      value.participantId,
  });
}

function parseCommandDocument(
  value:
    unknown,
):
  | LiveMatchRoomCommandDocument
  | null {
  try {
    return parseLiveMatchRoomCommandDocument(
      JSON.stringify(
        value,
      ),
    );
  } catch {
    return null;
  }
}

function parseCommandBody(
  value:
    unknown,
):
  | CommandBody
  | null {
  if (
    !isObject(
      value,
    )
  ) {
    return null;
  }

  if (
    !hasExactKeys(
      value,
      [
        "participantId",
        "document",
      ],
    )
  ) {
    return null;
  }

  if (
    !isValidParticipantId(
      value.participantId,
    )
  ) {
    return null;
  }

  const document =
    parseCommandDocument(
      value.document,
    );

  if (
    document ===
      null
  ) {
    return null;
  }

  return Object.freeze({
    participantId:
      value.participantId,

    document,
  });
}

function parseAuthenticatedCommandBody(
  value:
    unknown,
):
  | AuthenticatedCommandBody
  | null {
  if (
    !isObject(
      value,
    )
  ) {
    return null;
  }

  if (
    !hasExactKeys(
      value,
      [
        "document",
      ],
    )
  ) {
    return null;
  }

  const document =
    parseCommandDocument(
      value.document,
    );

  if (
    document ===
      null
  ) {
    return null;
  }

  return Object.freeze({
    document,
  });
}

function handleHealth(
  response:
    ServerResponse,

  roomStore:
    LiveRoomStore,
): void {
  sendJson(
    response,
    200,
    {
      status:
        "ok",

      service:
        "@atoutia/backend",

      engineVersion:
        BELOTE_ENGINE_VERSION,

      liveRooms:
        roomStore.count(),
    },
  );
}

function handleMatchHistory(
  request:
    IncomingMessage,

  response:
    ServerResponse,

  authService:
    AuthService | undefined,

  matchResultRepository:
    MatchResultRepository | undefined,
): void {
  if (
    request.method !==
      "GET"
  ) {
    sendMethodNotAllowed(
      response,
    );

    return;
  }

  if (
    authService ===
      undefined ||
    matchResultRepository ===
      undefined
  ) {
    sendNotFound(
      response,
    );

    return;
  }

  const authentication =
    authenticateHttpParticipant(
      request,
      authService,
    );

  if (
    authentication.status ===
      "MISSING"
  ) {
    sendJson(
      response,
      401,
      {
        error:
          "AUTH_REQUIRED",
      },
    );

    return;
  }

  if (
    authentication.status ===
      "INVALID"
  ) {
    sendJson(
      response,
      401,
      {
        error:
          "AUTH_INVALID",
      },
    );

    return;
  }

  const url =
    new URL(
      request.url ??
        "/",

      "http://localhost",
    );

  const queryKeys =
    [
      ...url.searchParams.keys(),
    ];

  const limitValues =
    url.searchParams.getAll(
      "limit",
    );

  if (
    queryKeys.some(
      (
        key,
      ) =>
        key !==
          "limit",
    ) ||
    limitValues.length >
      1
  ) {
    sendJson(
      response,
      400,
      {
        error:
          "INVALID_REQUEST",
      },
    );

    return;
  }

  const limitText =
    limitValues[0];

  let limit =
    20;

  if (
    limitText !==
      undefined
  ) {
    if (
      !/^(?:[1-9]|[1-9][0-9]|100)$/.test(
        limitText,
      )
    ) {
      sendJson(
        response,
        400,
        {
          error:
            "INVALID_REQUEST",
        },
      );

      return;
    }

    limit =
      Number(
        limitText,
      );
  }

  const participantId =
    authentication
      .identity
      .participantId;

  const entries =
    matchResultRepository
      .listLatestByParticipant(
        participantId,
        limit,
      )
      .map(
        (
          result,
        ) =>
          createMatchHistoryEntry(
            result,
            participantId,
          ),
      );

  sendJson(
    response,
    200,
    {
      formatVersion:
        1,

      entries,
    },
  );
}

async function handleCreateRoom(
  request:
    IncomingMessage,

  response:
    ServerResponse,

  roomStore:
    LiveRoomStore,
): Promise<void> {
  const body =
    parseCreateRoomBody(
      await readJsonBody(
        request,
      ),
    );

  if (
    body ===
      null
  ) {
    sendJson(
      response,
      400,
      {
        error:
          "INVALID_REQUEST",
      },
    );

    return;
  }

  const room =
    body.mode ===
      undefined
      ? roomStore.create()
      : roomStore.create({
          mode:
            body.mode,
        });

  sendJson(
    response,
    201,
    roomStore.createSummary(
      room,
    ),
  );
}

function handleGetRoom(
  response:
    ServerResponse,

  roomStore:
    LiveRoomStore,

  sessionId:
    string,
): void {
  const room =
    roomStore.get(
      sessionId,
    );

  if (
    room ===
      undefined
  ) {
    sendJson(
      response,
      404,
      {
        error:
          "ROOM_NOT_FOUND",
      },
    );

    return;
  }

  sendJson(
    response,
    200,
    roomStore.createSummary(
      room,
    ),
  );
}

async function handleClaimSeat(
  request:
    IncomingMessage,

  response:
    ServerResponse,

  roomStore:
    LiveRoomStore,

  sessionId:
    string,

  authService:
    AuthService | undefined,
): Promise<void> {
  if (
    authService !==
      undefined
  ) {
    const authentication =
      authenticateHttpParticipant(
        request,
        authService,
      );

    if (
      authentication.status ===
        "MISSING"
    ) {
      sendJson(
        response,
        401,
        {
          error:
            "AUTH_REQUIRED",
        },
      );

      return;
    }

    if (
      authentication.status ===
        "INVALID"
    ) {
      sendJson(
        response,
        401,
        {
          error:
            "AUTH_INVALID",
        },
      );

      return;
    }

    const body =
      parseAuthenticatedSeatMutationBody(
        await readJsonBody(
          request,
        ),
      );

    if (
      body ===
        null
    ) {
      sendJson(
        response,
        400,
        {
          error:
            "INVALID_REQUEST",
        },
      );

      return;
    }

    const room =
      roomStore.claimSeat({
        sessionId,

        expectedRevision:
          body.expectedRevision,

        player:
          body.player,

        participantId:
          authentication
            .identity
            .participantId,
      });

    sendJson(
      response,
      200,
      roomStore.createSummary(
        room,
      ),
    );

    return;
  }

  const body =
    parseSeatMutationBody(
      await readJsonBody(
        request,
      ),
    );

  if (
    body ===
      null
  ) {
    sendJson(
      response,
      400,
      {
        error:
          "INVALID_REQUEST",
      },
    );

    return;
  }

  const room =
    roomStore.claimSeat({
      sessionId,

      expectedRevision:
        body.expectedRevision,

      player:
        body.player,

      participantId:
        body.participantId,
    });

  sendJson(
    response,
    200,
    roomStore.createSummary(
      room,
    ),
  );
}

async function handleReleaseSeat(
  request:
    IncomingMessage,

  response:
    ServerResponse,

  roomStore:
    LiveRoomStore,

  sessionId:
    string,

  authService:
    AuthService | undefined,
): Promise<void> {
  if (
    authService !==
      undefined
  ) {
    const authentication =
      authenticateHttpParticipant(
        request,
        authService,
      );

    if (
      authentication.status ===
        "MISSING"
    ) {
      sendJson(
        response,
        401,
        {
          error:
            "AUTH_REQUIRED",
        },
      );

      return;
    }

    if (
      authentication.status ===
        "INVALID"
    ) {
      sendJson(
        response,
        401,
        {
          error:
            "AUTH_INVALID",
        },
      );

      return;
    }

    const body =
      parseAuthenticatedSeatMutationBody(
        await readJsonBody(
          request,
        ),
      );

    if (
      body ===
        null
    ) {
      sendJson(
        response,
        400,
        {
          error:
            "INVALID_REQUEST",
        },
      );

      return;
    }

    const room =
      roomStore.releaseSeat({
        sessionId,

        expectedRevision:
          body.expectedRevision,

        player:
          body.player,

        participantId:
          authentication
            .identity
            .participantId,
      });

    sendJson(
      response,
      200,
      roomStore.createSummary(
        room,
      ),
    );

    return;
  }

  const body =
    parseSeatMutationBody(
      await readJsonBody(
        request,
      ),
    );

  if (
    body ===
      null
  ) {
    sendJson(
      response,
      400,
      {
        error:
          "INVALID_REQUEST",
      },
    );

    return;
  }

  const room =
    roomStore.releaseSeat({
      sessionId,

      expectedRevision:
        body.expectedRevision,

      player:
        body.player,

      participantId:
        body.participantId,
    });

  sendJson(
    response,
    200,
    roomStore.createSummary(
      room,
    ),
  );
}

async function handleStartRoom(
  request:
    IncomingMessage,

  response:
    ServerResponse,

  roomStore:
    LiveRoomStore,

  sessionId:
    string,

  authService:
    AuthService | undefined,
): Promise<void> {
  if (
    authService !==
      undefined
  ) {
    const authentication =
      authenticateHttpParticipant(
        request,
        authService,
      );

    if (
      authentication.status ===
        "MISSING"
    ) {
      sendJson(
        response,
        401,
        {
          error:
            "AUTH_REQUIRED",
        },
      );

      return;
    }

    if (
      authentication.status ===
        "INVALID"
    ) {
      sendJson(
        response,
        401,
        {
          error:
            "AUTH_INVALID",
        },
      );

      return;
    }

    const body =
      parseStartRoomBody(
        await readJsonBody(
          request,
        ),
      );

    if (
      body ===
        null
    ) {
      sendJson(
        response,
        400,
        {
          error:
            "INVALID_REQUEST",
        },
      );

      return;
    }

    const currentRoom =
      roomStore.get(
        sessionId,
      );

    if (
      currentRoom ===
        undefined
    ) {
      throw new LiveRoomNotFoundError(
        sessionId,
      );
    }

    const hostParticipantId =
      getLiveMatchSeatParticipant(
        currentRoom.managedRoom
          .room.seats,
        "PLAYER_0",
      );

    if (
      hostParticipantId !==
        authentication
          .identity
          .participantId
    ) {
      sendJson(
        response,
        403,
        {
          error:
            "PARTICIPANT_FORBIDDEN",
        },
      );

      return;
    }

    const room =
      roomStore.start({
        sessionId,

        expectedRevision:
          body.expectedRevision,
      });

    sendJson(
      response,
      200,
      roomStore.createSummary(
        room,
      ),
    );

    return;
  }

  const body =
    parseStartRoomBody(
      await readJsonBody(
        request,
      ),
    );

  if (
    body ===
      null
  ) {
    sendJson(
      response,
      400,
      {
        error:
          "INVALID_REQUEST",
      },
    );

    return;
  }

  const room =
    roomStore.start({
      sessionId,

      expectedRevision:
        body.expectedRevision,
    });

  sendJson(
    response,
    200,
    roomStore.createSummary(
      room,
    ),
  );
}

function snapshotForClient(request: IncomingMessage, snapshot: LiveMatchRoomSnapshotDocument, room: RevisionedLiveMatchRoom | undefined): LiveMatchRoomSnapshotDocument {
  if (request.headers["x-atoutia-deal-summary"] !== "1" || room === undefined) return snapshot;
  return Object.freeze({ ...snapshot, game: withDealSummary(snapshot.game, room.managedRoom.room.session.state) });
}

async function handleSnapshot(
  request:
    IncomingMessage,

  response:
    ServerResponse,

  roomStore:
    LiveRoomStore,

  sessionId:
    string,

  authService:
    AuthService | undefined,
): Promise<void> {
  if (
    authService !==
      undefined
  ) {
    const authentication =
      authenticateHttpParticipant(
        request,
        authService,
      );

    if (
      authentication.status ===
        "MISSING"
    ) {
      sendJson(
        response,
        401,
        {
          error:
            "AUTH_REQUIRED",
        },
      );

      return;
    }

    if (
      authentication.status ===
        "INVALID"
    ) {
      sendJson(
        response,
        401,
        {
          error:
            "AUTH_INVALID",
        },
      );

      return;
    }

    const body =
      await readJsonBody(
        request,
      );

    if (
      body !==
        null &&
      !(
        isObject(
          body,
        ) &&
        Object.keys(
          body,
        ).length ===
          0
      )
    ) {
      sendJson(
        response,
        400,
        {
          error:
            "INVALID_REQUEST",
        },
      );

      return;
    }

    const snapshot =
      roomStore.createParticipantSnapshot({
        sessionId,

        participantId:
          authentication
            .identity
            .participantId,
      });

    sendJson(
      response,
      200,
      snapshotForClient(request, snapshot, roomStore.get(sessionId)),
    );

    return;
  }

  const body =
    parseParticipantBody(
      await readJsonBody(
        request,
      ),
    );

  if (
    body ===
      null
  ) {
    sendJson(
      response,
      400,
      {
        error:
          "INVALID_REQUEST",
      },
    );

    return;
  }

  const snapshot =
    roomStore.createParticipantSnapshot({
      sessionId,

      participantId:
        body.participantId,
    });

  sendJson(
    response,
    200,
    snapshotForClient(request, snapshot, roomStore.get(sessionId)),
  );
}

async function handleCommand(
  request:
    IncomingMessage,

  response:
    ServerResponse,

  roomStore:
    LiveRoomStore,

  sessionId:
    string,

  authService:
    AuthService | undefined,
): Promise<void> {
  if (
    authService !==
      undefined
  ) {
    const authentication =
      authenticateHttpParticipant(
        request,
        authService,
      );

    if (
      authentication.status ===
        "MISSING"
    ) {
      sendJson(
        response,
        401,
        {
          error:
            "AUTH_REQUIRED",
        },
      );

      return;
    }

    if (
      authentication.status ===
        "INVALID"
    ) {
      sendJson(
        response,
        401,
        {
          error:
            "AUTH_INVALID",
        },
      );

      return;
    }

    const body =
      parseAuthenticatedCommandBody(
        await readJsonBody(
          request,
        ),
      );

    if (
      body ===
        null
    ) {
      sendJson(
        response,
        400,
        {
          error:
            "INVALID_COMMAND",
        },
      );

      return;
    }

    if (
      body.document
        .sessionId !==
      sessionId
    ) {
      sendJson(
        response,
        409,
        {
          error:
            "SESSION_MISMATCH",
        },
      );

      return;
    }

    const result =
      roomStore.applyCommand({
        sessionId,

        participantId:
          authentication
            .identity
            .participantId,

        document:
          body.document,
      });

    sendJson(
      response,
      200,
      snapshotForClient(request, result.snapshot, result.room),
    );

    return;
  }

  const body =
    parseCommandBody(
      await readJsonBody(
        request,
      ),
    );

  if (
    body ===
      null
  ) {
    sendJson(
      response,
      400,
      {
        error:
          "INVALID_COMMAND",
      },
    );

    return;
  }

  if (
    body.document
      .sessionId !==
    sessionId
  ) {
    sendJson(
      response,
      409,
      {
        error:
          "SESSION_MISMATCH",
      },
    );

    return;
  }

  const result =
    roomStore.applyCommand({
      sessionId,

      participantId:
        body.participantId,

      document:
        body.document,
    });

  sendJson(
    response,
    200,
    snapshotForClient(request, result.snapshot, result.room),
  );
}

function isRevisionMismatchError(
  error:
    unknown,
): boolean {
  return (
    error instanceof
      Error &&
    error.message.startsWith(
      "Match room revision mismatch:",
    )
  );
}

function isParticipantError(
  error:
    unknown,
): boolean {
  return (
    error instanceof
      Error &&
    (
      error.message.includes(
        "Participant",
      ) ||
      error.message.includes(
        "participant",
      )
    )
  );
}

function isCommandConflictError(
  error:
    unknown,
): boolean {
  if (
    !(
      error instanceof
        Error
    )
  ) {
    return false;
  }

  return (
    error.message.startsWith(
      "Cannot ",
    ) ||
    error.message.includes(
      "not legal",
    ) ||
    error.message.includes(
      "turn",
    )
  );
}

function isRoomConflictError(
  error:
    unknown,
): boolean {
  if (
    !(
      error instanceof
        Error
    )
  ) {
    return false;
  }

  return (
    error.message.startsWith(
      "Cannot ",
    ) ||
    error.message.includes(
      "seat",
    ) ||
    error.message.includes(
      "participant",
    )
  );
}

function handleDomainError(
  response:
    ServerResponse,

  error:
    unknown,
): void {
  if (
    error instanceof
      InvalidJsonBodyError
  ) {
    sendJson(
      response,
      400,
      {
        error:
          "INVALID_JSON",
      },
    );

    return;
  }

  if (
    error instanceof
      RequestBodyTooLargeError
  ) {
    sendJson(
      response,
      413,
      {
        error:
          "REQUEST_TOO_LARGE",
      },
    );

    return;
  }

  if (
    error instanceof
      LiveRoomNotFoundError
  ) {
    sendJson(
      response,
      404,
      {
        error:
          "ROOM_NOT_FOUND",
      },
    );

    return;
  }

  if (
    isRevisionMismatchError(
      error,
    )
  ) {
    sendJson(
      response,
      409,
      {
        error:
          "REVISION_MISMATCH",
      },
    );

    return;
  }

  if (
    isParticipantError(
      error,
    )
  ) {
    sendJson(
      response,
      403,
      {
        error:
          "PARTICIPANT_FORBIDDEN",
      },
    );

    return;
  }

  if (
    isCommandConflictError(
      error,
    )
  ) {
    sendJson(
      response,
      409,
      {
        error:
          "COMMAND_REJECTED",
      },
    );

    return;
  }

  if (
    isRoomConflictError(
      error,
    )
  ) {
    sendJson(
      response,
      409,
      {
        error:
          "ROOM_CONFLICT",
      },
    );

    return;
  }

  sendJson(
    response,
    500,
    {
      error:
        "INTERNAL_SERVER_ERROR",
    },
  );
}

async function handleRequest(
  request:
    IncomingMessage,

  response:
    ServerResponse,

  roomStore:
    LiveRoomStore,

  authService:
    AuthService | undefined,

  matchResultRepository:
    MatchResultRepository | undefined,
): Promise<void> {
  if (
    authService !==
      undefined
  ) {
    const handled =
      await handleAuthHttpRequest(
        request,
        response,
        authService,
      );

    if (
      handled
    ) {
      return;
    }
  }

  const pathname =
    getPathname(
      request,
    );

  if (
    pathname ===
      "/health"
  ) {
    if (
      request.method !==
        "GET"
    ) {
      sendMethodNotAllowed(
        response,
      );

      return;
    }

    handleHealth(
      response,
      roomStore,
    );

    return;
  }

  if (
    pathname ===
      "/api/v1/matches/history"
  ) {
    handleMatchHistory(
      request,
      response,
      authService,
      matchResultRepository,
    );

    return;
  }

  if (
    pathname ===
      "/api/v1/rooms"
  ) {
    if (
      request.method !==
        "POST"
    ) {
      sendMethodNotAllowed(
        response,
      );

      return;
    }

    await handleCreateRoom(
      request,
      response,
      roomStore,
    );

    return;
  }

  const roomRoute =
    getRoomRouteParts(
      pathname,
    );

  if (
    roomRoute ===
      null
  ) {
    sendNotFound(
      response,
    );

    return;
  }

  const [
    sessionId,
    action,
  ] =
    roomRoute;

  if (
    !isMatchSessionId(
      sessionId,
    )
  ) {
    sendJson(
      response,
      400,
      {
        error:
          "INVALID_SESSION_ID",
      },
    );

    return;
  }

  if (
    action ===
      null
  ) {
    if (
      request.method !==
        "GET"
    ) {
      sendMethodNotAllowed(
        response,
      );

      return;
    }

    handleGetRoom(
      response,
      roomStore,
      sessionId,
    );

    return;
  }

  if (
    action ===
      "seats"
  ) {
    if (
      request.method ===
        "POST"
    ) {
      await handleClaimSeat(
        request,
        response,
        roomStore,
        sessionId,
        authService,
      );

      return;
    }

    if (
      request.method ===
        "DELETE"
    ) {
      await handleReleaseSeat(
        request,
        response,
        roomStore,
        sessionId,
        authService,
      );

      return;
    }

    sendMethodNotAllowed(
      response,
    );

    return;
  }

  if (
    action ===
      "start"
  ) {
    if (
      request.method !==
        "POST"
    ) {
      sendMethodNotAllowed(
        response,
      );

      return;
    }

    await handleStartRoom(
      request,
      response,
      roomStore,
      sessionId,
      authService,
    );

    return;
  }

  if (
    action ===
      "snapshot"
  ) {
    if (
      request.method !==
        "POST"
    ) {
      sendMethodNotAllowed(
        response,
      );

      return;
    }

    await handleSnapshot(
      request,
      response,
      roomStore,
      sessionId,
      authService,
    );

    return;
  }

  if (
    action ===
      "commands"
  ) {
    if (
      request.method !==
        "POST"
    ) {
      sendMethodNotAllowed(
        response,
      );

      return;
    }

    await handleCommand(
      request,
      response,
      roomStore,
      sessionId,
      authService,
    );

    return;
  }

  sendNotFound(
    response,
  );
}

export function createBackendServer(
  options:
    CreateBackendServerOptions = {},
): Server {
  const roomStore =
    options.roomStore ??
    new LiveRoomStore();

  return createServer(
    (
      request,
      response,
    ) => {
      void handleRequest(
        request,
        response,
        roomStore,
        options.authService,
        options.matchResultRepository,
      ).catch(
        (
          error:
            unknown,
        ) => {
          handleDomainError(
            response,
            error,
          );
        },
      );
    },
  );
}
