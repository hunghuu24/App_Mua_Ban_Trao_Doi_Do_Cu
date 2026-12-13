# Báo cáo Kiểm tra, Phát triển & Đề xuất Nâng cấp — ReMarket

> Tài liệu này tổng hợp kết quả kiểm tra khả năng chạy/kết nối đa thiết bị, mô tả chi tiết cấu trúc file & hàm trong dự án, các nâng cấp đã thực hiện (100% trong khuôn khổ Kotlin Android), và danh sách đề xuất cải tiến để bạn xem xét quyết định có thực hiện tiếp hay không.

---

## 1. Kiểm tra khả năng chạy và kết nối khi có source trên máy khác

### Kết luận ngắn gọn
**Có thể chạy được trên máy khác khi có source**, nhưng **không phải tải về bấm Run là chạy ngay lập tức**. Máy mới cần cài đặt môi trường và chạy bước khởi tạo cơ sở dữ liệu + khóa JWT một lần đầu.

### Các yếu tố phụ thuộc máy hiện tại đã phát hiện
1. **Backend là ASP.NET Core 8 + SQL Server (không phải chỉ riêng Android)**:
   - Source hiện tại gồm 2 phần tách biệt: `Android/` (Kotlin + Jetpack Compose) và `Backend/` (ASP.NET Core 8 + EF Core 8 + SQL Server).
   - File `Backend/src/ReMarket.Api/appsettings.json` đang cấu hình chuỗi kết nối:
     `Server=localhost;Database=ReMarketDemo;Trusted_Connection=True;TrustServerCertificate=True`
   - Nếu máy khác cài **SQL Server Express**, bắt buộc phải đổi thành `Server=localhost\SQLEXPRESS;...` (hoặc dùng SQL Authentication).
2. **JWT Signing Key không đi kèm trong source Git**:
   - Key ký token JWT được lưu trong `.NET user-secrets` của máy phát triển (`%APPDATA%\Microsoft\UserSecrets`), **không lưu trong repo**.
   - Máy mới bắt buộc phải chạy `./scripts/Initialize-Authentication.ps1` (hoặc đặt biến môi trường `Jwt__SigningKey`) trước khi chạy Backend.
3. **Database cần chạy Migration & Seed lần đầu**:
   - Backend cố tình không tự chạy migration khi khởi động bình thường. Máy mới cần chạy `./scripts/Initialize-Database.ps1 -SeedDemo` để tạo 48 bảng và dữ liệu mẫu.
4. **Cơ chế tự khởi động local chỉ hỗ trợ Windows**:
   - Trong `Android/app/build.gradle.kts`, task `prepareReMarketLocalApi` chỉ chạy khi `os.name` bắt đầu bằng `Windows` và dùng `powershell.exe`. Trên macOS/Linux cần tự chạy Backend riêng.
5. **Yêu cầu phiên bản công cụ tương đối cao**:
   - Android Gradle Wrapper `9.5.0`, AGP `9.3.3`, JDK `25` (`Android/gradle/gradle-daemon-jvm.properties`), Android SDK `37`, .NET SDK `8.0.4xx`.
   - File `Android/local.properties` chứa đường dẫn SDK riêng của từng máy (Android Studio tự cập nhật khi mở `Android/`).
6. **URL API mặc định phụ thuộc ADB Reverse**:
   - `Android/gradle.properties` đặt `REMARKET_API_BASE_URL=http://127.0.0.1:5080/`.
   - Nghĩa là điện thoại/Emulator **phải** chạy `adb reverse tcp:5080 tcp:5080` mới gọi được Backend. Nếu chạy Emulator không dùng ADB reverse, cần build với `-PREMARKET_API_BASE_URL=http://10.0.2.2:5080/`.

### Checklist để máy bất kỳ chạy được source
1. Cài **.NET 8 SDK**, **SQL Server 2022 (hoặc Express)**, **Android Studio** (JDK 25 + SDK 37).
2. Vào thư mục `Backend/`, cấu hình `ConnectionStrings__ReMarket`, chạy:
   - `./scripts/Initialize-Authentication.ps1`
   - `./scripts/Initialize-Database.ps1 -SeedDemo`
   - `dotnet run --project src/ReMarket.Api --no-launch-profile -- --urls http://127.0.0.1:5080`
3. Mở thư mục `Android/` trong Android Studio, kết nối Emulator/điện thoại (USB hoặc Wireless Debugging), bấm **Run**.

---

## 2. Kiểm tra khả năng API kết nối nhiều máy & nhiều tài khoản bằng APK

### Kết luận ngắn gọn
- **Về mặt kiến trúc Backend & Database**: **CÓ hỗ trợ hoàn toàn nhiều máy, nhiều tài khoản đăng nhập và thao tác song song.** Backend dùng JWT (Access Token + Refresh Token lưu theo từng phiên trong SQL Server), khóa giao dịch bằng `UPDLOCK/ROWLOCK` và `RowVersion` nên nhiều máy mua bán / chat / Smart Swap 3 bên cùng lúc hoàn toàn an toàn.
- **Về mặt file APK hiện tại (`app-debug.apk`)**: **CHƯA thể cài thẳng file APK hiện tại lên nhiều điện thoại khác nhau để dùng chung qua Wi-Fi ngay lập tức** do 4 cấu hình đang khóa cứng về `localhost`:

| # | Rào cản hiện tại | Vị trí file | Tác động |
|---|---|---|---|
| 1 | `REMARKET_API_BASE_URL=http://127.0.0.1:5080/` được gắn cứng vào `BuildConfig.API_BASE_URL` lúc build | `Android/gradle.properties` | Điện thoại cài APK mà không cắm ADB reverse sẽ gọi vào `127.0.0.1` của chính nó → lỗi mất kết nối |
| 2 | Backend chỉ lắng nghe `http://127.0.0.1:5080` và `AllowedHosts` chỉ cho `localhost;127.0.0.1;10.0.2.2` | `Backend/src/ReMarket.Api/appsettings.json` | Máy khác trong cùng Wi-Fi gọi vào IP LAN (VD `192.168.1.10:5080`) bị từ chối |
| 3 | `network_security_config.xml` chặn HTTP cleartext (`cleartextTrafficPermitted="false"`), chỉ mở cho `127.0.0.1`, `localhost`, `10.0.2.2` | `Android/app/src/debug/res/xml/network_security_config.xml` | Android 9+ tự chặn kết nối HTTP tới IP LAN (`http://192.168.x.x:5080/`) |
| 4 | Windows Firewall chưa mở cổng `5080` cho mạng nội bộ | Máy chạy Backend | Điện thoại cùng Wi-Fi không truy cập được cổng `5080` của PC |

### Cách triển khai để 1 file APK dùng được trên nhiều điện thoại (mức độ sinh viên)
- **Cách 1 (Cùng Wi-Fi / LAN — miễn phí, dễ làm nhất khi bảo vệ đồ án):**
  1. Xem IP LAN của máy tính chạy Backend bằng `ipconfig` (ví dụ `192.168.1.15`).
  2. Chạy Backend với `--urls http://0.0.0.0:5080` và mở `AllowedHosts: "*"` (chỉ trong Development), mở Inbound Port `5080` trên Windows Firewall.
  3. Thêm `<domain includeSubdomains="false">192.168.1.15</domain>` vào `network_security_config.xml`.
  4. Build APK với lệnh:
     `.\gradlew.bat :app:assembleDebug -PREMARKET_API_BASE_URL=http://192.168.1.15:5080/ -PREMARKET_AUTO_START_LOCAL=false`
  5. Gửi file `app-debug.apk` cho 3–5 điện thoại cùng Wi-Fi cài đặt → mỗi máy đăng nhập 1 tài khoản khác nhau và tương tác trực tiếp (chat, mua bán, trao đổi 1-1, Smart Swap 3 bên).
- **Cách 2 (Khác mạng Wi-Fi / dùng 4G — tiện khi test từ xa):**
  - Dùng **Cloudflare Tunnel** (`cloudflared tunnel --url http://127.0.0.1:5080`) hoặc **ngrok** để lấy domain HTTPS miễn phí (`https://xxx.trycloudflare.com/`).
  - Vì là HTTPS nên không bị chặn `network_security_config.xml` và không cần cùng Wi-Fi.

---

## 3. Mô tả chi tiết các file và hàm/chức năng trong ứng dụng

### A. Tầng khởi tạo & Cấu hình cốt lõi (`Android/.../com/ute/app_ban_do_cu/`)

| File | Nhiệm vụ & Các hàm / thành phần chính |
|---|---|
| `ReMarketApplication.kt` | Class `Application` khởi tạo `AppContainer` dùng chung toàn app. |
| `MainActivity.kt` | `ComponentActivity` chính: bật `enableEdgeToEdge()`, bắt Deep Link đặt lại mật khẩu (`remarket://tai-khoan/dat-lai-mat-khau`), khởi tạo 6 ViewModel (`TaiKhoanViewModel`, `BanHangViewModel`, `MuaBanViewModel`, `TraoDoiViewModel`, `SmartSwapViewModel`, `QuanTriViewModel`) và render `TaiKhoanApp`. |
| `core/di/AppContainer.kt` | Dependency Injection thủ công: tạo `PhienDataStore`, `OkHttpClient` (gắn Interceptor JWT + Authenticator tự refresh token), `Retrofit`, 7 API interface, 7 Repository và `ImageLoader` (Coil có gửi Bearer token). |
| `core/designsystem/ReMarketTheme.kt` | Bảng màu `ReMarketPalette` (xanh lá ReMarket `#28734F`, nền kem `#FCFDFB`), khoảng cách `ReMarketSpace`, font `ReMarketRoboto`, hàm `rmText(...)`, `ReMarketTheme`. |
| `core/designsystem/TaiKhoanComponents.kt` | Các UI component cơ bản: `RmButton`, `RmField`, `RmCard`, `RmNotice`, `RmLink`, `RmIcon`. |
| `core/designsystem/MarketplaceComponents.kt` | Các UI component thương mại: `RmBadge`, `RmIconTile`, `RmSectionTitle`, `RmKeyValue`, `RmProgress`, `RmTimelineItem`, `RmActionBar`, `RmEmptyIcon`, `RmChatBubble`. |
| `core/location/ViTriHelper.kt` *(Mới)* | Hỗ trợ định vị thuần Android SDK (`LocationManager` + `Geocoder`): `coQuyenViTri()`, `layViTriHienTai()`, `chuanHoaTinhThanh()`, `boDau()`, `khopKhuVuc()`, `tinhDiemGanNhat()`, danh sách `TINH_THANH_PHO_BIEN`. |

### B. Tầng dữ liệu (`data/` & `domain/`)

| File | Nhiệm vụ & Các hàm / thành phần chính |
|---|---|
| `data/local/PhienDataStore.kt` | Lưu phiên đăng nhập mã hóa (Access Token, Refresh Token) bằng Android Keystore + DataStore Preferences. |
| `data/remote/XacThucHttp.kt` | Interceptor tự động gắn header `Authorization: Bearer ...` và Authenticator tự gọi `/api/taikhoan/lammoi` khi token hết hạn (401). |
| `data/remote/*Api.kt` (7 file) | Định nghĩa Retrofit endpoint: `ReMarketApi` (trạng thái hệ thống), `TaiKhoanApi` (đăng nhập/đăng ký/hồ sơ/đổi mật khẩu), `TinDangApi` (trang chủ/danh mục/tìm kiếm/đăng tin/ảnh), `MuaBanApi` (chat/phiếu giảm giá/đơn hàng/thanh toán/vận chuyển/đánh giá/hỗ trợ), `TraoDoiApi` (tin trao đổi 1-1/đề nghị/giao nhận), `SmartSwapApi` (tìm vòng 3 bên/đồng thuận/chat nhóm/vận chuyển 3 chặng), `QuanTriApi` (dashboard/duyệt tin/quản lý user/tranh chấp/danh mục). |
| `data/repository/*RepositoryImpl.kt` (7 file) | Triển khai các Repository interface, chuyển đổi tham số lọc, multipart upload ảnh và gọi Retrofit API tương ứng. |
| `domain/model/*Models.kt` (7 file) | Các `data class` DTO/Model cho Tài khoản, Tin đăng (`TinDang`, `BoLocSanPham`), Mua bán (`DonMua`, `BaoGia`, `HoiThoai`), Trao đổi 1-1, Smart Swap, Quản trị và Trạng thái kết nối. |
| `domain/repository/*Repository.kt` (7 file) | Interface tầng Domain tách biệt ViewModel khỏi tầng mạng Retrofit. |

### C. Tầng tính năng & Giao diện (`feature/`)

| Module | File | Nhiệm vụ & Các hàm / màn hình chính |
|---|---|---|
| **Bootstrap** | `KhoiTaoScreen.kt`, `KhoiTaoViewModel.kt` | Màn hình kiểm tra kết nối máy chủ ban đầu. |
| **Auth** | `TaiKhoanViewModel.kt`, `TaiKhoanApp.kt`, `AuthScreens.kt` | Quản lý phiên đăng nhập (`khoiPhuc()`, `dangNhap()`, `dangKy()`, `quenMatKhau()`, `doiMatKhau()`, `dangXuat()`), điều phối chuyển đổi giữa 6 phân hệ chính và các màn hình Đăng nhập / Đăng ký / Quên mật khẩu. |
| **Account** | `HoSoScreens.kt`, `TrangChinhScreens.kt` | `HoSoScreen` (xem hồ sơ), `SuaHoSoScreen` (cập nhật họ tên, email, SĐT, tỉnh/thành phố, địa chỉ, ảnh đại diện), `CaiDatScreen` (menu tiện ích, bảo mật, đăng xuất). |
| **Catalog** | `BanHangViewModel.kt`, `BanHangApp.kt`, `BanHangComponents.kt`, `KhamPhaScreens.kt`, `TinDangScreens.kt`, `QuanLyTinScreens.kt` | Trang chủ (`HomeSanPhamScreen`, `ThanhKhuVucGanBan`), Danh mục (`DanhMucScreen`), Tìm kiếm & Bộ lọc (`DanhSachScreen`, `BoLocSheet` với lọc vị trí gần tôi, tỉnh/quận, giá, tình trạng, sắp xếp), Đăng/Sửa/Xem trước tin (`FormTinScreen`, `ChiTietTinScreen`), Quản lý tin của tôi (`TinCuaToiScreen`), Kiểm duyệt tin (`DuyetTinScreen`). |
| **Commerce** | `MuaBanViewModel.kt`, `MuaBanApp.kt`, `MuaBanComponents.kt`, `GiaoNhanThanhToan.kt` *(Mới)*, `DonHangScreens.kt`, `ChatScreens.kt`, `HoTroScreens.kt` | Hộp thư & Chat thương lượng giá (`HoiThoaiListScreen`, `ChatMuaScreen`, `PhieuScreen`), Đặt hàng & Thanh toán (`CheckoutScreen`, `ChonHinhThucGiaoHang`, `ChonPhuongThucThanhToan`), Quản lý & Chi tiết đơn hàng (`DonHangListScreen`, `DonHangDetailScreen` hỗ trợ cả Online & Offline), Đánh giá (`DanhGiaScreen`), Yêu cầu hỗ trợ (`HoTroListScreen`, `TaoHoTroScreen`, `HoTroDetailScreen`). |
| **Exchange** | `TraoDoiViewModel.kt`, `TraoDoiApp.kt`, `TraoDoiComponents.kt`, `TraoDoiExplore.kt`, `TraoDoiListingScreens.kt`, `TraoDoiOfferScreens.kt` | Khám phá đồ trao đổi 1-1 (`TraoDoiExplore`, `TraoDoiFilter`), Đăng tin trao đổi, Chọn món đổi (`ChonMonScreen`), Tạo/Đề xuất lại đề nghị (`DeNghiFormScreen` hỗ trợ Gặp mặt trực tiếp & Giao vận chuyển Online), Bàn giao & Bằng chứng (`GiaoNhanTraoDoiScreen`), Đánh giá đối tác. |
| **Smart Swap** | `SmartSwapViewModel.kt`, `SmartSwapApp.kt`, `SmartSwapComponents.kt`, `SmartSwapDiscovery.kt`, `SmartSwapCircle.kt`, `SmartSwapChat.kt`, `SmartSwapDeliveryScreens.kt` | Tìm vòng trao đổi 3 bên (`SsFind`, `SsMatches`, `SsPreviewScreen`), Xác nhận đồng thuận 3 bên (`SsCircleScreen`), Chat nhóm & Đề xuất tiền bù (`SsChatScreen`, `SsCompensation`), Giao nhận 3 chặng & Bằng chứng (`SsDeliveryScreen`, `SsContactScreen`, `SsIssueScreen`, `SsReviewScreen`). |
| **Admin** | `QuanTriViewModel.kt`, `QuanTriApp.kt`, `QuanTriComponents.kt`, `QuanTriDashboard.kt`, `QuanTriManagement.kt`, `QuanTriTransactions.kt`, `TaiKhoanQuanTriScreen.kt` | Bảng điều khiển quản trị: thống kê tổng quan, quản lý người dùng (khóa/mở khóa), duyệt/ẩn tin đăng, quản lý danh mục, theo dõi giao dịch & xử lý khiếu nại tranh chấp. |

### D. Tóm tắt Backend (`Backend/src/`)
- `ReMarket.Domain`: Thực thể CSDL (48 bảng) và Enum trạng thái.
- `ReMarket.Application`: DTO request/response và rule xử lý lỗi nghiệp vụ.
- `ReMarket.Infrastructure`: `ReMarketDbContext` (EF Core 8 + 11 Migrations), các service nghiệp vụ (`TinDangService`, `MuaBanService`, `TraoDoiService`, `TimSmartSwapService`, `VongSmartSwapService`, `QuanTriService`), Seeding dữ liệu demo.
- `ReMarket.Api`: Controllers REST API, xác thực JWT, Rate Limiting, Background Workers tự động hủy đơn/đề nghị hết hạn.

---

## 4. Các nâng cấp đã thực hiện trong đợt này (100% Kotlin Android)

1. **Chuẩn hóa toàn bộ câu chữ tự nhiên như ứng dụng thương mại thật**:
   - Đã rà soát toàn bộ 70+ file `.kt` và loại bỏ hoàn toàn các cụm từ mang tính thử nghiệm (`"mô phỏng"`, `"không trừ tiền thật"`, `"khoản giữ mô phỏng"`, `"vận chuyển mô phỏng"`, `"mã mô phỏng"`...) ở cả luồng Mua bán, Smart Swap và Quản trị.
   - Bổ sung bộ chuẩn hóa hiển thị `lamSachChuHeThong()` để tự động làm sạch cả các mô tả lịch sử cũ trả về từ Backend.
   - Thay hộp chọn thanh toán cũ bằng **Phương thức thanh toán thực tế**: *Ví MoMo*, *Thẻ tín dụng / Ghi nợ (Visa, Mastercard, JCB)*, *Chuyển khoản ngân hàng (VietQR)*, *Ví ZaloPay*, *Thanh toán khi nhận hàng (COD)* (khi giao Online) và *Tiền mặt khi gặp mặt* (khi gặp Offline).
2. **Nâng cấp hệ thống giao hàng Online & Offline**:
   - Màn hình **Xác nhận mua hàng (`CheckoutScreen`)** hỗ trợ chọn 2 hình thức:
     - **Giao hàng tận nơi (Online)**: chọn gói *Giao hàng tiêu chuẩn (2–3 ngày)* hoặc *Giao hàng nhanh (1–2 ngày)*, nhập địa chỉ nhận hàng.
     - **Gặp mặt trực tiếp (Offline)**: nhập điểm hẹn gặp mặt (cổng trường, quán cà phê, TTTM...) và khung giờ hẹn dự kiến.
   - Màn hình **Chi tiết đơn hàng (`DonHangDetailScreen`)** & **Danh sách đơn (`DonHangListScreen`)** hiển thị rõ badge hình thức giao nhận, phương thức thanh toán, và tự động điều chỉnh nút thao tác của người bán theo đúng hình thức Online/Offline.
   - Màn hình **Tạo đề nghị Trao đổi 1-1 (`DeNghiFormScreen`)** cũng được nâng cấp cho phép chọn *Gặp mặt trực tiếp (Offline)* hoặc *Giao vận chuyển (Online)*.
3. **Nâng cấp lọc vị trí gần mình & Bộ lọc đa tiêu chí**:
   - Tạo `ViTriHelper.kt` dùng `LocationManager` + `Geocoder` thuần Android SDK (không cần API key trả phí, phù hợp đồ án sinh viên) và thêm quyền `ACCESS_COARSE_LOCATION`.
   - Thêm thanh **"Gần bạn · [Tỉnh/Thành]"** gọn gàng trên Trang chủ (`HomeSanPhamScreen`) để xem nhanh mặt hàng gần khu vực của mình.
   - Nâng cấp thanh lọc & `BoLocSheet` trong `DanhSachScreen`:
     - Chip 1 chạm **"Gần tôi"** (tự lấy GPS/Mạng hoặc fallback về khu vực trong Hồ sơ cá nhân).
     - Nút **"Dùng vị trí hiện tại (Gần tôi)"**, dãy chip chọn nhanh 10 tỉnh/thành phố phổ biến, lọc sâu theo **Quận / Huyện**.
     - **Mức giá nhanh** (*Dưới 500k*, *500k – 2tr*, *2tr – 5tr*, *Trên 5tr*) kết hợp nhập tay từ/đến.
     - Chọn nhanh **Tình trạng** bằng chip, nút **Xóa lọc** nhanh, và tùy chọn sắp xếp **"Gần tôi nhất"**.
     - Gắn nhãn **"Gần bạn"** trên thẻ sản phẩm (`TheSanPham`) cùng khu vực với người dùng.
   - Bổ sung trường **Tỉnh / Thành phố** trong màn hình **Chỉnh sửa hồ sơ (`SuaHoSoScreen`)** và nâng cấp chip chọn nhanh khu vực trong **Khám phá Trao đổi (`TraoDoiExplore`)**.
4. **Tinh chỉnh giao diện hài hòa**:
   - Giữ nguyên bộ màu xanh lá/kem và bố cục quen thuộc của ReMarket; đồng bộ bo góc, khoảng cách, badge trạng thái/giao nhận và trải nghiệm thao tác một tay.

---

## 5. Đề xuất các hạng mục nên xem xét thêm / sửa đổi tiếp theo

Dưới đây là các đề xuất sắp xếp theo mức độ ưu tiên để bạn cân nhắc xem có muốn thực hiện tiếp hay không:

### Ưu tiên Cao (Nên làm nếu muốn demo nhiều máy & hoàn chỉnh đồ án)
1. **Thêm màn hình/mục cấu hình Địa chỉ Server ngay trong App (chỉ cần Kotlin)**:
   - *Vấn đề*: Hiện tại muốn đổi IP LAN (ví dụ đổi Wi-Fi từ nhà sang trường) phải build lại APK.
   - *Đề xuất*: Thêm nút nhỏ "Cài đặt máy chủ" (lưu vào DataStore) ở màn hình Đăng nhập để nhập nhanh `http://192.168.x.x:5080/` → chỉ cần build 1 file APK duy nhất, cài lên bao nhiêu máy cũng dùng được ở bất kỳ mạng Wi-Fi nào.
2. **Hoàn thiện 3 mục đang bị khóa (`enabled = false`) trong màn hình Cài đặt (`HoSoScreens.kt`)**:
   - Hiện tại *Xác minh liên hệ*, *Chính sách bảo mật* và *Xóa tài khoản* đang bị mờ không bấm được.
   - *Đề xuất*: Mở bấm cho *Chính sách bảo mật* (hiện màn hình/dialog nội dung rõ ràng), *Xác minh liên hệ* (hiển thị trạng thái & hướng dẫn), và *Xóa tài khoản* (hiển thị hộp thoại xác nhận hoặc gửi yêu cầu).
3. **Nâng cấp Backend + SQL thật cho Giao hàng Online/Offline & Tọa độ GPS (nếu bạn cho phép sửa thêm phần Backend/SQL)**:
   - Hiện tại để giữ đúng yêu cầu *chỉ sửa Kotlin*, app đang đóng gói hình thức giao nhận & phương thức thanh toán vào trường `DiaChiNhan` của `DonHang` (nên phí vận chuyển vẫn giữ nguyên theo `Commerce:ShippingFee` của Backend).
   - *Đề xuất nếu mở rộng SQL*: Thêm cột `HinhThucGiaoHang`, `PhuongThucThanhToan` vào bảng `DonHang` (để phí ship = `0 đ` thật khi chọn Gặp mặt trực tiếp), và thêm cột `ViDo`, `KinhDo` vào bảng `TinDang` để tính khoảng cách chính xác theo km (ví dụ `Cách bạn 2.3 km`).

### Ưu tiên Trung bình (Tăng trải nghiệm giống app thương mại thực tế)
4. **Tính năng Lưu tin / Yêu thích (Bookmark)**:
   - Cho phép người mua bấm biểu tượng trái tim để lưu món đồ quan tâm và xem lại trong tab Cá nhân.
5. **Nén ảnh trước khi tải lên & Xem ảnh phóng to (Fullscreen Zoom)**:
   - Nén ảnh từ camera điện thoại (thường 4–8 MB) xuống ~300–500 KB bằng `BitmapFactory` trong Kotlin giúp upload nhanh hơn nhiều và tránh lỗi vượt 5 MB.
   - Bấm vào ảnh ở Chi tiết sản phẩm để phóng to xem kỹ vết trầy xước (rất cần cho app đồ cũ).
6. **Chấm đỏ thông báo chưa đọc (Badge) trên Bottom Navigation**:
   - Hiển thị số tin nhắn chưa đọc ngay trên icon tab **Tin nhắn** và nút chuông thông báo trên **Trang chủ**.

### Ưu tiên Mở rộng (Nếu còn thời gian)
7. **Sổ địa chỉ giao hàng / Điểm hẹn quen thuộc**:
   - Lưu sẵn 2–3 địa chỉ (nhà riêng, ký túc xá, cổng trường) trong DataStore để chọn 1 chạm khi đặt hàng.
8. **Chế độ Sáng / Tối (Dark Mode) hoặc cỡ chữ linh hoạt**:
   - Tận dụng sẵn `MaterialTheme` trong `ReMarketTheme.kt` để bổ sung Dark Mode nếu cần điểm cộng giao diện.
