### 🚪 Leave Club Request API

**GET** `/leave-group-forms`  
**Description:** Get all leave club requests  

**Response:**  
**Success**:  
[
  {
    "id": "f03d0820-8d3a-42fd-bb49-27b939ae1100",
    "studentClubId": "f0378cf3-9e99-45a1-91cb-2d11a77d38d6",
    "reason": "Personal reasons",
    "status": "PENDING"
  }
]  
**Error**:  
{
  "msg": "Something went wrong"
}

---

**POST** `/leave-group-forms`  
**Description:** Submit a leave club request  

**Body:**  
{
  "studentClubId": "f0378cf3-9e99-45a1-91cb-2d11a77d38d6",
  "reason": "I want to focus on my studies"
}

**Response:**  
**Success**:  
{
  "id": "c777f2c3-3f9e-4c20-9de2-2f30e66d1a4d",
  "studentClubId": "f0378cf3-9e99-45a1-91cb-2d11a77d38d6",
  "reason": "I want to focus on my studies",
  "status": "PENDING"
}  
**Error**:  
{
  "msg": "Invalid input or already submitted"
}

---

**PUT** `/leave-group-forms/{id}/accept`  
**Description:** Accept a leave club request  

**Response:**  
**Success**:  
{
  "msg": "Leave request accepted"
}  
**Error**:  
{
  "msg": "Leave request not found"
}

---

**PUT** `/leave-group-forms/{id}/reject`  
**Description:** Reject a leave club request  

**Response:**  
**Success**:  
{
  "msg": "Leave request rejected"
}  
**Error**:  
{
  "msg": "Leave request not found"
}

---

**DELETE** `/leave-group-forms/{id}`  
**Description:** Cancel a leave club request  

**Response:**  
**Success**:  
{
  "msg": "Leave request cancelled"
}  
**Error**:  
{
  "msg": "Leave request not found"
}
