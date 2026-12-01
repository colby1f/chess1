package userview;

import client.UserState;
import ui.EscapeSequences;
import websocket.messages.ServerMessage;

public class ConsoleView {


    public void startUp(UserState userState) {
        System.out.println(EscapeSequences.SET_TEXT_COLOR_MAGENTA + "\uD83D\uDC36 Welcome to Chess");
        System.out.println(userState.getClient().help());
    }

    public void printResult(String result) {
        System.out.println(EscapeSequences.SET_TEXT_COLOR_MAGENTA + result);
        System.out.print(EscapeSequences.RESET_TEXT_COLOR);
    }

    public void printError(String message) {
        System.out.println(EscapeSequences.SET_TEXT_COLOR_RED + message);
        System.out.print(EscapeSequences.RESET_TEXT_COLOR);
    }

    public void printPrompt(UserState userState) {
        System.out.print("\n" + EscapeSequences.SET_TEXT_COLOR_LIGHT_GREY + userState.getState() + ">>> " + EscapeSequences.SET_TEXT_COLOR_BLUE);
    }


    public void notifyMessage(ServerMessage notification) {
        System.out.print(EscapeSequences.SET_TEXT_COLOR_MAGENTA);
        System.out.print(notification);
        System.out.println();
    }


}
