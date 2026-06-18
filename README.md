# SmartBox Project

Repository này gồm 3 thành phần chính:
- **SmartBox**: ứng dụng Android client chính cho hệ thống thuê tủ locker.
- **baitap**: một phiên bản Android client khác, có cấu trúc tương tự.
- **smartbox-backend**: backend API dùng Spring Boot, kết nối MongoDB để xử lý dữ liệu người dùng, đơn hàng, tủ locker và thanh toán.

## Mục tiêu hệ thống
Hệ thống hỗ trợ:
- đăng ký / đăng nhập người dùng
- tìm kiếm và xem thông tin locker
- tạo đơn hàng thuê locker
- quản lý trạng thái đơn hàng
- hỗ trợ tính toán giá và xử lý thanh toán

## Cấu trúc thư mục
- `SmartBox/`: dự án Android client chính.
- `baitap/`: dự án Android client phụ, dùng cho một phiên bản giao diện/flow khác.
- `smartbox-backend/`: backend Spring Boot với controller, service, repository và model.

## Công nghệ sử dụng
### Frontend (Android)
- Android Studio / Gradle
- Java/Kotlin
- Retrofit
- Material Components, RecyclerView, Glide, ZXing

### Backend
- Java 17
- Spring Boot 3.4.5
- Spring Web
- Spring Data MongoDB
- Maven

## Yêu cầu môi trường
- JDK 17+
- Android Studio
- Maven / Maven Wrapper
- MongoDB (đang dùng MongoDB Atlas)

## Hướng dẫn chạy backend
1. Vào thư mục backend:
   ```bash
   cd smartbox-backend
   ./mvnw spring-boot:run
   ```
2. Backend sẽ chạy ở cổng mặc định của Spring Boot.

## Hướng dẫn chạy ứng dụng Android
1. Mở thư mục `SmartBox` hoặc `baitap` bằng Android Studio.
2. Chạy `Sync Project with Gradle Files`.
3. Chọn thiết bị/emulator và build/run.

## Cấu hình kết nối database
Backend đọc thông tin kết nối MongoDB từ file:
- `smartbox-backend/src/main/resources/application.properties`

> Nếu cần thay đổi DB hoặc môi trường chạy, hãy cập nhật file cấu hình này.

## Ghi chú
- Các API backend nằm trong thư mục controller của module `smartbox-backend`.
- Nên chạy backend trước khi test các ứng dụng Android.

## Tài liệu tham khảo
- Spring Boot
- Android Developer
- MongoDB
