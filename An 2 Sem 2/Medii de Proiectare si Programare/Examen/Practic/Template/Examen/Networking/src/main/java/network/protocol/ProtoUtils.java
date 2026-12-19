package network.protocol;

import domain.User;
import domain.Game; // Create a quick dummy Game class in your Model module!
import generated.ProtoFile;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class ProtoUtils {

    // --- Entity Translators ---

    public static ProtoFile.ProtoUser toProtoUser(User user) {
        if (user == null) return null;
        return ProtoFile.ProtoUser.newBuilder()
                .setId(user.getId())
                .setUsername(user.getUsername())
                .build();
    }

    public static User toModelUser(ProtoFile.ProtoUser protoUser) {
        return new User(protoUser.getId(), protoUser.getUsername());
    }

    public static ProtoFile.ProtoGame toProtoGame(Game game) {
        if (game == null) return null;
        return ProtoFile.ProtoGame.newBuilder()
                .setId(game.getId())
                // .setStatus(game.getStatus()) Add your game fields here mid-exam!
                .build();
    }

    public static Game toModelGame(ProtoFile.ProtoGame protoGame) {
        Game game = new Game();
        game.setId(protoGame.getId());
        // game.setStatus(protoGame.getStatus()); Add your game fields here mid-exam!
        return game;
    }

    // --- Requests ---

    public static ProtoFile.Request createLoginRequest(User user) {
        return ProtoFile.Request.newBuilder()
                .setType(ProtoFile.Request.Type.Login)
                .setUser(toProtoUser(user))
                .build();
    }

    public static ProtoFile.Request createLogoutRequest(String username) {
        return ProtoFile.Request.newBuilder()
                .setType(ProtoFile.Request.Type.Logout)
                .setUsername(username)
                .build();
    }

    public static ProtoFile.Request createGetGamesRequest() {
        return ProtoFile.Request.newBuilder()
                .setType(ProtoFile.Request.Type.GetGames)
                .build();
    }

    // --- Responses ---

    public static ProtoFile.Response createOkResponse() {
        return ProtoFile.Response.newBuilder()
                .setType(ProtoFile.Response.Type.Ok)
                .build();
    }

    public static ProtoFile.Response createErrorResponse(String message) {
        return ProtoFile.Response.newBuilder()
                .setType(ProtoFile.Response.Type.Error)
                .setErrorMessage(message)
                .build();
    }

    public static ProtoFile.Response createLoginResponse(User user) {
        return ProtoFile.Response.newBuilder()
                .setType(ProtoFile.Response.Type.Login)
                .setUser(toProtoUser(user))
                .build();
    }

    public static ProtoFile.Response createGetGamesResponse(Iterable<Game> games) {
        List<ProtoFile.ProtoGame> protoGames = StreamSupport.stream(games.spliterator(), false)
                .map(ProtoUtils::toProtoGame)
                .collect(Collectors.toList());

        return ProtoFile.Response.newBuilder()
                .setType(ProtoFile.Response.Type.GetGames)
                .addAllGames(protoGames)
                .build();
    }

    public static ProtoFile.Response createUpdateResponse(Game updatedGame) {
        return ProtoFile.Response.newBuilder()
                .setType(ProtoFile.Response.Type.UpdateGame)
                .setUpdatedGame(toProtoGame(updatedGame))
                .build();
    }
}