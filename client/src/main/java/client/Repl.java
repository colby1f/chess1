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
        consoleView.startUp(userState);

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
