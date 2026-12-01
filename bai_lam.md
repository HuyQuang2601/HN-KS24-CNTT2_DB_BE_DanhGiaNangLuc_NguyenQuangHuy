# Bài làm CinemaBox – Database + Backend

Họ tên:Nguyễn Quang Huy
Mã sinh viên:PTIT-HN-067
Lớp:CNTT2

## Pha 1 (không dùng AI)

Tự đánh dấu phần đã xong trước mốc 1 (chỉ để GV tham khảo, không thay cho kết quả chấm):

- [x] I1  - [x] I2  - [x] I3  - [x] Endpoint GET /api/rooms/{id}
- [x] F1  - [ ] F2  - [ ] F3  - [ ] API khách hàng (tạo, xem, danh sách, validate, lỗi)

Ghi chú (nếu có):

## Pha 2 (được dùng AI)

### Cách bạn chống bán vượt số ghế khi nhiều người đặt cùng lúc

Dùng khoá ghi PESSIMISTIC_WRITE trong ShowtimeRepository để lần lượt khoá suất chiếu khi đặt vé. Trong @Transactional, kiểm tra available_seats và trừ ghế sau thanh toán; request đồng thời không thể đọc trùng số ghế ban đầu. Đã kiểm chứng bằng test đồng thời và schema còn chặn available_seats âm.

### Cách bạn hoàn tác khi thanh toán lỗi

Thanh toán được gọi trong cùng transaction đặt vé trước khi tạo Booking và trừ ghế. Nếu PaymentFailedException ném ra, Spring rollback transaction nên không tạo booking và không thay đổi available_seats. Đã kiểm chứng bằng test MockMvc kiểm tra vé và ghế không đổi sau lỗi 402.

### Test bạn đã viết (tên lớp, tên test, mỗi test kiểm tra điều gì)

- TuKiemTraTest: kiểm tra API mẫu và lỗi NOT_FOUND.
- BookingPaymentTest: thanh toán bị từ chối, API trả 402, không tạo vé và giữ nguyên available_seats.
- BookingPaymentTest: đặt vé đồng thời nhiều luồng không bán vượt ghế.
- BookingPaymentTest: huỷ vé CONFIRMED trả lại ghế và chuyển trạng thái CANCELLED.

### Nhật ký dùng AI

| # | Bạn hỏi AI điều gì | AI gợi ý gì | Bạn giữ / sửa / bỏ, vì sao |
|---|---|---|---|
| 1 | Cách chống đặt vé vượt ghế với nhiều request | Khoá ghi PESSIMISTIC_WRITE và transaction | Giữ; kiểm chứng bằng test đồng thời |
| 2 | Cách thiết kế response/lỗi đặt vé | Các exception và @RestControllerAdvice theo mã đề | Giữ và kiểm tra trực tiếp HTTP 402/409/404 |
| 3 | Cách viết test thanh toán lỗi | Tạo MockMvc test và kiểm tra ghế/vé trước-sau | Giữ; test chạy cùng Gradle suite |
