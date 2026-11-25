package vn.carstore.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import vn.carstore.dao.VehicleCatalogDao;
import vn.carstore.model.StoreVehicle;
import vn.carstore.service.GeminiChatService;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@WebServlet("/chat")
public class ChatServlet extends HttpServlet {
    private static final Pattern MONEY = Pattern.compile(
            "(\\d+(?:[.,]\\d+)?)\\s*(ty|ti|trieu|tr)\\b");
    private static final Pattern MONTHS = Pattern.compile("(12|24|36|48|60)\\s*thang\\b");
    private static final Pattern PERCENT = Pattern.compile("(\\d{1,2})\\s*%");
    private static final String HISTORY_KEY = "pitCrewChatHistory";
    private static final String LAST_VEHICLES_KEY = "pitCrewLastVehicleIds";
    private final VehicleCatalogDao vehicleDao = new VehicleCatalogDao();
    private final GeminiChatService gemini = new GeminiChatService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");

        String original = request.getParameter("message");
        original = original == null ? "" : original.trim();
        if (original.length() > 300) original = original.substring(0, 300);
        String message = normalize(original == null ? "" : original);
        String fallbackMode = gemini.isConfigured()
                ? "gemini-connection-error"
                : "gemini-no-key";
        if (message.isBlank()) {
            write(response, "Bạn hãy nhập hãng xe, ngân sách hoặc nhu cầu để mình tư vấn nhé.",
                    List.of(), fallbackMode);
            return;
        }

        try {
            List<StoreVehicle> vehicles = recommend(request, message);
            PriceRange requestedRange = extractPriceRange(message);
            if (vehicles.isEmpty()
                    && (requestedRange.minimum() != null || requestedRange.maximum() != null)) {
                String rangeText;
                if (requestedRange.minimum() != null && requestedRange.maximum() != null) {
                    rangeText = "từ " + formatCompact(requestedRange.minimum())
                            + " đến " + formatCompact(requestedRange.maximum());
                } else if (requestedRange.minimum() != null) {
                    rangeText = "từ " + formatCompact(requestedRange.minimum()) + " trở lên";
                } else {
                    rangeText = "dưới " + formatCompact(requestedRange.maximum());
                }
                write(response, "Kho hiện chưa có xe " + rangeText
                                + ". Bạn thử thay đổi ngân sách, hãng xe hoặc tình trạng xe nhé.",
                        List.of(), "inventory");
                return;
            }
            if (gemini.isConfigured()) {
                try {
                    List<GeminiChatService.ChatTurn> history = history(request);
                    boolean webSearch = needsWebSearch(message);
                    GeminiChatService.AiAnswer answer = gemini.answer(
                            original, history, toolContext(message, vehicles), webSearch);
                    remember(request, original, answer.text());
                    write(response, answer.text(), showCars(message) ? vehicles : List.of(),
                            answer.webSearched() ? "gemini-web" : "gemini",
                            answer.sources());
                    return;
                } catch (Exception exception) {
                    fallbackMode = geminiFailureMode(exception);
                    getServletContext().log(
                            "Pit Crew Gemini chuyển sang chế độ dữ liệu nội bộ: "
                                    + fallbackMode, exception);
                }
            }

            if (contains(message, "xin chao", "hello", "chao ban", "alo")) {
                write(response,
                        "Xin chào! Mình là Pit Crew AI. Bạn có thể hỏi: “xe dưới 800 triệu”, “Toyota nào đang có?” hoặc “tư vấn mua trả góp”.",
                        List.of(), fallbackMode);
                return;
            }
            if (contains(message, "tra gop", "tra truoc", "lai suat")) {
                String finance = financeSummary(message, vehicles);
                write(response,
                        finance.isBlank()
                                ? "Car Store hỗ trợ trả góp với tiền trả trước tối thiểu 30% giá trị xe. Mức trả hàng tháng trên trang đặt xe là số minh họa; showroom sẽ xác nhận hồ sơ và lãi suất thực tế."
                                : finance,
                        vehicles, fallbackMode);
                return;
            }
            if (contains(message, "thanh toan", "chuyen khoan", "ma qr", "vietqr")) {
                write(response,
                        "Bạn có thể chọn tiền mặt, thẻ hoặc chuyển khoản VietQR. Với chuyển khoản, hãy kiểm tra đúng tên người nhận; showroom chỉ ghi nhận sau khi nhân viên xác nhận giao dịch.",
                        List.of(), fallbackMode);
                return;
            }
            if (contains(message, "lai thu", "dat lich")) {
                write(response,
                        "Bạn mở trang chi tiết chiếc xe yêu thích rồi bấm “Đặt lịch lái thử”, chọn ngày giờ mong muốn. Showroom sẽ liên hệ xác nhận trước buổi hẹn.",
                        vehicles, fallbackMode);
                return;
            }

            if (vehicles.isEmpty()) {
                write(response, contains(message, "khac", "tiep", "them")
                                ? "Mình đã hiển thị hết các xe phù hợp còn lại. Bạn thử đổi hãng, ngân sách hoặc tình trạng xe nhé."
                                : "Mình chưa tìm thấy xe khớp yêu cầu trong kho hiện tại. Bạn thử nới ngân sách hoặc hỏi theo hãng như Toyota, Ford, VinFast nhé.",
                        List.of(), fallbackMode);
                return;
            }

            PriceRange priceRange = extractPriceRange(message);
            String intro;
            if (priceRange.minimum() != null && priceRange.maximum() != null) {
                intro = "Các xe từ " + formatCompact(priceRange.minimum()) + " đến "
                        + formatCompact(priceRange.maximum()) + ":";
            } else if (priceRange.minimum() != null) {
                intro = "Các xe có giá từ " + formatCompact(priceRange.minimum()) + " trở lên:";
            } else if (priceRange.maximum() != null) {
                intro = "Trong ngân sách tối đa " + formatCompact(priceRange.maximum()) + ", mình đề xuất:";
            } else {
                intro = "Mình tìm thấy các lựa chọn phù hợp đang có sẵn trong showroom:";
            }
            write(response, intro, vehicles, fallbackMode);
        } catch (Exception exception) {
            throw new ServletException("Chatbot chưa thể đọc dữ liệu kho xe", exception);
        }
    }

    private List<StoreVehicle> recommend(HttpServletRequest request, String message) throws Exception {
        List<StoreVehicle> all = vehicleDao.search(
                "", "", "", null, null, null, null, "", "newest");
        PriceRange priceRange = extractPriceRange(message);
        boolean wantsUsed = contains(message, "xe cu", "da qua su dung", "second hand");
        boolean wantsNew = !wantsUsed && contains(message, "xe moi", "new");
        boolean wantsLimited = contains(message, "ca nhan", "limited", "doc", "hiem");
        boolean wantsDifferent = contains(message, "khac", "tiep", "them nua", "con nua");
        List<Integer> previousIds = lastVehicleIds(request);

        List<ScoredVehicle> scored = new ArrayList<>();
        for (StoreVehicle vehicle : all) {
            if (wantsDifferent && previousIds.contains(vehicle.getId())) continue;
            if (priceRange.minimum() != null
                    && vehicle.getPrice().compareTo(priceRange.minimum()) < 0) continue;
            if (priceRange.maximum() != null
                    && vehicle.getPrice().compareTo(priceRange.maximum()) > 0) continue;
            if (wantsUsed && !"USED".equals(vehicle.getConditionType())) continue;
            if (wantsNew && !"NEW".equals(vehicle.getConditionType())) continue;
            if (wantsLimited && !vehicle.isLimited()) continue;

            String name = normalize(vehicle.getBrandName() + " " + vehicle.getModelName());
            int score = 0;
            for (String token : message.split("\\s+")) {
                if (token.length() >= 2 && name.contains(token)) score += 4;
            }
            if (wantsLimited && vehicle.isLimited()) score += 3;
            if (wantsUsed && "USED".equals(vehicle.getConditionType())) score += 2;
            if (wantsNew && "NEW".equals(vehicle.getConditionType())) score += 2;
            scored.add(new ScoredVehicle(vehicle, score));
        }

        boolean hasNameMatch = scored.stream().anyMatch(item -> item.score > 0);
        Comparator<ScoredVehicle> comparator = Comparator
                .comparingInt((ScoredVehicle item) -> item.score).reversed()
                .thenComparing(item -> item.vehicle.getPrice());
        List<StoreVehicle> result = scored.stream()
                .filter(item -> !hasNameMatch || item.score > 0)
                .sorted(comparator)
                .limit(3)
                .map(item -> item.vehicle)
                .toList();
        List<Integer> seenIds = wantsDifferent ? new ArrayList<>(previousIds) : new ArrayList<>();
        seenIds.addAll(result.stream().map(StoreVehicle::getId).toList());
        request.getSession().setAttribute(LAST_VEHICLES_KEY, seenIds);
        return result;
    }

    @SuppressWarnings("unchecked")
    private List<Integer> lastVehicleIds(HttpServletRequest request) {
        Object value = request.getSession().getAttribute(LAST_VEHICLES_KEY);
        return value instanceof List<?> ? (List<Integer>) value : List.of();
    }

    private PriceRange extractPriceRange(String message) {
        Matcher matcher = MONEY.matcher(message);
        List<BigDecimal> amounts = new ArrayList<>();
        while (matcher.find()) amounts.add(moneyValue(matcher.group(1), matcher.group(2)));
        if (amounts.isEmpty()) return new PriceRange(null, null);

        if (amounts.size() >= 2 && contains(message, "tu", "khoang")
                && contains(message, "den", "toi")) {
            BigDecimal first = amounts.get(0);
            BigDecimal second = amounts.get(1);
            return first.compareTo(second) <= 0
                    ? new PriceRange(first, second)
                    : new PriceRange(second, first);
        }

        BigDecimal amount = amounts.get(0);
        if (contains(message, "khoang", "tam ", "xap xi", "gan ")) {
            BigDecimal tolerance = amount.multiply(new BigDecimal("0.20"));
            return new PriceRange(amount.subtract(tolerance), amount.add(tolerance));
        }
        if (contains(message, "tren", "tu ", "hon ", "toi thieu", "tro len")) {
            return new PriceRange(amount, null);
        }
        return new PriceRange(null, amount);
    }

    private BigDecimal moneyValue(String numericText, String unit) {
        BigDecimal amount = new BigDecimal(numericText.replace(',', '.'));
        return amount.multiply(unit.startsWith("t") && !unit.startsWith("tr")
                ? new BigDecimal("1000000000")
                : new BigDecimal("1000000"));
    }

    private String toolContext(String message, List<StoreVehicle> vehicles) {
        StringBuilder context = new StringBuilder();
        if (vehicles.isEmpty()) {
            context.append("Không tìm thấy xe phù hợp trong kho.");
        } else {
            context.append("Xe phù hợp đang có:\n");
            for (StoreVehicle car : vehicles) {
                context.append("- ID ").append(car.getId()).append(": ")
                        .append(car.getBrandName()).append(' ').append(car.getModelName())
                        .append("; giá ").append(formatPrice(car.getPrice()))
                        .append("; đời ").append(car.getModelYear())
                        .append("; ").append("USED".equals(car.getConditionType())
                                ? "đã qua sử dụng, " + (car.getMileageKm() == null ? 0 : car.getMileageKm()) + " km"
                                : "xe mới")
                        .append("; tồn kho ").append(car.getQuantity())
                        .append(car.isLimited() ? "; LIMITED từ người bán cá nhân" : "")
                        .append(".\n");
            }
        }
        String finance = financeSummary(message, vehicles);
        if (!finance.isBlank()) context.append("\nCông cụ tính trả góp: ").append(finance);
        if (contains(message, "so sanh")) {
            context.append("\nCông cụ so sánh: hãy so sánh các xe trong danh sách trên.");
        }
        if (contains(message, "lai thu", "dat lich")) {
            context.append("\nCông cụ lịch lái thử: khách phải mở trang chi tiết xe và tự xác nhận biểu mẫu.");
        }
        return context.toString();
    }

    private String financeSummary(String message, List<StoreVehicle> vehicles) {
        if (vehicles.isEmpty() || !contains(message, "tra gop", "tra truoc", "lai suat", "moi thang")) {
            return "";
        }
        StoreVehicle car = vehicles.get(0);
        int months = matchInt(MONTHS, message, 36);
        int percent = Math.max(30, matchInt(PERCENT, message, 30));
        BigDecimal downPayment = car.getPrice()
                .multiply(BigDecimal.valueOf(percent))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.CEILING);
        BigDecimal principal = car.getPrice().subtract(downPayment);
        double monthlyRate = 0.085 / 12;
        double factor = Math.pow(1 + monthlyRate, months);
        BigDecimal monthly = BigDecimal.valueOf(
                principal.doubleValue() * monthlyRate * factor / (factor - 1))
                .setScale(0, RoundingMode.HALF_UP);
        return car.getBrandName() + " " + car.getModelName()
                + ": trả trước " + percent + "% = " + formatPrice(downPayment)
                + ", kỳ hạn " + months + " tháng, dự kiến " + formatPrice(monthly)
                + "/tháng với lãi suất minh họa 8,5%/năm.";
    }

    private int matchInt(Pattern pattern, String value, int fallback) {
        Matcher matcher = pattern.matcher(value);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : fallback;
    }

    private boolean showCars(String message) {
        PriceRange range = extractPriceRange(message);
        return range.minimum() != null || range.maximum() != null || contains(message,
                "xe", "toyota", "ford", "vinfast", "honda", "nissan", "limited",
                "so sanh", "tra gop", "lai thu", "dat lich");
    }

    @SuppressWarnings("unchecked")
    private List<GeminiChatService.ChatTurn> history(HttpServletRequest request) {
        Object value = request.getSession().getAttribute(HISTORY_KEY);
        return value instanceof List<?>
                ? (List<GeminiChatService.ChatTurn>) value
                : new ArrayList<>();
    }

    private void remember(HttpServletRequest request, String user, String assistant) {
        List<GeminiChatService.ChatTurn> history = new ArrayList<>(history(request));
        history.add(new GeminiChatService.ChatTurn("user", user));
        history.add(new GeminiChatService.ChatTurn("assistant", assistant));
        if (history.size() > 10) history = new ArrayList<>(history.subList(history.size() - 10, history.size()));
        request.getSession().setAttribute(HISTORY_KEY, history);
    }

    private boolean needsWebSearch(String message) {
        return contains(message,
                "tin tuc", "moi nhat", "hom nay", "thi truong", "luat",
                "quy dinh", "thong so", "danh gia", "review", "so sanh voi",
                "gia thi truong", "ra mat");
    }

    private String geminiFailureMode(Exception exception) {
        String message = exception.getMessage() == null ? "" : exception.getMessage();
        if (message.contains("400") || message.contains("401")
                || message.contains("403")) return "gemini-auth-error";
        if (message.contains("429")) return "gemini-quota-error";
        if (message.contains("404")) return "gemini-model-error";
        return "gemini-connection-error";
    }

    private void write(HttpServletResponse response, String reply, List<StoreVehicle> vehicles,
                       String mode)
            throws IOException {
        write(response, reply, vehicles, mode, List.of());
    }

    private void write(HttpServletResponse response, String reply, List<StoreVehicle> vehicles,
                       String mode, List<GeminiChatService.Source> sources)
            throws IOException {
        StringBuilder json = new StringBuilder("{\"reply\":\"")
                .append(json(reply)).append("\",\"intelligent\":")
                .append("gemini".equals(mode) || "gemini-web".equals(mode))
                .append(",\"mode\":\"").append(json(mode)).append("\"")
                .append(",\"cars\":[");
        for (int index = 0; index < vehicles.size(); index++) {
            StoreVehicle car = vehicles.get(index);
            if (index > 0) json.append(',');
            json.append("{\"id\":").append(car.getId())
                    .append(",\"name\":\"").append(json(car.getBrandName() + " " + car.getModelName()))
                    .append("\",\"price\":\"").append(json(formatPrice(car.getPrice())))
                    .append("\",\"meta\":\"").append(json(
                            "Đời " + car.getModelYear() + " · "
                                    + ("USED".equals(car.getConditionType()) ? "Xe đã qua sử dụng" : "Xe mới")
                                    + (car.isLimited() ? " · LIMITED" : "")))
                    .append("\"}");
        }
        json.append("],\"sources\":[");
        for (int index = 0; index < sources.size(); index++) {
            GeminiChatService.Source source = sources.get(index);
            if (index > 0) json.append(',');
            json.append("{\"title\":\"").append(json(source.title()))
                    .append("\",\"url\":\"").append(json(source.url())).append("\"}");
        }
        json.append("]}");
        response.getWriter().write(json.toString());
    }

    private String formatPrice(BigDecimal price) {
        return String.format(Locale.forLanguageTag("vi-VN"), "%,.0f ₫", price);
    }

    private String formatCompact(BigDecimal price) {
        if (price.compareTo(new BigDecimal("1000000000")) >= 0) {
            return price.divide(new BigDecimal("1000000000")).stripTrailingZeros().toPlainString() + " tỷ";
        }
        return price.divide(new BigDecimal("1000000")).stripTrailingZeros().toPlainString() + " triệu";
    }

    private String normalize(String value) {
        String plain = Normalizer.normalize(value.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return plain.replace('đ', 'd').replaceAll("[^a-z0-9.,\\s]", " ").replaceAll("\\s+", " ").trim();
    }

    private boolean contains(String text, String... needles) {
        for (String needle : needles) if (text.contains(needle)) return true;
        return false;
    }

    private String json(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }

    private record ScoredVehicle(StoreVehicle vehicle, int score) {}
    private record PriceRange(BigDecimal minimum, BigDecimal maximum) {}
}
