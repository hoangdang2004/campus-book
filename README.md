# CampusBook

CampusBook là nền tảng giúp sinh viên đại học mua bán giáo trình và sách học thuật đã qua sử dụng. Mục tiêu là giúp người mua tìm đúng sách theo trường, ngành, môn học và ngân sách.

## Trạng thái phát triển

- **Đã hoàn thành** — Đặc tả MVP, thiết kế kiến trúc và thiết kế cơ sở dữ liệu.
- **Đã triển khai** — Nền tảng backend Spring Boot, máy chủ Tomcat nhúng và kiểm thử khởi tạo Spring context. Chưa có API nghiệp vụ.
- **Dự kiến** — Tích hợp PostgreSQL, Spring Data JPA và Flyway, sau đó phát triển xác thực với Spring Security, đăng bán, tìm sách và đặt mua.

Backend dùng Java 21, Spring Boot 4.2.1, Spring Web MVC, Jakarta Bean Validation và Spring Boot Test với JUnit Jupiter. Maven Wrapper 3.3.4 tải Maven 3.10.2. Theo kiến trúc Modular Monolith, các mô-đun sẽ nằm dưới package `com.campusbook` và được đóng gói trong cùng một JAR.

```text
.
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

## Tài liệu dự án

- [Yêu cầu và phạm vi MVP](docs/requirements.md)
- [Kiến trúc Modular Monolith](docs/architecture.md)
- [Thiết kế cơ sở dữ liệu](docs/database.md)
