# FCM-API Event Service

---

## Base URL

`http://localhost:8080`

---

## Endpoints

### 1. Create events

**GET** `/events` (`http://localhost:8080/events/create`)

**Description:** Create events

**Request Params:**

- `name        ` -`String    `: Tên event
- `introduction` -`String    `: Giới thiệu sơ
- `content     ` -`String    `: Nội dung sẽ làm
- `startDate   ` -`LocalDate `: Ngày bắt đầu
- `endDate     ` -`LocalDate `: Ngày kết thúc
- `startTime   ` -`LocalTime `: Giờ bắt đầu /ngày
- `endTime     ` -`LocalTime `: Giờ kết thúc /ngày
- `createdBy   ` -`UUID      `: Người tạo ( admin hoặc president)
- `locationIds ` -`String dạng Json    `: String Json của danh sách UUID `["12e3fs...","1a2b3c.."]`
- `organizerIds` -`String dạng Json    `: String Json của danh sách clb (ban tổ chức)
- `images      ` -`List<MultipartFile> `: Danh sách hình ảnh
- `budget      ` -`Double        `: Khoản phí
- `planFile    ` -`MultipartFile `: File kế hoạch sự kiện ( k bắt tên file)

- **Response Body:**
- Example : `http://localhost:8080/clubs?page=1&size=10&keyword=W&sortBy=name&direction=asc`
- **200 SUCCESS:**

```json

```

---
