# CampusBook — Yêu cầu và phạm vi MVP

**W1-01 · Dự thảo để rà soát.** Căn cứ vào [Issue #1](https://github.com/hoangdang2004/campus-book/issues/1) và kế hoạch 8 tuần của Hoàng Minh Đăng (CampusBook_Ke_hoach_8_tuan, bản DOCX và PDF). Mục 9 của kế hoạch quyết định phiên bản, mục 2 mô tả nghiệp vụ, sơ đồ trang 3 xác định các chuyển trạng thái, mục 8 xác định tiến độ.

Ký hiệu **ĐX** chỉ phương án cần xác nhận ở §11. Khi một quy tắc mang ký hiệu này, các quyền, yêu cầu, sơ đồ và kịch bản sử dụng quy tắc đó cũng áp dụng có điều kiện. Các kịch bản là tiêu chí cho lần kiểm thử sau này.

## 1. Tổng quan dự án

CampusBook giúp sinh viên tìm giáo trình cũ đúng trường, ngành, môn học và ngân sách. Người bán có thể tận dụng sách đã học xong, theo dõi những ai muốn mua và tránh hẹn giao cùng một cuốn cho nhiều người. Người mua biết cuốn nào còn bán và xem lại kết quả đặt mua. Trao đổi sách là định hướng dài hạn, bản đầu tập trung vào mua bán trực tiếp.

Mục tiêu cuối tuần 6 là hai tài khoản đi được từ đăng sách đến hoàn tất đơn trên giao diện cơ bản. Tuần 7–8 dành cho kiểm thử, đo truy vấn, triển khai và hướng dẫn chạy. Một sinh viên có 10–12 giờ mỗi tuần (80–96 giờ), ưu tiên luồng chính, kiểm tra quyền và chống bán trùng để có thể trình diễn năng lực backend khi ứng tuyển thực tập.

Theo các mục 3–5 của kế hoạch, hệ thống dùng Java 21, Spring Boot, REST API và PostgreSQL chung theo kiến trúc Modular Monolith. Tài khoản cung cấp danh tính, bài đăng xác định chủ sách, đơn hàng điều phối giao dịch. Thiết kế chi tiết kiến trúc và dữ liệu thuộc [#2](https://github.com/hoangdang2004/campus-book/issues/2) và [#3](https://github.com/hoangdang2004/campus-book/issues/3).

## 2. Phạm vi sản phẩm

Các bảng bao gồm cả chức năng và điều kiện phát hành. Mức ưu tiên áp dụng trong phiên bản ghi ở từng dòng. Việc có thể làm sớm mục yêu thích hoặc CI khi còn thời gian không biến chúng thành điều kiện phát hành 1.0.

### 2.1. Phiên bản 1.0 — MVP

| Mã | Hạng mục | Kết quả cần có | Bản | Ưu tiên | Tác nhân |
|---|---|---|---|---|---|
| F01 | Đăng ký và đăng nhập | Tạo và truy cập tài khoản | 1.0 | Must Have | GUEST |
| F02 | Xác thực JWT | Xác định danh tính và quản lý phiên | 1.0 | Must Have | USER, ADMIN |
| F03 | Phân quyền | Kiểm tra vai trò và quyền trên tài nguyên | 1.0 | Must Have | Tất cả |
| F04 | Hồ sơ | Xem và sửa thông tin cá nhân | 1.0 | Must Have | USER, ADMIN |
| F05 | Bài đăng | Tạo, xem, sửa, xóa và theo dõi sách của mình | 1.0 | Must Have | USER, mọi vai trò chỉ xem phần công khai của người khác |
| F06 | Ảnh sách | Tải và xem nhiều ảnh theo bài đăng | 1.0 | Must Have | USER, người xem |
| F07 | Tra cứu | Tìm theo tên, lọc, sắp xếp và phân trang | 1.0 | Must Have | Tất cả |
| F08 | Đơn hàng | Đặt mua, xử lý, hết hạn và lưu lịch sử hai chiều | 1.0 | Must Have | USER, hệ thống |
| F09 | Đặt mua đồng thời | Giữ mỗi bản sách cho tối đa một đơn | 1.0 | Must Have | Người bán, hệ thống |
| F10 | Ngoại lệ toàn cục | Thống nhất phản hồi lỗi REST | 1.0 | Must Have | Bên gọi API |
| F11 | Swagger | Tra cứu hợp đồng API và lỗi | 1.0 | Must Have | Lập trình viên |
| F12 | Kiểm thử | Kiểm thử đơn vị và tích hợp, gồm sai quyền và cạnh tranh | 1.0 | Must Have | Lập trình viên |
| F13 | Docker Compose | Khởi chạy môi trường dữ liệu cục bộ | 1.0 | Must Have | Lập trình viên |
| F14 | Giao diện cơ bản | Thực hiện luồng hai tài khoản | 1.0 | Must Have | GUEST, USER |
| F15 | Triển khai | Có địa chỉ dùng thử | 1.0 | Must Have | Người dùng thử |
| F16 | README | Người khác tự chạy dự án theo hướng dẫn | 1.0 | Must Have | Người dùng thử |

### 2.2. Phiên bản 1.1 — Cải tiến

| Mã | Hạng mục | Phạm vi | Bản | Ưu tiên | Tác nhân |
|---|---|---|---|---|---|
| F17 | Redis | Lưu đệm dữ liệu đọc nhiều | 1.1 | Should Have | Hệ thống |
| F18 | OTP | Xác minh email | 1.1 | Should Have | Người đăng ký |
| F19 | Quên mật khẩu | Khôi phục quyền truy cập | 1.1 | Should Have | GUEST |
| F20 | Yêu thích | Lưu bài đăng để xem lại | 1.1 | Should Have | USER |
| F21 | Đánh giá | Người mua chấm 1–5 sao và nhận xét sau khi hoàn tất | 1.1 | Should Have | USER |
| F22 | Thông báo | Báo đơn mới, xác nhận và đánh dấu đã đọc | 1.1 | Should Have | USER |
| F23 | Trang quản trị | Quản lý tài khoản, bài đăng, danh mục, vi phạm và thống kê | 1.1 | Should Have | ADMIN |
| F24 | GitHub Actions | Tự động chạy kiểm thử | 1.1 | Should Have | Lập trình viên |
| F25 | Đo hiệu năng | So sánh tải và tối ưu chuyên sâu | 1.1 | Should Have | Lập trình viên |

### 2.3. Phiên bản 2.0 — Mở rộng dài hạn

| Mã | Hạng mục | Phạm vi | Bản | Ưu tiên | Tác nhân |
|---|---|---|---|---|---|
| F26 | Chat WebSocket | Nhắn tin trực tiếp và xem lịch sử | 2.0 | Could Have | USER |
| F27 | Gợi ý | Đề xuất sách phù hợp | 2.0 | Could Have | USER |
| F28 | Tìm kiếm toàn văn | Mở rộng khả năng truy vấn văn bản | 2.0 | Could Have | Người tra cứu |
| F29 | Prometheus và Grafana | Thu thập và hiển thị chỉ số | 2.0 | Could Have | Người vận hành |
| F30 | Giới hạn tần suất nâng cao | Kiểm soát lưu lượng API | 2.0 | Could Have | Hệ thống |
| F31 | Thanh toán sandbox | Mô phỏng thanh toán thử nghiệm | 2.0 | Could Have | Hai bên giao dịch |

### 2.4. Ngoài phạm vi MVP, chưa có mốc phát hành

| Mã | Hạng mục | Giới hạn | Bản | Ưu tiên trong MVP | Tác nhân |
|---|---|---|---|---|---|
| F32 | Thanh toán thật qua nền tảng | Không thu, giữ hoặc hoàn tiền | Chưa xếp | Won't Have | Hai bên |
| F33 | Đổi sách | Không ghép cặp trao đổi hiện vật | Chưa xếp | Won't Have | USER |
| F34 | Vận chuyển | Không đặt dịch vụ giao hàng | Chưa xếp | Won't Have | Hai bên |
| F35 | Báo cáo từ người dùng | Mục 2.6 có mô tả nhưng mục 9 chưa xếp riêng chức năng gửi báo cáo | Chưa xếp | Won't Have | USER |

## 3. Vai trò và phân quyền

GUEST là khách chưa xác thực. USER là người đã đăng nhập có quyền giao dịch. ADMIN là quản trị viên. Người mua và người bán là quan hệ với từng đơn. Máy chủ kiểm tra lần lượt danh tính, vai trò, quan hệ với tài nguyên và trạng thái hiện hành. Không tin mã chủ sở hữu do bên gọi tự khai.

Ma trận thể hiện quyền của từng vai trò riêng lẻ. Theo ĐX1, tài khoản có cả ADMIN và USER chỉ giao dịch theo quyền USER thông thường. Quyền công khai và phạm vi hồ sơ cũng theo ĐX1.

| Thao tác | GUEST | USER | ADMIN riêng lẻ |
|---|---|---|---|
| Xem danh sách, chi tiết công khai | Có | Có | Có |
| Tìm kiếm và lọc | Có | Có | Có |
| Đăng ký, đăng nhập | Có | Khi đã thoát phiên | Khi đã thoát phiên |
| Làm mới phiên, đăng xuất, sửa hồ sơ | Không | Của mình | Của mình |
| Tạo bài đăng | Không | Có | Không |
| Sửa nội dung, ảnh | Không | Chủ bài, theo ĐX2 | Không |
| Xóa hoặc ngừng bán | Không | Chủ bài, theo ĐX2 | Không |
| Sửa bài người khác | Không | Không | Không |
| Gửi yêu cầu mua | Không | Sách còn bán của người khác | Không |
| Xem đơn và lịch sử | Không | Người mua hoặc chủ bài của đơn | Không |
| Xác nhận đơn | Không | Chỉ chủ bài | Không |
| Từ chối đơn thủ công | Không | Chỉ chủ bài | Không |
| Hủy PENDING | Không | Chỉ người mua của đơn | Không |
| Hủy CONFIRMED | Không | Một trong hai bên trước giao sách (ĐX5) | Không |
| Hoàn tất | Không | Chỉ người bán sau giao sách (ĐX5) | Không |
| Kiểm duyệt bài vi phạm | Không | Không | Từ 1.1, đề xuất ẩn bài |
| Quản lý người dùng | Không | Không | Từ 1.1, có thể khóa tài khoản vi phạm |

Kiểm duyệt không cấp quyền sửa nội dung thay chủ bài hoặc quyết định đơn thay hai bên. Hệ thống tự xử lý hết hạn và kết quả cạnh tranh theo §6, không có vai trò đăng nhập tương ứng.

## 4. Yêu cầu chức năng

Các hàng bên dưới mô tả kết quả quan sát được của F01–F09 và F14. Điều kiện phát hành kỹ thuật nằm ở §8. Quy tắc lỗi chung áp dụng cho mọi thao tác theo NFR-006. Không có chức năng quản trị riêng của F23 trong MVP.

### 4.1. Tài khoản và hồ sơ

| Mã và tên | Tác nhân và điều kiện | Mục đích và xử lý chính | Kết quả | Ngoại lệ | Quy tắc |
|---|---|---|---|---|---|
| FR-AUTH-001 Đăng ký | GUEST, có email (ĐX1) | Kiểm tra email, mật khẩu và tạo tài khoản thường | Có thể đăng nhập với USER | Email trùng hoặc tự cấp ADMIN thì từ chối | BR-001 |
| FR-AUTH-002 Đăng nhập | GUEST có tài khoản | Đối chiếu thông tin đăng nhập và cấp access token JWT cùng refresh token | Phiên nhận đúng danh tính và vai trò | Sai thông tin thì không cấp token | BR-001 |
| FR-AUTH-003 Quản lý phiên | USER hoặc ADMIN có phiên | Kiểm tra JWT với thao tác được bảo vệ, làm mới bằng refresh token hợp lệ hoặc đăng xuất | Có access token mới hoặc chấm dứt khả năng làm mới phiên đã thoát | Token hết hạn hoặc bị thu hồi không dùng được cho chức năng tương ứng | BR-001 |
| FR-USER-001 Hồ sơ | USER hoặc ADMIN đã xác thực | Xem và cập nhật tên hiển thị, trường, ngành của mình (ĐX1) | Đọc lại thấy dữ liệu mới | Sai chủ, đổi vai trò hoặc dữ liệu sai thì giữ nguyên | BR-001 |

### 4.2. Bài đăng và tra cứu

| Mã và tên | Tác nhân và điều kiện | Mục đích và xử lý chính | Kết quả | Ngoại lệ | Quy tắc |
|---|---|---|---|---|---|
| FR-BOOK-001 Đăng bán | USER có một bản sách | Nhập tên, trường, ngành, môn, danh mục, giá VND và tình trạng theo ĐX2 | Bài đang bán gắn với tài khoản tạo | Thiếu dữ liệu bắt buộc hoặc giá âm thì không tạo | BR-002, BR-005 |
| FR-BOOK-002 Xem bài | Mọi vai trò với bài công khai, USER với bài của mình | Xem chi tiết gồm ảnh, giá, người bán, thông tin học tập và khả dụng. Chủ bài xem danh sách cá nhân | Hiển thị đúng bản sách và trạng thái | Bài không còn bán không hiện công khai | BR-002, BR-005 |
| FR-BOOK-003 Sửa và gỡ bài | USER là chủ, bài được phép thay đổi | Cập nhật dữ liệu hoặc gỡ khỏi danh sách công khai | Lưu thay đổi, giữ lịch sử đơn | Sai chủ hoặc còn đơn hoạt động thì từ chối | BR-002, BR-013 |
| FR-BOOK-004 Quản lý ảnh | Chủ bài có quyền sửa | Kiểm tra và gắn nhiều ảnh vào đúng bài | Xem được ảnh trong chi tiết | Tệp sai loại hoặc quá giới hạn không được gắn | BR-002, BR-013 |
| FR-SEARCH-001 Tìm sách | Mọi vai trò, có thể bỏ trống bộ lọc | Tìm theo tên, kết hợp trường, ngành, môn và khoảng giá kể cả hai đầu. Sắp theo giá hoặc ngày đăng, trả từng trang | Chỉ trả sách còn bán khớp tất cả điều kiện, không khớp trả trang rỗng | Giá dưới lớn hơn giá trên hoặc trang sai thì báo lỗi | BR-005 |

### 4.3. Đơn hàng

| Mã và tên | Tác nhân và điều kiện | Mục đích và xử lý chính | Kết quả | Ngoại lệ | Quy tắc |
|---|---|---|---|---|---|
| FR-ORDER-001 Đặt mua | USER khác chủ, sách còn bán | Kiểm tra yêu cầu trùng, tạo đơn gắn người mua, bài, thời điểm tạo và hạn | PENDING, chưa giữ sách | Tự mua, trùng hoặc sách không còn bán thì không tạo | BR-003, BR-004, BR-005, BR-006 |
| FR-ORDER-002 Tra cứu đơn | USER là một bên | Xem danh sách mua, bán và chi tiết gồm mã đơn, bài, hai bên, trạng thái, thời điểm và hạn chờ | Xem được cả đơn bị từ chối, hủy, hết hạn và hoàn tất | Người ngoài không đọc được | BR-003 |
| FR-ORDER-003 Xét yêu cầu | Chủ bài, đơn PENDING còn hạn | Chọn xác nhận và giữ sách nguyên tử hoặc từ chối riêng đơn | CONFIRMED hoặc REJECTED theo §6 | Sai quyền, mất lượt hoặc quá hạn thì không giữ sách | BR-007, BR-008, BR-010 |
| FR-ORDER-004 Hủy | Người mua khi chờ hoặc một bên trước khi giao theo ĐX5 | Kiểm tra trạng thái và hủy đúng đơn | CANCELLED, giải phóng sách nếu đơn đang giữ | Sai người, đã giao hoặc đã kết thúc thì không hủy | BR-009, BR-012 |
| FR-ORDER-005 Hết hạn | Hệ thống, đơn còn chờ đến hạn | Tự động kết thúc yêu cầu quá hạn | EXPIRED, vẫn thấy trong lịch sử | Bỏ qua đơn đã rời PENDING | BR-010 |
| FR-ORDER-006 Hoàn tất | Người bán đã giao sách của đơn CONFIRMED (ĐX5) | Xác nhận đã giao, ghi nhận kết quả đơn và sách cùng lúc | COMPLETED, sách đã bán | Sai người hoặc sai trạng thái thì không hoàn tất | BR-011, BR-012, BR-014 |

## 5. Quy trình nghiệp vụ

### 5.1. Giao dịch thành công

A và B là hai tài khoản USER khác nhau. Hành vi tại bước 8–10 áp dụng ĐX5 và ĐX6.

| Bước và tác nhân | Điều kiện | Hành động | Hệ thống và kết quả | Trường hợp thất bại |
|---|---|---|---|---|
| 1. A | Đã đăng nhập | Đăng sách kèm ảnh và giá | Gắn A làm chủ, mở bán | Dữ liệu sai thì không tạo, ảnh lỗi thì không gắn |
| 2. B | Có sách đang bán | Nhập tên và bộ lọc | Trả trang kết quả phù hợp | Bộ lọc sai hoặc không có kết quả |
| 3. B | Chọn được bài | Mở chi tiết | Hiện giá, tình trạng và khả dụng hiện tại | Bài đã gỡ hoặc vừa được giữ nên không còn công khai |
| 4. B | Đã đăng nhập, khác A | Gửi yêu cầu mua | Kiểm tra quyền, bài và yêu cầu trùng | Phiên hết hạn, tự mua, trùng hoặc sách không còn |
| 5. Hệ thống | Kiểm tra vẫn đúng khi ghi | Ghi đơn và hạn chờ | Trả mã đơn PENDING, sách vẫn đang bán | Ghi lỗi thì không tạo đơn dở dang |
| 6. A | Sở hữu bài | Xem danh sách và mở yêu cầu | Trả đúng người mua và trạng thái | Không phải chủ bài thì từ chối truy cập danh sách bán. Với đơn hết hạn, chủ bài chỉ đọc lịch sử |
| 7. A | PENDING còn hạn, sách còn bán | Xác nhận, hoặc từ chối theo §5.3 | Giữ sách cho đơn CONFIRMED, xử lý đơn khác theo ĐX4 | Đơn đã hủy hoặc một xác nhận khác thắng |
| 8. A và B | CONFIRMED | Tự hẹn địa điểm, thời gian và cách trả tiền | Đơn vẫn giữ sách, hệ thống không thu tiền | Không thỏa thuận được thì hủy trước khi giao |
| 9. A và B | Gặp mặt, đơn vẫn được giữ | A giao sách, B nhận và thanh toán theo thỏa thuận | Đơn vẫn CONFIRMED đến khi ghi nhận | Chưa giao thì không hoàn tất |
| 10. A | Đã giao đúng sách | Xác nhận đã giao | COMPLETED và sách đã bán, hai bên xem được lịch sử | Ghi lỗi thì giữ trạng thái trước đó, đọc lại trước khi thử lại |

### 5.2. Sơ đồ trình tự

```mermaid
sequenceDiagram
    actor A as A (người bán)
    participant S as CampusBook
    actor B as B (người mua)
    A->>S: Đăng sách
    S-->>A: Bài đang bán
    B->>S: Tìm và lọc sách
    S-->>B: Danh sách phù hợp
    B->>S: Xem chi tiết
    S-->>B: Sách còn bán
    B->>S: Gửi yêu cầu mua
    S->>S: Kiểm tra và tạo đơn
    S-->>B: PENDING
    A->>S: Xem yêu cầu trên bài của mình
    S-->>A: Đơn của B
    A->>S: Xác nhận đơn của B
    S->>S: Giữ sách và xử lý các đơn cạnh tranh
    S-->>A: CONFIRMED
    B->>S: Xem đơn mua
    S-->>B: CONFIRMED
    B->>A: Thỏa thuận giao nhận và thanh toán ngoài hệ thống
    A->>B: Giao sách
    B->>A: Thanh toán trực tiếp
    A->>S: Xác nhận đã giao
    S-->>A: COMPLETED và sách đã bán
    B->>S: Xem lịch sử
    S-->>B: COMPLETED
```

### 5.3. Các nhánh thay thế

- **Từ chối.** Ở bước 7, A từ chối đơn của B. Chỉ đơn đó thành REJECTED, các yêu cầu còn hạn khác vẫn có thể được chọn.
- **Rút yêu cầu.** Trước khi A quyết định, B hủy đơn còn hạn của mình. A không thể xác nhận từ màn hình cũ.
- **Quá hạn.** Đến hạn mà chưa có quyết định, hệ thống chuyển sang EXPIRED kể cả khi A vừa mở chi tiết.
- **Hủy sau xác nhận.** Nếu không thể giao, một trong hai bên hủy trước khi giao. Sách mở bán lại, các đơn đã kết thúc không tự khôi phục.
- **Mất khả dụng.** Nếu sách đã gỡ, được giữ hoặc đã bán sau bước 3, bước 4–5 từ chối tạo đơn. B cần tải lại thông tin.
- **Nhiều người mua.** B và C có thể cùng chờ. Khi A chọn B, hệ thống từ chối các đơn còn chờ khác theo ĐX4. Nếu hai thao tác đến đồng thời, áp dụng BR-007.

## 6. Vòng đời đơn hàng

### 6.1. Ý nghĩa trạng thái

Sơ đồ trang 3 của kế hoạch xác nhận sáu chuyển trạng thái giữa các trạng thái dưới đây. Gặp mặt và giao sách là sự kiện thực tế trong CONFIRMED. ĐX3–ĐX5 bổ sung thời hạn, tác động liên đơn và người có quyền sau khi giữ sách.

| Trạng thái | Ý nghĩa và điều kiện vào | Tác nhân và hành động tiếp theo | Kết thúc |
|---|---|---|---|
| PENDING | Yêu cầu hợp lệ vừa tạo, chưa giữ sách | Chủ bài chọn hoặc từ chối, người mua rút, hệ thống xử lý hạn và cạnh tranh | Không |
| CONFIRMED | Chủ bài đã chọn đơn, sách được giữ riêng | Hai bên hẹn giao, một bên hủy trước khi giao hoặc người bán hoàn tất sau khi giao | Không |
| REJECTED | Chủ bài từ chối hoặc đã chọn đơn khác (ĐX4) | Hai bên chỉ xem lịch sử | Có |
| EXPIRED | Đơn chờ đã đến hạn | Hai bên chỉ xem lịch sử | Có |
| CANCELLED | Người có quyền hủy khi còn chờ hoặc đang giữ | Hai bên chỉ xem lịch sử | Có |
| COMPLETED | Đã giao sách và ghi nhận hoàn tất | Hai bên chỉ xem lịch sử | Có |

### 6.2. Bảng chuyển trạng thái

Quy ước lỗi đề xuất (ĐX7) áp dụng từng hàng. Thiếu xác thực trả 401, sai quyền trả 403. Cột cuối mô tả lỗi nghiệp vụ của tác nhân có quyền. Hệ thống không thực hiện chuyển sai, không ghi đè kết quả đã có.

| Từ | Đến | Sự kiện | Tác nhân | Điều kiện tại thời điểm quyết định | Tác động cùng giao dịch | Nếu không hợp lệ |
|---|---|---|---|---|---|---|
| Chưa có | PENDING | Đặt mua | USER mua | Khác chủ, còn bán, không trùng | Tạo đơn và hạn, không giữ sách | Tự mua 403, trùng hoặc mất khả dụng 409 |
| PENDING | CONFIRMED | Chọn đơn | Chủ bài | Chưa đến hạn, còn bán, chưa có đơn giữ | Giữ bản sách, xử lý các đơn chờ khác theo ĐX4 | 409, không giữ thêm |
| PENDING | REJECTED | Từ chối | Chủ bài | Còn hạn, chưa được chọn | Kết thúc riêng đơn, không đổi sách | 409, giữ kết quả hiện hành |
| PENDING | REJECTED | Chủ bài chọn đơn khác (ĐX4) | Hệ thống theo quyết định của chủ bài | Cùng bản, đơn khác thắng, đơn này còn hạn | Ghi lý do bị loại, không giải phóng sách | Bỏ qua đơn đã kết thúc, đơn quá hạn xử lý theo BR-010 |
| PENDING | EXPIRED | Đến hạn | Hệ thống | Vẫn chờ, thời điểm hiện tại từ hạn trở đi | Kết thúc đơn, không đổi sách | Bỏ qua nếu chưa đến hạn hoặc đã đổi trạng thái |
| PENDING | CANCELLED | Rút yêu cầu | Người mua của đơn | Còn hạn, vẫn chờ | Chỉ kết thúc đơn này | 409 nếu trạng thái đã đổi, không tự chuyển sang hủy đơn đã xác nhận |
| CONFIRMED | COMPLETED | Khai báo đã giao | Chủ bài (ĐX5) | Đơn đang giữ đúng sách, người bán xác nhận bàn giao | Đánh dấu đã bán, chặn bán tiếp | 409 nếu không còn giữ, thiếu khai báo trả 400 |
| CONFIRMED | CANCELLED | Hủy giao dịch | Người mua hoặc chủ bài (ĐX5) | Đơn đang giữ đúng sách, bên hủy khai báo chưa giao | Bỏ giữ và mở bán lại, giữ nguyên các đơn đã kết thúc | 409 nếu đã kết thúc, thiếu khai báo trả 400 |

Cấm mọi cặp ngoài bảng, kể cả tự chuyển về chính nó. Cụ thể, PENDING không đi thẳng đến COMPLETED. CONFIRMED không quay về PENDING, không chuyển sang REJECTED hay EXPIRED. Không mở lại, sửa hoặc chuyển tiếp bất kỳ đơn kết thúc nào. Không có thao tác đặt trạng thái tùy ý, kể cả với ADMIN.

### 6.3. Sơ đồ trạng thái

```mermaid
stateDiagram-v2
    [*] --> PENDING : Người mua đặt sách
    PENDING --> CONFIRMED : Chủ bài chọn đơn
    PENDING --> REJECTED : Chủ bài từ chối hoặc chọn đơn khác
    PENDING --> EXPIRED : Hệ thống xử lý đến hạn
    PENDING --> CANCELLED : Người mua rút yêu cầu
    CONFIRMED --> CANCELLED : Một bên hủy trước khi giao
    CONFIRMED --> COMPLETED : Người bán xác nhận đã giao
    REJECTED --> [*]
    EXPIRED --> [*]
    CANCELLED --> [*]
    COMPLETED --> [*]
```

## 7. Quy tắc nghiệp vụ

| Mã | Quy tắc có thể kiểm tra |
|---|---|
| BR-001 | Lấy danh tính từ phiên hợp lệ. Đăng ký thông thường chỉ cấp USER. Chỉ sửa hồ sơ của mình, không tự cấp quyền qua hồ sơ (ĐX1). |
| BR-002 | Mỗi bài thuộc một người bán cố định. Chỉ người đó được sửa, thay ảnh hoặc gỡ bài theo BR-013. |
| BR-003 | Mỗi đơn thuộc một người mua và một bài. Người bán là chủ bài. Chỉ hai bên được đọc đơn (ĐX1). Chỉ chủ bài được xác nhận hoặc từ chối thủ công. |
| BR-004 | Người mua phải khác chủ bài. Cấm tự mua kể cả khi tài khoản có ADMIN. |
| BR-005 | Theo ĐX2, một bài đại diện một bản vật lý. Chỉ sách đang bán mới nhận đơn. Nhiều người có thể cùng chờ. Các bản cùng tên được xử lý độc lập. |
| BR-006 | Theo ĐX3, mỗi cặp người mua và bản sách có tối đa một đơn hoạt động (PENDING còn hạn hoặc CONFIRMED), kể cả khi gửi song song. Chỉ được gửi đơn mới khi đơn cũ đã kết thúc và sách còn bán. |
| BR-007 | Mỗi bản sách có tối đa một đơn CONFIRMED tại mọi thời điểm. Chỉ xác nhận đơn đang chờ còn hạn khi sách đang bán. Quyết định đơn, giữ sách và xử lý đơn cạnh tranh là một thay đổi nguyên tử. |
| BR-008 | Từ chối thủ công không ảnh hưởng đơn khác. Khi xác nhận thành công, tự chuyển mọi đơn chờ còn hạn khác của cùng bản sang REJECTED, phân biệt lý do với từ chối thủ công (ĐX4). |
| BR-009 | Người mua được rút đơn chờ của mình. Sau xác nhận, một trong hai bên được hủy trước khi giao, trả sách về đang bán mà không khôi phục đơn khác (ĐX5). |
| BR-010 | Hệ thống tự chuyển đơn chờ quá hạn sang EXPIRED. Theo ĐX3, hạn bằng lúc tạo cộng 24 giờ. Từ đúng mốc này, hết hạn có ưu tiên trước xác nhận, từ chối hoặc rút đơn, kể cả khi tác vụ nền chạy trễ. Không áp dụng hạn chờ cho CONFIRMED. |
| BR-011 | Theo ĐX5, chỉ cần người bán xác nhận đã giao một lần. COMPLETED luôn đi cùng sách đã bán. Không được mở bán lại bản này, kể cả bằng cách sửa bài. MVP không có quy trình đăng bán lại. |
| BR-012 | Chỉ chấp nhận sự kiện đúng nguồn và đích tại §6.2. Đơn kết thúc chỉ đọc. Khi thao tác cạnh tranh, kiểm tra lại trạng thái nguồn, không diễn giải lại ý định cũ. |
| BR-013 | Theo ĐX2, chỉ cho sửa hoặc gỡ khi đang bán và không có đơn hoạt động. Gỡ bài làm sách ngừng bán và giữ lịch sử. Không cho sửa trạng thái giữ hoặc đã bán bằng thao tác cập nhật bài. |
| BR-014 | Hai bên tự thỏa thuận và thanh toán ngoài CampusBook. Hoàn tất ghi nhận giao sách, không chứng minh việc chuyển tiền. |

**Khi hai xác nhận đến đồng thời.** Giả sử cả hai đơn của cùng bản đều còn hạn. Nếu quá trình xử lý thành công, chỉ một thao tác được báo thành công. Thao tác kia nhận xung đột và đọc lại kết quả. Không cam kết thứ tự thắng. Không được lộ trạng thái trung gian như đã giữ sách nhưng chưa có đơn tương ứng. Nếu ghi lỗi giữa chừng, toàn bộ thay đổi của lần xác nhận đó bị hủy. Nếu mọi lần đều lỗi thì có thể không có đơn thắng.

Cùng nguyên tắc áp dụng cho đặt mua đồng thời với gỡ bài, tạo đơn đồng thời với giữ sách và hủy đồng thời với hoàn tất. Kết quả phải tương đương với một thứ tự xử lý hợp lệ. Không được để sót đơn chờ trên sách đã giữ hoặc đã bán. Đơn quá hạn được tính là hết hạn khi xét điều kiện, độc lập với lịch chạy nền.

## 8. Yêu cầu phi chức năng

Đây là tiêu chí kiểm tra cho bản 1.0. Các chi tiết kỹ thuật chưa có trong kế hoạch là đề xuất theo ĐX7.

| Mã | Thuộc tính | Cách kiểm chứng |
|---|---|---|
| NFR-001 | Bảo mật | Mật khẩu được băm BCrypt. Không trả mật khẩu hoặc giá trị băm. Từ chối JWT sai hoặc hết hạn, không cho dùng lại refresh token đã thu hồi. Kiểm tra giới hạn thử đăng nhập cơ bản theo cấu hình. |
| NFR-002 | Phân quyền | Gọi REST trực tiếp với mã bài hoặc đơn của người khác vẫn bị kiểm tra theo §3, kể cả khi giao diện ẩn nút. |
| NFR-003 | Toàn vẹn | Truy ngược được từ đơn đến người mua, bài và chủ bài sau khi gỡ. Không có đơn mồ côi, đơn tự mua hoặc hai đơn giữ cùng bản. |
| NFR-004 | Nhất quán giao dịch | Đối chiếu phản hồi và dữ liệu đã lưu sau các thao tác song song và sau lỗi giữa chừng theo BR-007, BR-012. |
| NFR-005 | Đầu vào | Kiểm tra trường bắt buộc, giá, tham chiếu danh mục, phân trang, loại và kích thước ảnh ở máy chủ. Dữ liệu sai không làm thay đổi tài nguyên. |
| NFR-006 | Lỗi | Xử lý tập trung, trả mã lỗi và thông báo nhất quán, không lộ chi tiết nội bộ. Đề xuất 400 cho dữ liệu sai, 401 cho thiếu hoặc sai xác thực, 403 cho sai quyền, 404 cho tài nguyên không tìm thấy, 409 cho xung đột nghiệp vụ. |
| NFR-007 | Bảo trì | Tách trách nhiệm tài khoản, bài đăng và đơn. Swagger mô tả đầu vào, quyền, kết quả và lỗi. Một người khác chạy được môi trường theo README và Docker Compose, truy cập được bản triển khai. |
| NFR-008 | Kiểm thử | Có thể tái tạo thời điểm sát hạn, hai tài khoản và nhiều yêu cầu cạnh tranh bằng kiểm thử đơn vị và tích hợp. Đối chiếu cả dữ liệu và phản hồi. |
| NFR-009 | Hiệu năng | Phân trang có giới hạn cấu hình và thứ tự ổn định khi trùng giá hoặc ngày. Không tải toàn bộ danh sách để trả một trang. Tuần 7 ghi nhận thời gian và số truy vấn trên cùng bộ dữ liệu, chưa đặt ngưỡng khi chưa đo. |
| NFR-010 | Truy vết | Với thao tác đổi đơn, ghi thời điểm, tác nhân hoặc hệ thống, mã đơn và bài, trạng thái trước và sau, kết quả và lý do lỗi. Không ghi mật khẩu, token hoặc thông tin liên hệ riêng vào nhật ký. |

## 9. Kịch bản nghiệm thu

Ba hàng đầu kiểm tra trực tiếp tiêu chí Issue #1. Các hàng còn lại cụ thể hóa kiểm thử dự kiến. Mã HTTP và kết quả phụ thuộc ĐX được dùng làm mặc định để rà soát.

| Mã và tình huống | Given — Điều kiện ban đầu | When — Hành động | Then — Kết quả mong đợi |
|---|---|---|---|
| AC-001 Giao dịch hai tài khoản | A sở hữu sách đang bán, B là USER khác đã đăng nhập | B đặt, A xác nhận, hai bên gặp và tự thanh toán, A giao sách rồi ghi nhận hoàn tất | B tạo PENDING, chỉ A xác nhận thành CONFIRMED và hoàn tất thành COMPLETED. Hai bên thấy lịch sử, bản đã bán không nhận đơn mới |
| AC-002 Sửa bài người khác | A sở hữu bài đang bán, B đã đăng nhập và không sở hữu bài | B gọi API sửa giá bài của A | 403 Forbidden, đọc lại thấy toàn bộ bài không đổi |
| AC-003 Cạnh tranh cùng bản | Một bản đang bán, B và C có đơn PENDING còn hạn | A chọn một đơn hoặc gửi đồng thời hai xác nhận, không có lỗi hạ tầng | Đúng một đơn CONFIRMED, sách giữ cho đơn đó, đơn còn lại REJECTED theo ĐX4. Xác nhận tiếp trả 409 cả khi giữ và sau khi bán. Dữ liệu lưu khớp phản hồi, không bán trùng |
| AC-004 Chưa đăng nhập | Khách thấy sách còn bán | Gửi yêu cầu không kèm phiên | 401, không có đơn mới |
| AC-005 Tự mua | A là chủ sách | A gửi mua sách của mình | 403, không tạo đơn |
| AC-006 Duyệt sai quyền | B đặt sách của A, C không tham gia | B tự xác nhận hoặc C cố xác nhận hay từ chối | Từng thao tác trả 403, đơn vẫn PENDING |
| AC-007 Bỏ qua xác nhận | B có đơn PENDING còn hạn | A yêu cầu hoàn tất ngay | 409, đơn vẫn chờ, sách chưa bán |
| AC-008 Trùng yêu cầu | B chưa có đơn, bài của A còn bán | B gửi hai lần liên tiếp hoặc song song | Chỉ một PENDING được tạo, lần kia trả 409 |
| AC-009 Sách không khả dụng | B đã giữ sách của A hoặc A đã bán sách qua đơn đó | C gửi yêu cầu từ trang cũ | 409, không có đơn mới, sách không đổi |
| AC-010 Hủy sau hoàn tất | Đơn của B đã COMPLETED | A hoặc B cố hủy | 409, đơn không đổi, sách vẫn đã bán |
| AC-011 Xác nhận quá hạn | Đơn B vừa đến hạn nhưng tác vụ nền chưa chạy, hoặc đã EXPIRED | A xác nhận | 409, không giữ sách. Hệ thống ghi EXPIRED, xử lý lại không thay đổi kết quả |
| AC-012 Từ chối | B và C đang chờ cùng bản | A từ chối B | B thấy REJECTED trong lịch sử, C vẫn chờ, sách còn bán |
| AC-013 Rút yêu cầu | Đơn B còn chờ và còn hạn | B hủy rồi A xác nhận từ màn hình cũ | CANCELLED, xác nhận trả 409, sách còn bán |
| AC-014 Hủy khi giữ | B đã được chọn, C bị từ chối, chưa giao | Thử riêng từng trường hợp A hoặc B hủy rồi C đặt lại | Đơn B thành CANCELLED, mở bán lại, đơn cũ C vẫn REJECTED, đơn mới C là PENDING |
| AC-015 Hoàn tất sai quyền | A đã xác nhận đơn B | B đánh dấu hoàn tất | 403 theo ĐX5, sách vẫn giữ cho B |
| AC-016 Lỗi giữa chừng | Hai đơn hợp lệ đang chờ | Phát sinh lỗi ghi trong lần xác nhận duy nhất | Không báo thành công, cả hai vẫn chờ, sách chưa bị giữ |
| AC-017 Quyền quản trị | ADMIN không tham gia đơn của A và B | Đọc đơn, sửa bài hoặc duyệt thay A | Mỗi thao tác trả 403, bài và đơn không đổi |
| AC-018 Tài khoản | Khách có email chưa dùng | Đăng ký, đăng nhập, sửa hồ sơ mình, làm mới rồi đăng xuất | Nhận USER, đọc lại đúng hồ sơ, refresh token của phiên đã thoát bị từ chối. Đăng ký trùng không tạo tài khoản thứ hai |
| AC-019 Tra cứu mẫu | A đăng Giáo trình Cấu trúc dữ liệu và Giải thuật, Đại học Công nghệ, ngành Công nghệ thông tin, môn Cấu trúc dữ liệu và Giải thuật, giá 50.000 đồng, hai ảnh | Khách tìm theo tên và các thuộc tính trên, giá tối đa 60.000 đồng, sắp giá tăng, mở chi tiết | Bài nằm trong tập kết quả phân trang đúng thứ tự, hiện đủ hai ảnh. Hạ trần xuống 49.000 đồng thì bài biến mất |
| AC-020 Quản lý bài | A có bài đang bán chưa có đơn | A sửa giá, thử tải ảnh sai loại, B đặt mua rồi A thử gỡ. Sau khi B rút, A gỡ lại | Giá mới được lưu, ảnh sai bị loại, lần gỡ đầu trả 409, lần sau thành công. Bài biến mất khỏi tìm kiếm, lịch sử vẫn còn |
| AC-021 Xung đột kết thúc | Một đơn đang giữ sách | Hai yêu cầu hợp lệ về hình thức để hủy và hoàn tất đến đồng thời | Chỉ một thay đổi thành công, yêu cầu kia nhận 409. Kết quả chỉ có thể là CANCELLED với sách mở bán hoặc COMPLETED với sách đã bán |

Theo kế hoạch §6.1, khi triển khai cần lặp AC-003 với 100 người mua khác nhau, 100 đơn còn hạn của cùng bản và 100 yêu cầu xác nhận đồng thời từ chủ bài. Nếu không có lỗi hạ tầng, đối chiếu đúng một phản hồi thành công, một đơn giữ sách và 99 đơn bị từ chối theo ĐX4. Đây là quy mô tình huống kiểm thử, không phải cam kết thông lượng.

## 10. Ma trận truy xuất yêu cầu

Mỗi dòng nối một mục công việc hoặc tiêu chí của Issue #1 với đặc tả và cách kiểm tra. Các dải mã bao gồm cả hai đầu.

| Nội dung Issue #1 | Yêu cầu chức năng | Quy tắc | Kịch bản | Mục |
|---|---|---|---|---|
| 1. Ghi phạm vi 1.0, tách 1.1 và 2.0 | FR-AUTH-001 đến FR-AUTH-003, FR-USER-001, FR-BOOK-001 đến FR-BOOK-004, FR-SEARCH-001, FR-ORDER-001 đến FR-ORDER-006 | BR-001 đến BR-014 | AC-001, AC-003, AC-018 đến AC-020, rà soát F01 đến F35 với mục 9 kế hoạch | §1, §2, §4, §8 |
| 2. Khách, USER, ADMIN, quyền sửa và xác nhận | FR-AUTH-001 đến FR-AUTH-003, FR-USER-001, FR-BOOK-003, FR-BOOK-004, FR-ORDER-001 đến FR-ORDER-004, FR-ORDER-006 | BR-001 đến BR-004, BR-009, BR-011, BR-013 | AC-002, AC-004 đến AC-006, AC-015, AC-017, AC-018, AC-020 | §3, §4, §7 |
| 3. Đăng, tìm, đặt, giao, hoàn tất và tự thanh toán | FR-BOOK-001, FR-BOOK-002, FR-BOOK-004, FR-SEARCH-001, FR-ORDER-001 đến FR-ORDER-006 | BR-002 đến BR-014 | AC-001, AC-003, AC-008, AC-009, AC-012 đến AC-014, AC-019 | §4, §5, §7 |
| 4. Bảng chuyển sáu trạng thái | FR-ORDER-001 đến FR-ORDER-006 | BR-003, BR-005 đến BR-012 | AC-001, AC-003, AC-007, AC-010 đến AC-016, AC-021 | §6, §7, §9 |
| Nghiệm thu giao dịch hai tài khoản | FR-BOOK-001, FR-BOOK-002, FR-SEARCH-001, FR-ORDER-001 đến FR-ORDER-003, FR-ORDER-006 | BR-002 đến BR-005, BR-007, BR-011, BR-014 | AC-001 | §5, §6, §9 |
| Nghiệm thu chống sửa bài người khác | FR-BOOK-003 | BR-002, BR-013 | AC-002 | §3, §4.2, §9 |
| Nghiệm thu nhiều đơn chờ, một xác nhận | FR-ORDER-001, FR-ORDER-003 | BR-005 đến BR-008, BR-012 | AC-003, AC-016 | §6.2, §7, §8, §9 |

## 11. Giả định, quyết định đề xuất và vấn đề chưa chốt

**Đã có căn cứ.** Issue #1 và các mục 2.4, 6.1 và 9 của kế hoạch xác định phạm vi phát hành, vai trò, giao dịch hai tài khoản, thanh toán trực tiếp, nhiều yêu cầu chờ nhưng chỉ một xác nhận trên mỗi bản, hết hạn tự động và lịch sử. Sơ đồ trang 3 xác định các hướng chuyển, bao gồm người mua rút yêu cầu đang chờ và hủy sau xác nhận. Yêu cầu phân tích bổ sung cấm tự mua, vượt quyền chủ bài, mở lại đơn kết thúc và bán lại bản đã hoàn tất.

**Giả định vận hành.** Người bán khai báo trung thực mỗi bản vật lý một lần. Hệ thống phân biệt bản qua bài đăng, không thể phát hiện chắc chắn cùng cuốn được đăng thành hai bài độc lập. Hai bên khai báo trung thực việc đã giao hay chưa. MVP không kiểm chứng sự kiện ngoài đời và không phân xử tranh chấp. Dữ liệu trường, ngành, môn và danh mục đã có để chọn khi thử nghiệm.

**Các quyết định dưới đây cần người phát triển xác nhận.** Mỗi dòng nêu mặc định dùng trong tài liệu và tác động nếu thay đổi.

| Mã | Câu hỏi còn mở | Mặc định đề xuất và lý do | Ảnh hưởng |
|---|---|---|---|
| ĐX1 | Khách xem gì, ADMIN có quyền nào, hồ sơ chứa gì? | Cho xem bài đang bán và tìm kiếm công khai. Dùng email duy nhất để đăng ký USER. Hồ sơ riêng gồm tên hiển thị, trường, ngành. Chỉ công khai tên hiển thị của chủ bài trong thông tin cá nhân. ADMIN cần thêm USER để giao dịch. Chỉ hai bên xem đơn | Chính sách đọc, dữ liệu cá nhân, phân quyền và các ca sai quyền |
| ĐX2 | Biểu diễn bản sách và hạn chế sửa thế nào? | Một bài cho một bản. Bắt buộc các trường ở FR-BOOK-001, giá nguyên VND không âm, ảnh tùy chọn. Dùng danh mục có sẵn theo tuần 3. Bốn tình trạng khả dụng gồm đang bán, đang giữ, đã bán, ngừng bán. Chỉ sửa hoặc gỡ khi đang bán và không có đơn hoạt động để tránh thay đổi điều kiện giữa chừng | Nhận diện bản, lưu lịch sử, điều kiện sửa và tìm kiếm. Cách lưu ngành thuộc #3 |
| ĐX3 | Chờ bao lâu, có được gửi lại không? | Chờ 24 giờ theo đồng hồ máy chủ, một đơn hoạt động mỗi người mua trên mỗi bản. Cho tạo đơn mới sau khi đơn cũ kết thúc nếu còn bán. Không tự hết hạn sau xác nhận | Dữ liệu thời gian, tác vụ nền, kiểm tra trùng. Đơn đã giữ có thể tồn tại lâu nếu hai bên không xử lý |
| ĐX4 | Xử lý người mua còn chờ thế nào? | Tự từ chối đơn còn hạn khác trong cùng lần xác nhận để người mua không phải chờ vô ích. Không phục hồi khi hủy, cần đặt lại | Phạm vi giao dịch, lý do từ chối, lịch sử và kết quả kiểm thử đồng thời |
| ĐX5 | Ai được hủy hoặc hoàn tất sau xác nhận? | Một trong hai bên có thể khai báo chưa giao và hủy để mở bán lại. Chỉ người bán khai báo đã giao để hoàn tất, không cần xác nhận thứ hai. Nên ghi nhận ngay khi bàn giao | Quyền thao tác, thời điểm giải phóng sách và nguy cơ khai báo sai giữa lúc giao và ghi nhận |
| ĐX6 | Hai bên liên lạc thế nào trước khi có chat? | Khi thử nghiệm, hai sinh viên đã có kênh liên lạc ngoài ứng dụng. Không tự công bố email hoặc số điện thoại. Cần chốt kênh liên hệ có sự đồng ý trước khi cho người lạ giao dịch | Khả năng hẹn gặp khi triển khai công khai và quyền riêng tư |
| ĐX7 | Dùng quy ước API và giới hạn vận hành nào? | Dùng mã lỗi ở NFR-006, ghi nhật ký theo NFR-010, cấu hình giới hạn trang, ảnh và đăng nhập theo môi trường. Chốt giá trị trước khi kiểm thử biên | Hợp đồng REST, cấu hình và dữ liệu kiểm thử |

Việc rà soát tài liệu không thay thế phê duyệt các đề xuất hoặc kiểm thử ứng dụng trước khi phát hành.
