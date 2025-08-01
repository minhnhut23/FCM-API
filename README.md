# 📘 FCM Club Service API Documentation

---

## 🏢 1. Club Management

Base URL: `http://localhost:8082/api/clubs`

---

### 🔍 Search Clubs  
**GET** `http://localhost:8082/api/clubs/search?keyword={keyword}`  
**Description:** Search for clubs by name or introduction.

**Response:**
✅ 200 OK  
```json
[
  {
    "id": "7c8946f3-fcdc-4a1e-a97d-6d0a12345678",
    "name": "Robotics Club",
    "introduction": "We build robots",
    "status": "ACTIVE",
    "numberOfMember": 45,
    "avatarURL": "https://cdn.example.com/avatar.jpg",
    "backgroundURL": "https://cdn.example.com/bg.jpg",
    "createdAt": "2024-09-01T10:30:00",
    "updatedAt": "2024-12-01T15:00:00"
  }
]
```

❌ 500  
```json
{ "message": "Something went wrong" }
```

---

### 📄 Get Club Info  
**GET** `http://localhost:8082/api/clubs/{id}`  
**Description:** Get public information of a specific club.

**Response:**  
✅ 200 OK  
```json
{
  "id": "7c8946f3-fcdc-4a1e-a97d-6d0a12345678",
  "name": "Robotics Club",
  "introduction": "We build robots",
  "status": "ACTIVE",
  "numberOfMember": 45,
  "avatarURL": "https://cdn.example.com/avatar.jpg",
  "backgroundURL": "https://cdn.example.com/bg.jpg",
  "createdAt": "2024-09-01T10:30:00",
  "updatedAt": "2024-12-01T15:00:00"
}
```

❌ 404  
```json
{ "message": "Club not found" }
```

---

### ✏️ Update Club Info  
**PUT** `http://localhost:8082/api/clubs/{id}`  
**Description:** Update a club's information.

**Request Body:**  
```json
{
  "name": "New Name",
  "introduction": "Updated intro",
  "status": "INACTIVE",
  "numberOfMember": 30,
  "avatarURL": "https://cdn.example.com/new-avatar.jpg",
  "backgroundURL": "https://cdn.example.com/new-bg.jpg"
}
```

**Response:**  
✅ 200 OK  
```json
{ "message": "Club updated successfully" }
```

❌ 404  
```json
{ "message": "Club not found" }
```

❌ 500  
```json
{ "message": "Failed to update club" }
```

---

## 👥 2. Club Members

Base URL: `http://localhost:8082/api/clubs/members`

---

### 📋 Get Members by Club  
**GET** `http://localhost:8082/api/clubs/members?clubId={clubId}`  
**Description:** Get list of club members by club ID.

**Response:**  
✅ 200 OK  
```json
[
  {
    "id": "abc123",
    "name": "John Doe",
    "code": "SE123",
    "email": "john@example.com",
    "roleName": "MEMBER"
  }
]
```

❌ 404  
```json
{ "message": "No members found for this club" }
```

---

### 🔁 Update Member Role  
**PUT** `http://localhost:8082/api/clubs/members/{studentClubId}/role?newClubRoleId={newClubRoleId}`  
**Description:** Update the role of a member.

**Response:**  
✅ 200 OK  
```json
{ "message": "Member role updated successfully" }
```

❌ 400  
```json
{ "message": "Invalid role or member" }
```

---

### ❌ Unregister from Club  
**DELETE** `http://localhost:8082/api/clubs/members/{userId}?clubId={clubId}`  
**Description:** Remove member from club.

**Response:**  
✅ 200 OK  
```json
{ "message": "Member removed from club" }
```

❌ 400  
```json
{ "message": "User is not a member of the club" }
```

---

## 🚪 3. Leave Club Form

Base URL: `http://localhost:8082/api/clubs/leaves`

---

### 📤 Request to Leave Club  
**POST** `http://localhost:8082/api/clubs/leaves`  
**Description:** Submit a request to leave a club.

**Request Body:**  
```json
{
  "studentClubId": "abc123",
  "reason": "Personal reasons"
}
```

**Response:**  
✅ 200 OK  
```json
{ "message": "Leave request submitted" }
```

❌ 400  
```json
{ "message": "You already submitted a request" }
```

---

### 📄 Get All Leave Requests  
**GET** `http://localhost:8082/api/clubs/leaves`  
**Description:** Admin gets all leave club requests.

**Response:**  
✅ 200 OK  
```json
[
  {
    "id": "req1",
    "studentClubId": "abc123",
    "reason": "Busy schedule",
    "status": "PENDING",
    "createdAt": "2025-07-01T10:00:00",
    "updatedAt": null,
    "updatedBy": null
  }
]
```

---

### ✅ Accept Leave Request  
**PUT** `http://localhost:8082/api/clubs/leaves/{id}/accept`  
**Description:** Accept a leave club request.

**Response:**  
✅ 200 OK  
```json
{ "message": "Request accepted and member removed" }
```

❌ 400  
```json
{ "message": "Invalid or already processed request" }
```

---

### ❌ Reject Leave Request  
**PUT** `http://localhost:8082/api/clubs/leaves/{id}/reject`  
**Description:** Reject a leave club request.

**Response:**  
✅ 200 OK  
```json
{ "message": "Request rejected" }
```

❌ 400  
```json
{ "message": "Request already handled" }
```

---
