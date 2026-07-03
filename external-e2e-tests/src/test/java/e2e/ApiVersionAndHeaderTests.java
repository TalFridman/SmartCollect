package e2e;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static e2e.TestConstants.BASE_PATH;
import static e2e.TestConstants.BASE_URL;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * API-Version header enforcement, verified against the live server via a raw HttpClient
 * (not RestAssured) so the default "API-Version: 1.4" header configured in BaseTest cannot
 * silently double up with the header under test.
 *
 * Empirically verified server behavior (org.springframework.web.accept.DefaultApiVersionStrategy):
 *  - missing header:      request is NOT rejected for versioning — routes normally
 *  - "1.0" / "1.5":       400 Bad Request ("Invalid API version") — only exactly 1.4 is supported
 *  - "1.4":                routes normally
 */
public class ApiVersionAndHeaderTests {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private int loginStatus(String apiVersionHeaderValueOrNull) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + BASE_PATH + "/users/login/2026b.tal.fridman/nonexist@e2e.test?password=abc"))
                .GET()
                .timeout(Duration.ofSeconds(10));
        if (apiVersionHeaderValueOrNull != null) {
            builder.header("API-Version", apiVersionHeaderValueOrNull);
        }
        HttpResponse<String> response = CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        return response.statusCode();
    }

    @Test
    void testMissingApiVersionHeader_isNotRejectedForVersioning() throws Exception {
        int status = loginStatus(null);
        // reaches the actual login handler (401 for unknown user) rather than a version error
        assertThat(status).isEqualTo(401);
    }

    @Test
    void testApiVersionExactlySupported_1_4_routesNormally() throws Exception {
        int status = loginStatus("1.4");
        assertThat(status).isEqualTo(401);
    }

    @Test
    void testApiVersionTooOld_1_0_returns400() throws Exception {
        int status = loginStatus("1.0");
        assertThat(status).isEqualTo(400);
    }

    @Test
    void testApiVersionTooNew_1_5_returns400() throws Exception {
        int status = loginStatus("1.5");
        assertThat(status).isEqualTo(400);
    }

    @Test
    void testApiVersionMalformed_returns400() throws Exception {
        int status = loginStatus("not-a-version");
        assertThat(status).isEqualTo(400);
    }
}
