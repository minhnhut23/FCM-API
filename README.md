## 📚 Club Management API Documentation

---

### 🏫 Club API

#### 🔍 Search Clubs

**GET** `/clubs/search?keyword={keyword}`  
**Description:** Tìm CLB theo tên hoặc mô tả chứa từ khóa  

**Response:**

✅ 200 OK
```json
[
  {
    "id": "1df79fbd-8fa3-482b-a269-3b3f4665d86f",
    "name": "English Speaking Club",
    "description": "Practice English weekly",
    "logoUrl": "https://example.com/logo.png"
  }
]
```

❌ 500 Internal Server Error
```json
{
  "msg": "Something went wrong"
}
```

---

#### 📄 Get Club Info

**GET** `/clubs/{id}`  
**Description:** Xem thông tin công khai của một CLB  

**Response:**

✅ 200 OK
```json
{
  "id": "1df79fbd-8fa3-482b-a269-3b3f4665d86f",
  "name": "English Speaking Club",
  "description": "Practice English weekly",
  "logoUrl": "https://example.com/logo.png"
}
```

❌ 404 Not Found
```json
{
  "msg": "Club not found"
}
```

---

#### ✏️ Update Club Info

**PUT** `/clubs/{id}`  
**Description:** Cập nhật thông tin CLB  

**Request Body:**
```json
{
  "name": "Updated Club Name",
  "description": "Updated description",
  "logoUrl": "https://example.com/new-logo.png"
}
```

**Response:**

✅ 200 OK
```json
{
  "msg": "Club updated successfully"
}
```

❌ 404 Not Found
```json
{
  "msg": "Club not found or unauthorized"
}
```

---

### 👥 Club Member API

#### 📋 Get Club Members by clubId

**GET** `/club-members?clubId={clubId}`  
**Description:** Lấy danh sách thành viên của CLB theo clubId  

**Response:**

✅ 200 OK
```json
[
  {
    "id": "d93fbe6a-7a2a-45d0-a43b-4f7d6d0589f2",
    "userId": "ec179b30-42cc-46df-9914-4f9cb56d2aa0",
    "clubId": "45cb261e-2a85-4cb3-9b7b-1b843d1d1e15",
    "role": {
      "id": "e23ab3b9-21f3-4c9a-b7cc-96268f2e72b2",
      "name": "Member"
    }
  }
]
```

❌ 404 Not Found
```json
{
  "msg": "Club not found"
}
```

---

#### 🔄 Update Member Role

**PUT** `/club-members/{studentClubId}/role?newClubRoleId={id}`  
**Description:** Cập nhật vai trò thành viên trong CLB  

**Response:**

✅ 200 OK
```json
{
  "msg": "Role updated successfully"
}
```

❌ 404 Not Found
```json
{
  "msg": "Student club member not found"
}
```

---

#### ❌ Unregister from Club

**DELETE** `/club-members/{userId}?clubId={clubId}`  
**Description:** Rời CLB (dành cho người dùng hoặc bị admin xóa)  

**Response:**

✅ 200 OK
```json
{
  "msg": "Unregistered successfully"
}
```

❌ 400 Bad Request
```json
{
  "msg": "User not in club"
}
```

---
