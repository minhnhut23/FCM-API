# FCM-API Create Club Service

---

## Base URL

`http://localhost:8080`

---

## Endpoints

---

### 1. Create Club Proposal

<details>
<summary><strong>Chi tiết</strong></summary>

**POST** `/create-club` (`http://localhost:8080/create-club`)

**Description:** Tạo yêu cầu thành lập CLB mới. Hỗ trợ upload file avatar, rule, plan nếu có.

**Request Body:** (Sử dụng `form-data` để upload file)

- `name` — Tên club
- `introduction` — Mô tả club
- `purpose` — Lí do tạo clb
- `ruleText` — Rule dạng text (Cần có hoặc text ở đây, hoặc file tên Rule ở dưới)
- `membersJson` — JSON danh sách thành viên draft
- `files[]` — Files rule/plan ( Yêu cầu có file tên bao gồm 'Rule' và file tên 'Plan' - ex: MyClubRuleA.pdf, MyPlanForClub.doc)
- `avatarFile` — Ảnh avatar (tuỳ chọn) ( <100mb)
- `ruleFile` — File rule (tuỳ chọn) ( <100mb)
- `planFile` — File Plan avatar (tuỳ chọn) ( <100mb)
- `signatureFile` — File chữ ký (nếu có)
**Response Body (200 SUCCESS):**

```json
{
  "id": "3e062279-5d59-474d-a477-8e2101f7d048",
  "name": "F-JPC",
  "introduction": "Wibu ye yeah",
  "purpose": "Wibu ye yeah",
  "rule": "abc\ndef",
  "avatarUrl": "https://res.cloudinary.com/demo/image/upload/avatar.png",
  "status": "DRAFT",
  "founderId": "uuid-founder-1234",
  "clubId": "uuid-club-5678",
  "members": [
    {
      "userId": "uuid-1",
      "roleId": "uuid-role-1",
      "status": "PENDING"
    }
  ],
  "documents": [
    {
      "fileName": "rule.txt",
      "fileURL": "https://res.cloudinary.com/demo/image/upload/rule.txt",
      "type": "RULE"
    },
    {
      "fileName": "plan.pdf",
      "fileURL": "https://res.cloudinary.com/demo/image/upload/plan.pdf",
      "type": "PLAN"
    }
  ],
  "createdAt": "2025-11-20T12:00:00",
  "updatedAt": "2025-11-20T12:10:00"
}
```

</details>

---

### 2. Get Club Proposal by ID

<details>
<summary><strong>Chi tiết</strong></summary>

**GET** `/clubs/create/{id}` (`http://localhost:8080/clubs/create/{id}`)

**Description:** Lấy thông tin chi tiết của một đề xuất thành lập CLB theo ID.

**Path Parameters:**

- `id` — UUID của proposal

**Response Body (200 SUCCESS):**

```json
{
  "id": "3e062279-5d59-474d-a477-8e2101f7d048",
  "name": "F-JPC",
  "introduction": "Wibu ye yeah",
  "avatarUrl": "https://res.cloudinary.com/demo/image/upload/avatar.png",
  "status": "DRAFT",
  "documents": [
    {
      "fileName": "rule.txt",
      "fileURL": "https://res.cloudinary.com/demo/image/upload/rule.txt",
      "type": "RULE"
    },
    {
      "fileName": "plan.pdf",
      "fileURL": "https://res.cloudinary.com/demo/image/upload/plan.pdf",
      "type": "PLAN"
    }
  ],
  "draftMembers": [
    {
      "userId": "uuid-1",
      "roleId": "uuid-role-1"
    }
  ],
  "createdAt": "2025-11-20T12:00:00"
}
```

</details>

---

### 3. Get All Club Proposals

<details>
<summary><strong>Chi tiết</strong></summary>

**GET** `/clubs/create` (`http://localhost:8080/clubs/create`)

**Description:** Lấy danh sách tất cả các proposal tạo CLB.

**Response Body (200 SUCCESS):**

```json
[
  {
    "id": "3e062279-5d59-474d-a477-8e2101f7d048",
    "name": "F-JPC",
    "introduction": "Wibu ye yeah",
    "rule": "abc\ndef",
    "avatarUrl": "https://res.cloudinary.com/demo/image/upload/avatar.png",
    "status": "DRAFT",
    "founderId": "uuid-founder-1234",
    "clubId": "uuid-club-5678",
    "members": [
      {
        "userId": "uuid-1",
        "roleId": "uuid-role-1",
        "status": "PENDING"
      }
    ],
    "documents": [
      {
        "fileName": "rule.txt",
        "fileURL": "https://res.cloudinary.com/demo/image/upload/rule.txt",
        "type": "RULE"
      },
      {
        "fileName": "plan.pdf",
        "fileURL": "https://res.cloudinary.com/demo/image/upload/plan.pdf",
        "type": "PLAN"
      }
    ],
    "createdAt": "2025-11-20T12:00:00",
    "updatedAt": "2025-11-20T12:10:00"
  }
]
```

</details>

---

### 4. Approve Club Proposal

<details>
<summary><strong>Chi tiết</strong></summary>

**PUT** `/clubs/create/{id}/approve`  
_(http://localhost:8080/clubs/create/{id}/approve)_

**Description:**  
Admin duyệt proposal. Status đổi sang **ACCEPTED** và club tương ứng thành **ACTIVE**.

**Path Parameters:**

- `id` — UUID của proposal

**Headers:**

- Authorization — Bearer token (admin)

**Response Body (200 SUCCESS):**

```json
{
  "id": "3e062279-5d59-474d-a477-8e2101f7d048",
  "name": "F-JPC",
  "introduction": "Wibu ye yeah",
  "rule": "abc\ndef",
  "avatarUrl": "https://res.cloudinary.com/demo/image/upload/avatar.png",
  "status": "ACCEPTED",
  "founderId": "uuid-founder-1234",
  "clubId": "uuid-club-5678",
  "members": [
    {
      "userId": "uuid-1",
      "roleId": "uuid-role-1",
      "status": "ACTIVE"
    }
  ],
  "documents": [
    {
      "fileName": "rule.txt",
      "fileURL": "https://res.cloudinary.com/demo/image/upload/rule.txt",
      "type": "RULE"
    },
    {
      "fileName": "plan.pdf",
      "fileURL": "https://res.cloudinary.com/demo/image/upload/plan.pdf",
      "type": "PLAN"
    }
  ],
  "createdAt": "2025-11-20T12:00:00",
  "updatedAt": "2025-11-20T12:10:00"
}
```

</details>

---

### 5. Reject Club Proposal

<details>
<summary><strong>Chi tiết</strong></summary>

**PUT** `/clubs/create/{id}/reject`  
_(http://localhost:8080/clubs/create/{id}/reject)_

**Description:**  
Admin từ chối proposal. Status chuyển thành **REJECTED**.

**Path Parameters:**

- `id` — UUID

**Headers:**

- Authorization — Bearer token (admin)

**Response Body (200 SUCCESS):**

```json
{
  "id": "3e062279-5d59-474d-a477-8e2101f7d048",
  "name": "F-JPC",
  "introduction": "Wibu ye yeah",
  "rule": "abc\ndef",
  "avatarUrl": "https://res.cloudinary.com/demo/image/upload/avatar.png",
  "status": "REJECTED",
  "founderId": "uuid-founder-1234",
  "clubId": null,
  "members": [],
  "documents": [],
  "createdAt": "2025-11-20T12:00:00",
  "updatedAt": "2025-11-20T12:15:00"
}
```

</details>

---

### 6. Cancel Club Proposal

<details>
<summary><strong>Chi tiết</strong></summary>

**DELETE** `/clubs/create/{id}`  
_(http://localhost:8080/clubs/create/{id})_

**Description:**  
Founder hoặc admin huỷ proposal — xoá hoàn toàn.

**Path Parameters:**

- `id` — UUID proposal

**Headers:**

- Authorization — Bearer token

**Response Body (204 NO CONTENT):**

```
<empty>
```

</details>
