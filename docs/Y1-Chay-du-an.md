# Y1 · Build và chạy Car Store

## Chuẩn bị SQL Server

URL mặc định trong mẫu cấu hình trỏ đến SQL Server tại `localhost:1433`. Kiểm tra instance, cổng TCP và đăng nhập bằng SSMS trước khi deploy.

Trên **instance kiểm thử riêng**, chạy lần lượt trong SSMS hoặc bằng sqlcmd:

1. [01-create-database.sql](../database/01-create-database.sql) tạo `CarBusinessDB`, schema và dữ liệu xe mẫu. Chạy một lần trên instance chưa có database này. Các lệnh tạo bảng đầu file sẽ lỗi nếu chạy lại.
2. [18-add-car-purchase-requests.sql](../database/18-add-car-purchase-requests.sql) bổ sung chức năng Bán xe. Nếu đã có database đang dùng, kiểm tra bảng `dbo.CarPurchaseRequests` trước và chỉ chạy migration còn thiếu sau khi sao lưu.

## Build và deploy

1. Dùng JDK 21 và chạy `mvn clean package` từ thư mục chứa `pom.xml`.
2. Đặt các biến `CAR_STORE_DB_URL`, `CAR_STORE_DB_USERNAME`, `CAR_STORE_DB_PASSWORD` cho tiến trình Tomcat. Cũng có thể tạo file cấu hình bên ngoài dự án theo mẫu [db.properties.example](../src/main/resources/db.properties.example), rồi truyền tham số JVM `-Dcarstore.db.config=đường-dẫn-file`. Dự án vẫn đọc được `db.properties` trong classpath khi triển khai theo cấu hình cũ.
3. Chép `target/car-store.war` vào `webapps` của Tomcat 10.1, khởi động và mở `http://localhost:8080/car-store/`.
4. Chạy smoke theo [Test Case Y2](Y2-Test-Cases.xlsx), bắt đầu với trang chủ, đăng ký, đăng nhập, giỏ hàng và Bán xe. Dùng tài khoản thử và dữ liệu dùng riêng cho kiểm thử.

Các luồng Facebook OAuth, chatbot Gemini và gửi email đặt lại mật khẩu cần cấu hình dịch vụ theo README. Với phần xác nhận thanh toán hoặc báo giá, cần dữ liệu thử ở đúng trạng thái hoặc ứng dụng quản lý dùng chung DB để tạo trạng thái đó.

## Kết quả xác minh ngày 15/11/2026

- Maven build thành công 57 file Java và tạo `target/car-store.war`.
- Hai script SQL chạy thành công trên database thử mới. Bản sao của script 01 đã bổ sung `SET QUOTED_IDENTIFIER ON` để tạo được filtered index khi chạy bằng sqlcmd.
- Tomcat 10.1 phục vụ trang chủ, chi tiết xe, trang đăng ký, đăng nhập và giỏ hàng. Truy cập đơn hàng khi chưa đăng nhập chuyển hướng đúng về trang đăng nhập.
- Với database thử, đã gửi thành công yêu cầu đăng ký, đăng nhập, xem hồ sơ, thêm/xem/sửa/xóa giỏ, đặt đơn, đặt lịch lái thử và gửi yêu cầu Bán xe không kèm ảnh. Đã xác nhận trực tiếp một đơn mới, tồn kho từ 5 xuống 4, một lịch PENDING và một hồ sơ SUBMITTED. Kiểm tra sửa/xóa giỏ xác nhận phản hồi chuyển hướng.
- Những luồng chưa xác minh đầu cuối trong lần chạy này gồm gửi mail đặt lại mật khẩu, Facebook OAuth, Gemini có API key, ảnh Bán xe và các thao tác cần nhân viên xử lý. Bộ Test Case Y2 ghi chi tiết cách kiểm tra.
- Tomcat thử đã dừng và database thử đã được dọn sau khi xác minh.
