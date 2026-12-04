package remote;

import chess.ChessGame;
import chess.ChessMove;
import userview.ConsoleView;
import client.ResponseException;
import client.UserState;
import com.google.gson.Gson;
import jakarta.websocket.*;
import websocket.commands.MakeMoveCommand;
import websocket.commands.UserGameCommand;
import websocket.messages.ErrorMessage;
import websocket.messages.LoadGame;
import websocket.messages.Notification;
import websocket.messages.ServerMessage;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class WebSocketFacade extends Endpoint {

    Session session;
    ConsoleView consoleView;

    public WebSocketFacade(String url, ConsoleView consoleView, ChessGame.TeamColor color, UserState userState) throws ResponseException {
        try {
            this.consoleView = consoleView;
            url = url.replace("http", "ws");
            URI socketURI = new URI(url + "/ws");

            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            session = container.connectToServer(this, socketURI);

            session.addMessageHandler(String.class, message -> {
                ServerMessage serverMessage = new Gson().fromJson(message, ServerMessage.class);
                if (serverMessage.getServerMessageType() == ServerMessage.ServerMessageType.NOTIFICATION) {
                    consoleView.notifyMessage(new Gson().fromJson("\n" + message, Notification.class));
                    consoleView.printPrompt("Game");
                } else if (serverMessage.getServerMessageType() == ServerMessage.ServerMessageType.LOAD_GAME) {
                    LoadGame loadGame = new Gson().fromJson(message, LoadGame.class);
                    userState.setGame(loadGame.getGame());
                    consoleView.printBoard(loadGame, color);
                    consoleView.printPrompt("Game");
                } else if (serverMessage.getServerMessageType() == ServerMessage.ServerMessageType.ERROR) {
                    consoleView.printError(new Gson().fromJson("\n" + message, ErrorMessage.class).getMessage());
                    consoleView.printPrompt("Game");
                }
            });

        } catch (DeploymentException | IOException | URISyntaxException e) {
            throw new ResponseException(500, e.getMessage());
        }
    }

    @Override
    public void onOpen(Session session, EndpointConfig endpointConfig) {
    }


    public void joinGame(UserState userState) throws ResponseException {
        try {
            var command = new UserGameCommand(UserGameCommand.CommandType.CONNECT, userState.getAuthToken(),
                    userState.getGame().gameID(), userState.getColor());
            session.getBasicRemote().sendText(new Gson().toJson(command));
        } catch (IOException e) {
            throw new ResponseException(500, e.getMessage());
        }
    }


    public void leaveGame(UserState userState) throws ResponseException {
        try {
            var command = new UserGameCommand(UserGameCommand.CommandType.LEAVE, userState.getAuthToken(),
                    userState.getGame().gameID(), userState.getColor());
            session.getBasicRemote().sendText(new Gson().toJson(command));
        } catch (IOException e) {
            throw new ResponseException(500, e.getMessage());
        }
    }


    public void makeMove(UserState userState, ChessMove move) throws ResponseException {
        try {
            var command = new MakeMoveCommand(UserGameCommand.CommandType.MAKE_MOVE, userState.getAuthToken(),
                    userState.getGame().gameID(), move, userState.getColor());
            session.getBasicRemote().sendText(new Gson().toJson(command));
        } catch (IOException e) {
            throw new ResponseException(500, e.getMessage());
        }
    }


    public void resign(UserState userState) throws ResponseException {
        try {
            var command = new UserGameCommand(UserGameCommand.CommandType.RESIGN, userState.getAuthToken(),
                    userState.getGame().gameID(), userState.getColor());
            session.getBasicRemote().sendText(new Gson().toJson(command));
        } catch (IOException e) {
            throw new ResponseException(500, e.getMessage());
        }
    }


}
