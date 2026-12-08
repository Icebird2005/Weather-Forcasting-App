package data_access;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import use_case.RemoteServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpJsonClientTest {

    private HttpServer server;

    private String serve(int status, String body) throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            final byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/";
    }

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void testGoodAnswerReturnsTheBody() throws Exception {
        assertEquals("{\"ok\":true}", new HttpJsonClient().get(serve(200, "{\"ok\":true}")));
    }

    @Test
    void testErrorStatusIsReported() throws Exception {
        final RemoteServiceException problem = assertThrows(RemoteServiceException.class,
                () -> new HttpJsonClient().get(serve(429, "slow down")));
        assertTrue(problem.getMessage().contains("429"));
    }

    @Test
    void testServerThatCannotBeReachedIsReported() {
        assertThrows(RemoteServiceException.class,
                () -> new HttpJsonClient().get("http://127.0.0.1:1/"));
    }

    @Test
    void testAConnectionThatDropsOnceIsTriedAgain() throws Exception {
        final AtomicInteger requests = new AtomicInteger();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            if (requests.incrementAndGet() == 1) {
                exchange.close();
                return;
            }
            final byte[] bytes = "{\"ok\":true}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
        final String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/";

        assertEquals("{\"ok\":true}", new HttpJsonClient().get(url));
        assertEquals(2, requests.get());
    }

    @Test
    void testABadStatusIsNotTriedAgain() throws Exception {
        final AtomicInteger requests = new AtomicInteger();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            requests.incrementAndGet();
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
        });
        server.start();
        final String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/";

        assertThrows(RemoteServiceException.class, () -> new HttpJsonClient().get(url));
        assertEquals(1, requests.get());
    }
}
