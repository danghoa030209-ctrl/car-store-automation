# Y2 · Test Case Car Store

Thực hiện trên database riêng theo [Test Plan](Y2-Test-Plan.md). Mỗi dòng có thể chạy độc lập với điều kiện đã nêu. Với dòng có nhiều giá trị, chạy lại từng giá trị trên cùng điều kiện ban đầu. Mọi ca đang ở trạng thái **Chưa chạy** trong bộ tài liệu thiết kế. Khi thực thi, ghi kết quả thực tế và bằng chứng theo ID.

| ID | Ưu tiên | Điều kiện, dữ liệu | Bước thực hiện | Kết quả mong đợi |
|---|---|---|---|---|
| CAT-01 | P0 | DB có các xe mẫu | Mở trang chủ; mở chi tiết Camry | Danh mục có xe mẫu; tên, giá và tồn kho ở trang chi tiết khớp DB |
| CAT-02 | P1 | Có xe Toyota và xe hãng khác | Chọn bộ lọc Toyota; mở một xe trong kết quả | Kết quả chỉ có xe Toyota phù hợp; chi tiết đúng xe đã chọn |
| CAT-03 | P1 | ID thử chưa có trong DB | Mở trang chi tiết với ID đó | Trả HTTP 404 |
| AUTH-01 | P0 | Email và số điện thoại mới; tên hợp lệ; mật khẩu và xác nhận đúng 8 ký tự | Điền form rồi đăng ký | Tạo một tài khoản; chuyển sang đăng nhập với báo đăng ký thành công |
| AUTH-02 | P0 | Dữ liệu như AUTH-01; mật khẩu và xác nhận dài 7 ký tự | Gửi form; đối chiếu DB | Từ chối do mật khẩu ngắn; không tạo tài khoản |
| AUTH-03 | P1 | Dữ liệu hợp lệ ngoại trừ email sai dạng, xác nhận khác mật khẩu hoặc tên trống | Thử từng biến thể, mỗi lần chỉ đổi một trường | Từ chối từng lần; không tạo tài khoản |
| AUTH-04 | P0 | A đã tồn tại; chuẩn bị email và điện thoại mới | Thử đăng ký trùng email với điện thoại mới; thử đăng ký trùng số điện thoại của tài khoản A với email mới | Từ chối đăng ký trùng; dữ liệu tài khoản A giữ nguyên |
| AUTH-05 | P0 | A đang hoạt động | Đăng nhập với email và mật khẩu đúng; mở Đơn hàng của tôi | Vào trang sau đăng nhập; xem được đơn của A |
| AUTH-06 | P0 | A đang hoạt động; trình duyệt chưa đăng nhập | Nhập email A và mật khẩu sai; mở Đơn hàng của tôi | Báo sai thông tin; trang đơn chuyển về đăng nhập |
| AUTH-07 | P1 | Trình duyệt chưa đăng nhập | Mở Hồ sơ; đăng nhập đúng tại trang được chuyển tới; đăng xuất; mở lại Hồ sơ | Lần đầu chuyển về đăng nhập; đăng nhập xong quay lại Hồ sơ; sau đăng xuất bị yêu cầu đăng nhập lại |
| PROF-01 | P1 | A đã đăng nhập | Đổi họ tên hợp lệ; tải lại Hồ sơ | Tên mới hiển thị và được lưu cho A |
| CART-01 | P0 | Phiên mới; Camry tồn ít nhất 3 | Mở chi tiết Camry; thêm 1 xe vào giỏ | Giỏ có đúng một dòng Camry, số lượng 1 |
| CART-02 | P0 | Giỏ có Camry số lượng 1 | Mở giỏ và đối chiếu giá xe ở chi tiết/DB | Hiển thị đúng dòng xe, đơn giá, số lượng và tổng tiền |
| CART-03 | P0 | Giỏ có Camry số lượng 1, tồn ít nhất 3 | Sửa thành 3; tải lại giỏ | Vẫn một dòng Camry, số lượng 3 và tổng tiền bằng 3 lần đơn giá |
| CART-04 | P0 | Giỏ có một xe | Xóa xe; tải lại giỏ | Giỏ trống, bộ đếm về 0 |
| CART-05 | P1 | Giỏ có xe với tồn kho 3 | Yêu cầu số lượng 4; mở lại giỏ | Số lượng dùng để hiển thị dòng và tính tiền không vượt 3; ghi riêng bộ đếm nếu lệch |
| CMP-01 | P1 | Bốn xe sẵn sàng trong danh mục | Thêm 3 xe khác nhau để so sánh; thử thêm xe thứ 4 | Danh sách vẫn có đúng 3 xe ban đầu và báo giới hạn |
| FAV-01 | P1 | A đã đăng nhập, chưa lưu Camry | Bật yêu thích; mở danh sách; tắt yêu thích; mở lại | Camry xuất hiện sau khi lưu và biến mất sau khi bỏ lưu |
| BOOK-01 | P1 | A; xe còn hàng; lịch ngày mai; thông tin liên hệ khớp A | Điền và gửi form; mở Lịch lái thử của tôi | Nhận mã lịch; thấy lịch ở trạng thái PENDING |
| BOOK-02 | P1 | Xe còn hàng; thông tin liên hệ hợp lệ | Chọn thời gian hôm qua; gửi form | Từ chối, không có lịch mới |
| BOOK-03 | P1 | A có một lịch PENDING và một lịch CONFIRMED | Hủy lịch PENDING; xác minh danh sách; kiểm tra lịch CONFIRMED | Lịch PENDING chuyển CANCELLED; lịch CONFIRMED không thể bị hủy qua chức năng của khách |
| ORD-01 | P0 | A đã đăng nhập; giỏ có Camry số lượng 1, đủ tồn; địa chỉ hợp lệ; giao sau 3 giờ | Đặt đơn trả toàn bộ; mở Đơn hàng của tôi | Đơn NEW đúng xe, tổng tiền, địa chỉ và lịch giao; tồn kho giảm 1 |
| ORD-02 | P1 | A; xe đủ tồn và địa chỉ hợp lệ | Thử đặt với lịch giao sau 1 giờ | Báo điều kiện thời gian giao; không tạo đơn hoặc trừ tồn |
| ORD-03 | P1 | A; giỏ có xe; số lượng đặt vượt tồn tại lúc xử lý; dữ liệu giao hợp lệ | Gửi yêu cầu đặt hàng với số lượng vượt tồn bằng ca tích hợp | Báo không đủ tồn; không tạo đơn hoặc trừ tồn |
| ORD-04 | P1 | A có đơn NEW chưa thanh toán; lưu tồn trước khi hủy | Hủy đơn rồi tải lại danh sách | Đơn CANCELLED; số lượng tương ứng được trả về kho đúng một lần |
| INST-01 | P1 | Đơn tổng 100.000.000 VND; kỳ hạn 12 tháng; dùng fixture phù hợp | Thử mức trả trước 29.999.999, rồi thử 30.000.000 trên dữ liệu độc lập | Mức đầu bị từ chối; mức bằng 30% được chấp nhận và khoản vay là 70.000.000 |
| INST-02 | P1 | Mức trả trước 30%; dữ liệu hợp lệ | Kiểm tra kỳ hạn 11/12/60/61 tháng qua dữ liệu kiểm thử phương thức | Chấp nhận 12 và 60; từ chối 11 và 61 |
| PAY-01 | P1 | Đơn A hợp lệ, còn phải trả, chưa có yêu cầu chờ | Chuyển khoản mô phỏng số tiền hợp lệ và nhập mã giao dịch | Tạo yêu cầu REQUESTED; tiền đã xác nhận chưa tăng |
| PAY-02 | P1 | Đơn A hợp lệ | Thử chuyển khoản thiếu mã; thử số tiền lớn hơn dư nợ; thử thêm yêu cầu khi đã có REQUESTED | Từ chối từng biến thể; không tạo thêm yêu cầu |
| INV-01 | P1 | Fixture có hóa đơn của A | A mở hóa đơn; đăng nhập B và yêu cầu cùng hóa đơn | A xem hóa đơn của mình; B không thấy dữ liệu hóa đơn của A |
| REV-01 | P1 | A có đơn COMPLETED chứa Camry | Gửi 1 sao; sửa thành 5 sao | Hai mức đều hợp lệ; chỉ tồn tại một đánh giá của A cho Camry |
| REV-02 | P1 | A có đơn COMPLETED chứa Camry | Kiểm tra giá trị 0 và 6 sao tại tầng phương thức | Từ chối cả hai, đánh giá hiện có giữ nguyên |
| REV-03 | P1 | B chưa có đơn COMPLETED cho xe thử | B thử gửi đánh giá xe | Từ chối và không lưu đánh giá |
| SELL-01 | P1 | A; migration 18 đã chạy; ảnh PNG 1 MB và thông tin hợp lệ | Gửi hồ sơ Bán xe rồi mở danh sách hồ sơ | Tạo hồ sơ SUBMITTED đúng A; ảnh hiển thị trong hồ sơ |
| SELL-02 | P1 | A đã đăng nhập; thông tin hồ sơ hợp lệ | Thử ảnh 5 MiB + 1 byte; thử một file định dạng không hỗ trợ | Từ chối từng file; không tạo hồ sơ mới |
| SELL-03 | P1 | A có hồ sơ APPRAISED còn chờ phản hồi | Chấp nhận báo giá; tải lại danh sách; thử phản hồi thêm lần nữa nếu chức năng còn hiển thị | Trạng thái chuyển sang ACCEPTED; không xử lý phản hồi lần hai |
| RESET-01 | P1 | A có hộp thư kiểm thử; SMTP đã cấu hình | Yêu cầu đặt lại; mở link còn hạn và đổi mật khẩu; mở lại link | Đăng nhập được với mật khẩu mới; link đã dùng bị từ chối |
| RESET-02 | P1 | Token chưa dùng, đã quá thời hạn 30 phút | Mở link và thử đổi mật khẩu | Từ chối token hết hạn; mật khẩu cũ giữ nguyên |
| EXT-01 | P1 | Meta OAuth đã cấu hình cho URL kiểm thử | Chọn đăng nhập Facebook và cấp quyền cho tài khoản thử | Quay lại Car Store và có phiên đăng nhập khách |
| EXT-02 | P1 | Gemini cấu hình hợp lệ; catalog có dữ liệu | Hỏi xe Toyota còn hàng trong showroom; lặp lại với cấu hình Gemini bỏ trống trên lần deploy riêng | Có phản hồi và gợi ý xe theo dữ liệu showroom; khi thiếu Gemini vẫn nhận phản hồi từ luồng nội bộ |
