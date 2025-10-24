# FCM-API Club Service

---

## Base URL

`http://localhost:8080/clubs`

---

## Endpoints

### 1. Follow clubs

**GET** `/api/clubs/search`

**Description:** Search clubs by keyword in name

**Request Params:**

- `keyword` (string) — Search term

**Response Body:**

**200 SUCCESS:**

```json
[
  {
    "id": "e7b1c6c0-3f0d-4c8a-ae0f-123456789abc",
    "name": "Chess Club",
    "introduction": "A club for chess enthusiasts",
    "status": "ACTIVE",
    "numberOfMember": 25,
    "avatarURL": "https://example.com/avatar.png",
    "backgroundURL": "https://example.com/background.png",
    "createdAt": "2025-08-21T16:00:00",
    "updatedAt": "2025-08-21T16:00:00"
  }
]
```

**500 INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "Failed to search clubs: <error_message>"
}
```

### 2. Unfollow clubs

**GET** `/api/clubs/search`

**Description:** Search clubs by keyword in name

**Request Params:**

- `keyword` (string) — Search term

**Response Body:**

**200 SUCCESS:**

```json
[
  {
    "id": "e7b1c6c0-3f0d-4c8a-ae0f-123456789abc",
    "name": "Chess Club",
    "introduction": "A club for chess enthusiasts",
    "status": "ACTIVE",
    "numberOfMember": 25,
    "avatarURL": "https://example.com/avatar.png",
    "backgroundURL": "https://example.com/background.png",
    "createdAt": "2025-08-21T16:00:00",
    "updatedAt": "2025-08-21T16:00:00"
  }
]
```

**500 INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "Failed to search clubs: <error_message>"
}
```

### 3. Get club's followers

**GET** `/api/clubs/search`

**Description:** Search clubs by keyword in name

**Request Params:**

- `keyword` (string) — Search term

**Response Body:**

**200 SUCCESS:**

```json
[
  {
    "id": "e7b1c6c0-3f0d-4c8a-ae0f-123456789abc",
    "name": "Chess Club",
    "introduction": "A club for chess enthusiasts",
    "status": "ACTIVE",
    "numberOfMember": 25,
    "avatarURL": "https://example.com/avatar.png",
    "backgroundURL": "https://example.com/background.png",
    "createdAt": "2025-08-21T16:00:00",
    "updatedAt": "2025-08-21T16:00:00"
  }
]
```

**500 INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "Failed to search clubs: <error_message>"
}
```

### 4. Get user's followed clubs

**GET** `/api/clubs/search`

**Description:** Search clubs by keyword in name

**Request Params:**

- `keyword` (string) — Search term

**Response Body:**

**200 SUCCESS:**

```json
[
  {
    "id": "e7b1c6c0-3f0d-4c8a-ae0f-123456789abc",
    "name": "Chess Club",
    "introduction": "A club for chess enthusiasts",
    "status": "ACTIVE",
    "numberOfMember": 25,
    "avatarURL": "https://example.com/avatar.png",
    "backgroundURL": "https://example.com/background.png",
    "createdAt": "2025-08-21T16:00:00",
    "updatedAt": "2025-08-21T16:00:00"
  }
]
```

**500 INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "Failed to search clubs: <error_message>"
}
```
