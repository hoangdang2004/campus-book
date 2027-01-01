# CampusBook — Thiết kế kiến trúc Modular Monolith

**W1-02 · [Issue #2](https://github.com/hoangdang2004/campus-book/issues/2)**

## Mục lục

1. [Tổng quan kiến trúc](#s1)
2. [Lựa chọn kiến trúc Modular Monolith](#s2)
3. [Sơ đồ kiến trúc tổng thể](#s3)
4. [Kiến trúc phân lớp](#s4)
5. [Cấu trúc package dự kiến](#s5)
6. [Trách nhiệm và ranh giới các mô-đun](#s6)
7. [Luồng xử lý xác nhận đơn hàng](#s7)
8. [Xác thực và phân quyền](#s8)
9. [Quản lý giao dịch và kiểm soát đồng thời](#s9)
10. [Kiến trúc triển khai](#s10)
11. [Khả năng mở rộng theo phiên bản](#s11)
12. [Quyết định kiến trúc và đánh đổi](#s12)
13. [Truy xuất yêu cầu](#s13)

<a id="s1"></a>

## 1. Tổng quan kiến trúc

CampusBook giúp sinh viên tìm và mua bán sách cũ, giáo trình theo trường, ngành, môn và ngân sách. Một bài đại diện cho một bản sách. Nhiều người được gửi yêu cầu mua cùng lúc nhưng chỉ một người được giữ sách. Hai bên tự gặp và thanh toán bên ngoài.

**Một ứng dụng Spring Boot, một PostgreSQL dùng chung.** Mô-đun `order` điều phối xác nhận đơn. Mô-đun `listing` quyết định bản sách có thể được giữ hay không. Cả hai cùng ghi trong một giao dịch. Đây là luồng quan trọng nhất để giải thích cách hệ thống tránh bán trùng.

[Yêu cầu MVP](requirements.md) và [quyết định tại Issue #1](https://github.com/hoangdang2004/campus-book/issues/1) quy định hành vi. Tài liệu này mô tả thiết kế dự kiến. Cách chia lớp, giao tiếp và khóa dưới đây là đề xuất kỹ thuật. Mục 11 tách các phần mở rộng khỏi bản 1.0. Các sơ đồ không phản ánh tiến độ lập trình.

| Thành phần | Vai trò trong thiết kế | Căn cứ |
|---|---|---|
| Java 21, Maven Wrapper, Spring Boot | Build một ứng dụng với các mô-đun nghiệp vụ | Yêu cầu §1, [#4](https://github.com/hoangdang2004/campus-book/issues/4) |
| Giao diện web, Spring Web, Validation, Swagger | Gọi REST, kiểm tra đầu vào và mô tả hợp đồng | F10, F11, F14, #4 |
| Spring Security, JWT, BCrypt | Bảo vệ yêu cầu và tài khoản | F01–F03, NFR-001, #2 |
| Spring Data JPA, JDBC, PostgreSQL, Flyway | Truy cập, lưu trữ và quản lý phiên bản lược đồ | [#6](https://github.com/hoangdang2004/campus-book/issues/6) |
| Spring Boot Test, Docker Compose | Kiểm thử và chạy môi trường dữ liệu cục bộ | F12, F13, [#5](https://github.com/hoangdang2004/campus-book/issues/5) |

<a id="s2"></a>

## 2. Lựa chọn kiến trúc Modular Monolith

Một sinh viên có khoảng 80–96 giờ trong tám tuần, cần trình diễn giao dịch hai tài khoản cuối tuần 6. Thiết kế ưu tiên kiểm tra quyền, khả năng tái tạo lỗi cạnh tranh và cách chạy dễ giải thích.

- **Monolith** đóng gói backend thành một đơn vị triển khai. Nếu chỉ chia theo lớp, rất dễ để mã xử lý đơn cập nhật trực tiếp dữ liệu bài đăng.
- **Modular Monolith** vẫn build và triển khai chung, đồng thời quy định rõ mô-đun nào sở hữu dữ liệu và thao tác nào được gọi từ bên ngoài.
- **Microservices** tách thành các dịch vụ triển khai độc lập, giao tiếp qua mạng. Nếu đơn và bài thuộc hai dịch vụ độc lập, cần giải quyết cả trường hợp giữ sách thành công nhưng dịch vụ đơn mất kết nối.

| Tiêu chí | Monolith ít ranh giới | Modular Monolith | Microservices |
|---|---|---|---|
| Phát triển | Khởi đầu nhanh, dễ lẫn quy tắc | Cần thống nhất giao diện nội bộ | Thêm hợp đồng mạng và xử lý lỗi từng phần |
| Triển khai | Một bản build | Một bản build chung | Nhiều bản phát hành độc lập |
| Cô lập | Phụ thuộc vào kỷ luật từng lớp | Theo nghiệp vụ trong cùng tiến trình | Theo tiến trình và hợp đồng dịch vụ |
| Dữ liệu | Dễ ghi chéo bảng | Chung PostgreSQL, mỗi mô-đun quản lý phần mình | Mỗi dịch vụ quản lý dữ liệu riêng |
| Giao dịch | Cục bộ | Một giao dịch qua nhiều service | Cần phối hợp khi thay đổi vượt ranh giới dịch vụ |
| Kiểm thử | Dễ chạy, khó tách khi mã đan xen | Kiểm thử từng mô-đun và tích hợp chung | Thêm kiểm thử hợp đồng và lỗi mạng |
| Mở rộng tải | Nhân bản cả ứng dụng | Nhân bản cả ứng dụng, tối ưu riêng từng truy vấn | Có thể tăng riêng dịch vụ tìm kiếm |
| Vận hành | Ít thành phần | Ít thành phần, cần rà soát phụ thuộc | Theo dõi nhiều tiến trình và kết nối |
| Một người phát triển | Hợp với mẫu thử nhỏ | Phù hợp luồng đơn và sách liên quan chặt | Chi phí vận hành cao so với MVP |

Chọn **Modular Monolith** theo phạm vi đã chốt. Các service gọi nhau trực tiếp trong JVM qua giao diện hẹp. Maven đóng gói chúng cùng nhau. Đổi lại, sửa một mô-đun vẫn cần phát hành lại backend và sự cố tiến trình có thể ảnh hưởng mọi chức năng.

<a id="s3"></a>

## 3. Sơ đồ kiến trúc tổng thể

**Sơ đồ 1.** Mũi tên liền biểu diễn luồng MVP. Nét đứt chỉ phần mở rộng có ghi phiên bản. Hộp cấu hình mô tả thiết lập ứng dụng khi khởi động.

```mermaid
flowchart TB
    U["Sinh viên"] --> W["Giao diện web"]
    subgraph App["Spring Boot"]
        S["Spring Security · Chuỗi bộ lọc"] --> R["REST API · Các controller"]
        R --> A["auth"]
        R --> P["user"]
        R --> L["listing"]
        R --> C["category"]
        R --> O["order"]
        A --> D["Lưu trữ · Repository từng mô-đun"]
        P --> D
        L --> D
        C --> D
        O --> D
        K["Cấu hình và hạ tầng chung"]
        X["WebSocket · 2.0"]
    end
    W -->|"HTTP / HTTPS"| S
    D --> DB[("PostgreSQL dùng chung")]
    L -.->|"Đọc có lưu đệm"| B[("Redis · 1.1")]
    W -.->|"Chat qua WSS"| X
    classDef future fill:#fff4d6,stroke:#936200,color:#422d00,stroke-dasharray:5 4
    class B,X future
```

Giao diện gửi yêu cầu HTTP. Spring Security kiểm tra chính sách truy cập trước khi chuyển đến controller tương ứng. Controller gọi service của chức năng. `auth` xác thực, `user` quản lý tài khoản, `listing` quản lý bài, `category` cung cấp danh mục và `order` xử lý giao dịch mua bán.

Hộp lưu trữ gom các repository để dễ đọc. Mỗi mô-đun chỉ dùng repository của mình, cùng kết nối tới PostgreSQL. Cấu hình cung cấp các thành phần dùng chung cho ứng dụng. Đường chat tương lai cần xác thực khi mở kết nối và kiểm tra quyền từng thao tác (§11).

<a id="s4"></a>

## 4. Kiến trúc phân lớp

**Sơ đồ 2.** Đường đi của một yêu cầu được bảo vệ. Nhãn trên mũi tên cho biết dữ liệu trao đổi. DTO và entity là cấu trúc dữ liệu.

```mermaid
flowchart TD
    H["Yêu cầu HTTP"] --> F["Spring Security · Xác thực và xét quyền truy cập"]
    F --> C["Controller · Kiểm tra đầu vào"]
    C -->|"DTO, danh tính"| S["Service · Quyền nghiệp vụ và giao dịch"]
    S --> R["Repository · Đọc và ghi entity"]
    R --> D[("PostgreSQL")]
    S -->|"Kết quả"| C
    C -->|"DTO phản hồi"| J["Phản hồi HTTP"]
    F -->|"Lỗi bảo mật"| J
    C -->|"Ngoại lệ từ MVC hoặc service"| E["Xử lý ngoại lệ tập trung"]
    E --> J
```

| Thành phần | Trách nhiệm và giới hạn |
|---|---|
| Security Filter Chain | Xử lý yêu cầu trước Spring MVC, thiết lập danh tính và chặn truy cập trái phép. Trình xử lý lỗi bảo mật dùng cùng quy ước lỗi với MVC. |
| Controller | Nhận HTTP qua Spring MVC, lấy danh tính đã xác thực, chuyển đầu vào cho service và ánh xạ kết quả thành DTO phản hồi. |
| DTO | Giới hạn trường được gửi và nhận. Ví dụ yêu cầu xác nhận không được tự chỉ định người bán hay trạng thái đích. |
| Validation | MVC kiểm tra định dạng, trường bắt buộc, giá, phân trang và giới hạn tệp. Service kiểm tra tham chiếu danh mục, nội dung ảnh và điều kiện phụ thuộc dữ liệu hiện tại. |
| Service | Điều phối ca sử dụng, kiểm tra quyền trên tài nguyên, áp dụng quy tắc và xác định phạm vi giao dịch ghi. |
| Repository | Thực hiện truy vấn, khóa và lưu theo yêu cầu của service. Phân trang tại cơ sở dữ liệu, thêm khóa sắp xếp phụ ổn định khi trùng giá hoặc ngày (NFR-009). |
| Entity | Biểu diễn dữ liệu bền vững trong mô-đun, có thể bảo vệ chuyển trạng thái hợp lệ. Không trả thẳng qua REST. |
| PostgreSQL | Lưu dữ liệu, thực thi ràng buộc và khóa, commit hoặc rollback. |
| Configuration | Khai báo bean, nguồn dữ liệu, chính sách CORS và bảo mật. Spring tiêm phụ thuộc qua hàm khởi tạo để có thể thay các phụ thuộc khi kiểm thử. |
| Xử lý ngoại lệ | Đề xuất dùng `RestControllerAdvice` cho MVC. Ánh xạ lỗi sau khi tầng giao dịch xử lý xong, tránh lộ thông tin nội bộ. |

Nếu controller tự quyết định hết hạn, tác vụ nền dễ áp dụng mốc khác. Nếu repository tự quyết định chọn người mua, rất khó kiểm tra đồng thời quyền chủ bài và tác động lên các đơn khác. Service tập trung quyết định này ở một nơi.

<a id="s5"></a>

## 5. Cấu trúc package dự kiến

Dùng gốc `com.campusbook` theo #4. Cây rút gọn dưới đây liệt kê các package con trên cùng một dòng cho mỗi chức năng. Đây là đề xuất tổ chức mã khi khởi tạo backend.

```text
backend/src/main/java/com/campusbook/
├── auth/       controller/  service/  repository/  entity/  dto/  security/
├── user/       controller/  service/  repository/  entity/  dto/
├── listing/    controller/  service/  repository/  entity/  dto/
├── category/   controller/  service/  repository/  entity/  dto/
├── order/      controller/  service/  repository/  entity/  dto/
├── config/     security/    web/
└── common/     error/       time/
```

Với **package-by-feature**, người sửa luồng xác nhận tìm được controller, service và repository của đơn dưới `order`. Với **package-by-layer**, những lớp đó nằm rải trong ba package chung cùng lớp của các nghiệp vụ khác.

Đề xuất đặt giao diện công khai nhỏ ở gốc từng mô-đun, chỉ trao đổi mã định danh và dữ liệu cần thiết. Giữ lớp nội bộ ở phạm vi package khi có thể. Khi rà soát mã, kiểm tra cả import lẫn chiều gọi theo sơ đồ 3 vì package Java không tự ngăn mọi truy cập chéo. `common` chỉ nhận tiện ích kỹ thuật thực sự dùng chung. Quy tắc 24 giờ thuộc `order` dù đồng hồ dùng chung.

<a id="s6"></a>

## 6. Trách nhiệm và ranh giới các mô-đun

| Gói | Dữ liệu sở hữu | Thao tác chính | Phụ thuộc và giao diện cung cấp | Nằm ngoài trách nhiệm | Yêu cầu |
|---|---|---|---|---|---|
| `auth` | Thông tin xác thực, giá trị băm, phiên làm mới | Đăng ký cùng `user`, đối chiếu mật khẩu, cấp JWT và refresh token, làm mới, đăng xuất | Gọi `user` để tạo và đọc tài khoản. Cung cấp cơ chế xác thực cho Security | Sửa hồ sơ, duyệt đơn | FR-AUTH-001 đến FR-AUTH-003 |
| `user` | Mã tài khoản, email, vai trò, trạng thái tài khoản, hồ sơ | Tạo USER, cung cấp trạng thái và quyền, đọc và sửa hồ sơ chính chủ | Cung cấp thông tin tài khoản cho `auth`, tên hiển thị cho `listing` và danh tính cần thiết cho `order` | Cấp token, quyết định quyền chủ bài | FR-USER-001, BR-001 |
| `listing` | Bài, chủ cố định, ảnh, thông tin học tập, giá và khả dụng | Đăng, tra cứu, sửa, gỡ, kiểm tra quyền chủ bài, giữ, bỏ giữ và đánh dấu đã bán | Gọi `category`, `user`. Cung cấp thao tác khóa, kiểm tra và đổi khả dụng cho `order` | Chọn đơn thắng, tự đổi trạng thái đơn | FR-BOOK-001 đến FR-BOOK-004, FR-SEARCH-001 |
| `category` | Dữ liệu danh mục dùng chung | Quản lý dữ liệu tham chiếu có sẵn, liệt kê và xác minh danh mục | Cung cấp tra cứu cho `listing`, không phụ thuộc bài đăng | Quản lý bài, màn hình quản trị MVP | FR-BOOK-001, NFR-005, F23 từ 1.1 |
| `order` | Đơn, người mua, mã bài, hạn, lịch sử, lý do từ chối, liên hệ theo đơn | Đặt, xem, xác nhận, từ chối, hủy, hết hạn và hoàn tất. Điều phối cạnh tranh | Gọi `listing` và `user`. Cung cấp ca sử dụng cho controller và tác vụ hết hạn | Ghi trực tiếp bài, xử lý tiền | FR-ORDER-001 đến FR-ORDER-007, F09 |
| `config` | Cấu hình ứng dụng, không có dữ liệu nghiệp vụ | Ghép bean bảo mật, CORS, kết nối, tham số theo môi trường | Dùng thành phần xác thực của `auth` và tiện ích chung, cấu hình framework | Quyết định chủ sở hữu | F02, F03, F13, F15 |
| `common` | Không sở hữu dữ liệu nghiệp vụ | Hợp đồng lỗi chung, xử lý ngoại lệ, nguồn thời gian thay được khi kiểm thử | Cung cấp tiện ích cho các gói, không gọi mô-đun nghiệp vụ | Trạng thái đơn, quy tắc bán | F10, NFR-006, NFR-008 |

**Sơ đồ 3.** Mũi tên đi từ bên sử dụng đến bên cung cấp. Các gói có thể dùng `common` độc lập. Sơ đồ lược bớt các cạnh tiện ích giống nhau.

```mermaid
flowchart LR
    K["config"] --> A["auth"]
    K --> T["common"]
    A --> U["user"]
    O["order"] -->|"Khóa và thay đổi khả dụng"| L["listing"]
    O --> U
    L -->|"Tên hiển thị"| U
    L -->|"Kiểm tra danh mục"| C["category"]
```

**Cách tránh vòng phụ thuộc ở BR-013.** Đề xuất đặt bộ điều phối thao tác sửa, gỡ và đổi ảnh cần xét đơn trong `order`, cùng controller của các ca sử dụng liên mô-đun này. Bộ điều phối khóa bài qua `listing`, yêu cầu kiểm tra chủ bài, xét đơn hoạt động trực tiếp theo hạn rồi gọi `listing` kiểm tra và áp dụng thay đổi. Như vậy tác vụ hết hạn chậm không chặn nhầm quyền sửa. Mọi đường ghi loại này phải qua bộ điều phối. `listing` không gọi ngược `order` hoặc đọc `OrderRepository`.

<a id="s7"></a>

## 7. Luồng xử lý xác nhận đơn hàng

**Chỉ USER là chủ bài được xác nhận.** `OrderService` điều phối toàn bộ quyết định. `ListingService` bảo vệ quyền sở hữu và khả dụng của bản sách. Xác nhận mới chỉ giữ sách. Chỉ người mua đã nhận sách mới có thể hoàn tất đơn.

### 7.1. Từ giao diện đến giao dịch

**Sơ đồ 4.** Ví dụ chủ bài A chọn đơn của B. Lời gọi vào `OrderService` đi qua proxy giao dịch của Spring. Sơ đồ 5 mở rộng phần xử lý trong giao dịch.

```mermaid
sequenceDiagram
    actor A as Người bán
    participant W as Giao diện
    participant F as Spring Security
    participant C as OrderController
    participant S as OrderService
    A->>W: Chọn xác nhận đơn
    W->>F: Gửi yêu cầu kèm JWT
    alt Thiếu hoặc sai xác thực
        F-->>W: 401
    else Thiếu quyền USER
        F-->>W: 403
    else Đủ quyền truy cập chức năng
        F->>C: Chuyển yêu cầu và danh tính đã xác thực
        C->>C: Kiểm tra đầu vào
        alt Mã sai định dạng
            C-->>W: 400
        else Đầu vào hợp lệ
            C->>S: Xác nhận theo mã đơn và người gọi
            Note over C,S: Spring mở giao dịch khi vào service
            S->>S: Xử lý theo sơ đồ 5
            alt Xác nhận đã commit
                S-->>C: Kết quả CONFIRMED
                C-->>W: Trả DTO thành công
                W-->>A: Hiển thị đơn đang giữ sách
            else Không thể xác nhận
                S-->>C: Kết quả xung đột hoặc ngoại lệ
                C-->>W: Phản hồi lỗi theo NFR-006
            end
        end
    end
```

### 7.2. Quyết định dưới khóa

**Sơ đồ 5.** Trước hết, chỉ tra mã bài để tìm tài nguyên chung trước khi khóa. Sau khi khóa, đọc lại dữ liệu hiện hành. Các thông điệp commit và rollback biểu diễn công việc của Spring tại biên service. Lỗi hạ tầng ở bất kỳ bước nào làm dừng luồng bình thường.

```mermaid
sequenceDiagram
    participant S as OrderService
    participant O as OrderRepository
    participant L as ListingService
    participant R as ListingRepository
    participant D as PostgreSQL
    S->>O: Tìm mã bài từ mã đơn
    O->>D: Chỉ đọc tham chiếu bài
    O-->>S: Mã bài nếu có
    alt Không có đơn
        S-->>S: Dừng, trả 404
    else Tìm thấy
        S->>L: Khóa bản sách
        L->>R: Đọc bài với khóa ghi
        R->>D: Khóa dòng bài đến hết giao dịch
        R-->>L: Bài hiện hành
        S->>O: Đọc lại đơn và các đơn liên quan
        O->>D: Khóa theo thứ tự mã đơn
        O-->>S: Trạng thái và hạn hiện hành
        S->>L: Đối chiếu chủ bài và khả dụng
        L-->>S: Kết quả kiểm tra
        Note over S,L: Xét quyền trước khi trả thông tin trạng thái
        alt Người gọi không phải chủ
            S-->>S: Dừng, trả 403
        else Đơn vẫn chờ nhưng đã đến hạn
            S->>O: Ghi EXPIRED
            O->>D: Lưu kết quả hết hạn
            S->>D: Commit hết hạn rồi trả 409
        else Đơn không còn chờ hoặc sách không còn bán
            S-->>S: Dừng, trả 409
        else Đúng chủ, PENDING còn hạn và sách còn bán
            S->>O: Xác nhận đơn được chọn
            O->>D: Ghi CONFIRMED
            S->>L: Giữ sách cho đúng đơn
            L->>R: Cập nhật khả dụng
            R->>D: Lưu thay đổi bài
            opt Có đơn khác đang chờ cùng bản
                S->>O: Phân loại theo hạn tại lúc quyết định
                O->>D: REJECTED kèm lý do hoặc EXPIRED
            end
            alt Ghi thành công
                S->>D: Commit toàn bộ
                D-->>S: Đã commit
            else Lỗi ghi
                S->>D: Rollback toàn bộ
                S-->>S: Chuyển lỗi ra ngoài giao dịch
            end
        end
    end
```

Nếu dừng sớm mà chưa ghi dữ liệu, Spring kết thúc giao dịch và nhả khóa. Riêng khi đơn đang chờ đã đến hạn, service trả kết quả nghiệp vụ để Spring **commit EXPIRED trước khi trả 409** (AC-011). Nếu ném ngoại lệ gây rollback ngay sau khi ghi hết hạn, kết quả này sẽ mất.

### 7.3. Các điểm kiểm tra

| Bước | Thành phần | Hành động | Căn cứ | Kết quả | Khi thất bại |
|---|---|---|---|---|---|
| 1 | Giao diện, Security | Gửi yêu cầu, kiểm tra phiên và USER | FR-AUTH-003, BR-001 | Có danh tính tin cậy | 401 hoặc 403 |
| 2 | OrderController | Kiểm tra định dạng, chuyển mã đơn và danh tính | NFR-005 | Lời gọi hợp lệ | 400 |
| 3 | Spring, OrderService | Mở giao dịch, tra mã bài qua OrderRepository | BR-003 | Xác định bản sách | 404 nếu thiếu đơn |
| 4 | ListingService, ListingRepository | Khóa dòng bài và lấy dữ liệu mới | BR-005, BR-007 | Tuần tự hóa thao tác cùng bản | Lỗi khóa làm hủy giao dịch |
| 5 | OrderRepository | Khóa và đọc lại đơn, kiểm tra liên kết bài | BR-012, NFR-003 | Trạng thái hiện hành | Dừng nếu mất liên kết, không ghi dở |
| 6 | OrderService, ListingService | Đối chiếu người gọi với chủ cố định | BR-002, BR-003 | Đúng người bán | 403, không đổi đơn |
| 7 | OrderService | Kiểm tra PENDING và thời điểm quyết định trước hạn | BR-010, BR-012 | Đơn có thể xét | 409 nếu đã hủy, hết hạn hoặc đã rời PENDING. Ghi hết hạn nếu cần |
| 8 | ListingService | Kiểm tra đang bán, chưa gỡ, chưa giữ hay bán xong | BR-005, BR-007 | Có thể giữ | 409 kể cả khi một xác nhận khác đã thắng |
| 9 | OrderService, ListingService | Ghi CONFIRMED và giữ đúng bản cho đơn đó | FR-ORDER-003, BR-007 | Một đơn giữ sách | Lỗi ghi thì rollback |
| 10 | OrderRepository | Xử lý mọi đơn khác còn chờ cùng bản | BR-008, BR-010 | Còn hạn thành REJECTED với lý do đã chọn đơn khác, đến hạn thành EXPIRED | Lỗi ghi thì rollback cả bước 9 |
| 11 | Spring, PostgreSQL | Hoàn tất ghi, kiểm tra ràng buộc, commit | NFR-004, AC-016 | Kết quả bền vững | Không báo thành công nếu commit lỗi |
| 12 | OrderController | Ánh xạ kết quả đã commit sang DTO | FR-ORDER-002, NFR-006 | Giao diện đọc được kết quả | Mất phản hồi thì đọc lại trước khi thử lại |

**Phân biệt hai loại từ chối.** Khi A chủ động từ chối B, chỉ đơn B chuyển sang `REJECTED`, ghi nhận A và lý do thủ công. Khi A chọn B, hệ thống ghi lý do tự động do đã chọn đơn khác cho từng đơn còn chờ, còn hạn của cùng bản. Hai trường hợp dùng chung trạng thái. Đơn đã kết thúc chỉ đọc. Nhật ký ghi thời điểm, tác nhân hoặc hệ thống, mã bài và đơn, trạng thái trước và sau, kết quả và lý do lỗi theo NFR-010.

### 7.4. Các đường còn lại của vòng đời

- **Đặt mua.** USER khác chủ tạo `PENDING` với hạn bằng lúc tạo cộng 24 giờ. Sách vẫn đang bán. Cấm tự mua (403) và trùng đơn hoạt động theo cặp người mua và bản sách (409).
- **Khi đang chờ.** Chỉ người mua được rút đơn còn hạn thành `CANCELLED`. Đúng mốc 24 giờ, `EXPIRED` ưu tiên trước rút, từ chối và xác nhận. Không chuyển thẳng từ chờ sang hoàn tất.
- **Khi đã giữ.** Trước bàn giao, một trong hai bên có thể xác nhận chưa giao để hủy. Cùng lúc ghi `CANCELLED`, bỏ giữ và chỉ mở bán nếu bài còn hiệu lực, chưa gỡ hay ngừng bán và sách chưa bán. Nếu thiếu điều kiện, sách không khả dụng. Không phục hồi đơn cũ.
- **Sau bàn giao.** Chỉ người mua xác nhận đã nhận để ghi `COMPLETED` và đánh dấu đã bán vĩnh viễn trên bài. Thiếu khai báo cần thiết khi hủy đơn đã giữ hoặc hoàn tất trả 400. Không hủy sau giao. Nếu quên xác nhận, đơn vẫn `CONFIRMED` vô thời hạn. Hệ thống dựa trên khai báo trung thực, không xác minh giao nhận hay thanh toán.

Không cho đặt trạng thái tùy ý. Lệnh rút đơn chờ đến muộn không được biến thành lệnh hủy đơn đã giữ. Các chuyển đổi tuân theo [bảng chuyển trạng thái trong yêu cầu](requirements.md#62-bảng-chuyển-trạng-thái).

<a id="s8"></a>

## 8. Xác thực và phân quyền

**Authentication** trả lời “Ai đang gọi?”. **Authorization** trả lời “Người này được làm gì với chính tài nguyên này?”. A và B đều có JWT hợp lệ và vai trò USER. B đặt sách của A. B được xem đơn nhưng nếu B gọi trực tiếp chức năng xác nhận thì nhận 403. Chỉ A qua được bước đối chiếu chủ bài, sau đó vẫn phải xét hạn và khả dụng.

| Nơi kiểm tra | Nội dung | Khi không đạt |
|---|---|---|
| `auth` khi đăng ký, đăng nhập | Chỉ tạo USER, kiểm tra email, dùng BCrypt đối chiếu mật khẩu, giới hạn thử đăng nhập cơ bản theo cấu hình | Không cấp phiên sai hoặc cho tự cấp ADMIN |
| Spring Security và `auth` | Kiểm tra chữ ký và hạn access token JWT, từ chối token không hợp lệ hoặc bị thu hồi theo chức năng. Dùng refresh token hợp lệ để làm mới, đăng xuất chặn làm mới phiên đó | 401 khi thiếu hoặc sai xác thực trên đường dẫn bảo vệ |
| `user` và cơ chế xác thực | Đề xuất đối chiếu trạng thái tài khoản và vai trò hiện hành khi xác thực, tránh dựa vào quyền cũ. Quản trị khóa tài khoản thuộc F23 | Không cấp quyền trái với trạng thái hiện hành |
| Chính sách endpoint | Khách được tra cứu công khai, đăng ký và đăng nhập. USER và ADMIN quản lý phiên, hồ sơ mình. Giao dịch cần USER | 403 nếu đã xác thực nhưng thiếu quyền |
| Service nghiệp vụ | Kiểm tra chủ bài, người mua, quan hệ với đơn và trạng thái bằng dữ liệu máy chủ. ADMIN có thêm USER vẫn chịu cùng quy tắc | 403 sai người, 409 sai trạng thái |
| Service và DTO đầu ra | Chỉ trả tên hiển thị làm thông tin cá nhân công khai. Chỉ hai bên đọc đơn. Liên hệ tự nguyện theo đơn chỉ hiện cho hai bên trong CONFIRMED | Loại dữ liệu riêng khỏi bài, tìm kiếm và lịch sử. Không tự lấy email hồ sơ |

NFR-006 đã chốt 400, 401, 403, 404 và 409. Chi tiết cấu trúc lỗi dành cho thiết kế API. Không trả mật khẩu hay giá trị băm. Không ghi mật khẩu, token hoặc liên hệ riêng vào log. CORS giới hạn nguồn web theo môi trường, quyền tài nguyên luôn do máy chủ kiểm tra.

<a id="s9"></a>

## 9. Quản lý giao dịch và kiểm soát đồng thời

### 9.1. Ranh giới giao dịch

BR-007 và BR-008 yêu cầu một kết quả nguyên tử. **Đề xuất** đặt `@Transactional` trên phương thức điều phối của `OrderService`. Controller gọi bean qua proxy Spring. Spring bắt đầu giao dịch trước khi thực thi nghiệp vụ. `ListingService` và các repository dùng chung nguồn dữ liệu, trình quản lý giao dịch và luồng thực thi, tham gia giao dịch hiện tại với `REQUIRED`. Không tách phần giữ sách sang giao dịch độc lập.

Khi phương thức trả bình thường, Spring hoàn tất ghi và commit trước khi trao kết quả cho controller. Lỗi ghi, vi phạm ràng buộc hoặc ngoại lệ nghiệp vụ cần hủy thay đổi phải dẫn đến rollback. Theo mặc định, Spring rollback với `RuntimeException` và `Error`. Cần cấu hình `rollbackFor` cho checked exception cần hủy giao dịch. Không bắt rồi nuốt lỗi và trả thành công. Nếu mất kết nối lúc commit và chưa biết kết quả, đọc lại dữ liệu trước khi thử lại.

Cùng nguyên tắc áp dụng cho hủy và bỏ giữ, hoàn tất và đánh dấu đã bán. Đọc lại đơn và quyền xem liên hệ cùng trạng thái hiện hành. Không giữ khóa trong lúc chờ người dùng hay gọi dịch vụ ngoài.

### 9.2. Chọn cơ chế cho một bản sách

Hai giao dịch có thể cùng đọc “đang bán” trước khi bên nào kịp ghi. Chỉ đặt `@Transactional` hoặc chỉ khóa hai dòng đơn khác nhau vẫn để ngỏ cuộc đua trên cùng bản sách.

| Phương án | Khi hai yêu cầu cùng đến | Đánh đổi |
|---|---|---|
| Không bảo vệ | Cả hai có thể quyết định dựa trên dữ liệu cũ | Không đáp ứng BR-007 |
| Khóa lạc quan | So phiên bản **bài chung** khi ghi. Bên thua hủy giao dịch và đọc lại | Ít chờ khi ít xung đột, mọi thao tác liên quan phải tham gia kiểm tra phiên bản |
| Khóa bi quan | Khóa dòng bài trước khi quyết định. Bên sau đợi và đọc lại | Dễ giải thích và kiểm thử, có thể phải chờ lâu trên bài nhiều người mua |
| Ràng buộc cơ sở dữ liệu | Chặn ghi trùng ngay cả khi một đường ghi bỏ sót kiểm tra | Bổ sung cho khóa, không tự xử lý hạn, quyền hay BR-008 |

**Đề xuất cho MVP** dùng PostgreSQL ở mức `READ COMMITTED` và khóa ghi bi quan trên dòng bài. Theo BR-005, đây là tài nguyên chung nhỏ nhất. Hai cuốn cùng tên có hai bài riêng nên không phải chờ nhau vì tên sách. Hệ thống giả định mỗi bản chỉ đăng một lần.

1. Nếu chưa biết bài nào, chỉ tra mã bài từ đơn. Khóa bài trước, sau đó khóa các đơn cần xử lý theo thứ tự mã tăng dần. Mỗi giao dịch chỉ xử lý một bài. Áp dụng cho tạo đơn, xét đơn, hết hạn, rút, hủy, hoàn tất, thay ảnh, sửa và gỡ.
2. Truy vấn lại trạng thái sau khi lấy khóa. Tránh tái sử dụng entity cũ trong bộ nhớ của JPA. Lấy một mốc thời gian thực tại lúc ra quyết định sau khi chờ khóa, dùng cho mọi đơn của cùng lần xét. Không dùng giờ bắt đầu giao dịch làm mốc này.
3. Kiểm tra quyền, trạng thái nguồn, hạn và khả dụng. Tác vụ định kỳ tìm ứng viên quá hạn, xử lý từng bài theo cùng thứ tự khóa và chỉ đổi đơn vẫn chờ. Khi đặt lại, xử lý đơn chờ đã đến hạn trước khi xét trùng. Lịch chạy cụ thể là tham số vận hành, không làm đổi hạn 24 giờ.
4. Nếu tạo đơn đi trước, xác nhận sau phải thấy và xử lý cả đơn mới theo BR-008. Nếu xác nhận đi trước, tạo sau thấy sách đã giữ và trả 409. Nếu gỡ đi trước, không tạo được đơn. Nếu đặt trước, BR-013 chặn sửa thông tin thiết yếu, giá, mô tả, tình trạng, ảnh hoặc gỡ. Gỡ hợp lệ vẫn giữ lịch sử.
5. Khi hủy và hoàn tất đua nhau, quyết định sau phải thấy trạng thái kết thúc và trả 409. Không chuyển lại đơn đã kết thúc. Nếu lỗi khóa hoặc ghi, hủy giao dịch, không giữ lại thay đổi từng phần.

Đề xuất cho [thiết kế dữ liệu #3](https://github.com/hoangdang2004/campus-book/issues/3) dùng ràng buộc duy nhất có điều kiện theo bài cho `CONFIRMED` và theo cặp người mua–bài cho `PENDING` hoặc `CONFIRMED`. Ghi trạng thái EXPIRED vào cơ sở dữ liệu trước khi chèn đơn thay thế để tránh xung đột với dòng cũ. Không dựa vào thời gian trôi để tự loại dòng khỏi chỉ mục. Hủy giải phóng lượt giữ, hoàn tất vẫn phải kiểm tra dấu đã bán vĩnh viễn trên bài. Khóa ngoại bảo toàn đường truy từ đơn đến người mua, bài và chủ bài.

### 9.3. Hai yêu cầu gần như đồng thời

**Sơ đồ 6.** Chủ bài gửi hai lần xác nhận cho đơn B và C của cùng bản. Cả hai còn hạn. Ví dụ T1 giành khóa trước, thứ tự thắng không được bảo đảm.

```mermaid
sequenceDiagram
    participant T1 as T1 chọn B
    participant D as PostgreSQL
    participant T2 as T2 chọn C
    T1->>D: Khóa bài chung
    D-->>T1: Bài đang bán
    T2->>D: Xin khóa cùng bài
    Note over D,T2: T2 chờ T1 kết thúc
    T1->>D: Đọc lại B và C, kiểm tra hạn
    T1->>D: Giữ cho B, B CONFIRMED, C REJECTED
    T1->>D: Commit và nhả khóa
    D-->>T1: Thành công
    D-->>T2: Cấp khóa, bài đã được giữ
    T2->>D: Đọc lại C
    D-->>T2: C đã bị từ chối tự động
    T2->>D: Kết thúc không ghi thêm
    Note over T2: 409 · Đọc lại
```

Nếu T1 rollback, T2 phải xét lại từ dữ liệu chưa bị thay đổi. Nếu cả hai lỗi, có thể không có đơn thắng. Redis không tham gia bảo đảm tính đúng đắn.

**Cách kiểm thử khi triển khai.** Dùng đồng hồ điều khiển được để thử ngay trước và đúng hạn (AC-027). Chạy tích hợp trên PostgreSQL với các giao dịch độc lập, so cả phản hồi lẫn dữ liệu sau commit. Lặp AC-003 với 100 người mua và 100 xác nhận cùng bản còn hạn. Khi không lỗi hạ tầng, kỳ vọng một thành công, một đơn giữ sách và 99 đơn bị từ chối tự động. Chèn lỗi giữa các lần ghi theo AC-016 để kiểm tra không có thay đổi dở dang. Đây là kịch bản dự kiến, không phải số liệu đo.

<a id="s10"></a>

## 10. Kiến trúc triển khai

**Sơ đồ 7.** Mỗi môi trường cần một backend và một cơ sở dữ liệu chung cho các mô-đun. Giao diện chỉ truy cập qua API.

```mermaid
flowchart LR
    W["Web hoặc máy khách"] -->|"HTTP cục bộ / HTTPS khi triển khai"| J
    subgraph Run["Một tiến trình JVM"]
        J["Một JAR Spring Boot chứa toàn bộ mô-đun"]
    end
    E["Cấu hình và bí mật theo môi trường"] -->|"Khi khởi động"| J
    J -->|"JDBC"| D[("Một PostgreSQL")]
```

- **Build và chạy.** Đề xuất dùng Maven Wrapper đóng gói một JAR chạy với Java 21. Các mô-đun gọi phương thức trong cùng JVM, dùng chung kết nối do ứng dụng quản lý qua pool. Quyền ghi dữ liệu phân theo mô-đun ở §6.
- **Phát triển.** F13 yêu cầu Docker Compose cho PostgreSQL cục bộ (#5). Theo #6, Flyway quản lý lược đồ, Hibernate kiểm tra tính tương thích. Tách dữ liệu thử nghiệm khỏi dữ liệu triển khai. Hướng dẫn chạy và kiểm tra do README tương lai đảm nhiệm (F16).
- **Triển khai.** Cung cấp địa chỉ thử nghiệm qua HTTPS (F15). Truyền địa chỉ cơ sở dữ liệu, thông tin đăng nhập, khóa JWT và nguồn web cho phép qua cấu hình môi trường. Giữ bí mật ngoài Git và JAR. Chỉ backend cần truy cập PostgreSQL. Không bắt buộc chạy backend trong container.
- **Phát triển tiếp.** Đo truy vấn phân trang và số truy vấn trên cùng dữ liệu ở tuần 7 trước khi quyết định thêm cache. Có thể tăng số tiến trình backend dùng chung PostgreSQL nếu cần, miễn mọi đường ghi giữ cùng quy ước khóa.

<a id="s11"></a>

## 11. Khả năng mở rộng theo phiên bản

Theo [phạm vi sản phẩm](requirements.md#2-phạm-vi-sản-phẩm), **1.0 cần F01–F16** gồm REST, Spring Security, năm mô-đun nghiệp vụ, PostgreSQL, ảnh, tra cứu, đơn, kiểm thử, lỗi chung, Swagger, Compose, giao diện, bản triển khai và README. PostgreSQL là nguồn dữ liệu chuẩn cho nghiệp vụ qua các phiên bản.

Các dòng sau **đều ngoài MVP**. Phiên bản và mục tiêu theo yêu cầu, cách tích hợp là đề xuất.

| Bản và mã | Mục tiêu | Điểm tích hợp | Hạ tầng bổ sung và lưu ý |
|---|---|---|---|
| 1.1 · F17 | Redis lưu đệm dữ liệu đọc nhiều | `category`, `listing` | Thêm Redis. Xóa khóa liên quan sau commit khi sửa, gỡ, giữ, mở bán hoặc bán. Đặt hạn cache, đọc lại PostgreSQL khi cache lỗi. Luôn xét quyền và khả dụng từ dữ liệu gốc |
| 1.1 · F18, F19 | OTP email và quên mật khẩu | `auth`, `user` | Kênh gửi email và dữ liệu xác minh có hạn. Tách mục đích xác minh và khôi phục |
| 1.1 · F20 | Lưu yêu thích | Tham chiếu `user`, `listing` | Dữ liệu PostgreSQL theo người dùng, kiểm tra lại khả dụng |
| 1.1 · F21 | Chấm 1–5 sao và nhận xét | Tra cứu `order` | Lưu đánh giá theo đơn, kiểm tra người mua và COMPLETED |
| 1.1 · F22 | Thông báo đơn mới, xác nhận, đã đọc | Nhận kết quả từ `order` | Lưu trạng thái đọc trong PostgreSQL, tránh phát thông báo cho thay đổi bị rollback |
| 1.1 · F23 | Quản trị tài khoản, bài, danh mục, vi phạm và thống kê | Giao diện quản trị gọi service tương ứng | Dùng hạ tầng hiện có, kiểm tra ADMIN, không duyệt đơn thay chủ |
| 1.1 · F24, F25 | CI và so sánh hiệu năng | Build, kiểm thử, truy vấn | GitHub Actions và môi trường đo tải với bộ dữ liệu so sánh được |
| 2.0 · F26 | Chat trực tiếp và lịch sử | Kênh WebSocket trong Spring Boot, dùng danh tính từ `auth` | Kết nối WSS và lưu lịch sử. Xác thực khi thiết lập, kiểm tra quyền tham gia khi gửi, đăng ký nhận hay đọc lại. Không tự công khai liên hệ |
| 2.0 · F27 | Gợi ý sách | Đọc dữ liệu được phép qua `listing` | Có thể dùng PostgreSQL hiện có, lọc lại bài còn công khai |
| 2.0 · F28 | Tìm kiếm toàn văn | Truy vấn của `listing` | Xem xét chỉ mục toàn văn PostgreSQL, giữ bộ lọc và phân trang |
| 2.0 · F29 | Thu thập và hiển thị chỉ số | Hạ tầng ứng dụng | Prometheus và Grafana, tránh đưa dữ liệu riêng vào nhãn |
| 2.0 · F30 | Giới hạn tần suất nâng cao | Lớp bảo vệ API | Cân nhắc bộ đếm chung khi chạy nhiều tiến trình. MVP vẫn giới hạn thử đăng nhập cơ bản |
| 2.0 · F31 | Mô phỏng thanh toán | Tích hợp thử nghiệm với `order` | Môi trường sandbox riêng, không thu tiền thật |

F32–F35 chưa xếp phiên bản, gồm thanh toán thật, đổi sách, vận chuyển và gửi báo cáo từ người dùng.

<a id="s12"></a>

## 12. Quyết định kiến trúc và đánh đổi

| Quyết định | Lý do | Lợi ích | Đánh đổi | Trạng thái |
|---|---|---|---|---|
| Modular Monolith | Một người, luồng đơn phụ thuộc sách | Một lần build và triển khai | Phát hành chung | Đã chốt theo yêu cầu |
| Package-by-feature | Quy tắc tập trung theo chức năng | Dễ tìm mã và kiểm thử | Cần kiểm soát import | Đề xuất kỹ thuật |
| Một PostgreSQL | Đơn và sách phải nhất quán | Giao dịch cục bộ | Chia sẻ tải và phạm vi sự cố | Đã chốt theo yêu cầu |
| Giao dịch ở service điều phối | Nhiều lần ghi cho một quyết định | Rollback cùng nhau | Phải giữ giao dịch ngắn | Đề xuất kỹ thuật |
| Gọi giao diện service nội bộ | Giữ quyền sở hữu dữ liệu | Không gọi HTTP nội bộ | Cần giữ chiều phụ thuộc | Đề xuất kỹ thuật |
| Vai trò và quan hệ tài nguyên | Chỉ chủ bài được chọn đơn | Chặn truy cập chéo | Cần đọc dữ liệu hiện hành | Quyền đã chốt, phân lớp là đề xuất |
| Khóa dòng bài | Các đơn tranh cùng bản | Có thứ tự quyết định rõ | Có thời gian chờ khóa | Đề xuất kỹ thuật, ràng buộc chi tiết chờ #3 |
| Redis từ 1.1 | Tối ưu đọc sau khi đo | MVP ít hạ tầng | Phải xử lý cache cũ | Dành cho phiên bản tương lai |
| WebSocket từ 2.0 | MVP liên lạc bên ngoài | Chưa cần quản lý kết nối dài | Chưa có chat trong MVP | Dành cho phiên bản tương lai |

Biểu diễn ngành học, cách lưu và thời hạn lưu liên hệ thuộc thiết kế dữ liệu. Cấu trúc lỗi, định dạng log và giới hạn cụ thể cho ảnh, trang và đăng nhập còn chờ thiết kế API.

<a id="s13"></a>

## 13. Truy xuất yêu cầu

Bảng này dùng để rà soát tài liệu. Các mã AC dẫn đến kịch bản cho bước triển khai sau.

| Công việc #2 | Căn cứ trong yêu cầu | Mục | Sơ đồ | Cách kiểm tra |
|---|---|---|---|---|
| 1. Kiến trúc tổng thể | F02, F03, F13–F15, NFR-007 | §1–4, §10 | 1, 2, 7 | Mở trên GitHub, lần theo yêu cầu từ web qua Security đến REST, đếm một backend và một PostgreSQL |
| 2. Trách nhiệm các gói | FR-AUTH-001 đến FR-AUTH-003, FR-USER-001, FR-BOOK-001 đến FR-BOOK-004, FR-SEARCH-001, FR-ORDER-001 đến FR-ORDER-007, BR-013 | §5–6, §12 | 3 | Xác định bên sở hữu dữ liệu và kiểm tra từng chiều gọi, kể cả sửa bài khi có đơn (AC-026) |
| 3. Xác nhận, quyền và giao dịch | F08, F09, BR-001 đến BR-015, NFR-001 đến NFR-006, NFR-008, NFR-010 | §7–9 | 4, 5, 6 | Lần theo chủ bài, người ngoài, hết hạn, từ chối, cạnh tranh và lỗi ghi theo AC-001, AC-003, AC-006, AC-011, AC-012, AC-016, AC-027 |
| 4. Mở rộng theo phiên bản | F01–F16, F17–F25, F26–F31, F32–F35, NFR-009 | §3, §10–12 | 1, 7 | Đối chiếu ma trận phiên bản và kiểm tra luồng MVP hoạt động độc lập với Redis, WebSocket |
