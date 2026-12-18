# PHIẾU NỘP BÀI – HACKATHON 01

- **Mã đề:** 03
- **Họ và tên:** Hoàng Văn Chung
- **Lớp:** CNTT1
- **Link repository GitHub:** https://github.com/chunghoang123/Hoang-Van-Chung_CNTT1_03
- **Hệ điều hành:** Windows
- **Phiên bản Java, Node.js:** Java 21.0.13, Node v24.18.0

---

## 1. Tài liệu chuẩn bị trước khi giao việc cho agent (mục 4.5)

Ghi đường dẫn các tệp quy ước dự án, đặc tả và kế hoạch trong repository (giảng viên chấm trực tiếp trên các tệp này). Ghi rõ tệp và mục chứa quyết định của bạn về trường hợp học viên vắng mặt (mục 4.3):

```text
AGENTS.md
docs/specification.md (quyết định vắng mặt Phương án A nằm ở mục 5.2)
docs/implementation-plan.md
```

---

## 2. Bằng chứng chạy thật – mục 4.1 (Thứ tự danh sách, lọc theo loại lớp, check-in)

Ghi đầu vào và kết quả chạy thật: ca thành công và ca lỗi (VD: thứ tự danh sách sau khi sửa, lọc loại lớp, loại sai, check-in đúng ngày, check-in khác ngày, check-in buổi không tồn tại). Mỗi lượt bằng chứng đều nạp lại `database/init.sql` trước (sau khi dừng backend), mở lại backend và kiểm tra `GET /api/health` thấy `"today":"2026-12-22"` rồi mới chạy các ca dưới đây. Nội dung dưới đây là nguyên văn file `evidence-41.txt`:

```text
Quy trinh: dung backend dang chay (neu co) -> nap database/init.sql bang mysql.exe -u root -p (mat khau doc tu fitslot-booking/.env, khong ghi mat khau vao file nay) -> mo lai backend (gradlew.bat bootRun) -> kiem tra health.
$ curl.exe -s -i http://localhost:8080/api/health
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:17:45 GMT

{"today":"2026-12-22","ok":true}

=== (1) GET /api/bookings khong loc ===
$ curl.exe -s -i http://localhost:8080/api/bookings
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:17:45 GMT

{"bookings":[{"id":18,"trainer":{"id":2,"name":"Le Minh Chau","category":"YOGA","sessionPrice":150000,"sessionMinutes":90},"memberName":"Ha Thi Lan","sessionDate":"2026-11-12","startTime":"08:00","price":150000,"status":"CHECKED_IN","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"09:30"},{"id":17,"trainer":{"id":5,"name":"Hoang Gia Bao","category":"FITNESS","sessionPrice":300000,"sessionMinutes":60},"memberName":"Kieu Anh Tuan","sessionDate":"2026-11-20","startTime":"18:00","price":300000,"status":"CANCELLED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":150000,"refundAmount":150000,"cancelledBy":"MEMBER","cancelledDate":"2026-11-20","endTime":"19:00"},{"id":16,"trainer":{"id":4,"name":"Vo Thanh Tung","category":"BOXING","sessionPrice":220000,"sessionMinutes":90},"memberName":"Duong Thu Trang","sessionDate":"2026-11-28","startTime":"09:00","price":220000,"status":"CHECKED_IN","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"10:30"},{"id":22,"trainer":{"id":5,"name":"Hoang Gia Bao","category":"FITNESS","sessionPrice":300000,"sessionMinutes":60},"memberName":"Kha Minh Duc","sessionDate":"2026-12-05","startTime":"19:30","price":300000,"status":"CHECKED_IN","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"20:30"},{"id":20,"trainer":{"id":6,"name":"Dang Mai Linh","category":"FITNESS","sessionPrice":175000,"sessionMinutes":60},"memberName":"To Gia Bao","sessionDate":"2026-12-10","startTime":"06:30","price":175000,"status":"CANCELLED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":175000,"cancelledBy":"GYM","cancelledDate":"2026-12-09","endTime":"07:30"},{"id":13,"trainer":{"id":1,"name":"Nguyen Thu Ha","category":"YOGA","sessionPrice":185000,"sessionMinutes":60},"memberName":"Mai Phuong Thao","sessionDate":"2026-12-15","startTime":"07:00","price":185000,"status":"CHECKED_IN","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"08:00"},{"id":15,"trainer":{"id":6,"name":"Dang Mai Linh","category":"FITNESS","sessionPrice":175000,"sessionMinutes":60},"memberName":"Phan Ngoc Han","sessionDate":"2026-12-18","startTime":"12:00","price":175000,"status":"CHECKED_IN","rescheduleCount":1,"rescheduleFee":35000,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"13:00"},{"id":14,"trainer":{"id":3,"name":"Pham Quoc Dung","category":"BOXING","sessionPrice":250000,"sessionMinutes":60},"memberName":"Cao Minh Tri","sessionDate":"2026-12-19","startTime":"19:00","price":250000,"status":"BOOKED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"20:00"},{"id":11,"trainer":{"id":5,"name":"Hoang Gia Bao","category":"FITNESS","sessionPrice":300000,"sessionMinutes":60},"memberName":"Ly Hoang Yen","sessionDate":"2026-12-21","startTime":"17:00","price":300000,"status":"CHECKED_IN","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"18:00"},{"id":1,"trainer":{"id":1,"name":"Nguyen Thu Ha","category":"YOGA","sessionPrice":185000,"sessionMinutes":60},"memberName":"Nguyen Minh Anh","sessionDate":"2026-12-22","startTime":"07:00","price":185000,"status":"BOOKED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"08:00"},{"id":3,"trainer":{"id":5,"name":"Hoang Gia Bao","category":"FITNESS","sessionPrice":300000,"sessionMinutes":60},"memberName":"Le Thu Hang","sessionDate":"2026-12-22","startTime":"18:00","price":300000,"status":"BOOKED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"19:00"},{"id":12,"trainer":{"id":2,"name":"Le Minh Chau","category":"YOGA","sessionPrice":150000,"sessionMinutes":90},"memberName":"Trinh Van Long","sessionDate":"2026-12-23","startTime":"06:00","price":150000,"status":"CANCELLED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":45000,"refundAmount":105000,"cancelledBy":"MEMBER","cancelledDate":"2026-12-21","endTime":"07:30"},{"id":4,"trainer":{"id":4,"name":"Vo Thanh Tung","category":"BOXING","sessionPrice":220000,"sessionMinutes":90},"memberName":"Pham Gia Huy","sessionDate":"2026-12-23","startTime":"09:00","price":220000,"status":"BOOKED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"10:30"},{"id":10,"trainer":{"id":3,"name":"Pham Quoc Dung","category":"BOXING","sessionPrice":250000,"sessionMinutes":60},"memberName":"Ngo Bao Chau","sessionDate":"2026-12-24","startTime":"06:30","price":250000,"status":"BOOKED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"07:30"},{"id":2,"trainer":{"id":3,"name":"Pham Quoc Dung","category":"BOXING","sessionPrice":250000,"sessionMinutes":60},"memberName":"Tran Quoc Bao","sessionDate":"2026-12-24","startTime":"18:00","price":250000,"status":"BOOKED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"19:00"},{"id":8,"trainer":{"id":1,"name":"Nguyen Thu Ha","category":"YOGA","sessionPrice":185000,"sessionMinutes":60},"memberName":"Bui Thanh Mai","sessionDate":"2026-12-25","startTime":"19:00","price":185000,"status":"BOOKED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"20:00"},{"id":5,"trainer":{"id":4,"name":"Vo Thanh Tung","category":"BOXING","sessionPrice":220000,"sessionMinutes":90},"memberName":"Do Hai Nam","sessionDate":"2026-12-26","startTime":"17:00","price":220000,"status":"BOOKED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"18:30"},{"id":6,"trainer":{"id":6,"name":"Dang Mai Linh","category":"FITNESS","sessionPrice":175000,"sessionMinutes":60},"memberName":"Vo Lan Chi","sessionDate":"2026-12-26","startTime":"18:00","price":175000,"status":"CANCELLED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":175000,"cancelledBy":"MEMBER","cancelledDate":"2026-12-20","endTime":"19:00"},{"id":9,"trainer":{"id":2,"name":"Le Minh Chau","category":"YOGA","sessionPrice":150000,"sessionMinutes":90},"memberName":"Dang Quang Vinh","sessionDate":"2026-12-27","startTime":"08:00","price":150000,"status":"BOOKED","rescheduleCount":2,"rescheduleFee":45000,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"09:30"},{"id":7,"trainer":{"id":6,"name":"Dang Mai Linh","category":"FITNESS","sessionPrice":175000,"sessionMinutes":60},"memberName":"Hoang Duc Anh","sessionDate":"2026-12-28","startTime":"07:00","price":175000,"status":"BOOKED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"08:00"},{"id":19,"trainer":{"id":3,"name":"Pham Quoc Dung","category":"BOXING","sessionPrice":250000,"sessionMinutes":60},"memberName":"Lam Quoc Viet","sessionDate":"2026-12-29","startTime":"20:00","price":250000,"status":"BOOKED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"21:00"},{"id":21,"trainer":{"id":1,"name":"Nguyen Thu Ha","category":"YOGA","sessionPrice":185000,"sessionMinutes":60},"memberName":"Chu Thanh Tam","sessionDate":"2026-12-30","startTime":"12:00","price":185000,"status":"BOOKED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"13:00"}]}

=== (2) GET category=YOGA&status=BOOKED ===
$ curl.exe -s -i http://localhost:8080/api/bookings?category=YOGA&status=BOOKED
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:17:45 GMT

{"bookings":[{"id":1,"trainer":{"id":1,"name":"Nguyen Thu Ha","category":"YOGA","sessionPrice":185000,"sessionMinutes":60},"memberName":"Nguyen Minh Anh","sessionDate":"2026-12-22","startTime":"07:00","price":185000,"status":"BOOKED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"08:00"},{"id":8,"trainer":{"id":1,"name":"Nguyen Thu Ha","category":"YOGA","sessionPrice":185000,"sessionMinutes":60},"memberName":"Bui Thanh Mai","sessionDate":"2026-12-25","startTime":"19:00","price":185000,"status":"BOOKED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"20:00"},{"id":9,"trainer":{"id":2,"name":"Le Minh Chau","category":"YOGA","sessionPrice":150000,"sessionMinutes":90},"memberName":"Dang Quang Vinh","sessionDate":"2026-12-27","startTime":"08:00","price":150000,"status":"BOOKED","rescheduleCount":2,"rescheduleFee":45000,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"09:30"},{"id":21,"trainer":{"id":1,"name":"Nguyen Thu Ha","category":"YOGA","sessionPrice":185000,"sessionMinutes":60},"memberName":"Chu Thanh Tam","sessionDate":"2026-12-30","startTime":"12:00","price":185000,"status":"BOOKED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"13:00"}]}

=== (3) GET category=XXX -> 400 ===
$ curl.exe -s -i http://localhost:8080/api/bookings?category=XXX
HTTP/1.1 400 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:17:45 GMT
Connection: close

{"error":"Invalid category filter"}

=== (4) POST /api/bookings/1/check-in (BOOKED dung ngay 2026-12-22) -> 200 CHECKED_IN ===
$ curl.exe -s -i -X POST http://localhost:8080/api/bookings/1/check-in
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:17:45 GMT

{"booking":{"id":1,"trainer":{"id":1,"name":"Nguyen Thu Ha","category":"YOGA","sessionPrice":185000,"sessionMinutes":60},"memberName":"Nguyen Minh Anh","sessionDate":"2026-12-22","startTime":"07:00","price":185000,"status":"CHECKED_IN","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"08:00"}}

=== (5) POST /api/bookings/1/check-in lan nua -> 409 ===
$ curl.exe -s -i -X POST http://localhost:8080/api/bookings/1/check-in
HTTP/1.1 409 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:17:45 GMT

{"error":"Only BOOKED sessions can be checked in"}

=== (6) POST /api/bookings/8/check-in (ngay 2026-12-25) -> 409 ===
$ curl.exe -s -i -X POST http://localhost:8080/api/bookings/8/check-in
HTTP/1.1 409 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:17:45 GMT

{"error":"Check-in is only allowed on the session date"}

=== (7) POST /api/bookings/9999/check-in -> 404 ===
$ curl.exe -s -i -X POST http://localhost:8080/api/bookings/9999/check-in
HTTP/1.1 404 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:17:45 GMT

{"error":"Booking not found"}
```

---

## 3. Bằng chứng chạy thật – mục 4.2 (Đổi lịch và lịch sử)

Ghi các ca: đổi sang từng khung giờ (có ca làm tròn phí), trùng giờ HLV, buổi nối tiếp đúng giờ kết thúc, đổi lần 3, ngày hoặc giờ mới sai, buổi hôm nay, xem lịch sử. Nội dung dưới đây là nguyên văn file `evidence-42.txt` (nạp lại dữ liệu sạch trước lượt này):

```text
Quy trinh: dung backend dang chay (neu co) -> nap database/init.sql bang mysql.exe -u root -p (mat khau doc tu fitslot-booking/.env, khong ghi mat khau vao file nay) -> mo lai backend (gradlew.bat bootRun) -> kiem tra health.
$ curl.exe -s -i http://localhost:8080/api/health
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:13 GMT

{"ok":true,"today":"2026-12-22"}

=== (1) POST /api/bookings/8/reschedule 2026-12-26 07:00 -> fee=19000 (lam tron 18500) ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"newDate":"2026-12-26","newStartTime":"07:00"}' http://localhost:8080/api/bookings/8/reschedule
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:14 GMT

{"booking":{"id":8,"trainer":{"id":1,"name":"Nguyen Thu Ha","category":"YOGA","sessionPrice":185000,"sessionMinutes":60},"memberName":"Bui Thanh Mai","sessionDate":"2026-12-26","startTime":"07:00","price":185000,"status":"BOOKED","rescheduleCount":1,"rescheduleFee":19000,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"08:00"},"fee":19000,"history":[{"id":1,"bookingId":8,"oldDate":"2026-12-25","oldStartTime":"19:00","newDate":"2026-12-26","newStartTime":"07:00","fee":19000,"createdAt":"2026-12-22"}]}

=== (2a) POST /api/bookings/5/reschedule 2026-12-23 10:00 -> 409 trung gio voi #4 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"newDate":"2026-12-23","newStartTime":"10:00"}' http://localhost:8080/api/bookings/5/reschedule
HTTP/1.1 409 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:14 GMT

{"error":"The trainer already has a session at this time"}

=== (2b) POST /api/bookings/5/reschedule 2026-12-23 10:30 -> thanh cong fee=22000 (noi tiep dung gio ket thuc) ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"newDate":"2026-12-23","newStartTime":"10:30"}' http://localhost:8080/api/bookings/5/reschedule
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:14 GMT

{"booking":{"id":5,"trainer":{"id":4,"name":"Vo Thanh Tung","category":"BOXING","sessionPrice":220000,"sessionMinutes":90},"memberName":"Do Hai Nam","sessionDate":"2026-12-23","startTime":"10:30","price":220000,"status":"BOOKED","rescheduleCount":1,"rescheduleFee":22000,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"12:00"},"fee":22000,"history":[{"id":2,"bookingId":5,"oldDate":"2026-12-26","oldStartTime":"17:00","newDate":"2026-12-23","newStartTime":"10:30","fee":22000,"createdAt":"2026-12-22"}]}

=== (3a) POST /api/bookings/2/reschedule 2026-12-25 12:00 -> phi 20% (buoi #2, gia 250000) ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"newDate":"2026-12-25","newStartTime":"12:00"}' http://localhost:8080/api/bookings/2/reschedule
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:14 GMT

{"booking":{"id":2,"trainer":{"id":3,"name":"Pham Quoc Dung","category":"BOXING","sessionPrice":250000,"sessionMinutes":60},"memberName":"Tran Quoc Bao","sessionDate":"2026-12-25","startTime":"12:00","price":250000,"status":"BOOKED","rescheduleCount":1,"rescheduleFee":50000,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"13:00"},"fee":50000,"history":[{"id":3,"bookingId":2,"oldDate":"2026-12-24","oldStartTime":"18:00","newDate":"2026-12-25","newStartTime":"12:00","fee":50000,"createdAt":"2026-12-22"}]}

=== (3b) POST /api/bookings/19/reschedule 2026-12-30 17:00 -> phi 30% (buoi #19, gia 250000) ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"newDate":"2026-12-30","newStartTime":"17:00"}' http://localhost:8080/api/bookings/19/reschedule
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:14 GMT

{"booking":{"id":19,"trainer":{"id":3,"name":"Pham Quoc Dung","category":"BOXING","sessionPrice":250000,"sessionMinutes":60},"memberName":"Lam Quoc Viet","sessionDate":"2026-12-30","startTime":"17:00","price":250000,"status":"BOOKED","rescheduleCount":1,"rescheduleFee":75000,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"18:00"},"fee":75000,"history":[{"id":4,"bookingId":19,"oldDate":"2026-12-29","oldStartTime":"20:00","newDate":"2026-12-30","newStartTime":"17:00","fee":75000,"createdAt":"2026-12-22"}]}

=== (4) POST /api/bookings/9/reschedule (da doi 2 lan) -> 409 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"newDate":"2026-12-28","newStartTime":"09:00"}' http://localhost:8080/api/bookings/9/reschedule
HTTP/1.1 409 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:14 GMT

{"error":"A session can be rescheduled at most twice"}

=== (5) POST /api/bookings/3/reschedule (buoi dang la hom nay 2026-12-22) -> 409 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"newDate":"2026-12-23","newStartTime":"07:00"}' http://localhost:8080/api/bookings/3/reschedule
HTTP/1.1 409 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:14 GMT

{"error":"Sessions today or in the past cannot be rescheduled"}

=== (6a) POST /api/bookings/10/reschedule newDate qua ngay cu +7 ngay (2027-01-01) -> 400 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"newDate":"2027-01-01","newStartTime":"07:00"}' http://localhost:8080/api/bookings/10/reschedule
HTTP/1.1 400 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:14 GMT
Connection: close

{"error":"newDate must be within 7 days of the current session date"}

=== (6b) POST /api/bookings/10/reschedule newStartTime 07:15 -> 400 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"newDate":"2026-12-25","newStartTime":"07:15"}' http://localhost:8080/api/bookings/10/reschedule
HTTP/1.1 400 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:15 GMT
Connection: close

{"error":"newStartTime must start on the hour or half hour"}

=== (6c) POST /api/bookings/10/reschedule ngay gio moi giong het cu (2026-12-24 06:30) -> 400 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"newDate":"2026-12-24","newStartTime":"06:30"}' http://localhost:8080/api/bookings/10/reschedule
HTTP/1.1 400 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:15 GMT
Connection: close

{"error":"The new date and start time must differ from the current session"}

=== (7) POST /api/bookings/7/reschedule 2026-12-26 18:00 -> thanh cong du #6 cung gio da CANCELLED ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"newDate":"2026-12-26","newStartTime":"18:00"}' http://localhost:8080/api/bookings/7/reschedule
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:15 GMT

{"booking":{"id":7,"trainer":{"id":6,"name":"Dang Mai Linh","category":"FITNESS","sessionPrice":175000,"sessionMinutes":60},"memberName":"Hoang Duc Anh","sessionDate":"2026-12-26","startTime":"18:00","price":175000,"status":"BOOKED","rescheduleCount":1,"rescheduleFee":53000,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"19:00"},"fee":53000,"history":[{"id":5,"bookingId":7,"oldDate":"2026-12-28","oldStartTime":"07:00","newDate":"2026-12-26","newStartTime":"18:00","fee":53000,"createdAt":"2026-12-22"}]}

=== (8a) GET /api/bookings/8 xem history ===
$ curl.exe -s -i http://localhost:8080/api/bookings/8
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:15 GMT

{"booking":{"id":8,"trainer":{"id":1,"name":"Nguyen Thu Ha","category":"YOGA","sessionPrice":185000,"sessionMinutes":60},"memberName":"Bui Thanh Mai","sessionDate":"2026-12-26","startTime":"07:00","price":185000,"status":"BOOKED","rescheduleCount":1,"rescheduleFee":19000,"cancelFee":0,"refundAmount":0,"cancelledBy":null,"cancelledDate":null,"endTime":"08:00"},"history":[{"id":1,"bookingId":8,"oldDate":"2026-12-25","oldStartTime":"19:00","newDate":"2026-12-26","newStartTime":"07:00","fee":19000,"createdAt":"2026-12-22"}]}

=== (8b) SQL reschedule_logs booking_id=8 ===
$ & 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe' -u root -p fitslot_db -e "SELECT old_date, old_start_time, new_date, new_start_time, fee, created_at FROM reschedule_logs WHERE booking_id=8 ORDER BY id;"
old_date	old_start_time	new_date	new_start_time	fee	created_at
2026-12-25	19:00:00.000000	2026-12-26	07:00:00.000000	19000	2026-12-22
```

---

## 4. Bằng chứng chạy thật – mục 4.3 (Huỷ buổi và báo cáo)

Ghi các ca: MEMBER huỷ báo trước 1–2 ngày, huỷ đúng ngày tập, báo trước từ 3 ngày, GYM huỷ buổi đã đổi lịch, bên huỷ sai, huỷ buổi đã check-in, học viên vắng mặt (theo quyết định của bạn), báo cáo một tháng, báo cáo sai tham số. Nội dung dưới đây là nguyên văn file `evidence-43.txt` (nạp lại dữ liệu sạch trước lượt này):

```text
Quy trinh: dung backend dang chay (neu co) -> nap database/init.sql bang mysql.exe -u root -p (mat khau doc tu fitslot-booking/.env, khong ghi mat khau vao file nay) -> mo lai backend (gradlew.bat bootRun) -> kiem tra health.
$ curl.exe -s -i http://localhost:8080/api/health
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:28 GMT

{"today":"2026-12-22","ok":true}

=== (1) POST /api/bookings/4/cancel MEMBER (bao truoc 1 ngay) -> cancelFee 66000 refund 154000 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"cancelledBy":"MEMBER"}' http://localhost:8080/api/bookings/4/cancel
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:28 GMT

{"booking":{"id":4,"trainer":{"id":4,"name":"Vo Thanh Tung","category":"BOXING","sessionPrice":220000,"sessionMinutes":90},"memberName":"Pham Gia Huy","sessionDate":"2026-12-23","startTime":"09:00","price":220000,"status":"CANCELLED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":66000,"refundAmount":154000,"cancelledBy":"MEMBER","cancelledDate":"2026-12-22","endTime":"10:30"}}

=== (2) POST /api/bookings/8/cancel MEMBER (bao truoc 3 ngay) -> cancelFee 0 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"cancelledBy":"MEMBER"}' http://localhost:8080/api/bookings/8/cancel
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:28 GMT

{"booking":{"id":8,"trainer":{"id":1,"name":"Nguyen Thu Ha","category":"YOGA","sessionPrice":185000,"sessionMinutes":60},"memberName":"Bui Thanh Mai","sessionDate":"2026-12-25","startTime":"19:00","price":185000,"status":"CANCELLED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":0,"refundAmount":185000,"cancelledBy":"MEMBER","cancelledDate":"2026-12-22","endTime":"20:00"}}

=== (3) POST /api/bookings/1/cancel MEMBER (dung ngay tap) -> cancelFee 50% gia ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"cancelledBy":"MEMBER"}' http://localhost:8080/api/bookings/1/cancel
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:28 GMT

{"booking":{"id":1,"trainer":{"id":1,"name":"Nguyen Thu Ha","category":"YOGA","sessionPrice":185000,"sessionMinutes":60},"memberName":"Nguyen Minh Anh","sessionDate":"2026-12-22","startTime":"07:00","price":185000,"status":"CANCELLED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":93000,"refundAmount":92000,"cancelledBy":"MEMBER","cancelledDate":"2026-12-22","endTime":"08:00"}}

=== (4) POST /api/bookings/9/cancel GYM -> cancelFee 0 refund 195000 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"cancelledBy":"GYM"}' http://localhost:8080/api/bookings/9/cancel
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:28 GMT

{"booking":{"id":9,"trainer":{"id":2,"name":"Le Minh Chau","category":"YOGA","sessionPrice":150000,"sessionMinutes":90},"memberName":"Dang Quang Vinh","sessionDate":"2026-12-27","startTime":"08:00","price":150000,"status":"CANCELLED","rescheduleCount":2,"rescheduleFee":45000,"cancelFee":0,"refundAmount":195000,"cancelledBy":"GYM","cancelledDate":"2026-12-22","endTime":"09:30"}}

=== (5a) POST /api/bookings/2/cancel cancelledBy sai gia tri -> 400 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"cancelledBy":"XXX"}' http://localhost:8080/api/bookings/2/cancel
HTTP/1.1 400 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:28 GMT
Connection: close

{"error":"cancelledBy must be MEMBER or GYM"}

=== (5b) POST /api/bookings/2/cancel thieu truong cancelledBy -> 400 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d {} http://localhost:8080/api/bookings/2/cancel
HTTP/1.1 400 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:28 GMT
Connection: close

{"error":"cancelledBy is required"}

=== (6a) POST /api/bookings/11/cancel (dang CHECKED_IN) -> 409 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"cancelledBy":"MEMBER"}' http://localhost:8080/api/bookings/11/cancel
HTTP/1.1 409 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:28 GMT

{"error":"Only BOOKED sessions can be cancelled"}

=== (6b) POST /api/bookings/9999/cancel -> 404 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"cancelledBy":"MEMBER"}' http://localhost:8080/api/bookings/9999/cancel
HTTP/1.1 404 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:28 GMT

{"error":"Booking not found"}

=== (7a) POST /api/bookings/4/check-in sau khi da huy o ca (1) -> 409 ===
$ curl.exe -s -i -X POST http://localhost:8080/api/bookings/4/check-in
HTTP/1.1 409 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:28 GMT

{"error":"Only BOOKED sessions can be checked in"}

=== (7b) POST /api/bookings/4/reschedule sau khi da huy -> 409 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"newDate":"2026-12-24","newStartTime":"09:00"}' http://localhost:8080/api/bookings/4/reschedule
HTTP/1.1 409 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:28 GMT

{"error":"Only BOOKED sessions can be rescheduled"}

=== (8) POST /api/bookings/14/cancel MEMBER (vang mat, ngay da qua) -> CANCELLED cancelFee 125000 refund 125000 cancelledDate 2026-12-22 ===
$ curl.exe -s -i -X POST -H "Content-Type: application/json" -d '{"cancelledBy":"MEMBER"}' http://localhost:8080/api/bookings/14/cancel
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:28 GMT

{"booking":{"id":14,"trainer":{"id":3,"name":"Pham Quoc Dung","category":"BOXING","sessionPrice":250000,"sessionMinutes":60},"memberName":"Cao Minh Tri","sessionDate":"2026-12-19","startTime":"19:00","price":250000,"status":"CANCELLED","rescheduleCount":0,"rescheduleFee":0,"cancelFee":125000,"refundAmount":125000,"cancelledBy":"MEMBER","cancelledDate":"2026-12-22","endTime":"20:00"}}

=== (9a) GET /api/reports/monthly?month=2026-11 ===
$ curl.exe -s -i http://localhost:8080/api/reports/monthly?month=2026-11
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:29 GMT

{"month":"2026-11","categories":[{"category":"YOGA","checkedInCount":1,"cancelledCount":0,"revenue":150000},{"category":"BOXING","checkedInCount":1,"cancelledCount":0,"revenue":220000},{"category":"FITNESS","checkedInCount":0,"cancelledCount":1,"revenue":150000}]}

=== (9b) GET /api/reports/monthly?month=2026-12 (sau toan bo cac ca tren) ===
$ curl.exe -s -i http://localhost:8080/api/reports/monthly?month=2026-12
HTTP/1.1 200 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:29 GMT

{"month":"2026-12","categories":[{"category":"YOGA","checkedInCount":1,"cancelledCount":4,"revenue":323000},{"category":"BOXING","checkedInCount":0,"cancelledCount":2,"revenue":191000},{"category":"FITNESS","checkedInCount":3,"cancelledCount":2,"revenue":810000}]}

=== (9c) GET /api/reports/monthly?month=2026-13 -> 400 ===
$ curl.exe -s -i http://localhost:8080/api/reports/monthly?month=2026-13
HTTP/1.1 400 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:29 GMT
Connection: close

{"error":"month is not a valid calendar month"}

=== (9d) GET /api/reports/monthly (thieu month) -> 400 ===
$ curl.exe -s -i http://localhost:8080/api/reports/monthly
HTTP/1.1 400 
Vary: Origin
Vary: Access-Control-Request-Method
Vary: Access-Control-Request-Headers
Content-Type: application/json
Transfer-Encoding: chunked
Date: Fri, 18 Dec 2026 01:22:29 GMT
Connection: close

{"error":"month must be in YYYY-MM format"}

=== (10) SQL doc lap nhom theo loai lop thang 2026-12 ===
$ & 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe' -u root -p fitslot_db -e "SELECT t.category AS category, SUM(CASE WHEN b.status='CHECKED_IN' THEN 1 ELSE 0 END) AS checked_in_count, SUM(CASE WHEN b.status='CANCELLED' THEN 1 ELSE 0 END) AS cancelled_count, SUM(b.price + b.reschedule_fee - b.refund_amount) AS revenue FROM bookings b JOIN trainers t ON t.id = b.trainer_id WHERE b.session_date >= '2026-12-01' AND b.session_date < '2027-01-01' AND b.status IN ('CHECKED_IN','CANCELLED') GROUP BY t.category ORDER BY t.category;"
category	checked_in_count	cancelled_count	revenue
BOXING	0	2	191000
FITNESS	3	2	810000
YOGA	1	4	323000
```

---

## 5. Phản biện mã agent – mục 4.4 (`sample-agent.diff`)

| STT | Đoạn mã lỗi | Hậu quả khi chạy thật (ví dụ bằng dữ liệu mẫu) | Cách sửa đúng |
|---|---|---|---|
| 1 | `sample-agent.diff:325`: `int fee = Math.round(booking.getPrice() * percent / 100 / 1000) * 1000;` — phép chia số nguyên `/1000` cắt cụt trước khi `Math.round`, nên phần lẻ 500 bị mất trước khi làm tròn. Căn cứ: `docs/specification.md:11` và `docs/specification.md:38` (18.500 → 19.000), `AGENTS.md:20`. | Đổi buổi #8 (giá 185.000, `init.sql:50`) sang giờ trước 12:00 (phí 10%): phí đúng là 10% × 185.000 = 18.500 → làm tròn nghìn thành **19.000**. Code lỗi tính `185000*10/100/1000 = 18` (chia nguyên) × 1000 = **18.000**, thu thiếu 1.000 và `rescheduleFee`/log cũng sai theo. | Tính tròn nghìn bằng cách cộng một nửa ngưỡng trước khi chia nguyên, hoặc chia thực rồi mới làm tròn, qua một hàm chung duy nhất: `int raw = booking.getPrice() * percent / 100; int fee = ((raw + 500) / 1000) * 1000;` (hoặc `Math.round(raw / 1000.0f) * 1000`). Khi đó 18.500 → 19.000. |
| 2 | `sample-agent.diff:317-319`: `boolean trainerBusy = bookingRepository.findByTrainerIdAndSessionDate(trainer.getId(), newDate).stream()`<br>`    .filter(other -> !other.getId().equals(booking.getId()))`<br>`    .anyMatch(other -> timesOverlap(newStartTime, newEndTime, other.getStartTime(), other.getEndTime()));`<br>Kèm truy vấn không lọc trạng thái ở `sample-agent.diff:148`: `List<Booking> findByTrainerIdAndSessionDate(Long trainerId, LocalDate sessionDate);` Căn cứ: `docs/specification.md:10` và `AGENTS.md:19` — chỉ `BOOKED`/`CHECKED_IN` giữ giờ HLV, `CANCELLED` không chặn đổi lịch. | Buổi #6 (HLV 6, ngày 2026-12-26 18:00, giá 175.000) đã `CANCELLED` (`init.sql:48`). Đổi buổi #7 (cùng HLV 6, `init.sql:49`) sang 2026-12-26 18:00 phải **thành công** vì #6 không còn giữ giờ. Code lỗi vẫn đếm #6 là bận nên trả **409** "trainer already has a session", chặn oan việc đổi lịch hợp lệ. | Chỉ xét các buổi đang giữ giờ, loại trừ chính buổi đang đổi: dùng `findByTrainerIdAndSessionDateAndStatusIn(trainer.getId(), newDate, ACTIVE_STATUSES)` với `ACTIVE_STATUSES = List.of(BOOKED, CHECKED_IN)` (đúng mẫu `trainerIsBusy` ở `sample-agent.diff:271-273`), hoặc lọc thêm `other.getStatus() == BOOKED \|\| other.getStatus() == CHECKED_IN` trước `anyMatch` trùng giờ nửa mở. |
| 3 | `sample-agent.diff:280-283`: `Booking booking = bookingRepository.findById(bookingId).orElse(null);`<br>`    if (booking == null \|\| booking.getStatus() != BookingStatus.BOOKED) {`<br>`      throw new ApiException(HttpStatus.CONFLICT, "Only BOOKED sessions can be checked in");`<br>`    }`<br>Gộp "không tồn tại" với "sai trạng thái" cùng trả 409. Căn cứ: `docs/specification.md:32` (không tồn tại → 404; trạng thái khác/khác ngày → 409) và `AGENTS.md:16` (400 sai dữ liệu, 404 không tìm thấy, 409 vi phạm quy tắc). | Gọi `POST /api/bookings/9999/check-in` (id không có trong `init.sql:42-64`): đúng đặc tả phải trả **404** `{"error":"Booking not found"}`. Code lỗi trả **409** "Only BOOKED sessions can be checked in", sai mã lỗi và gây khó phân biệt với ca check-in sai trạng thái thật (ví dụ check-in lại #1 đã `CHECKED_IN`). | Tách hai trường hợp: lấy buổi bằng helper `findBooking` sẵn có trong diff (`sample-agent.diff:260-263`, ném `404` khi không thấy), rồi mới kiểm tra trạng thái: `Booking booking = findBooking(bookingId); if (booking.getStatus() != BookingStatus.BOOKED) { throw new ApiException(HttpStatus.CONFLICT, ...); }` |

---

## 6. Git, phạm vi sửa và build (mục 4.5)

Dán kết quả `git log --oneline`, `git diff --stat <commit đầu> HEAD`, `git status` và `npm run build` (trong `frontend/`). Ghi 1–2 câu nhận xét: có tệp nào bị sửa ngoài phạm vi không.

```text
$ git log --oneline
6f4b339 feat: redesign frontend UI with modals, pagination, search and Vietnamese errors
b56978c chore: upgrade backend Java toolchain to 21
8ece040 feat: add monthly revenue report
90aa6fd feat: add cancellation fees, no-show rule and monthly report
50945b2 feat: add reschedule and booking detail endpoints
2fc1471 feat: add paid reschedule with history log
249db15 feat: add reschedule log model
645ed2e docs: split work into assignable task prompts
e5d530f docs: add project conventions, specification and implementation plan
15c22e9 chore: initial starter-kit snapshot
$ git diff --stat 15c22e9d58879c10682275949551c74022e9a874 HEAD
 AGENTS.md                                          |   53 +
 docs/implementation-plan.md                        |  100 ++
 docs/specification.md                              |   67 +
 docs/task-prompts.md                               |  228 +++
 fitslot-booking/backend/build.gradle               |    2 +-
 .../com/fitslot/controller/BookingController.java  |   35 +-
 .../com/fitslot/controller/ReportController.java   |   27 +
 .../java/com/fitslot/dto/CancelBookingRequest.java |    8 +
 .../com/fitslot/dto/RescheduleBookingRequest.java  |   12 +
 .../main/java/com/fitslot/model/RescheduleLog.java |   61 +
 .../com/fitslot/repository/BookingRepository.java  |    4 +-
 .../repository/RescheduleLogRepository.java        |    9 +
 .../java/com/fitslot/service/BookingService.java   |  228 ++-
 .../service/BookingServiceCancelReportTest.java    |  293 ++++
 .../service/BookingServiceListCheckInTest.java     |  112 ++
 .../service/BookingServiceRescheduleTest.java      |  385 +++++
 fitslot-booking/frontend/index.html                |    2 +-
 fitslot-booking/frontend/src/App.jsx               | 1488 ++++++++++++++++++--
 fitslot-booking/frontend/src/api/bookingsApi.js    |   37 +-
 fitslot-booking/frontend/src/styles.css            | 1318 ++++++++++++++++-
 20 files changed, 4342 insertions(+), 127 deletions(-)
$ git status --short
 M submission.md (sẽ được commit ngay sau bước cập nhật phiếu nộp bài này, working tree sạch khi đẩy bài)
$ npm run build (trong fitslot-booking/frontend)
=== npm run build (trong fitslot-booking/frontend) ===

> fitslot-frontend@1.0.0 build
> vite build

vite v5.4.21 building for production...
transforming...
✓ 32 modules transformed.
rendering chunks...
computing gzip size...
dist/index.html                   0.44 kB │ gzip:  0.33 kB
dist/assets/index-BukUVm1j.css   17.34 kB │ gzip:  4.14 kB
dist/assets/index-Cojzvrz2.js   175.01 kB │ gzip: 54.66 kB
✓ built in 449ms
EXIT_CODE=0
$ .\gradlew.bat cleanTest test (trong fitslot-booking/backend) -> BUILD SUCCESSFUL (chạy lại toàn bộ test, exit 0)
$ git ls-files | Select-String -Pattern '(^|/)\.env$|backend/build/|backend/\.gradle/|frontend/node_modules/'
(không có dòng nào khớp — .env, backend/build, backend/.gradle, frontend/node_modules không có trong git)
```

Nhận xét phạm vi sửa: toàn bộ thay đổi nằm đúng phạm vi đặc tả (backend mục 4.1–4.3 kèm 3 bộ unit test, nâng cấp Java toolchain 17 → 21 trong `build.gradle`, frontend `index.html`/`App.jsx`/`bookingsApi.js`/`styles.css`, bộ tài liệu `AGENTS.md`/`docs/` và `submission.md`), không sửa `sample-agent.diff` hay dữ liệu mẫu trong `database/init.sql`, và không đưa `.env`/`build`/`node_modules` vào git.
