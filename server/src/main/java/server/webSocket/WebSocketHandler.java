package server.webSocket;

import com.google.gson.Gson;
import dataaccess.DataAccess;
import io.javalin.websocket.*;
import org.eclipse.jetty.websocket.api.Session;
import org.jetbrains.annotations.NotNull;
import websocket.commands.UserGameCommand;
import websocket.messages.Notification;

public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {

    private final ConnectionManager connections;
    private final DataAccess dataAccess;

    public WebSocketHandler(ConnectionManager connections, DataAccess dataAccess) {
        this.connections = connections;
        this.dataAccess = dataAccess;
    }


    @Override
    public void handleConnect(WsConnectContext ctx) {
        System.out.println("Game Joined");
        ctx.enableAutomaticPings();
    }

    @Override
    public void handleMessage(WsMessageContext ctx) {
        UserGameCommand command = new Gson().fromJson(ctx.message(), UserGameCommand.class);
        Connection connection = new Connection(ctx.session, command.getAuthToken(), command.getGameID());
        switch (command.getCommandType()) {
            case CONNECT -> connect(command.getAuthToken(), connection);
            case LEAVE -> leave(connection);
            case MAKE_MOVE -> makeMove(connection);
        }
    }


    @Override
    public void handleClose(@NotNull WsCloseContext ctx) {
        System.out.println("Game Left");
        Connection connection = connections.get(ctx.session);
        leave(connection);
    }


    private void connect(String authToken, Connection connection) {
        connections.addConnection(connection, connection.session());
        var message = String.format("%s ___fix this___ joined in the game", authToken);
        var notification = new Notification(message);
        connections.messageGame(connection, connection.gameID(), notification);
    }


    private void leave(Connection connection) {
        Session session = connections.remove(connection);
        if (session != null) {
            var message = String.format("%s ___fix this___ left the game", session);
            var notification = new Notification(message);
            connections.messageGame(connection.gameID(), notification);
        }
    }


    private void makeMove(Connection connection) {

    }


}
