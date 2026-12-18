# Bộ prompt chia việc – FitSlot Booking Exam 03

Cách dùng: mỗi người/agent nhận **khối ngữ cảnh chung** + **đúng 1 prompt** bên dưới.
Không có ai sửa hai prompt trong cùng một lượt nếu trùng tệp (xem bảng sở hữu tệp ở cuối).
Trạng thái tính đến lúc chia việc: docs + nền đã xong; backend 4.1 xong và test xanh; frontend 4.1 đã sửa trong working tree nhưng chưa build/commit.

---

## KHỐI NGỮ CẢNH CHUNG (dán đầu mọi prompt)

```text
Bạn làm tiếp dự án FitSlot Booking tại thư mục starter-kit hiện tại.
Đọc trước: AGENTS.md, docs/specification.md (đặc tả bắt buộc), docs/implementation-plan.md.
Backend: fitslot-booking/backend (Spring Boot 3.3.5, Java 21, Gradle wrapper, cổng 8080).
Frontend: fitslot-booking/frontend (React 18 + Vite 5, cổng 5173). MySQL 8, DB fitslot_db, thông tin trong fitslot-booking/.env (không đọc ra, không commit).
Ngày hệ thống TODAY=2026-12-22 lấy từ BookingService.getToday(), cấm dùng LocalDate.now().
Lỗi: 400 dữ liệu sai, 404 không tồn tại, 409 vi phạm quy tắc, thân {error} qua ApiException.
Tiền int VND, làm tròn đến nghìn (>=500 lên). Chỉ BOOKED/CHECKED_IN giữ giờ HLV.
Cấm hardcode id/ngày/giờ/số tiền dữ liệu mẫu. Không sửa sample-agent.diff, không sửa dữ liệu init.sql.
Chỉ sửa đúng các tệp được liệt kê trong prompt của bạn. Xong việc phải tự chạy kiểm chứng ghi trong prompt và báo lại kết quả thật (lệnh + output), không báo cáo thay bằng lời.
```

---

## P0 — Nền dự án — ĐÃ XONG, không giao lại

```text
Khởi tạo git tại starter-kit/, commit đầu bằng đúng starter-kit chưa sửa (kiểm tra .env không vào git), rồi viết AGENTS.md, docs/specification.md, docs/implementation-plan.md theo đề bài Exam 03, chuyển toolchain Java 17 -> 21 trong backend/build.gradle.
Kiểm chứng: git log có 2 commit đầu (chore: initial starter-kit snapshot; docs:...), git status sạch.
```
Ghi chú cho người chia việc: prompt này chỉ để tái lập bối cảnh nếu cần, không phân công lại.

## P1 — Backend: sửa thứ tự danh sách + lọc category — ĐÃ XONG ở máy chính

```text
Đọc đặc tả mục 3. Trong BookingRepository đổi derived query thành findAllByOrderBySessionDateAscStartTimeAscIdAsc.
Trong BookingService.listBookings(String status, String category): parse category bằng ClassCategory.valueOf, sai -> ApiException 400; lọc thêm theo trainer.category, giữ nguyên thứ tự repository.
Sửa BookingController.listBookings nhận thêm @RequestParam category.
Test: BookingServiceListCheckInTest (đã có) chạy xanh bằng .\gradlew.bat test trong backend/.
Không sửa frontend, không sửa các hàm khác.
```

## P2 — Backend: check-in — ĐÃ XONG ở máy chính

```text
Đọc đặc tả mục 3. Thêm BookingService.findBooking(id) ném 404 khi không tồn tại, dùng chung cho các nghiệp vụ sau.
Thêm checkInBooking(id): không tồn tại -> 404; status != BOOKED -> 409; sessionDate != getToday() -> 409; đạt thì set CHECKED_IN và save.
Thêm POST /api/bookings/{id}/check-in trả {booking}.
Test: các ca checkIn* trong BookingServiceListCheckInTest phải xanh.
```

## P3 — Frontend 4.1: lọc category + nút Check-in — ĐÃ SỬA, CHỈ CÒN BUILD VÀ COMMIT

```text
Đọc đặc tả mục 3. Trong frontend/src/api/bookingsApi.js: fetchBookings nhận {status, category} gửi cả hai param; thêm checkInBooking(id) POST /api/bookings/{id}/check-in.
Trong frontend/src/App.jsx: filters thêm category, thêm select Tất cả loại lớp (YOGA/BOXING/FITNESS) cạnh select trạng thái; thêm cột Thao tác với nút Check-in từng dòng gọi handleCheckIn, thành công banner ok + tải lại danh sách, lỗi hiện nguyên văn error.
Kiểm chứng: trong frontend/ chạy npm install (nếu thiếu node_modules) rồi npm run build không lỗi. Báo output build thật.
Chỉ sửa 2 tệp frontend trên và không sửa backend.
```

## P4 — Backend: bảng lịch sử đổi lịch (entity + repository + DTO)

```text
Đọc đặc tả mục 2 và 4. Tạo mới:
- model/RescheduleLog.java: entity bảng reschedule_logs, các cột id, booking_id, old_date, old_start_time, new_date, new_start_time, fee, created_at; giờ format HH:mm như Booking.
- repository/RescheduleLogRepository.java: findByBookingIdOrderByIdAsc(Long bookingId).
- dto/RescheduleBookingRequest.java: newDate, newStartTime (String, getter/setter).
Không sửa BookingService/BookingController trong prompt này (người khác làm P5/P6 nối vào).
Kiểm chứng: .\gradlew.bat compileJava trong backend/ thành công (bảng được JPA tự tạo khi chạy, không thêm SQL vào init.sql).
```

## P5 — Backend: lõi đổi lịch (service) — phải làm tuần tự, một người giữ BookingService

```text
Đọc đặc tả mục 4 thật kỹ, đặc biệt thứ tự kiểm tra và bảng phí.
Trong BookingService:
- Thêm RescheduleLogRepository vào constructor (cập nhật mọi test đang khởi tạo service).
- Thêm hàm chung làm tròn: feePercent(amount, percent) = làm tròn (amount*percent/100) đến nghìn gần nhất, >=500 lên; và reschedulePercent(newStartTime): <12:00 ->10, <17:00 ->20, còn lại 30.
- Thêm rescheduleBooking(id, newDate, newStartTime) theo đúng thứ tự: 404 -> sai trạng thái 409 -> sessionDate<=TODAY 409 -> parse newDate (dùng parseStrictDate sẵn có), newDate<=TODAY 400, > ngày cũ+7 ngày 400 -> parseStartTime sẵn có -> trùng ngày giờ cũ 400 -> rescheduleCount>=2 409 -> trùng HLV 409 -> tính fee, cập nhật booking, tăng count, cộng rescheduleFee, save, lưu RescheduleLog (created_at=TODAY), trả Map {booking, fee, history}.
- Chặn trùng: chỉ xét buổi khác của cùng HLV cùng newDate ở trạng thái BOOKED/CHECKED_IN (dùng query findByTrainerIdAndSessionDateAndStatusIn sẵn có, loại trừ chính booking), giao nhau nửa mở.
- Thêm getBookingDetail(id) trả {booking, history} (404 nếu không có).
Viết trước test đỏ trong BookingServiceRescheduleTest gồm: phí 10/20/30% kể cả biên 12:00 và 17:00; làm tròn 18500->19000; trùng ->409, nối tiếp đúng giờ kết thúc -> được; buổi CANCELLED không chặn; đổi lần 3 ->409; BOOKED hôm nay ->409; CHECKED_IN ->409; id 9999 ->404; newDate quá +7 ngày/sai định dạng, giờ 07:15, ngày giờ giống cũ ->400; thành công thì count+1, rescheduleFee cộng đúng, lưu log đúng trường.
Chạy .\gradlew.bat test xanh toàn bộ. Không sửa frontend.
```

## P6 — Backend: API đổi lịch + chi tiết

```text
Phụ thuộc P5 xong (đã có chữ ký hàm). Trong BookingController thêm:
- POST /{id}/reschedule nhận @RequestBody(required=false) RescheduleBookingRequest, truyền newDate/newStartTime (null nếu thiếu body) xuống service.rescheduleBooking, trả Map service trả về.
- GET /{id} trả service.getBookingDetail(id).
Không sửa logic trong service. Kiểm chứng: .\gradlew.bat test xanh; gọi thử 1 ca đổi lịch hợp lệ bằng curl.exe lên backend đang chạy và dán output.
```

## P7 — Frontend: giao diện đổi lịch + xem lịch sử

```text
Phụ thuộc hợp đồng API ở đặc tả mục 2 (không cần chờ P6 code xong vẫn làm theo đúng hợp đồng này).
Trong bookingsApi.js thêm rescheduleBooking(id, payload) và fetchBookingDetail(id).
Trong App.jsx mỗi dòng thêm: input date + input time (bước 1800 giây) cho ngày/giờ mới, nút Đổi lịch gửi đúng {newDate,newStartTime}, lỗi hiện banner; nút Lịch sử mở panel/dòng phụ hiển thị history (ngày giờ cũ -> mới, fee, ngày thực hiện) lấy từ fetchBookingDetail; thành công banner ghi rõ phí đổi lịch và tải lại danh sách.
Kiểm chứng: npm run build trong frontend/ không lỗi. Chỉ sửa 2 tệp frontend.
```

## P8 — Backend: lõi hủy buổi (gồm vắng mặt Phương án A)

```text
Đọc đặc tả mục 5.1 và 5.2. Tạo dto/CancelBookingRequest {cancelledBy}.
Trong BookingService thêm cancelBooking(id, cancelledByRaw):
- findBooking -> 404. status != BOOKED -> 409.
- Parse cancelledBy bằng CancelledBy.valueOf; null/sai -> 400.
- daysAdvance = số ngày từ TODAY đến sessionDate.
- MEMBER: daysAdvance>=3 fee=0; 1..2 fee=30% giá; <=0 (gồm buổi đã qua ngày - vắng mặt Phương án A) fee=50% giá; mọi % đều làm tròn nghìn bằng hàm chung của P5; refundAmount = price - fee (không hoàn rescheduleFee).
- GYM: fee=0; refundAmount = price + rescheduleFee.
- Set cancelFee, refundAmount, cancelledBy, status=CANCELLED, cancelledDate=TODAY, save, trả booking.
Thêm POST /{id}/cancel trong BookingController nhận CancelBookingRequest.
Viết trước test đỏ BookingServiceCancelReportTest phần hủy: #4 mẫu (220000, báo trước 1) -> fee 66000 refund 154000; báo trước 3 -> 0/hoàn toàn bộ giá; hủy đúng ngày ->50%; vắng mặt (ngày < TODAY) ->50%; GYM trên buổi rescheduleFee 45000 giá 150000 -> refund 195000; cancelledBy sai/thiếu ->400; CHECKED_IN/CANCELLED ->409; id 9999 ->404.
Chạy test xanh. Không sửa frontend, không sửa phần đổi lịch.
```

## P9 — Backend: báo cáo tháng

```text
Phụ thuộc P8 (dùng chung hàm làm tròn nếu có). Đọc đặc tả mục 5.3.
Thêm vào BookingRepository: findBySessionDateGreaterThanEqualAndSessionDateLessThan(LocalDate, LocalDate).
Thêm BookingService.monthlyReport(monthRaw): null/rỗng/sai format YYYY-MM/tháng không có thật -> 400; tính YearMonth, lấy buổi trong tháng, luôn trả đủ 3 dòng YOGA, BOXING, FITNESS theo thứ tự enum; mỗi dòng {category, checkedInCount, cancelledCount, revenue} với revenue = tổng price+rescheduleFee-refundAmount của CHECKED_IN và CANCELLED.
Thêm controller/ReportController: GET /api/reports/monthly?month= -> {month, categories}.
Test đỏ trước: month="2026-13", "2026-1", null ->400; tháng không có buổi nào vẫn đủ 3 dòng số 0; dữ liệu mẫu tháng 2026-11 cho kết quả YOGA(1,0,150000) BOXING(1,0,220000) FITNESS(0,1,150000); buổi BOOKED không tính.
Chạy test xanh.
```

## P10 — Frontend: giao diện hủy buổi

```text
Phụ thuộc hợp đồng API hủy ở đặc tả mục 5.1.
Trong bookingsApi.js thêm cancelBooking(id, cancelledBy) gửi {cancelledBy}.
Trong App.jsx mỗi dòng thêm select MEMBER/GYM (nhãn Học viên hủy/Phòng tập hủy) và nút Hủy; thành công tải lại danh sách (cột trạng thái/phí sẽ phản ánh). Thêm vào bảng các cột Phí đổi lịch, Phí hủy, Tiền hoàn để người xem thấy kết quả hủy/đổi lịch.
Kiểm chứng: npm run build xanh. Chỉ sửa 2 tệp frontend.
```

## P11 — Frontend: giao diện báo cáo tháng

```text
Phụ thuộc hợp đồng API báo cáo ở đặc tả mục 5.3.
Trong bookingsApi.js thêm fetchMonthlyReport(month) gọi /api/reports/monthly?month=.
Trong App.jsx thêm thẻ (card) Báo cáo tháng: input type=month mặc định 2026-12, nút Xem báo cáo; thành công hiện bảng Loại lớp | Đã tập | Bị hủy | Doanh thu từ data.categories; lỗi (thiếu/sai tháng) hiện banner nguyên văn error.
Kiểm chứng: npm run build xanh; mở dev server kiểm tra chọn 2026-11 ra 3 dòng đúng đặc tả. Chỉ sửa 2 tệp frontend.
```

## P12 — Chạy thật: bằng chứng mục 4.1

```text
Chỉ người này chạy ở một thời điểm (dùng chung DB/backend). Đọc AGENTS.md mục 4.
Việc: chạy npm run dev (nếu cần) và backend bằng gradlew (dừng backend cũ trước).
Nạp lại database/init.sql qua mysql CLI, khởi động lại backend, kiểm tra GET /api/health ra today=2026-12-22.
Ghi vào một file tạm evidence-41.txt các lệnh curl.exe và kết quả thật: (1) GET /api/bookings không lọc - liệt kê id đầu danh sách chứng minh thứ tự ngày/giờ/id (#18 ngày 2026-11-12 đứng đầu); (2) GET ?category=YOGA&status=BOOKED kết hợp lọc; (3) GET ?category=XXX -> 400; (4) POST check-in buổi BOOKED ngày 2026-12-22 (#1) -> 200 CHECKED_IN; (5) check-in lại #1 -> 409; (6) check-in #8 (ngày 2026-12-25) -> 409; (7) check-in 9999 -> 404.
Không sửa code trong prompt này. Nộp file evidence-41.txt đúng nguyên văn output.
```

## P13 — Chạy thật: bằng chứng mục 4.2

```text
Chỉ người này chạy ở một thời điểm. Nạp lại init.sql (tắt backend trước), bật backend.
Thực hiện và ghi nguyên văn lệnh + kết quả vào evidence-42.txt:
(1) Đổi #8 sang 2026-12-26 07:00 -> thành công, fee=19000 (ca làm tròn 18500), rescheduleFee=19000; (2) đổi #5 sang 2026-12-23 10:00 -> 409 trùng giờ với #4; đổi #5 sang 2026-12-23 10:30 -> thành công (nối tiếp), fee 22000; (3) một ca giờ mới 12:00 (phí 20%) và một ca 17:00 (phí 30%) trên buổi không xung đột; (4) đổi #9 (đã 2 lần) -> 409; (5) đổi #3 (buổi hôm nay) -> 409; (6) newDate quá ngày cũ+7 / giờ 07:15 / ngày-giờ giống cũ -> 400 mỗi ca; (7) đổi #7 sang 2026-12-26 18:00 -> thành công dù #6 cùng giờ đã CANCELLED; (8) GET /api/bookings/8 xem history + truy vấn SQL SELECT old_date,old_start_time,new_date,new_start_time,fee,created_at FROM reschedule_logs WHERE booking_id=8 để chứng minh lưu MySQL.
Không sửa code. Nếu kết quả khác kỳ vọng ở đặc tả thì báo đúng output thật, không tự sửa số liệu.
```

## P14 — Chạy thật: bằng chứng mục 4.3 + đối chiếu báo cáo

```text
Chỉ người này chạy ở một thời điểm. Nạp lại init.sql, bật backend.
Ghi nguyên văn vào evidence-43.txt:
(1) MEMBER hủy #4 (báo trước 1) -> fee 66000 refund 154000; (2) MEMBER hủy #8 (báo trước 3) -> fee 0; (3) MEMBER hủy #1 đúng ngày -> fee 50%; (4) GYM hủy #9 -> refund 195000 fee 0; (5) hủy với cancelledBy sai và thiếu -> 400; (6) hủy #11 CHECKED_IN -> 409; hủy id 9999 -> 404; (7) sau hủy: check-in #4 -> 409, đổi lịch #4 -> 409; (8) vắng mặt: cancel #14 bằng MEMBER -> CANCELLED fee 125000 refund 125000 cancelledDate 2026-12-22; (9) báo cáo: GET month=2026-11 đối chiếu các số trong đặc tả mục 5.3; GET month=2026-12 sau các ca trên; month=2026-13 và thiếu month -> 400; (10) truy vấn SQL nhóm theo category tháng 2026-12 độc lập để đối chiếu revenue.
Không sửa code, không tự sửa số nếu lệch - báo output thật.
```

## P15 — Phản biện sample-agent.diff (độc lập, chỉ đọc)

```text
Đọc sample-agent.diff thật kỹ cùng docs/specification.md mục 3-4. File diff chứa đúng 3 lỗi sai quy tắc nghiệp vụ.
Viết bảng 3 dòng (STT | đoạn mã lỗi - trích nguyên văn kèm số dòng trong diff | hậu quả khi chạy thật kèm một ví dụ bằng dữ liệu init.sql | cách sửa đúng) vào file review-diff.md.
Căn cứ kiểm chứng bắt buộc: mục 3 nói chỉ BOOKED/CHECKED_IN giữ giờ; mục 3 quy tắc làm tròn nghìn (18500 -> 19000); mục 4.1 check-in buổi không tồn tại -> 404.
Không sửa sample-agent.diff, không sửa code. Chỉ nộp bảng review-diff.md.
```

## P16 — Điền submission.md + kiểm tra bàn giao

```text
Phụ thuộc P12, P13, P14, P15 xong. Đọc các file evidence-*.txt và review-diff.md.
Điền submission.md: đầu phiếu (Hoàng Văn Chung, CNTT1, Windows, Java 21.0.13, Node v24.18.0, link repo để trống chờ P18 rồi bổ sung); mục 1 ghi đường dẫn AGENTS.md, docs/specification.md (mục 5.2 chứa quyết định vắng mặt), docs/implementation-plan.md; mục 2-4 chèn lệnh và kết quả thật từ evidence tương ứng; mục 5 chèn bảng của P15; mục 6 sẽ điền ở P17.
Kiểm chứng: nộp lại file submission.md đã điền, không tự chế output.
```

## P17 — Build frontend + kiểm tra git

```text
Trong frontend/ chạy npm run build, ghi output vào build-result.txt (thành công/thất bại nguyên văn).
Trong starter-kit/ chạy: git log --oneline; git diff --stat <hash commit đầu tiên> HEAD; git status --short; git ls-files | kiểm tra không có .env, không có backend/build, backend/.gradle, frontend/node_modules.
Không tự commit thay cho người khác nếu working tree còn thay đổi chưa được rà soát - chỉ báo cáo kết quả kiểm tra.
```

## P18 — Tạo repo GitHub và đẩy bài (người dùng phải có mặt)

```text
Chỉ thực hiện khi người dùng có mặt trước máy: chạy git-push-time github create trong thư mục starter-kit, để người dùng tự duyệt đăng nhập GitHub OAuth bằng trình duyệt (tuyệt đối không nhận mật khẩu/token qua chat).
Tạo repo công khai tên HN-D24DTCN085-CNTT1_AIDD_Hackathon03.
Sau khi có URL repo: điền Link repository GitHub vào submission.md, commit "docs: add repository link", đẩy toàn bộ bằng git-push-time với --fix để quét secret trước khi đẩy.
Kiểm chứng cuối: git status sạch; repo trên GitHub không chứa .env; mở link repo thấy đủ mã nguồn, docs/ và submission.md.
```

---

## Bảng sở hữu tệp và thứ tự chạy

| Tệp | Ai được sửa |
|---|---|
| `BookingService.java` | Chỉ 1 người, tuần tự P1 -> P2 -> P5 -> P8 -> P9 |
| `BookingController.java` | P1 -> P2 -> P6 -> P8 (tuần tự theo người trên) |
| `BookingRepository.java` | P1, rồi P9 (tuần tự) |
| `dto/RescheduleBookingRequest.java`, `model/RescheduleLog.java`, `repository/RescheduleLogRepository.java` | P4 (độc lập, tạo mới) |
| `dto/CancelBookingRequest.java` | P8 |
| `controller/ReportController.java` | P9 |
| `frontend/src/api/bookingsApi.js`, `frontend/src/App.jsx` | Chỉ 1 người frontend, tuần tự P3 -> P7 -> P10 -> P11 (có thể viết theo hợp đồng API khi backend chưa xong từng phần, nhưng build/kiểm chứng cuối để sau) |
| `docs/specification.md`, `AGENTS.md` | Chỉ sửa khi cần đổi quyết định, phải được người phụ trách duyệt |
| `submission.md`, file `evidence-*.txt` | P12-P17 theo thứ tự |
| `sample-agent.diff` | Không ai sửa |

Thứ tự an toàn: P3 (build lại) chạy ngay để chốt frontend 4.1 -> P4/P5 song song được với làm giao diện P7 theo hợp đồng -> P6 -> P8 -> P9 -> P10/P11 -> P12/P13/P14 (mỗi bằng chứng một lượt DB riêng) -> P15 bất cứ lúc nào -> P16 -> P17 -> P18.
