package vn.carstore.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Set;
import java.util.UUID;

@WebServlet("/buyback-images/*")
public class CarPurchaseImageServlet extends HttpServlet {
    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_TYPES =
            Set.of("image/jpeg", "image/png", "image/webp");

    static Path imageDirectory() {
        return Path.of(System.getProperty("user.home"),
                "CarBusinessData", "buyback-images");
    }

    static String saveImage(Part imageFile) throws IOException {
        if (imageFile == null || imageFile.getSize() == 0) return null;
        if (imageFile.getSize() > MAX_IMAGE_SIZE) {
            throw new IllegalArgumentException("Ảnh xe không được lớn hơn 5 MB.");
        }
        String contentType = imageFile.getContentType() == null
                ? "" : imageFile.getContentType().toLowerCase();
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException(
                    "Ảnh xe phải có định dạng JPG, PNG hoặc WEBP.");
        }

        String extension = switch (contentType) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
        String fileName = UUID.randomUUID() + extension;
        Path directory = imageDirectory();
        Files.createDirectories(directory);
        Path destination = directory.resolve(fileName);

        try (InputStream input = imageFile.getInputStream()) {
            byte[] header = input.readNBytes(12);
            if (!matchesSignature(contentType, header)) {
                throw new IllegalArgumentException(
                        "Nội dung tệp không đúng định dạng ảnh đã chọn.");
            }
            try (OutputStream output = Files.newOutputStream(
                    destination, StandardOpenOption.CREATE_NEW)) {
                output.write(header);
                input.transferTo(output);
            }
        } catch (IOException | RuntimeException exception) {
            Files.deleteIfExists(destination);
            throw exception;
        }
        return fileName;
    }

    static void deleteImage(String fileName) {
        if (fileName == null || fileName.isBlank()) return;
        try {
            String safeName = Path.of(fileName).getFileName().toString();
            Files.deleteIfExists(imageDirectory().resolve(safeName).normalize());
        } catch (IOException ignored) {
            // Không che mất lỗi nghiệp vụ ban đầu nếu việc dọn tệp tạm thất bại.
        }
    }

    private static boolean matchesSignature(String contentType, byte[] bytes) {
        if ("image/jpeg".equals(contentType)) {
            return bytes.length >= 3
                    && (bytes[0] & 0xff) == 0xff
                    && (bytes[1] & 0xff) == 0xd8
                    && (bytes[2] & 0xff) == 0xff;
        }
        if ("image/png".equals(contentType)) {
            return bytes.length >= 8
                    && (bytes[0] & 0xff) == 0x89
                    && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G'
                    && (bytes[4] & 0xff) == 0x0d
                    && (bytes[5] & 0xff) == 0x0a
                    && (bytes[6] & 0xff) == 0x1a
                    && (bytes[7] & 0xff) == 0x0a;
        }
        return bytes.length >= 12
                && bytes[0] == 'R' && bytes[1] == 'I'
                && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E'
                && bytes[10] == 'B' && bytes[11] == 'P';
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.length() < 2) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String fileName = Path.of(pathInfo.substring(1)).getFileName().toString();
        Path directory = imageDirectory().normalize();
        Path image = directory.resolve(fileName).normalize();
        if (!image.startsWith(directory) || !Files.isRegularFile(image)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.setContentType(contentType(fileName));
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Content-Disposition", "inline");
        response.setHeader("Cache-Control", "private, max-age=86400");
        response.setContentLengthLong(Files.size(image));
        Files.copy(image, response.getOutputStream());
    }

    private static String contentType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".webp")) return "image/webp";
        return "image/jpeg";
    }
}
