# Y2 · Minh chứng dùng AI

## Yêu cầu thực tế gửi AI

> rồi giờ tôi cần bạn giúp tôi làm y1 và y2

Ngữ cảnh đi kèm gồm đề Assignment, ZIP Car Store và file SQL tạo `CarBusinessDB`.

## Truy xuất ngữ cảnh nghiệp vụ

AI đọc các tệp liên quan từ ZIP và thư mục dự án cũ, rồi dùng kết quả truy xuất để thiết kế ca kiểm thử. Đây là quy trình truy xuất ngữ cảnh từ mã nguồn cục bộ. Các nguồn chính gồm `RegisterServlet`, `CustomerLoginServlet`, `CustomerAuthFilter`, `CartServlet`, `CompareServlet`, `OnlineOrderDao`, `PurchasePlan`, `TestDriveBookingDao`, `VehicleReviewDao`, `CarPurchaseRequestDao`, README và hai script tại `database/`.

### Prompt có thể tái sử dụng

> Dựa vào đề Y2 và các đoạn mã nguồn, README, SQL đã truy xuất của Car Store, lập Test Plan ngắn và Test Case chi tiết. Mỗi ca ghi mã, ưu tiên, điều kiện, dữ liệu, bước và kết quả mong đợi. Dùng phân vùng tương đương, giá trị biên, bảng quyết định và chuyển trạng thái. Nêu đúng các ngưỡng có căn cứ từ mã; ghi riêng các phụ thuộc dịch vụ. Để kết quả thực tế ở trạng thái Chưa chạy.

## Bản AI sinh lần đầu

- Test Plan nháp: chạy trên JDK 21, Tomcat và SQL Server. Kiểm tra đăng ký, đăng nhập, danh mục, giỏ hàng, đặt đơn, lịch lái thử và đánh giá. Tiêu chí hoàn tất là các luồng chính chạy qua.
- Test Case nháp AUTH-01: đăng ký theo dữ liệu hợp lệ và xác minh chuyển sang màn hình đăng nhập.
- Test Case nháp AUTH-02: đăng ký với mật khẩu ngắn và xác minh lỗi.
- Test Case nháp CART-01: thêm xe, sửa số lượng và xóa xe, xác minh giỏ hàng cập nhật.
- Test Case nháp ORDER-01: đặt đơn hợp lệ và xác minh có mã đơn.
- Test Case nháp BOOK-01: chọn thời gian trong quá khứ và xác minh không tạo lịch.
- Test Case nháp REVIEW-01: đánh giá xe đã mua và xác minh đánh giá xuất hiện.

## Bản AI đã đối chiếu mã nguồn

[Test Plan](Y2-Test-Plan.md) và [Test Cases](Y2-Test-Cases.xlsx) có thêm dữ liệu biên 7/8 ký tự và ngưỡng trả trước 30%, tách bốn thao tác giỏ để dễ chạy lại, bổ sung trạng thái từng luồng, và ghi các phụ thuộc SQL Server, SMTP, OAuth, Gemini. Đây là bản AI hiệu chỉnh từ bản nháp.

## Bản sinh viên chỉnh sửa

Sinh viên lưu bản chỉnh sửa của mình và ghi lại mã ca, nội dung đã sửa, lý do sửa tại đây. Phần này đang chờ sinh viên rà soát. Kết quả thực thi cũng được cập nhật từ lần chạy thực tế.

## Cập nhật bảng Test Case

Yêu cầu tiếp theo là làm lại bảng theo mẫu từ cuộc trò chuyện “Đọc kỹ đề và hoàn thành”. AI tham chiếu 12 cột của sheet test design trong hồ sơ Car Store cũ, tách điều kiện và dữ liệu, bổ sung các trường ghi nhận kết quả, đồng thời giữ phạm vi 40 ca của Y2. [Bảng Markdown trước khi sửa](Y2-Test-Cases-Ban-nhap-AI.md) được lưu cùng để đối chiếu. Workbook mới dùng trạng thái Not Run cho mọi ca vì chưa chạy lại theo kịch bản Excel.
