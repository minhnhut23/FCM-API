# FCM-API Member Service

---

## Base URL

`http://localhost:8080`

---

## Endpoints

### 1. Get all members

**GET** `/clubs/{clubId}/members` (`http://localhost:8080/clubs/{clubId}/members`)

**Description:** Lấy toàn bộ thành viên clb

**Request Params:**

- `status?` — Trạng thái member: ( DRAFT, PENDING, ACTIVE, OUT )
- `page?` — Vị trí trang hiện tại (Mặc định 1)
- `size?` — Số lượng club hiện trên 1 trang (Mặc định 10)
- `keyword?` — Từ khóa tìm kiếm theo name hoặc intro
- `sortBy?` — sort theo các tên cột response đưa ra ( xem ở dưới response )
- `sortDir?` — asc | desc ( Theo thứ tự tăng / giảm dần )

**Response Body:**

- Example : `http://localhost:8080/clubs/3e062279-5d59-474d-a477-8e2101f7d048/members?keyword=A&page=1&size=5&sortBy=name&sortDir=desc`
- **200 SUCCESS:**

```json
{
  "content": [
    {
      "id": "b86309e0-bd40-4087-84e0-72fd07239603",
      "userId": "d5291fd0-ff09-4d04-a77b-0fb281695cd5",
      "name": "Tran Thanh Thanh",
      "code": "CE0008",
      "clubRole": "member",
      "status": "ACTIVE",
      "createdAt": "2025-11-18T11:47:39.036611"
    },
    {
      "id": "973aa2ab-46e9-4091-835e-a96c62735e47",
      "userId": "f47a7ec1-dc0a-4d10-b613-c78d9c875d6c",
      "name": "Tran Minh Nhut",
      "code": "ADMIN001",
      "clubRole": "member",
      "status": "ACTIVE",
      "createdAt": "2025-11-18T12:19:15.810453"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 5,
    "sort": [
      {
        "direction": "DESC",
        "property": "name",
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
  "totalElements": 2,
  "last": false,
  "totalPages": 2,
  "numberOfElements": 2,
  "first": true,
  "size": 5,
  "number": 0,
  "sort": [
    {
      "direction": "DESC",
      "property": "name",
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

### 2. Join club

**POST** `/clubs/{clubId}/members/join` (`http://localhost:8080/clubs/...id.../members/join`)

**Description:** Đăng kí tham gia clbclb

**Response Body:**

- Example: `http://localhost:8080/clubs/b2d6a40e-31d5-4454-b15e-dd86f621e750/members/join`
- **200 SUCCESS:**

```json
{
  "message": "You have successfully joined the club."
}
```

---

### 3. Cancel join club

**DELETE** `/clubs/{clubId}/members/cancel` (`http://localhost:8080/clubs/...id.../members/cancel`)

**Description:** Hủy đăng kí tham gia clb

**Response Body:**

- Example: `http://localhost:8080/clubs/b2d6a40e-31d5-4454-b15e-dd86f621e750/members/cancel`
- **200 SUCCESS:**

```json
{
  "message": "Your join request has been cancelled."
}
```

---

### 4. Accept member request (PRESIDENT)

**PUT** `/clubs/{clubId}/members/{memberId}/accept` (`http://localhost:8080/clubs/...clubid.../members/...memberid.../accept`)

**Description:** PRESIDENT duyệt member vào clb

**Response Body:**

- Example: `http://localhost:8080/clubs/b2d6a40e-31d5-4454-b15e-dd86f621e750/members/15bfc193-f123-451e-95e3-6c2332cc0912/accept`
- **200 SUCCESS:**

```json
{
  "message": "Member accepted successfully",
  "status": "ACTIVE",
  "memberId": "15bfc193-f123-451e-95e3-6c2332cc0912"
}
```

---

### 5. Reject member request (PRESIDENT)

**PUT** `/clubs/{clubId}/members/{memberId}/reject` (`http://localhost:8080/clubs/...clubid.../members/...memberid.../reject`)

**Description:** PRESIDENT không duyệt member vào clb

**Response Body:**

- Example: `http://localhost:8080/clubs/b2d6a40e-31d5-4454-b15e-dd86f621e750/members/5946fd36-d673-42c9-98e0-15fcd5e296b6/reject`
- **200 SUCCESS:**

```json
{
  "message": "Member rejected successfully",
  "status": "REJECTED",
  "memberId": "5946fd36-d673-42c9-98e0-15fcd5e296b6"
}
```

---

### 6. Kick member

**PUT** `/clubs/{club_id}/members/{member_id}/kick` (`http://localhost:8080/clubs/...clubid.../members/...memid.../kick`)

**Description:** PRESIDENT kick member ra khỏi clb

**Response Body:**

- Example: `http://localhost:8080/clubs/b2d6a40e-31d5-4454-b15e-dd86f621e750/members/5946fd36-d673-42c9-98e0-15fcd5e296b6/kick`
- **200 SUCCESS:**

```json
{
  "message": "Member kicked successfully",
  "member": {
    "id": "5946fd36-d673-42c9-98e0-15fcd5e296b6",
    "userId": "f47a7ec1-dc0a-4d10-b613-c78d9c875d6c",
    "name": "Tran Minh Nhut",
    "code": "ADMIN001",
    "clubRole": "member",
    "status": "OUT",
    "createdAt": "2025-11-21T12:23:34.814006"
  },
  "reason": null,
  "kickedById": "f8c4cea0-f0c1-4ef1-9c24-3734c2fe4fe3"
}
```

---

### 7. Clean OUT member

**PUT** `/clubs/{club_id}/members/cleanup-out-members` (`http://localhost:8080/clubs/...clubid.../cleanup-out-members`)

**Description:** dọn các thành viên ở status OUT

**Response Body:**

- Example: `http://localhost:8080/clubs/b2d6a40e-31d5-4454-b15e-dd86f621e750/members/cleanup-out-members`
- **200 SUCCESS:**

```json
{
  "message": "Member kicked successfully",
  "member": {
    "id": "5946fd36-d673-42c9-98e0-15fcd5e296b6",
    "userId": "f47a7ec1-dc0a-4d10-b613-c78d9c875d6c",
    "name": "Tran Minh Nhut",
    "code": "ADMIN001",
    "clubRole": "member",
    "status": "OUT",
    "createdAt": "2025-11-21T12:23:34.814006"
  },
  "reason": null,
  "kickedById": "f8c4cea0-f0c1-4ef1-9c24-3734c2fe4fe3"
}
```
