# FCM-API Event Service

---

## Base URL

`http://localhost:8080`

---

## Endpoints

### 1. Get all events

**GET** `/events` (`http://localhost:8080/events`)

**Description:** Get all events with pagination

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
{
    "content": [
        {
            "id": "3e062279-5d59-474d-a477-8e2101f7d048",
            "name": "F-JPC",
            "introduction": "Wibu ye yeah",
            "avatarUrl": null,
            "backgroundUrl": null,
            "status": "ACTIVE", (gồm: DRAFT, TRIAL, ACTIVE, REJECTED, DELETED - User chỉ hiện mỗi ACTIVE, admin thấy đc hết)
            "numberOfMember": 9,
            "numberOfFollowers": 0,
            "createdAt": "2025-11-18T11:47:38.946102",
            "joinedStatus": "ACTIVE" (gồm: PENDING, ACTIVE, NONE - User không đăng nhập mặc định NONE)
        }
    ],
    "pageable": {
        "pageNumber": 0,
        "pageSize": 10,
        "sort": [
            {
                "direction": "ASC",
                "property": "name",
                "ignoreCase": false,
                "nullHandling": "NATIVE",
                "descending": false,
                "ascending": true
            }
        ],
        "offset": 0,
        "unpaged": false,
        "paged": true
    },
    "last": true,
    "totalPages": 1,
    "totalElements": 1,
    "numberOfElements": 1,
    "first": true,
    "size": 10,
    "number": 0,
    "sort": [
        {
            "direction": "ASC",
            "property": "name",
            "ignoreCase": false,
            "nullHandling": "NATIVE",
            "descending": false,
            "ascending": true
        }
    ],
    "empty": false
}
```

---

### 2. Get club detail

**GET** `/clubs/{id}` (`http://localhost:8080/clubs/id`)

**Description:** Get detailed information of a specific club by UUID

**Response Body:**

- Example: `http://localhost:8080/clubs/e7306fd0-72e1-4448-b0e2-6`
- **200 SUCCESS:**

```json
{{
    "id": "e7306fd0-72e1-4448-b0e2-607f8ce050ad",
    "name": "F-Art",
    "introduction": "cook comm",
    "avatarUrl": null,
    "backgroundUrl": null,
    "status": "ACTIVE", (gồm: DRAFT, TRIAL, ACTIVE, REJECTED, DELETED - User chỉ hiện mỗi ACTIVE, admin thấy đc hết)
    "numberOfMember": 8,
    "numberOfFollowers": 0,
    "createdAt": "2025-11-18T11:47:38.771581",
    "joinedStatus": "NONE" (gồm: PENDING, ACTIVE, NONE - User không đăng nhập mặc định NONE)
}
```

---

### 3. Update club

**PUT** `/clubs/{id}` (`http://localhost:8080/clubs/id`)

**Description:** Update a club's information

**Request Body:** (Sử dụng Body -> form-data vì cần gắn File)

- name: New Name,
- introduction: Updated description,
- rule: abc\ndef, ( chuyển từ text về json vì nó chỉ nhận TEXT
- avatarUrl: avatar.png,
- backgroundUrl: background.png

**Response Body:**

- **200 SUCCESS:**

```json
{
  "id": "3e062279-5d59-474d-a477-8e2101f7d048",
  "name": "NEW NAME",
  "introduction": "Wibu ye yeah",
  "avatarUrl": null,
  "backgroundUrl": null,
  "status": "ACTIVE",
  "numberOfMember": 9,
  "numberOfFollowers": 0,
  "createdAt": "2025-11-18T11:47:38.946102",
  "joinedStatus": null
}
```

---

### 4. Search club

**GET** `/clubs/search`

**Description:** Search clubs by keyword in name

**Request Params:**

- `keyword` — Từ khóa tìm theo name và intro

**Response Body:**
-Example: `http://localhost:8080/clubs/search?keyword=Nh`
**200 SUCCESS:**

```json
[
  {
    "id": "3e062279-5d59-474d-a477-8e2101f7d048",
    "name": "CLB Nhật Bản",
    "introduction": "Wibu ye yeah",
    "status": "ACTIVE",
    "numberOfMember": 9,
    "numberOfFollower": 0,
    "avatarURL": null,
    "backgroundURL": null
  }
]
```

---

### 5. Delete club

**DELETE** `/clubs/{id}` (`http://localhost:8080/clubs/id`)

**Description:** Admin delete clubs ( set status to DELETED )

**Response Body:**
-Example: `http://localhost:8080/clubs/3e062279-5d59-474d-a477-8e2101f7d048`
**200 SUCCESS:**

```json
[
  {
    "id": "3e062279-5d59-474d-a477-8e2101f7d048",
    "name": "CLB Nhật Bản",
    "introduction": "Wibu ye yeah",
    "status": "DELETED",
    "numberOfMember": 9,
    "numberOfFollower": 0,
    "avatarURL": null,
    "backgroundURL": null
  }
]
```

---

### 6. My club

**GET** `/clubs/my` (`http://localhost:8080/clubs/my`)

**Description:** Lấy danh sách clb người đăng nhập tham gia

**Response Body:**
-Example: `http://localhost:8080/clubs/my`

**200 SUCCESS:**

```json
[
  {
    "id": "b2d6a40e-31d5-4454-b15e-dd86f621e750",
    "name": "F-JPC",
    "introduction": "Wibu ye yeah",
    "avatarUrl": null,
    "backgroundUrl": null,
    "status": "ACTIVE",
    "numberOfMember": 8,
    "numberOfFollowers": 0,
    "createdAt": "2025-11-20T13:38:58.635985",
    "joinedStatus": "ACTIVE"
  },
  {
    "id": "b0a98eb6-f3b8-4d37-8d0b-57b03bcef78f",
    "name": "CLB Mihoyo",
    "introduction": "Clb dành cho những chơi game gacha nghiện ngập",
    "avatarUrl": "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1763813470/clubs/zk35mwp7iqdilgy9as7y.jpg",
    "backgroundUrl": null,
    "status": "ACTIVE",
    "numberOfMember": 2,
    "numberOfFollowers": 0,
    "createdAt": "2025-11-22T12:11:11.376156",
    "joinedStatus": "ACTIVE"
  }
]
```

---

### 7. My managed club

**GET** `/clubs/my-managed` (`http://localhost:8080/clubs/my-managed`)

**Description:** Lấy danh sách clb người đăng nhập là quản trị viên ( trưởng clb, phó clb, thủ quỹ )

**Response Body:**
-Example: `http://localhost:8080/clubs/my-managed`

**200 SUCCESS:**

```json
[
  {
    "id": "b2d6a40e-31d5-4454-b15e-dd86f621e750",
    "name": "F-JPC",
    "introduction": "Wibu ye yeah",
    "avatarUrl": null,
    "backgroundUrl": null,
    "status": "ACTIVE",
    "numberOfMember": 8,
    "numberOfFollowers": 0,
    "createdAt": "2025-11-20T13:38:58.635985",
    "joinedStatus": "ACTIVE"
  }
]
```
