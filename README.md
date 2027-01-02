# CampusBook

[![CampusBook Backend CI](https://github.com/hoangdang2004/campus-book/actions/workflows/backend-ci.yml/badge.svg?branch=main)](https://github.com/hoangdang2004/campus-book/actions/workflows/backend-ci.yml)

CampusBook là nền tảng giúp sinh viên đại học mua bán giáo trình và sách học thuật đã qua sử dụng. Mục tiêu là giúp người mua tìm đúng sách theo trường, ngành, môn học và ngân sách.

## Trạng thái dự án

Đã hoàn thành đặc tả MVP, thiết kế kiến trúc và ERD. Backend kết nối PostgreSQL qua JDBC và HikariCP. Hai mô-đun `user` và `auth` trong cùng một JAR đã có ánh xạ JPA cho tài khoản, vai trò và phiên làm mới. Kiểm thử tích hợp chạy trên PostgreSQL thật. API đăng ký USER đã dùng Spring Security và BCrypt. API đăng nhập đã cấp JWT và refresh token cho USER và ADMIN, có giới hạn số lần thử. Spring Security đã xác thực Bearer JWT và kiểm tra quyền hiện hành. Làm mới phiên và đăng xuất thuộc #11.

## Công nghệ sử dụng

- Java 21 (đã thử với Temurin 21.0.13.1), Spring Boot 4.2.1, Spring Web MVC, Tomcat nhúng, Jakarta Bean Validation, Spring Boot Test và JUnit Jupiter.
- Maven Wrapper 3.3.4 tải Apache Maven 3.10.2.
- PostgreSQL 17.12, PostgreSQL JDBC 42.7.15, HikariCP 7.1.0, Spring Data JPA 4.2.1, Hibernate ORM 7.4.18.Final và Flyway 12.11.0.

```text
.
├── .env.example
├── docker-compose.yml
├── README.md
├── backend/
│   ├── .mvn/wrapper/
│   ├── mvnw
│   ├── mvnw.cmd
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/campusbook/
│       │   ├── CampusBookApplication.java
│       │   ├── user/
│       │   └── auth/
│       ├── main/resources/application.yml
│       ├── main/resources/db/migration/
│       │   ├── V1__create_account_and_role_tables.sql
│       │   └── V2__create_refresh_tokens.sql
│       └── test/java/com/campusbook/
│           ├── CampusBookApplicationTests.java
│           ├── DatabaseIntegrationTests.java
│           ├── MigrationIntegrationTests.java
│           ├── user/AccountIntegrationTests.java
│           └── auth/
└── docs/
    ├── requirements.md
    ├── architecture.md
    └── database.md
```

## Yêu cầu môi trường

Cần Git, JDK 21, Docker Engine hoặc runtime tương thích, Docker CLI, Docker Compose V2 và Internet để tải image, Maven và các thư viện lần đầu. Dùng Wrapper trong dự án và `psql` trong image `postgres:17.12`. Không cần cài Maven hay PostgreSQL trên máy.

## Trình tự chạy từ bản clone mới

Mở Docker Desktop hoặc khởi động Docker Engine cục bộ. Nếu đã có bản clone, mở Terminal tại thư mục chứa `docker-compose.yml` và bỏ qua hai lệnh đầu.

```sh
git clone https://github.com/hoangdang2004/campus-book.git
cd campus-book
```

### 1. Kiểm tra Docker

```sh
docker --version
docker compose version
docker info
```

Hai lệnh đầu kiểm tra công cụ dòng lệnh. Khi daemon sẵn sàng, `docker info` hiển thị thông tin phần Server mà không báo lỗi kết nối. Kiểm tra `docker context ls` để chắc chắn đang dùng Docker cục bộ.

### 2. Biến môi trường

**Chỉ sao chép khi chưa có `.env`** để tránh ghi đè cấu hình hiện tại.

macOS/Linux

```sh
if [ ! -e .env ]; then
  (umask 077 && cp -n .env.example .env)
fi
```

Windows PowerShell

```powershell
if (-not (Test-Path -LiteralPath .env)) {
    Copy-Item .env.example .env
}
```

Mở `.env` bằng trình soạn thảo và **thay mật khẩu mẫu trước khi khởi động**. Dùng mật khẩu hex ngẫu nhiên riêng cho máy này do trình quản lý mật khẩu sinh. Compose chỉ kiểm tra giá trị khác rỗng. Không commit `.env` hay chia sẻ đầu ra của `docker compose config` khi thiếu `--quiet`.

| Biến | Mục đích | Giá trị mẫu | Bắt buộc | Khi thiếu |
|---|---|---|---|---|
| `POSTGRES_DB` | Cơ sở dữ liệu ban đầu | `campusbook` | Có | Compose báo lỗi |
| `POSTGRES_USER` | Tài khoản quản trị ban đầu | `campusbook` | Có | Compose báo lỗi |
| `POSTGRES_PASSWORD` | Mật khẩu tài khoản trên | `replace_with_your_local_password` | Có | Compose báo lỗi |
| `POSTGRES_PORT` | Cổng trên máy phát triển | `5432` | Không | Dùng `5432` |
| `POSTGRES_HOST` | Máy chủ JDBC | `127.0.0.1` | Không | Dùng `127.0.0.1` |
| `SERVER_PORT` | Cổng HTTP | `8081` | Không | Dùng `8080` |

Giữ các dòng của mẫu theo dạng `KEY=value` với xuống dòng LF, không dùng dấu nháy, khoảng trắng quanh dấu bằng, chú thích cuối dòng hay nội suy biến. Dùng chữ, số và dấu gạch dưới cho tên, mật khẩu ngẫu nhiên dạng hex và cổng dạng số. Bỏ hẳn biến tùy chọn nếu muốn dùng mặc định. Đặt hai biến cuối trực tiếp trong phiên Terminal khi cần.

Compose thay `${...}` bằng giá trị từ shell hoặc `.env` trước khi tạo container. Biến trong shell được ưu tiên. Mục `environment` truyền ba biến khởi tạo vào container. Trong healthcheck, `$$` giữ lại một dấu `$` để shell trong container đọc đúng tên tài khoản và cơ sở dữ liệu khi chạy.

### 3. Khởi động PostgreSQL

Dùng Terminal riêng cho dự án. Trước khi chạy Compose, bỏ các giá trị cũ trong phiên này để cả Compose và backend dùng cùng tệp. Kiểm tra cả các biến `SPRING_DATASOURCE_*`, `SPRING_FLYWAY_*` và `COMPOSE_PROJECT_NAME` nếu đã đặt cấu hình riêng.

```sh
# macOS/Linux
unset POSTGRES_DB POSTGRES_USER POSTGRES_PASSWORD POSTGRES_PORT POSTGRES_HOST
```

```powershell
# Windows PowerShell
Remove-Item Env:POSTGRES_DB, Env:POSTGRES_USER, Env:POSTGRES_PASSWORD, Env:POSTGRES_PORT, Env:POSTGRES_HOST -ErrorAction SilentlyContinue
```

Từ thư mục gốc, chạy lần lượt trên cả hai hệ điều hành. Dừng nếu một lệnh báo lỗi.

```sh
docker compose config --quiet
docker compose up -d --wait postgres
docker compose ps
```

Nếu kiểm tra cấu hình báo lỗi, sửa trước khi chạy tiếp. Lần đầu Docker tải image và tạo volume. Chờ dịch vụ `postgres` chuyển sang `Up ... (healthy)`.

Tài khoản khởi tạo của image có quyền quản trị cục bộ. Khi triển khai cần tách quyền chạy migration và quyền ứng dụng, chỉ cấp quyền cần thiết. Không dùng thông tin đăng nhập triển khai để kiểm thử.

### 4. Chọn Java và truyền biến cho backend

Compose đọc `.env` cho tiến trình của nó. Maven và Java nhận biến từ Terminal cha. Dùng cùng cửa sổ cho các lệnh dưới đây và nạp lại sau khi sửa tệp. Bắt đầu với phiên sạch để tránh biến cũ ghi đè cấu hình Compose. Nếu đã ở `backend/`, bỏ qua `cd backend`.

**macOS/Linux** — Thay đường dẫn mẫu bằng thư mục JDK 21 chứa `bin/java`. Trên macOS có thể dùng `export JAVA_HOME=$(/usr/libexec/java_home -v 21)` nếu JDK đã đăng ký.

```sh
export JAVA_HOME="/path/to/jdk-21"
export PATH="$JAVA_HOME/bin:$PATH"
java -version
javac -version
cd backend
unset POSTGRES_DB POSTGRES_USER POSTGRES_PASSWORD POSTGRES_PORT
while IFS= read -r line || [ -n "$line" ]; do
  case "$line" in
    POSTGRES_DB=*|POSTGRES_USER=*|POSTGRES_PASSWORD=*|POSTGRES_PORT=*|JWT_*=*|LOGIN_*=*) export "$line" ;;
  esac
done < ../.env
if [ -n "$POSTGRES_DB" ] && [ -n "$POSTGRES_USER" ] && [ -n "$POSTGRES_PASSWORD" ]; then
  ./mvnw --version
else
  echo "Thiếu biến PostgreSQL. Dừng và kiểm tra ../.env." >&2
fi
```

**Windows PowerShell** — Đã rà soát cú pháp, chưa chạy trên Windows. Thay đường dẫn JDK tương ứng.

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-21'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
javac -version
cd backend
Remove-Item Env:POSTGRES_DB, Env:POSTGRES_USER, Env:POSTGRES_PASSWORD, Env:POSTGRES_PORT -ErrorAction SilentlyContinue
Get-Content -LiteralPath ..\.env | ForEach-Object {
    if ($_ -cmatch '^(POSTGRES_DB|POSTGRES_USER|POSTGRES_PASSWORD|POSTGRES_PORT|JWT_[A-Z_]+|LOGIN_[A-Z_]+)=(.+)$') {
        [Environment]::SetEnvironmentVariable($Matches[1], $Matches[2], 'Process')
    }
}
if (!$env:POSTGRES_DB -or !$env:POSTGRES_USER -or !$env:POSTGRES_PASSWORD) {
    throw "Thiếu biến PostgreSQL. Dừng và kiểm tra ../.env."
}
.\mvnw.cmd --version
```

Hai cách trên đọc cấu hình PostgreSQL, JWT và đăng nhập, không thực thi nội dung tệp. Chỉ chuyển sang bước 5 khi Wrapper báo Java 21. Khi đổi `.env`, làm lại từ bước 3.

### Khóa ký và cấu hình đăng nhập

Trước khi chạy **ứng dụng**, cung cấp `JWT_SECRET` riêng, Base64 chuẩn của ít nhất 32 byte ngẫu nhiên. Giá trị trống trong mẫu chỉ để đánh dấu. Thiếu khóa, sai Base64, khóa quá ngắn hoặc chỉ lặp một byte đều làm ứng dụng dừng khởi động. Kiểm tra này không thể xác nhận nguồn ngẫu nhiên. Không dùng mật khẩu làm khóa. Không đưa khóa vào Git, dòng lệnh Java hay log.

Có thể tạo khóa phát triển ngay trong phiên sau bước 4, không in ra terminal. Khóa mới làm JWT đã ký bằng khóa cũ mất hiệu lực khi kiểm tra chữ ký.

```sh
export JWT_SECRET="$(openssl rand -base64 32)"
```

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
```

| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `JWT_SECRET` | Bắt buộc khi chạy ứng dụng | Khóa HS256 mã hóa Base64 |
| `JWT_ISSUER` | `campusbook` | Nơi phát hành, không để trống |
| `JWT_ACCESS_TOKEN_TTL` | `15m` | Hạn JWT |
| `JWT_REFRESH_TOKEN_TTL` | `7d` | Hạn phiên |
| `LOGIN_MAX_ATTEMPTS` | `5` | Ngưỡng thất bại, số nguyên dương |
| `LOGIN_ATTEMPT_WINDOW` | `15m` | Cửa sổ đếm từ lần sai đầu |
| `LOGIN_BLOCK_DURATION` | `15m` | Thời gian chặn kể từ lần sai chạm ngưỡng |

Ghi rõ đơn vị `s`, `m`, `h` hoặc `d`. Thời lượng phải tương ứng số giây nguyên từ 1 đến 2147483647. Đây là các giá trị khởi đầu có thể điều chỉnh cho MVP.

### 5. Chạy kiểm thử và khởi động

PostgreSQL phải ở trạng thái `healthy`. Dùng database kiểm thử riêng, trống hoặc đã có V1, với quyền tạo schema và bảng. Cả kiểm thử và khởi động đều chạy Flyway. Nếu thấy bảng lạ, dừng và xác minh trước. Xem các lệnh SQL bên dưới để kiểm tra.

```sh
./mvnw clean test
./mvnw spring-boot:run
```

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

Chạy `./mvnw clean verify` để kiểm thử và đóng gói. Các ca JPA và SQL kiểm tra vai trò, email, phiên và ràng buộc trong từng giao dịch có rollback. `MigrationIntegrationTests` tạo schema ngẫu nhiên cho từng kịch bản, thử từ schema trống hoặc V1 có dữ liệu, khởi động lại ứng dụng rồi xóa đúng schema vừa tạo. Lịch sử Flyway trong `public` vẫn được giữ lại.

### Kiểm tra ứng dụng

Chờ log xuất hiện `Tomcat started on port 8080` và `Started CampusBookApplication`. Mở `http://localhost:8080/` trong trình duyệt. HTTP 401 là kết quả dự kiến vì đường dẫn `/` yêu cầu xác thực. Nhấn `Ctrl+C` để dừng trước khi chạy lệnh khác trong cùng cửa sổ.

## Đăng ký tài khoản USER

Gửi `POST /api/v1/auth/register` với `Content-Type: application/json`. Spring Security mở hai POST đăng ký và đăng nhập cho khách. Các đường dẫn khác yêu cầu xác thực, kể cả GET trên cùng URL. Ứng dụng không tạo HTTP session, không tạo tài khoản mặc định, không bật trang đăng nhập, HTTP Basic hay bộ lọc đăng xuất. Chỉ gọi hai POST này khi chưa đăng nhập và không gửi kèm Bearer.

Chỉ nhận đúng ba trường chuỗi bắt buộc. Trường lạ, trường lặp và mọi yêu cầu tự gán quyền, kể cả USER, đều bị từ chối.

| Trường | Quy tắc |
|---|---|
| `email` | Bỏ dấu cách thông thường ở hai đầu trước khi kiểm tra định dạng, tối đa 254 ký tự. PostgreSQL dùng `lower(btrim(email))` theo V1 để kiểm tra trùng và lưu. |
| `password` | Tối thiểu 8 ký tự Unicode (giả định của #8), tối đa 72 byte UTF-8, không được toàn khoảng trắng. Giữ nguyên hoa thường và mọi khoảng trắng, không cắt mật khẩu. |
| `displayName` | Bỏ khoảng trắng hai đầu, còn từ 1 đến 100 ký tự Unicode. |

Chạy lần lượt trong cùng terminal với backend đang hoạt động và email ví dụ chưa dùng. Thông tin bên dưới chỉ dành cho thử nghiệm.

```sh
url=http://localhost:8080/api/v1/auth/register

# 201 — tạo tài khoản
curl -i "$url" -H 'Content-Type: application/json' -d '{"email":"student@example.com","password":"ExamplePass123!","displayName":"Hoàng Minh Đăng"}'

# 409 — trùng sau chuẩn hóa
curl -i "$url" -H 'Content-Type: application/json' -d '{"email":"  STUDENT@Example.com  ","password":"ExamplePass123!","displayName":"Sinh viên"}'

# 400 — email sai định dạng
curl -i "$url" -H 'Content-Type: application/json' -d '{"email":"invalid","password":"ExamplePass123!","displayName":"Sinh viên"}'

# 400 — mật khẩu quá ngắn
curl -i "$url" -H 'Content-Type: application/json' -d '{"email":"new@example.org","password":"short","displayName":"Sinh viên"}'

# 400 — tự gán ADMIN
curl -i "$url" -H 'Content-Type: application/json' -d '{"email":"new@example.org","password":"ExamplePass123!","displayName":"Sinh viên","role":"ADMIN"}'
```

Ví dụ phản hồi **201 Created** với ID do PostgreSQL cấp

```json
{"id":1,"email":"student@example.com","displayName":"Hoàng Minh Đăng","roles":["USER"]}
```

`auth` băm mật khẩu bằng BCrypt. `user` chỉ lưu chuỗi đã băm, tạo tài khoản ACTIVE và gán đúng một quyền USER có sẵn trong cùng giao dịch. Nếu ghi quyền thất bại, toàn bộ giao dịch bị hủy. Khi hai yêu cầu hợp lệ cùng đăng ký một email mới, ràng buộc duy nhất của PostgreSQL bảo đảm một phản hồi 201 và một phản hồi 409. Đăng ký không cấp token.

Ví dụ phản hồi **409 Conflict**

```json
{"code":"EMAIL_ALREADY_EXISTS","message":"Email đã được sử dụng."}
```

| HTTP | Mã lỗi | Ý nghĩa |
|---|---|---|
| 400 | VALIDATION_ERROR | JSON sai, thiếu trường, giá trị sai hoặc trường ngoài hợp đồng |
| 401 | UNAUTHORIZED | Chưa xác thực trên đường dẫn được bảo vệ |
| 403 | FORBIDDEN | Đã xác thực nhưng không được phép |
| 409 | EMAIL_ALREADY_EXISTS | Email đã được sử dụng |
| 500 | REGISTRATION_FAILED | Thiếu vai trò USER hoặc lỗi nội bộ khi đăng ký |

Sau khi chuẩn bị PostgreSQL kiểm thử và JDK 21 theo bước 4–5, chạy `./mvnw -B -ntp clean verify` từ `backend/`. Để chạy riêng kiểm thử đăng ký, dùng `./mvnw -B -ntp test '-Dtest=Registration*Tests'`. MockMvc chạy qua Spring Security. Các yêu cầu đồng thời dùng giao dịch riêng và kiểm thử dọn tài khoản theo email ngẫu nhiên đã tạo.

## Đăng nhập và cấp token

Gửi `POST /api/v1/auth/login` dạng JSON chỉ gồm hai chuỗi `email` và `password`. Email theo quy tắc đăng ký. Mật khẩu giữ nguyên, không được trống hoặc toàn khoảng trắng, tối đa 72 byte UTF-8. Giới hạn tối thiểu 8 ký tự áp dụng lúc đăng ký. Trường lặp, trường lạ như `id` hoặc `roles` và giá trị sai kiểu đều trả 400.

Chạy sau ví dụ đăng ký ở trên. Các lệnh chỉ in mã HTTP để tránh lộ token. Khi triển khai, dùng HTTPS và giữ kín nội dung phản hồi.

```sh
login_url=http://localhost:8080/api/v1/auth/login
campus_login() {
  curl -sS -o /dev/null -w '%{http_code}\n' -H 'Content-Type: application/json' -d "$1" "$login_url"
}
# 200
campus_login '{"email":"  STUDENT@example.com ","password":"ExamplePass123!"}'
# 401 sai mật khẩu
campus_login '{"email":"student@example.com","password":"WrongPass123!"}'
# 401 email chưa đăng ký
campus_login '{"email":"missing@example.org","password":"ExamplePass123!"}'
# 400
campus_login '{"email":"invalid","password":"ExamplePass123!"}'
# Với email mới và cấu hình mặc định, năm lần 401 rồi 429
for i in 1 2 3 4 5 6; do
  campus_login '{"email":"limit@example.org","password":"WrongPass123!"}'
done
```

Phản hồi **200 OK** kèm `Cache-Control: no-store`. Hai giá trị dưới đây chỉ là chỗ giữ chỗ.

```json
{"accessToken":"<JWT>","refreshToken":"<refresh-token>","tokenType":"Bearer","expiresIn":900}
```

Spring Security chuyển yêu cầu qua controller. `AuthenticationManager` gọi `LoginProvider` đối chiếu BCrypt ngoài giao dịch ghi. Email chưa tồn tại vẫn qua một lần đối chiếu BCrypt. Sau đó `user` khóa tài khoản, kiểm tra lại ID, email, giá trị băm, trạng thái ACTIVE và đọc quyền hiện tại dưới khóa. Tài khoản phải có ít nhất một quyền USER hoặc ADMIN. Giao dịch lưu phiên và ký JWT phải hoàn tất trước khi trả kết quả. Lỗi ký hủy cả dòng phiên đã ghi.

- **Access token** do Spring Security JOSE với Nimbus ký HS256. Nội dung đọc được, chỉ gồm `sub` (ID dạng chuỗi), `roles`, `iss`, `jti` duy nhất, `iat` và `exp`. `expiresIn` là số giây từ `iat` đến `exp`. Không lưu JWT trong PostgreSQL.
- **Refresh token** gồm 32 byte từ SecureRandom, mã hóa Base64 URL-safe bỏ padding. Chỉ gửi chuỗi gốc một lần. Lưu SHA-256 trên các byte UTF-8 của chính chuỗi đã gửi vào `token_hash BYTEA` dài 32 byte, cùng ID chủ, thời điểm tạo, hạn và `revoked_at` ban đầu NULL. Đăng nhập mới giữ nguyên các phiên khác. #11 sẽ bổ sung làm mới, xoay vòng và đăng xuất.

### Giới hạn và lỗi đăng nhập

Đếm riêng theo `lower(btrim(email))` trên PostgreSQL, cả email chưa đăng ký. Không dùng IP hoặc tin tiêu đề chuyển tiếp. Năm lần thất bại trong cửa sổ cố định 15 phút đều trả 401. Ngay sau lần thứ năm, mọi lần thử kể cả đúng mật khẩu trả 429 trong 15 phút. Yêu cầu bị chặn không kéo dài hạn. Thành công xóa bộ đếm sau khi giao dịch hoàn tất. Lỗi 400 và 500 không tăng bộ đếm.

Bộ đếm nằm trong RAM của từng tiến trình và mất khi khởi động lại. 256 nhóm khóa, mỗi nhóm tối đa 128 email. Các yêu cầu cùng nhóm chạy tuần tự. Mỗi lượt dọn mục hết hạn trong nhóm. Khi đầy, email mới nhận 429 cho đến khi có chỗ. Cơ chế này có thể chặn tạm người dùng hợp lệ, không ngăn được việc thử nhiều email và không chia sẻ giữa nhiều máy.

Lỗi gồm hai trường như `{"code":"INVALID_CREDENTIALS","message":"Email hoặc mật khẩu không chính xác."}`.

| HTTP | code | Trường hợp |
|---|---|---|
| 400 | VALIDATION_ERROR | JSON hoặc dữ liệu sai |
| 401 | INVALID_CREDENTIALS | Sai email, sai mật khẩu, bị khóa hoặc không đủ điều kiện |
| 429 | LOGIN_RATE_LIMIT_EXCEEDED | Đang bị chặn, xem `Retry-After` theo giây |
| 500 | LOGIN_FAILED | Lỗi nội bộ, không trả token |

Tại `backend/`, dùng JDK 21 và PostgreSQL kiểm thử riêng với các biến `POSTGRES_*` như CI. Chạy `./mvnw -B -ntp test '-Dtest=Login*Tests'` hoặc `./mvnw -B -ntp clean verify`. Cấu hình trong `src/test/resources` sinh khóa ngẫu nhiên riêng khi chạy test, không cần `.env` hay bí mật CI và không đóng gói trong JAR ứng dụng.

## Xác thực Bearer JWT và phân quyền

Gửi email và mật khẩu qua HTTPS đến `POST /api/v1/auth/login` theo hướng dẫn trên. Lấy trường `accessToken` từ phản hồi thành công và đặt trong tiêu đề của từng yêu cầu được bảo vệ.

```http
Authorization: Bearer <ACCESS_TOKEN>
```

Không đưa token vào URL, nhật ký, Git hoặc ảnh chụp màn hình. Giữ token trong bộ nhớ của ứng dụng khách và tránh lưu lâu dài. Refresh token không dùng để truy cập tài nguyên.

Spring Security Resource Server kiểm tra chữ ký HS256 bằng cùng khóa với bên cấp, đối chiếu `iss` với `JWT_ISSUER` và yêu cầu `sub` là chuỗi ID dương, `jti` không trống, `roles` là danh sách mã vai trò. Thời gian phải thỏa `iat ≤ hiện tại < exp` và `nbf ≤ hiện tại` nếu có. Không cộng thời gian dung sai. Các máy chủ cần đồng bộ đồng hồ.

Sau khi kiểm tra JWT, mô-đun `user` đọc tài khoản ACTIVE cùng vai trò trong một truy vấn PostgreSQL, không lấy mật khẩu hay khóa dòng để ghi. Quyền do máy chủ quyết định ở mỗi yêu cầu. Vai trò mới được cấp hoặc bị thu hồi có hiệu lực từ yêu cầu kế tiếp, kể cả khi JWT cũ còn hạn. Danh sách `roles` trong JWT chỉ phản ánh thời điểm cấp.

| Danh tính | Quyền chung sau xác thực | Giao dịch USER | Quản trị ADMIN |
|---|---|---|---|
| GUEST | Không | Không | Không |
| USER | Có | Có | Không |
| ADMIN | Có | Không | Có |
| USER + ADMIN | Có | Có | Có |

Dùng `@PreAuthorize` với `hasRole('USER')`, `hasRole('ADMIN')` hoặc `hasAnyRole('USER', 'ADMIN')`. Mã quyền tương ứng là `ROLE_USER` và `ROLE_ADMIN`. Tầng nghiệp vụ vẫn phải kiểm tra chủ sở hữu, quan hệ và trạng thái tài nguyên theo [ma trận quyền](docs/requirements.md#3-vai-trò-và-phân-quyền), kể cả khi người gọi có cả hai quyền.

| HTTP | Mã JSON | Ý nghĩa |
|---|---|---|
| 401 | UNAUTHORIZED | Thiếu hoặc sai Bearer, JWT đến hạn, tài khoản không còn tồn tại, bị khóa hoặc mất hết vai trò hợp lệ |
| 403 | FORBIDDEN | Đã xác thực nhưng thiếu quyền thao tác |
| 500 | AUTHENTICATION_FAILED | Lỗi truy vấn tài khoản |

Phản hồi lỗi gồm `code` và `message`. Khi thiếu Bearer hoặc Bearer không hợp lệ, máy chủ trả tiêu đề `WWW-Authenticate` cho Bearer. API hiện không dùng cookie xác thực hoặc phiên HTTP. Resource Server miễn CSRF cho yêu cầu có Bearer trong tiêu đề vì trình duyệt không tự gắn thông tin này. Hai POST công khai cũng được miễn. Các yêu cầu ghi còn lại vẫn chịu kiểm tra CSRF. Cookie CSRF chỉ lưu mã chống giả mạo và không cấp quyền đăng nhập.

Hiện chưa có API nghiệp vụ được bảo vệ. Controller kiểm tra quyền chỉ nằm trong `src/test/java`, được nạp riêng cho `JwtAuthorizationIntegrationTests` và không có trong JAR chạy thật. Tại `backend/` với JDK 21 và PostgreSQL kiểm thử riêng, chạy `./mvnw -B -ntp -Dtest=JwtAuthorizationIntegrationTests test` hoặc `./mvnw -B -ntp clean verify`. Chưa có cơ chế thu hồi từng JWT theo `jti`. Làm mới phiên, xoay vòng refresh token và đăng xuất thuộc #11.

## Tích hợp liên tục cho backend

GitHub Actions tự động biên dịch, kiểm thử và đóng gói backend khi có push lên `main` hoặc khi mở, cập nhật mã hay mở lại pull request vào `main`. Quy trình CI này chưa triển khai ứng dụng.

Mỗi job dùng Ubuntu, Temurin JDK 21 và PostgreSQL 17 riêng, không đọc `.env` hay dùng volume Compose trên máy cá nhân. Sau khi PostgreSQL sẵn sàng, Maven Wrapper chạy kiểm thử với Flyway và Hibernate `ddl-auto=validate`.

Để kiểm tra tương đương từ thư mục gốc, chọn JDK 21 và xuất `POSTGRES_HOST`, `POSTGRES_PORT`, `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` cho một database PostgreSQL 17 **riêng dành cho kiểm thử**. Tài khoản cần quyền tạo đối tượng trong `public`, tạo và xóa schema của mình. Flyway có thể thay đổi lược đồ nên tránh dùng database chứa dữ liệu cá nhân.

```sh
cd backend
./mvnw -B -ntp clean verify
```

- **Chạy thủ công** — Mở [Actions → CampusBook Backend CI](https://github.com/hoangdang2004/campus-book/actions/workflows/backend-ci.yml), chọn **Run workflow**, chọn nhánh rồi xác nhận.
- **Đọc kết quả** — Mở lượt chạy theo commit, xem **Summary** và job **Build and Test Backend**. Khi có lỗi, mở bước đỏ đầu tiên. Kiểm tra log dịch vụ nếu PostgreSQL chưa sẵn sàng. Với Maven, tìm `[ERROR]`, tên test và `Caused by` để phân biệt lỗi biên dịch, migration, ánh xạ hoặc assertion.
- **Tải báo cáo** — Trong **Summary → Artifacts**, tải `backend-test-reports` trong 7 ngày và mở tệp TXT hoặc XML của lớp bị lỗi. CI lưu cả báo cáo khi test thất bại. Nếu build dừng trước khi Maven tạo báo cáo, xem log của bước lỗi.

## Đóng gói và chạy JAR

Trong `backend/`, chạy các lệnh sau trên macOS hoặc Linux. Trên PowerShell, thay `./mvnw` bằng `.\mvnw.cmd`.

```sh
./mvnw clean package
java -jar target/campusbook-0.0.1-SNAPSHOT.jar
```

## Đổi cổng

Cổng mặc định là `8080`. Để dùng `8081`, chạy từ `backend/` rồi mở `http://localhost:8081/`.

**macOS và Linux**

```sh
SERVER_PORT=8081 ./mvnw spring-boot:run
```

**Windows PowerShell**

```powershell
$env:SERVER_PORT = "8081"
.\mvnw.cmd spring-boot:run
```

Sau khi dừng ứng dụng, dùng `Remove-Item Env:SERVER_PORT` để bỏ giá trị đã đặt trong phiên PowerShell.

## Flyway Migration

Flyway chạy SQL từ `backend/src/main/resources/db/migration/` trước khi Hibernate khởi tạo. Tên `V1__create_account_and_role_tables.sql` gồm tiền tố V, số phiên bản, hai dấu gạch dưới và mô tả.

- `universities` và `majors` cung cấp khóa ngoại cho hồ sơ. Mỗi ngành thuộc một trường. Trigger chặn đổi trường hoặc mã ngành.
- `users` lưu email đã chuẩn hóa bằng `lower(btrim(...))`, giá trị băm mật khẩu, tên hiển thị, hồ sơ và trạng thái. Khi có ngành phải có trường. API đăng ký kiểm tra định dạng email và băm mật khẩu bằng BCrypt. Cột `email_verified_at` dành cho bản 1.1.
- `roles` có sẵn `USER` và `ADMIN`. Tra theo mã, không giả định ID. `user_roles` dùng khóa ghép để tránh gán trùng. V1 không tạo tài khoản.
- V2 tạo `refresh_tokens`. Mỗi phiên lưu ID chủ phiên và giá trị băm SHA-256 dạng `BYTEA` duy nhất, dài 32 byte. Bên gọi truyền giá trị đã băm cho `RefreshToken`. Hai chỉ mục riêng trên `user_id` và `expires_at` hỗ trợ tra theo tài khoản và dọn phiên hết hạn.

Flyway ghi phiên bản, thời điểm và checksum trong `flyway_schema_history`. Lần sau Flyway đối chiếu checksum và bỏ qua phiên bản đã áp dụng. Giữ nguyên migration đã chia sẻ. Thay đổi tiếp theo dùng migration mới từ V3.

### Ranh giới tài khoản và phiên

`user` quản lý `User`, `Role` và `UserRole`. Entity liên kết lưu cả thời điểm cấp quyền. `user.AccountAccess` tra email bằng `lower(trim(:email))` tương đương `lower(btrim(...))` trên PostgreSQL. Cột `users.email` giữ nguyên để dùng chỉ mục duy nhất. Giao dịch đọc trả về ID, trạng thái hoạt động và tập mã quyền bất biến. `auth` quản lý `RefreshToken` và chỉ tham chiếu tài khoản qua `user_id`. Xem [kiến trúc §6](docs/architecture.md#s6) và [thiết kế dữ liệu §9.2](docs/database.md#s9).

### Hibernate schema validation

Spring Data JPA cung cấp cơ chế repository. Hibernate chỉ đối chiếu ánh xạ entity với lược đồ khi `ddl-auto=validate`. Kiểm thử JDBC kiểm tra thêm các khóa, chỉ mục và ràng buộc. Flyway quản lý DDL. Các kết nối từ HikariCP dùng UTC. Cấu hình JDBC `logServerErrorDetail=false` ẩn chi tiết dòng vi phạm trong thông báo lỗi để tránh lộ giá trị băm.

## Vận hành PostgreSQL

Chạy lệnh Docker ở thư mục gốc trong Terminal khác.

### Kiểm tra trạng thái

```sh
docker compose ps
docker compose logs --tail=50 postgres
```

- **Running (Up)** — Tiến trình đang chạy, có thể vẫn đang khởi tạo.
- **Starting** — Docker đang chờ kết quả kiểm tra ban đầu.
- **Healthy** — `pg_isready` báo máy chủ nhận kết nối TCP tại `127.0.0.1:5432` trong container. Dùng TCP để tránh báo sẵn sàng khi máy chủ tạm chỉ mở Unix socket. Cần truy vấn riêng để xác minh đăng nhập.
- **Unhealthy** — Nhiều lần kiểm tra thất bại liên tiếp. Xem log trước khi khởi động lại.
- **Exited** — Container đã dừng. Dùng `docker compose ps -a` để xem cả container đã thoát.

### Kiểm tra kết nối PostgreSQL bằng psql

Trên macOS/Linux và PowerShell, chạy lệnh sau để dùng Unix socket trong container.

```sh
docker compose exec postgres sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB"'
```

Trong `psql`, chạy từng dòng.

```sql
SELECT 1;
SELECT version();
SELECT current_database();
SELECT current_user;
```

Để kiểm tra mật khẩu qua TCP, thêm `-h postgres -W` sau `psql` và nhập mật khẩu khi được hỏi.

### Kiểm tra lịch sử migration

Trong `psql` sau khi ứng dụng hoặc kiểm thử khởi động, đối chiếu hai lần chạy. V1 và V2 mỗi phiên bản có đúng một dòng thành công, checksum và thời điểm cài đặt giữ nguyên.

```sql
SELECT installed_rank, version, description, checksum, installed_on, success
FROM flyway_schema_history
ORDER BY installed_rank;

SELECT version, count(*), bool_and(success) FROM flyway_schema_history GROUP BY version;
```

### Kiểm tra danh sách bảng

```sql
SELECT table_name FROM information_schema.tables
WHERE table_schema = 'public' AND table_type = 'BASE TABLE'
ORDER BY table_name;
```

Sau V2 có sáu bảng nghiệp vụ (gồm `refresh_tokens`) cùng `flyway_schema_history`. Thoát bằng `\q`.

### Thông tin kết nối cho backend

Mẫu URL JDBC là `jdbc:postgresql://<host>:<port>/<database>`. Tên cơ sở dữ liệu lấy từ `POSTGRES_DB`.

| Nơi chạy Spring Boot | Địa chỉ | URL với giá trị mẫu |
|---|---|---|
| Máy phát triển | `127.0.0.1` và `POSTGRES_PORT` | `jdbc:postgresql://127.0.0.1:5432/campusbook` |
| Container cùng mạng Compose | Tên dịch vụ `postgres` và cổng nội bộ `5432` | `jdbc:postgresql://postgres:5432/campusbook` |

Trong container backend, `localhost` trỏ về chính container đó. Compose chỉ công bố cổng trên IPv4 loopback của máy phát triển.

## Dừng hệ thống

Nhấn `Ctrl+C` và chờ Spring Boot dừng trước khi dừng PostgreSQL. Từ thư mục gốc dùng `docker compose stop postgres` để giữ dữ liệu.

| Lệnh | Khi sử dụng |
|---|---|
| `docker compose stop` | Dừng cuối phiên, giữ container và dữ liệu |
| `docker compose start` | Chạy lại container đã dừng |
| `docker compose restart` | Khởi động lại container với cấu hình cũ |
| `docker compose down` | Gỡ container và mạng dự án, giữ volume |
| `docker compose up -d` | Tạo lại sau khi gỡ, chạy lại sau khi mở Docker hoặc áp dụng cấu hình mới |

Chính sách `restart: "no"` giúp tránh tự chạy PostgreSQL khi mở Docker.

### Lưu trữ dữ liệu

Docker quản lý volume có tên `postgres_data` bên ngoài Git. Với project mặc định `campusbook`, Docker gắn `campusbook_postgres_data` vào `/var/lib/postgresql/data` của PostgreSQL 17. Dừng, khởi động lại hoặc gỡ container vẫn giữ dữ liệu. Dùng lại cùng project và volume khi tạo container mới.

Image chỉ dùng ba biến khởi tạo khi thư mục dữ liệu trống. Đổi tên database, tài khoản hoặc mật khẩu trong `.env` không sửa dữ liệu đã lưu. Muốn đổi mật khẩu, đăng nhập bằng tài khoản hiện có, chạy `\password` trong `psql`, cập nhật `.env` rồi chạy `docker compose up -d`.

**Cảnh báo mất dữ liệu** — Xóa volume hoặc thêm `-v` vào lệnh `down` sẽ xóa dữ liệu trong volume. Hãy sao lưu trước khi thay đổi nơi lưu hoặc nâng phiên bản lớn của PostgreSQL. Nâng phiên bản lớn cần kế hoạch chuyển dữ liệu.

## Xử lý lỗi thường gặp

- **Sai phiên bản Java** — Đặt `JAVA_HOME` trỏ đến thư mục JDK 21 và đưa thư mục `bin` của JDK đó lên đầu `PATH`. Kiểm tra lại bằng Wrapper. Trên macOS, nếu hệ thống đã nhận diện JDK 21, chạy trong phiên hiện tại

  ```sh
  export JAVA_HOME=$(/usr/libexec/java_home -v 21)
  export PATH="$JAVA_HOME/bin:$PATH"
  ```

- **Permission denied** — Chạy `chmod +x mvnw` trong `backend/` trên macOS hoặc Linux.
- **Cổng 8080 đang bận** — Chọn cổng trống bằng `SERVER_PORT`.
- **Lỗi tải thư viện lần đầu** — Kiểm tra Internet, DNS, proxy và quyền truy cập `repo.maven.apache.org`, sau đó chạy lại lệnh bị lỗi.

- **Không kết nối được daemon** — Mở Docker Desktop hoặc khởi động runtime cục bộ, kiểm tra context rồi chạy lại `docker info`.
- **Thiếu Compose** — Kiểm tra `docker compose version` và chọn plugin Compose V2 phù hợp với hệ điều hành.
- **Cổng 5432 đã dùng** — Giữ nguyên dịch vụ đang chạy. Đặt `POSTGRES_PORT=5433` trong `.env` nếu 5433 còn trống, chạy lại `docker compose up -d` và đổi cổng cho ứng dụng trên máy. Cổng trong mạng Compose vẫn là 5432.
- **Thiếu tệp hoặc biến sai** — Làm theo mục 2, kiểm tra biến trùng tên trong shell, dùng cổng số từ 1 đến 65535 và chạy `docker compose config --quiet`.
- **Sai mật khẩu hoặc database không tồn tại** — Kiểm tra đúng host, cổng và volume. Dùng tài khoản ban đầu kết nối tới database `postgres`, xem `\du` và `\l` trong `psql`. Khôi phục cấu hình tương ứng với volume cũ theo phần lưu trữ dữ liệu.
- **Unhealthy kéo dài** — Xem log ở phần kiểm tra trạng thái, kiểm tra quyền ghi, phiên bản dữ liệu và dung lượng Docker.
- **Image không tương thích** — Kiểm tra kiến trúc Server trong `docker info` và nền tảng của tag chính thức. Dùng Linux containers, tránh ép kiến trúc hoặc đổi phiên bản lớn trên volume cũ.
- **Hết dung lượng** — Kiểm tra ổ đĩa máy và `docker system df`. Tăng dung lượng khả dụng cho Docker trước khi thử lại, giữ nguyên volume dữ liệu.
- **Connection refused hoặc sai cổng** — Đối chiếu `docker compose port postgres 5432` với `POSTGRES_HOST` và `POSTGRES_PORT`. Kiểm tra trạng thái healthy và nạp lại biến.
- **Maven không kết nối được hoặc thiếu biến** — Compose không xuất biến cho Maven. Chạy lại bước 4 trong đúng Terminal, kiểm tra đường dẫn `../.env` và biến ghi đè từ IDE. Không in mật khẩu.
- **Password authentication failed** — Kiểm tra đăng nhập TCP và thông tin khởi tạo volume. Đổi riêng tệp môi trường không đổi mật khẩu trong PostgreSQL.
- **Flyway migration failed** — Đọc lỗi SQL đầu tiên, kiểm tra quyền, thứ tự phụ thuộc và lịch sử. Thử bản sửa trên database mới cô lập trước khi áp dụng.
- **Checksum mismatch** — Khôi phục đúng tệp đã phát hành từ Git, đưa thay đổi vào phiên bản tiếp theo. Không sửa trực tiếp lịch sử.
- **Unsupported Database** — Kiểm tra phiên bản PostgreSQL và `./mvnw dependency:tree`. Cần module `flyway-database-postgresql` cùng phiên bản với `flyway-core`.
- **Hibernate schema validation failed** — So sánh bảng, cột và kiểu dữ liệu với entity và các migration đã chạy. Bổ sung migration khi cần, giữ chế độ validate.
- **Schema có bảng lạ hoặc thiếu lịch sử** — Dừng ứng dụng, kiểm tra database, schema và volume, sao lưu và xác định nguồn dữ liệu trước khi xử lý. Không tự baseline hay xóa dữ liệu.

## Tài liệu dự án

- [Yêu cầu và phạm vi MVP](docs/requirements.md)
- [Kiến trúc Modular Monolith](docs/architecture.md)
- [Thiết kế cơ sở dữ liệu](docs/database.md)
