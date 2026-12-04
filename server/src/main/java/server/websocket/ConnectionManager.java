package server.websocket;

import com.google.gson.Gson;
import org.eclipse.jetty.websocket.api.Session;
import websocket.messages.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {

    private final Map<Connection, Session> connections = new ConcurrentHashMap<>();
    private final ArrayList<Connection> finishedGames = new ArrayList<>();

    public void addConnection(Connection connection, Session session) {
        connections.put(connection, session);
    }


    public Session remove(Connection connection) {
        return connections.remove(connection);
    }

    public Connection get(Session session) {
        for (Map.Entry<Connection, Session> keyValue : connections.entrySet()) {
            if (Objects.equals(keyValue.getValue(), session)) {
                return keyValue.getKey();
            }
        }

        return null;
    }


    public void messageGame(int gameID, Notification notification) {
        messageGame(null, gameID, notification);
    }

    public void messageGame(Connection excludeConnection, int gameID, Notification notification) {
        for (Connection connection : connections.keySet()) {
            if (connection.gameID() != gameID) {
                continue;
            }
            if (connection.equals(excludeConnection)) {
                continue;
            }
            if (connection.isNotOpen()) {
                connections.remove(connection);
                continue;
            }
            try {
                connection.send(new Gson().toJson(notification));
            } catch (IOException e) {
                connections.remove(connection);
            }
        }
    }


    public void loadBoardForGame(int gameID, LoadGame loadGame) {

        for (Connection connection : connections.keySet()) {
            if (connection.gameID() != gameID) {
                continue;
            }
            if (connection.isNotOpen()) {
                connections.remove(connection);
                continue;
            }

            try {
                connection.send(new Gson().toJson(loadGame));
            } catch (IOException e) {
                connections.remove(connection);
            }
        }
    }

    public void loadBoardForOne(Connection connectionToLoad, LoadGame loadGame) {

        for (Connection connection : connections.keySet()) {
            if (!connection.equals(connectionToLoad)) {
                continue;
            }
            if (connection.isNotOpen()) {
                connections.remove(connection);
                continue;
            }

            try {
                connection.send(new Gson().toJson(loadGame));
            } catch (IOException e) {
                connections.remove(connection);
            }
        }
    }


    public void endGame(int gameID) {

        for (Connection connection : connections.keySet()) {
            if (connection.gameID() == gameID) {
                finishedGames.add(connection);
            }
        }
    }

    public boolean gameFinished(int gameID) {
        for (Connection connection : finishedGames) {
            if (connection.gameID() == gameID) {
                return true;
            }
        }
        return false;
    }

    public void sendError(Connection connectionToSend, ErrorMessage errorMessage) {
        for (Connection connection : connections.keySet()) {
            if (connection.equals(connectionToSend)) {
                try {
                    connection.send(new Gson().toJson(errorMessage));
                } catch (IOException e) {
                    connections.remove(connection);
                }
            }
        }
    }
}

