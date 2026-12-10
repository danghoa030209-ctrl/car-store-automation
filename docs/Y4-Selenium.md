# Y4 · Selenium Car Store

CRUD được thực hiện trên giỏ hàng. Tám kịch bản JUnit điều khiển Chrome qua Selenium WebDriver, sử dụng Page Object và chờ theo trạng thái phần tử.

Ngày 25/11/2026, bộ Selenium đã chạy thành công 8/8 kịch bản, không có lỗi, không bỏ qua ca nào. Lần chạy dùng Chrome 158, JDK 21, Tomcat 10.1.54 và database SQL Server thử riêng. Bộ Y3 cũng chạy lại thành công 2/2 test trong bước build. Tomcat thử và database thử đã được dọn sau khi chạy.

Báo cáo Y4 nằm ở [CarStoreUiTest.txt](../target/surefire-reports/vn.carstore.ui.CarStoreUiTest.txt), báo cáo XML nằm cùng thư mục. Mười sáu ảnh màn hình được lưu trong [y4-evidence](../target/y4-evidence). Selenium 4.38 có cảnh báo thiếu CDP cho Chrome 158 trong Console; tám kịch bản dùng WebDriver tiêu chuẩn đều chạy đạt.

| Kịch bản | Mã Test Case Y2 | Nội dung xác minh |
|---|---|---|
| registerNewCustomer | AUTH-01 | Nhập và gửi form, kiểm tra thông báo đăng ký và trang đăng nhập |
| loginWithCorrectPassword | AUTH-05 | Đăng nhập đúng, mở hồ sơ và kiểm tra tên khách |
| rejectIncorrectPassword | AUTH-06 | Mật khẩu sai hiện lỗi, truy cập trang đơn chuyển về đăng nhập |
| createReadUpdateDeleteCart | CART-01 đến CART-04 | Thêm một xe, tải lại giỏ, sửa số lượng thành 3 và kiểm tra tổng, xóa xe và kiểm tra bộ đếm 0 |
| rejectShortRegistrationPassword | AUTH-02 | Nhập mật khẩu 7 ký tự, xác minh trình duyệt chặn gửi và không đăng nhập được bằng thông tin vừa thử |
| rejectMismatchedRegistrationPasswords | AUTH-03 | Xác nhận khác mật khẩu, kiểm tra thông báo từ server và không đăng nhập được bằng tài khoản vừa thử |
| rejectDuplicateEmail | AUTH-04a | Email trùng với điện thoại mới bị từ chối; tài khoản gốc vẫn đăng nhập đúng bằng mật khẩu cũ |
| rejectDuplicatePhone | AUTH-04b | Điện thoại trùng với email mới bị từ chối; email mới không đăng nhập được, tài khoản gốc giữ nguyên |

AUTH-04a và AUTH-04b triển khai hai bộ dữ liệu của ca AUTH-04 trong Y2. Ca mật khẩu 7 ký tự kiểm tra ràng buộc HTML minlength của biểu mẫu qua thao tác người dùng. Các ca xác nhận sai và trùng tài khoản gửi biểu mẫu đến server và kiểm tra phản hồi lỗi.

Mỗi kịch bản có trình duyệt và tài khoản mới. Các ca giỏ dùng xe còn ít nhất 3 chiếc và có giá lớn hơn 0. Các thao tác nhập, bấm và đọc kết quả đều đi qua WebDriver.

## Chạy trong Eclipse

1. Import Maven project từ thư mục chứa tài liệu này. Dự án ở ổ D có đường dẫn gốc là `D:\KIEMTHUAI\kiemthubanxe\car-store`.
2. Nhấp phải dự án, chọn **Maven → Update Project** và đợi nạp thư viện.
3. Chạy Car Store trên Tomcat và SQL Server. Tạo dữ liệu dùng riêng cho kiểm thử. Mặc định các test truy cập `http://localhost:8080/car-store` và xe có ID 1, tồn ít nhất 3.
4. Mở **src/test/java → vn.carstore.ui → CarStoreUiTest.java**, nhấp phải và chọn **Run As → JUnit Test**.
5. Để nhìn thấy Chrome tự thao tác, vào **Run → Run Configurations → JUnit → CarStoreUiTest → Arguments → VM arguments**, thêm `-Dcarstore.headless=false`, bấm **Apply → Run**.

Các giá trị có thể đặt trong VM arguments là `-Dcarstore.baseUrl=http://localhost:8080/car-store` và `-Dcarstore.vehicleId=1`. Mỗi lần chạy trên web đang dùng sẽ tạo các tài khoản thử có email bắt đầu bằng `y4-`.

## Chạy bằng Maven

Từ thư mục dự án, chạy:

```powershell
mvn -Py4 test "-Dcarstore.baseUrl=http://localhost:8080/car-store" "-Dcarstore.headless=false"
```

Profile `y4` chọn các test có tag `selenium`. Lệnh `mvn test` mặc định chọn các test Y3. Báo cáo của lần chạy mới nằm ở `target/surefire-reports`, ảnh nằm ở `target/y4-evidence`. Nếu assertion thất bại, test lưu thêm ảnh có hậu tố `FAILED` trước khi đóng trình duyệt.

## Chạy với môi trường thử tự khởi tạo

Script `scripts/Run-Y4.ps1` build WAR, tạo database SQL Server có tên ngẫu nhiên, chạy hai script database của dự án, deploy Tomcat riêng, chạy Selenium rồi dừng Tomcat và dọn database thử. File cấu hình được đọc có các khóa `db.url`, `db.username`, `db.password`; tài khoản SQL cần quyền tạo và xóa database thử.

Ví dụ trong PowerShell 7, thay đường dẫn file cấu hình bằng file bạn đã điền:

```powershell
./scripts/Run-Y4.ps1 -DatabaseConfig 'C:/config/db.properties' -TomcatHome 'D:/apache-tomcat-10.1.54' -JavaHome 'C:/Program Files/Java/jdk-21' -MavenCommand 'mvn.cmd' -ShowBrowser
```

Script mặc định dùng cổng 18084. Có thể truyền `-Port 18085` nếu cần. Tài liệu cài đặt Selenium được tham chiếu tại https://www.selenium.dev/documentation/webdriver/getting_started/install_library/.

## Minh chứng dùng AI

Yêu cầu người dùng là “rồi ok làm tiếp y4 đi”. AI đọc các selector từ JSP đăng ký, đăng nhập, chi tiết xe và giỏ hàng, đối chiếu mã AUTH-01, AUTH-05, AUTH-06 và CART-01 đến CART-04 của Y2 để viết `AuthPage`, `CartPage` và `CarStoreUiTest`. Các file mã nguồn hiện tại là bản thực thi được dùng để chạy báo cáo, sinh viên rà soát và lưu phần chỉnh sửa của mình khi bổ sung hồ sơ Y6.
