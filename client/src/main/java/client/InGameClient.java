package client;

import chess.ChessMove;
import chess.ChessPiece;
import chess.ChessPosition;
import remote.WebSocketFacade;
import resultsandrequests.LeaveGameRequest;
import userview.ChessBoardPrinter;
import userview.ConsoleView;

import java.util.*;

public class InGameClient implements Client {

    private final UserState userState;
    private final ServerFacade server;
    private final WebSocketFacade ws;

    public InGameClient(UserState userState, String serverUrl, ConsoleView consoleView) throws ResponseException {
        this.userState = userState;
        server = new ServerFacade(serverUrl);
        ws = new WebSocketFacade(serverUrl, consoleView, userState.getColor(), userState);
        ws.joinGame(userState);
    }


    @Override
    public String eval(String input) {
        try {
            String[] tokens = input.toLowerCase().split(" ");

            String command;
            if (tokens.length > 0) {
                command = tokens[0];
            } else {
                command = "help";
            }

            String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);

            return switch (command) {
                case "highlight" -> highlight(params);
                case "move" -> move(params);
                case "redraw" -> redraw();
                case "resign" -> resign();
                case "leave" -> leaveGame();
                default -> help();
            };
        } catch (Exception e) {
            return e.getMessage();
        }
    }


    public String highlight(String... params) throws ResponseException {
        if (params.length == 1) {

            ChessPosition position = convertStringToPosition(params[0]);
            Collection<ChessMove> availableMoves = userState.getGame().game().validMoves(position);
            Collection<ChessPosition> availablePositions = new ArrayList<>();
            availablePositions.add(position);

            for (ChessMove move : availableMoves) {
                availablePositions.add(move.getEndPosition());
            }

            ChessBoardPrinter chessBoardPrinter = new ChessBoardPrinter(userState.getGame().game(), userState.getColor(), availablePositions);
            chessBoardPrinter.printChessBoard();
            return String.format("Available moves for position %s", params[0]);
        }
        throw new ResponseException(400, "Expected: <position>");
    }


    public String move(String... params) throws ResponseException {
        if (params.length == 2) {

            ChessPosition startPosition = convertStringToPosition(params[0]);
            ChessPosition endPosition = convertStringToPosition(params[1]);
            ws.makeMove(userState, new ChessMove(startPosition, endPosition, null));
            return String.format("%s to %s", params[0], params[1]);
        } else if (params.length == 3) {
            ChessPosition startPosition = convertStringToPosition(params[0]);
            ChessPosition endPosition = convertStringToPosition(params[1]);
            ws.makeMove(userState, new ChessMove(startPosition, endPosition, convertStringToPieceType(params[2])));
            return String.format("%s to %s", params[0], params[1]);
        }
        throw new ResponseException(400, "Expected: <current position> <new position> <optional promotion>");
    }


    public String redraw() {
        ChessBoardPrinter chessBoardPrinter = new ChessBoardPrinter(userState.getGame().game(), userState.getColor());
        chessBoardPrinter.printChessBoard();
        return "Current Board";
    }

    public String resign() throws ResponseException {
        System.out.print("Are you sure? (yes / no) >>> ");
        Scanner scanner = new Scanner(System.in);
        if (Objects.equals(scanner.nextLine(), "yes")) {
            ws.resign(userState);
        }
        return "";
    }


    public String leaveGame() throws ResponseException {
        server.leaveGame(new LeaveGameRequest(userState.getColor(), userState.getGame().gameID()), userState.getAuthToken());
        ws.leaveGame(userState);
        userState.setState("Logged In");
        userState.setColor(null);
        userState.setGame(null);
        return "You left the game";
    }


    public String help() {
        return """
                - Highlight Available Moves: "highlight" <position> (ex. a1)
                - Make a Move: "move" <current position> <new position> <optional promotion> (ex b3 a3 queen)
                - Redraw Chess Board: "redraw"
                - Resign: "resign"
                - Leave Game: "leave"
                """;
    }


    private ChessPosition convertStringToPosition(String moveString) throws ResponseException {
        try {
            char rowChar = moveString.charAt(0);

            int col = switch (rowChar) {
                case 'a' -> 1;
                case 'b' -> 2;
                case 'c' -> 3;
                case 'd' -> 4;
                case 'e' -> 5;
                case 'f' -> 6;
                case 'g' -> 7;
                case 'h' -> 8;
                default -> throw new ResponseException(400, "Error: Invalid Move Entry");
            };

            int row = Integer.parseInt(String.valueOf((moveString.charAt(1))));

            return new ChessPosition(row, col);

        } catch (Exception e) {
            throw new ResponseException(400, "Error: Chess position entry must be letter column and number row (ie. a2)");
        }
    }


    private ChessPiece.PieceType convertStringToPieceType(String pieceTypeString) throws ResponseException {

        String pieceTypeStringLowerCase = pieceTypeString.toLowerCase();

        return switch (pieceTypeStringLowerCase) {
            case "king" -> ChessPiece.PieceType.KING;
            case "queen" -> ChessPiece.PieceType.QUEEN;
            case "rook" -> ChessPiece.PieceType.ROOK;
            case "bishop" -> ChessPiece.PieceType.BISHOP;
            case "knight" -> ChessPiece.PieceType.KNIGHT;
            case "pawn" -> ChessPiece.PieceType.PAWN;
            default -> throw new ResponseException(400, "Error: Invalid Promotion Piece");
        };
    }
}
