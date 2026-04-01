# FCM-API Club Role Service

---

## Base URL

`http://localhost:8080`

---

## Endpoints

### 1. Get all club roles

**GET** `/clubs/roles` (`http://localhost:8080/clubs/roles`)

**Description:** Get all clubs roles

- **Response Body:**
- Example : `http://localhost:8080/clubs/roles`

- **200 SUCCESS:**

```json
[
  {
    "id": "212e38e6-837c-4112-8db8-1c7b494c49bb",
    "name": "president",
    "createdAt": "2025-11-18T11:47:38.442443",
    "updatedAt": "2025-11-18T11:47:38.442496"
  },
  {
    "id": "87a35cb7-c739-4c1c-ad8c-04a0be52a0ca",
    "name": "vice_President",
    "createdAt": "2025-11-18T11:47:38.462925",
    "updatedAt": "2025-11-18T11:47:38.462953"
  },
  {
    "id": "172b4ce4-f014-48e3-91fd-fd9805aae2c0",
    "name": "treasurer",
    "createdAt": "2025-11-18T11:47:38.468458",
    "updatedAt": "2025-11-18T11:47:38.468486"
  },
  {
    "id": "b97218a2-d823-44c2-a122-1f4f211d332c",
    "name": "member",
    "createdAt": "2025-11-18T11:47:38.474431",
    "updatedAt": "2025-11-18T11:47:38.47446"
  }
]
```

---

### 2. Get club role detail

**GET** `/clubs/roles/{id}` (`http://localhost:8080/clubs/roles/id...`)

**Description:** Lấy chi tiết 1 role

**Response Body:**

- Example: `http://localhost:8080/clubs/roles/212e38e6-837c-4112-8db8-1c7b494c49bb`
- **200 SUCCESS:**

```json
{
  "id": "212e38e6-837c-4112-8db8-1c7b494c49bb",
  "name": "president",
  "createdAt": "2025-11-18T11:47:38.442443",
  "updatedAt": "2025-11-18T11:47:38.442496"
}
```

---
