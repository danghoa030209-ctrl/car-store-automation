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
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class OpenAiChatService {
    private static final URI RESPONSES_API = URI.create("https://api.openai.com/v1/responses");
    private static final String INSTRUCTIONS = """
            Bạn là Pit Crew AI, trợ lý tư vấn của Car Store tại Việt Nam.
            Trả lời bằng tiếng Việt, thân thiện, rõ ràng, tối đa 140 từ.
            Dữ liệu trong mục KẾT QUẢ CÔNG CỤ do Java truy vấn trực tiếp từ SQL Server và là nguồn sự thật.
            Chỉ nói xe đang có, giá, tồn kho, đời xe và số km khi dữ liệu công cụ cung cấp.
            Không tự bịa xe, giá, tài khoản ngân hàng, trạng thái thanh toán hay chính sách.
            Trả góp: trả trước tối thiểu 30%; con số hàng tháng chỉ là minh họa với lãi suất 8,5%/năm.
            Không được tự xác nhận thanh toán, tạo đơn hay đặt lịch. Hãy yêu cầu khách mở trang xe và xác nhận biểu mẫu.
            Khi so sánh, nêu 2-3 điểm khác biệt thiết thực và đưa ra lựa chọn theo nhu cầu.
            Bạn có công cụ tìm kiếm web. Hãy tự dùng nó khi câu hỏi cần thông tin mới, thông tin bên ngoài showroom,
            thông số xe chưa có trong dữ liệu SQL, luật, tin tức hoặc nguồn kiểm chứng.
            Không dùng web để thay thế giá bán, số lượng tồn kho hay trạng thái đơn hàng trong KẾT QUẢ CÔNG CỤ.
            """;

    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(12))
            .build();

    public boolean isConfigured() {
        String key = System.getenv("OPENAI_API_KEY");
        return key != null && !key.isBlank();
    }

    public AiAnswer answer(String message, List<ChatTurn> history,
                           String toolContext, String safetyIdentifier)
            throws IOException, InterruptedException {
        String apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("OPENAI_API_KEY chưa được cấu hình");
        }

        ObjectNode body = json.createObjectNode();
        body.put("model", model());
        body.put("instructions", INSTRUCTIONS);
        body.put("store", false);
        body.put("safety_identifier", safetyIdentifier);
        body.putObject("reasoning").put("effort", "low");
        body.putArray("tools").addObject().put("type", "web_search");

        ArrayNode input = body.putArray("input");
        for (ChatTurn turn : history) {
            ObjectNode item = input.addObject();
            item.put("role", turn.role());
            item.put("content", turn.content());
        }
        ObjectNode current = input.addObject();
        current.put("role", "user");
        current.put("content", message + "\n\nKẾT QUẢ CÔNG CỤ:\n" + toolContext);

        HttpRequest request = HttpRequest.newBuilder(RESPONSES_API)
                .timeout(Duration.ofSeconds(35))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("OpenAI API trả về HTTP " + response.statusCode());
        }
        JsonNode responseJson = json.readTree(response.body());
        String text = outputText(responseJson);
        if (text.isBlank()) throw new IOException("OpenAI API không trả về nội dung");
        return new AiAnswer(text, sources(responseJson), usedWebSearch(responseJson));
    }

    private String outputText(JsonNode response) {
        StringBuilder text = new StringBuilder();
        for (JsonNode output : response.path("output")) {
            if (!"message".equals(output.path("type").asText())) continue;
            for (JsonNode content : output.path("content")) {
                if ("output_text".equals(content.path("type").asText())) {
                    if (!text.isEmpty()) text.append('\n');
                    text.append(content.path("text").asText());
                }
            }
        }
        return text.toString().trim();
    }

    private List<Source> sources(JsonNode response) {
        List<Source> sources = new ArrayList<>();
        Set<String> seenUrls = new LinkedHashSet<>();
        for (JsonNode output : response.path("output")) {
            if (!"message".equals(output.path("type").asText())) continue;
            for (JsonNode content : output.path("content")) {
                for (JsonNode annotation : content.path("annotations")) {
                    if (!"url_citation".equals(annotation.path("type").asText())) continue;
                    String url = annotation.path("url").asText();
                    if ((url.startsWith("https://") || url.startsWith("http://"))
                            && seenUrls.add(url)) {
                        String title = annotation.path("title").asText("Nguồn tham khảo");
                        sources.add(new Source(title.isBlank() ? "Nguồn tham khảo" : title, url));
                    }
                    if (sources.size() >= 5) return sources;
                }
            }
        }
        return sources;
    }

    private boolean usedWebSearch(JsonNode response) {
        for (JsonNode output : response.path("output")) {
            if ("web_search_call".equals(output.path("type").asText())) return true;
        }
        return false;
    }

    private String model() {
        String configured = System.getenv("OPENAI_MODEL");
        return configured == null || configured.isBlank() ? "gpt-5.6-terra" : configured.trim();
    }

    public record ChatTurn(String role, String content) {}
    public record Source(String title, String url) {}
    public record AiAnswer(String text, List<Source> sources, boolean webSearched) {}
}
