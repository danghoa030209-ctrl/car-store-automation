# Y5 · GitHub Actions Car Store

Workflow nằm ở `.github/workflows/tests.yml`. Nó chạy trên `push`, `pull_request` và khi người dùng chọn **Run workflow**. Quyền của workflow là đọc source. Máy GitHub được cấu hình Java 21, SQL Server thử và Tomcat 10.1.54.

## Đưa cấu hình lên GitHub bằng GitHub Desktop

1. Mở repository `car-store-automation` ở `D:\KIEMTHUAI\github\car-store-automation`.
2. Vào tab **Changes**. Các thay đổi gồm workflow, cấu hình ExtentReports, tag smoke và tài liệu này.
3. Nhập Summary là `Thêm GitHub Actions, smoke test và Extent Report`.
4. Bấm **Commit to main**, rồi **Push origin**.
5. Mở repository trên GitHub và chọn **Actions → Car Store Tests → lần chạy mới nhất**. Đợi job `test` hoàn tất.
6. Khi job xanh, mở mục **Artifacts**, tải `car-store-report-<lần chạy>-<lần thử>`, giải nén và mở `extent-report/index.html` bằng trình duyệt. Artifacts còn chứa báo cáo Surefire, ảnh PNG và log Tomcat. Báo cáo HTML dùng tài nguyên CSS/JS của Extent trên CDN, nên cần Internet để hiển thị đầy đủ giao diện.

Các đường dẫn bên trong ZIP có thể được GitHub đặt thêm thư mục gốc theo bố cục artifact. Tìm file `index.html` trong thư mục `extent-report`.

## Chạy smoke

Trên GitHub, vào **Actions → Car Store Tests → Run workflow**, chọn nhánh `main`, chọn `suite = smoke`, rồi bấm **Run workflow**.

Nhóm smoke có hai bài kiểm tra quy tắc trả góp và ba kịch bản giao diện đăng ký, đăng nhập hợp lệ, CRUD giỏ hàng. Tổng là 5 test. Chế độ `ci` chạy 8 kịch bản giao diện và 2 test JUnit, tổng là 10 test.

## Các lệnh Maven

| Lệnh | Bộ kiểm thử |
|---|---|
| `mvn test` | Hai test JUnit Y3 |
| `mvn -Py4 test` | Bốn test giao diện Y4 |
| `mvn -Pci test` | Mười test JUnit và Selenium |
| `mvn -Psmoke test` | Năm test có tag smoke |

Các chế độ Selenium cần web và database đang chạy. URL mặc định là `http://localhost:8080/car-store`; có thể thêm `-Dcarstore.baseUrl=...`. Dữ liệu thử cần xe ID 1 còn ít nhất 3 chiếc. Trong Actions, database mới có sẵn Camry ID 1 với tồn 5 chiếc.

## Workflow thực hiện gì

1. Lấy source, cài JDK và cache Maven.
2. Chờ SQL Server sẵn sàng, chạy hai script database từ source.
3. Build WAR và triển khai Tomcat, chờ trang chủ tải được danh mục xe.
4. Chạy bộ `ci` hoặc `smoke`; Selenium chạy Chrome headless.
5. Lưu Extent Report, báo cáo XML/TXT Surefire, ảnh và log vào Artifacts trong 14 ngày. Bước upload vẫn chạy khi test thất bại.
6. Dừng Tomcat; SQL Server là container dùng riêng cho job và được runner dọn sau khi job kết thúc.

Mật khẩu SQL trong workflow chỉ dùng cho container thử của job. Ứng dụng đọc cấu hình SQL qua các biến môi trường `CAR_STORE_DB_URL`, `CAR_STORE_DB_USERNAME`, `CAR_STORE_DB_PASSWORD`. Các file cấu hình cá nhân vẫn được quản lý theo `.gitignore`.

## Kết quả kiểm tra trước khi push

Ngày 25/11/2026, hai chế độ đã được chạy trên Windows với database và Tomcat thử riêng.

| Chế độ | Số test | Thất bại | Lỗi | Ảnh nhúng trong HTML |
|---|---:|---:|---:|---:|
| ci | 10 | 0 | 0 | 16 |
| smoke | 5 | 0 | 0 | 6 |

Workflow YAML đã được phân tích và các đoạn Bash đã qua kiểm tra cú pháp. Lần chạy trên runner Linux của GitHub cần được xác nhận sau khi push. Máy kiểm tra cục bộ dùng SQL Server Windows; runner GitHub dùng SQL Server container Linux.

Các báo cáo kiểm tra cục bộ nằm ở `target/y5-validation/ci/extent-report/index.html` và `target/y5-validation/smoke/extent-report/index.html`.

## Minh chứng AI và giải thích

Yêu cầu của người dùng là “rồi chỉ tôi làm tiếp đi” khi source đã có trên GitHub. AI đối chiếu source, cấu hình Maven và script chạy Y4 để thêm workflow, tag smoke và extension báo cáo. Workflow YAML được lưu cùng source để sinh viên đọc và giải thích. Sinh viên bổ sung phần tự chỉnh sửa khi hoàn thiện hồ sơ Y6.

Nguồn tham khảo gồm [GitHub Actions với Maven](https://docs.github.com/en/actions/tutorials/build-and-test-code/java-with-maven), [SQL Server container](https://learn.microsoft.com/en-us/sql/linux/sql-server-linux-docker-container-deployment?view=sql-server-ver16) và [ExtentReports Java](https://extentreports.com/docs/versions/5/java/).
