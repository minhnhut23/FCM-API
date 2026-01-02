# FCM-API Event Service

---

## Base URL

`http://localhost:8080`

---

### 1. Create Event

<details>
<summary><strong>Chi tiết</strong></summary>

**POST** `/events/create` (`http://localhost:8080/events/create`)

**Description:** Tạo event mới

**Request Body:** (Sử dụng `form-data` vì có upload file)

- `name` — Tên event ( có check trùng ) 
- `introduction` — Mô tả event
- `content` — Event có gì, ns chung là chi tiết
- `startDate` — ngày bắt đầu
- `endDate` — ngày kết thức ( có bắt lỗi start<end, các móc tg phải là tg tương lai) 
- `startTime` — Giờ bắt đầu
- `endTime` — Giờ kết thúc ( tương tự có bắt lỗi) 
- `location` — Địa điểm
- `organizers` — Danh sách ban tổ chức aka các CLB tham gia
- `plan` — Kế hoạch sự kiện 
- `budget` — Vốn sự kiện cần
- `eventType` — Loại sự kiện gồm có trong và ngoài clb 
- `signatureFile` — File chữ ký (nếu có)

**!!!Chú ý khi truyền dữ liệu!!!**
- Kiểu location, plan đã thành text
- organizers là 1 list string. Event sẽ thuộc về organizers ở vị trí đầu tiên( và có check là người tạo phải là quản lí( trưởng, phó..) ở clb đó).
- Có thể nhập organizers theo hình thức spam chung 1 tên organizers nhưng khác value vd:
  
  organizers:a4ab65d6-cc46-4006-9a33-aea777ce5d9e
  
  organizers:95a1a201-a014-43f4-b032-1e2961ab2dc5

   ... rồi dùng foreach r append để gắn vô (chat ns v còn kĩ thì tìm hiểu)
  
- eventType là string có 2 giá trị: CLUB_EVENT, GENERAL_EVENT. Ở ngoài để tên j cũng đc miễn value là như 2 cái đó thôi 
- VD cái Bulk Edit: ( chỗ form-data trên postman, cái mà góc phải trên thanh Key, Value... ) 
```json
name:Event99999
introduction:Hello day la event 1
content:O day chung toi se khong lm gi ca
startDate:2026-12-20
endDate:2026-12-21
startTime:08:00
endTime:17:30
location:ĐỊa điểm A
organizers:a4ab65d6-cc46-4006-9a33-aea777ce5d9e
organizers:95a1a201-a014-43f4-b032-1e2961ab2dc5
organizers:a5c265d6-ab46-4006-9a33-aea777ce5d10
budget:100000
plan:Chúng ta sẽ làm gì đó 
eventType:GENERAL_EVENT
```


**Response Body (200 SUCCESS):**
```json
{
    "id": "5a8b2729-770a-4f9c-b958-012eddcdf6c3",
    "name": "Event99999",
    "introduction": "Hello day la event 1",
    "content": "O day chung toi se khong lm gi ca",
    "startDate": "2026-12-20",
    "endDate": "2026-12-21",
    "startTime": "08:00:00",
    "endTime": "17:30:00",
    "status": "PENDING",
    "createdBy": "162756c3-aee9-4f57-9e1f-795413dde870",
    "eventType": "GENERAL_EVENT",
    "budget": 100000.0,
    "plan": "Chúng ta sẽ làm gì đó ",
    "location": "ĐỊa điểm A",
    "signatureUrl": "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1767283977/event/docs/b7slckob6uvr2kuw2tln.png",
    "images": [],
    "organizers": [
        {
            "clubId": "95a1a201-a014-43f4-b032-1e2961ab2dc5",
            "organizerType": "CO_HOST",
            "status": "INVITED"
        },
        {
            "clubId": "a4ab65d6-cc46-4006-9a33-aea777ce5d9e",
            "organizerType": "MAIN",
            "status": "JOINED"
        }
    ],
    "rejectReason": null
}
```

</details>

---

### 2. Có một số đường dẫn có thể sẽ lỗi nên có j cứ coi đỡ trong controller r sáng mai a cập nnhậtkix lại 

