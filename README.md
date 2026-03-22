# 💬 Chat App — Java Swing + SQL Server

## ✅ CHẠY NGAY (không cần cài gì)
Ứng dụng tự động chạy chế độ **Demo In-Memory** nếu không có SQL Server.
Dữ liệu mẫu sẵn có, không cần cấu hình thêm.

---

## 🚀 CÁCH MỞ TRONG NETBEANS

1. **File → Open Project** → chọn thư mục `ChatApp`
2. NetBeans tự nhận dạng project (có file `nbproject/project.xml`)
3. Nhấn **Run (F6)** để chạy ngay

---

## 👤 TÀI KHOẢN DEMO

| Username  | Password    | Vai trò       |
|-----------|-------------|---------------|
| admin     | admin123    | Quản trị viên |
| alice     | alice123    | Alice         |
| bob       | bob123      | Bob           |
| charlie   | charlie123  | Charlie       |

---

## 🖥️ CHẠY SERVER RIÊNG (để chat real-time)

1. **Chạy Server** trước:
   - Trong NetBeans: **Run → Run File** → chọn `ServerAdminForm.java`
   - Hoặc thêm Run Config với argument: `--server`
   - Nhấn nút **"Khởi động Server"** trong cửa sổ Admin

2. **Chạy Client** (nhiều lần):
   - **Run (F6)** như bình thường
   - Mỗi instance là một người dùng khác nhau

---

## 🗄️ KẾT NỐI SQL SERVER THẬT

### Bước 1: Tạo Database
Mở SQL Server Management Studio → chạy file:
```
sql/ChatAppDB.sql
```

### Bước 2: Thêm JDBC Driver
- Tải `mssql-jdbc-12.x.x.jar` tại:
  https://learn.microsoft.com/en-us/sql/connect/jdbc/download-microsoft-jdbc-driver-for-sql-server
- Trong NetBeans: **Project Properties → Libraries → Add JAR**

### Bước 3: Cấu hình
Mở file `src/chatapp/database/AppDatabase.java`, sửa:
```java
private static final String SQL_SERVER = "localhost";   // địa chỉ server
private static final String SQL_PORT   = "1433";        // cổng
private static final String SQL_DB     = "ChatAppDB";   // tên DB
private static final String SQL_USER   = "sa";          // username SQL
private static final String SQL_PASS   = "YourPassword123"; // mật khẩu
```

---

## 📁 CẤU TRÚC PROJECT

```
ChatApp/
├── src/chatapp/
│   ├── Main.java              ← Điểm khởi chạy
│   ├── model/                 ← User, Message, Room
│   ├── database/
│   │   └── AppDatabase.java   ← CRUD + In-Memory fallback
│   ├── server/                ← ChatServer + ClientHandler (TCP)
│   ├── client/                ← ChatClient (Socket)
│   └── ui/
│       ├── UITheme.java       ← Màu sắc, helper dùng chung
│       ├── LoginForm.java     ← Đăng nhập
│       ├── RegisterForm.java  ← Đăng ký
│       ├── MainChatForm.java  ← Giao diện chat chính (Discord style)
│       ├── UserManagerForm.java  ← CRUD người dùng
│       ├── RoomManagerForm.java  ← CRUD phòng chat
│       └── ServerAdminForm.java  ← Bảng điều khiển server
├── sql/
│   └── ChatAppDB.sql          ← Script SQL Server
├── nbproject/                 ← NetBeans config
└── README.md
```

---

## 🎯 TÍNH NĂNG

- ✅ Đăng nhập / Đăng ký
- ✅ Chat nhóm theo phòng
- ✅ Chat riêng tư (private message)
- ✅ Thêm / Sửa / Xóa / Tìm kiếm người dùng
- ✅ Thêm / Sửa / Xóa / Tìm kiếm phòng chat
- ✅ Sửa / Xóa tin nhắn (right-click)
- ✅ Tìm kiếm tin nhắn trong phòng
- ✅ Trạng thái Online/Offline/Busy
- ✅ Real-time qua Socket TCP (cần chạy server)
- ✅ Giao diện Dark theme (kiểu Discord)
- ✅ Tự động chạy Demo khi không có SQL Server
