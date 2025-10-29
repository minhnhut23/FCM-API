# FCM-API Club Service

---

## Base URL

`http://localhost:8080/clubs`

---

## Endpoints

### 1. Create Club

**GET** `/`

**Description:** Get all clubs with pagination

**Request Params:**

- `page?` (integer, default=1) — Page number
- `size?` (integer, default=10) — Number of clubs per page

**Response Body:**

**200 SUCCESS:**

```json
{
  "content": [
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
  ],
  "pageable": {
    "pageNumber": 1,
    "pageSize": 10,
    "sort": {
      "sorted": false,
      "unsorted": true,
      "empty": true
    },
    "offset": 0,
    "paged": true,
    "unpaged": false
  },
  "last": true,
  "totalPages": 1,
  "totalElements": 1,
  "first": true,
  "numberOfElements": 1,
  "size": 10,
  "number": 0,
  "sort": {
    "sorted": false,
    "unsorted": true,
    "empty": true
  },
  "empty": false
}
```

**500 INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "Failed to get clubs: <error_message>"
}
```

---

### 2. Edit Club's Proposals

**GET** `/`

**Description:** Get all clubs with pagination

**Request Params:**

- `page?` (integer, default=1) — Page number
- `size?` (integer, default=10) — Number of clubs per page

**Response Body:**

**200 SUCCESS:**

```json
{
  "content": [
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
  ],
  "pageable": {
    "pageNumber": 1,
    "pageSize": 10,
    "sort": {
      "sorted": false,
      "unsorted": true,
      "empty": true
    },
    "offset": 0,
    "paged": true,
    "unpaged": false
  },
  "last": true,
  "totalPages": 1,
  "totalElements": 1,
  "first": true,
  "numberOfElements": 1,
  "size": 10,
  "number": 0,
  "sort": {
    "sorted": false,
    "unsorted": true,
    "empty": true
  },
  "empty": false
}
```

**500 INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "Failed to get clubs: <error_message>"
}
```

---

### 3. Cancel Create Club

**GET** `/`

**Description:** Get all clubs with pagination

**Request Params:**

- `page?` (integer, default=1) — Page number
- `size?` (integer, default=10) — Number of clubs per page

**Response Body:**

**200 SUCCESS:**

```json
{
  "content": [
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
  ],
  "pageable": {
    "pageNumber": 1,
    "pageSize": 10,
    "sort": {
      "sorted": false,
      "unsorted": true,
      "empty": true
    },
    "offset": 0,
    "paged": true,
    "unpaged": false
  },
  "last": true,
  "totalPages": 1,
  "totalElements": 1,
  "first": true,
  "numberOfElements": 1,
  "size": 10,
  "number": 0,
  "sort": {
    "sorted": false,
    "unsorted": true,
    "empty": true
  },
  "empty": false
}
```

**500 INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "Failed to get clubs: <error_message>"
}
```

---

### 4. Get All Clubs's Proposals

**GET** `/api/clubs/{id}`

**Description:** Get detailed information of a specific club by UUID

**Request Param:**

- `id` (UUID) — Club ID

**Response Body:**

**200 SUCCESS:**

```json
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
```

**404 NOT_FOUND:**

```json
{
  "msg": "Club not found with id: <id>"
}
```

**500 INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "Failed to get club introduction: <error_message>"
}
```

---

### 5. Get Clubs's Proposal Detail

**PUT** `/api/clubs/{id}`

**Description:** Update a club's information

**Request Param:**

- `id` (UUID) — Club ID

**Request Body:**

```json
{
  "name": "Chess Club",
  "introduction": "Updated description",
  "status": "ACTIVE",
  "numberOfMember": 30,
  "avatarURL": "https://example.com/avatar.png",
  "backgroundURL": "https://example.com/background.png"
}
```

**Response Body:**

**200 SUCCESS:**

```json
{
  "id": "e7b1c6c0-3f0d-4c8a-ae0f-123456789abc",
  "name": "Chess Club",
  "introduction": "Updated description",
  "status": "ACTIVE",
  "numberOfMember": 30,
  "avatarURL": "https://example.com/avatar.png",
  "backgroundURL": "https://example.com/background.png",
  "createdAt": "2025-08-21T16:00:00",
  "updatedAt": "2025-08-21T16:30:00"
}
```

**400 BAD_REQUEST:**

```json
{
  "msg": "Invalid request: <error_message>"
}
```

**404 NOT_FOUND:**

```json
{
  "msg": "Club not found to update: <id>"
}
```

**500 INTERNAL_SERVER_ERROR:**

```json
{
  "msg": "Failed to update club: <error_message>"
}
```

---

### 6. Approve Club's Proposal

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

### 7. Reject Club's Proposal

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
