# Quy ước dự án FitSlot Booking (cho agent và người làm bài)

Tài liệu này là quy ước làm việc bắt buộc khi sửa mã trong repository này.
Mọi thay đổi phải kiểm chứng được bằng các lệnh ở mục 4.

## 1. Phạm vi và ngăn xếp công nghệ

- Ứng dụng gồm `fitslot-booking/backend` (Spring Boot 3.3.5, **Java 21** theo quyết định của người làm bài, thay cho Java 17 trong đề gốc; Gradle wrapper `gradlew.bat`, không chuyển sang Maven) và `fitslot-booking/frontend` (React 18 + Vite 5, cổng 5173, backend cổng 8080).
- Cơ sở dữ liệu MySQL 8, database `fitslot_db`, thông tin kết nối đọc từ `fitslot-booking/.env` (biến `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `FITSLOT_TODAY`).
- Không sửa `sample-agent.diff`. Không sửa dữ liệu mẫu trong `database/init.sql`; bảng mới do JPA tự tạo khi backend chạy (`spring.jpa.hibernate.ddl-auto=update`), vì giảng viên chấm trên bộ dữ liệu khác cùng cấu trúc bảng `trainers`/`bookings`.
- Phạm vi không làm: xác thực/người dùng đăng nhập, thêm/sửa/xóa huấn luyện viên, tự động chuyển trạng thái bằng scheduler, phân trang danh sách.

## 2. Quy ước mã và nghiệp vụ nền

- Tên tệp, lớp, biến, hàm, bảng, cột, API mới đặt bằng tiếng Anh có nghĩa.
- Sai dữ liệu đầu vào trả **400**, không tìm thấy trả **404**, vi phạm trạng thái/quy tắc trả **409**; mọi lỗi dùng `ApiException` và `GlobalExceptionHandler`, thân lỗi dạng `{ "error": "..." }`. Không thêm cơ chế xử lý lỗi song song.
- **Ngày hiện tại của hệ thống luôn lấy từ `BookingService.getToday()`** (nguồn `FITSLOT_TODAY` trong `.env`, hiện tại là 2026-12-22). Cấm dùng `LocalDate.now()` và cấm viết cứng ngày này trong code.
- Giờ tập: bắt đầu từ 06:00, kết thúc không muộn hơn 22:00, phút bắt đầu là 00 hoặc 30, thời lượng lấy từ `Trainer.sessionMinutes`. Trùng giờ là khoảng nửa mở: `startA < endB && startB < endA`; buổi kết thúc 09:00 và buổi bắt đầu 09:00 không trùng.
- Chỉ buổi `BOOKED` và `CHECKED_IN` giữ giờ của huấn luyện viên. Buổi `CANCELLED` không chặn đặt mới, đổi lịch, hay bất kỳ thao tác giữ giờ nào.
- Tiền là số nguyên VND (`int`). Mọi khoản phí tính phần trăm trên giá buổi rồi **làm tròn đến nghìn đồng**: lẻ từ 500 trở lên làm tròn lên, dưới 500 bỏ (18.500 → 19.000; 37.000 giữ nguyên). Chỉ dùng một hàm làm tròn chung.
- **Cấm viết cứng dữ liệu mẫu**: không hardcode `id`, ngày, giờ, số tiền của `init.sql` trong code. Mọi tính toán suy ra từ `Booking`, `Trainer` và `getToday()`.
- Backend giữ mẫu trả về hiện có (controller trả `Map` chứa entity) để không phá vỡ chức năng cũ; service là nơi chứa toàn bộ quy tắc nghiệp vụ, controller chỉ nhận/gửi dữ liệu.

## 3. Quy ước frontend

- Mọi lời gọi HTTP đi qua `frontend/src/api/bookingsApi.js`; component không tự `fetch`.
- Sau mỗi thao tác thành công (check-in, đổi lịch, hủy, đặt mới), tải lại danh sách từ backend — không sửa state bằng dữ liệu bịa; lịch sử đổi lịch và báo cáo đọc từ MySQL qua API nên tải lại trang vẫn còn.
- Lỗi từ backend hiển thị nguyên văn `error` trong banner; nút bấm gửi thao tác phải không vỡ giao diện khi bị lỗi (ví dụ check-in sai ngày).

## 4. Cách kiểm chứng bắt buộc cho từng thay đổi

1. Backend: `.\gradlew.bat test` trong `fitslot-booking/backend` phải xanh (test mới cho từng quy tắc trước khi viết code nghiệp vụ).
2. Chạy thật: nạp lại `database/init.sql` bằng MySQL (dừng backend trước vì file này `DROP DATABASE`), chạy lại backend, gọi API bằng `curl.exe` và ghi đầu vào/kết quả thật vào `submission.md`. Không chép lời báo cáo của agent thay cho kết quả chạy.
3. Frontend: `npm run build` trong `fitslot-booking/frontend` không lỗi; mở giao diện kiểm tra thao tác mới và tải lại trang.
4. Git: `.env`, `backend/build/`, `backend/.gradle/`, `frontend/node_modules/` không bao giờ được vào git (đã có trong `.gitignore`); commit theo từng mục việc bằng thông điệp tiếng Anh; `git status` sạch khi bàn giao.

## 5. Lệnh thường dùng (Windows / PowerShell)

```powershell
# Nạp lại dữ liệu mẫu (trong fitslot-booking/, khi backend đang tắt)
Get-Content database/init.sql | mysql -u root -p

# Chạy backend (trong fitslot-booking/backend)
.\gradlew.bat bootRun

# Chạy frontend (trong fitslot-booking/frontend)
npm install
npm run dev
npm run build

# Kiểm tra sức khỏe hệ thống sau khi chạy backend
curl.exe http://localhost:8080/api/health
```
