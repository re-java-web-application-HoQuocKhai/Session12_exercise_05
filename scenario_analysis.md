# Báo cáo Phân tích Kịch bản Lỗi (Scenario Analysis)

Trong quá trình phát triển ứng dụng Spring Boot (Session 12), nếu cấu hình không chính xác, hệ thống có thể gặp các lỗi sau đây. Dưới đây là 3 tình huống phổ biến và cách xử lý:

## 1. Sai vị trí đặt file ảnh (Static Resources) khiến giao diện không hiển thị ảnh
**Tình huống:** Bác sĩ được thêm vào hệ thống với ảnh đại diện `avatar.jpg`, nhưng trên giao diện web lại hiển thị biểu tượng ảnh bị lỗi (broken image).
**Nguyên nhân:** Spring Boot mặc định phục vụ các file tĩnh từ các thư mục: `/static`, `/public`, `/resources`, hoặc `/META-INF/resources` bên trong `src/main/resources`. Nếu lập trình viên đặt file ảnh ở ngoài các thư mục này (ví dụ: `src/main/images` hoặc `src/images`), Spring Boot sẽ không thể tìm thấy và trả về mã lỗi `404 Not Found` khi trình duyệt yêu cầu file ảnh.
**Cách khắc phục:** Đảm bảo toàn bộ ảnh đại diện được upload/copy đúng vào thư mục `src/main/resources/static/images/`. Trên giao diện Thymeleaf, đường dẫn ảnh sẽ là `<img th:src="@{/images/avatar.jpg}" />`.

## 2. Lỗi xung đột Port (Port Conflict) do sai cấu hình Port
**Tình huống:** Khi chạy ứng dụng bằng `./gradlew bootRun` hoặc chạy hàm `main`, hệ thống báo lỗi `Web server failed to start. Port 8080 was already in use`.
**Nguyên nhân:** Mặc định Spring Boot sử dụng cổng 8080 cho Tomcat. Nếu trên máy tính đang có một ứng dụng khác (ví dụ: Oracle, một project Spring Boot khác, hoặc Tomcat rời) đang chạy ở cổng 8080, ứng dụng mới sẽ không thể khởi động do không thể bind vào port này.
**Cách khắc phục:** Cấu hình lại port trong file `src/main/resources/application.properties` bằng cách thêm dòng `server.port=8081` (như yêu cầu bài toán) để chuyển sang dùng một cổng đang trống.

## 3. Lỗi thiếu Dependency Spring Web trong `build.gradle`
**Tình huống:** Ứng dụng khởi động lên rồi tắt ngay lập tức, không có dòng log báo Tomcat started on port... và không thể truy cập bất kỳ đường dẫn nào.
**Nguyên nhân:** Trong file `build.gradle` thiếu dependency `spring-boot-starter-web`. Spring Boot sẽ mặc định đây là một ứng dụng Command Line (Non-Web Application). Nó sẽ chạy qua hàm `main`, thực thi các logic cấu hình và lập tức dừng lại vì không có Embedded Server (Tomcat) nào được khởi tạo để giữ ứng dụng chạy ngầm chờ request.
**Cách khắc phục:** Thêm dependency `implementation 'org.springframework.boot:spring-boot-starter-web'` vào khối `dependencies {}` trong `build.gradle` và load lại Gradle project.
