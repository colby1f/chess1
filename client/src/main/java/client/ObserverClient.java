package client;

import chess.ChessGame;
import remote.WebSocketFacade;
import userview.ChessBoardPrinter;
import userview.ConsoleView;

public class ObserverClient implements Client {

    private final UserState userState;
    private final WebSocketFacade ws;

    public ObserverClient(UserState userState, String serverUrl, ConsoleView consoleView) throws ResponseException {
        this.userState = userState;
        ws = new WebSocketFacade(serverUrl, consoleView, userState.getColor(), userState);
        ws.joinGame(userState);
        new ChessBoardPrinter(userState.getGame().game(), ChessGame.TeamColor.WHITE).printChessBoard();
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

            return switch (command) {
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


    @Override
    public String help() {
        return """
                - Redraw Chess Board: "redraw"
                - Leave Game: "leave"
                """;
    }
}
