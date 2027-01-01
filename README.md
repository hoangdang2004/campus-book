# CampusBook

CampusBook là nền tảng giúp sinh viên đại học mua bán giáo trình và sách học thuật đã qua sử dụng. Mục tiêu là giúp người mua tìm đúng sách theo trường, ngành, môn học và ngân sách.

## Trạng thái phát triển

- **Đã hoàn thành** — Đặc tả MVP, thiết kế kiến trúc và thiết kế cơ sở dữ liệu.
- **Đã triển khai** — Nền tảng backend Spring Boot, máy chủ Tomcat nhúng và kiểm thử khởi tạo Spring context. PostgreSQL cục bộ chạy riêng bằng Docker Compose. Chưa có API nghiệp vụ.
- **Dự kiến** — Kết nối Spring Boot với PostgreSQL, Spring Data JPA và Flyway, sau đó phát triển xác thực với Spring Security, đăng bán, tìm sách và đặt mua.

Backend dùng Java 21, Spring Boot 4.2.1, Spring Web MVC, Jakarta Bean Validation và Spring Boot Test với JUnit Jupiter. Maven Wrapper 3.3.4 tải Maven 3.10.2. Theo kiến trúc Modular Monolith, các mô-đun sẽ nằm dưới package `com.campusbook` và được đóng gói trong cùng một JAR.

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
│       ├── main/java/com/campusbook/CampusBookApplication.java
│       ├── main/resources/application.yml
│       └── test/java/com/campusbook/CampusBookApplicationTests.java
└── docs/
    ├── requirements.md
    ├── architecture.md
    └── database.md
```

## Môi trường

Cần JDK 21 và Internet trong lần đầu tải Maven, plugin và thư viện. Ở bước khởi tạo (#4), bạn không cần cài Maven toàn hệ thống, PostgreSQL hay Docker.

```sh
java -version
javac -version
```

Cả hai lệnh phải báo phiên bản 21. Kiểm tra thêm phiên bản Java mà Wrapper sử dụng trong bước tiếp theo.

## Chạy từ thư mục gốc

### macOS và Linux

```sh
cd backend
./mvnw --version
./mvnw clean test
./mvnw spring-boot:run
```

### Windows PowerShell

```powershell
cd backend
.\mvnw.cmd --version
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

### Kiểm tra ứng dụng

Chờ log xuất hiện `Tomcat started on port 8080` và `Started CampusBookApplication`. Mở `http://localhost:8080/` trong trình duyệt. HTTP 404 là kết quả dự kiến vì chưa có controller cho đường dẫn `/`. Nhấn `Ctrl+C` để dừng trước khi chạy lệnh khác trong cùng cửa sổ.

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

## Xử lý lỗi thường gặp

- **Sai phiên bản Java** — Đặt `JAVA_HOME` trỏ đến thư mục JDK 21 và đưa thư mục `bin` của JDK đó lên đầu `PATH`. Kiểm tra lại bằng Wrapper. Trên macOS, nếu hệ thống đã nhận diện JDK 21, chạy trong phiên hiện tại

  ```sh
  export JAVA_HOME=$(/usr/libexec/java_home -v 21)
  export PATH="$JAVA_HOME/bin:$PATH"
  ```

- **Permission denied** — Chạy `chmod +x mvnw` trong `backend/` trên macOS hoặc Linux.
- **Cổng 8080 đang bận** — Chọn cổng trống bằng `SERVER_PORT`.
- **Lỗi tải thư viện lần đầu** — Kiểm tra Internet, DNS, proxy và quyền truy cập `repo.maven.apache.org`, sau đó chạy lại lệnh bị lỗi.

## Thiết lập PostgreSQL bằng Docker Compose

### 1. Yêu cầu môi trường

Cần Docker Engine hoặc runtime tương thích, Docker CLI và Docker Compose V2. Dùng `psql` trong image chính thức `postgres:17.12`, không cần cài PostgreSQL trên máy. Backend ở #4 vẫn chạy độc lập. Chạy các lệnh bên dưới từ thư mục gốc của dự án, ngoài thư mục `backend/`.

### 2. Kiểm tra Docker

```sh
docker --version
docker compose version
docker info
```

Hai lệnh đầu kiểm tra công cụ dòng lệnh. Khi daemon sẵn sàng, `docker info` hiển thị thông tin phần Server mà không báo lỗi kết nối. Kiểm tra `docker context ls` để chắc chắn đang dùng Docker cục bộ.

### 3. Tạo tệp môi trường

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

Mở `.env` bằng trình soạn thảo và **thay mật khẩu mẫu trước khi khởi động**. Dùng mật khẩu ngẫu nhiên riêng cho máy này, ví dụ chuỗi hex do trình quản lý mật khẩu sinh. Compose chỉ kiểm tra giá trị khác rỗng. Không commit `.env` hay chia sẻ đầu ra của `docker compose config` khi thiếu `--quiet`.

| Biến | Mục đích | Giá trị mẫu | Bắt buộc | Khi thiếu hoặc rỗng |
|---|---|---|---|---|
| `POSTGRES_DB` | Cơ sở dữ liệu ban đầu | `campusbook` | Có | Compose báo lỗi |
| `POSTGRES_USER` | Tài khoản quản trị ban đầu | `campusbook` | Có | Compose báo lỗi |
| `POSTGRES_PASSWORD` | Mật khẩu tài khoản trên | `replace_with_your_local_password` | Có | Compose báo lỗi |
| `POSTGRES_PORT` | Cổng trên máy phát triển | `5432` | Không | Dùng `5432` |

Compose thay `${...}` bằng giá trị từ shell hoặc `.env` trước khi tạo container. Biến trong shell được ưu tiên. Mục `environment` truyền ba biến khởi tạo vào container. Trong healthcheck, `$$` giữ lại một dấu `$` để shell trong container đọc đúng tên tài khoản và cơ sở dữ liệu khi chạy.

### 4. Khởi động PostgreSQL

```sh
docker compose config --quiet
docker compose up -d
docker compose ps
```

Nếu kiểm tra cấu hình báo lỗi, sửa trước khi chạy tiếp. Lần đầu Docker tải image và tạo volume. Chờ dịch vụ `postgres` chuyển sang `Up ... (healthy)`.

### 5. Kiểm tra trạng thái

```sh
docker compose ps
docker compose logs --tail=50 postgres
```

- **Running (Up)** — Tiến trình đang chạy, có thể vẫn đang khởi tạo.
- **Starting** — Docker đang chờ kết quả kiểm tra ban đầu.
- **Healthy** — `pg_isready` báo máy chủ nhận kết nối TCP tại `127.0.0.1:5432` trong container. Dùng TCP để tránh báo sẵn sàng khi máy chủ tạm chỉ mở Unix socket. Cần truy vấn riêng để xác minh đăng nhập.
- **Unhealthy** — Nhiều lần kiểm tra thất bại liên tiếp. Xem log trước khi khởi động lại.
- **Exited** — Container đã dừng. Dùng `docker compose ps -a` để xem cả container đã thoát.

### 6. Kết nối PostgreSQL bằng psql

Trên macOS/Linux và PowerShell, chạy lệnh sau để dùng Unix socket trong container.

```sh
docker compose exec postgres sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB"'
```

Trong `psql`, chạy từng dòng và thoát bằng `\q`.

```sql
SELECT 1;
SELECT version();
SELECT current_database();
SELECT current_user;
\q
```

Để kiểm tra mật khẩu qua TCP, thêm `-h postgres -W` sau `psql` và nhập mật khẩu khi được hỏi.

### 7. Thông tin kết nối cho backend trong tương lai

Mẫu URL JDBC là `jdbc:postgresql://<host>:<port>/<database>`. Tên cơ sở dữ liệu lấy từ `POSTGRES_DB`.

| Nơi chạy Spring Boot | Địa chỉ | URL với giá trị mẫu |
|---|---|---|
| Máy phát triển | `127.0.0.1` và `POSTGRES_PORT` | `jdbc:postgresql://localhost:5432/campusbook` |
| Container cùng mạng Compose | Tên dịch vụ `postgres` và cổng nội bộ `5432` | `jdbc:postgresql://postgres:5432/campusbook` |

Trong container backend, `localhost` trỏ về chính container đó. Compose chỉ công bố cổng trên IPv4 loopback của máy phát triển.

### 8. Dừng và khởi động lại

| Lệnh | Khi sử dụng |
|---|---|
| `docker compose stop` | Dừng cuối phiên, giữ container và dữ liệu |
| `docker compose start` | Chạy lại container đã dừng |
| `docker compose restart` | Khởi động lại container với cấu hình cũ |
| `docker compose down` | Gỡ container và mạng dự án, giữ volume |
| `docker compose up -d` | Tạo lại sau khi gỡ, chạy lại sau khi mở Docker hoặc áp dụng cấu hình mới |

Chính sách `restart: "no"` giúp tránh tự chạy PostgreSQL khi mở Docker.

### 9. Lưu trữ dữ liệu

Docker quản lý volume có tên `postgres_data` bên ngoài Git. Với project mặc định `campusbook`, Docker gắn `campusbook_postgres_data` vào `/var/lib/postgresql/data` của PostgreSQL 17. Dừng, khởi động lại hoặc gỡ container vẫn giữ dữ liệu. Dùng lại cùng project và volume khi tạo container mới.

Image chỉ dùng ba biến khởi tạo khi thư mục dữ liệu trống. Đổi tên database, tài khoản hoặc mật khẩu trong `.env` không sửa dữ liệu đã lưu. Muốn đổi mật khẩu, đăng nhập bằng tài khoản hiện có, chạy `\password` trong `psql`, cập nhật `.env` rồi chạy `docker compose up -d`.

**Cảnh báo mất dữ liệu** — Xóa volume hoặc thêm `-v` vào lệnh `down` sẽ xóa dữ liệu trong volume. Hãy sao lưu trước khi thay đổi nơi lưu hoặc nâng phiên bản lớn của PostgreSQL. Nâng phiên bản lớn cần kế hoạch chuyển dữ liệu.

### 10. Xử lý lỗi thường gặp

- **Không kết nối được daemon** — Mở Docker Desktop hoặc khởi động runtime cục bộ, kiểm tra context rồi chạy lại `docker info`.
- **Thiếu Compose** — Kiểm tra `docker compose version` và chọn plugin Compose V2 phù hợp với hệ điều hành.
- **Cổng 5432 đã dùng** — Giữ nguyên dịch vụ đang chạy. Đặt `POSTGRES_PORT=5433` trong `.env` nếu 5433 còn trống, chạy lại `docker compose up -d` và đổi cổng cho ứng dụng trên máy. Cổng trong mạng Compose vẫn là 5432.
- **Thiếu tệp hoặc biến sai** — Làm theo mục 3, kiểm tra biến trùng tên trong shell, dùng cổng số từ 1 đến 65535 và chạy `docker compose config --quiet`.
- **Sai mật khẩu hoặc database không tồn tại** — Kiểm tra đúng host, cổng và volume. Dùng tài khoản ban đầu kết nối tới database `postgres`, xem `\du` và `\l` trong `psql`. Khôi phục cấu hình tương ứng với volume cũ theo mục 9.
- **Unhealthy kéo dài** — Xem log ở mục 5, kiểm tra quyền ghi, phiên bản dữ liệu và dung lượng Docker.
- **Image không tương thích** — Kiểm tra kiến trúc Server trong `docker info` và nền tảng của tag chính thức. Dùng Linux containers, tránh ép kiến trúc hoặc đổi phiên bản lớn trên volume cũ.
- **Hết dung lượng** — Kiểm tra ổ đĩa máy và `docker system df`. Tăng dung lượng khả dụng cho Docker trước khi thử lại, giữ nguyên volume dữ liệu.

### 11. Phạm vi hiện tại

Issue #5 chỉ cung cấp PostgreSQL cục bộ. Cấu hình datasource Spring Boot, driver JDBC, Spring Data JPA, Flyway, ánh xạ entity, tạo lược đồ, xác thực người dùng ứng dụng và API nghiệp vụ thuộc các bước sau.

## Tài liệu dự án

- [Yêu cầu và phạm vi MVP](docs/requirements.md)
- [Kiến trúc Modular Monolith](docs/architecture.md)
- [Thiết kế cơ sở dữ liệu](docs/database.md)
