package userview;

import chess.ChessGame;
import client.UserState;
import ui.EscapeSequences;
import websocket.messages.LoadGame;
import websocket.messages.Notification;

import java.util.Objects;

public class ConsoleView {


    public void startUp(UserState userState) {
        System.out.println(EscapeSequences.SET_TEXT_COLOR_MAGENTA + "\uD83D\uDC36 Welcome to Chess");
        System.out.println(userState.getClient().help());
    }

    public void printResult(String result) {
        System.out.println("\n" + EscapeSequences.SET_TEXT_COLOR_MAGENTA + result);
        System.out.print(EscapeSequences.RESET_TEXT_COLOR);
    }

    public void printError(String message) {
        System.out.println("\n\n" + EscapeSequences.SET_TEXT_COLOR_RED + message);
        System.out.print(EscapeSequences.RESET_TEXT_COLOR);
    }

    public void printPrompt(String currentState) {
        String currentStatePrint = currentState;

        if (Objects.equals(currentState, "Observing")) {
            currentStatePrint = "Game";
        }

        System.out.print("\n" + EscapeSequences.SET_TEXT_COLOR_LIGHT_GREY + currentStatePrint + ">>> " + EscapeSequences.SET_TEXT_COLOR_BLUE);
    }


    public void notifyMessage(Notification notification) {
        System.out.print(EscapeSequences.SET_TEXT_COLOR_MAGENTA);
        System.out.println("\n\n" + notification.getMessage());
    }

    public void printBoard(LoadGame loadGame, ChessGame.TeamColor color) {
        System.out.println();
        ChessBoardPrinter chessBoardPrinter = new ChessBoardPrinter(loadGame.getGame().game(), color);
        chessBoardPrinter.printChessBoard();
        System.out.println();
    }


}
