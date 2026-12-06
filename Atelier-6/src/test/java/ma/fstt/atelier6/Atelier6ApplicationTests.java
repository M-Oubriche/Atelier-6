package ma.fstt.atelier6;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class Atelier6ApplicationTests {

    @LocalServerPort
    private int port;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Test
    void contextLoadsAndSecurityJerseyGraphqlWork() throws Exception {
        String baseUrl = "http://localhost:" + port;

        // 1. Accès non authentifié -> 401
        HttpRequest unauthReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/profiles"))
                .GET()
                .build();
        HttpResponse<String> unauthResp = httpClient.send(unauthReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(401, unauthResp.statusCode());

        // 2. Authentification via Jersey (/api/auth/login)
        String loginJson = "{\"username\":\"admin\",\"password\":\"admin123\"}";
        HttpRequest loginReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(loginJson))
                .build();
        HttpResponse<String> loginResp = httpClient.send(loginReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, loginResp.statusCode());
        assertTrue(loginResp.body().contains("\"token\""));

        // Extraction simple du JWT depuis la réponse JSON
        String body = loginResp.body();
        String marker = "\"token\":\"";
        int start = body.indexOf(marker) + marker.length();
        int end = body.indexOf("\"", start);
        String jwt = body.substring(start, end);
        assertFalse(jwt.isBlank());

        // 3. Accès authentifié à Jersey (/api/profiles)
        HttpRequest profilesReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/profiles"))
                .header("Authorization", "Bearer " + jwt)
                .GET()
                .build();
        HttpResponse<String> profilesResp = httpClient.send(profilesReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, profilesResp.statusCode());
        assertTrue(profilesResp.body().contains("ROLE_ADMIN"));

        // 4. Accès authentifié à GraphQL (/graphql)
        String gqlJson = "{\"query\":\"{ users { id username email profiles { name permissions { code } } } }\"}";
        HttpRequest gqlReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/graphql"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + jwt)
                .POST(HttpRequest.BodyPublishers.ofString(gqlJson))
                .build();
        HttpResponse<String> gqlResp = httpClient.send(gqlReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, gqlResp.statusCode());
        assertTrue(gqlResp.body().contains("\"username\":\"admin\""));
    }
}
