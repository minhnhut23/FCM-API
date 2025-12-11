# FCM-API Identify Service

---

## Base URL

`http://localhost:8080`

---

## Endpoints

### 1. Conversation

#### **1.1 Get Conversation By Current User**

**GET** `/chat`

**Description:** Get Conversation By Current User

**Response Body:**

**200 SUCCESS**:

```json
[
  {
    "id": "e554f946-f820-42ec-8fc4-c6334e683964",
    "name": "F-JPC",
    "imageUrl": null,
    "type": "Club",
    "userIds": [
      "a9fec138-099f-400f-92f1-0b7a4378ebd6",
      "963be2fe-d7cb-4e19-863f-703bc2fd1e4c",
      "34c5820a-91a4-4030-b8f9-133bd01dd5ee",
      "d75c5879-99cf-4a5d-98d4-7fd63d3d04c0",
      "1a5efb21-6e18-4180-9597-313ec71a5e39",
      "bb84f0d2-bd52-42cf-971d-b1c541d1f884",
      "27ed9650-1906-4f4c-aed3-846df9b4a3f9",
      "ea41b895-8698-4b8f-b360-491982fb074f"
    ],
    "lastMessage": null,
    "unreadCount": 0
  }
]
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Invalid login credentials"
}
```

---

---

#### **1.2 Get By Id**

**GET** `/chat/{id}`

**Description:** Get Conversation By Id

**Path Variable:**

- id=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089

**Response Body:**

**200 SUCCESS**:

```json
{
  "id": "e554f946-f820-42ec-8fc4-c6334e683964",
  "name": "F-JPC",
  "imageUrl": null,
  "type": "Club",
  "userIds": [
    "a9fec138-099f-400f-92f1-0b7a4378ebd6",
    "963be2fe-d7cb-4e19-863f-703bc2fd1e4c",
    "34c5820a-91a4-4030-b8f9-133bd01dd5ee",
    "d75c5879-99cf-4a5d-98d4-7fd63d3d04c0",
    "1a5efb21-6e18-4180-9597-313ec71a5e39",
    "bb84f0d2-bd52-42cf-971d-b1c541d1f884",
    "27ed9650-1906-4f4c-aed3-846df9b4a3f9",
    "ea41b895-8698-4b8f-b360-491982fb074f"
  ],
  "lastMessage": null,
  "unreadCount": 0
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Invalid login credentials"
}
```

---

#### **1.3 Get Message By Conversation**

**GET** `/chat/{conversationId}/message`

**Description:** Get Message By Conversation

**Path Variable:**

- id=0d59a1b2-6440-4902-a415-df252c8aa089

**Request Param:**

- page=0
- size=10

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/message?page=0&size=10

**Response Body:**

**200 SUCCESS**:

```json
{
  "content": [
    {
      "id": "e77d43b1-be3b-4a20-a8b2-97b606d64e2d",
      "senderId": "14e7f28e-05a6-472b-965e-c633fb2eec5c",
      "message": null,
      "createdAt": "2025-11-20T12:05:16.855056",
      "files": [
        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1763640321/clubs/z5pxponfymvwyosegnlm.gif"
      ]
    },
    {
      "id": "cc6afef2-1cdb-48a7-b401-e7ec8be0b005",
      "senderId": "14e7f28e-05a6-472b-965e-c633fb2eec5c",
      "message": null,
      "createdAt": "2025-11-20T11:56:24.072917",
      "files": [
        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1763639788/clubs/gf4yntjd5k2kyv82ydvx.gif"
      ]
    },
    {
      "id": "8b42647a-9b0a-4d76-aa54-312c1d88ca75",
      "senderId": "14e7f28e-05a6-472b-965e-c633fb2eec5c",
      "message": "test",
      "createdAt": "2025-11-20T11:55:40.597041",
      "files": []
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
  "totalElements": 3,
  "first": true,
  "numberOfElements": 3,
  "size": 10,
  "number": 0,
  "sort": [],
  "empty": false
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.4 Send Message**

**POST** `/chat/{conversationId}/message`

**Description:** Send Message

**Path Variable:**

- id=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089

**Request Body (Form-Data):**

- message: testing
- files: List<file>

**Response Body:**

**200 SUCCESS**

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.5 Search Conversation**

**GET** `/chat/search`

**Description:** Search Conversation By Current User with name

**Request Params:** name=a

- EX: /chat/search?name=F

**Response Body:**

**200 SUCCESS**:

```json
[
  {
    "id": "e554f946-f820-42ec-8fc4-c6334e683964",
    "name": "F-JPC",
    "imageUrl": null,
    "type": "Club",
    "userIds": [
      "a9fec138-099f-400f-92f1-0b7a4378ebd6",
      "963be2fe-d7cb-4e19-863f-703bc2fd1e4c",
      "34c5820a-91a4-4030-b8f9-133bd01dd5ee",
      "d75c5879-99cf-4a5d-98d4-7fd63d3d04c0",
      "1a5efb21-6e18-4180-9597-313ec71a5e39",
      "bb84f0d2-bd52-42cf-971d-b1c541d1f884",
      "27ed9650-1906-4f4c-aed3-846df9b4a3f9",
      "ea41b895-8698-4b8f-b360-491982fb074f"
    ],
    "lastMessage": null,
    "unreadCount": 0
  }
]
```

### 2. Admin's Conversation

#### **2.1 Create Conversation**

**POST** `/chat/create`

**Description:** AdminCreate Conversation

**Request Body (Form-Data):**

- conversationName: testing
- jsonUsers: [ "0634c652-6a6d-48c7-b6ff-4e29cb592587", "1a5efb21-6e18-4180-9597-313ec71a5e39", "26779a3b-db39-4454-9943-5730aadc4a97", "27ed9650-1906-4f4c-aed3-846df9b4a3f9", "32e73f44-6bca-408f-abf0-e0237282a331", "34c5820a-91a4-4030-b8f9-133bd01dd5ee"]
- image: file

- **Response Body:**

  **200 SUCCESS**:

```json
{
  "id": "65d2c43a-cece-48bb-a3b2-baf885a3cfaa",
  "name": "testing",
  "imageUrl": null,
  "type": "ManagerGroup",
  "userIds": [],
  "lastMessage": null,
  "unreadCount": 0
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **2.2 Update Conversation**

**PUT** `/update`

**Description:** Admin Update Conversation

**Request Body (Form-Data):**

- conversationId: 65d2c43a-cece-48bb-a3b2-baf885a3cfaa
- conversationName: testing
- image: file

**Response Body:**

**200 SUCCESS**:

```json
{
  "id": "65d2c43a-cece-48bb-a3b2-baf885a3cfaa",
  "name": "test again",
  "imageUrl": null,
  "type": "ManagerGroup",
  "userIds": [
    "0634c652-6a6d-48c7-b6ff-4e29cb592587",
    "1a5efb21-6e18-4180-9597-313ec71a5e39",
    "26779a3b-db39-4454-9943-5730aadc4a97",
    "27ed9650-1906-4f4c-aed3-846df9b4a3f9",
    "32e73f44-6bca-408f-abf0-e0237282a331",
    "34c5820a-91a4-4030-b8f9-133bd01dd5ee",
    "96a99055-16b5-49bc-980a-28900b389d5e"
  ],
  "lastMessage": null,
  "unreadCount": 0
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **2.3 Add User to conversation**

**POST** `/user`

**Description:** Add User to conversation
**Request Body:**

```json
{
  "conversationId": "a1b2c3d4-e5f6-7890-abcd-1234567890ef",
  "users": [
    "0634c652-6a6d-48c7-b6ff-4e29cb592587",
    "1a5efb21-6e18-4180-9597-313ec71a5e39",
    "26779a3b-db39-4454-9943-5730aadc4a97",
    "27ed9650-1906-4f4c-aed3-846df9b4a3f9",
    "32e73f44-6bca-408f-abf0-e0237282a331",
    "34c5820a-91a4-4030-b8f9-133bd01dd5ee"
  ]
}
```

**Response Body:**

**200 SUCCESS**

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **2.4 Delete User from Conversation**

**DELETE** `/chat/user`

**Description:** Delete User from Conversation

**Request Body:**

```json
{
  "conversationId": "a1b2c3d4-e5f6-7890-abcd-1234567890ef",
  "userId": "0634c652-6a6d-48c7-b6ff-4e29cb592587"
}
```

**Response Body:**

**200 SUCCESS**

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **2.5 Delete Conversation**

**DELETE** `/chat/{id}`

**Description:** Delete Conversation

**Path Variable:**

- id=65d2c43a-cece-48bb-a3b2-baf885a3cfaa

- Ex: /chat/7977b088-9c20-4d66-8a0b-b570f66de834

**Response Body:**

**200 SUCCESS**

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---
