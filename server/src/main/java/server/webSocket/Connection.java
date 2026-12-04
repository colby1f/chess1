package server.webSocket;

import org.eclipse.jetty.websocket.api.Session;

import java.io.IOException;

public class Connection {

    private final Session session;
    private final String authToken;
    private final int gameID;
    private boolean gameOver;

    public Connection(Session session, String authToken, int gameID) {
        this.session = session;
        this.authToken = authToken;
        this.gameID = gameID;
        this.gameOver = false;

    }

    public boolean isOpen() {
        return session.isOpen();
    }

    public Session getSession() {
        return session;
    }

    public String getAuthToken() {
        return authToken;
    }

    public int getGameID() {
        return gameID;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void gameIsOver() {
        gameOver = true;
    }

    public void send(String message) throws IOException {
        synchronized (session) {
            session.getRemote().sendString(message);
        }
    }

}
