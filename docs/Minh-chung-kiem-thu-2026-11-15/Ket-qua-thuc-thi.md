# Kết quả thực thi Car Store ngày 15/11/2026

Môi trường gồm Chrome, Tomcat 10.1.54, JDK 21 và SQL Server. Dữ liệu và tài khoản dùng riêng cho lần chạy. Ảnh là ảnh màn hình của ứng dụng web đang chạy trên localhost.

Các ca có ràng buộc ở tầng máy chủ được thực hiện bằng yêu cầu POST trong phiên Chrome. Khi cần xác nhận bản ghi hoặc tồn kho, kết quả được đối chiếu trực tiếp bằng SQL. Hộp thư SMTP cục bộ chỉ nhận email thử.

**Tổng hợp** · 37 Đạt · 2 Không đạt · 1 Bị chặn

- **CAT-01 · Đạt**. Trang chủ và chi tiết trả HTTP 200. Camry hiển thị 1.220.000.000 ₫ và tồn 5, khớp dữ liệu mẫu. [Ảnh 1](CAT-01.png), [Ảnh 2](CAT-01-2.png)
- **CAT-02 · Đạt**. Lọc Toyota hiển thị Camry, loại VF 8 và Everest. mở đúng chi tiết Camry. [Ảnh 1](CAT-02.png)
- **CAT-03 · Đạt**. Trang chi tiết ID 999999 trả HTTP 404. [Ảnh 1](CAT-03.png)
- **AUTH-01 · Đạt**. Web báo đăng ký thành công và chuyển tới trang đăng nhập. SQL có đúng một tài khoản mới. [Ảnh 1](AUTH-01.png)
- **AUTH-02 · Đạt**. Server từ chối mật khẩu 7 ký tự, báo cần ít nhất 8 ký tự và không tạo tài khoản. [Ảnh 1](AUTH-02.png)
- **AUTH-03 · Đạt**. Cả email sai dạng, xác nhận khác mật khẩu và tên rỗng đều bị từ chối. Số tài khoản giữ nguyên. [Ảnh 1](AUTH-03.png), [Ảnh 2](AUTH-03-2.png), [Ảnh 3](AUTH-03-3.png)
- **AUTH-04 · Đạt**. Cả hai lần đăng ký trùng đều bị từ chối. Bản ghi của A và số lượng tài khoản giữ nguyên. [Ảnh 1](AUTH-04.png), [Ảnh 2](AUTH-04-2.png)
- **AUTH-05 · Đạt**. Đăng nhập hợp lệ và truy cập được trang đơn hàng cá nhân. [Ảnh 1](AUTH-05.png)
- **AUTH-06 · Đạt**. Web báo email hoặc mật khẩu không đúng. trang đơn hàng chuyển về đăng nhập. [Ảnh 1](AUTH-06.png), [Ảnh 2](AUTH-06-2.png)
- **AUTH-07 · Đạt**. Khách được chuyển về đăng nhập, quay lại Hồ sơ sau đăng nhập và bị yêu cầu đăng nhập lại sau đăng xuất. [Ảnh 1](AUTH-07.png), [Ảnh 2](AUTH-07-2.png), [Ảnh 3](AUTH-07-3.png)
- **PROF-01 · Đạt**. Web báo cập nhật thành công. Họ tên mới xuất hiện sau khi tải lại và đã lưu trong SQL. [Ảnh 1](PROF-01.png)
- **CART-01 · Đạt**. Giỏ có đúng một dòng Camry với số lượng 1. [Ảnh 1](CART-01.png)
- **CART-02 · Đạt**. Giỏ hiển thị Camry, số lượng 1 và số tiền 1.220.000.000 ₫. [Ảnh 1](CART-02.png)
- **CART-03 · Đạt**. Giỏ giữ số lượng 3 sau tải lại và hiển thị tổng 3.660.000.000 ₫. [Ảnh 1](CART-03.png)
- **CART-04 · Đạt**. Giỏ không còn dòng xe và bộ đếm về 0 sau khi tải lại. [Ảnh 1](CART-04.png)
- **CART-05 · Đạt**. Dòng giỏ giới hạn về 3, tổng 3.660.000.000 ₫. Bộ đếm ở đầu trang vẫn là 4. [Ảnh 1](CART-05.png)
- **CMP-01 · Đạt**. Danh sách giữ nguyên Camry, VF 8, Everest. lần thêm xe thứ tư báo giới hạn 3 xe. [Ảnh 1](CMP-01.png)
- **FAV-01 · Đạt**. Camry xuất hiện sau khi thêm và biến mất sau khi bỏ yêu thích. [Ảnh 1](FAV-01.png), [Ảnh 2](FAV-01-2.png)
- **BOOK-01 · Đạt**. Web xác nhận mã WEB1794744192036. lịch xuất hiện trong danh sách và SQL ghi trạng thái PENDING. [Ảnh 1](BOOK-01.png), [Ảnh 2](BOOK-01-2.png)
- **BOOK-02 · Đạt**. Web báo thời gian phải ở tương lai. số lịch không đổi. [Ảnh 1](BOOK-02.png)
- **BOOK-03 · Đạt**. Lịch PENDING chuyển CANCELLED. Lịch CONFIRMED bị từ chối hủy và giữ nguyên trạng thái. [Ảnh 1](BOOK-03.png), [Ảnh 2](BOOK-03-2.png)
- **ORD-01 · Đạt**. Đơn WEBORD1794744194709 xuất hiện trong đơn hàng. SQL xác nhận NEW, địa chỉ, giờ giao, tổng tiền và tồn 5 → 4. [Ảnh 1](ORD-01.png)
- **ORD-02 · Đạt**. Web báo lỗi “Thời gian giao xe phải sau hiện tại ít nhất 2 giờ.”. SQL không có đơn mới và tồn kho không đổi. [Ảnh 1](ORD-02.png)
- **ORD-03 · Đạt**. Web báo lỗi “Số lượng trong kho không đủ.”. SQL không có đơn mới và tồn kho không đổi. [Ảnh 1](ORD-03.png)
- **ORD-04 · Đạt**. Đơn WEBORD1794744194709 chuyển CANCELLED, tồn 4 → 5. Yêu cầu hủy lần nữa không cộng lại tồn. [Ảnh 1](ORD-04.png)
- **INST-01 · Đạt**. 29.999.999 ₫ bị từ chối. 30.000.000 ₫ tạo được đơn với khoản vay 70.000.000 ₫. [Ảnh 1](INST-01.png), [Ảnh 2](INST-01-2.png)
- **INST-02 · Đạt**. Yêu cầu POST qua servlet: 12 và 60 tháng tạo được đơn. 11 và 61 tháng bị từ chối. [Ảnh 1](INST-02.png), [Ảnh 2](INST-02-2.png), [Ảnh 3](INST-02-3.png), [Ảnh 4](INST-02-4.png)
- **PAY-01 · Đạt**. SQL lưu đúng một yêu cầu QA-PAY-001 ở trạng thái REQUESTED. số tiền đã xác nhận vẫn là 0 ₫. [Ảnh 1](PAY-01.png)
- **PAY-02 · Đạt**. Web từ chối cả ba trường hợp: thiếu mã, vượt số tiền còn lại và đang có yêu cầu chờ. Không có bản ghi thanh toán mới. [Ảnh 1](PAY-02.png), [Ảnh 2](PAY-02-2.png), [Ảnh 3](PAY-02-3.png)
- **INV-01 · Đạt**. A xem được hóa đơn QA-INVOICE (200). B truy cập cùng hóa đơn nhận 404. [Ảnh 1](INV-01.png), [Ảnh 2](INV-01-2.png)
- **REV-01 · Đạt**. Lưu 1 sao và cập nhật thành 5 sao thành công. SQL chỉ có một đánh giá của A cho Camry. [Ảnh 1](REV-01.png), [Ảnh 2](REV-01-2.png)
- **REV-02 · Đạt**. Cả 0 và 6 sao đều bị từ chối. Đánh giá cũ 5 sao vẫn còn trong SQL. [Ảnh 1](REV-02.png), [Ảnh 2](REV-02-2.png)
- **REV-03 · Đạt**. B bị từ chối vì chưa mua xe qua đơn hoàn tất. SQL không lưu đánh giá của B. [Ảnh 1](REV-03.png)
- **SELL-01 · Không đạt**. Form chặn giá 100.000.000 ₫ do sai bước nhảy, không tạo hồ sơ. Thử lại với 100.000.001 ₫: tạo được hồ sơ SUBMITTED và ảnh PNG 1 MiB hiển thị. [Ảnh 1](SELL-01.png), [Ảnh 2](SELL-01-2.png)
- **SELL-02 · Không đạt**. Ảnh 5.242.881 byte bị từ chối nhưng trả HTTP 500. PDF bị từ chối với thông báo định dạng JPG/PNG/WEBP. Hai lượt đều không tạo hồ sơ mới. [Ảnh 1](SELL-02.png), [Ảnh 2](SELL-02-2.png)
- **SELL-03 · Đạt**. Lần đầu chuyển hồ sơ sang ACCEPTED. Server từ chối thao tác phản hồi lần hai. [Ảnh 1](SELL-03.png), [Ảnh 2](SELL-03-2.png)
- **RESET-01 · Đạt**. SMTP cục bộ nhận một email. Đổi và đăng nhập bằng mật khẩu mới thành công. mở lại link bị từ chối. [Ảnh 1](RESET-01.png), [Ảnh 2](RESET-01-2.png), [Ảnh 3](RESET-01-3.png), [Ảnh 4](RESET-01-4.png)
- **RESET-02 · Đạt**. Web báo liên kết hết hạn. Đăng nhập bằng mật khẩu cũ vẫn thành công. [Ảnh 1](RESET-02.png)
- **EXT-01 · Bị chặn**. Chưa cấu hình ứng dụng Facebook OAuth và tài khoản Meta kiểm thử.
- **EXT-02 · Đạt**. Lượt có cấu hình trả HTTP 200 ở chế độ Gemini và gợi ý Toyota Camry 2.0Q. Chế độ nội bộ trả lời và gợi ý xe Toyota trong kho. [Ảnh 1](EXT-02.png), [Ảnh 2](EXT-02-Fallback.png)
