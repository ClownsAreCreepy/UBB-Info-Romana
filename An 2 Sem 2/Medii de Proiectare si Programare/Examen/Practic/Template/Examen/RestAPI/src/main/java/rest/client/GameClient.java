package rest.client;

import domain.Game;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.util.concurrent.Callable;

public class GameClient {
    RestClient restClient = RestClient.builder().
            requestInterceptor(new CustomRestClientInterceptor()).
            build();

    public static final String URL = "http://localhost:8080/games";

    private <T> T execute(Callable<T> callable){
        try {
            return callable.call();
        } catch (ResourceAccessException | HttpClientErrorException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Game[] getAll() {
        return execute(() -> restClient.get().uri(URL).retrieve().body(Game[].class));
    }

    public void testGetEndpoint() {
        System.out.println("STARTING REST TESTS!");
        System.out.println("GETTING ALL GAMES:");

        try {
            Game[] games = getAll();
            for (Game game : games) {
                System.out.println("Found Game ID: " + game.getId());
            }
        } catch (Exception e) {
            System.err.println("REST Test Failed: " + e.getMessage());
        }

        System.out.println("FINISHED REST TESTS!");
    }

    public class CustomRestClientInterceptor implements ClientHttpRequestInterceptor {
        @Override
        public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
            System.out.println("📡 Sending a " + request.getMethod() + " request to " + request.getURI());
            ClientHttpResponse response = null;
            try {
                response = execution.execute(request, body);
                System.out.println("Got response code " + response.getStatusCode());
            } catch (IOException ex) {
                System.err.println("Execution Error " + ex);
            }
            return response;
        }
    }
}