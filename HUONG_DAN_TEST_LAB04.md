# Hướng dẫn test Lab 04 – Đề tài Quản lý vận chuyển / giao hàng

Chuẩn bị: MySQL chạy; RabbitMQ chạy (http://localhost:15672, guest/guest); customer-service (8083) đã có dữ liệu mẫu.

Khởi động (mỗi service 1 terminal, trong thư mục `backend/<service>`): `.\mvnw.cmd spring-boot:run`
- customer-service 8083, order-service (Delivery) 8082, assignment-service 8084.

## PHẦN A – @Async (order-service)
Endpoint trực tiếp: `POST http://localhost:8082/api/demo/order-direct` (không body).
1. Tạm comment `@Async` ở `EmailService.sendEmail()` → restart → gửi request: Postman Time ≈ 6000 ms, Request Thread = Email Thread (`http-nio-8082-exec-x`).
2. Bật lại `@Async` (đã có `@EnableAsync`) → restart → Time ≈ 1000 ms, Email Thread = `task-1`.

## PHẦN B – RabbitMQ String + JSON (order-service)
- `POST /api/demo/order` (không body): Producer gửi String vào `email.queue`; terminal hiện Producer → Consumer → Email Thread `...Container#0-1`.
- Mục 11: dán script 20 request vào Postman → Scripts → Post-response, Send; xem Ready/Unacked/Total ở `email.queue` trên RabbitMQ UI.
- Mục 12: bỏ comment `spring.rabbitmq.listener.simple.auto-startup=false` trong `application.properties`, restart, gửi request → Ready tăng, Consumers = 0. Comment lại, restart → message được xử lý hết.
- Mục 14 (JSON): `POST /api/demo/order-json`, Body JSON:
```json
{ "receiverName": "Nguyen Van A", "email": "a@gmail.com", "content": "Don hang da duoc xac nhan" }
```
  Sai dữ liệu (email sai/để trống) → 400.

## PHẦN C – Nghiệp vụ Phân công giao hàng
Luồng: tạo đơn (Delivery Service, Producer) → `delivery.exchange` (direct) —routing key `delivery.assign`→ `delivery.assignment.queue` → Assignment Service (Consumer): validate, gọi RestClient `GET /api/deliveries/{id}`, chọn shipper ít việc nhất, lưu bảng `assignments`, gọi RestClient `PUT /api/deliveries/{id}/status` = `CONFIRMED`.
Message lỗi → Dead Letter Exchange `delivery.dlx` → `delivery.assignment.dlq`.

Body tạo đơn (`POST http://localhost:8082/api/deliveries`), customerId/serviceTypeId lấy từ dữ liệu mẫu:
```json
{ "customerId": 1, "serviceTypeId": 1, "receiverName": "Nguyen Van A", "receiverPhone": "0901234567",
  "deliveryAddress": "123 Nguyen Trai, Q1", "packageDescription": "Tai lieu", "weight": 2.5 }
```

| STT | Trường hợp | Cách làm | Kết quả mong đợi |
|---|---|---|---|
| 1 | Consumer hoạt động | Chạy cả 3 service, tạo đơn | Terminal assignment-service log "Nhận message"; `GET :8082/api/deliveries/{id}` status = `CONFIRMED`; `GET :8084/api/assignments` có bản ghi |
| 2 | Consumer tạm ngừng | Tắt assignment-service (hoặc bật `auto-startup=false` ở assignment-service), tạo 3 đơn | Đơn `PENDING`; `delivery.assignment.queue` Ready = 3 trên RabbitMQ UI |
| 3 | Consumer hoạt động lại | Bật lại assignment-service | Ready về 0, 3 đơn thành `CONFIRMED` |
| 4 | Nhiều request đồng thời | Postman Runner/script gửi 20 lần POST /api/deliveries | Queue tăng rồi giảm; shipper được chia đều (`/api/assignments`) |
| 5 | Message không hợp lệ | RabbitMQ UI → Queues → `delivery.exchange` → Publish message (Exchange: `delivery.exchange`, Routing key `delivery.assign`, Properties `content_type = application/json`), payload: `{"deliveryId":9999,"customerId":1,"receiverName":"","receiverPhone":"abc","deliveryAddress":"","weight":-1}` | Assignment-service log lỗi, message nằm ở `delivery.assignment.dlq` (Get messages để xem) |

Thêm: gửi `deliveryId` không tồn tại (payload hợp lệ) → bị reject sang DLQ; RabbitMQ tắt khi tạo đơn → đơn vẫn tạo (PENDING), log lỗi gửi message.

## Chạy test tự động
`.\mvnw.cmd test` trong `backend/order-service` và `backend/assignment-service`.
