
package tech.kood.marquee;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tech.kood.marquee.http.GenreHandler;
import tech.kood.marquee.http.HttpUtil;
import tech.kood.marquee.http.RouterHandler;
import tech.kood.marquee.http.ScreeningHandler;
import tech.kood.marquee.infrastructure.Database;
import tech.kood.marquee.repository.GenreRepository;
import tech.kood.marquee.repository.ScreeningRepository;
import tech.kood.marquee.service.GenreService;
import tech.kood.marquee.service.ScreeningService;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MarqueeApiIntegrationTest {

    @TempDir
    static Path tempDir;

    private static HttpServer server;
    private static HttpClient client;
    private static String baseUrl;

    @BeforeAll
    static void startServer() throws Exception {
        Path databaseFile = tempDir.resolve("integration-test.db");
        Database database = new Database(databaseFile.toString());

        database.initialize(Path.of("sql/schema.sql"));

        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    INSERT INTO films (film_id, title, year, description, created_at)
                    VALUES (1, 'Integration Test Film', 2025,
                            'Film used by integration tests',
                            '2025-01-01T10:00:00Z')
                    """);
        }

        GenreHandler genreHandler = new GenreHandler(
                new GenreService(new GenreRepository(database)));

        ScreeningHandler screeningHandler = new ScreeningHandler(
                new ScreeningService(new ScreeningRepository(database)));

        RouterHandler router = new RouterHandler(
                (exchange, id) -> HttpUtil.sendError(
                        exchange,
                        501,
                        "Film endpoints are not implemented yet",
                        List.of("Film functionality is pending")),

                (exchange, id) -> {
                    if (id == null) {
                        genreHandler.handleCollection(exchange);
                    } else {
                        genreHandler.handleItem(exchange, id);
                    }
                },

                (exchange, id) -> {
                    if (id == null) {
                        screeningHandler.handleCollection(exchange);
                    } else {
                        screeningHandler.handleItem(exchange, id);
                    }
                });

        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/", router);
        server.start();

        baseUrl = "http://localhost:" + server.getAddress().getPort();
        client = HttpClient.newHttpClient();
    }

    @AfterAll
    static void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    private HttpResponse<String> request(
            String method, String path, String body) throws Exception {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path));

        if (body != null) {
            builder.header("Content-Type", "application/json");
            builder.method(method, HttpRequest.BodyPublishers.ofString(body));
        } else {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        }

        return client.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void genreCrudWorks() throws Exception {
        HttpResponse<String> created = request(
                "POST", "/genres", """
                        {"name":"Thriller"}
                        """);

        assertEquals(201, created.statusCode());

        JsonObject genre = JsonParser.parseString(created.body()).getAsJsonObject();
        long id = genre.get("genre_id").getAsLong();

        assertEquals("Thriller", genre.get("name").getAsString());

        HttpResponse<String> listed = request("GET", "/genres", null);

        assertEquals(200, listed.statusCode());

        JsonArray genres = JsonParser.parseString(listed.body()).getAsJsonArray();
        assertTrue(genres.size() >= 1);

        HttpResponse<String> deleted = request(
                "DELETE", "/genres/" + id, null);

        assertEquals(204, deleted.statusCode());

        HttpResponse<String> missing = request(
                "DELETE", "/genres/" + id, null);

        assertEquals(404, missing.statusCode());
    }

    @Test
    void duplicateGenreReturnsConflict() throws Exception {
        assertEquals(201, request(
                "POST", "/genres", """
                        {"name":"Comedy"}
                        """).statusCode());

        HttpResponse<String> duplicate = request(
                "POST", "/genres", """
                        {"name":"comedy"}
                        """);

        assertEquals(409, duplicate.statusCode());
        assertTrue(duplicate.body().contains("already exists"));
    }

    @Test
    void invalidGenreInputReturnsBadRequest() throws Exception {
        HttpResponse<String> missingName = request(
                "POST", "/genres", "{}");

        assertEquals(400, missingName.statusCode());

        HttpResponse<String> wrongType = request(
                "POST", "/genres", """
                        {"name":123}
                        """);

        assertEquals(400, wrongType.statusCode());
    }

    @Test
    void unsupportedGenreMethodReturnsMethodNotAllowed() throws Exception {
        HttpResponse<String> response = request(
                "PUT", "/genres", """
                        {"name":"Drama"}
                        """);

        assertEquals(405, response.statusCode());
    }

    @Test
    void screeningCrudWorks() throws Exception {
        HttpResponse<String> created = request(
                "POST", "/screenings", """
                        {
                          "film_id":1,
                          "venue":"Main Hall",
                          "screening_time":"2025-12-01T19:30:00Z"
                        }
                        """);

        assertEquals(201, created.statusCode());

        JsonObject screening = JsonParser.parseString(created.body()).getAsJsonObject();
        long id = screening.get("screening_id").getAsLong();

        assertEquals(1, screening.get("film_id").getAsLong());
        assertEquals("Integration Test Film",
                screening.get("film_title").getAsString());

        HttpResponse<String> retrieved = request(
                "GET", "/screenings/" + id, null);

        assertEquals(200, retrieved.statusCode());
        assertEquals("Main Hall",
                JsonParser.parseString(retrieved.body())
                        .getAsJsonObject().get("venue").getAsString());

        HttpResponse<String> updated = request(
                "PUT", "/screenings/" + id, """
                        {
                          "film_id":1,
                          "venue":"Studio B",
                          "screening_time":"2025-12-02T20:00:00Z"
                        }
                        """);

        assertEquals(200, updated.statusCode());
        assertTrue(updated.body().contains("Studio B"));

        HttpResponse<String> deleted = request(
                "DELETE", "/screenings/" + id, null);

        assertEquals(204, deleted.statusCode());

        assertEquals(404, request(
                "GET", "/screenings/" + id, null).statusCode());
    }

    @Test
    void screeningListSupportsFilteringAndPagination() throws Exception {
        request("POST", "/screenings", """
                {
                  "film_id":1,
                  "venue":"Main Hall",
                  "screening_time":"2025-12-01T19:30:00Z"
                }
                """);

        request("POST", "/screenings", """
                {
                  "film_id":1,
                  "venue":"Studio B",
                  "screening_time":"2025-12-02T20:00:00Z"
                }
                """);

        HttpResponse<String> all = request(
                "GET", "/screenings?page=1&per_page=1", null);

        assertEquals(200, all.statusCode());

        JsonObject page = JsonParser.parseString(all.body()).getAsJsonObject();

        assertEquals(1, page.get("page").getAsInt());
        assertEquals(1, page.get("per_page").getAsInt());
        assertEquals(2, page.get("total").getAsInt());
        assertEquals(1, page.getAsJsonArray("screenings").size());

        HttpResponse<String> filtered = request(
                "GET", "/screenings?venue=Main", null);

        assertEquals(200, filtered.statusCode());

        JsonObject filteredResult =
                JsonParser.parseString(filtered.body()).getAsJsonObject();

        assertEquals(1, filteredResult.get("total").getAsInt());
    }

    @Test
    void invalidScreeningInputReturnsBadRequest() throws Exception {
        HttpResponse<String> missingFields = request(
                "POST", "/screenings", "{}");

        assertEquals(400, missingFields.statusCode());

        HttpResponse<String> invalidTimestamp = request(
                "POST", "/screenings", """
                        {
                          "film_id":1,
                          "venue":"Main Hall",
                          "screening_time":"not-a-date"
                        }
                        """);

        assertEquals(400, invalidTimestamp.statusCode());
    }

    @Test
    void screeningWithUnknownFilmReturnsNotFound() throws Exception {
        HttpResponse<String> response = request(
                "POST", "/screenings", """
                        {
                          "film_id":999,
                          "venue":"Main Hall",
                          "screening_time":"2025-12-01T19:30:00Z"
                        }
                        """);

        assertEquals(404, response.statusCode());
    }

    @Test
    void invalidPaginationReturnsBadRequest() throws Exception {
        assertEquals(400, request(
                "GET", "/screenings?page=0", null).statusCode());

        assertEquals(400, request(
                "GET", "/screenings?per_page=101", null).statusCode());
    }

    @Test
    void unknownRoutesAndInvalidIdsReturnAppropriateErrors() throws Exception {
        assertEquals(404, request(
                "GET", "/unknown", null).statusCode());

        assertEquals(400, request(
                "GET", "/genres/not-a-number", null).statusCode());
    }

    @Test
    void wrongScreeningMethodReturnsMethodNotAllowed() throws Exception {
        assertEquals(405, request(
                "PATCH", "/screenings", "{}").statusCode());
    }
}
