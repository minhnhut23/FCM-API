# FCM-API Member Service

---

## Base URL

`http://localhost:8080/api/clubs/{clubId}/members`

---

## Endpoints

### 1. Get members by club

**GET** `/api/clubs/{clubId}/members`

**Description:** List all members of a specific club

**200 SUCCESS:** Returns list of `MemberResponse`

```json
[
  {
    "id": "123e4567-e89b-12d3-a456-426614174000",
    "name": "Tran Minh Nhut",
    "code": "ADMIN001",
    "email": "minhnhut23.work@gmail.com",
    "status": "ACTIVE",
    "roleName": "Leader"
  }
]
```

**500 INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "Failed to get club members: <error_message>"
}
```

---

### 2. Join club

**POST** `/api/clubs/{clubId}/members/join`

**Description:** Authenticated user joins the club

**201 CREATED:** No content

**400 BAD_REQUEST / 500 INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "Register failed: <error_message>"
}
```

---

### 3. Cancel join request

**DELETE** `/api/clubs/{clubId}/members/cancel?clubId=...`

**Description:** Authenticated user cancels their join request

**204 NO_CONTENT** — Success

**404 NOT_FOUND / 500 INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "User not found in club."
}
```

---

### 4. Accept member

**PUT** `/api/clubs/{clubId}/members/{memberId}/accept`

**Description:** Accept a member to the club

**200 SUCCESS:**

```json
"Member accepted successfully"
```

**404 NOT_FOUND / 500 INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "Accept failed: <error_message>"
}
```

---

### 5. Reject member

**PUT** `/api/clubs/{clubId}/members/{memberId}/reject`

**Description:** Reject a member request

**200 SUCCESS:**

```json
"Member rejected successfully"
```

**404 NOT_FOUND / 500_INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "Reject failed: <error_message>"
}
```

---

### 6. Update member role

**PUT** `/api/clubs/{clubId}/members/{memberId}/role?newClubRoleId=...`

**Description:** Update the role of a member in the club

**200 SUCCESS** — No content

**404 NOT_FOUND / 500 INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "Update failed: <error_message>"
}
```
