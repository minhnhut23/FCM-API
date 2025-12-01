# FCM-API Leave clubs Service

---

## Base URL

`http://localhost:8080`

---

## Endpoints

### 1. Create leave club form

**POST** `/clubs/{clubId}/leave-clubs` (`http://localhost:8080/clubs/.......{clubId}....../leave-clubs`)

**Description:** Tạo đơn rời clb

**Response Body:**

- Example : `http://localhost:8080/clubs/b0a98eb6-f3b8-4d37-8d0b-57b03bcef78f/leave-clubs`

- **200 SUCCESS:**

```json
{
  "id": "31826226-2366-4092-a90d-54f66b743127",
  "memberId": "25981694-b65f-49b8-90ca-e69ee1e71a14",
  "clubId": "b0a98eb6-f3b8-4d37-8d0b-57b03bcef78f",
  "reason": "abc",
  "status": "PENDING",
  "processedBy": null,
  "createdAt": "2025-11-27T08:51:24.712135294",
  "updatedAt": null
}
```

---

### 2. Get all leave requests

**GET** `/clubs/{clubId}/leave-clubs` (`http://localhost:8080/clubs/...{clubId}.../leave-clubs`)

**Description:**: Lấy danh sách đơn xin rời clb

**Response Body:**

- Example: `http://localhost:8080/clubs/b0a98eb6-f3b8-4d37-8d0b-57b03bcef78f/leave-clubs`

- **200 SUCCESS:**

```json
{
  "content": [
    {
      "id": "31826226-2366-4092-a90d-54f66b743127",
      "memberId": "25981694-b65f-49b8-90ca-e69ee1e71a14",
      "clubId": "b0a98eb6-f3b8-4d37-8d0b-57b03bcef78f",
      "reason": "abc",
      "status": "PENDING",
      "processedBy": null,
      "createdAt": "2025-11-27T08:51:24.719381",
      "updatedAt": "2025-11-27T08:51:24.719447"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "sort": [
      {
        "direction": "DESC",
        "property": "createdAt",
        "ignoreCase": false,
        "nullHandling": "NATIVE",
        "ascending": false,
        "descending": true
      }
    ],
    "offset": 0,
    "unpaged": false,
    "paged": true
  },
  "totalPages": 1,
  "last": true,
  "totalElements": 1,
  "numberOfElements": 1,
  "first": true,
  "size": 20,
  "number": 0,
  "sort": [
    {
      "direction": "DESC",
      "property": "createdAt",
      "ignoreCase": false,
      "nullHandling": "NATIVE",
      "ascending": false,
      "descending": true
    }
  ],
  "empty": false
}
```

---

### 3. Get detail 1 leave request

**GET** `/clubs/{clubId}/leave-clubs/{requestId}` (`http://localhost:8080/clubs/...{clubId}.../leave-clubs/...{requestId}...`)

**Description:** Lấy chi tiết thông tin của 1 đơn rời clb

**Response Body:**

- Example: `http://localhost:8080/clubs/...clubId.../leave-clubs/...requestId...`

- **200 SUCCESS:**

```json
{
  "id": "31826226-2366-4092-a90d-54f66b743127",
  "memberId": "25981694-b65f-49b8-90ca-e69ee1e71a14",
  "clubId": "b0a98eb6-f3b8-4d37-8d0b-57b03bcef78f",
  "reason": "abc",
  "status": "PENDING",
  "processedBy": null,
  "createdAt": "2025-11-27T08:51:24.719381",
  "updatedAt": "2025-11-27T08:51:24.719447"
}
```

---

#### 4.Cancel leave request

**DELETE** `/clubs/{clubId}/leave-clubs/{requestId}` (`http://localhost:8080/clubs/...{clubId}.../leave-clubs/...{requestId}...`)

**Description:** Hủy gửi đơn rời

**Response Body:**

- Example: `http://localhost:8080/clubs/...clubId.../leave-clubs/...requestId...`

- **200 SUCCESS:**

```json
{
  "Leave request canceled successfully"
}
```

---

#### 5.Aprrove leave request

**DELETE** `/clubs/{clubId}/leave-clubs/{requestId}/approve`
(`http://localhost:8080/clubs/...{clubId}.../leave-clubs/...{requestId}...aprrove`)

**Description:** PRESIDENT duyệt đơn rời clb

**Response Body:**

- Example: `http://localhost:8080/clubs/...clubId.../leave-clubs/...requestId.../approve`

- **200 SUCCESS:**

```json
{
  "id": "b033da40-efe0-40c0-8f10-4b67d0ef29bb",
  "memberId": "25981694-b65f-49b8-90ca-e69ee1e71a14",
  "clubId": "b0a98eb6-f3b8-4d37-8d0b-57b03bcef78f",
  "reason": "abc",
  "status": "APPROVED",
  "processedBy": "f47a7ec1-dc0a-4d10-b613-c78d9c875d6c",
  "createdAt": "2025-11-27T09:19:35.523398",
  "updatedAt": "2025-11-27T09:19:35.523842"
}
```

---

#### 6.Reject leave request

**DELETE** `/clubs/{clubId}/leave-clubs/{requestId}/approve`
(`http://localhost:8080/clubs/...{clubId}.../leave-clubs/...{requestId}...aprrove`)

**Description:** PRESIDENT hủy đơn rời clb

**Response Body:**

- Example: `http://localhost:8080/clubs/...clubId.../leave-clubs/...requestId.../approve`

- **200 SUCCESS:**

```json
{
  "id": "b033da40-efe0-40c0-8f10-4b67d0ef29bb",
  "memberId": "25981694-b65f-49b8-90ca-e69ee1e71a14",
  "clubId": "b0a98eb6-f3b8-4d37-8d0b-57b03bcef78f",
  "reason": "abc",
  "status": "REJECT",
  "processedBy": "f47a7ec1-dc0a-4d10-b613-c78d9c875d6c",
  "createdAt": "2025-11-27T09:19:35.523398",
  "updatedAt": "2025-11-27T09:19:35.523842"
}
```
