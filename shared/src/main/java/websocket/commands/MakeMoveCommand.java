package websocket.commands;

import chess.ChessGame;
import chess.ChessMove;

public class MakeMoveCommand extends UserGameCommand {

    private final ChessMove move;

    public MakeMoveCommand(CommandType commandType, String authToken, Integer gameID, ChessMove move, ChessGame.TeamColor color) {
        super(commandType, authToken, gameID, color);
        this.move = move;
    }

    public ChessMove getMove() {
        return move;
    }
}
