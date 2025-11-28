# FCM-API Event Service

---

## Base URL

`http://localhost:8080`

---

## Endpoints

### 1. Get all events

**GET** `/clubs` (`http://localhost:8080/clubs`)

**Description:** Get all clubs with pagination

**Request Params:**

- `page?` — Vị trí trang hiện tại (Mặc định 1)
- `size?` — Số lượng club hiện trên 1 trang (Mặc định 10)
- `keyword?` — Từ khóa tìm kiếm theo name hoặc intro
- `sortBy?` — sort theo các tên cột response đưa ra ( xem ở dưới response )
- `direction?` — asc | desc ( Theo thứ tự tăng / giảm dần )

- **Response Body:**
- Example : `http://localhost:8080/clubs?page=1&size=10&keyword=W&sortBy=name&direction=asc`
- **200 SUCCESS:**

```json
{}
```

---
