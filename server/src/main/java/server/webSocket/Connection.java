package server.webSocket;

import org.eclipse.jetty.websocket.api.Session;

import java.io.IOException;

public record Connection(Session session, String authToken, int gameID, boolean gameOver) {

    public Connection(Session session, String authToken, int gameID) {
        this(session, authToken, gameID, false);
    }

    public boolean isOpen() {
        return session.isOpen();
    }

    public void send(String message) throws IOException {
        synchronized (session) {
            session.getRemote().sendString(message);
        }
    }

}
