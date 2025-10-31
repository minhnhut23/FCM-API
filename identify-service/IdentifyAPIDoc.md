# FCM-API Identify Service

---

## Base URL

`http://localhost:8080`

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

**Request Header:**
Cookie refreshToken=af1eea95-62c1-42fa-bea2-6cd5d062a98e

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

**Request Header:**
Cookie refreshToken=af1eea95-62c1-42fa-bea2-6cd5d062a98e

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

### 2. User

#### **2.1 Get current user**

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
  "nickname": null,
  "introduction": null,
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

#### **2.2 Update current user**

**PUT** `/users/me/`

**Description:** Update current user

**Request Body:**

```json
{
  "name"?: "Tran Minh Nhut",
  "major"?: "System",
  "gender"?: "MALE",
  "birthday"?: "2000-01-01",
  "nickname"?: null,
  "introduction"?: null,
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
  "nickname": null,
  "introduction": null,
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

#### **2.3 Get all user**

**Get** `/users/all/`

**Description:** Get all user

**Request Param:** page?=0&size?=10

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
      "nickname": null,
      "introduction": null,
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

#### **2.4 Search user**

**Get** `/users/search/`

**Description:** Search user by name, code or email

**Request Params:**

- keyword=a
- page=0
- size?=10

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
      "nickname": null,
      "introduction": null,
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

#### **2.5 Get user by Id**

**GET** `/users/{id}`

**Description:** Get user by Id

**Path Variable:**

- id=7977b088-9c20-4d66-8a0b-b570f66de834

- Ex: /users/7977b088-9c20-4d66-8a0b-b570f66de834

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

### 3. Student

#### **3.1 Add student**

**POST** `/users/student/`

**Description:** Add new student

**Request Body:**

```json
{
  "name": "Tran Minh Nhut",
  "code": "ADMIN001",
  "email": "minhnhut23.work@gmail.com",
  "major": "System",
  "gender": "MALE",
  "birthday": "2000-01-01",
  "nickname"?: null,
  "introduction"?: null,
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
  "nickname": null,
  "introduction": null,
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

#### **3.2 Update student**

**PUT** `/users/student/`

**Description:** Update student

**Path Variable:**

- id=7977b088-9c20-4d66-8a0b-b570f66de834

- Ex: /users/student/7977b088-9c20-4d66-8a0b-b570f66de834

**Request Body:**

```json
{
  "name"?: "Tran Minh Nhut",
  "code"?: "ADMIN001",
  "email"?: "minhnhut23.work@gmail.com",
  "major"?: "System",
  "gender"?: "MALE",
  "birthday"?: "2000-01-01",
  "nickname"?: null,
  "introduction"?: null,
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
  "nickname": null,
  "introduction": null,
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

#### **3.3 Add student list**

**POST** `/users/student/list`

**Description:** Add student list

**Request Body:**

```json
{
  "users": [
    {
      "name": "Nguyen Van A",
      "code": "STU001",
      "email": "a@example.com",
      "major": "IT",
      "gender": "MALE",
      "birthday": "2000-01-01",
      "nickname": null,
      "introduction": "Hello world",
      "avatarURL": null
    },
    {
      "name": "Tran Thi B",
      "code": "STU002",
      "email": "b@example.com",
      "major": "Business",
      "gender": "FEMALE",
      "birthday": "2001-05-12",
      "nickname": "Bii",
      "introduction": null,
      "avatarURL": null
    }
  ]
}
```

**Response Body:**

**200 SUCCESS**:

```json
{
  "createdCount": 2,
  "success": [
    "Imported: a@example.com",
    "Imported: b@example.com"
  ],
  "skipped": ["Already exists: c@example.com"],
  "errors": ["Invalid email: wrongemail"]
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **3.4 Import student**

**POST** `/users/student/import`

**Description:** Import student by Excel

**Request Body:**

_Form Data:_ file: Excel file (.xlsx) containing student data.

**Response Body:**

**200 SUCCESS**:

```json
{
  "createdCount": 2,
  "success": [
    "Imported: a@example.com",
    "Imported: b@example.com"
  ],
  "skipped": ["Already exists: c@example.com"],
  "errors": ["Invalid email: wrongemail"]
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **3.5 Export student**

**POST** `/users/student/export`

**Description:** Export student to Excel

**Response Body:**

**200 SUCCESS**:

Binary data (Excel file download).

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **3.6 Export student template**

**POST** `/users/student/export-template`

**Description:** Export student template to Excel

**Response Body:**

**200 SUCCESS**:

Binary data (Excel file download).

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---
