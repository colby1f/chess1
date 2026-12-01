package client;

import java.util.Scanner;

import ui.EscapeSequences;
import websocket.messages.ServerMessage;

public class Repl {

    private final UserState userState;
    private final ConsoleView consoleView;

    public Repl(String serverUrl) {
        consoleView = new ConsoleView();
        this.userState = new UserState(serverUrl, consoleView);
    }

    public void run() {
        System.out.println("\uD83D\uDC36 Welcome to Chess");
        System.out.print(userState.getClient().help());

        Scanner scanner = new Scanner(System.in);
        var result = "";
        while (!result.equals("quit")) {
            consoleView.printPrompt(userState);
            String line = scanner.nextLine();

            try {
                result = userState.getClient().eval(line);
                consoleView.printResult(result);
            } catch (Throwable e) {
                consoleView.printError(e.getMessage());
            }
        }
    }
}
