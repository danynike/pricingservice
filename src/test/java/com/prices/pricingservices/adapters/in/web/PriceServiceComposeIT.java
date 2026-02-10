package com.prices.pricingservices.adapters.in.web;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PriceServiceComposeIT {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final String COMPOSE_FILE = "docker-compose.it.yml";
    private static final String BASE_URL = "http://localhost:18080";

    @BeforeAll
    static void up() throws Exception {
        Assumptions.assumeTrue(Boolean.getBoolean("docker.it"), "Skipping Docker IT. Enable with -Ddocker.it=true");

        run(compose("up", "-d", "--build"));

        Awaitility.await().atMost(90, SECONDS).pollInterval(Duration.ofMillis(700)).ignoreExceptions().untilAsserted(() -> {
            var resp = rawGet("/api/prices/apply?applicationDate=2020-06-14T10:00:00&productId=35455&brandId=1");
            assertThat(resp.statusCode()).isEqualTo(200);
        });
    }

    @AfterAll
    static void down() throws Exception {
        if (!Boolean.getBoolean("docker.it")) return;

        safeRun(compose("logs", "--no-color"));

        run(compose("down", "--remove-orphans", "--volumes"));
    }

    @Test
    @Order(1)
    void test1_2020_06_14_10_00() throws Exception {
        JsonNode json = getJson("/api/prices/apply?applicationDate=2020-06-14T10:00:00&productId=35455&brandId=1");
        assertThat(json.get("priceList").asLong()).isEqualTo(1L);
        assertThat(json.get("finalPrice").decimalValue().toString()).isEqualTo("35.50");
    }

    @Test
    @Order(2)
    void test2_2020_06_14_16_00() throws Exception {
        JsonNode json = getJson("/api/prices/apply?applicationDate=2020-06-14T16:00:00&productId=35455&brandId=1");
        assertThat(json.get("priceList").asLong()).isEqualTo(2L);
        assertThat(json.get("finalPrice").decimalValue().toString()).isEqualTo("25.45");
    }

    @Test
    @Order(3)
    void test3_2020_06_14_21_00() throws Exception {
        JsonNode json = getJson("/api/prices/apply?applicationDate=2020-06-14T21:00:00&productId=35455&brandId=1");
        assertThat(json.get("priceList").asLong()).isEqualTo(1L);
        assertThat(json.get("finalPrice").decimalValue().toString()).isEqualTo("35.50");
    }

    @Test
    @Order(4)
    void test4_2020_06_15_10_00() throws Exception {
        JsonNode json = getJson("/api/prices/apply?applicationDate=2020-06-15T10:00:00&productId=35455&brandId=1");
        assertThat(json.get("priceList").asLong()).isEqualTo(3L);
        assertThat(json.get("finalPrice").decimalValue().toString()).isEqualTo("30.50");
    }

    @Test
    @Order(5)
    void test5_2020_06_16_21_00() throws Exception {
        JsonNode json = getJson("/api/prices/apply?applicationDate=2020-06-16T21:00:00&productId=35455&brandId=1");
        assertThat(json.get("priceList").asLong()).isEqualTo(4L);
        assertThat(json.get("finalPrice").decimalValue().toString()).isEqualTo("38.95");
    }

    @Test
    @Order(6)
    void shouldReturn404WhenNoPriceFound() throws Exception {
        var resp = rawGet("/api/prices/apply?applicationDate=2019-01-01T00:00:00&productId=35455&brandId=1");
        assertThat(resp.statusCode()).isEqualTo(404);
        JsonNode json = MAPPER.readTree(resp.body());
        assertThat(json.get("title").asText()).isEqualTo("PRICE_NOT_FOUND");
    }

    @Test
    @Order(7)
    void shouldReturn400WhenInvalidDateFormat() throws Exception {
        var resp = rawGet("/api/prices/apply?applicationDate=2020-06-14-10.00.00&productId=35455&brandId=1");
        assertThat(resp.statusCode()).isEqualTo(400);
        JsonNode json = MAPPER.readTree(resp.body());
        assertThat(json.get("title").asText()).isEqualTo("BAD_REQUEST");
    }

    private static JsonNode getJson(String path) throws Exception {
        var resp = rawGet(path);
        assertThat(resp.statusCode()).isEqualTo(200);
        return MAPPER.readTree(resp.body());
    }

    private static HttpResponse<String> rawGet(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE_URL + path)).timeout(Duration.ofSeconds(10)).GET().build();
        return HTTP.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private static String[] compose(String... args) {
        String[] base = new String[] {"docker", "compose", "-f", COMPOSE_FILE };
        String[] cmd = new String[base.length + args.length];
        System.arraycopy(base, 0, cmd, 0, base.length);
        System.arraycopy(args, 0, cmd, base.length, args.length);
        return cmd;
    }

    private static void safeRun(String[] cmd) {
        try {
            run(cmd);
        } catch (Exception ignore) {
        }
    }

    private static void run(String[] cmd) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process p = pb.start();

        StringBuilder out = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) {
                out.append(line).append(System.lineSeparator());
                System.out.println("[IT] " + line);
            }
        }

        int code = p.waitFor();
        if (code != 0) {
            throw new IllegalStateException("Command failed (" + code + "): " + String.join(" ", cmd) + System.lineSeparator() + "---- docker output ----"
                    + System.lineSeparator() + out);
        }
    }
}
