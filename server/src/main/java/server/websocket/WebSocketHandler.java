package server.websocket;

import chess.ChessGame;
import chess.ChessMove;
import chess.InvalidMoveException;
import com.google.gson.Gson;
import dataaccess.DataAccess;
import dataaccess.DataAccessException;
import io.javalin.websocket.*;
import model.AuthData;
import model.GameData;
import org.eclipse.jetty.websocket.api.Session;
import org.jetbrains.annotations.NotNull;
import websocket.commands.MakeMoveCommand;
import websocket.commands.UserGameCommand;
import websocket.messages.ErrorMessage;
import websocket.messages.LoadGame;
import websocket.messages.Notification;

import java.io.IOException;

public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {

    private final ConnectionManager connections;
    private final DataAccess dataAccess;

    public WebSocketHandler(ConnectionManager connections, DataAccess dataAccess) {
        this.connections = connections;
        this.dataAccess = dataAccess;
    }


    @Override
    public void handleConnect(WsConnectContext ctx) {
        System.out.println("Game Joined");
        ctx.enableAutomaticPings();
    }

    @Override
    public void handleMessage(WsMessageContext ctx) throws DataAccessException {
        UserGameCommand command = new Gson().fromJson(ctx.message(), UserGameCommand.class);

        Connection connection = connections.get(ctx.session);
        if (connection == null) {
            connection = new Connection(ctx.session, command.getAuthToken(), command.getGameID());
        }

        if (command.getCommandType() == UserGameCommand.CommandType.MAKE_MOVE) {
            command = new Gson().fromJson(ctx.message(), MakeMoveCommand.class);
        }

        switch (command.getCommandType()) {
            case CONNECT -> connect(connection, command.getGameID());
            case LEAVE -> leave(connection);
            case MAKE_MOVE -> makeMove(connection, (MakeMoveCommand) command);
            case RESIGN -> resign(connection, command);
        }
    }


    @Override
    public void handleClose(@NotNull WsCloseContext ctx) throws DataAccessException {
        System.out.println("Left Game");
        Connection connection = connections.get(ctx.session);
        leave(connection);
    }


    private void connect(Connection connection, int gameID) throws DataAccessException {

        connections.addConnection(connection, connection.session());

        if (dataAccess.getAuth(connection.authToken()) == null) {
            var errorMessage = new ErrorMessage("Error: unauthorized");
            connections.sendError(connection, errorMessage);
        } else if (dataAccess.getGame(gameID) == null) {
            var errorMessage = new ErrorMessage("Error: Game does not exist");
            connections.sendError(connection, errorMessage);
        } else {
            String username = dataAccess.getAuth(connection.authToken()).username();
            ChessGame.TeamColor color = dataAccess.getPlayerColor(dataAccess.getAuth(connection.authToken()).username());

            String message;
            if (color != null) {
                message = String.format("%s joined in the game as %s", username, color);
            } else {
                message = String.format("%s is observing the game", username);
            }

            var notification = new Notification(message);
            var loadGame = new LoadGame(dataAccess.getGame(gameID));
            connections.messageGame(connection, connection.gameID(), notification);
            connections.loadBoardForOne(connection, loadGame);
        }
    }


    private void leave(Connection connection) throws DataAccessException {
        Session session = connections.remove(connection);
        ChessGame.TeamColor color = dataAccess.getPlayerColor(dataAccess.getAuth(connection.authToken()).username());

        if (color != null) {
            dataAccess.removePlayer(color, connection.gameID());
        }

        if (session != null) {
            String username = dataAccess.getAuth(connection.authToken()).username();
            var message = String.format("%s left the game", username);
            var notification = new Notification(message);
            connections.messageGame(connection.gameID(), notification);
        }
    }


    private void makeMove(Connection connection, MakeMoveCommand command) throws DataAccessException {
        GameData gameData = dataAccess.getGame(command.getGameID());
        ChessGame game = gameData.game();

        try {
            if (game.isGameOver()) {
                throw new InvalidMoveException("Game is over");
            }

            AuthData authData = dataAccess.getAuth(command.getAuthToken());

            if (authData == null) {
                throw new InvalidMoveException("Unauthorized");
            }

            ChessGame.TeamColor color = dataAccess.getPlayerColor(authData.username());

            if (color == null) {
                throw new InvalidMoveException("Cannot make moves as observer");
            }

            if (color != game.getTeamTurn()) {
                throw new InvalidMoveException("Not your turn");
            }

            ChessMove move = command.getMove();
            game.makeMove(move);
            int moveStartRow = move.getStartPosition().getRow();
            char moveStartCol = convertColumnToLetter(move.getStartPosition().getColumn());
            int moveEndRow = move.getEndPosition().getRow();
            char moveEndCol = convertColumnToLetter(move.getEndPosition().getColumn());

            String username = authData.username();

            var message = String.format("%s made move %c%d to %c%d", username, moveStartCol, moveStartRow, moveEndCol, moveEndRow);
            var notification = new Notification(message);

            connections.loadBoardForGame(gameData.gameID(), new LoadGame(gameData));
            connections.messageGame(connection, connection.gameID(), notification);

            String usernameUse = gameData.whiteUsername();
            if (game.getTeamTurn() == ChessGame.TeamColor.BLACK) {
                usernameUse = gameData.blackUsername();
            }

            if (game.isInCheckmate(game.getTeamTurn())) {
                var checkmateMessage = String.format("\n%s is in checkmate", usernameUse);
                connections.messageGame(gameData.gameID(), new Notification(checkmateMessage));
                game.gameIsOver();
            } else if (game.isInCheck(game.getTeamTurn())) {
                var checkMessage = String.format("\n%s is in check", usernameUse);
                connections.messageGame(gameData.gameID(), new Notification(checkMessage));
            } else if (game.isInStalemate(game.getTeamTurn())) {
                connections.messageGame(gameData.gameID(), new Notification("\nStalemate"));
                game.gameIsOver();
            }

            dataAccess.updateGame(new GameData(gameData.gameID(), gameData.whiteUsername(), gameData.blackUsername(), gameData.gameName(), game));


        } catch (InvalidMoveException e) {
            try {
                connection.send(new Gson().toJson(new ErrorMessage("Error: " + e.getMessage())));
            } catch (IOException ex) {
                connections.remove(connection);
            }
        }
    }


    private void resign(Connection connection, UserGameCommand command) throws DataAccessException {

        GameData gameData = dataAccess.getGame(command.getGameID());
        ChessGame game = gameData.game();

        if (game.isGameOver()) {
            try {
                connection.send(new Gson().toJson(new ErrorMessage("Error: game is over")));
            } catch (IOException ex) {
                connections.remove(connection);
            }
        } else {
            ChessGame.TeamColor color = dataAccess.getPlayerColor(dataAccess.getAuth(connection.authToken()).username());

            if (color == null) {
                try {
                    connection.send(new Gson().toJson(new ErrorMessage("Error: cannot resign as observer")));
                } catch (IOException ex) {
                    connections.remove(connection);
                }
            } else {
                game.gameIsOver();
                String username = dataAccess.getAuth(connection.authToken()).username();
                var message = String.format("%s resigned", username);
                var notification = new Notification(message);
                connections.messageGame(command.getGameID(), notification);
                dataAccess.updateGame(new GameData(gameData.gameID(), gameData.whiteUsername(), gameData.blackUsername(), gameData.gameName(), game));
            }
        }


    }


    private char convertColumnToLetter(int col) throws InvalidMoveException {

        return switch (col) {
            case 1 -> 'a';
            case 2 -> 'b';
            case 3 -> 'c';
            case 4 -> 'd';
            case 5 -> 'e';
            case 6 -> 'f';
            case 7 -> 'g';
            case 8 -> 'h';
            default -> throw new InvalidMoveException("Error: Invalid Move");
        };
    }


}
