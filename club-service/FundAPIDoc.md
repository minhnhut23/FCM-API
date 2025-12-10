# FCM-API Club Service

---

## Base URL

`http://localhost:8080`

---

## Endpoints

### 1. Fund

#### **1.1 Get Fund**

**GET** `/clubs/{clubId}/fund`

**Description:** Get Fund

**Path Variable:**

- clubId=3f9d9d2c-1234-4f5b-9876-abcdef123456

- Ex: /clubs/3f9d9d2c-1234-4f5b-9876-abcdef123456/fund

**Response Body:**

**200 SUCCESS**:

```json
{
  "clubId": "b2c0fb42-9a13-4a98-9b5d-19c4a7612b11",
  "fundId": "1a3d097c-4e6a-4c57-a4ab-f0e0a0f514dd",
  "membersNotPayYet": 7,
  "percentageMembersNotPayYet": 35.5,
  "currentBalance": 1250000,
  "totalExpense": 450000,
  "totalIncomeSemester": 900000,
  "totalExpenseSemester": 450000,
  "monthExpenseSemester": 120000
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Invalid login credentials"
}
```

---

#### **1.2 Get Transaction**

**GET** `/clubs/{clubId}/fund/transaction`

**Description:** Get transactions by Club

**Path Variable:**

- clubId=3f9d9d2c-1234-4f5b-9876-abcdef123456

- Ex: /clubs/3f9d9d2c-1234-4f5b-9876-abcdef123456/fund/transaction

**Response Body:**

**200 SUCCESS**:

```json
{
  "content": [
    {
      "id": "b4e90b9b-7c6a-4b6b-b8a1-9f7d8473a910",
      "content": "Mua nước uống cho sự kiện",
      "money": "-150000",
      "type": "EXPENSE",
      "createdAt": "2025-11-21T10:32:15"
    },
    {
      "id": "c73e6a23-6d90-4b36-94be-0cde915d3725",
      "content": "Đóng quỹ tháng 11",
      "money": "+50000",
      "type": "INCOME",
      "createdAt": "2025-11-20T14:21:10"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 2,
  "totalPages": 1,
  "last": true,
  "first": true,
  "numberOfElements": 2,
  "size": 10,
  "number": 0,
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

#### **1.3 Create Transaction**

**POST** `/clubs/{clubId}/fund/create`

**Description:** Create Transaction

**Path Variable:**

- clubId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/votes/

**Request Body:**

```json
{
  "content": "Mua nước cho sự kiện CLB",
  "moneyInput": "-150000"
}
```

**Response Body:**

**200 SUCCESS**:

```json
{
  "id": "c73e6a23-6d90-4b36-94be-0cde915d3725",
  "content": "Mua nước cho sự kiện CLB",
  "money": "-150000",
  "type": "EXPENSE",
  "createdAt": "2025-11-20T14:21:10"
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.4 Update Transaction**

**PUT** `/clubs/{clubId}/fund/{transactionId}`

**Description:** Update Transaction

**Path Variable:**

- clubId=0d59a1b2-6440-4902-a415-df252c8aa089

- transactionId=c73e6a23-6d90-4b36-94be-0cde915d3725

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/votes/c73e6a23-6d90-4b36-94be-0cde915d3725

**Request Body:**

```json
{
  "content": "Mua nước cho sự kiện CLB",
  "moneyInput": "-15000"
}
```

**Response Body:**

**200 SUCCESS**

```json
{
  "id": "c73e6a23-6d90-4b36-94be-0cde915d3725",
  "content": "Mua nước cho sự kiện CLB",
  "money": "-15000",
  "type": "EXPENSE",
  "createdAt": "2025-11-20T14:21:10"
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.5 Delete transaction**

**DELETE** `/clubs/{clubId}/fund/{transactionId}`

**Description:** Update Votequestion

**Path Variable:**

- clubId=0d59a1b2-6440-4902-a415-df252c8aa089

- transactionId=c73e6a23-6d90-4b36-94be-0cde915d3725

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/votes/c73e6a23-6d90-4b36-94be-0cde915d3725

- **Response Body:**

**200 SUCCESS**

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.6 Notify Fund**

**POST** `/clubs/{clubId}/fund/notify`

**Description:** Send a notification to club members that the fund for the current semester is now open for contributions.

**Path Variable:**

- clubId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/fund

- **Response Body:**

**200 SUCCESS**

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.7 Get Bank Info**

**GET** `/clubs/{clubId}/fund/bank-info`

**Description:** Get treasurer's bank info to transfer

**Path Variable:**

- clubId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/fund/bank-info

- **Response Body:**

**200 SUCCESS**

```json
{
  "bank": "ABC Bank",
  "bankCode": "abc",
  "accountNumber": "123456789",
  "accountName": "Nguyen Van A",
  "money": 1500000.0,
  "content": "Fund contribution for November 2025"
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.8 Update Bank Info**

**PUT** `/clubs/{clubId}/fund/bank-info`

**Description:** Treasurer update bank info

**Path Variable:**

- clubId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/fund/bank-info

**Resquest Body**

```json
{
  "bank": "ABC Bank",
  "bankCode": "abc",
  "accountName": "Nguyen Van A",
  "accountNumber": "123456789",
  "money": 1500000.0
}
```

- **Response Body:**

**200 SUCCESS**

```json
{
  "bank": "ABC Bank",
  "accountNumber": "123456789",
  "accountName": "Nguyen Van A",
  "money": 1500000.0,
  "content": "Fund contribution for November 2025"
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.9 Request Fund Confirmation**

**POST** `/clubs/{clubId}/fund/request-confirm`

**Description:** Member send Request Fund Confirmation

**Path Variable:**

- clubId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/fund/request-confirm

- **Response Body:**

**200 SUCCESS**

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.10 Confirm Fund**

**PUT** `/clubs/{clubId}/fund/confirm`

**Description:** Treasurer confirm fund of memebers

**Path Variable:**

- clubId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/fund/confirm

- **Response Body:**

**200 SUCCESS**

```json
{
  "fundMemberId": "2341a1b2-6440-4902-a415-df252c8as123"
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.11 Get Member Fund Status**

**GET** `/clubs/{clubId}/fund/members`

**Description:** Treasurer can see memebers's fund stats in current semester

**Request Params:**

- page=0
- size=10

**Path Variable:**

- clubId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/fund/members?page=0&size=10

- **Response Body:**

**200 SUCCESS**

```json
{
  "content": [
    {
      "id": "e554f946-f820-42ec-8fc4-c6334e683964",
      "clubId": "3f9d9d2c-1234-4f5b-9876-abcdef123456",
      "userId": "a9fec138-099f-400f-92f1-0b7a4378ebd6",
      "userName": "Nguyen Van A",
      "code": "FPT001",
      "amount": "150000",
      "isRequested": true,
      "isConfirm": false,
      "confirmDate": null
    },
    {
      "id": "b33a7f12-2a6b-4f01-8d3a-1b2c3d4e5f67",
      "clubId": "3f9d9d2c-1234-4f5b-9876-abcdef123456",
      "userId": "963be2fe-d7cb-4e19-863f-703bc2fd1e4c",
      "userName": "Tran Thi B",
      "code": "FPT002",
      "amount": "150000",
      "isRequested": false,
      "isConfirm": false,
      "confirmDate": null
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
  "msg": "Missing or invalid Authorization header"
}
```

---

#### **1.12 Get Fund Audit Log**

**GET** `/clubs/{clubId}/fund/audit-log`

**Description:** Treasurer can see memebers's fund stats in current semester

**Request Params:**

- page=0
- size=10

**Path Variable:**

- clubId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/fund/audit-log?page=0&size=10

- **Response Body:**

**200 SUCCESS**

```json
{
  "content": [
    {
      "id": "e554f946-f820-42ec-8fc4-c6334e683964",
      "transactionId": "3f9d9d2c-1234-4f5b-9876-abcdef123456",
      "action": "UPDATE",
      "oldAmount": 150000,
      "oldContent": "Quỹ tháng 10",
      "oldType": "EXPENSE",
      "newAmount": 200000,
      "newContent": "Quỹ tháng 10 (điều chỉnh)",
      "newType": "EXPENSE",
      "updatedAt": "2025-11-21T10:30:00"
    },
    {
      "id": "b33a7f12-2a6b-4f01-8d3a-1b2c3d4e5f67",
      "transactionId": "963be2fe-d7cb-4e19-863f-703bc2fd1e4c",
      "action": "DELETE",
      "oldAmount": 50000,
      "oldContent": "Quỹ phát sinh",
      "oldType": "INCOME",
      "newAmount": null,
      "newContent": null,
      "newType": null,
      "updatedAt": "2025-11-21T11:00:00"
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
  "last": false,
  "totalPages": 5,
  "totalElements": 45,
  "first": true,
  "numberOfElements": 10,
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

#### **1.13 Get Current User Fund Status**

**GET** `/clubs/{clubId}/fund/me`

**Description:** User can get fund status in current semester

**Path Variable:**

- clubId=0d59a1b2-6440-4902-a415-df252c8aa089

- Ex: /chat/0d59a1b2-6440-4902-a415-df252c8aa089/fund/me

- **Response Body:**

**200 SUCCESS**

```json
{
  "id": "e554f946-f820-42ec-8fc4-c6334e683964",
  "clubId": "3f9d9d2c-1234-4f5b-9876-abcdef123456",
  "userId": "a9fec138-099f-400f-92f1-0b7a4378ebd6",
  "userName": "Nguyen Van A",
  "code": "FPT001",
  "amount": "150000",
  "isRequested": true,
  "isConfirm": false,
  "confirmDate": null
}
```

**400 BAD_REQUEST / 401 UNAUTHORIZED**:

```json
{
  "msg": "Missing or invalid Authorization header"
}
```

---
