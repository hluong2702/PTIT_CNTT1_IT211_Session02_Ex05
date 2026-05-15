# PHẦN 1 — PHÂN TÍCH LOGIC

# Thiết kế Web Service “Thần Đèn”

---

# 1. Ý tưởng hệ thống

Web Service “Thần đèn” hoạt động như một RESTful API có khả năng thực hiện tối đa 3 điều ước cho người dùng.
Mỗi điều ước sẽ tương ứng với một API endpoint khác nhau. Sau khi sử dụng hết 3 lượt, mọi yêu cầu tiếp theo sẽ bị từ chối.
Ngoài ra hệ thống cần:
* Xử lý lỗi nghiệp vụ rõ ràng
* Trả về HTTP Status Code phù hợp
* Lưu lại lịch sử điều ước đã thực hiện hoặc bị từ chối

---

# 2. Thiết kế API Endpoints
## Điều ước 1 — Tạo vật phẩm may mắn
### Endpoint
```http
POST /api/wishes/item
```
### Chức năng
Người dùng yêu cầu thần đèn tạo một vật phẩm may mắn.
### HTTP Method được chọn: POST
Lý do:
* POST dùng để tạo dữ liệu mới
* Điều ước này sinh ra một “item” mới
### Request Body ví dụ
```json
{
  "name": "Magic Sword"
}
```
### Response thành công
```json
{
  "message": "Thần đèn đã tạo vật phẩm: Magic Sword"
}
```
### HTTP Status
```http
201 Created
```
Lý do:
* Một tài nguyên mới đã được tạo thành công
---
# Điều ước 2 — Thay đổi vận mệnh
### Endpoint
```http
PUT /api/wishes/fate
```
### Chức năng

Cho phép người dùng thay đổi trạng thái vận mệnh.
### HTTP Method được chọn: PUT

Lý do:
* PUT phù hợp cho thao tác cập nhật trạng thái

### Request Body ví dụ

```json
{
  "status": "Lucky"
}
```
### Response

```json
{
  "message": "Vận mệnh đã đổi thành: Lucky"
}
```

### HTTP Status

```http
200 OK
```
Lý do:
* Dữ liệu được cập nhật thành công

---
# Điều ước 3 — Nhận lời tiên tri

### Endpoint

```http
GET /api/wishes/prophecy
```
### Chức năng
Trả về một lời tiên tri ngẫu nhiên từ thần đèn.
### HTTP Method được chọn: GET
Lý do:
* GET dùng để lấy dữ liệu
* Không tạo hay cập nhật tài nguyên
### Response ví dụ
```json
{
  "prophecy": "Ngày mai bạn sẽ gặp cơ hội lớn!"
}
```
### HTTP Status

```http
200 OK
```
---

# 3. API xem lịch sử điều ước
## Endpoint
```http
GET /api/wishes/history
```
## Chức năng
Hiển thị:
* Các điều ước đã thực hiện
* Điều ước bị từ chối
* Thời gian thực hiện
* Trạng thái thành công/thất bại

### Ví dụ dữ liệu trả về
```json
[
  "[SUCCESS] Tạo vật phẩm Magic Sword",
  "[FAILED] Điều ước thứ 4 bị từ chối"
]
```
### HTTP Status

```http
200 OK
```
---
# 4. Quản lý trạng thái số lượng điều ước
Hệ thống cần lưu số lượt điều ước còn lại.
Có thể dùng:
```java
private static int remainingWishes = 3;
```
Mỗi lần API được gọi thành công:
```java
remainingWishes--;
```
Nếu:
```java
remainingWishes <= 0
```
=> Thần đèn từ chối yêu cầu.
---
# 5. Xử lý lỗi nghiệp vụ
# A. Hết lượt điều ước
## Tình huống
Người dùng cố thực hiện điều ước thứ 4.

### HTTP Status được chọn

```http
403 Forbidden
```
### Lý do
* Người dùng có quyền truy cập API
* Nhưng không còn quyền thực hiện điều ước
### Response JSON
```json
{
  "message": "Thần đèn đã hết lượt ước!"
}
```
# B. Dữ liệu không hợp lệ
## Tình huống
Người dùng gửi request thiếu dữ liệu:
```json
{
}
```
### HTTP Status được chọn

```http
400 Bad Request
```

### Lý do

* Request gửi lên sai dữ liệu
* Thiếu thông tin bắt buộc

### Response ví dụ
```json
{
  "message": "Tên vật phẩm không được để trống!"
}
```
# C. Endpoint không tồn tại
## HTTP Status
```http
404 Not Found
```
### Lý do
* API không tồn tại trên server
---
# 6. Lưu trữ lịch sử điều ước
Để đơn giản, lịch sử có thể lưu tạm thời trong bộ nhớ bằng:
```java
List<String> history = new ArrayList<>();
```
Ví dụ:
```text
[SUCCESS] Tạo vật phẩm Magic Sword
[SUCCESS] Nhận lời tiên tri
[FAILED] Điều ước thứ 4 bị từ chối
```
---
# 7. Xử lý lỗi tập trung
Hệ thống nên sử dụng:
```java
@ControllerAdvice
```
để:
* Quản lý exception tập trung
* Trả response JSON thống nhất
* Giảm code lặp lại
* Dễ bảo trì hệ thống

---
# 8. Kết luận

Thiết kế RESTful API cho Web Service “Thần đèn” giúp:

* API rõ ràng, dễ sử dụng
* Quản lý điều ước hiệu quả
* Xử lý lỗi nghiệp vụ chính xác
* Phản hồi thân thiện với client
* Dễ mở rộng và bảo trì trong Spring Boot

Kiến trúc này phù hợp với mô hình REST hiện đại vì:

* Sử dụng đúng HTTP Methods
* Trả về đúng HTTP Status Codes
* Có xử lý business logic
* Có quản lý trạng thái và lịch sử hoạt động
