package remote;

import client.Repl;
import client.ResponseException;
import com.google.gson.Gson;
import jakarta.websocket.*;
import websocket.messages.ServerMessage;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class WebSocketFacade extends Endpoint {

    Session session;
    Repl repl;

    public WebSocketFacade(String url, Repl repl) throws ResponseException {
        try {
            this.repl = repl;
            url = url.replace("http", "ws");
            URI socketURI = new URI(url + "/ws");

            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            session = container.connectToServer(this, socketURI);

            session.addMessageHandler(String.class, message -> {
                ServerMessage notification = new Gson().fromJson(message, ServerMessage.class);
                repl.notifyMessage(notification);
            });

        } catch (DeploymentException | IOException | URISyntaxException e) {
            throw new ResponseException(400, e.getMessage()); // CHECK THIS CODE
        }
    }

    @Override
    public void onOpen(Session session, EndpointConfig endpointConfig) {
    }




}
