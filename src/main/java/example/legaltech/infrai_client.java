package example.legaltech;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public final class infrai_client {
    private static final String base_url = "https://api.infrai.cc/v1";
    private static final String canonical_call = "infrai.account.autorecharge.configure";
    private final String key;
    private final HttpClient http;

    public infrai_client(String key) {
        this.key = key;
        this.http = HttpClient.newHttpClient();
    }

    public String configureAutorecharge(double triggerBalance, double rechargeAmount)
            throws IOException, InterruptedException {
        String body = "{\"trigger_balance\":%s,\"recharge_amount\":%s}"
                .formatted(triggerBalance, rechargeAmount);
        return request("PUT", "/v1/account/autorecharge/configure", body);
    }

    public String sendEmail(String to, String subject, String message)
            throws IOException, InterruptedException {
        String body = "{\"to\":\"%s\",\"subject\":\"%s\",\"body\":\"%s\"}"
                .formatted(json(to), json(subject), json(message));
        return request("POST", "/v1/email/send", body);
    }

    private String request(String method, String path, String body)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base_url + path.substring(3)))
                .header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        String envelope = response.body();
        if (!envelope.contains("\"ok\":true")) {
            throw new IOException("Infrai request rejected: " + envelope);
        }
        return envelope;
    }

    private static String json(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
