package client;

import chess.ChessGame;
import chess.ChessMove;
import chess.ChessPosition;
import remote.WebSocketFacade;
import userview.ChessBoardPrinter;
import userview.ConsoleView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

public class ObserverClient implements Client {

    private final UserState userState;
    private final WebSocketFacade ws;

    public ObserverClient(UserState userState, String serverUrl, ConsoleView consoleView) throws ResponseException {
        this.userState = userState;
        ws = new WebSocketFacade(serverUrl, consoleView, userState.getColor(), userState);
        ws.joinGame(userState);
    }

    @Override
    public String eval(String input) {
        try {
            String[] tokens = input.toLowerCase().split(" ");

            String command;
            if (tokens.length > 0) {
                command = tokens[0];
            } else {
                command = "help";
            }

            String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);

            return switch (command) {
                case "highlight" -> highlight(params[0]);
                case "redraw" -> redraw();
                case "leave" -> leaveGame();
                default -> help();
            };
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public String redraw() {
        ChessBoardPrinter chessBoardPrinter = new ChessBoardPrinter(userState.getGame().game(), ChessGame.TeamColor.WHITE);
        chessBoardPrinter.printChessBoard();
        return "Current Board";
    }


    public String leaveGame() throws ResponseException {
        ws.leaveGame(userState);
        userState.setState("Logged In");
        userState.setColor(null);
        userState.setGame(null);
        return "You left the game";
    }

    public String highlight(String... params) throws ResponseException {
        if (params.length == 1) {

            ChessPosition position = convertStringToPosition(params[0]);
            Collection<ChessMove> availableMoves = userState.getGame().game().validMoves(position);
            Collection<ChessPosition> availablePositions = new ArrayList<>();
            availablePositions.add(position);

            for (ChessMove move : availableMoves) {
                availablePositions.add(move.getEndPosition());
            }

            ChessBoardPrinter chessBoardPrinter = new ChessBoardPrinter(userState.getGame().game(), ChessGame.TeamColor.WHITE, availablePositions);
            chessBoardPrinter.printChessBoard();
            return String.format("Available moves for position %s", params[0]);
        }
        throw new ResponseException(400, "Expected: <position>");
    }

    @Override
    public String help() {
        return """
                - Highlight Available Moves: "highlight" <position> (ex. a1)
                - Redraw Chess Board: "redraw"
                - Leave Game: "leave"
                """;
    }


    private ChessPosition convertStringToPosition(String moveString) throws ResponseException {
        try {
            char rowChar = moveString.charAt(0);

            int col = switch (rowChar) {
                case 'a' -> 1;
                case 'b' -> 2;
                case 'c' -> 3;
                case 'd' -> 4;
                case 'e' -> 5;
                case 'f' -> 6;
                case 'g' -> 7;
                case 'h' -> 8;
                default -> throw new ResponseException(400, "Error: Invalid Move Entry");
            };

            int row = Integer.parseInt(String.valueOf((moveString.charAt(1))));

            return new ChessPosition(row, col);

        } catch (Exception e) {
            throw new ResponseException(400, "Error: Chess position entry must be letter column and number row (ie. a2)");
        }
    }

}
