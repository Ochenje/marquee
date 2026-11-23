package tech.kood.marquee.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import tech.kood.marquee.service.ApiException;

import java.io.IOException;
import java.util.List;

public final class RouterHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            HttpUtil.sendError(exchange, 404, "Route not found", List.of());
        } catch (ApiException e) {
            HttpUtil.sendError(exchange, e.statusCode(), e.getMessage(), e.details());
        } catch (Exception e) {
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "Internal server error", List.of());
        }
    }
}
