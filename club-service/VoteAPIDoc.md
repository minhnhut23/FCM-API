# FCM-API Club Service

---

## Base URL

`http://localhost:8080`

---

## Endpoints

### 1. Vote

#### **1.1 Create Vote**

**POST** `/clubs/{clubId}/votes`

**Description:** Create Vote

**Path Variable:**

- clubId=3f9d9d2c-1234-4f5b-9876-abcdef123456

- Ex: /clubs/3f9d9d2c-1234-4f5b-9876-abcdef123456/votes

**Request Body:**

```json
{
  "name": "Vote for Club President",
  "isElection": true,
  "options": []
}
```

```json
{
  "name": "Vote for Club President",
  "isElection": false,
  "options": [
    { "name": "A" },
    { "name": "B" },
    { "name": "C" }
  ]
}
```

**Response Body:**

**200 SUCCESS**:

```json
{
  "id": "d1f2e3b4-5678-4c9a-8e7f-123456789abc",
  "name": "Vote for Club President",
  "isActive": true,
  "results": [
    {
      "id": "a1b2c3d4-5678-4e9f-8a7b-abcdef123456",
      "name": "Alice",
      "sum": 0,
      "selected": false
    },
    {
      "id": "b2c3d4e5-6789-4f0a-9b8c-abcdef654321",
      "name": "Bob",
      "sum": 0,
      "selected": false
    },
    {
      "id": "c3d4e5f6-7890-4a1b-0c9d-abcdefabcdef",
      "name": "Charlie",
      "sum": 0,
      "selected": false
    }
  ]
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Invalid login credentials"
}
```

---

---

#### **1.2 Get All Votes By Clubs**

**GET** `/clubs/{clubId}/votes`

**Description:** Get All Votes By Clubs

**Request Params:**

- page=0
- size=10

**Path Variable:**

- clubId=3f9d9d2c-1234-4f5b-9876-abcdef123456

- Ex: /clubs/3f9d9d2c-1234-4f5b-9876-abcdef123456/votes?page=0&size=10

**Response Body:**

**200 SUCCESS**:

```json
{
  "content": [
    {
      "id": "d1f2e3b4-5678-4c9a-8e7f-123456789abc",
      "name": "Vote for Club President",
      "createdAt": "2025-11-20T12:10:45.123",
      "isActive": true
    },
    {
      "id": "e2f3a4b5-6789-4f0a-9b8c-abcdef654321",
      "name": "Vote for Club Treasurer",
      "createdAt": "2025-11-19T15:30:12.456",
      "isActive": false
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "sort": [],
    "offset": 0,
    "unpaged": false,
    "paged": true
  },
  "last": true,
  "totalPages": 1,
  "totalElements": 2,
  "first": true,
  "numberOfElements": 2,
  "size": 10,
  "number": 0,
  "sort": [],
  "empty": false
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Invalid login credentials"
}
```

---

#### **1.3 Get Vote By Id**

**GET** `/clubs/{clubId}/votes/{voteId}`

**Description:** Get Vote By Id

**Path Variable:**

- clubId=0d59a1b2-6440-4902-a415-df252c8aa089

- voteId=d1f2e3b4-5678-4c9a-8e7f-123456789abc

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/votes/d1f2e3b4-5678-4c9a-8e7f-123456789abc

**Response Body:**

**200 SUCCESS**:

```json
{
  "id": "d1f2e3b4-5678-4c9a-8e7f-123456789abc",
  "name": "Vote for Club President",
  "isActive": true,
  "results": [
    {
      "id": "a1b2c3d4-5678-4e9f-8a7b-abcdef123456",
      "name": "Alice",
      "sum": 12,
      "selected": true
    },
    {
      "id": "b2c3d4e5-6789-4f0a-9b8c-abcdef654321",
      "name": "Bob",
      "sum": 12,
      "selected": false
    },
    {
      "id": "c3d4e5f6-7890-4a1b-0c9d-abcdefabcdef",
      "name": "Charlie",
      "sum": 11,
      "selected": false
    }
  ]
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.4 Voting**

**POST** `/clubs/{clubId}/votes/{voteId}/voting`

**Description:** Send Message

**Path Variable:**

- clubId=0d59a1b2-6440-4902-a415-df252c8aa089

- voteId=d1f2e3b4-5678-4c9a-8e7f-123456789abc

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/votes/d1f2e3b4-5678-4c9a-8e7f-123456789abc

**Request Body:**

```json
{
  "optionId": "22bb33cc-44dd-55ee-88ff-0987654321cd"
}
```

**Response Body:**

**200 SUCCESS**

```json
{
  "id": "d1f2e3b4-5678-4c9a-8e7f-123456789abc",
  "name": "Vote for Club President",
  "isActive": true,
  "results": [
    {
      "id": "a1b2c3d4-5678-4e9f-8a7b-abcdef123456",
      "name": "Alice",
      "sum": 13,
      "selected": true
    },
    {
      "id": "b2c3d4e5-6789-4f0a-9b8c-abcdef654321",
      "name": "Bob",
      "sum": 12,
      "selected": false
    },
    {
      "id": "c3d4e5f6-7890-4a1b-0c9d-abcdefabcdef",
      "name": "Charlie",
      "sum": 22,
      "selected": false
    }
  ]
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.5 Update Votequestion**

**PUT** `/clubs/{clubId}/votes/{voteId}`

**Description:** Update Votequestion

**Path Variable:**

- clubId=0d59a1b2-6440-4902-a415-df252c8aa089

- voteId=d1f2e3b4-5678-4c9a-8e7f-123456789abc

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/votes/d1f2e3b4-5678-4c9a-8e7f-123456789abc

**Request Body:**

```json
{
  "isActive": true,
  "newOptions": [
    {
      "name": "Option A"
    },
    {
      "name": "Option B"
    },
    {
      "name": "Option C"
    }
  ]
}
```

- **Response Body:**

  **200 SUCCESS**:

```json
{
  "id": "d1f2e3b4-5678-4c9a-8e7f-123456789abc",
  "name": "Vote for Club President",
  "isActive": true,
  "results": [
    {
      "id": "a1b2c3d4-5678-4e9f-8a7b-abcdef123456",
      "name": "Alice",
      "sum": 12,
      "selected": true
    },
    {
      "id": "b2c3d4e5-6789-4f0a-9b8c-abcdef654321",
      "name": "Bob",
      "sum": 14,
      "selected": false
    },
    {
      "id": "c3d4e5f6-7890-4a1b-0c9d-abcdefabcdef",
      "name": "Charlie",
      "sum": 23,
      "selected": false
    }
  ]
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---
