package vn.carstore.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import vn.carstore.config.GeminiConfig;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class GeminiChatService {
    private static final URI MODELS_API = URI.create(
            "https://generativelanguage.googleapis.com/v1beta/models?pageSize=100");
    private static final List<String> MODEL_PREFERENCE = List.of(
            "gemini-3.5-flash-lite",
            "gemini-3.5-flash",
            "gemini-3.6-flash",
            "gemini-3.1-flash-lite",
            "gemini-3-flash",
            "gemini-2.5-flash",
            "gemini-2.5-flash-lite",
            "gemini-2.0-flash");
    private static final String SYSTEM_PROMPT = """
            Bạn là Pit Crew AI, trợ lý tư vấn của Car Store tại Việt Nam.
            Luôn trả lời bằng tiếng Việt, thân thiện, rõ ràng và không quá 140 từ.
            KẾT QUẢ SQL do Java truy vấn trực tiếp từ SQL Server là nguồn sự thật về xe,
            giá bán, đời xe, số kilomet và tồn kho.
            Không được bịa xe, giá, số lượng, tài khoản ngân hàng, trạng thái thanh toán,
            trạng thái đơn hàng hoặc chính sách showroom.
            Trả góp yêu cầu trả trước tối thiểu 30%; số tiền mỗi tháng chỉ là minh họa
            với lãi suất 8,5%/năm.
            Không tự xác nhận thanh toán, tạo đơn hoặc đặt lịch. Hãy hướng dẫn khách
            mở trang xe và tự xác nhận biểu mẫu.
            Khi so sánh xe, nêu 2-3 điểm khác biệt thiết thực rồi đề xuất theo nhu cầu.
            Nếu có kết quả Google Search, chỉ dùng cho tin tức hoặc kiến thức bên ngoài;
            không dùng để thay thế dữ liệu SQL của showroom.
            """;

    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();
    private volatile String resolvedModel;

    public boolean isConfigured() {
        return GeminiConfig.configured();
    }

    public AiAnswer answer(String message, List<ChatTurn> history,
                           String toolContext, boolean useGoogleSearch)
            throws IOException, InterruptedException {
        if (!isConfigured()) {
            throw new IllegalStateException("GEMINI_API_KEY chưa được cấu hình");
        }

        ObjectNode body = json.createObjectNode();
        body.putObject("system_instruction").putArray("parts")
                .addObject().put("text", SYSTEM_PROMPT);
        ArrayNode contents = body.putArray("contents");
        int first = Math.max(0, history.size() - 6);
        for (int index = first; index < history.size(); index++) {
            ChatTurn turn = history.get(index);
            addContent(contents, "assistant".equals(turn.role()) ? "model" : "user",
                    turn.content());
        }
        addContent(contents, "user",
                message + "\n\nKẾT QUẢ SQL:\n" + toolContext);

        ObjectNode generation = body.putObject("generationConfig");
        generation.put("temperature", 0.25);
        generation.put("maxOutputTokens", 320);

        if (useGoogleSearch) {
            body.putArray("tools").addObject().putObject("google_search");
        }

        HttpResponse<String> response = null;
        String configuredModel = GeminiConfig.model();
        List<String> candidates = new ArrayList<>();
        String cachedModel = resolvedModel;
        if (cachedModel != null && !cachedModel.isBlank()) {
            candidates.add(cachedModel);
        }
        if (!"auto".equalsIgnoreCase(configuredModel)
                && !candidates.contains(configuredModel)) {
            candidates.add(configuredModel);
        }
        if (candidates.isEmpty()) {
            candidates.addAll(discoverModels());
        }

        for (String candidate : candidates) {
            response = send(body, candidate, useGoogleSearch);
            if (response.statusCode() != 404) {
                if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    resolvedModel = candidate;
                }
                break;
            }
        }

        if (response == null || response.statusCode() == 404) {
            for (String candidate : discoverModels()) {
                if (candidates.contains(candidate)) continue;
                response = send(body, candidate, useGoogleSearch);
                if (response.statusCode() != 404) {
                    if (response.statusCode() >= 200 && response.statusCode() < 300) {
                        resolvedModel = candidate;
                    }
                    break;
                }
            }
        }
        if (response == null) throw new IOException("Không tìm thấy model Gemini khả dụng");
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Gemini API trả về HTTP " + response.statusCode());
        }

        JsonNode result = json.readTree(response.body());
        String text = outputText(result);
        if (text.isBlank()) {
            String reason = result.path("promptFeedback").path("blockReason").asText();
            throw new IOException(reason.isBlank()
                    ? "Gemini không trả về nội dung"
                    : "Gemini đã chặn câu hỏi: " + reason);
        }
        return new AiAnswer(text, sources(result), useGoogleSearch);
    }

    private HttpResponse<String> send(ObjectNode body, String model,
                                      boolean useGoogleSearch)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(endpoint(model))
                .timeout(Duration.ofSeconds(useGoogleSearch ? 35 : 22))
                .header("x-goog-api-key", GeminiConfig.apiKey())
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)))
                .build();
        return http.send(
                request, HttpResponse.BodyHandlers.ofString());
    }

    private void addContent(ArrayNode contents, String role, String text) {
        ObjectNode content = contents.addObject();
        content.put("role", role);
        content.putArray("parts").addObject().put("text", text);
    }

    private String outputText(JsonNode result) {
        StringBuilder text = new StringBuilder();
        JsonNode parts = result.path("candidates").path(0).path("content").path("parts");
        for (JsonNode part : parts) {
            String value = part.path("text").asText();
            if (!value.isBlank()) {
                if (!text.isEmpty()) text.append('\n');
                text.append(value);
            }
        }
        return text.toString().trim();
    }

    private List<Source> sources(JsonNode result) {
        List<Source> sources = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        JsonNode chunks = result.path("candidates").path(0)
                .path("groundingMetadata").path("groundingChunks");
        for (JsonNode chunk : chunks) {
            JsonNode web = chunk.path("web");
            String url = web.path("uri").asText();
            if ((url.startsWith("https://") || url.startsWith("http://"))
                    && seen.add(url)) {
                String title = web.path("title").asText("Nguồn Google");
                sources.add(new Source(title.isBlank() ? "Nguồn Google" : title, url));
            }
            if (sources.size() >= 5) break;
        }
        return sources;
    }

    private List<String> discoverModels() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(MODELS_API)
                .timeout(Duration.ofSeconds(18))
                .header("x-goog-api-key", GeminiConfig.apiKey())
                .GET()
                .build();
        HttpResponse<String> response = http.send(
                request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Gemini Models API trả về HTTP "
                    + response.statusCode());
        }

        List<String> available = new ArrayList<>();
        for (JsonNode item : json.readTree(response.body()).path("models")) {
            boolean canGenerate = false;
            for (JsonNode method : item.path("supportedGenerationMethods")) {
                if ("generateContent".equals(method.asText())) {
                    canGenerate = true;
                    break;
                }
            }
            String name = item.path("name").asText().replaceFirst("^models/", "");
            String lower = name.toLowerCase();
            if (canGenerate && lower.contains("flash")
                    && !lower.contains("image")
                    && !lower.contains("live")
                    && !lower.contains("tts")) {
                available.add(name);
            }
        }
        List<String> ordered = new ArrayList<>();
        for (String preferred : MODEL_PREFERENCE) {
            if (available.contains(preferred)) ordered.add(preferred);
        }
        for (String name : available) {
            if (!name.toLowerCase().contains("preview") && !ordered.contains(name)) {
                ordered.add(name);
            }
        }
        for (String name : available) {
            if (!ordered.contains(name)) ordered.add(name);
        }
        if (ordered.isEmpty()) {
            throw new IOException(
                    "API key này không có model Gemini Flash hỗ trợ generateContent");
        }
        return ordered;
    }

    private URI endpoint(String model) {
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException(
                    "API key này không có model Gemini Flash hỗ trợ generateContent");
        }
        if (!model.matches("[A-Za-z0-9._-]+")) {
            throw new IllegalArgumentException("Tên model Gemini không hợp lệ");
        }
        return URI.create("https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent");
    }

    public record ChatTurn(String role, String content) {
    }

    public record Source(String title, String url) {
    }

    public record AiAnswer(String text, List<Source> sources, boolean webSearched) {
    }
}
