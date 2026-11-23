
package tech.kood.marquee.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import tech.kood.marquee.service.ApiException;

import java.io.IOException;
import java.util.List;

public final class RouterHandler implements HttpHandler {

    @FunctionalInterface
    public interface ResourceHandler {
        void handle(HttpExchange exchange, Long id) throws Exception;
    }

    private final ResourceHandler filmHandler;
    private final ResourceHandler genreHandler;
    private final ResourceHandler screeningHandler;

    public RouterHandler(
            ResourceHandler filmHandler,
            ResourceHandler genreHandler,
            ResourceHandler screeningHandler) {
        this.filmHandler = filmHandler;
        this.genreHandler = genreHandler;
        this.screeningHandler = screeningHandler;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String[] parts = path.split("/", -1);

            if (parts.length < 2 || parts.length > 3
                    || !parts[0].isEmpty()
                    || parts[1].isBlank()
                    || (parts.length == 3 && parts[2].isBlank())) {
                throw ApiException.notFound("Route not found");
            }

            Long id = null;

            if (parts.length == 3) {
                try {
                    id = Long.parseLong(parts[2]);

                    if (id <= 0) {
                        throw new NumberFormatException();
                    }
                } catch (NumberFormatException e) {
                    throw ApiException.badRequest(
                            "Invalid resource ID",
                            List.of("ID must be a positive integer"));
                }
            }

            ResourceHandler handler = switch (parts[1]) {
                case "films" -> filmHandler;
                case "genres" -> genreHandler;
                case "screenings" -> screeningHandler;
                default -> throw ApiException.notFound("Route not found");
            };

            if (handler == null) {
                throw new IllegalStateException(
                        "Resource handler is not configured");
            }

            handler.handle(exchange, id);

        } catch (ApiException e) {
            HttpUtil.sendError(
                    exchange,
                    e.statusCode(),
                    e.getMessage(),
                    e.details());

        } catch (Exception e) {
            e.printStackTrace();

            HttpUtil.sendError(
                    exchange,
                    500,
                    "Internal server error",
                    List.of());
        }
    }
}
