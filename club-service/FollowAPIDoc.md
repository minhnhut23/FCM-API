# FCM-API Follower Service

---

## Base URL

`http://localhost:8080`

---

## Endpoints

### 1. Get all followers of club

**GET** `/clubs/{club_id/followers}` (`http://localhost:8080/clubs/...club_id..../followers`)

**Description:** Lấy danh sách followers của 1 clb

**Response Body:**

- Example : `http://localhost:8080/clubs/b0a98eb6-f3b8-4d37-8d0b-57b03bcef78f/followers`

- **200 SUCCESS:**

```json
[
  {
    "userId": "f8c4cea0-f0c1-4ef1-9c24-3734c2fe4fe3",
    "clubId": null,
    "followAt": "2025-11-27T08:21:37.088766"
  },
  {
    "userId": "f4c4cea0-f0c1-4ef1-9c24-3734c2fe4fe4",
    "clubId": null,
    "followAt": "2025-11-27T08:21:37.088766"
  }
]
```

---

### 2. Follow a club

**POST** `/clubs/{clubId}/follow` (`http://localhost:8080/clubs/....{clubId}..../follow`)

**Description:** Follow 1 câu lạc bộ

**Response Body:**

- Example: `http://localhost:8080/clubs/b0a98eb6-f3b8-4d37-8d0b-57b03bcef78f/follow`

- **200 SUCCESS:**

```json
{
  "userId": "f8c4cea0-f0c1-4ef1-9c24-3734c2fe4fe3",
  "clubId": "b0a98eb6-f3b8-4d37-8d0b-57b03bcef78f",
  "followAt": "2025-11-27T08:21:37.047165989"
}
```

---

### 3. Unfollow club

**DELETE** `/clubs/{clubId}/unfollow` (`http://localhost:8080/clubs/....{clubId}...../unfollow`)

**Description:** Hủy follow 1 clb
**Response Body:**

- Example: `http://localhost:8080/clubs/b0a98eb6-f3b8-4d37-8d0b-57b03bcef78f/unfollow`

- **200 SUCCESS:**

```json
{}
```

---

### 4. Get my followed clubs

**GET** `/clubs/me/followed-clubs`

**Description:** Lấy danh sách club đã theo dõi

**Response Body:**

- Example: `http://localhost:8080/clubs/me/followed-clubs`

- **200 SUCCESS:**

```json
[
  {
    "userId": null,
    "clubId": "b0a98eb6-f3b8-4d37-8d0b-57b03bcef78f",
    "followAt": "2025-11-27T08:36:50.018233"
  },
  {
    "userId": null,
    "clubId": "a345seb6-f3b8-4d37-8d0b-57b03bcef78f",
    "followAt": "2025-11-27T08:36:50.018233"
  }
]
```

---
