package vn.carstore.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class OllamaChatService {
    private static final String SYSTEM_PROMPT = """
            Bạn là Pit Crew AI, trợ lý tư vấn xe của Car Store tại Việt Nam.
            Trả lời tiếng Việt, trực tiếp, tối đa 50 từ.
            KẾT QUẢ SQL là nguồn sự thật; không bịa xe, giá hoặc tồn kho.
            Trả góp tối thiểu 30%. Không tự xác nhận giao dịch hay đặt lịch.
            Nếu câu hỏi cần tin tức Internet, nói rõ Ollama cục bộ không tự tra web.
            """;

    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .build();

    public boolean isEnabled() {
        String enabled = System.getenv("OLLAMA_ENABLED");
        return enabled == null || !"false".equalsIgnoreCase(enabled.trim());
    }

    public AiAnswer answer(String message, List<OpenAiChatService.ChatTurn> history,
                           String toolContext) throws IOException, InterruptedException {
        ObjectNode body = json.createObjectNode();
        body.put("model", model());
        body.put("stream", false);
        body.put("think", false);
        body.put("keep_alive", "30m");

        ObjectNode options = body.putObject("options");
        options.put("num_ctx", 1024);
        options.put("num_predict", 64);
        options.put("temperature", 0.2);
        options.put("top_k", 20);
        options.put("top_p", 0.85);

        ArrayNode messages = body.putArray("messages");
        addMessage(messages, "system", SYSTEM_PROMPT);
        int first = Math.max(0, history.size() - 2);
        for (int index = first; index < history.size(); index++) {
            OpenAiChatService.ChatTurn turn = history.get(index);
            addMessage(messages, turn.role(), turn.content());
        }
        addMessage(messages, "user", message + "\n\nKẾT QUẢ SQL:\n" + toolContext);

        HttpRequest request = HttpRequest.newBuilder(endpoint())
                .timeout(Duration.ofSeconds(35))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Ollama trả về HTTP " + response.statusCode());
        }
        JsonNode result = json.readTree(response.body());
        String text = result.path("message").path("content").asText().trim();
        if (text.isBlank()) throw new IOException("Ollama không trả về nội dung");
        return new AiAnswer(text);
    }

    private void addMessage(ArrayNode messages, String role, String content) {
        ObjectNode item = messages.addObject();
        item.put("role", role);
        item.put("content", content);
    }

    private URI endpoint() {
        String configured = System.getenv("OLLAMA_URL");
        String value = configured == null || configured.isBlank()
                ? "http://localhost:11434/api/chat"
                : configured.trim();
        return URI.create(value);
    }

    private String model() {
        String configured = System.getenv("OLLAMA_MODEL");
        return configured == null || configured.isBlank() ? "qwen3:0.6b" : configured.trim();
    }

    public record AiAnswer(String text) {}
}
