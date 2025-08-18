# FCM-API Identify Service

---

## Base URL

`http://localhost:8080`

---

## Endpoints

### 1. Notification

#### **1.1 Get All Notification**

**Get** `/notification`

**Description:** Get all notification

**Response:**

**200 SUCCESS**:

```json
{
  "content": [
    {
      "id": "f6352c7d-a440-4edc-8553-2c170041e9b4",
      "title": "Your information has been updated!",
      "sendDate": "",
      "isRead": "true",
      "redirectURL": "null"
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

#### **1.2 Read Notification**

**POST** `/notification/read`

**Description:** Log out the authenticated user

**Request Param:**

- notiId=f6352c7d-a440-4edc-8553-2c170041e9b4

**Response Body:**

**200 SUCCESS**:

```json
{
  "id": "f6352c7d-a440-4edc-8553-2c170041e9b4",
  "title": "Your information has been updated!",
  "sendDate": "",
  "isRead": "true",
  "redirectURL": "null"
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---
