# CampusBook — Thiết kế cơ sở dữ liệu PostgreSQL

**W1-03 · [Issue #3](https://github.com/hoangdang2004/campus-book/issues/3)**

## Mục lục

1. [Mục tiêu và phạm vi](#s1)
2. [Quy ước thiết kế](#s2)
3. [Danh sách bảng](#s3)
4. [Sơ đồ thực thể – quan hệ](#s4)
5. [Từ điển dữ liệu](#s5)
6. [Quan hệ và chính sách xóa](#s6)
7. [Tìm kiếm và ảnh](#s7)
8. [Trạng thái bài đăng và đơn hàng](#s8)
9. [Toàn vẹn dữ liệu, xác thực, liên hệ và đánh giá](#s9)
10. [Kiểm soát giao dịch đồng thời](#s10)
11. [Chỉ mục và tối ưu truy vấn](#s11)
12. [Chuẩn hóa](#s12)
13. [Kịch bản kiểm chứng](#s13)
14. [Đối chiếu nghiệm thu](#s14)

<a id="s1"></a>

## 1. Mục tiêu và phạm vi thiết kế

**Quy tắc đã duyệt.** [Issue #1](https://github.com/hoangdang2004/campus-book/issues/1) và [yêu cầu nghiệp vụ](requirements.md) xác định mỗi bài là một bản sách. Nhiều người có thể chờ mua, chỉ một đơn được giữ sách. Sau khi người mua xác nhận đã nhận, bài đó vĩnh viễn không nhận giao dịch mới. Giả định mỗi bản chỉ được đăng một lần. Cơ sở dữ liệu không nhận biết được một cuốn sách vật lý bị đăng thành hai bài khác nhau.

**Kiến trúc.** Theo [Issue #2](https://github.com/hoangdang2004/campus-book/issues/2) và [thiết kế kiến trúc](architecture.md), các mô-đun Spring Boot dùng chung PostgreSQL làm nguồn dữ liệu chuẩn. Giao dịch đặt ở service. Việc ghi đơn và thay đổi khả dụng phải thành công hoặc thất bại cùng nhau.

**Đề xuất của Issue #3.** Lược đồ gồm 18 bảng, bao gồm 15 bảng trong kế hoạch, hai bảng token và `majors`. Bản khả dụng tối thiểu (MVP) chỉ cần 11 bảng. Bốn bảng thuộc 1.1, hai bảng thuộc 2.0 và một bảng chưa xếp phiên bản. Mọi khóa ngoại từ MVP đều trỏ trong MVP. Không cần Redis, email, chat hay thanh toán qua nền tảng để hoàn tất giao dịch.

**Khi triển khai.** Tạo migration Flyway theo từng bản, nạp vai trò và danh mục trước khi dùng, cấu hình Hibernate kiểm tra lược đồ. Các đoạn SQL dưới đây minh họa quyết định thiết kế. Giới hạn tệp, kích thước trang, thời hạn phiên và lịch chạy nền do cấu hình triển khai quyết định.

<a id="s2"></a>

## 2. Nguyên tắc và quy ước thiết kế

- Tên bảng tiếng Anh số nhiều, tên cột và đối tượng dùng `snake_case` chữ thường. Khóa ngoại (FK) dùng `<entity>_id` hoặc tên vai trò như `buyer_id`. Riêng `handled_by` chỉ người xử lý. Đặt tên `pk_<table>`, `fk_<table>_<column>`, `uq_<table>_<columns>`, `ck_<table>_<rule>`, `ix_<table>_<columns>`. Tên cụ thể ở §10–11 được ưu tiên.
- Khóa chính (PK) đơn là `id BIGINT GENERATED ALWAYS AS IDENTITY`, ánh xạ `Long` và `GenerationType.IDENTITY`. Khóa gọn, thuận tiện cho một cơ sở dữ liệu, đổi lại phải chờ cơ sở dữ liệu cấp mã khi chèn và mã có thể đoán được. Luôn xét quyền. Hai bảng nối dùng cặp FK làm PK với `@EmbeddedId` và `@MapsId`.
- Dùng `TIMESTAMPTZ` cho thời điểm tuyệt đối, ánh xạ `Instant`, đặt phiên PostgreSQL ở UTC và đổi sang giờ địa phương khi hiển thị. `created_at` bất biến. Service đặt `updated_at` khi sửa, kể cả cập nhật hàng loạt. Giá trị mặc định chỉ áp dụng lúc chèn. Các bảng tham chiếu nhỏ và bảng chỉ ghi sự kiện dùng các mốc cần thiết trong §5.
- Giá là `BIGINT` đồng Việt Nam (VND), không làm tròn qua số thực. Từ chối đầu vào có phần lẻ hoặc vượt miền kiểu. Cho phép 0, cấm âm theo FR-BOOK-001.
- Dùng `VARCHAR` kèm `CHECK` liệt kê giá trị và `EnumType.STRING`. PostgreSQL `ENUM` dùng chung miền kiểu thuận tiện nhưng khó loại giá trị cũ. Với các tập nhỏ độc lập, Flyway có thể thay điều kiện sau khi chuyển đổi dữ liệu. Không lưu thứ tự enum Java.
- Mặc định bắt buộc `NOT NULL`. Chỉ dùng `NULL` khi chưa phát sinh hoặc không bắt buộc. Chuỗi tùy chọn trống được chuẩn hóa về `NULL`. Khóa và tham chiếu lịch sử không đổi. Gỡ bài là xóa mềm, chi tiết ở §6.
- Tách tập nhiều giá trị và dữ liệu tham chiếu theo §12. Ánh xạ quan hệ trong mô-đun theo nhu cầu, ưu tiên tải trì hoãn. Qua biên mô-đun có thể lưu mã và giữ FK ở PostgreSQL. Tránh `CascadeType.REMOVE` lên lịch sử.

<a id="s3"></a>

## 3. Tổng quan các bảng dữ liệu

Phân kỳ theo [yêu cầu §2](requirements.md). F23 quản trị vi phạm từ 1.1, còn F35 gửi báo cáo chưa có mốc. Bảng `reports` dành cho F35.

| STT | Tên bảng | Nhóm nghiệp vụ | Mục đích | Phiên bản | Phạm vi | Các bảng liên quan |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | universities | Học vụ | Trường đại học | 1.0 | MVP | majors, users |
| 2 | majors | Học vụ | Ngành theo trường | 1.0 | MVP | universities, users, listings |
| 3 | subjects | Học vụ | Môn học dùng chung | 1.0 | MVP | listings |
| 4 | categories | Danh mục | Phân loại sách | 1.0 | MVP | listings |
| 5 | users | Tài khoản | Danh tính và hồ sơ | 1.0 | MVP | universities, majors, user_roles, refresh_tokens, listings, orders, verification_tokens, favorites, notifications, messages, reports |
| 6 | roles | Phân quyền | Vai trò hệ thống | 1.0 | MVP | user_roles |
| 7 | user_roles | Phân quyền | Gán vai trò | 1.0 | MVP | users, roles |
| 8 | refresh_tokens | Xác thực | Quản lý phiên làm mới | 1.0 | MVP | users |
| 9 | listings | Bài đăng | Một bản sách vật lý | 1.0 | MVP | users, majors, subjects, categories, listing_images, orders, favorites, reports |
| 10 | listing_images | Bài đăng | Ảnh có thứ tự | 1.0 | MVP | listings |
| 11 | orders | Giao dịch | Yêu cầu mua và lịch sử | 1.0 | MVP | listings, users, reviews, notifications, conversations |
| 12 | verification_tokens | Xác thực | Xác minh và khôi phục | 1.1 | Mở rộng | users |
| 13 | favorites | Cá nhân | Lưu bài yêu thích | 1.1 | Mở rộng | users, listings |
| 14 | reviews | Đánh giá | Chấm người bán | 1.1 | Mở rộng | orders |
| 15 | notifications | Thông báo | Sự kiện đơn hàng | 1.1 | Mở rộng | users, orders |
| 16 | conversations | Trao đổi | Hội thoại hai bên | 2.0 | Mở rộng | orders, messages |
| 17 | messages | Trao đổi | Lịch sử tin nhắn | 2.0 | Mở rộng | conversations, users |
| 18 | reports | Kiểm duyệt | Báo cáo vi phạm | Chưa xếp | Mở rộng | users, listings |

<a id="s4"></a>

## 4. Sơ đồ thực thể – quan hệ (ERD)

Đọc mỗi đầu cạnh theo số bản ghi có thể liên kết với một bản ghi ở đầu đối diện. `||` là đúng một, `|o` hoặc `o|` là không hoặc một, `o{` là không hoặc nhiều. Nét liền chỉ FK tham gia PK, nét đứt là quan hệ không định danh. Hai cạnh qua `user_roles` hay `favorites` tạo quan hệ nhiều–nhiều. UK là khóa duy nhất đơn. Khóa ghép và chỉ mục có điều kiện được diễn giải ở §5 và §10.

### 4.1. Toàn bộ 18 bảng

Sơ đồ rút gọn còn các khóa và liên kết. Đọc theo phiên bản ở §3.

```mermaid
erDiagram
    universities {
        bigint id PK
    }
    majors {
        bigint id PK
        bigint university_id FK
    }
    subjects {
        bigint id PK
    }
    categories {
        bigint id PK
    }
    users {
        bigint id PK
        bigint university_id FK
        bigint major_id FK
    }
    roles {
        bigint id PK
    }
    user_roles {
        bigint user_id PK, FK
        bigint role_id PK, FK
    }
    refresh_tokens {
        bigint id PK
        bigint user_id FK
    }
    listings {
        bigint id PK
        bigint seller_id FK
        bigint major_id FK
        bigint subject_id FK
        bigint category_id FK
    }
    listing_images {
        bigint id PK
        bigint listing_id FK
    }
    orders {
        bigint id PK
        bigint listing_id FK
        bigint buyer_id FK
    }
    verification_tokens {
        bigint id PK
        bigint user_id FK
    }
    favorites {
        bigint user_id PK, FK
        bigint listing_id PK, FK
    }
    reviews {
        bigint id PK
        bigint order_id FK, UK
    }
    notifications {
        bigint id PK
        bigint recipient_id FK
        bigint order_id FK
    }
    conversations {
        bigint id PK
        bigint order_id FK, UK
    }
    messages {
        bigint id PK
        bigint conversation_id FK
        bigint sender_id FK
    }
    reports {
        bigint id PK
        bigint reporter_id FK
        bigint target_user_id FK
        bigint target_listing_id FK
        bigint handled_by FK
    }
    universities ||..o{ majors : "Thuộc trường"
    universities |o..o{ users : "Trường trên hồ sơ"
    majors |o..o{ users : "Ngành trên hồ sơ"
    users ||--o{ user_roles : "Người nhận quyền"
    roles ||--o{ user_roles : "Quyền được cấp"
    users ||..o{ refresh_tokens : "Chủ phiên"
    users ||..o{ listings : "Chủ bài"
    majors ||..o{ listings : "Ngành của bài"
    subjects ||..o{ listings : "Môn chính"
    categories ||..o{ listings : "Danh mục"
    listings ||..o{ listing_images : "Bài chứa ảnh"
    listings ||..o{ orders : "Bản sách được yêu cầu"
    users ||..o{ orders : "Người mua"
    users ||..o{ verification_tokens : "Người nhận"
    users ||--o{ favorites : "Người lưu"
    listings ||--o{ favorites : "Bài được lưu"
    orders ||..o| reviews : "Đơn đã hoàn tất"
    users ||..o{ notifications : "Người nhận"
    orders ||..o{ notifications : "Đơn phát sinh sự kiện"
    orders ||..o| conversations : "Đơn xác định hai bên"
    conversations ||..o{ messages : "Hội thoại chứa tin"
    users ||..o{ messages : "Thành viên gửi"
    users ||..o{ reports : "Người báo cáo"
    users |o..o{ reports : "Tài khoản bị báo cáo"
    listings |o..o{ reports : "Bài bị báo cáo"
    users |o..o{ reports : "Quản trị viên xử lý"
```

### 4.2. MVP độc lập

```mermaid
erDiagram
    universities {
        bigint id PK
        varchar code UK
    }
    majors {
        bigint id PK
        bigint university_id FK
    }
    subjects {
        bigint id PK
        varchar code UK
    }
    categories {
        bigint id PK
        varchar name UK
    }
    users {
        bigint id PK
        varchar email UK
        bigint university_id FK
        bigint major_id FK
        varchar status
    }
    roles {
        bigint id PK
        varchar code UK
    }
    user_roles {
        bigint user_id PK, FK
        bigint role_id PK, FK
    }
    refresh_tokens {
        bigint id PK
        bigint user_id FK
        bytea token_hash UK
    }
    listings {
        bigint id PK
        bigint seller_id FK
        bigint major_id FK
        bigint subject_id FK
        bigint category_id FK
        bigint price_vnd
        varchar status
    }
    listing_images {
        bigint id PK
        bigint listing_id FK
        varchar object_key UK
        integer position
    }
    orders {
        bigint id PK
        bigint listing_id FK
        bigint buyer_id FK
        bigint price_vnd
        varchar status
    }
    universities ||..o{ majors : "Thuộc trường"
    universities |o..o{ users : "Trường trên hồ sơ"
    majors |o..o{ users : "Ngành trên hồ sơ"
    users ||--o{ user_roles : "Người nhận quyền"
    roles ||--o{ user_roles : "Quyền được cấp"
    users ||..o{ refresh_tokens : "Chủ phiên"
    users ||..o{ listings : "Chủ bài"
    majors ||..o{ listings : "Ngành của bài"
    subjects ||..o{ listings : "Môn chính"
    categories ||..o{ listings : "Danh mục"
    listings ||..o{ listing_images : "Bài chứa ảnh"
    listings ||..o{ orders : "Bản sách được yêu cầu"
    users ||..o{ orders : "Người mua"
```

### 4.3. Từ đánh giá đến hai bên giao dịch

Chỉ giữ các cạnh trong phạm vi giao dịch. Từ `reviews.order_id` tìm đơn, theo `orders.buyer_id` tìm người mua, theo `orders.listing_id` tìm bài rồi `listings.seller_id` tìm người bán.

```mermaid
erDiagram
    users {
        bigint id PK
        varchar email UK
        varchar status
    }
    listings {
        bigint id PK
        bigint seller_id FK
        bigint price_vnd
        varchar status
    }
    orders {
        bigint id PK
        bigint listing_id FK
        bigint buyer_id FK
        bigint price_vnd
        varchar status
    }
    reviews {
        bigint id PK
        bigint order_id FK, UK
        smallint rating
    }
    users ||..o{ listings : "Chủ bài"
    listings ||..o{ orders : "Bản sách được yêu cầu"
    users ||..o{ orders : "Người mua"
    orders ||..o| reviews : "Đơn đã hoàn tất"
```

<a id="s5"></a>

## 5. Từ điển dữ liệu (Data Dictionary)

Cột NULL ghi **Không** nghĩa là `NOT NULL`. Dấu — chỉ không có mặc định hoặc điều kiện bổ sung. Mỗi so sánh, `IN` hoặc `BETWEEN` ở cột ràng buộc là `CHECK` trên cột tương ứng. “Không trống” dùng `CHECK (btrim(name) <> '')` với tên cột thực tế. Với cột tùy chọn, điều kiện so sánh chỉ giới hạn giá trị khác `NULL`. Xem §6 theo từng FK để biết chính sách xóa và §11 theo tên bảng để biết chỉ mục.

### 5.1. `universities` — Trường đại học

MVP 1.0. Mã trường ổn định dù đổi tên. Một trường có thể chưa có ngành.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| code | VARCHAR(32) | — | Không | — | UNIQUE, không trống | Mã trường |
| name | VARCHAR(200) | — | Không | — | Không trống | Tên đầy đủ |

### 5.2. `majors` — Ngành theo trường

MVP 1.0. Một ngành chỉ thuộc một trường. Cấm chuyển ngành đã dùng sang trường khác để bảo toàn phân loại.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| university_id | BIGINT | FK → universities.id | Không | — | — | Thuộc trường |
| code | VARCHAR(40) | — | Không | — | Không trống | Mã ngành trong trường |
| name | VARCHAR(160) | — | Không | — | Không trống | Tên ngành |

`UNIQUE (university_id, code)`. Chuẩn hóa mã và loại khoảng trắng ở hai đầu trước khi ghi.

### 5.3. `subjects` — Môn học dùng chung

MVP 1.0. Mã chung phân biệt các môn cùng tên. Không suy ra chương trình đào tạo từ môn.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| code | VARCHAR(40) | — | Không | — | UNIQUE, không trống | Mã môn |
| name | VARCHAR(160) | — | Không | — | Không trống | Tên môn |

### 5.4. `categories` — Phân loại sách

MVP 1.0. Một danh mục có thể dùng cho nhiều môn thông qua các bài đăng.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| name | VARCHAR(100) | — | Không | — | UNIQUE, không trống | Tên danh mục đã chuẩn hóa |

### 5.5. `users` — Danh tính và hồ sơ

MVP 1.0. Có thể đăng ký trước khi khai trường. Khi chọn ngành, service buộc trường khai báo khớp trường của ngành. Hồ sơ không quyết định phân loại bài.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| email | VARCHAR(254) | — | Không | — | UNIQUE, không trống | Email chuẩn hóa theo §9.2 |
| password_hash | VARCHAR(100) | — | Không | — | Không trống | Chuỗi BCrypt do auth tạo |
| display_name | VARCHAR(100) | — | Không | — | Không trống | Tên công khai, có thể trùng |
| university_id | BIGINT | FK → universities.id | Có | NULL | — | Trường trên hồ sơ |
| major_id | BIGINT | FK → majors.id | Có | NULL | — | Ngành trên hồ sơ |
| status | VARCHAR(16) | — | Không | 'ACTIVE' | IN ('ACTIVE', 'LOCKED') | Trạng thái truy cập |
| email_verified_at | TIMESTAMPTZ | — | Có | NULL | — | Lần xác minh email hiện hành, thêm từ 1.1 |
| created_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Thời điểm tạo |
| updated_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Lần ghi gần nhất |

`CHECK (email = lower(btrim(email)))` và `CHECK (major_id IS NULL OR university_id IS NOT NULL)`. Kiểm tra cặp trường–ngành ở §7.1.

### 5.6. `roles` — Vai trò hệ thống

MVP 1.0. Nạp sẵn hai vai trò. GUEST là khách chưa đăng nhập.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| code | VARCHAR(16) | — | Không | — | UNIQUE, không trống, IN ('USER', 'ADMIN') | Mã thuộc USER, ADMIN |

### 5.7. `user_roles` — Gán vai trò

MVP 1.0. Khóa chính ghép ngăn gán trùng. Tạo tài khoản và gán USER trong cùng giao dịch.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| user_id | BIGINT | PK, FK → users.id | Không | — | PK ghép | Người nhận quyền |
| role_id | BIGINT | PK, FK → roles.id | Không | — | PK ghép | Quyền được cấp |
| created_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Thời điểm tạo |

### 5.8. `refresh_tokens` — Quản lý phiên làm mới

MVP 1.0. Mỗi lần cấp sinh một dòng. Nhiều thiết bị có thể có phiên độc lập. Xem §9.2 về xoay vòng.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| user_id | BIGINT | FK → users.id | Không | — | — | Chủ phiên |
| token_hash | BYTEA | — | Không | — | UNIQUE, octet_length(token_hash) = 32 | Giá trị băm 32 byte |
| created_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Thời điểm tạo |
| expires_at | TIMESTAMPTZ | — | Không | — | > created_at | Hạn sử dụng |
| revoked_at | TIMESTAMPTZ | — | Có | NULL | >= created_at | Thời điểm thu hồi |

### 5.9. `listings` — Một bản sách vật lý

MVP 1.0. Chủ bài cố định. Trường bắt buộc được xác định duy nhất qua ngành. Chỉ luồng §10 được phép thay đổi khả dụng sau khi tạo.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| seller_id | BIGINT | FK → users.id | Không | — | — | Chủ bài |
| title | VARCHAR(255) | — | Không | — | Không trống | Tên sách |
| description | TEXT | — | Có | NULL | — | Mô tả bổ sung |
| major_id | BIGINT | FK → majors.id | Không | — | — | Ngành của bài |
| subject_id | BIGINT | FK → subjects.id | Không | — | — | Môn chính |
| category_id | BIGINT | FK → categories.id | Không | — | — | Danh mục |
| price_vnd | BIGINT | — | Không | — | >= 0 | Giá nguyên theo đồng |
| condition_code | VARCHAR(16) | — | Không | — | IN ('NEW', 'LIKE_NEW', 'GOOD', 'FAIR', 'POOR') | Tình trạng từ mới đến kém |
| status | VARCHAR(16) | — | Không | 'AVAILABLE' | IN ('AVAILABLE', 'RESERVED', 'SOLD', 'UNAVAILABLE') | Khả dụng theo §8 |
| withdrawn_at | TIMESTAMPTZ | — | Có | NULL | >= created_at | Thời điểm gỡ hoặc ngừng bán |
| created_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Thời điểm tạo |
| updated_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Lần ghi gần nhất |

`CHECK (withdrawn_at IS NULL OR status <> 'AVAILABLE')`. Ngừng bán trong lúc giữ không được làm mất trạng thái giữ.

### 5.10. `listing_images` — Ảnh có thứ tự

MVP 1.0. Một bài có thể chưa có ảnh. Mỗi tệp thuộc một bài, vị trí chỉ duy nhất trong bài đó.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| listing_id | BIGINT | FK → listings.id | Không | — | — | Bài chứa ảnh |
| object_key | VARCHAR(512) | — | Không | — | UNIQUE, không trống | Khóa tệp trong kho ảnh |
| position | INTEGER | — | Không | — | >= 1 | Thứ tự hiển thị |
| created_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Thời điểm tạo |

`UNIQUE (listing_id, position)`. Xem cách chọn ảnh bìa ở §7.2.

### 5.11. `orders` — Yêu cầu mua và lịch sử

MVP 1.0. Người mua và bài bất biến. Truy ra người bán qua bài. Hai ô liên hệ tương ứng hai vai trò cố định trong đơn, xem §9.3.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| listing_id | BIGINT | FK → listings.id | Không | — | — | Bản sách được yêu cầu |
| buyer_id | BIGINT | FK → users.id | Không | — | — | Người mua |
| price_vnd | BIGINT | — | Không | — | >= 0 | Giá niêm yết lúc đặt |
| status | VARCHAR(16) | — | Không | 'PENDING' | IN ('PENDING', 'CONFIRMED', 'REJECTED', 'CANCELLED', 'EXPIRED', 'COMPLETED') | Trạng thái hiện hành |
| rejection_reason | VARCHAR(24) | — | Có | NULL | IN ('MANUAL', 'OTHER_SELECTED') | Phân biệt hai cách từ chối |
| buyer_contact | VARCHAR(255) | — | Có | NULL | — | Liên hệ do người mua nhập |
| seller_contact | VARCHAR(255) | — | Có | NULL | — | Liên hệ do người bán nhập |
| created_at | TIMESTAMPTZ | — | Không | — | — | Mốc quyết định tạo đơn |
| expires_at | TIMESTAMPTZ | — | Không | — | §5.11 | Hạn chờ ban đầu |
| confirmed_at | TIMESTAMPTZ | — | Có | NULL | — | Thời điểm được chọn |
| closed_at | TIMESTAMPTZ | — | Có | NULL | — | Thời điểm ghi kết thúc |
| updated_at | TIMESTAMPTZ | — | Không | — | >= created_at | Mốc quyết định sau khóa theo §10.2, kể cả khi tạo |

Các điều kiện sau áp dụng trên cùng dòng. Hai chỉ mục duy nhất có điều kiện ở §10.1 bổ sung ràng buộc giữa các dòng.

```sql
CHECK (expires_at = created_at + INTERVAL '24 hours'),
CHECK ((status = 'REJECTED') = (rejection_reason IS NOT NULL)),
CHECK (status = 'CONFIRMED' OR
       (buyer_contact IS NULL AND seller_contact IS NULL)),
CHECK ((status IN ('REJECTED','CANCELLED','EXPIRED','COMPLETED'))
       = (closed_at IS NOT NULL)),
CHECK (closed_at IS NULL OR closed_at >= created_at),
CHECK (status <> 'EXPIRED' OR closed_at >= expires_at),
CHECK (status NOT IN ('REJECTED','CANCELLED') OR
       confirmed_at IS NOT NULL OR closed_at < expires_at),
CHECK (status NOT IN ('CONFIRMED','COMPLETED') OR confirmed_at IS NOT NULL),
CHECK (confirmed_at IS NULL OR
       (status IN ('CONFIRMED','CANCELLED','COMPLETED')
        AND confirmed_at >= created_at AND confirmed_at < expires_at
        AND (closed_at IS NULL OR closed_at >= confirmed_at)))
```

### 5.12. `verification_tokens` — Xác minh và khôi phục

Bản 1.1. F18–F19. Một yêu cầu gắn tài khoản, email đích và mục đích cụ thể. Mã thay thế vô hiệu hóa mã cũ cùng mục đích.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| user_id | BIGINT | FK → users.id | Không | — | — | Người nhận |
| request_key | BYTEA | — | Không | — | UNIQUE, octet_length(request_key) = 16 | Định danh ngẫu nhiên công khai của yêu cầu OTP |
| target_email | VARCHAR(254) | — | Không | — | Không trống | Email chuẩn tại lúc gửi |
| purpose | VARCHAR(24) | — | Không | — | IN ('VERIFY_EMAIL', 'RESET_PASSWORD') | Loại yêu cầu |
| token_hash | BYTEA | — | Không | — | UNIQUE, octet_length(token_hash) = 32 | Mã xác thực có khóa, 32 byte |
| created_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Thời điểm tạo |
| expires_at | TIMESTAMPTZ | — | Không | — | > created_at | Hạn dùng |
| used_at | TIMESTAMPTZ | — | Có | NULL | >= created_at | Lần dùng duy nhất |
| revoked_at | TIMESTAMPTZ | — | Có | NULL | >= created_at | Thời điểm vô hiệu hóa |

`CHECK (used_at IS NULL OR (revoked_at IS NULL AND used_at < expires_at))`.

### 5.13. `favorites` — Lưu bài yêu thích

Bản 1.1. F20. Khóa ghép chống lưu trùng. Khi đọc vẫn kiểm tra quyền xem bài.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| user_id | BIGINT | PK, FK → users.id | Không | — | PK ghép | Người lưu |
| listing_id | BIGINT | PK, FK → listings.id | Không | — | PK ghép | Bài được lưu |
| created_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Thời điểm tạo |

### 5.14. `reviews` — Chấm người bán

Bản 1.1. F21. Tối đa một dòng mỗi đơn. Danh tính hai bên lấy từ đơn và bài theo §9.4.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| order_id | BIGINT | FK → orders.id | Không | — | UNIQUE | Đơn đã hoàn tất |
| rating | SMALLINT | — | Không | — | BETWEEN 1 AND 5 | Số sao |
| comment | TEXT | — | Có | NULL | — | Nhận xét |
| created_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Thời điểm tạo |

### 5.15. `notifications` — Sự kiện đơn hàng

Bản 1.1. F22. Đề xuất ghi cùng giao dịch đơn từ 1.1, chỉ phát ra ngoài sau commit. Người nhận phải là bên tương ứng của đơn.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| recipient_id | BIGINT | FK → users.id | Không | — | — | Người nhận |
| order_id | BIGINT | FK → orders.id | Không | — | — | Đơn phát sinh sự kiện |
| event_type | VARCHAR(24) | — | Không | — | IN ('ORDER_CREATED', 'ORDER_CONFIRMED') | Sự kiện cho người bán hoặc người mua |
| created_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Thời điểm tạo |
| read_at | TIMESTAMPTZ | — | Có | NULL | >= created_at | Lần đầu đọc |

### 5.16. `conversations` — Hội thoại hai bên

Bản 2.0. F26. Đề xuất một hội thoại tùy chọn mỗi đơn, hai thành viên suy ra từ đơn. Không sao chép dữ liệu liên hệ.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| order_id | BIGINT | FK → orders.id | Không | — | UNIQUE | Đơn xác định hai bên |
| created_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Thời điểm tạo |

### 5.17. `messages` — Lịch sử tin nhắn

Bản 2.0. F26. Kiểm tra tư cách thành viên khi gửi, đăng ký nhận và đọc lại. Sắp theo thời điểm rồi mã.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| conversation_id | BIGINT | FK → conversations.id | Không | — | — | Hội thoại chứa tin |
| sender_id | BIGINT | FK → users.id | Không | — | — | Thành viên gửi |
| body | TEXT | — | Không | — | Không trống | Nội dung tin |
| created_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Thời điểm tạo |

### 5.18. `reports` — Báo cáo vi phạm

Mở rộng. F35 chưa xếp phiên bản. Mỗi báo cáo nhắm đúng một tài khoản hoặc một bài. ADMIN xử lý vi phạm theo F23 không có quyền duyệt đơn thay chủ.

| Tên cột | Kiểu PostgreSQL | PK/FK | NULL | Mặc định | Ràng buộc | Mô tả |
| --- | --- | --- | --- | --- | --- | --- |
| id | BIGINT | PK | Không | Tự sinh | IDENTITY | Định danh |
| reporter_id | BIGINT | FK → users.id | Không | — | — | Người báo cáo |
| target_user_id | BIGINT | FK → users.id | Có | NULL | — | Tài khoản bị báo cáo |
| target_listing_id | BIGINT | FK → listings.id | Có | NULL | — | Bài bị báo cáo |
| reason | TEXT | — | Không | — | Không trống | Lý do |
| status | VARCHAR(16) | — | Không | 'OPEN' | IN ('OPEN', 'RESOLVED', 'DISMISSED') | Chờ xử lý, đã xử lý hoặc bác bỏ |
| handled_by | BIGINT | FK → users.id | Có | NULL | — | Quản trị viên xử lý |
| created_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Thời điểm tạo |
| updated_at | TIMESTAMPTZ | — | Không | CURRENT_TIMESTAMP | — | Lần ghi gần nhất |

`CHECK (num_nonnulls(target_user_id, target_listing_id) = 1)` và `CHECK ((status = 'OPEN') = (handled_by IS NULL))`.

<a id="s6"></a>

## 6. Quan hệ giữa các bảng

Cột Cardinality ghi lần lượt số dòng đích cho mỗi dòng nguồn và số dòng nguồn cho mỗi dòng đích. Chẳng hạn, một đánh giá có đúng một đơn, một đơn có tối đa một đánh giá.

| Bảng nguồn | Khóa ngoại | Bảng đích | Khóa được tham chiếu | Cardinality | ON DELETE | ON UPDATE | Giải thích |
| --- | --- | --- | --- | --- | --- | --- | --- |
| majors | university_id | universities | id | 1 ↔ 0..N | RESTRICT | NO ACTION | Thuộc trường |
| users | university_id | universities | id | 0..1 ↔ 0..N | RESTRICT | NO ACTION | Trường trên hồ sơ |
| users | major_id | majors | id | 0..1 ↔ 0..N | RESTRICT | NO ACTION | Ngành trên hồ sơ |
| user_roles | user_id | users | id | 1 ↔ 0..N | CASCADE | NO ACTION | Người nhận quyền |
| user_roles | role_id | roles | id | 1 ↔ 0..N | CASCADE | NO ACTION | Quyền được cấp |
| refresh_tokens | user_id | users | id | 1 ↔ 0..N | CASCADE | NO ACTION | Chủ phiên |
| listings | seller_id | users | id | 1 ↔ 0..N | RESTRICT | NO ACTION | Chủ bài |
| listings | major_id | majors | id | 1 ↔ 0..N | RESTRICT | NO ACTION | Ngành của bài |
| listings | subject_id | subjects | id | 1 ↔ 0..N | RESTRICT | NO ACTION | Môn chính |
| listings | category_id | categories | id | 1 ↔ 0..N | RESTRICT | NO ACTION | Danh mục |
| listing_images | listing_id | listings | id | 1 ↔ 0..N | CASCADE | NO ACTION | Bài chứa ảnh |
| orders | listing_id | listings | id | 1 ↔ 0..N | RESTRICT | NO ACTION | Bản sách được yêu cầu |
| orders | buyer_id | users | id | 1 ↔ 0..N | RESTRICT | NO ACTION | Người mua |
| verification_tokens | user_id | users | id | 1 ↔ 0..N | CASCADE | NO ACTION | Người nhận |
| favorites | user_id | users | id | 1 ↔ 0..N | CASCADE | NO ACTION | Người lưu |
| favorites | listing_id | listings | id | 1 ↔ 0..N | CASCADE | NO ACTION | Bài được lưu |
| reviews | order_id | orders | id | 1 ↔ 0..1 | RESTRICT | NO ACTION | Đơn đã hoàn tất |
| notifications | recipient_id | users | id | 1 ↔ 0..N | RESTRICT | NO ACTION | Người nhận |
| notifications | order_id | orders | id | 1 ↔ 0..N | RESTRICT | NO ACTION | Đơn phát sinh sự kiện |
| conversations | order_id | orders | id | 1 ↔ 0..1 | RESTRICT | NO ACTION | Đơn xác định hai bên |
| messages | conversation_id | conversations | id | 1 ↔ 0..N | RESTRICT | NO ACTION | Hội thoại chứa tin |
| messages | sender_id | users | id | 1 ↔ 0..N | RESTRICT | NO ACTION | Thành viên gửi |
| reports | reporter_id | users | id | 1 ↔ 0..N | RESTRICT | NO ACTION | Người báo cáo |
| reports | target_user_id | users | id | 0..1 ↔ 0..N | RESTRICT | NO ACTION | Tài khoản bị báo cáo |
| reports | target_listing_id | listings | id | 0..1 ↔ 0..N | RESTRICT | NO ACTION | Bài bị báo cáo |
| reports | handled_by | users | id | 0..1 ↔ 0..N | RESTRICT | NO ACTION | Quản trị viên xử lý |

**RESTRICT** chặn xóa cha ngay khi còn tham chiếu. Giữ người mua, chủ bài, bài, đơn và đánh giá. Tài khoản có lịch sử chỉ bị khóa khi cần. Gỡ bài cập nhật `withdrawn_at` và khả dụng, giữ nguyên mã. Cấm xóa vật lý đơn và sửa đơn kết thúc trên mọi đường ghi nghiệp vụ.

**CASCADE** chỉ dọn dữ liệu phụ thuộc khi thực sự xóa cha hợp lệ, như phiên, phân quyền, ảnh và yêu thích. Gỡ mềm không kích hoạt cơ chế này. Tệp ảnh ngoài PostgreSQL được dọn riêng sau commit.

**NO ACTION** cho cập nhật khóa vì mã bất biến. Với FK không trì hoãn, vi phạm bị phát hiện trong câu lệnh. Khác với RESTRICT, kiểm tra NO ACTION có thể hoãn nếu khai báo FK cho phép trì hoãn. Không dùng **SET NULL** vì sẽ mất dấu tham chiếu hoặc tạo cặp hồ sơ không nhất quán. FK tùy chọn cho phép thiếu thông tin ban đầu, không ngụ ý được xóa cha đang dùng.

<a id="s7"></a>

## 7. Thiết kế dữ liệu phục vụ tìm kiếm

### 7.1. Phân loại học tập

Tên ngành tự nhập dễ tạo nhiều biến thể cho cùng ngành. Một danh sách ngành toàn quốc lại cần bảng nối để biết trường nào đào tạo ngành nào. Đề xuất mỗi dòng `majors` là một ngành tại một trường, khóa nghiệp vụ là cặp trường và mã ngành. Hai trường có thể dùng cùng mã, đổi lại tên ngành có thể lặp. Tìm một ngành cụ thể bằng mã định danh của dòng, tìm theo trường bằng phép nối từ ngành. Chưa cần chuẩn đối chiếu ngành giữa các trường.

Khi tạo hoặc sửa bài, yêu cầu cả trường và ngành. Service tra `majors.id = :major_id AND university_id = :university_id`, từ chối nếu không khớp. Chỉ lưu `major_id` bắt buộc nên không thể lưu hai tham chiếu mâu thuẫn trên bài. Không chuyển ngành sang trường khác, tạo mã mới nếu cần. Hồ sơ cho phép chọn trường trước, nên lưu riêng cả hai FK và kiểm tra cặp bằng cùng truy vấn khi có ngành. Đổi trường phải xóa lựa chọn ngành cũ hoặc chọn lại hợp lệ.

Khi sửa hồ sơ, khóa dòng `users` trước khi ghép dữ liệu hiện hành với các trường được gửi lên, kiểm tra cặp cuối cùng và ghi cả hai cột trong cùng giao dịch. Hai FK độc lập không tự kiểm tra được cặp này. Với dữ liệu học vụ, `ON UPDATE NO ACTION` trên FK tham chiếu `majors.id` không chặn đổi `majors.university_id`. Dùng trigger `BEFORE UPDATE` chặn đổi trường hoặc mã định danh nghiệp vụ của ngành. Không tái sử dụng dòng trường, ngành hay môn cho một đối tượng khác. Sửa lỗi chính tả chỉ đổi nhãn hiển thị, thay đổi ý nghĩa phải tạo dòng mới.

Mỗi bài có đúng một môn chính toàn cục và một danh mục. Môn có thể phục vụ nhiều ngành. Không có quy tắc đã duyệt về danh sách môn hợp lệ cho từng ngành. Chỉ thêm bảng nối khi cần quản lý chương trình học hoặc gắn nhiều môn mỗi bài. Hồ sơ có thể gợi ý giá trị ban đầu, truy vấn luôn dùng phân loại của bài.

### 7.2. Ảnh và kết quả công khai

Chủ bài tải ảnh sau khi kiểm tra loại, kích thước và nội dung. Lưu khóa đối tượng như mã tệp Cloudinary, dựng URL tại tầng trả dữ liệu. Kiểm tra lại BR-013 trước khi gắn ảnh. Không giữ khóa PostgreSQL trong lúc tải tệp. Dọn tệp mồ côi nếu gắn thất bại. Sắp `position ASC`, vị trí nhỏ nhất làm bìa. Khi hoán đổi, dùng vị trí dương tạm chưa dùng dưới khóa bài để tránh trùng giữa chừng.

Ví dụ truy vấn có đủ bộ lọc. Service chỉ thêm biểu thức cho tham số được truyền, dùng tham số ràng buộc, thoát ký tự đại diện trong mẫu tên nếu tìm chuỗi nguyên văn. Mã tình trạng ở §5.9 là thang đề xuất, từ sách mới, như mới, tốt, trung bình đến kém.

```sql
SELECT l.id, l.title, l.price_vnd, l.created_at, l.condition_code,
       u.display_name, cover.object_key
FROM listings l
JOIN majors m ON m.id = l.major_id
JOIN users u ON u.id = l.seller_id
LEFT JOIN LATERAL (
    SELECT i.object_key FROM listing_images i
    WHERE i.listing_id = l.id ORDER BY i.position LIMIT 1
) cover ON TRUE
WHERE l.status = 'AVAILABLE' AND l.withdrawn_at IS NULL
  AND l.title ILIKE :title_pattern
  AND m.university_id = :university_id AND l.major_id = :major_id
  AND l.subject_id = :subject_id AND l.category_id = :category_id
  AND l.condition_code = :condition_code
  AND l.price_vnd >= :min_price AND l.price_vnd <= :max_price
ORDER BY l.price_vnd ASC, l.id ASC
LIMIT :page_size OFFSET :offset_rows;
```

Mẫu `%giải thuật%` tìm chuỗi con, không cam kết bỏ dấu. Ví dụ AC-019, giá 50.000 đồng vẫn khớp trần 50.000 nhưng vượt trần 49.000. Từ chối khoảng đảo, trang âm hoặc kích thước ngoài giới hạn. Chỉ cho phép sắp theo giá hoặc `created_at`, cùng chiều tăng hoặc giảm với `id` để phá hòa. Khi dữ liệu đổi giữa các trang, OFFSET có thể bỏ sót hoặc lặp bài. Có thể chuyển sang phân trang theo cặp giá trị cuối khi đo thấy cần.

Phép nối bên trái lấy tối đa một ảnh mỗi bài nên không nhân số dòng trước phân trang. Chi tiết tải toàn bộ ảnh theo vị trí. Danh sách và chi tiết công khai cùng lọc khả dụng. Chỉ tên hiển thị là thông tin cá nhân được trả công khai.

<a id="s8"></a>

## 8. Thiết kế trạng thái bài đăng và đơn hàng

### 8.1. Bài đăng

Các mã dưới đây biểu diễn ý nghĩa đã chốt tại BR-005, BR-007, BR-009, BR-011 và BR-013. Cột `withdrawn_at` ghi riêng việc gỡ để quyết định có được mở lại khi bỏ giữ.

| Mã đề xuất | Ý nghĩa | Chuyển hợp lệ |
| --- | --- | --- |
| AVAILABLE | Đang bán, chưa gỡ, không có đơn giữ hoặc hoàn tất | Tạo bài ở trạng thái này. Chủ sửa hoặc gỡ khi không có đơn hoạt động. Gỡ sang UNAVAILABLE, xác nhận sang RESERVED |
| RESERVED | Đúng một đơn CONFIRMED xác định bên giữ | Hủy sang AVAILABLE nếu đủ điều kiện, nếu không sang UNAVAILABLE. Hoàn tất sang SOLD |
| UNAVAILABLE | Không còn bán, không có đơn giữ, bài đã gỡ hoặc mất hiệu lực | Không có luồng mở lại trực tiếp trong MVP |
| SOLD | Đúng một đơn COMPLETED | Kết thúc vĩnh viễn |

Không cho người dùng đặt trực tiếp trạng thái. Khi mở lại phải xác nhận bài còn hiệu lực, chưa gỡ, chưa ngừng bán, không bị ẩn và chưa bán. MVP chặn chủ gỡ trong lúc giữ. Nếu bài mất hiệu lực do biện pháp quản trị sau này, ghi dấu ngừng bán dưới khóa, giữ nguyên đơn đang giữ đến khi có quyết định hợp lệ.

### 8.2. Đơn hàng

| Nguồn | Đích và ý nghĩa | Tác nhân và điều kiện | Tác động | Quy tắc |
| --- | --- | --- | --- | --- |
| Chưa có | PENDING, chờ xét | USER khác chủ, đang bán, không trùng | Đặt hạn 24 giờ, chưa giữ | BR-003 đến BR-006 |
| PENDING | CONFIRMED, được chọn | Chủ bài, còn hạn, đang bán | Giữ sách, xử lý toàn bộ đơn cạnh tranh | BR-007, BR-008 |
| PENDING | REJECTED, từ chối riêng | Chủ bài, còn hạn | MANUAL, không đổi sách | BR-003, BR-008 |
| PENDING | REJECTED, bị loại | Hệ thống, còn hạn và đơn khác thắng | OTHER_SELECTED, giữ nguyên kết quả thắng | BR-008 |
| PENDING | EXPIRED, hết hạn | Hệ thống, từ đúng hạn | Kết thúc chờ, không đổi sách | BR-010 |
| PENDING | CANCELLED, rút yêu cầu | Người mua, còn hạn | Chỉ kết thúc đơn này | BR-009 |
| CONFIRMED | CANCELLED, hủy giữ | Một trong hai bên xác nhận chưa bàn giao | Bỏ giữ, xét mở lại, xóa liên hệ | BR-009, BR-015 |
| CONFIRMED | COMPLETED, đã nhận | Chỉ người mua xác nhận đã nhận | Đánh dấu đã bán, xóa liên hệ | BR-011, BR-014, BR-015 |

BR-012 cấm mọi chuyển khác, cả tự chuyển, hoàn tất thẳng từ PENDING và diễn giải lệnh rút thành hủy giữ. REJECTED, EXPIRED, CANCELLED và COMPLETED chỉ đọc. CONFIRMED không trở về chờ, không bị từ chối hay tự hết hạn. Giao nhận thực tế dựa vào khai báo trung thực. Đã giao thì không được hủy. Nếu người mua quên xác nhận, sách vẫn được giữ.

<a id="s9"></a>

## 9. Ràng buộc nghiệp vụ và tính toàn vẹn dữ liệu

### 9.1. Ma trận truy xuất

| Mã BR | Quy tắc nghiệp vụ | Bảng liên quan | Cơ chế bảo vệ | Tầng chịu trách nhiệm |
| --- | --- | --- | --- | --- |
| BR-001 | Danh tính, USER mặc định, hồ sơ chính chủ | users, roles, user_roles, refresh_tokens | Phiên, PK ghép, danh sách trường cho sửa | Security, auth, user, PostgreSQL |
| BR-002 | Chủ bài cố định, sửa đúng quyền | listings, listing_images | FK và đối chiếu chủ, cấm đổi seller_id | listing |
| BR-003 | Đơn gắn hai bên, chỉ chủ quyết định | orders, listings, users | FK bắt buộc, kiểm tra người gọi khi đọc và ghi | order, listing |
| BR-004 | Cấm tự mua | orders, listings | So buyer_id với seller_id dưới khóa | order |
| BR-005 | Một bản, nhiều người chờ khi đang bán | listings, orders | Khóa bài, xét khả dụng, không ép duy nhất tên sách | listing, order |
| BR-006 | Một yêu cầu hoạt động mỗi người mỗi bài | orders | Xử lý hạn và chỉ mục duy nhất có điều kiện | order, PostgreSQL |
| BR-007 | Một đơn giữ, quyết định nguyên tử | orders, listings | Khóa chung, giao dịch, chỉ mục §10.1 | order, listing, PostgreSQL |
| BR-008 | Phân biệt hai cách từ chối | orders | CHECK lý do, cập nhật cùng giao dịch | order, PostgreSQL |
| BR-009 | Hủy đúng bên và điều kiện mở lại | orders, listings | Kiểm tra nguồn, khai báo, bỏ giữ dưới khóa | order, listing |
| BR-010 | Hạn chờ đúng 24 giờ | orders | CHECK hạn, xét trực tiếp và quét nền | order, PostgreSQL |
| BR-011 | Người mua hoàn tất, cấm bán lại | orders, listings | SOLD, chỉ mục kết hợp, cấm sửa lịch sử | order, listing, PostgreSQL |
| BR-012 | Chỉ chuyển đúng sự kiện | orders | Kiểm tra nguồn sau khóa và bảng §8.2 | order |
| BR-013 | Bảo vệ bài có đơn hoạt động | listings, listing_images, orders | Điều phối sửa, gỡ và ảnh theo §10.2 | order, listing |
| BR-014 | Thanh toán ngoài nền tảng | orders | Không coi hoàn tất là bằng chứng trả tiền | order |
| BR-015 | Liên hệ tự nguyện theo đơn | orders | CHECK, phân quyền và xóa khi kết thúc | order, PostgreSQL |

### 9.2. Danh tính, vai trò và vòng đời token

- Chuẩn hóa email bằng `lower(btrim(...))` khi đăng ký và tra cứu, kiểm tra định dạng trước khi lưu. Đề xuất coi cả địa chỉ không phân biệt hoa thường. UNIQUE xử lý cả đăng ký song song. Chỉ lưu BCrypt, không trả giá trị băm. Đăng ký chỉ gán USER. ADMIN cần thêm USER để giao dịch và vẫn chịu kiểm tra tài nguyên.
- Kiểm tra chữ ký, hạn JWT truy cập, trạng thái ACTIVE và quyền hiện hành. Không lưu JWT thô. Khi làm mới, dùng giá trị băm SHA-256 của token ngẫu nhiên để tra mã chủ mà chưa khóa phiên. Khóa tài khoản trước, sau đó khóa và đọc lại phiên theo giá trị băm, cùng thứ tự với luồng đặt lại mật khẩu. Kiểm tra lại trạng thái tài khoản, chủ phiên, hạn tại thời điểm sau khóa và `revoked_at IS NULL`. Thu hồi dòng cũ và tạo dòng mới cùng chủ trong một giao dịch. Hai lần dùng song song chỉ một lần thành công. Đăng xuất thu hồi phiên tương ứng. Từ chối dòng thiếu, đã thu hồi hoặc đến hạn dù chưa dọn.
- Từ 1.1, với mã dùng một lần (OTP), lưu HMAC-SHA-256 có khóa bí mật ngoài cơ sở dữ liệu, ràng buộc với mã yêu cầu ngẫu nhiên `request_key`, tài khoản, email đích, mục đích và mã nhập. Trả mã yêu cầu để bên gọi gửi lại khi xác minh. Giới hạn số lần thử và thời hạn. Khi cấp lại hoặc dùng, khóa tài khoản rồi dòng yêu cầu, kiểm tra email hiện hành, mục đích, giá trị băm, hạn, chưa dùng và chưa thu hồi. Đánh dấu `used_at` cùng giao dịch với ghi `email_verified_at` hoặc đổi BCrypt và thu hồi phiên làm mới. Đổi email phải xóa dấu xác minh và vô hiệu hóa yêu cầu cũ.
- Tác vụ nền có thể xóa token sau hạn. Không ghi mật khẩu, mã, token hoặc dữ liệu liên hệ vào nhật ký. Không cần Redis để kiểm tra hiệu lực.

### 9.3. Liên hệ riêng theo đơn

Đề xuất mỗi bên có một ô tùy chọn, có thể tự xóa. Dưới khóa §10.2, lấy danh tính từ phiên, đối chiếu đúng đơn CONFIRMED rồi chọn cột theo bên gọi. Không cho ghi hộ, không điền sẵn email. Đọc bằng truy vấn giới hạn đồng thời theo đơn, trạng thái và tư cách hai bên. Không trả qua bài, hồ sơ công khai, tìm kiếm, thông báo hay lịch sử. ADMIN ngoài đơn không có ngoại lệ.

Khi hủy hoặc hoàn tất, đặt cả hai cột về NULL trong cùng lần cập nhật trạng thái. Không lưu bản sao nghiệp vụ. Nếu chưa hoàn tất, dữ liệu còn đến lúc chủ động xóa hoặc kết thúc đơn, kể cả sau 24 giờ. Việc xóa logic khỏi dòng hiện hành không bảo đảm xóa ngay bản sao lưu hạ tầng.

### 9.4. Đánh giá người bán từ 1.1

`UNIQUE (order_id)` bảo vệ cả hai lần gửi đồng thời. `CHECK (rating BETWEEN 1 AND 5)` cùng NOT NULL giới hạn số sao. Hai điều kiện này không xác định quyền đánh giá.

Trong một giao dịch, đọc đơn và bài qua giao diện nghiệp vụ, kiểm tra USER hiện hành là `orders.buyer_id` và đơn đã COMPLETED. Vì đơn kết thúc và chủ bài bất biến, có thể chèn đánh giá ngay sau kiểm tra. Lấy người nhận từ `listings.seller_id`, không nhận mã hai bên từ khách hoặc lưu lặp trong đánh giá. Nếu vi phạm UNIQUE, rollback và báo xung đột. Không dùng CHECK truy vấn bảng khác.

<a id="s10"></a>

## 10. Kiểm soát giao dịch đồng thời

### 10.1. Hai chỉ mục bảo vệ hai điều kiện khác nhau

```sql
CREATE UNIQUE INDEX uq_orders_reserved_or_sold_listing
    ON orders (listing_id)
    WHERE status IN ('CONFIRMED', 'COMPLETED');

CREATE UNIQUE INDEX uq_orders_active_buyer_listing
    ON orders (buyer_id, listing_id)
    WHERE status IN ('PENDING', 'CONFIRMED');
```

Chỉ mục duy nhất có điều kiện (partial unique index) chỉ xét các dòng thỏa điều kiện. Chỉ mục thứ nhất mạnh hơn cách chỉ xét CONFIRMED. Khi chuyển sang COMPLETED, cùng dòng vẫn chiếm khóa của bài, chặn cả xác nhận mới lẫn một đơn hoàn tất thứ hai. Hủy giữ giải phóng khóa. Không tạo thêm chỉ mục duy nhất riêng cho CONFIRMED. Chỉ mục thứ hai cho phép B và C cùng chờ nhưng chặn hai lần đặt của B.

- `UNIQUE (listing_id)` chặn cả đơn thứ hai lẫn lịch sử. `UNIQUE (listing_id, status)` cấm nhiều PENDING hoặc REJECTED và vẫn cho một CONFIRMED tồn tại cùng một COMPLETED.
- Chỉ kiểm tra ở ứng dụng có thể khiến hai giao dịch cùng đọc thấy sách còn bán. FK chỉ chứng minh có dòng đích, không kiểm tra người mua khác chủ, quyền hay trạng thái trên bảng khác. Chỉ mục cũng không chặn PENDING trên bài SOLD hoặc tự từ chối đơn thua.
- Đồng hồ trôi không cập nhật dòng hay loại khóa khỏi chỉ mục. Không dùng `expires_at > now()` trong điều kiện chỉ mục vì biểu thức cần bất biến. Phải ghi EXPIRED thực sự. Xem [CREATE INDEX](https://www.postgresql.org/docs/current/sql-createindex.html).
- Bảo vệ bán vĩnh viễn dựa trên cả khóa duy nhất, dấu SOLD và tính bất biến của lịch sử. Khi triển khai, giới hạn quyền ghi của ứng dụng, dùng vai trò chạy ứng dụng không sở hữu bảng và không có quyền `DELETE` hay `TRUNCATE` trên `orders`. Đề xuất hai hàm kiểm tra tự động trước cập nhật (trigger `BEFORE UPDATE`). Trên `orders`, chặn sửa dòng kết thúc và thay đổi người mua, mã bài, giá lúc đặt, thời điểm tạo hoặc hạn. Trên `listings`, chặn thay chủ hoặc chuyển khỏi SOLD. Các bảo vệ này bổ sung cho service, không tự đồng bộ hai bảng nếu có đường ghi bỏ qua giao thức.

### 10.2. Biên giao dịch và thứ tự khóa

Theo [kiến trúc §9](architecture.md#s9), gọi `OrderService` qua proxy Spring với `@Transactional`, mức cô lập `READ COMMITTED`. `ListingService` và repository cùng nguồn dữ liệu, cùng luồng, cùng giao dịch `REQUIRED`. Mỗi giao dịch xử lý một bài. Nếu chỉ biết đơn, đầu tiên chỉ truy vấn mã bài. Sau đó thực hiện **các câu lệnh riêng** theo thứ tự sau.

```sql
SELECT * FROM listings WHERE id = :listing_id FOR UPDATE;

SELECT * FROM orders
WHERE listing_id = :listing_id
  AND (id = :order_id OR status IN ('PENDING','CONFIRMED','COMPLETED'))
ORDER BY id FOR UPDATE;

SELECT clock_timestamp() AS decision_time;
```

1. Khóa ghi bi quan trên bài là điểm chung kể cả khi chưa có đơn. Mọi thao tác đặt, duyệt, từ chối, rút, hủy, hoàn tất, hết hạn, ghi liên hệ, sửa, gỡ và thay ảnh đều khóa bài trước rồi đơn theo mã tăng dần. Không có đơn đích thì bỏ nhánh `id = :order_id`. Không khóa trước hàng loạt đơn từ tác vụ nền.
2. Ở [READ COMMITTED](https://www.postgresql.org/docs/current/transaction-iso.html), câu đọc đơn sau khi lấy được khóa bài thấy cả đơn vừa được giao dịch trước commit. Truy vấn lại một entity đã được JPA quản lý có thể vẫn trả về đối tượng cũ. Chỉ tra mã trước khi khóa, sau đó đọc các cột cần thiết bằng truy vấn khóa trả về giá trị trực tiếp hoặc dùng `EntityManager.refresh` với `PESSIMISTIC_WRITE` cho thực thể đã nạp, vẫn theo thứ tự khóa trên. Kiểm tra liên kết đơn–bài, quyền trước khi báo trạng thái, rồi kiểm tra nguồn, hạn và khả dụng.
3. Dùng một mốc `t` sau khi lấy đủ khóa cho cả nhóm. [clock_timestamp()](https://www.postgresql.org/docs/current/functions-datetime.html) phản ánh giờ thực, còn `now()` và `CURRENT_TIMESTAMP` lấy thời điểm đầu giao dịch, có thể đã cũ sau khi chờ. Truyền `t` vào các mốc ghi tương ứng, bao gồm `updated_at`. Từ `t >= expires_at`, hết hạn ưu tiên hơn mọi quyết định trên đơn chờ.
4. Bộ điều phối trong `order` xét BR-013 trực tiếp theo hạn, chặn sửa, gỡ, đổi giá, mô tả, tình trạng hoặc ảnh khi còn đơn hoạt động hoặc bài không đang bán. Gọi `listing` để kiểm tra chủ và ghi bài. Nếu gỡ trước, đặt sau bị chặn. Nếu đặt trước, gỡ sau bị chặn. Không giữ khóa khi chờ người dùng hoặc dịch vụ ngoài.

### 10.3. Bảy luồng ghi

Mỗi dòng dưới đây diễn ra trong một giao dịch theo §10.2. Khi kết thúc đơn, ghi `closed_at = t`. Không ghi đè kết quả nếu trạng thái nguồn đã đổi.

| Luồng | Kiểm tra và xử lý dưới khóa | Kết quả sau commit |
| --- | --- | --- |
| A. Đặt mua | Kiểm tra USER khác chủ, AVAILABLE, chưa gỡ, không có đơn CONFIRMED hay COMPLETED. Chuyển đơn chờ đến hạn sang EXPIRED, **đẩy cập nhật xuống PostgreSQL bằng flush trước khi gọi persist** vì Hibernate có thể chèn trước cập nhật. Xét trùng cặp, sao giá hiện tại, ghi created_at và updated_at bằng t, hạn bằng t cộng 24 giờ | PENDING, bài vẫn mở |
| B. Xác nhận | Chủ bài chọn đúng PENDING còn hạn, bài đang bán, không có đơn giữ hay đã hoàn tất. Ghi CONFIRMED và confirmed_at, gọi listing ghi RESERVED. Với mọi PENDING khác, đến hạn ghi EXPIRED, còn hạn ghi REJECTED với OTHER_SELECTED | Đúng một đơn giữ, không sót đơn chờ |
| C. Từ chối | Chủ bài, PENDING còn hạn. Ghi REJECTED với MANUAL | Đơn khác và bài không đổi |
| D. Rút | Chỉ người mua, PENDING còn hạn. Ghi CANCELLED | Không thay đổi khả dụng |
| E. Hủy giữ | Một bên xác nhận chưa giao, đúng đơn CONFIRMED của bài RESERVED. Xóa liên hệ, ghi CANCELLED, bỏ giữ. Xét đủ điều kiện §8.1 | AVAILABLE hoặc UNAVAILABLE, không hồi sinh đơn thua |
| F. Hết hạn | Tác vụ nền quét ứng viên theo hạn, nhóm theo bài, mở giao dịch riêng mỗi bài. Đọc lại và chỉ cập nhật PENDING có expires_at <= t | EXPIRED, chạy lại không đổi. Không tác động CONFIRMED |
| G. Hoàn tất | Người mua xác nhận đã nhận, đúng đơn CONFIRMED đang giữ bài RESERVED. Xóa liên hệ, ghi COMPLETED cùng SOLD | Bài ngừng bán vĩnh viễn, lịch sử còn nguyên |

Khi đọc, tính đơn chờ đến hạn là hết hạn dù lịch quét trễ. Trong B, C, D nếu đơn đích vừa đến hạn, ghi EXPIRED rồi trả kết quả nghiệp vụ bình thường qua proxy để **commit trước khi ánh xạ 409**. Không ném ngoại lệ gây rollback cho nhánh này. Với E và G, thiếu khai báo trả 400. Hai lệnh cạnh tranh kết thúc đơn chỉ lệnh đầu hợp lệ thắng.

**Lỗi ghi.** Kiểm tra số dòng cập nhật có điều kiện. Nếu không khớp dự kiến giữa chừng, lỗi khóa, lỗi ghi hoặc vi phạm ràng buộc, rollback toàn bộ, kể cả phần bài. Cấu hình `rollbackFor` cho ngoại lệ có kiểm tra cần hoàn tác. Bên ngoài giao dịch, phân loại SQLSTATE `23505` theo tên chỉ mục, ánh xạ trùng đơn hoặc mất lượt sang 409. Không tiếp tục dùng giao dịch lỗi. Nếu mất phản hồi commit, đọc lại trước khi thử lại.

Theo NFR-006, thiếu xác thực trả 401, sai quyền 403, thiếu tài nguyên 404. Chỉ báo thành công sau commit. Nhật ký NFR-010 ghi mã bài, mã đơn, tác nhân hoặc hệ thống, thời điểm, nguồn, đích, kết quả và nguyên nhân thất bại, loại bỏ dữ liệu nhạy cảm.

### 10.4. Hai xác nhận đồng thời

| Mốc | T1, chủ A chọn B | T2, chủ A chọn C | Dữ liệu đã commit |
| --- | --- | --- | --- |
| 1 | B đã đặt | C đặt cùng bài sau B | Hai PENDING còn hạn, AVAILABLE |
| 2 | Khóa bài, khóa đơn B rồi C theo mã | Xin khóa bài, phải chờ | Chưa thay đổi |
| 3 | Chọn B, giữ bài, loại C | Vẫn chờ | Không lộ kết quả dở dang |
| 4 | Commit, nhả khóa | Nhận khóa, đọc lại bài và C | B CONFIRMED, C REJECTED với OTHER_SELECTED, RESERVED |
| 5 | Trả thành công | Sai nguồn, trả 409 | Duy nhất B giữ sách |

Không bảo đảm ai thắng. Nếu T1 rollback, T2 xét lại cả hạn và trạng thái. Nếu cả hai lỗi có thể không có đơn thắng. Nếu giao dịch tạo đơn lấy khóa trước giao dịch xác nhận, đơn mới cũng được xét. Nếu lấy khóa sau khi sách đã được giữ, yêu cầu tạo bị từ chối.

<a id="s11"></a>

## 11. Chiến lược Index và tối ưu truy vấn

Chỉ mục dạng cây cân bằng (B-tree) hỗ trợ so sánh bằng, khoảng và thứ tự. Với chỉ mục ghép, ưu tiên cột lọc bằng trước rồi cột sắp xếp hoặc khoảng, cuối cùng là mã phá hòa. Các PK và UNIQUE trong §5 tự có chỉ mục, các hàng ghi UK hoặc PK dưới đây dùng lại chúng. PostgreSQL [không tự lập chỉ mục cho mọi FK phía tham chiếu](https://www.postgresql.org/docs/current/ddl-constraints.html).

Trong bảng, **công khai** tương ứng `status = 'AVAILABLE' AND withdrawn_at IS NULL`. **Giữ/bán** và **hoạt động** dùng đúng hai điều kiện ở §10.1. Các cột không ghi chiều mặc định ASC.

| Tên index | Bảng | Cột | Loại index | Điều kiện nếu có | Truy vấn được hỗ trợ | Lý do lựa chọn |
| --- | --- | --- | --- | --- | --- | --- |
| uq_users_email | users | email | B-tree UK | — | Đăng nhập | Duy nhất sau chuẩn hóa |
| pk_user_roles | user_roles | user_id, role_id | B-tree PK | — | Quyền hiện hành | Lọc theo tiền tố |
| uq_majors_university_id_code | majors | university_id, code | B-tree UK | — | Ngành theo trường | Không cần thêm chỉ mục trường riêng |
| ix_listings_seller_created | listings | seller_id, created_at DESC, id DESC | B-tree | — | Bài cá nhân, đơn bán qua phép nối | Gồm cả bài đã gỡ |
| ix_listings_public_created | listings | created_at DESC, id DESC | B-tree một phần | Công khai | Trang mới nhất | Không quét lịch sử đã bán |
| ix_listings_public_price | listings | price_vnd, id | B-tree một phần | Công khai | Khoảng giá, sắp giá | Quét hai chiều |
| ix_listings_public_major | listings | major_id, created_at DESC, id DESC | B-tree một phần | Công khai | Ngành, trường qua majors | Lọc và xếp theo ngày trong ngành |
| ix_listings_public_subject | listings | subject_id | B-tree một phần | Công khai | Lọc môn | Có thể phối hợp với chỉ mục khác |
| ix_listings_public_category | listings | category_id | B-tree một phần | Công khai | Lọc danh mục | Giữ nếu đủ chọn lọc |
| uq_listing_images_listing_id_position | listing_images | listing_id, position | B-tree UK | — | Bìa, chi tiết | Chống trùng vị trí |
| ix_orders_buyer_created | orders | buyer_id, created_at DESC, id DESC | B-tree | — | Lịch sử mua | Gồm đơn kết thúc |
| ix_orders_listing_id | orders | listing_id, id | B-tree | — | Khóa đơn và lịch sử bán | Đúng thứ tự khóa |
| ix_orders_pending_expiry | orders | expires_at, id | B-tree một phần | status = 'PENDING' | Quét theo hạn | Bỏ dòng đã xử lý |
| uq_orders_reserved_or_sold_listing | orders | listing_id | B-tree duy nhất một phần | Giữ/bán | Kiểm tra lượt giữ | Bảo vệ cả COMPLETED |
| uq_orders_active_buyer_listing | orders | buyer_id, listing_id | B-tree duy nhất một phần | Hoạt động | Tìm trùng | Tách người mua |
| uq_refresh_tokens_token_hash | refresh_tokens | token_hash | B-tree UK | — | Làm mới | Tra trực tiếp một phiên |
| ix_refresh_tokens_user_id | refresh_tokens | user_id | B-tree | — | Thu hồi phiên | Gom theo chủ |
| ix_refresh_tokens_expires_at | refresh_tokens | expires_at | B-tree | — | Dọn hết hạn | Quét theo lô |
| uq_verification_tokens_request_key | verification_tokens | request_key | B-tree UK | — | Tìm yêu cầu OTP | Khóa đúng dòng trước đối chiếu |
| uq_verification_tokens_token_hash | verification_tokens | token_hash | B-tree UK | — | Đối chiếu mã | Tránh trùng giá trị băm |
| ix_verification_tokens_user_purpose | verification_tokens | user_id, purpose | B-tree | — | Cấp lại mã | Vô hiệu hóa đúng nhóm |
| ix_verification_tokens_expires_at | verification_tokens | expires_at | B-tree | — | Dọn mã | Tìm hạn gần nhất |
| uq_reviews_order_id | reviews | order_id | B-tree UK | — | Đánh giá theo đơn | Chặn gửi trùng |
| ix_notifications_recipient_created | notifications | recipient_id, created_at DESC, id DESC | B-tree | — | Hộp thông báo | Đọc từng trang |
| ix_messages_conversation_created | messages | conversation_id, created_at, id | B-tree | — | Lịch sử chat | Thứ tự ổn định |

Không tạo mọi hoán vị bộ lọc. Mỗi chỉ mục tốn dung lượng và chi phí ghi, nhất là khi giữ hoặc mở lại bài làm thay đổi tập công khai. Chỉ mục một phần không bao phủ phép kiểm tra FK trên toàn bảng. Khi cần quản trị hay xóa dữ liệu tham chiếu lớn, đo chi phí trước khi thêm chỉ mục đầy đủ.

MVP dùng ILIKE, B-tree thông thường không tối ưu mẫu có ký tự đại diện đầu chuỗi. Đo bằng `EXPLAIN (ANALYZE, BUFFERS)` trên dữ liệu đại diện, đếm truy vấn tránh lỗi N+1 (mỗi kết quả lại phát sinh một truy vấn). Từ F28 bản 2.0 có thể so sánh GIN với `pg_trgm` cho tìm chuỗi con và tìm kiếm toàn văn cho truy vấn theo từ. Chưa có số đo.

<a id="s12"></a>

## 12. Chuẩn hóa cơ sở dữ liệu

- **1NF, mỗi ô một giá trị.** Mỗi ảnh là một dòng listing_images, mỗi lần gán quyền là một dòng user_roles. Không lưu chuỗi URL hay danh sách quyền phân cách bằng dấu phẩy.
- **2NF, phụ thuộc toàn khóa.** Trong favorites, thời điểm lưu thuộc cặp người dùng–bài. Trong user_roles, thời điểm cấp thuộc cặp người dùng–vai trò. Tên người và mã quyền ở bảng riêng.
- **3NF, tránh phụ thuộc bắc cầu.** majors tham chiếu universities. Bài lưu ngành, suy ra trường. orders tham chiếu bài, suy ra chủ. reviews chỉ tham chiếu đơn, không sao chép danh tính người mua hoặc người bán.

Các trường có chủ đích lưu thêm cần được kiểm soát riêng.

| Dữ liệu | Nguồn chuẩn và lý do | Cách giữ nhất quán |
| --- | --- | --- |
| users.university_id khi có major_id | Trường có thể khai độc lập. Khi có ngành, majors quyết định trường | Kiểm tra cặp khi sửa, không chuyển ngành giữa trường |
| orders.price_vnd | Ảnh chụp giá niêm yết từ listings khi đặt, không phải số tiền đã thanh toán | Sao dưới khóa, bất biến dù chủ sửa giá sau khi đơn kết thúc |
| orders.expires_at | Suy ra từ created_at, lưu để quét hạn | CHECK cộng 24 giờ, không gia hạn |
| listings.status | Trạng thái bán phục vụ tìm kiếm. Đơn xác định ai đang giữ hoặc đã mua, bài xác định hiệu lực | Cập nhật cùng giao dịch, đối chiếu các cặp §8.1 khi kiểm thử |
| verification_tokens.target_email | Đích tại thời điểm cấp, users.email là địa chỉ hiện hành | Không sửa ảnh chụp, từ chối nếu khác địa chỉ hiện hành |

<a id="s13"></a>

## 13. Kịch bản kiểm chứng thiết kế

Đây là kết quả kỳ vọng để viết kiểm thử sau này. Chưa chạy kiểm thử tích hợp. Dùng PostgreSQL với các phiên giao dịch độc lập, đồng hồ điều khiển được và đối chiếu dữ liệu sau commit.

| ID | Tình huống | Điều kiện ban đầu | Kết quả mong đợi | Cơ chế đảm bảo |
| --- | --- | --- | --- | --- |
| 01 | Đăng ký trùng email | Khác hoa thường hoặc khoảng trắng hai đầu | Chỉ một tài khoản | Chuẩn hóa và UNIQUE |
| 02 | Gán lại USER | Đã có cặp user_roles | Từ chối dòng thứ hai | PK ghép |
| 03 | Đăng giá âm rồi thử 0 | Bài hợp lệ ngoài giá | Chặn âm, nhận 0 | CHECK và kiểm tra đầu vào |
| 04 | Chọn trường không tồn tại | Mã không có trong universities | Không tạo bài | Tra trường và ngành, FK majors |
| 05 | Ghép sai trường–ngành | Ngành thuộc trường khác | Từ chối cả khi sửa hồ sơ | Truy vấn cặp §7.1 |
| 06 | Thêm nhiều ảnh | Chủ hợp lệ, vị trí 2 và 4 | Đủ hai ảnh, bìa là 2 | FK và thứ tự |
| 07 | Lặp vị trí ảnh | Cùng bài, hai tệp khác | Từ chối ảnh thứ hai | UNIQUE ghép |
| 08 | Lọc đồng thời | Mẫu AC-019, trùng ngày, có cả bài đang giữ | Đúng trường, ngành, môn, danh mục, tên, tình trạng, giá gồm biên, chỉ bài công khai | AND, thứ tự phụ và phân trang |
| 09 | B và C đặt cùng bài | Khác chủ, còn bán | Hai PENDING | Chỉ mục theo cặp |
| 10 | B đặt hai lần song song | Cùng bài | Một thành công, một 409 | Khóa và chỉ mục hoạt động |
| 11 | Chủ tự mua | Có cả ADMIN và USER | 403, không tạo đơn | So chủ sau khóa |
| 12 | Xác nhận song song | Hai đơn còn hạn, không lỗi ghi | Một CONFIRMED, một REJECTED, bài RESERVED | §10.4 |
| 13 | Chọn đúng hạn 24 giờ | Tác vụ nền trễ | Commit EXPIRED rồi trả 409 | So t sau khóa |
| 14 | B đặt lại sau hạn | Dòng cũ vẫn PENDING, bài còn bán | EXPIRED cũ và PENDING mới | Flush trước chèn |
| 15 | Hủy khi giữ | Một bên xác nhận chưa giao, bài hợp lệ | CANCELLED, mở bán, không phục hồi đơn thua | Giao dịch E |
| 16 | Hủy khi bài mất hiệu lực | Đang giữ, chưa giao, đã ngừng bán | Bỏ giữ, UNAVAILABLE | Kiểm tra trước khi mở |
| 17 | Người mua xác nhận đã nhận | Đơn giữ đúng bản | COMPLETED và SOLD | Giao dịch G |
| 18 | Đặt hoặc xác nhận lại sau bán | Có COMPLETED | 409, không bán lại | SOLD, lịch sử bất biến, chỉ mục kết hợp |
| 19 | Đánh giá khi chưa xong | CONFIRMED | Không tạo đánh giá | Kiểm tra trạng thái |
| 20 | Gửi hai đánh giá | Cùng đơn COMPLETED, đúng người mua | Một đánh giá | UNIQUE order_id |
| 21 | Chấm 0 hoặc 6 | Đơn đủ điều kiện | Từ chối | CHECK rating |
| 22 | Xóa người có lịch sử | Là người mua hoặc chủ bài đã có đơn | Chặn xóa, truy vết được hai bên | FK RESTRICT |
| 23 | Dùng lại token đã thu hồi | Đã đăng xuất hoặc xoay vòng | Không cấp phiên mới | Khóa và xét revoked_at |
| 24 | Đọc liên hệ trái phép | Người ngoài, hoặc hai bên trước giữ và sau kết thúc | Không trả liên hệ, sau kết thúc hai cột NULL | §9.3 |
| 25 | Quá 24 giờ sau giữ | Người mua quên xác nhận | Vẫn CONFIRMED và RESERVED | Tác vụ chỉ xét PENDING |
| 26 | Lỗi giữa lần chọn | Hai đơn chờ, lỗi sau ghi giữ | Hai đơn chờ, bài vẫn mở | Rollback toàn bộ |
| 27 | Hủy đua với hoàn tất | Hai khai báo mâu thuẫn | Tối đa một thành công, bên sau 409 | Kiểm tra lại nguồn |
| 28 | Thay ảnh hoặc gỡ khi có đơn | Chủ bài có đơn hoạt động | 409, dữ liệu cũ nguyên vẹn | BR-013 và khóa chung |
| 29 | Đổi hồ sơ người bán | Đã đăng bài | Phân loại bài giữ nguyên | FK riêng của listings |
| 30 | Người khác đánh giá thay | Đơn COMPLETED | 403, không ghi | Đối chiếu buyer_id |
| 31 | Dùng lại OTP | Đã dùng hoặc khác mục đích | Không xác minh hoặc đổi mật khẩu | Khóa và kiểm tra §9.2 |
| 32 | Lặp AC-003 với 100 người | 100 đơn cùng bản còn hạn, chủ gửi 100 xác nhận, không lỗi hạ tầng | Một thành công, 99 xung đột, 99 đơn bị loại | Khóa, giao dịch và hai chỉ mục |
| 33 | Gửi tin ngoài hội thoại | Không thuộc đơn của conversations | Không đọc, gửi hoặc nhận messages | Kiểm tra thành viên |
| 34 | Báo cáo cả hai đích | reports chứa cả mã bài và tài khoản đích | Từ chối | CHECK num_nonnulls |
| 35 | Lưu yêu thích hai lần | Cùng người và bài | Một dòng favorites | PK ghép |
| 36 | Lỗi ghi đơn có thông báo | Bản 1.1, giao dịch bị hủy | Không còn notifications của thay đổi lỗi | Cùng giao dịch |
| 37 | Đơn hết hạn khi chờ khóa | Bắt đầu xác nhận lúc 09:59:59, hạn 10:00:00, lấy đủ khóa lúc 10:00:01, đơn vẫn chờ | Ghi EXPIRED, commit rồi trả 409, không giữ sách | clock_timestamp() sau khóa |
| 38 | Chọn B khi C vừa hết hạn và D còn hạn | Ba đơn chờ cùng bài, B còn hạn | B CONFIRMED, C EXPIRED, D REJECTED với OTHER_SELECTED | Cùng mốc t cho cả ba |
| 39 | Thử chuyển ngành đã dùng sang trường khác | Có bài và hồ sơ tham chiếu ngành | Chặn cập nhật, bộ lọc trường cũ vẫn tìm được bài | Trigger trên majors |
| 40 | Đổi trường và chọn ngành đồng thời | Hai yêu cầu sửa từng phần trên cùng hồ sơ | Sau hai thao tác, ngành trống hoặc thuộc đúng trường | Khóa users, kiểm tra cặp cuối |
| 41 | Thử đổi chủ bài và xóa đơn hoàn tất | Bài SOLD có đơn COMPLETED | Cả hai thao tác bị chặn, vẫn truy ra chủ ban đầu | Trigger trên listings và quyền ghi orders |

<a id="s14"></a>

## 14. Đối chiếu yêu cầu và tiêu chí nghiệm thu

### 14.1. Bốn công việc của [Issue #3](https://github.com/hoangdang2004/campus-book/issues/3)

| STT | Công việc | Mục đối chiếu |
| --- | --- | --- |
| 1 | ERD cho 15 bảng, refresh_tokens, verification_tokens và phân kỳ | §3, §4.1–4.3, gồm cả majors |
| 2 | PK, FK, kiểu, quan hệ, duy nhất, cột bắt buộc MVP | §2, §5.1–5.11, §6, §10.1, §11 |
| 3 | Biểu diễn trường, ngành, môn, giá và ảnh để tìm kiếm | §5.1–5.4, §5.9–5.10, §7.1–7.2 |
| 4 | Chống xác nhận trùng, xử lý hủy và hoàn tất | §8.1–8.2, §10.1–10.4, §13 dòng 12–18 |

### 14.2. Tiêu chí nghiệm thu ở mức thiết kế

| Tiêu chí | Cách kiểm tra |
| --- | --- |
| ERD hiển thị | Kết xuất ba khối Mermaid §4. Đếm 18 bảng, 26 FK toàn bộ và 11 bảng, 13 FK MVP |
| Truy người bán | orders.listing_id → listings.id → listings.seller_id → users.id |
| Truy người mua | orders.buyer_id → users.id |
| Truy bài từ đơn | orders.listing_id → listings.id, gỡ mềm không đứt liên kết |
| Nhiều đơn chờ | §10.1 và §13 dòng 09–10, khác người được chờ cùng bài |
| Chặn xác nhận trùng | §10.1 và §10.4, đối chiếu cả đơn thua lẫn khả dụng |
| Tối đa một đánh giá mỗi đơn hoàn tất | §5.14, §9.4 và §13 dòng 19–21, 30 |
| Toàn bộ lược đồ | §5.1–5.18 và §6, 17 bảng yêu cầu cộng majors |
| MVP độc lập | §3–4, 11 bảng MVP và 7 bảng mở rộng, không có FK ngược từ MVP đến phần mở rộng |

Đối chiếu quyền và vòng đời với [Issue #1](https://github.com/hoangdang2004/campus-book/issues/1) và [yêu cầu §3, §6–9](requirements.md). Đối chiếu mô-đun, biên giao dịch và thứ tự khóa với [Issue #2](https://github.com/hoangdang2004/campus-book/issues/2) và [kiến trúc §6–9](architecture.md).
