# FCM-API Identify Service

---

## Base URL

`http://localhost:8000`

---

## Endpoints

### 1. Authentication

#### **1.1 Login**

**POST** `/auth/google/`

**Description:** Login with google

**Response:**

**Success**: http://localhost:666/auth/callback?token=....

**Error**:

- http://localhost:666/auth/callback?error=.....

---

#### **1.2 Logout**

**POST** `/auth/logout/`

**Description:** Log out the authenticated user

**Response Body:**

**200 SUCCESS**:

```json
{
  "msg": "Logged out successfully"
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Invalid login credentials"
}
```

---

#### **1.3 Refresh token**

**POST** `/auth/refresh/`

**Description:** Refresh and get new token

**Response Body:**

**200 SUCCESS**:

```json
{
  "token": "New token"
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.4 Get current user**

**GET** `/users/me/`

**Description:** Get current user

**Response Body:**

**200 SUCCESS**:

```json
{
  "id": "7977b088-9c20-4d66-8a0b-b570f66de834",
  "name": "Tran Minh Nhut",
  "code": "ADMIN001",
  "email": "minhnhut23.work@gmail.com",
  "major": "System",
  "gender": "MALE",
  "birthday": "2000-01-01",
  "address": "LX, AG",
  "nickname": null,
  "introduction": null,
  "nationality": null,
  "ethnicity": null,
  "religion": null,
  "avatarURL": null
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.4 Update current user**

**PUT** `/users/me/`

**Description:** Update current user

**Request Body:**

```json
{
  "id"?: "7977b088-9c20-4d66-8a0b-b570f66de834",
  "name"?: "Tran Minh Nhut",
  "code"?: "ADMIN001",
  "email"?: "minhnhut23.work@gmail.com",
  "major"?: "System",
  "gender"?: "MALE",
  "birthday"?: "2000-01-01",
  "address"?: "LX, AG",
  "nickname"?: null,
  "introduction"?: null,
  "nationality"?: null,
  "ethnicity"?: null,
  "religion"?: null,
  "avatarURL"?: null
}
```

**Response Body:**

**200 SUCCESS**:

```json
{
  "id": "7977b088-9c20-4d66-8a0b-b570f66de834",
  "name": "Tran Minh Nhut",
  "code": "ADMIN001",
  "email": "minhnhut23.work@gmail.com",
  "major": "System",
  "gender": "MALE",
  "birthday": "2000-01-01",
  "address": "LX, AG",
  "nickname": null,
  "introduction": null,
  "nationality": null,
  "ethnicity": null,
  "religion": null,
  "avatarURL": null
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.5 Get all user**

**Get** `/users/all/`

**Description:** Get all user

**Response Body:**

**200 SUCCESS**:

```json
{
  "content": [
    {
      "id": "7977b088-9c20-4d66-8a0b-b570f66de834",
      "name": "Tran Minh Nhut",
      "code": "ADMIN001",
      "email": "minhnhut23.work@gmail.com",
      "major": "System",
      "gender": "MALE",
      "birthday": "2000-01-01",
      "address": "LX, AG",
      "nickname": null,
      "introduction": null,
      "nationality": null,
      "ethnicity": null,
      "religion": null,
      "avatarURL": null,
      "role": "admin"
    }
  ],
  "pageable": {
    "pageNumber": 0,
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

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.6 Search user**

**Get** `/users/search/`

**Description:** Search user by name, code or email

**Response Params:**
keyword?=a
page?=0
size?=10
**Response Body:**

**200 SUCCESS**:

```json
{
  "content": [
    {
      "id": "7977b088-9c20-4d66-8a0b-b570f66de834",
      "name": "Tran Minh Nhut",
      "code": "ADMIN001",
      "email": "minhnhut23.work@gmail.com",
      "major": "System",
      "gender": "MALE",
      "birthday": "2000-01-01",
      "address": "LX, AG",
      "nickname": null,
      "introduction": null,
      "nationality": null,
      "ethnicity": null,
      "religion": null,
      "avatarURL": null,
      "role": "admin"
    }
  ],
  "pageable": {
    "pageNumber": 0,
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

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.4 Get user by Id**

**GET** `/users`

**Description:** Get user by Id

**Request Param:**
id=7977b088-9c20-4d66-8a0b-b570f66de834
**Response Body:**

**200 SUCCESS**:

```json
{
  "id": "7977b088-9c20-4d66-8a0b-b570f66de834",
  "name": "Tran Minh Nhut",
  "code": "ADMIN001",
  "email": "minhnhut23.work@gmail.com",
  "major": "System",
  "gender": "MALE",
  "birthday": "2000-01-01",
  "address": "LX, AG",
  "nickname": null,
  "introduction": null,
  "nationality": null,
  "ethnicity": null,
  "religion": null,
  "avatarURL": null
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---
