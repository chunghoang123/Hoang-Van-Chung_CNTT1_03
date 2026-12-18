# Implementation Plan – FitSlot Booking Exam 03 (mục 4.1–4.3)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:test-driven-development to implement task-by-task (viết test đỏ trước, code tối thiểu, chạy xanh), commit sau mỗi nhiệm vụ.

**Goal:** Sửa lỗi thứ tự danh sách và hoàn thành check-in, đổi lịch có phí + lịch sử lưu MySQL, hủy buổi có phí phạt, quyết định vắng mặt Phương án A và báo cáo tháng — trên cả Backend, MySQL và giao diện React — không phá vỡ các chức năng đã có.

**Architecture:** Giữ nguyên kiến trúc starter-kit: controller mỏng nhận/trả `Map`, toàn bộ quy tắc trong `BookingService`, truy vấn sắp xếp/lọc bằng Spring Data derived query, bảng lịch sử đổi lịch do JPA tự tạo. Frontend chỉ gọi API qua `bookingsApi.js` và tải lại danh sách sau mỗi thao tác.

**Tech Stack:** Java 21, Spring Boot 3.3.5, Gradle wrapper, MySQL 8, React 18 + Vite 5, JUnit 5 + Mockito + AssertJ.

**Spec:** `docs/specification.md`

## Global Constraints

- `TODAY` luôn từ `BookingService.getToday()` (nguồn `FITSLOT_TODAY`); cấm `LocalDate.now()`, cấm hardcode id/ngày/giờ/số tiền dữ liệu mẫu.
- Lỗi: 400 dữ liệu sai, 404 không tồn tại, 409 vi phạm trạng thái/quy tắc, thân `{error}` qua `ApiException`/`GlobalExceptionHandler`.
- Tiền `int` VND; làm tròn đến nghìn đồng (lẻ ≥ 500 lên, < 500 xuống) bằng một hàm chung.
- Chỉ `BOOKED`/`CHECKED_IN` giữ giờ HLV; trùng giờ là giao khoảng nửa mở.
- Không sửa `sample-agent.diff`, không sửa dữ liệu trong `init.sql`; không commit `.env`.

## Review Focus

- Buổi đã hủy bị dùng để chặn đổi lịch/đặt buổi (phải bỏ qua trạng thái `CANCELLED`) — kiểm ở Task 2.
- Làm tròn phí bằng chia số nguyên cắt cụt trước khi làm tròn (18.500 thành 18.000) — kiểm ở Task 2/3.
- Biên giờ phí đổi lịch 11:30/12:00/16:30/17:00 và biên ngày đổi lịch +7/+8 ngày — kiểm ở Task 2.
- Ngày kết thúc đúng 22:00 theo thời lượng từng HLV (60 phút bắt đầu 21:00 được, 90 phút bắt đầu 21:00 bị 400) — kiểm ở Task 2.
- Báo cáo tháng thiếu loại lớp không có buổi (phải điền 0) và buổi `BOOKED` bị tính nhầm doanh thu — kiểm ở Task 3.

---

### Task 1: Java 21 + mục 4.1 (thứ tự, lọc loại lớp, check-in)

**Files:**
- Modify: `fitslot-booking/backend/build.gradle` (toolchain 17 → 21)
- Modify: `fitslot-booking/backend/src/main/java/com/fitslot/repository/BookingRepository.java` (đổi derived query sắp xếp)
- Modify: `fitslot-booking/backend/src/main/java/com/fitslot/service/BookingService.java` (`listBookings(status, category)`, `findBooking`, `checkInBooking`)
- Modify: `fitslot-booking/backend/src/main/java/com/fitslot/controller/BookingController.java` (param `category`, `POST /{id}/check-in`)
- Modify: `fitslot-booking/frontend/src/api/bookingsApi.js`, `fitslot-booking/frontend/src/App.jsx` (ô chọn loại lớp, nút Check-in)
- Test: `fitslot-booking/backend/src/test/java/com/fitslot/service/BookingServiceListCheckInTest.java`

**Interfaces:**
- Produces: `List<Booking> listBookings(String statusFilter, String categoryFilter)`; `Booking checkInBooking(Long bookingId)`; `GET /api/bookings?status=&category=`; `POST /api/bookings/{id}/check-in` → `{booking}`.

- [ ] Bước 1: Viết test đỏ — lọc loại sai ném 400; check-in `BOOKED` đúng `TODAY` thành `CHECKED_IN`; check-in khác ngày/sai trạng thái ném 409; check-in id không tồn tại ném 404. Chạy `.\gradlew.bat test` thấy lỗi biên dịch/assert (đỏ vì chưa có code).
- [ ] Bước 2: Sửa derived query thành `findAllByOrderBySessionDateAscStartTimeAscIdAsc`; thêm lọc category trong service; thêm `checkInBooking` theo đặc tả mục 3.
- [ ] Bước 3: Thêm API + giao diện (ô chọn loại lớp, nút Check-in từng dòng). Chạy test xanh, `npm run build` xanh.
- [ ] Bước 4: Commit `feat: fix booking order, add category filter and check-in`.

### Task 2: Mục 4.2 (đổi lịch có phí, lịch sử MySQL)

**Files:**
- Create: `fitslot-booking/backend/src/main/java/com/fitslot/dto/RescheduleBookingRequest.java`
- Create: `fitslot-booking/backend/src/main/java/com/fitslot/model/RescheduleLog.java`
- Create: `fitslot-booking/backend/src/main/java/com/fitslot/repository/RescheduleLogRepository.java`
- Modify: `BookingService.java` (`rescheduleBooking`, `getBookingDetail`, hằng số max 2 lần/+7 ngày, hàm phần trăm phí và làm tròn), `BookingController.java` (`POST /{id}/reschedule`, `GET /{id}`)
- Modify: `frontend/src/api/bookingsApi.js`, `frontend/src/App.jsx` (form đổi lịch từng dòng, xem lịch sử)
- Test: `fitslot-booking/backend/src/test/java/com/fitslot/service/BookingServiceRescheduleTest.java`

**Interfaces:**
- Consumes: `findBooking` từ Task 1; `parseStrictDate`, `parseStartTime`, `timesOverlap` sẵn có trong `BookingService`.
- Produces: `Map<String,Object> rescheduleBooking(Long, String newDate, String newStartTime)` gồm `booking`, `fee`, `history`; `Map<String,Object> getBookingDetail(Long)` gồm `booking`, `history`.

- [ ] Bước 1: Viết test đỏ — phí 10/20/30% theo giờ mới kể cả biên 12:00 và 17:00; làm tròn 18.500 → 19.000; chặn trùng HLV nhưng cho phép nối tiếp đúng giờ kết thúc; buổi `CANCELLED` không chặn; quá 2 lần → 409; sai trạng thái/hôm nay → 409; không tồn tại → 404; ngày/giờ mới sai và giống hệt cũ → 400; thành công thì tăng count, cộng `rescheduleFee`, lưu log.
- [ ] Bước 2: Tạo entity/repository log, DTO; viết logic đổi lịch theo thứ tự kiểm tra trong đặc tả mục 4 (chặn trùng chỉ với buổi giữ giờ, trừ chính buổi đang đổi).
- [ ] Bước 3: Thêm API + giao diện đổi lịch/xem lịch sử. Chạy test xanh, build frontend xanh.
- [ ] Bước 4: Commit `feat: add paid reschedule with history log`.

### Task 3: Mục 4.3 (hủy buổi, vắng mặt Phương án A, báo cáo tháng)

**Files:**
- Create: `fitslot-booking/backend/src/main/java/com/fitslot/dto/CancelBookingRequest.java`
- Create: `fitslot-booking/backend/src/main/java/com/fitslot/controller/ReportController.java`
- Modify: `BookingService.java` (`cancelBooking`, `monthlyReport`), `BookingRepository.java` (query theo khoảng ngày), `BookingController.java` (`POST /{id}/cancel`)
- Modify: `frontend/src/api/bookingsApi.js`, `frontend/src/App.jsx` (chọn người hủy + nút Hủy từng dòng, khu báo cáo tháng)
- Test: `fitslot-booking/backend/src/test/java/com/fitslot/service/BookingServiceCancelReportTest.java`

**Interfaces:**
- Consumes: `findBooking` từ Task 1; hàm làm tròn từ Task 2.
- Produces: `Booking cancelBooking(Long, String cancelledBy)`; `List<Map<String,Object>> monthlyReport(String month)`; `GET /api/reports/monthly?month=` → `{month, categories}`.

- [ ] Bước 1: Viết test đỏ — MEMBER hủy báo trước 1–2 ngày phạt 30%, đúng ngày 50%, ≥3 ngày 0%; vắng mặt (ngày đã qua) phạt 50% theo Phương án A; GYM hủy hoàn giá + phí đổi lịch; `cancelledBy` sai/thiếu → 400, sai trạng thái → 409, không tồn tại → 404; báo cáo đủ 3 loại điền 0, đúng số buổi và doanh thu, `month` sai/thiếu → 400.
- [ ] Bước 2: Viết logic hủy (một công thức bậc phí MEMBER: ≥3 ngày 0%, 1–2 ngày 30%, ≤0 ngày 50%) và báo cáo nhóm theo loại lớp.
- [ ] Bước 3: Thêm API + giao diện hủy/báo cáo. Chạy test xanh, build frontend xanh.
- [ ] Bước 4: Commit `feat: add cancellation fees, no-show rule and monthly report`.

### Task 4: Chạy thật lấy bằng chứng, điền submission.md

**Files:**
- Modify: `submission.md` (đầu phiếu, mục 1–6)

- [ ] Bước 1: Nạp lại `init.sql` cho từng mục bằng chứng (tắt backend trước khi nạp), chạy backend bằng `gradlew`, gọi các ca thành công và ca lỗi của 4.1/4.2/4.3 bằng `curl.exe`, ghi kết quả thật; đối chiếu doanh thu báo cáo bằng truy vấn SQL.
- [ ] Bước 2: Điền bảng phản biện 3 lỗi của `sample-agent.diff` (mỗi lỗi: đoạn mã, hậu quả kèm ví dụ dữ liệu mẫu, cách sửa).
- [ ] Bước 3: Chạy `npm run build`, `git log --oneline`, `git diff --stat <commit đầu> HEAD`, `git status`; điền đầu phiếu (Hoàng Văn Chung, CNTT1, Windows, Java 21.0.13, Node v24.18.0, link repo sau khi tạo).
- [ ] Bước 4: Commit `docs: fill submission evidence and review`.

### Task 5: Tạo repo GitHub và đẩy bài

- [ ] Bước 1: Dùng `git-push-time github create` tạo repo `HN-D24DTCN085-CNTT1_AIDD_Hackathon03` (người dùng duyệt đăng nhập GitHub qua trình duyệt ở bước này).
- [ ] Bước 2: Đẩy toàn bộ commit bằng `git-push-time`; điền link repo vào `submission.md`, commit bổ sung và đẩy lại nếu link chưa có trong bản đã đẩy.
- [ ] Bước 3: Kiểm tra `git status` sạch, repo không chứa `.env`/`build`/`node_modules`.
