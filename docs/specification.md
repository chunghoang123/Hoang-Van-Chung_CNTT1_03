# Đặc tả chức năng – FitSlot Booking (Exam 03)

Tài liệu đặc tả này quy định nghiệp vụ cần làm tiếp trên nền starter-kit.
Mọi mã nguồn, giao diện và bằng chứng trong `submission.md` phải khớp tài liệu này.

## 1. Nền hệ thống (giữ nguyên, không phá vỡ)

- Đã có: `GET /api/trainers`, `GET /api/bookings?status=...`, `POST /api/bookings` (đặt buổi: kiểm tra dữ liệu, giá buổi lấy theo HLV, chặn trùng giờ HLV với các buổi `BOOKED`/`CHECKED_IN`).
- `TODAY` đọc từ `FITSLOT_TODAY` trong `.env` (= 2026-12-22 với dữ liệu mẫu), không sửa giá trị và không dùng ngày giờ thật của máy.
- Phòng tập mở 06:00–22:00. Buổi kéo dài đúng `sessionMinutes` của HLV (60 hoặc 90 phút trong dữ liệu mẫu). Giờ bắt đầu có phút 00 hoặc 30. Trùng giờ khi hai buổi cùng HLV, cùng ngày giao nhau nửa mở (`startA < endB && startB < endA`); buổi kết thúc 09:00 và buổi bắt đầu 09:00 không trùng. Chỉ `BOOKED`/`CHECKED_IN` giữ giờ.
- Tiền là số nguyên VND. Phí phần trăm được làm tròn đến nghìn đồng: phần lẻ từ 500 trở lên lên nghìn tiếp, dưới 500 bỏ (18500 → 19000; 37000 giữ nguyên).
- Lỗi trả `{ "error": "..." }`: 400 dữ liệu sai, 404 không tồn tại, 409 vi phạm trạng thái/quy tắc.
- **Phạm vi không làm:** đăng nhập/phân quyền, quản lý huấn luyện viên, scheduler tự chuyển trạng thái, phân trang, thông báo email.

## 2. Thiết kế API và dữ liệu mới

| Thao tác | API | Đầu vào | Kết quả thành công |
|---|---|---|---|
| Danh sách buổi | `GET /api/bookings?status=&category=` | `status`, `category` (tùy chọn, kết hợp được) | `{bookings:[...]}` đúng thứ tự mục 3 |
| Chi tiết + lịch sử đổi lịch | `GET /api/bookings/{id}` | — | `{booking, history}` |
| Check-in | `POST /api/bookings/{id}/check-in` | — | `{booking}` với trạng thái `CHECKED_IN` |
| Đổi lịch | `POST /api/bookings/{id}/reschedule` | `{newDate, newStartTime}` | `{booking, fee, history}` (`fee` là phí của lần đổi này) |
| Hủy buổi | `POST /api/bookings/{id}/cancel` | `{cancelledBy}` (`MEMBER` hoặc `GYM`) | `{booking}` với các số tiền đã lưu |
| Báo cáo tháng | `GET /api/reports/monthly?month=YYYY-MM` | `month` bắt buộc | `{month, categories:[{category, checkedInCount, cancelledCount, revenue}]}` đủ 3 loại lớp |

Bảng mới `reschedule_logs` (JPA tự tạo): `id`, `booking_id`, `old_date`, `old_start_time`, `new_date`, `new_start_time`, `fee`, `created_at` (= `TODAY` khi đổi). Mỗi lần đổi lịch thành công lưu đúng một dòng.

## 3. Mục 4.1 – Thứ tự danh sách, lọc loại lớp, check-in

- Danh sách luôn xếp theo `sessionDate` tăng dần, rồi `startTime` tăng dần, rồi `id` tăng dần — kể cả khi có bộ lọc trạng thái và/hoặc loại lớp. (Lỗi gốc: repository sắp theo `startTime` trước `sessionDate` ở `BookingRepository.java:10`.)
- Lọc `category` nhận `YOGA`/`BOXING`/`FITNESS` (loại lớp của HLV của buổi), dùng cùng lúc với `status`; giá trị khác → 400. Giao diện thêm ô chọn loại lớp cạnh ô chọn trạng thái.
- Check-in: chỉ buổi `BOOKED`; trạng thái khác → 409; không tồn tại → 404; `sessionDate` phải đúng bằng `TODAY`, khác ngày → 409. Giao diện có nút Check-in từng dòng; thành công thì trạng thái thành `CHECKED_IN` sau khi tải lại danh sách.

## 4. Mục 4.2 – Đổi lịch có phí và lịch sử

Thứ tự kiểm tra: không tồn tại → 404; trạng thái không phải `BOOKED` → 409; buổi hôm nay/đã qua (`sessionDate ≤ TODAY`) → 409; `newDate` sai định dạng/không có thật, không sau `TODAY`, hoặc quá 7 ngày sau ngày tập hiện tại → 400; `newStartTime` sai dạng `HH:mm`, phút ≠ 00/30, bắt đầu trước 06:00 hoặc kết thúc sau 22:00 → 400; ngày giờ mới giống hệt cũ → 400; đã đổi đủ 2 lần → 409; trùng giờ HLV (chỉ xét buổi khác đang giữ giờ: `BOOKED`/`CHECKED_IN`) → 409.

Phí đổi lịch tính riêng từng lần theo **giờ bắt đầu mới** trên giá buổi: trước 12:00 → 10%; từ 12:00 đến trước 17:00 → 20%; từ 17:00 → 30%; làm tròn nghìn. Ví dụ: đổi #8 (185.000) sang 07:00 → 10% × 185.000 = 18.500 → phí 19.000.

Khi thành công: cập nhật ngày/giờ, `rescheduleCount += 1`, `rescheduleFee += fee`, lưu một dòng `reschedule_logs`, trả về buổi đã cập nhật kèm `fee` lần này và toàn bộ `history`. Giao diện có nút Đổi lịch (chọn ngày mới, giờ mới), xem được lịch sử từng buổi, và lịch sử còn sau khi tải lại trang vì lưu ở MySQL.

Trường hợp biên phải đúng: đổi sang đúng ngày cũ +7 ngày được phép, +8 ngày → 400; buổi bắt đầu 21:00 (HLV 60 phút) kết thúc 22:00 được phép, buổi 90 phút bắt đầu 20:30 được phép, 21:00 bị → 400; đổi sang khung giờ bắt đầu đúng lúc buổi khác kết thúc (nối tiếp) được phép; khung giờ của buổi đã hủy không chặn đổi lịch.

## 5. Mục 4.3 – Hủy buổi, trường hợp vắng mặt, báo cáo tháng

### 5.1 Hủy buổi

Chỉ hủy `BOOKED`: trạng thái khác → 409; không tồn tại → 404. `cancelledBy` bắt buộc là `MEMBER`/`GYM`, thiếu hoặc khác → 400. Số ngày báo trước = `sessionDate − TODAY`.

- `MEMBER` hủy: báo trước ≥ 3 ngày phạt 0%; 1–2 ngày phạt 30%; 0 ngày (hủy đúng ngày tập) phạt 50% — tính trên giá buổi, làm tròn nghìn. `refundAmount = price − cancelFee`; phí đổi lịch đã trả không hoàn.
- `GYM` hủy: `cancelFee = 0`, `refundAmount = price + rescheduleFee` (hoàn cả phí đổi lịch đã trả).
- Lưu `cancelFee`, `refundAmount`, `cancelledBy`, trạng thái `CANCELLED`, `cancelledDate = TODAY`, trả về buổi đã cập nhật. Sau khi hủy, check-in/đổi lịch/hủy tiếp đều → 409.

### 5.2 Quyết định tự chọn: học viên vắng mặt

- **Câu hỏi:** Buổi đã qua ngày tập (`sessionDate < TODAY`), vẫn `BOOKED`, học viên không đến và chưa check-in (ví dụ #14: ngày 2026-12-19, giá 250.000) thì xử lý thế nào? Buổi này không check-in được (khác `TODAY`) và không đổi lịch được (đã qua ngày) theo quy tắc sẵn có.
- **Quyết định (Phương án A):** Xử lý bằng chính thao tác hủy buổi. Khi `MEMBER` hủy buổi đã qua ngày, coi như hủy đúng ngày tập: phạt **50%** giá buổi (làm tròn nghìn), hoàn 50% còn lại, chuyển sang `CANCELLED` với `cancelledBy=MEMBER`, `cancelledDate=TODAY`. Nói cách khác bậc phí của MEMBER là: báo trước ≥ 3 ngày → 0%, 1–2 ngày → 30%, **≤ 0 ngày → 50%** (gộp đúng ngày và đã qua ngày). `GYM` hủy buổi đã qua ngày vẫn phạt 0 và hoàn toàn bộ như mục 5.1. Nếu không ai thực hiện thao tác hủy, buổi giữ nguyên `BOOKED` và không tính vào báo cáo.
- **Lý do:** (1) Mức phạt tối đa của đề cho hủy đúng ngày đã là 50%; cùng một hành vi vắng mặt, phạt 100% chỉ vì nhân viên ghi sổ muộn sau ngày tập là bất công và tạo bậc phí thứ tư ngoài đề. (2) Một công thức duy nhất (`daysAdvance ≤ 0 → 50%`) dễ kiểm chứng và dễ chấm lại trên dữ liệu khác. (3) Chuyển `CANCELLED` giúp buổi được thống kê đúng trong báo cáo tháng thay vì nằm mãi ở `BOOKED`.
- **Ca kiểm:** `POST /api/bookings/14/cancel` với `{"cancelledBy":"MEMBER"}` → 200, buổi #14 thành `CANCELLED`, `cancelFee=125000`, `refundAmount=125000`, `cancelledBy=MEMBER`, `cancelledDate=2026-12-22`. Check-in #14 → 409 (khác ngày); đổi lịch #14 → 409 (đã qua ngày).

### 5.3 Báo cáo tháng

- Tham số `month` dạng `YYYY-MM`; thiếu, sai định dạng hoặc tháng không có thật (vd 2026-13) → 400.
- Tính trên các buổi có `sessionDate` trong tháng, nhóm theo loại lớp của HLV. Luôn trả đủ 3 loại `YOGA`, `BOXING`, `FITNESS` (loại không có buổi nào thì các số bằng 0).
- Mỗi loại: `checkedInCount` = số buổi `CHECKED_IN`; `cancelledCount` = số buổi `CANCELLED`; `revenue` = tổng `price + rescheduleFee − refundAmount` của các buổi `CHECKED_IN` và `CANCELLED`. Buổi `BOOKED` không tính.
- Ví dụ đối chiếu với dữ liệu mẫu tháng 2026-11: YOGA (đã tập 1, hủy 0, doanh thu 150000), BOXING (1, 0, 220000), FITNESS (0, 1, 150000). Riêng từng buổi: #15 thuộc 2026-12 có doanh thu 175000 + 35000 − 0 = 210000; #12 thuộc 2026-12 có doanh thu 150000 + 0 − 105000 = 45000.
- Giao diện có khu vực báo cáo: chọn tháng, xem bảng 3 dòng theo loại lớp.
