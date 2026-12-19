package start;

import rest.client.GameClient;

public class StartRestClient {
    public static void main(String[] args) {
        GameClient client = new GameClient();
        client.testGetEndpoint();
    }
}