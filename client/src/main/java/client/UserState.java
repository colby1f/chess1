package client;

import chess.ChessGame;
import model.GameData;

import java.util.Objects;

public class UserState {

    private final String url;
    private Client client;
    private String state;
    private String user;
    private String authToken;
    private GameData game;
    private ChessGame.TeamColor color;
    private final Repl repl;

    public UserState(String serverUrl, Repl repl) {
        url = serverUrl;
        client = new LoggedOutClient(this, url);
        state = "Logged Out";
        user = null;
        authToken = null;
        game = null;
        color = null;
        this.repl = repl;
    }


    public void setState(String newClient) throws ResponseException {
        state = newClient;
        if (Objects.equals(newClient, "Logged Out")) {
            client = new LoggedOutClient(this, url);
        } else if (Objects.equals(newClient, "Logged In")) {
            client = new LoggedInClient(this, user, url);
        } else if (Objects.equals(newClient, "Game")) {
            client = new InGameClient(this, user, url, repl);
        }
    }

    public String getState() {
        return state;
    }

    public Client getClient() {
        return client;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getUser() {
        return user;
    }

    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }

    public String getAuthToken() {
        return authToken;
    }

    public void setGame(GameData game) {
        this.game = game;
    }

    public GameData getGame() {
        return game;
    }

    public void setColor(ChessGame.TeamColor color) {
        this.color = color;
    }

    public ChessGame.TeamColor getColor() {
        return color;
    }
}
