# Car Store

Web bán xe dành cho khách hàng, dùng chung `CarBusinessDB` với project `car-management`.

Import vào Eclipse bằng **Maven > Existing Maven Projects**, sửa mật khẩu trong `src/main/resources/db.properties`, thêm vào Tomcat 10.1 và mở `http://localhost:8080/car-store/`.

Hiện có: trang chủ, danh mục/chi tiết xe, lịch lái thử, tài khoản khách, hồ sơ/đổi mật khẩu, giỏ hàng nhiều xe, theo dõi và hủy lịch hẹn, đặt/hủy đơn hàng, thanh toán mô phỏng trực tuyến đồng bộ sang web quản lý.

Sau các migration cũ, chạy thêm `car-management/database/12-add-online-payments.sql` để bật thanh toán từ tài khoản khách hàng.

Chạy tiếp `car-management/database/13-add-installments-facebook-login.sql` để bật đơn trả góp và tài khoản Facebook. Trả góp yêu cầu trả trước tối thiểu 30%, hỗ trợ 12/24/36/48/60 tháng và dùng lãi suất minh họa 8,5%/năm.

Để bật Facebook Login, điền `facebook.app.id` và `facebook.app.secret` trong `src/main/resources/facebook.properties`, sau đó khai báo Valid OAuth Redirect URI trong Meta App là `http://localhost:8080/car-store/auth/facebook/callback`. Không đưa App Secret lên GitHub.

Chạy thêm `car-management/database/14-add-customer-favorites.sql` để khách hàng lưu xe yêu thích. Chức năng so sánh tối đa 3 xe sử dụng session và không cần thêm bảng dữ liệu.

Chạy `car-management/database/15-add-vehicle-reviews.sql` để bật chấm sao và bình luận. Chỉ khách có đơn hàng `COMPLETED` chứa mẫu xe tương ứng mới được đánh giá.

Chạy `car-management/database/16-add-payment-verification-delivery.sql` một lần để bật xác minh thanh toán và lịch giao xe. Khách chỉ gửi yêu cầu; tiền chỉ được ghi nhận sau khi nhân viên xác nhận tại trang **Thanh toán** của web quản lý.

Chạy `car-management/database/18-add-car-purchase-requests.sql` một lần để bật chức năng **Bán xe**. Khách hàng gửi hồ sơ xe, tải ảnh JPG/PNG/WEBP tối đa 5 MB và theo dõi báo giá tại `/sell-car`; nhân viên xử lý tại `/car-purchase-requests` của web quản lý. Ảnh tải lên được lưu ngoài thư mục deploy tại `CarBusinessData/buyback-images`, vì vậy Clean/Publish Tomcat không làm mất ảnh. Xe chỉ được đưa vào kho sau khi hai bên chốt giá và lập hợp đồng mua.

## Quên mật khẩu

Chạy `car-management/database/19-add-password-reset-tokens.sql` một lần. Sau đó sao chép
`src/main/resources/mail.properties.example` thành `mail.properties`, điền SMTP và
`app.base-url`. Nếu dùng Gmail, hãy bật xác minh 2 bước rồi tạo **App Password**; không dùng
mật khẩu Gmail thông thường. Khi đưa lên server có thể dùng các biến môi trường
`CAR_STORE_SMTP_HOST`, `CAR_STORE_SMTP_PORT`, `CAR_STORE_SMTP_USERNAME`,
`CAR_STORE_SMTP_PASSWORD`, `CAR_STORE_MAIL_FROM`, `CAR_STORE_MAIL_FROM_NAME` và
`CAR_STORE_BASE_URL` thay cho file. Liên kết đặt lại mật khẩu hết hạn sau 30 phút và chỉ dùng
được một lần.

## Xe bốn bánh và xe hai bánh

Chạy `car-management/database/20-add-vehicle-categories.sql` một lần. Migration chỉ thêm cột
`vehicle_category` vào bảng `Vehicles`, hoàn toàn không tạo bảng mới. Năm phân loại hỗ trợ gồm
ô tô xăng, ô tô điện, mô tô, xe máy và xe máy điện. Xe đang có được đặt mặc định là ô tô xăng;
hãy mở **Quản lý xe → Sửa** để đổi lại những mẫu xe điện hoặc xe hai bánh. Web bán xe tự chia
kho thành khu **Xe bốn bánh** và **Xe hai bánh**, đồng thời bộ lọc vẫn kết hợp được với hãng,
tình trạng, nguồn xe, giá và đời xe.

## Pit Crew AI

Chatbot dùng Gemini để hội thoại nhưng vẫn lấy xe, giá và tồn kho trực tiếp từ SQL Server.
Mở `src/main/resources/gemini.properties` rồi điền:

```text
gemini.api.key=khóa API lấy từ Google AI Studio
gemini.model=auto
```

Có thể dùng biến môi trường `GEMINI_API_KEY` và `GEMINI_MODEL` thay cho file properties.
Giá trị `auto` sẽ tự chọn model Gemini Flash mà API key hiện được phép sử dụng.
Không đặt API key trong JavaScript hoặc JSP và không đưa `gemini.properties` lên GitHub.
Sau khi điền key, Clean/Publish và khởi động lại Tomcat. Nếu Gemini chưa được cấu hình,
hết hạn mức hoặc tạm mất kết nối, chatbot tự chuyển sang bộ lọc nội bộ thay vì làm hỏng trang.
Gemini chỉ bật Google Search cho câu hỏi cần tin tức hoặc thông tin bên ngoài showroom.

Y5: kiểm tra GitHub Actions tự động chạy khi tạo Pull Request.
