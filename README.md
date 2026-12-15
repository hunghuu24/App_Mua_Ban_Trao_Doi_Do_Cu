# ReMarket — Ứng dụng Mua bán & Trao đổi Đồ cũ

## 1. Giới thiệu đề tài

**ReMarket** là ứng dụng di động Android hỗ trợ **mua bán đồ cũ**, **trao đổi 1–1** và **trao đổi vòng 3 bên (Smart Swap)** nhằm kết nối người dùng có nhu cầu thanh lý, tìm mua hoặc đổi chéo các mặt hàng đã qua sử dụng một cách tiện lợi, an toàn và tối ưu hóa giá trị tái sử dụng.

Hệ thống được xây dựng theo kiến trúc **Client – Server** giao tiếp qua **RESTful API**, trong đó ứng dụng di động viết bằng **Kotlin (Jetpack Compose)** và máy chủ xử lý nghiệp vụ sử dụng **ASP.NET Core 8** kết hợp cơ sở dữ liệu **SQL Server**.

---

## 2. Giới thiệu thành viên

| STT | Họ và tên | Vai trò & Nhiệm vụ chính |
|---|---|---|
| 1 | **Nguyễn Hữu Hưng** | **Trưởng nhóm** · Kiến trúc Core, Design System, Xác thực JWT & Hồ sơ, Danh mục & Tin đăng, Lọc vị trí gần tôi, Admin Core|
| 2 | **Bá Khôi** | **Thành viên** · CSDL & Nghiệp vụ Mua bán, Chat thương lượng, Phiếu giảm giá, Giao hàng Online/Offline, Thanh toán, Đánh giá, Hỗ trợ & Giao nhận Smart Swap / Tranh chấp |
| 3 | **Đăng Thắng** | **Thành viên** · CSDL & Nghiệp vụ Trao đổi 1–1, Thuật toán tìm vòng Smart Swap 3 bên (`A → C → B → A`), Đồng thuận 3/3, Chat nhóm, Seeding & Kiểm thử tổng thể |

---

## 3. Hướng dẫn chạy dự án

### Yêu cầu môi trường
- **Backend**: .NET 8 SDK, SQL Server 2022 (hoặc SQL Server Express).
- **Android**: Android Studio, Android SDK 37, JDK 25 (JetBrains JBR của Android Studio), thiết bị Android tối thiểu API 24 (Android 7.0+).

---

### Bước 1: Khởi tạo CSDL & Chạy Backend (chỉ cần chạy khởi tạo 1 lần đầu)

Mở PowerShell tại thư mục gốc của project:

```powershell
cd Backend
. ./scripts/Use-DotNet8.ps1
$env:ASPNETCORE_ENVIRONMENT = 'Development'

# Đổi localhost thành localhost\SQLEXPRESS nếu dùng SQL Server Express
$env:ConnectionStrings__ReMarket = 'Server=localhost;Database=ReMarketDemo;Trusted_Connection=True;TrustServerCertificate=True'

# Khởi tạo JWT Signing Key & chạy Migrations + Seed dữ liệu mẫu (1 lần đầu)
./scripts/Initialize-Authentication.ps1
./scripts/Initialize-Database.ps1 -SeedDemo

# Chạy RESTful API Server tại cổng 5080
dotnet run --project src/ReMarket.Api --no-launch-profile -- --urls http://127.0.0.1:5080
```

- Kiểm tra API sẵn sàng: mở `http://127.0.0.1:5080/swagger` hoặc `http://127.0.0.1:5080/api/hethong/trangthai`.

---

### Bước 2: Chạy ứng dụng Android

#### Cách 1: Chạy trực tiếp từ Android Studio (Khuyên dùng)
1. Mở Android Studio → **File → Open → chọn thư mục `Android/`** → chờ Gradle Sync hoàn tất.
2. Kết nối **Emulator** hoặc **điện thoại thật** (bật USB Debugging hoặc Wireless Debugging).
3. Bấm **Run (▶)** — project đã cấu hình sẵn `REMARKET_AUTO_START_LOCAL=true` để tự bật Backend và nối cổng `adb reverse tcp:5080 tcp:5080`.

#### Cách 2: Build & cài bằng dòng lệnh
```powershell
# Nối cổng API từ thiết bị về PC
adb reverse tcp:5080 tcp:5080

# Build APK Debug và cài đặt
cd Android
./gradlew.bat :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

*(Nếu chạy trên Emulator không dùng `adb reverse`, có thể ghi đè địa chỉ API khi build bằng `-PREMARKET_API_BASE_URL=http://10.0.2.2:5080/`.)*

---

### Tài khoản demo (sau khi chạy `-SeedDemo`)

Mật khẩu mặc định khi seed lần đầu: **`ReMarketDemo!2026`**

| Email | Vai trò |
|---|---|
| `linh@remarket.example.test` | `USER` + `ADMIN` |
| `anh@remarket.example.test` | `USER` |
| `nam@remarket.example.test` | `USER` |
| `vy@remarket.example.test` | `USER` |
| `huy@remarket.example.test` | `USER` |
| `ha@remarket.example.test` | `USER` |
