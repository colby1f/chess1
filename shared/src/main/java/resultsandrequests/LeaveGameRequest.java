package resultsandrequests;

import chess.ChessGame;

public record LeaveGameRequest(ChessGame.TeamColor color, int gameID) {
}
