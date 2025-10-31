# FCM-API Post Service

---

## Base URL

`http://localhost:8080`

---

## Endpoints

### 1. Post

#### 1.1 Get All Post

**GET** `/posts/all/`

**Description:** get all post

**Request Param:**

- page=0
- size=10

**Response Body:**

**200 SUCCESS**:

```json
{
  "content": [
    {
      "postId": "0d59a1b2-6440-4902-a415-df252c8aa089",
      "userId": "56a90584-65de-4078-81c9-eb6aad53b974",
      "clubId": null,
      "content": "b",
      "createdAt": "2025-10-07T08:40:37.030379"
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
  "totalElements": 1,
  "totalPages": 1,
  "last": true,
  "first": true,
  "numberOfElements": 1,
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

#### **1.2 Get post by Id**

**GET** `/posts/{postId}`

**Description:** Get post by Id

**Path Variable:**

- postId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /posts/0d59a1b2-6440-4902-a415-df252c8aa089

**Response Body:**

**200 SUCCESS**:

```json
{
  "postId": "0d59a1b2-6440-4902-a415-df252c8aa089",
  "userId": "56a90584-65de-4078-81c9-eb6aad53b974",
  "clubId": null,
  "content": "b",
  "createdAt": "2025-10-07T08:40:37.030379"
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.3 Get post by Club Id**

**GET** `/posts/club/{clubId}`

**Description:** Get post by Club Id

**Path Variable:**

- clubId=7977b088-9c20-4d66-8a0b-b570f66de834

- Ex: /posts/club/7977b088-9c20-4d66-8a0b-b570f66de834

**Request Param:**

- page=0
- size=10

**Response Body:**

**200 SUCCESS**:

```json
{
  "content": [
    {
      "postId": "0d59a1b2-6440-4902-a415-df252c8aa089",
      "userId": "56a90584-65de-4078-81c9-eb6aad53b974",
      "clubId": null,
      "content": "b",
      "createdAt": "2025-10-07T08:40:37.030379"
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
  "totalElements": 1,
  "totalPages": 1,
  "last": true,
  "first": true,
  "numberOfElements": 1,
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

#### **1.4 Get post by Admin**

**GET** `/posts/admin`

**Description:** Get post by Admin

**Request Param:**

- page=0
- size=10

**Response Body:**

**200 SUCCESS**:

```json
{
  "content": [
    {
      "postId": "0d59a1b2-6440-4902-a415-df252c8aa089",
      "userId": "56a90584-65de-4078-81c9-eb6aad53b974",
      "clubId": null,
      "content": "b",
      "createdAt": "2025-10-07T08:40:37.030379"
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
  "totalElements": 1,
  "totalPages": 1,
  "last": true,
  "first": true,
  "numberOfElements": 1,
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

#### **1.5 Create post**

**Postt** `/posts/create`

**Description:** Create post

**Request Body:**

```json
{
  "content": "a",
  "clubId": null
}
```

**Response Body:**

**200 SUCCESS**:

```json
{
  "postId": "0d59a1b2-6440-4902-a415-df252c8aa089",
  "userId": "56a90584-65de-4078-81c9-eb6aad53b974",
  "clubId": null,
  "content": "a",
  "createdAt": "2025-10-07T08:40:37.030379"
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.6 Update post**

**Put** `/posts/{postId}`

**Description:** Update post

**Path Variable:**

- postId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /posts/0d59a1b2-6440-4902-a415-df252c8aa089

**Request Body:**

```json
{
  "content": "b"
}
```

**Response Body:**

**200 SUCCESS**:

```json
{
  "postId": "0d59a1b2-6440-4902-a415-df252c8aa089",
  "userId": "56a90584-65de-4078-81c9-eb6aad53b974",
  "clubId": null,
  "content": "b",
  "createdAt": "2025-10-07T08:40:37.030379"
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

### 2. Comment

#### **2.1 Create Comment**

**POST** `/posts/{postId}/comment`

**Description:** Create comment

**Path Variable:**

- id=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /posts/0d59a1b2-6440-4902-a415-df252c8aa089/comment

**Request Body:**

```json
{
  "content": "a"
}
```

**Response Body:**

**200 SUCCESS**:

```json
{
  "commentId": "3f4c6874-dc2a-4843-9dd0-49e6e13c6656",
  "userId": "34bcc8c6-ccdb-4706-bf18-34c1eabd145c",
  "content": "b",
  "createdAt": "2025-10-08T07:46:11.223422",
  "parentId": "15e80b44-3eac-4488-a555-79a0c6305fd1",
  "replies": null
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **2.2 Get Comment By Post Id**

**GET** `/posts/{postId}/comments`

**Description:** Get comment by post id

**Path Variable:**

- postId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /posts/0d59a1b2-6440-4902-a415-df252c8aa089/comments

**Response Body:**

**200 SUCCESS**:

```json
{
  "content": [
    {
      "commentId": "15e80b44-3eac-4488-a555-79a0c6305fd1",
      "userId": "34bcc8c6-ccdb-4706-bf18-34c1eabd145c",
      "content": "a",
      "createdAt": "2025-10-07T12:30:18.693273",
      "parentId": null,
      "replies": [
        {
          "commentId": "3f4c6874-dc2a-4843-9dd0-49e6e13c6656",
          "userId": "34bcc8c6-ccdb-4706-bf18-34c1eabd145c",
          "content": "b",
          "createdAt": "2025-10-08T07:46:11.223422",
          "parentId": "15e80b44-3eac-4488-a555-79a0c6305fd1",
          "replies": null
        }
      ]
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
  "totalElements": 1,
  "totalPages": 1,
  "last": true,
  "first": true,
  "numberOfElements": 1,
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

#### **2.3 Update Comment**

**Put** `/posts/comment/{commentId}`

**Description:** Update comment

**Path Variable:**

- commentId=3f4c6874-dc2a-4843-9dd0-49e6e13c6656

- Ex: /posts/3f4c6874-dc2a-4843-9dd0-49e6e13c6656/comments

**Request Body:**

```json
{
  "content": "b"
}
```

**Response Body:**

**200 SUCCESS**:

```json
{
  "commentId": "3f4c6874-dc2a-4843-9dd0-49e6e13c6656",
  "userId": "34bcc8c6-ccdb-4706-bf18-34c1eabd145c",
  "content": "b",
  "createdAt": "2025-10-08T07:46:11.223422",
  "parentId": "15e80b44-3eac-4488-a555-79a0c6305fd1",
  "replies": null
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **2.4 Reply Comment**

**POST** `/posts/comment/{commentId}/reply`

**Description:** Reply comment

**Path Variable:**

- commentId=15e80b44-3eac-4488-a555-79a0c6305fd1

- Ex: /posts/comment/15e80b44-3eac-4488-a555-79a0c6305fd1/reply

**Request Body:**

```json
{
  "content": "a"
}
```

**Response Body:**

**200 SUCCESS**:

```json
{
  "commentId": "3f4c6874-dc2a-4843-9dd0-49e6e13c6656",
  "userId": "34bcc8c6-ccdb-4706-bf18-34c1eabd145c",
  "content": "b",
  "createdAt": "2025-10-08T07:46:11.223422",
  "parentId": "15e80b44-3eac-4488-a555-79a0c6305fd1",
  "replies": null
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

### 3. Interaction

#### **3.1 Get Emoji**

**Pút** `/posts/emoji`

**Description:** get emoji

**Response Body:**

**200 SUCCESS**:

```json
[
  {
    "id": "98d573c4-06cc-4890-8c48-5e2aaeabbffb",
    "createdAt": "2025-10-15T04:29:54.035475",
    "updatedAt": "2025-10-15T04:29:54.035552",
    "code": "LIKE",
    "icon": "https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Hand%20gestures/Thumbs%20Up.png",
    "interactions": []
  },
  {
    "id": "2a05db76-6b9f-4af4-b4d7-2ee6a4771133",
    "createdAt": "2025-10-15T04:29:54.107925",
    "updatedAt": "2025-10-15T04:29:54.108003",
    "code": "HEART",
    "icon": "https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Smilies/Growing%20Heart.png",
    "interactions": []
  },
  {
    "id": "68261acd-d698-4e72-a917-1d2e95201129",
    "createdAt": "2025-10-15T04:29:54.125969",
    "updatedAt": "2025-10-15T04:29:54.126032",
    "code": "SMILE",
    "icon": "https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Smilies/Slightly%20Smiling%20Face.png",
    "interactions": []
  },
  {
    "id": "36b13433-fcc3-4ca2-b480-7bdd18860554",
    "createdAt": "2025-10-15T04:29:54.144798",
    "updatedAt": "2025-10-15T04:29:54.144888",
    "code": "HAHA",
    "icon": "https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Smilies/Face%20with%20Tears%20of%20Joy.png",
    "interactions": []
  },
  {
    "id": "78cd85b6-3ebb-41e1-b44b-2bfbbd971f17",
    "createdAt": "2025-10-15T04:29:54.16109",
    "updatedAt": "2025-10-15T04:29:54.161131",
    "code": "WOW",
    "icon": "https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Smilies/Face%20with%20Open%20Mouth.png",
    "interactions": []
  },
  {
    "id": "3bf9258b-bf96-4cd3-82b8-e93f9a8ba301",
    "createdAt": "2025-10-15T04:29:54.192594",
    "updatedAt": "2025-10-15T04:29:54.192643",
    "code": "SAD",
    "icon": "https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Smilies/Crying%20Face.png",
    "interactions": []
  },
  {
    "id": "b006d7e2-2245-4a5d-98e7-2264b3aca729",
    "createdAt": "2025-10-15T04:29:54.210231",
    "updatedAt": "2025-10-15T04:29:54.210285",
    "code": "ANGRY",
    "icon": "https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Smilies/Angry%20Face.png",
    "interactions": []
  }
]
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **3.2 React post**

**POST** `/posts/{postId}/react`

**Description:** React post

**Path Variable:**

- postId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /posts/0d59a1b2-6440-4902-a415-df252c8aa089/react

**Request Body:**

```json
{
  "emojiId": "36b13433-fcc3-4ca2-b480-7bdd18860554"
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

#### **3.3 Update React post**

**PUT** `/posts/react`

**Description:** update React post

**Path Variable:**

- postId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /posts/0d59a1b2-6440-4902-a415-df252c8aa089/react

**Request Body:**

```json
{
  "emojiId": "36b13433-fcc3-4ca2-b480-7bdd18860554"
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

#### **3.5 Get Interaction by post**

**GET** `/posts/{postId}/interaction`

**Description:** Get Interaction by post

**Path Variable:**

- postId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /posts/0d59a1b2-6440-4902-a415-df252c8aa089/interaction

**Response Body:**

**200 SUCCESS**

```json
{
  "postId": "0d59a1b2-6440-4902-a415-df252c8aa089",
  "reactions": [
    {
      "userId": "34bcc8c6-ccdb-4706-bf18-34c1eabd145c",
      "emojiId": "36b13433-fcc3-4ca2-b480-7bdd18860554"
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
