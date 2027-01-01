# CampusBook — Yêu cầu và phạm vi MVP

**W1-01 · Đặc tả nghiệp vụ MVP.** Căn cứ vào [Issue #1](https://github.com/hoangdang2004/campus-book/issues/1) và kế hoạch 8 tuần của Hoàng Minh Đăng (CampusBook_Ke_hoach_8_tuan, bản DOCX và PDF). Mục 9 của kế hoạch quyết định phiên bản, mục 2 mô tả nghiệp vụ, sơ đồ trang 3 xác định các chuyển trạng thái, mục 8 xác định tiến độ.

Các quyết định nghiệp vụ đã chốt được tổng hợp ở §11. Các kịch bản mô tả kết quả cần đạt khi triển khai. Những chi tiết kỹ thuật còn mở không làm thay đổi quyền của các bên.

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

Ma trận thể hiện quyền của từng vai trò riêng lẻ. Tài khoản có cả ADMIN và USER chỉ giao dịch theo quyền USER thông thường. ADMIN không được bỏ qua kiểm tra chủ sở hữu hoặc trạng thái đơn.

| Thao tác | GUEST | USER | ADMIN riêng lẻ |
|---|---|---|---|
| Xem danh sách, chi tiết công khai | Có | Có | Có |
| Tìm kiếm và lọc | Có | Có | Có |
| Đăng ký, đăng nhập | Có | Khi đã thoát phiên | Khi đã thoát phiên |
| Làm mới phiên, đăng xuất, sửa hồ sơ | Không | Của mình | Của mình |
| Tạo bài đăng | Không | Có | Không |
| Sửa nội dung, ảnh | Không | Chủ bài, theo BR-013 | Không |
| Xóa hoặc ngừng bán | Không | Chủ bài, theo BR-013 | Không |
| Sửa bài người khác | Không | Không | Không |
| Gửi yêu cầu mua | Không | Sách còn bán của người khác | Không |
| Xem đơn và lịch sử | Không | Người mua hoặc chủ bài của đơn | Không |
| Xác nhận đơn | Không | Chỉ chủ bài | Không |
| Từ chối đơn thủ công | Không | Chỉ chủ bài | Không |
| Hủy PENDING | Không | Chỉ người mua của đơn | Không |
| Hủy CONFIRMED | Không | Một trong hai bên trước khi giao sách | Không |
| Hoàn tất | Không | Chỉ người mua của đơn sau khi nhận sách | Không |
| Xem liên hệ tự nguyện của đối tác | Không | Chỉ hai bên của đơn CONFIRMED | Không |
| Kiểm duyệt bài vi phạm | Không | Không | Từ 1.1, đề xuất ẩn bài |
| Quản lý người dùng | Không | Không | Từ 1.1, có thể khóa tài khoản vi phạm |

Kiểm duyệt không cấp quyền sửa nội dung thay chủ bài hoặc quyết định đơn thay hai bên. Hệ thống tự xử lý hết hạn và kết quả cạnh tranh theo §6, không có vai trò đăng nhập tương ứng.

## 4. Yêu cầu chức năng

Các hàng bên dưới mô tả kết quả quan sát được của F01–F09 và F14. Điều kiện phát hành kỹ thuật nằm ở §8. Quy tắc lỗi chung áp dụng cho mọi thao tác theo NFR-006. Không có chức năng quản trị riêng của F23 trong MVP.

### 4.1. Tài khoản và hồ sơ

| Mã và tên | Tác nhân và điều kiện | Mục đích và xử lý chính | Kết quả | Ngoại lệ | Quy tắc |
|---|---|---|---|---|---|
| FR-AUTH-001 Đăng ký | GUEST, có email | Kiểm tra email, mật khẩu và tạo tài khoản thường | Có thể đăng nhập với USER | Email trùng hoặc tự cấp ADMIN thì từ chối | BR-001 |
| FR-AUTH-002 Đăng nhập | GUEST có tài khoản | Đối chiếu thông tin đăng nhập và cấp access token JWT cùng refresh token | Phiên nhận đúng danh tính và vai trò | Sai thông tin thì không cấp token | BR-001 |
| FR-AUTH-003 Quản lý phiên | USER hoặc ADMIN có phiên | Kiểm tra JWT với thao tác được bảo vệ, làm mới bằng refresh token hợp lệ hoặc đăng xuất | Có access token mới hoặc chấm dứt khả năng làm mới phiên đã thoát | Token hết hạn hoặc bị thu hồi không dùng được cho chức năng tương ứng | BR-001 |
| FR-USER-001 Hồ sơ | USER hoặc ADMIN đã xác thực | Xem và cập nhật tên hiển thị, trường, ngành của mình | Đọc lại thấy dữ liệu mới | Sai chủ, đổi vai trò hoặc dữ liệu sai thì giữ nguyên | BR-001 |

### 4.2. Bài đăng và tra cứu

| Mã và tên | Tác nhân và điều kiện | Mục đích và xử lý chính | Kết quả | Ngoại lệ | Quy tắc |
|---|---|---|---|---|---|
| FR-BOOK-001 Đăng bán | USER có một bản sách | Nhập tên, trường, ngành, môn, danh mục, giá VND và tình trạng | Bài đang bán gắn với tài khoản tạo | Thiếu dữ liệu bắt buộc hoặc giá âm thì không tạo | BR-002, BR-005 |
| FR-BOOK-002 Xem bài | Mọi vai trò với bài công khai, USER với bài của mình | Xem chi tiết gồm ảnh, giá, người bán, thông tin học tập và khả dụng. Chủ bài xem danh sách cá nhân | Hiển thị đúng bản sách và trạng thái | Bài không còn bán không hiện công khai | BR-002, BR-005 |
| FR-BOOK-003 Sửa và gỡ bài | USER là chủ, bài được phép thay đổi | Cập nhật dữ liệu hoặc gỡ khỏi danh sách công khai | Lưu thay đổi, giữ lịch sử đơn | Sai chủ hoặc còn đơn hoạt động thì từ chối | BR-002, BR-013 |
| FR-BOOK-004 Quản lý ảnh | Chủ bài có quyền sửa | Kiểm tra và gắn nhiều ảnh vào đúng bài | Xem được ảnh trong chi tiết | Tệp sai loại hoặc quá giới hạn không được gắn | BR-002, BR-013 |
| FR-SEARCH-001 Tìm sách | Mọi vai trò, có thể bỏ trống bộ lọc | Tìm theo tên, kết hợp trường, ngành, môn và khoảng giá kể cả hai đầu. Sắp theo giá hoặc ngày đăng, trả từng trang | Chỉ trả sách còn bán khớp tất cả điều kiện, không khớp trả trang rỗng | Giá dưới lớn hơn giá trên hoặc trang sai thì báo lỗi | BR-005 |

### 4.3. Đơn hàng

| Mã và tên | Tác nhân và điều kiện | Mục đích và xử lý chính | Kết quả | Ngoại lệ | Quy tắc |
|---|---|---|---|---|---|
| FR-ORDER-001 Đặt mua | USER khác chủ, sách còn bán | Kiểm tra yêu cầu trùng, tạo đơn gắn người mua, bài, thời điểm tạo và hạn | PENDING, chưa giữ sách | Tự mua, trùng hoặc sách không còn bán thì không tạo | BR-003, BR-004, BR-005, BR-006 |
| FR-ORDER-002 Tra cứu đơn | USER là một bên | Xem danh sách mua, bán và chi tiết gồm mã đơn, bài, danh tính hai bên, trạng thái, thời điểm và hạn chờ | Xem được cả đơn bị từ chối, hủy, hết hạn và hoàn tất | Người ngoài không đọc được, liên hệ riêng tuân theo BR-015 | BR-003, BR-015 |
| FR-ORDER-003 Xét yêu cầu | Chủ bài, đơn PENDING còn hạn | Chọn xác nhận và giữ sách nguyên tử hoặc từ chối riêng đơn | CONFIRMED hoặc REJECTED theo §6 | Sai quyền, mất lượt hoặc quá hạn thì không giữ sách | BR-007, BR-008, BR-010 |
| FR-ORDER-004 Hủy | Người mua của đơn PENDING còn hạn hoặc một bên của đơn CONFIRMED trước khi giao | Kiểm tra trạng thái và hủy đúng đơn | CANCELLED, bỏ giữ và chỉ mở bán lại nếu đủ điều kiện | Sai người, đã giao hoặc đã kết thúc thì không hủy | BR-009, BR-012 |
| FR-ORDER-005 Hết hạn | Hệ thống, đơn còn chờ đến hạn | Tự động kết thúc yêu cầu quá hạn | EXPIRED, vẫn thấy trong lịch sử | Bỏ qua đơn đã rời PENDING | BR-010 |
| FR-ORDER-006 Hoàn tất | Người mua đã nhận sách của đơn CONFIRMED | Xác nhận đã nhận sách, ghi nhận kết quả đơn và sách cùng lúc | COMPLETED, sách đã bán vĩnh viễn trên bài này | Sai người, chưa nhận hoặc sai trạng thái thì không hoàn tất | BR-011, BR-012, BR-014 |
| FR-ORDER-007 Liên hệ | Người mua hoặc chủ bài của đơn CONFIRMED | Cho phép mỗi bên tự nguyện cung cấp thông tin liên hệ cho đối tác của đơn | Chỉ hai bên xem được thông tin đã chia sẻ để tự liên lạc bên ngoài | Không cung cấp vẫn giao dịch được. Ngoài CONFIRMED hoặc sai người thì không trả thông tin riêng | BR-003, BR-015 |

## 5. Quy trình nghiệp vụ

### 5.1. Giao dịch thành công

A là người bán, B là người mua. Hai người dùng hai tài khoản USER riêng biệt.

| Bước và tác nhân | Điều kiện | Hành động | Hệ thống và kết quả | Trường hợp thất bại |
|---|---|---|---|---|
| 1. A | Đã đăng nhập | Đăng sách kèm ảnh và giá | Gắn A làm chủ, mở bán | Dữ liệu sai thì không tạo, ảnh lỗi thì không gắn |
| 2. B | Có sách đang bán | Nhập tên và bộ lọc | Trả trang kết quả phù hợp | Bộ lọc sai hoặc không có kết quả |
| 3. B | Chọn được bài | Mở chi tiết | Hiện giá, tình trạng và khả dụng hiện tại | Bài đã gỡ hoặc vừa được giữ nên không còn công khai |
| 4. B | Đã đăng nhập, khác A | Gửi yêu cầu mua | Kiểm tra quyền, bài và yêu cầu trùng | Phiên hết hạn, tự mua, trùng hoặc sách không còn |
| 5. Hệ thống | Kiểm tra vẫn đúng khi ghi | Ghi đơn và hạn chờ | Trả mã đơn PENDING, sách vẫn đang bán | Ghi lỗi thì không tạo đơn dở dang |
| 6. A | Sở hữu bài | Xem danh sách và mở yêu cầu | Trả đúng người mua và trạng thái | Không phải chủ bài thì từ chối truy cập danh sách bán. Với đơn hết hạn, chủ bài chỉ đọc lịch sử |
| 7. A | PENDING còn hạn, sách còn bán | Xác nhận, hoặc từ chối theo §5.3 | Giữ sách cho đơn CONFIRMED, xử lý đơn khác theo BR-008 | Đơn đã hủy hoặc một xác nhận khác thắng |
| 8. A và B | CONFIRMED | Tùy chọn chia sẻ liên hệ, hẹn địa điểm, thời gian và cách trả tiền ngoài ứng dụng | Chỉ hai bên xem được liên hệ đã chia sẻ, hệ thống không thu tiền | Không có liên hệ thì dùng kênh đã biết hoặc hủy trước khi giao |
| 9. A và B | Gặp mặt, đơn vẫn được giữ | A giao sách, B nhận và thanh toán theo thỏa thuận | Đơn vẫn CONFIRMED đến khi ghi nhận | Chưa giao thì không hoàn tất |
| 10. B | Đã nhận đúng sách | Xác nhận đã nhận sách | COMPLETED và sách đã bán, hai bên xem được lịch sử | Ghi lỗi thì giữ trạng thái trước đó, đọc lại trước khi thử lại |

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
    S->>S: Giữ sách và từ chối các đơn chờ còn hạn khác trong cùng giao dịch
    S-->>A: CONFIRMED
    B->>S: Xem đơn mua
    S-->>B: CONFIRMED
    opt A tự nguyện chia sẻ liên hệ
        A->>S: Cung cấp liên hệ cho đơn của B
        B->>S: Xem liên hệ của A trong đơn
        S-->>B: Trả liên hệ sau khi kiểm tra quyền và trạng thái
    end
    B->>A: Thỏa thuận giao nhận và thanh toán ngoài hệ thống
    A->>B: Giao sách
    B->>A: Thanh toán trực tiếp
    B->>S: Xác nhận đã nhận sách
    S-->>B: COMPLETED và sách đã bán
    A->>S: Xem lịch sử
    S-->>A: COMPLETED
```

### 5.3. Các nhánh thay thế

- **Từ chối.** Ở bước 7, A từ chối đơn của B. Chỉ đơn đó thành REJECTED, các yêu cầu còn hạn khác vẫn có thể được chọn.
- **Rút yêu cầu.** Trước khi A quyết định, B hủy đơn còn hạn của mình. A không thể xác nhận từ màn hình cũ.
- **Quá hạn.** Đến hạn mà chưa có quyết định, hệ thống chuyển sang EXPIRED kể cả khi A vừa mở chi tiết.
- **Hủy sau xác nhận.** Một trong hai bên có thể hủy trước khi giao. Sách chỉ mở bán lại nếu bài vẫn đủ điều kiện theo BR-009. Các đơn đã kết thúc không tự khôi phục.
- **Quên xác nhận.** Nếu B đã nhận sách nhưng chưa xác nhận, đơn vẫn CONFIRMED và sách vẫn được giữ. A không được hoàn tất thay B. Không được hủy sau bàn giao hoặc tự hoàn tất khi hết 24 giờ.
- **Mất khả dụng.** Nếu sách đã gỡ, được giữ hoặc đã bán sau bước 3, bước 4–5 từ chối tạo đơn. B cần tải lại thông tin.
- **Nhiều người mua.** B và C có thể cùng chờ. Khi A chọn B, hệ thống từ chối các đơn chờ còn hạn khác theo BR-008. Nếu hai thao tác đến đồng thời, áp dụng BR-007.

## 6. Vòng đời đơn hàng

### 6.1. Ý nghĩa trạng thái

Sơ đồ trang 3 của kế hoạch xác định sáu hướng chuyển. Gặp mặt và giao sách là sự kiện thực tế trong CONFIRMED. Quyền xác nhận đã nhận sách thuộc riêng người mua.

| Trạng thái | Ý nghĩa và điều kiện vào | Tác nhân và hành động tiếp theo | Kết thúc |
|---|---|---|---|
| PENDING | Yêu cầu hợp lệ vừa tạo, chưa giữ sách | Chủ bài chọn hoặc từ chối, người mua rút, hệ thống xử lý hạn và cạnh tranh | Không |
| CONFIRMED | Chủ bài đã chọn đơn, sách được giữ riêng | Hai bên liên hệ, một bên hủy trước khi giao hoặc người mua hoàn tất sau khi nhận | Không |
| REJECTED | Chủ bài từ chối hoặc đã chọn đơn khác | Hai bên chỉ xem lịch sử | Có |
| EXPIRED | Đơn chờ đã đến hạn | Hai bên chỉ xem lịch sử | Có |
| CANCELLED | Người có quyền hủy khi còn chờ hoặc đang giữ | Hai bên chỉ xem lịch sử | Có |
| COMPLETED | Người mua xác nhận đã nhận sách | Hai bên chỉ xem lịch sử | Có |

### 6.2. Bảng chuyển trạng thái

Quy ước lỗi tại NFR-006 áp dụng từng hàng. Thiếu xác thực trả 401, sai quyền trả 403. Cột cuối mô tả lỗi nghiệp vụ của tác nhân có quyền. Hệ thống không thực hiện chuyển sai, không ghi đè kết quả đã có.

| Từ | Đến | Sự kiện | Tác nhân | Điều kiện tại thời điểm quyết định | Tác động cùng giao dịch | Nếu không hợp lệ |
|---|---|---|---|---|---|---|
| Chưa có | PENDING | Đặt mua | USER mua | Khác chủ, còn bán, không trùng | Tạo đơn và hạn, không giữ sách | Tự mua 403, trùng hoặc mất khả dụng 409 |
| PENDING | CONFIRMED | Chọn đơn | Chủ bài | Chưa đến hạn, còn bán, chưa có đơn giữ | Giữ sách và tự từ chối các đơn chờ còn hạn khác một cách nguyên tử | 409, không giữ thêm |
| PENDING | REJECTED | Từ chối | Chủ bài | Còn hạn, chưa được chọn | Kết thúc riêng đơn, không đổi sách | 409, giữ kết quả hiện hành |
| PENDING | REJECTED | Chủ bài chọn đơn khác | Hệ thống theo quyết định của chủ bài | Cùng bản, đơn khác thắng, đơn này còn hạn | Ghi lý do bị loại, không giải phóng sách | Bỏ qua đơn đã kết thúc, đơn quá hạn xử lý theo BR-010 |
| PENDING | EXPIRED | Đến hạn | Hệ thống | Vẫn chờ, thời điểm hiện tại từ hạn trở đi | Kết thúc đơn, không đổi sách | Bỏ qua nếu chưa đến hạn hoặc đã đổi trạng thái |
| PENDING | CANCELLED | Rút yêu cầu | Người mua của đơn | Còn hạn, vẫn chờ | Chỉ kết thúc đơn này | 409 nếu trạng thái đã đổi, không tự chuyển sang hủy đơn đã xác nhận |
| CONFIRMED | COMPLETED | Xác nhận đã nhận sách | Người mua của đơn | Đơn đang giữ đúng sách, người mua đã nhận sách và xác nhận | Đánh dấu đã bán vĩnh viễn trên bài, ngừng hiển thị liên hệ | 409 nếu không còn giữ, thiếu xác nhận đã nhận sách trả 400 |
| CONFIRMED | CANCELLED | Hủy giao dịch | Người mua hoặc chủ bài | Đơn đang giữ đúng sách, chưa giao và bên hủy xác nhận điều đó | Bỏ giữ, ngừng hiển thị liên hệ, chỉ mở bán lại nếu đủ điều kiện theo BR-009. Không mở lại đơn cũ | 409 nếu đã kết thúc, thiếu khai báo trả 400 |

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
    CONFIRMED --> COMPLETED : Người mua xác nhận đã nhận sách
    REJECTED --> [*]
    EXPIRED --> [*]
    CANCELLED --> [*]
    COMPLETED --> [*]
```

## 7. Quy tắc nghiệp vụ

| Mã | Quy tắc có thể kiểm tra |
|---|---|
| BR-001 | Lấy danh tính từ phiên hợp lệ. Đăng ký thông thường chỉ cấp USER. Chỉ sửa hồ sơ của mình, không tự cấp quyền qua hồ sơ. |
| BR-002 | Mỗi bài thuộc một người bán cố định. Chỉ người đó được sửa, thay ảnh hoặc gỡ bài theo BR-013. |
| BR-003 | Mỗi đơn thuộc một người mua và một bài. Người bán là chủ bài. Chỉ hai bên được đọc đơn. Chỉ chủ bài được xác nhận hoặc từ chối thủ công. |
| BR-004 | Người mua phải khác chủ bài. Cấm tự mua kể cả khi tài khoản có ADMIN. |
| BR-005 | Mỗi bài đại diện đúng một bản vật lý. Chỉ sách đang bán mới nhận đơn. Nhiều người có thể cùng chờ. Các bản cùng tên được xử lý độc lập. |
| BR-006 | Mỗi cặp người mua và bản sách có tối đa một đơn hoạt động (PENDING còn hạn hoặc CONFIRMED), kể cả khi gửi song song. Chỉ được gửi đơn mới khi đơn cũ đã kết thúc và sách còn bán. |
| BR-007 | Mỗi bản sách có tối đa một đơn CONFIRMED tại mọi thời điểm. Chỉ xác nhận đơn đang chờ còn hạn khi sách đang bán. Quyết định đơn, giữ sách và xử lý đơn cạnh tranh là một thay đổi nguyên tử. |
| BR-008 | Từ chối thủ công không ảnh hưởng đơn khác. Khi xác nhận thành công, tự chuyển mọi đơn chờ còn hạn khác của cùng bản sang REJECTED, phân biệt lý do với từ chối thủ công. |
| BR-009 | Người mua được rút đơn chờ còn hạn của mình. Khi đã xác nhận, một trong hai bên được hủy trước lúc bàn giao. Bỏ giữ cùng lúc với hủy. Chỉ mở bán lại nếu bài còn hiệu lực, không bị gỡ hay ngừng bán và bản sách chưa bán. Nếu không đủ điều kiện, sách không khả dụng. Không khôi phục đơn bị từ chối. |
| BR-010 | Hệ thống tự chuyển đơn chờ quá hạn sang EXPIRED. Hạn bằng lúc tạo cộng 24 giờ. Từ đúng mốc này, hết hạn có ưu tiên trước xác nhận, từ chối hoặc rút đơn, kể cả khi tác vụ nền chạy trễ. Không áp dụng hạn chờ cho CONFIRMED. |
| BR-011 | Chỉ người mua của đơn CONFIRMED được hoàn tất sau khi nhận sách, không cần người bán xác nhận thêm. COMPLETED luôn đi cùng sách đã bán. Cấm vĩnh viễn mọi lần bán tiếp qua bài này. MVP không có quy trình đăng bán lại. |
| BR-012 | Chỉ chấp nhận sự kiện đúng nguồn và đích tại §6.2. Đơn kết thúc chỉ đọc. Khi thao tác cạnh tranh, kiểm tra lại trạng thái nguồn, không diễn giải lại ý định cũ. |
| BR-013 | Khi có đơn hoạt động, cấm xóa, gỡ hoặc thay đổi thông tin thiết yếu của giao dịch, gồm bản sách, mô tả, ảnh, tình trạng và giá. Chỉ cho sửa thông tin bán hoặc gỡ khi đang bán và không có đơn hoạt động. Gỡ bài phải bảo toàn lịch sử. Không thể sửa trực tiếp trạng thái giữ hoặc đã bán. |
| BR-014 | Hai bên tự thỏa thuận và thanh toán ngoài CampusBook. Hoàn tất ghi nhận giao sách, không chứng minh việc chuyển tiền. |
| BR-015 | Liên lạc ngoài ứng dụng. Thông tin liên hệ do từng bên tự nguyện chia sẻ theo đơn, không tự lấy từ hồ sơ. Chỉ người mua và người bán liên quan được xem trong thời gian CONFIRMED. Không công khai trong bài, tìm kiếm, hồ sơ công khai hoặc lịch sử sau khi đơn kết thúc. |

**Khi hai xác nhận đến đồng thời.** Giả sử cả hai đơn của cùng bản đều còn hạn. Nếu quá trình xử lý thành công, chỉ một thao tác được báo thành công. Thao tác kia nhận xung đột và đọc lại kết quả. Không cam kết thứ tự thắng. Không được lộ trạng thái trung gian như đã giữ sách nhưng chưa có đơn tương ứng. Nếu ghi lỗi giữa chừng, toàn bộ thay đổi của lần xác nhận đó bị hủy. Nếu mọi lần đều lỗi thì có thể không có đơn thắng.

Cùng nguyên tắc áp dụng cho đặt mua đồng thời với gỡ bài, tạo đơn đồng thời với giữ sách và hủy đồng thời với hoàn tất. Kết quả phải tương đương với một thứ tự xử lý hợp lệ. Không được để sót đơn chờ trên sách đã giữ hoặc đã bán. Đơn quá hạn được tính là hết hạn khi xét điều kiện, độc lập với lịch chạy nền.

## 8. Yêu cầu phi chức năng

Các tiêu chí dưới đây dùng để kiểm tra bản 1.0. Quy ước nghiệp vụ và kết quả HTTP áp dụng thống nhất. Thiết kế kỹ thuật cụ thể được tách ở §11.

| Mã | Thuộc tính | Cách kiểm chứng |
|---|---|---|
| NFR-001 | Bảo mật | Mật khẩu được băm BCrypt. Không trả mật khẩu hoặc giá trị băm. Từ chối JWT sai hoặc hết hạn, không cho dùng lại refresh token đã thu hồi. Kiểm tra giới hạn thử đăng nhập cơ bản theo cấu hình. |
| NFR-002 | Phân quyền | Gọi REST trực tiếp với mã bài hoặc đơn của người khác vẫn bị kiểm tra theo §3, kể cả khi giao diện ẩn nút. |
| NFR-003 | Toàn vẹn | Truy ngược được từ đơn đến người mua, bài và chủ bài sau khi gỡ. Không có đơn mồ côi, đơn tự mua hoặc hai đơn giữ cùng bản. |
| NFR-004 | Nhất quán giao dịch | Đối chiếu phản hồi và dữ liệu đã lưu sau các thao tác song song và sau lỗi giữa chừng theo BR-007, BR-012. |
| NFR-005 | Đầu vào | Kiểm tra trường bắt buộc, giá, tham chiếu danh mục, phân trang, loại và kích thước ảnh ở máy chủ. Dữ liệu sai không làm thay đổi tài nguyên. |
| NFR-006 | Lỗi | Xử lý tập trung, trả mã lỗi và thông báo nhất quán, không lộ chi tiết nội bộ. Dùng 400 cho dữ liệu sai, 401 cho thiếu hoặc sai xác thực, 403 cho sai quyền, 404 cho tài nguyên không tìm thấy, 409 cho xung đột nghiệp vụ. |
| NFR-007 | Bảo trì | Tách trách nhiệm tài khoản, bài đăng và đơn. Swagger mô tả đầu vào, quyền, kết quả và lỗi. Một người khác chạy được môi trường theo README và Docker Compose, truy cập được bản triển khai. |
| NFR-008 | Kiểm thử | Có thể tái tạo thời điểm sát hạn, hai tài khoản và nhiều yêu cầu cạnh tranh bằng kiểm thử đơn vị và tích hợp. Đối chiếu cả dữ liệu và phản hồi. |
| NFR-009 | Hiệu năng | Phân trang có giới hạn cấu hình và thứ tự ổn định khi trùng giá hoặc ngày. Không tải toàn bộ danh sách để trả một trang. Tuần 7 ghi nhận thời gian và số truy vấn trên cùng bộ dữ liệu, chưa đặt ngưỡng khi chưa đo. |
| NFR-010 | Truy vết | Với thao tác đổi đơn, ghi thời điểm, tác nhân hoặc hệ thống, mã đơn và bài, trạng thái trước và sau, kết quả và lý do lỗi. Không ghi mật khẩu, token hoặc thông tin liên hệ riêng vào nhật ký. |

## 9. Kịch bản nghiệm thu

Ba hàng đầu kiểm tra trực tiếp tiêu chí Issue #1. Các hàng còn lại cụ thể hóa kiểm thử dự kiến.

| Mã và tình huống | Given — Điều kiện ban đầu | When — Hành động | Then — Kết quả mong đợi |
|---|---|---|---|
| AC-001 Giao dịch hai tài khoản | A sở hữu sách đang bán, B là USER khác đã đăng nhập | B đặt, A xác nhận, hai bên gặp và tự thanh toán, A giao sách rồi B xác nhận đã nhận | B tạo PENDING, chỉ A được duyệt thành CONFIRMED, chỉ B được hoàn tất thành COMPLETED. Hai bên thấy lịch sử, bài đã bán không bao giờ nhận đơn mới |
| AC-002 Sửa bài người khác | A sở hữu bài đang bán, B đã đăng nhập và không sở hữu bài | B gọi API sửa giá bài của A | 403 Forbidden, đọc lại thấy toàn bộ bài không đổi |
| AC-003 Cạnh tranh cùng bản | Một bản đang bán, B và C có đơn PENDING còn hạn | A chọn một đơn hoặc gửi đồng thời hai xác nhận, không có lỗi hạ tầng | Đúng một đơn CONFIRMED, sách giữ cho đơn đó, đơn còn lại REJECTED theo BR-008. Xác nhận tiếp trả 409 cả khi giữ và sau khi bán. Dữ liệu lưu khớp phản hồi, không bán trùng |
| AC-004 Chưa đăng nhập | Khách thấy sách còn bán | Gửi yêu cầu không kèm phiên | 401, không có đơn mới |
| AC-005 Tự mua | A là chủ sách | A gửi mua sách của mình | 403, không tạo đơn |
| AC-006 Duyệt sai quyền | B đặt sách của A, C không tham gia | B tự xác nhận hoặc C cố xác nhận hay từ chối | Từng thao tác trả 403, đơn vẫn PENDING |
| AC-007 Bỏ qua xác nhận | B có đơn PENDING còn hạn | B yêu cầu hoàn tất ngay | 409, đơn vẫn chờ, sách chưa bán |
| AC-008 Trùng yêu cầu | B chưa có đơn, bài của A còn bán | B gửi hai lần liên tiếp hoặc song song | Chỉ một PENDING được tạo, lần kia trả 409 |
| AC-009 Sách không khả dụng | B đã giữ sách của A hoặc A đã bán sách qua đơn đó | C gửi yêu cầu từ trang cũ | 409, không có đơn mới, sách không đổi |
| AC-010 Hủy sau hoàn tất | Đơn của B đã COMPLETED | A hoặc B cố hủy | 409, đơn không đổi, sách vẫn đã bán |
| AC-011 Xác nhận quá hạn | Đơn B vừa đến hạn nhưng tác vụ nền chưa chạy, hoặc đã EXPIRED | A xác nhận | 409, không giữ sách. Hệ thống ghi EXPIRED, xử lý lại không thay đổi kết quả |
| AC-012 Từ chối | B và C đang chờ cùng bản | A từ chối B | B thấy REJECTED trong lịch sử, C vẫn chờ, sách còn bán |
| AC-013 Rút yêu cầu | Đơn B còn chờ và còn hạn | B hủy rồi A xác nhận từ màn hình cũ | CANCELLED, xác nhận trả 409, sách còn bán |
| AC-014 Hủy khi giữ | B đã được chọn, C bị từ chối, chưa giao, bài vẫn đủ điều kiện | Thử riêng từng trường hợp A hoặc B hủy rồi C đặt lại | Đơn B thành CANCELLED, mở bán lại, đơn cũ C vẫn REJECTED, đơn mới C là PENDING |
| AC-015 Hoàn tất sai quyền | A bán cho B, đơn CONFIRMED, B vừa nhận sách | A cố đánh dấu hoàn tất | 403, sách vẫn giữ cho B. Chỉ B được hoàn tất đơn |
| AC-016 Lỗi giữa chừng | Hai đơn hợp lệ đang chờ | Phát sinh lỗi ghi trong lần xác nhận duy nhất | Không báo thành công, cả hai vẫn chờ, sách chưa bị giữ |
| AC-017 Quyền quản trị | ADMIN không tham gia đơn của A và B | Đọc đơn, sửa bài hoặc duyệt thay A | Mỗi thao tác trả 403, bài và đơn không đổi |
| AC-018 Tài khoản | Khách có email chưa dùng | Đăng ký, đăng nhập, sửa hồ sơ mình, làm mới rồi đăng xuất | Nhận USER, đọc lại đúng hồ sơ, refresh token của phiên đã thoát bị từ chối. Đăng ký trùng không tạo tài khoản thứ hai |
| AC-019 Tra cứu mẫu | A đăng Giáo trình Cấu trúc dữ liệu và Giải thuật, Đại học Công nghệ, ngành Công nghệ thông tin, môn Cấu trúc dữ liệu và Giải thuật, giá 50.000 đồng, hai ảnh | Khách tìm theo tên và các thuộc tính trên, giá tối đa 60.000 đồng, sắp giá tăng, mở chi tiết | Bài nằm trong tập kết quả phân trang đúng thứ tự, hiện đủ hai ảnh. Hạ trần xuống 49.000 đồng thì bài biến mất |
| AC-020 Quản lý bài | A có bài đang bán chưa có đơn | A sửa giá, thử tải ảnh sai loại, B đặt mua rồi A thử gỡ. Sau khi B rút, A gỡ lại | Giá mới được lưu, ảnh sai bị loại, lần gỡ đầu trả 409, lần sau thành công. Bài biến mất khỏi tìm kiếm, lịch sử vẫn còn |
| AC-021 Xung đột kết thúc | Một đơn đang giữ sách, bài đủ điều kiện bán | Yêu cầu hủy và xác nhận đã nhận sách với khai báo trái ngược đến đồng thời | Tối đa một thay đổi thành công. Sau khi một thay đổi được ghi, thao tác còn lại nhận 409. Không thể vừa hoàn tất vừa mở bán lại |
| AC-022 Liên hệ riêng | A bán, B và C cùng chờ. A chọn B rồi tự nguyện chia sẻ liên hệ | Kiểm tra trước khi chọn, trong lúc giữ và sau khi hủy hoặc hoàn tất | Chỉ A và B xem được trong CONFIRMED. Khách, C và ADMIN ngoài đơn không thấy. Không lộ trên trang công khai hoặc trong lịch sử |
| AC-023 Thiếu liên hệ | A và B không chia sẻ thông tin | Hai bên tự hẹn bên ngoài, giao sách rồi B xác nhận đã nhận sách | Đơn hoàn tất bình thường, hệ thống không tự tiết lộ email |
| AC-024 Quên xác nhận | B đã nhận nhưng chưa xác nhận | Qua 24 giờ kể từ khi giữ, tác vụ hết hạn chạy | Đơn vẫn CONFIRMED, sách không nhận đơn mới. Không tự hủy hay hoàn tất |
| AC-025 Bài mất điều kiện | Đơn CONFIRMED, chưa giao, bài không còn đủ điều kiện bán | Một bên hủy | CANCELLED, bỏ giữ nhưng không mở bán, không khôi phục đơn bị từ chối |
| AC-026 Thay đổi điều kiện bán | B đang có đơn PENDING còn hạn hoặc CONFIRMED | A thử đổi giá, thay ảnh hoặc gỡ bài | Từng thao tác trả 409, dữ liệu gốc và đơn không đổi |
| AC-027 Mốc 24 giờ | Hai đơn của hai bản khác nhau được tạo cùng lúc | Xác nhận một đơn ngay trước hạn và thử xác nhận đơn kia đúng lúc đủ 24 giờ | Đơn đầu được giữ, đơn sau EXPIRED. Người mua có thể đặt lại bằng đơn mới nếu sách còn bán |
| AC-028 Quyền kép | A có ADMIN và USER, B sở hữu bài | A đặt mua, thử sửa bài và duyệt đơn thay B | Đặt mua được, hai thao tác sau trả 403. A không được mua bài của chính mình |

Theo kế hoạch §6.1, khi triển khai cần lặp AC-003 với 100 người mua khác nhau, 100 đơn còn hạn của cùng bản và 100 yêu cầu xác nhận đồng thời từ chủ bài. Nếu không có lỗi hạ tầng, đối chiếu đúng một phản hồi thành công, một đơn giữ sách và 99 đơn bị từ chối theo BR-008. Đây là quy mô tình huống kiểm thử, không phải cam kết thông lượng.

## 10. Ma trận truy xuất yêu cầu

Mỗi dòng nối một mục công việc hoặc tiêu chí của Issue #1 với đặc tả và cách kiểm tra. Các dải mã bao gồm cả hai đầu.

| Nội dung Issue #1 | Yêu cầu chức năng | Quy tắc | Kịch bản | Mục |
|---|---|---|---|---|
| 1. Ghi phạm vi 1.0, tách 1.1 và 2.0 | FR-AUTH-001 đến FR-AUTH-003, FR-USER-001, FR-BOOK-001 đến FR-BOOK-004, FR-SEARCH-001, FR-ORDER-001 đến FR-ORDER-007 | BR-001 đến BR-015 | AC-001, AC-003, AC-018 đến AC-020, rà soát F01 đến F35 với mục 9 kế hoạch | §1, §2, §4, §8 |
| 2. Khách, USER, ADMIN, quyền sửa và xác nhận | FR-AUTH-001 đến FR-AUTH-003, FR-USER-001, FR-BOOK-003, FR-BOOK-004, FR-ORDER-001 đến FR-ORDER-004, FR-ORDER-006, FR-ORDER-007 | BR-001 đến BR-004, BR-009, BR-011, BR-013, BR-015 | AC-002, AC-004 đến AC-006, AC-015, AC-017, AC-018, AC-020, AC-022, AC-026, AC-028 | §3, §4, §7 |
| 3. Đăng, tìm, đặt, giao, hoàn tất và tự thanh toán | FR-BOOK-001, FR-BOOK-002, FR-BOOK-004, FR-SEARCH-001, FR-ORDER-001 đến FR-ORDER-007 | BR-002 đến BR-015 | AC-001, AC-003, AC-008, AC-009, AC-012 đến AC-014, AC-019, AC-022 đến AC-025 | §4, §5, §7 |
| 4. Bảng chuyển sáu trạng thái | FR-ORDER-001 đến FR-ORDER-007 | BR-003, BR-005 đến BR-012, BR-015 | AC-001, AC-003, AC-007, AC-010 đến AC-016, AC-021, AC-024, AC-025, AC-027 | §6, §7, §9 |
| Nghiệm thu giao dịch hai tài khoản | FR-BOOK-001, FR-BOOK-002, FR-SEARCH-001, FR-ORDER-001 đến FR-ORDER-003, FR-ORDER-006, FR-ORDER-007 | BR-002 đến BR-005, BR-007, BR-011, BR-014, BR-015 | AC-001, AC-015, AC-023 | §5, §6, §9 |
| Nghiệm thu chống sửa bài người khác | FR-BOOK-003 | BR-002, BR-013 | AC-002 | §3, §4.2, §9 |
| Nghiệm thu nhiều đơn chờ, một xác nhận | FR-ORDER-001, FR-ORDER-003 | BR-005 đến BR-008, BR-012 | AC-003, AC-016 | §6.2, §7, §8, §9 |

## 11. Quyết định đã chốt, giả định và vấn đề kỹ thuật còn mở

### 11.1. Quyết định nghiệp vụ đã chốt

Các mã ĐX dưới đây giữ nguyên để đối chiếu với lần rà soát trước. Cả bảy nhóm đã được xác nhận.

| Mã | Quyết định áp dụng cho MVP | Tham chiếu |
|---|---|---|
| ĐX1 | Khách được tra cứu công khai. ADMIN cần thêm USER để giao dịch và vẫn phải tuân thủ quyền sở hữu | §3, BR-001 đến BR-004 |
| ĐX2 | Một bài cho đúng một bản sách. Bảo vệ thông tin giao dịch và cấm gỡ khi có đơn hoạt động | BR-005, BR-013 |
| ĐX3 | Hạn chờ 24 giờ. Mỗi người mua có tối đa một đơn hoạt động cho mỗi bản, gồm PENDING hoặc CONFIRMED | BR-006, BR-010 |
| ĐX4 | Xác nhận một đơn và từ chối mọi đơn chờ còn hạn khác của cùng bản trong một giao dịch nguyên tử | BR-007, BR-008 |
| ĐX5 | Người mua rút yêu cầu chờ. Một bên có thể hủy trước bàn giao khi đã giữ, chỉ mở bán lại nếu đủ điều kiện, không mở lại đơn bị từ chối. Chỉ người mua xác nhận đã nhận sách để hoàn tất và chấm dứt bán qua bài đó | BR-009, BR-011, BR-012 |
| ĐX6 | Hai bên liên lạc ngoài ứng dụng, tự nguyện chia sẻ liên hệ và chỉ được xem trong đơn đã xác nhận. Thanh toán trực tiếp | BR-014, BR-015 |
| ĐX7 | Dùng thống nhất mã HTTP, phản hồi lỗi, kiểm tra đầu vào và nhật ký | NFR-005, NFR-006, NFR-010 |

### 11.2. Giả định và giới hạn

- Người bán chỉ đăng một lần cho mỗi bản vật lý. Hệ thống không nhận biết chắc chắn cùng một cuốn được khai báo thành hai bài độc lập.
- Hai bên khai báo trung thực việc giao nhận. Hệ thống không tự xác minh bàn giao hoặc thanh toán. Nếu người mua quên xác nhận sau khi nhận sách, đơn vẫn CONFIRMED, sách bị giữ và liên hệ đã chia sẻ vẫn hiển thị cho hai bên. MVP không có cơ chế tự hoàn tất hoặc cho người bán xác nhận thay.
- Dữ liệu trường, ngành, môn và danh mục có sẵn khi thử nghiệm. Email đăng ký duy nhất, các trường hồ sơ và thông tin mô tả bài ở §4 là giả định cho thiết kế dữ liệu. Chỉ tên hiển thị của người bán được dùng làm thông tin cá nhân công khai.

### 11.3. Vấn đề kỹ thuật còn mở

| Nội dung cần chốt | Ảnh hưởng | Hướng xử lý ở công việc tiếp theo |
|---|---|---|
| Biểu diễn ngành học, dữ liệu liên hệ và thời gian lưu | Mô hình dữ liệu và quyền riêng tư | Tách liên hệ theo đơn khỏi thông tin công khai, thống nhất thời hạn lưu khi thiết kế dữ liệu |
| Cách bảo đảm tính nguyên tử và lịch xử lý hết hạn | Tránh bán trùng và xử lý sai tại mốc 24 giờ | Chọn cơ chế khi thiết kế kiến trúc và dữ liệu, đối chiếu AC-003, AC-016 và AC-027 |
| Cấu trúc phản hồi lỗi, định dạng nhật ký và giới hạn trang, ảnh, đăng nhập | Hợp đồng REST và kiểm thử biên | Chốt cấu trúc và tham số trong thiết kế API, giữ quy ước ở §8 |
