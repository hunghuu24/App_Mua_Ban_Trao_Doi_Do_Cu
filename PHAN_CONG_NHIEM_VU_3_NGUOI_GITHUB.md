# Phân tích Nhiệm vụ & Kế hoạch Đẩy Source Code GitHub (Nhóm 3 Người) — ReMarket

> Tài liệu này chia toàn bộ source code dự án **ReMarket** (Android Kotlin + Backend ASP.NET Core 8 + SQL Server + Kiểm thử) cho **3 thành viên** theo **5 giai đoạn** rõ ràng, cân bằng khối lượng (~33% mỗi người), kèm danh sách **file source code cụ thể từng người từng giai đoạn** và quy trình Git/GitHub để đẩy code không bị xung đột (conflict).

---

## 1. Tổng quan phân vai 3 thành viên

| Thành viên | Vai trò chính | Phân hệ phụ trách (Android + Backend) | Tỷ trọng |
|---|---|---|---|
| **Thành viên 1 (TV1)** | **Trưởng nhóm · Nền tảng, Tài khoản & Danh mục sản phẩm** | Khởi tạo repo, Design System, DI, Xác thực JWT, Hồ sơ cá nhân, Danh mục & Tin đăng, Lọc vị trí gần mình, Merge `main` | ~34% |
| **Thành viên 2 (TV2)** | **Mua bán, Chat thương lượng, Đơn hàng & Hỗ trợ** | Hộp thư & Chat thương lượng, Phiếu giảm giá, Đặt hàng Online/Offline, Thanh toán, Vận chuyển đơn hàng, Đánh giá, Yêu cầu hỗ trợ | ~33% |
| **Thành viên 3 (TV3)** | **Trao đổi 1–1, Smart Swap 3 bên & Quản trị Admin** | Trao đổi 1–1 (đề nghị, thương lượng, bàn giao), Smart Swap 3 bên (thuật toán tìm vòng, đồng thuận, chat nhóm, giao nhận 3 chặng), Quản trị Admin | ~33% |

---

## 2. Quy ước nhánh GitHub & Quy tắc tránh Conflict

### Cấu trúc nhánh
- `main`: nhánh ổn định cuối mỗi giai đoạn (chỉ merge qua Pull Request sau khi build xanh).
- `dev`: nhánh tích hợp chung (tùy chọn, hoặc merge trực tiếp PR vào `main` theo thứ tự TV1 → TV2 → TV3).
- Nhánh cá nhân theo từng giai đoạn:
  - `tv1/gd1-core-auth`, `tv1/gd2-catalog`, ..., `tv1/gd5-location-polish`
  - `tv2/gd1-db-commerce`, `tv2/gd2-chat-offer`, ..., `tv2/gd5-payment-delivery`
  - `tv3/gd1-db-exchange`, `tv3/gd2-exchange-1v1`, ..., `tv3/gd5-admin-qa`

### Quy tắc xử lý file dùng chung (Shared Files)
Chỉ có 5 file đầu mối dùng chung:
1. `Android/.../MainActivity.kt`
2. `Android/.../core/di/AppContainer.kt`
3. `Android/.../feature/auth/TaiKhoanApp.kt`
4. `Backend/src/ReMarket.Api/Program.cs`
5. `Backend/src/ReMarket.Infrastructure/Persistence/ReMarketDbContext.cs`

**Nguyên tắc**: Ở cuối mỗi giai đoạn, **TV1 merge trước**, sau đó **TV2 pull `main` → đăng ký thêm route/DI của mình → tạo PR**, cuối cùng **TV3 pull `main` → đăng ký thêm route/DI của mình → tạo PR**. Nhờ vậy mỗi người chỉ thêm vài dòng vào file đầu mối và không bao giờ đè code nhau.

---

## 3. Phân chia công việc & Source code theo từng giai đoạn

---

### GIAI ĐOẠN 1: Khởi tạo dự án, Cơ sở dữ liệu, Design System & Xác thực tài khoản (Tuần 1–2)

#### Thành viên 1 — Khởi tạo cấu trúc dự án, Design System & Luồng Tài khoản (Auth/Account)
- **Nhiệm vụ**:
  - Khởi tạo cấu trúc repo `Android/` và `Backend/`, cấu hình Gradle, Manifest, Theme, màu sắc, bộ component dùng chung.
  - Xây dựng xác thực JWT (đăng ký, đăng nhập, refresh token, quên/đặt lại mật khẩu, hồ sơ cá nhân, đổi ảnh đại diện).
- **Nhánh Git**: `tv1/gd1-core-auth`
- **Source code đẩy lên GitHub**:
  - **Root & Cấu hình**:
    - `.gitignore`, `README.md`, `Start-ReMarket.cmd`
    - `Android/build.gradle.kts`, `Android/settings.gradle.kts`, `Android/gradle.properties`, `Android/gradlew`, `Android/gradlew.bat`, `Android/app/build.gradle.kts`
    - `Android/app/src/main/AndroidManifest.xml`, `Android/app/src/debug/AndroidManifest.xml`, `Android/app/src/debug/res/xml/network_security_config.xml`
    - `Android/app/src/main/res/**` (drawable, font, values)
  - **Android Kotlin**:
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/ReMarketApplication.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/MainActivity.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/core/di/AppContainer.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/core/designsystem/ReMarketTheme.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/core/designsystem/TaiKhoanComponents.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/core/designsystem/MarketplaceComponents.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/local/PhienDataStore.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/remote/XacThucHttp.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/remote/ReMarketApi.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/remote/TaiKhoanApi.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/repository/HeThongRepositoryImpl.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/repository/TaiKhoanRepositoryImpl.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/model/TrangThaiKetNoi.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/model/TaiKhoanModels.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/repository/HeThongRepository.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/repository/TaiKhoanRepository.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/bootstrap/KhoiTaoScreen.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/bootstrap/KhoiTaoViewModel.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/auth/AuthScreens.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/auth/TaiKhoanApp.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/auth/TaiKhoanViewModel.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/account/HoSoScreens.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/account/TrangChinhScreens.kt`
  - **Backend**:
    - `Backend/ReMarket.sln`, `Backend/src/ReMarket.Api/Program.cs`, `Backend/src/ReMarket.Api/appsettings.json`
    - `Backend/src/ReMarket.Api/Authentication/CauHinhXacThuc.cs`, `XuLyLoiTaiKhoan.cs`
    - `Backend/src/ReMarket.Api/Controllers/TaiKhoanController.cs`, `TrangChinhController.cs`
    - `Backend/src/ReMarket.Application/HeThong/TrangThaiHeThongDto.cs`, `TaiKhoan/HopDongTaiKhoan.cs`
    - `Backend/src/ReMarket.Domain/Enums/TrangThai.cs`, `Models/IThucThe.cs`, `Models/TaiKhoan/*.cs`
    - `Backend/src/ReMarket.Infrastructure/Persistence/ReMarketDbContext.cs`, `ReMarketDbContextFactory.cs`
    - `Backend/src/ReMarket.Infrastructure/Configurations/NguoiDung*.cs`, `HoSoCaNhanConfiguration.cs`, `PhienDangNhapConfiguration.cs`, `VaiTroConfiguration.cs`, `YeuCauDatLaiMatKhauConfiguration.cs`
    - `Backend/src/ReMarket.Infrastructure/Persistence/Migrations/20261107151401_KhoiTaoCoSoDuLieu*`, `20261107151408_ThemRangBuocNghiepVu*`, `20261107155311_TaiKhoanJwtVaKhoiPhuc*`
- **Commit gợi ý**: `feat(core-auth): khoi tao cau truc Android/Backend, Design System va xac thuc JWT`

#### Thành viên 2 — Thiết kế thực thể CSDL nhóm Mua bán, Chat, Đơn hàng & Hỗ trợ
- **Nhiệm vụ**:
  - Thiết kế Entity & EF Core Configuration cho nhóm Giao dịch, Chat, Đơn hàng, Thanh toán, Vận chuyển, Đánh giá, Hỗ trợ.
  - Chuẩn bị tài liệu thiết kế CSDL & dữ liệu mẫu cho luồng Mua bán.
- **Nhánh Git**: `tv2/gd1-db-commerce`
- **Source code đẩy lên GitHub**:
  - `Backend/src/ReMarket.Domain/Models/Chat/*.cs`
  - `Backend/src/ReMarket.Domain/Models/DonHang/*.cs`
  - `Backend/src/ReMarket.Domain/Models/GiaoDich/*.cs`
  - `Backend/src/ReMarket.Domain/Models/DanhGia/*.cs`
  - `Backend/src/ReMarket.Domain/Models/HoTro/*.cs`
  - `Backend/src/ReMarket.Domain/Models/VanChuyen/*.cs`
  - `Backend/src/ReMarket.Infrastructure/Configurations/DonHangConfiguration.cs`, `MuaBanConfiguration.cs`, `GiaoDichConfiguration.cs`, `GiuChoSanPhamConfiguration.cs`, `ThanhVienGiaoDichConfiguration.cs`, `ThanhToanConfiguration.cs`, `VanChuyenMoPhongConfiguration.cs`, `LichSuVanChuyenConfiguration.cs`, `TinNhanConfiguration.cs`, `TepTinNhanConfiguration.cs`, `ThanhVienTroChuyenConfiguration.cs`, `ThongBaoConfiguration.cs`, `DanhGia*.cs`, `TieuChiDanhGiaConfiguration.cs`, `YeuCauHoTroConfiguration.cs`, `PhanHoiHoTroConfiguration.cs`, `XacNhanGiaoNhanConfiguration.cs`
  - `docs/COMMERCE.md`
- **Commit gợi ý**: `feat(db-commerce): thiet ke entity va cau hinh EF Core cho mua ban, chat, don hang`

#### Thành viên 3 — Thiết kế thực thể CSDL nhóm Trao đổi, Smart Swap, Khiếu nại & Quản trị
- **Nhiệm vụ**:
  - Thiết kế Entity & EF Core Configuration cho nhóm Trao đổi 1–1, Smart Swap 3 bên, Khiếu nại tranh chấp và Nhật ký Quản trị.
  - Chuẩn bị script khởi tạo local/database và dữ liệu seeding.
- **Nhánh Git**: `tv3/gd1-db-exchange-admin`
- **Source code đẩy lên GitHub**:
  - `Backend/src/ReMarket.Domain/Models/TraoDoi/*.cs`
  - `Backend/src/ReMarket.Domain/Models/SmartSwap/*.cs`
  - `Backend/src/ReMarket.Domain/Models/KhieuNai/*.cs`
  - `Backend/src/ReMarket.Domain/Models/QuanTri/*.cs`
  - `Backend/src/ReMarket.Infrastructure/Configurations/DeNghiTraoDoiConfiguration.cs`, `PhienBanThoaThuanConfiguration.cs`, `DongYThoaThuanConfiguration.cs`, `TienBuConfiguration.cs`, `VongSmartSwapConfiguration.cs`, `ThanhVienVongConfiguration.cs`, `ThongTinGiaoNhanSmartSwapConfiguration.cs`, `KhieuNaiConfiguration.cs`, `PhanHoiKhieuNaiConfiguration.cs`, `QuyetDinhXuLyConfiguration.cs`, `KhoaTaiKhoanConfiguration.cs`, `NhatKyKiemDuyetConfiguration.cs`, `NhatKyQuanTriConfiguration.cs`
  - `Backend/src/ReMarket.Infrastructure/Seeding/DuLieuMau.cs`
  - `tools/ReMarketLocal.Common.ps1`, `tools/Start-ReMarketLocal.ps1`, `tools/Watch-ReMarketLocal.ps1`, `tools/Stop-ReMarketWatcher.ps1`
- **Commit gợi ý**: `feat(db-swap-admin): thiet ke entity trao doi, smart swap, khieu nai va script seeding`

---

### GIAI ĐOẠN 2: Danh mục sản phẩm, Đăng tin, Tìm kiếm & Khung giao diện chính (Tuần 3–4)

#### Thành viên 1 — Toàn bộ phân hệ Catalog (Trang chủ, Danh mục, Đăng/Sửa tin, Quản lý tin)
- **Nhiệm vụ**:
  - Xây dựng API và màn hình Android cho Trang chủ, Danh mục sản phẩm, Tìm kiếm/Lọc cơ bản, Đăng tin (tải nhiều ảnh, chọn ảnh bìa), Xem trước, Quản lý tin của tôi và Duyệt tin cơ bản.
- **Nhánh Git**: `tv1/gd2-catalog`
- **Source code đẩy lên GitHub**:
  - **Android Kotlin**:
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/remote/TinDangApi.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/repository/TinDangRepositoryImpl.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/model/TinDangModels.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/repository/TinDangRepository.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/catalog/BanHangApp.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/catalog/BanHangComponents.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/catalog/BanHangViewModel.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/catalog/KhamPhaScreens.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/catalog/TinDangScreens.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/catalog/QuanLyTinScreens.kt`
  - **Backend**:
    - `Backend/src/ReMarket.Domain/Models/SanPham/*.cs`
    - `Backend/src/ReMarket.Application/SanPham/HopDongTinDang.cs`
    - `Backend/src/ReMarket.Infrastructure/Configurations/AnhSanPhamConfiguration.cs`, `DanhMucConfiguration.cs`, `SanPhamConfiguration.cs`, `TinDangConfiguration.cs`, `NhuCauTraoDoiConfiguration.cs`
    - `Backend/src/ReMarket.Infrastructure/SanPham/KhoAnhSanPham.cs`, `TinDangService.cs`
    - `Backend/src/ReMarket.Api/Controllers/TinDangController.cs`
    - `Backend/src/ReMarket.Infrastructure/Persistence/Migrations/20261108165930_TinDangMuaBan*`
- **Commit gợi ý**: `feat(catalog): hoan thien trang chu, danh muc, dang tin va quan ly tin dang`

#### Thành viên 2 — Chat thương lượng, Hộp thư & Phiếu giảm giá
- **Nhiệm vụ**:
  - Xây dựng API và giao diện Android cho Hộp thư tin nhắn, Chat giữa người mua & người bán (gửi chữ + gửi ảnh), tạo và chấp nhận/từ chối Phiếu thương lượng giảm giá.
- **Nhánh Git**: `tv2/gd2-chat-negotiation`
- **Source code đẩy lên GitHub**:
  - **Android Kotlin**:
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/remote/MuaBanApi.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/repository/MuaBanRepositoryImpl.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/model/MuaBanModels.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/repository/MuaBanRepository.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/commerce/MuaBanComponents.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/commerce/ChatScreens.kt`
  - **Backend**:
    - `Backend/src/ReMarket.Application/MuaBan/HopDongMuaBan.cs`
    - `Backend/src/ReMarket.Infrastructure/Commerce/KhoaTonKho.cs`
    - `Backend/src/ReMarket.Infrastructure/Commerce/ThuongLuongService.cs`
    - `Backend/src/ReMarket.Infrastructure/Persistence/Migrations/20261110141612_MuaBanThuongLuongVaHoTro*`
- **Commit gợi ý**: `feat(commerce-chat): xay dung hop thu, chat thuong luong va phieu giam gia`

#### Thành viên 3 — Khám phá & Đăng tin Trao đổi 1–1
- **Nhiệm vụ**:
  - Xây dựng tầng API/Repository/Model cho Trao đổi 1–1, màn hình Khám phá đồ trao đổi, Đăng tin trao đổi (kèm nhu cầu mong muốn, cho phép bù tiền, bật Smart Swap) và Quản lý tin trao đổi của tôi.
- **Nhánh Git**: `tv3/gd2-exchange-listings`
- **Source code đẩy lên GitHub**:
  - **Android Kotlin**:
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/remote/TraoDoiApi.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/repository/TraoDoiRepositoryImpl.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/model/TraoDoiModels.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/repository/TraoDoiRepository.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/exchange/TraoDoiComponents.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/exchange/TraoDoiExplore.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/exchange/TraoDoiListingScreens.kt`
  - **Backend**:
    - `Backend/src/ReMarket.Application/TraoDoi/HopDongTraoDoi.cs`
    - `Backend/src/ReMarket.Infrastructure/Exchange/TraoDoiRead.cs`
    - `Backend/src/ReMarket.Infrastructure/Persistence/Migrations/20261111155701_TraoDoiMotMot*`
- **Commit gợi ý**: `feat(exchange): xay dung man hinh kham pha va dang tin trao doi 1-1`

---

### GIAI ĐOẠN 3: Luồng Đơn hàng Mua bán, Hỗ trợ & Luồng Đề nghị Trao đổi 1–1 (Tuần 5–6)

#### Thành viên 1 — Tích hợp điều hướng liên phân hệ & Rà soát bảo mật/tài khoản
- **Nhiệm vụ**:
  - Kết nối điều hướng xuyên suốt giữa `BanHangApp` ↔ `MuaBanApp` ↔ `TraoDoiApp` trong `TaiKhoanApp.kt` và `AppContainer.kt`.
  - Hoàn thiện kiểm tra phiên hết hạn, khóa tài khoản, và viết test cho Tài khoản + Sản phẩm.
- **Nhánh Git**: `tv1/gd3-navigation-integration`
- **Source code đẩy lên GitHub**:
  - Cập nhật `Android/app/src/main/java/com/ute/app_ban_do_cu/MainActivity.kt`
  - Cập nhật `Android/app/src/main/java/com/ute/app_ban_do_cu/core/di/AppContainer.kt`
  - Cập nhật `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/auth/TaiKhoanApp.kt`
  - `Android/app/src/androidTest/java/com/ute/app_ban_do_cu/TaiKhoanEndToEndTest.kt`
  - `Android/app/src/androidTest/java/com/ute/app_ban_do_cu/SanPhamEndToEndTest.kt`
  - `docs/ACCOUNTS.md`, `docs/CATALOG.md`
- **Commit gợi ý**: `feat(core): tich hop dieu huong lien phan he va test luong tai khoan/san pham`

#### Thành viên 2 — Hoàn thiện Đơn hàng, Thanh toán, Vận chuyển, Đánh giá & Hỗ trợ
- **Nhiệm vụ**:
  - Hoàn thiện toàn bộ luồng Mua bán: báo giá, đặt hàng, giữ chỗ 15 phút, thanh toán, cập nhật vận chuyển, xác nhận nhận hàng, đánh giá sản phẩm/người bán và gửi/theo dõi Yêu cầu hỗ trợ.
- **Nhánh Git**: `tv2/gd3-orders-support`
- **Source code đẩy lên GitHub**:
  - **Android Kotlin**:
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/commerce/MuaBanViewModel.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/commerce/MuaBanApp.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/commerce/DonHangScreens.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/commerce/HoTroScreens.kt`
  - **Backend**:
    - `Backend/src/ReMarket.Infrastructure/Commerce/MuaBanService.cs`
    - `Backend/src/ReMarket.Infrastructure/Commerce/MuaBanDocService.cs`
    - `Backend/src/ReMarket.Api/Controllers/MuaBanController.cs`
    - `Backend/src/ReMarket.Api/Authentication/HetHanDonHangWorker.cs`
    - `Backend/src/ReMarket.Infrastructure/Persistence/Migrations/20261110141855_ThuTuLichSuMoPhong*`
- **Commit gợi ý**: `feat(commerce): hoan thien dat hang, thanh toan, van chuyen, danh gia va ho tro`

#### Thành viên 3 — Hoàn thiện Đề nghị Trao đổi 1–1, Bàn giao & Đánh giá đối tác
- **Nhiệm vụ**:
  - Hoàn thiện chọn món đổi, gửi đề nghị, đề xuất lại phiên bản mới, đồng ý/từ chối/hủy, tải ảnh bằng chứng giao nhận, xác nhận 2 bên và đánh giá sau trao đổi.
- **Nhánh Git**: `tv3/gd3-exchange-workflow`
- **Source code đẩy lên GitHub**:
  - **Android Kotlin**:
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/exchange/TraoDoiViewModel.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/exchange/TraoDoiApp.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/exchange/TraoDoiOfferScreens.kt`
  - **Backend**:
    - `Backend/src/ReMarket.Infrastructure/Exchange/TraoDoiService.cs`
    - `Backend/src/ReMarket.Infrastructure/Exchange/TraoDoiActions.cs`
    - `Backend/src/ReMarket.Infrastructure/Exchange/TraoDoiEvidence.cs`
    - `Backend/src/ReMarket.Api/Controllers/TraoDoiController.cs`
    - `Backend/src/ReMarket.Api/Authentication/HetHanTraoDoiWorker.cs`
  - `docs/EXCHANGE.md`
- **Commit gợi ý**: `feat(exchange): hoan thien luong de nghi, thuong luong, ban giao va danh gia 1-1`

---

### GIAI ĐOẠN 4: Smart Swap 3 bên & Phân hệ Quản trị Admin (Tuần 7–8)

#### Thành viên 1 — Phân hệ Quản trị Admin (Dashboard, Quản lý User, Duyệt tin & Danh mục)
- **Nhiệm vụ**:
  - Xây dựng giao diện và API Quản trị: Dashboard thống kê, khóa/mở khóa tài khoản, duyệt/ẩn tin đăng, CRUD danh mục và tài khoản quản trị.
- **Nhánh Git**: `tv1/gd4-admin-core`
- **Source code đẩy lên GitHub**:
  - **Android Kotlin**:
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/remote/QuanTriApi.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/repository/QuanTriRepositoryImpl.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/model/QuanTriModels.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/repository/QuanTriRepository.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/admin/QuanTriViewModel.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/admin/QuanTriApp.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/admin/QuanTriComponents.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/admin/QuanTriDashboard.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/admin/QuanTriManagement.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/admin/TaiKhoanQuanTriScreen.kt`
  - **Backend**:
    - `Backend/src/ReMarket.Application/QuanTri/HopDongQuanTri.cs`
    - `Backend/src/ReMarket.Infrastructure/QuanTri/QuanTriService.cs`, `QuanTriListings.cs`, `QuanTriCategories.cs`
    - `Backend/src/ReMarket.Api/Controllers/QuanTriController.cs`
    - `Backend/src/ReMarket.Api/Authentication/MoKhoaHetHanWorker.cs`
    - `Backend/src/ReMarket.Infrastructure/Persistence/Migrations/20261112143941_QuanTriDanhMucVaTranhChap*`
- **Commit gợi ý**: `feat(admin): xay dung dashboard, quan ly nguoi dung, kiem duyet tin va danh muc`

#### Thành viên 2 — Smart Swap: Giao nhận 3 chặng, Báo cáo sự cố & Xử lý tranh chấp Admin
- **Nhiệm vụ**:
  - Xây dựng luồng giao nhận 3 chặng của Smart Swap (xác nhận liên hệ, tạo 3 vận đơn, cập nhật trạng thái từng chặng, xác nhận nhận đúng hàng 0/3 → 3/3, bằng chứng, báo sự cố, đánh giá 2 đối tác).
  - Xây dựng màn hình Admin giám sát giao dịch & xử lý khiếu nại tranh chấp (`QuanTriTransactions.kt`).
- **Nhánh Git**: `tv2/gd4-smartswap-delivery-disputes`
- **Source code đẩy lên GitHub**:
  - **Android Kotlin**:
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/smartswap/SmartSwapDeliveryScreens.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/admin/QuanTriTransactions.kt`
  - **Backend**:
    - `Backend/src/ReMarket.Application/SmartSwap/HopDongGiaoNhanSmartSwap.cs`, `HopDongDanhGiaSmartSwap.cs`
    - `Backend/src/ReMarket.Infrastructure/SmartSwap/SmartSwapDelivery.cs`, `SmartSwapDeliveryRead.cs`, `SmartSwapEvidence.cs`, `SmartSwapReviews.cs`
    - `Backend/src/ReMarket.Infrastructure/Persistence/SmartSwapDeliverySql.cs`
    - `Backend/src/ReMarket.Infrastructure/Seeding/DemoGiaoNhanSmartSwap.cs`
    - `Backend/src/ReMarket.Infrastructure/QuanTri/QuanTriTransactions.cs`, `QuanTriComplaints.cs`
    - `Backend/src/ReMarket.Infrastructure/Persistence/Migrations/20261112080514_GiaoNhanSmartSwap*`
  - `docs/SMART_SWAP_DELIVERY.md`, `docs/ADMIN.md`
- **Commit gợi ý**: `feat(smartswap-admin): xay dung giao nhan 3 chang smart swap va xu ly tranh chap`

#### Thành viên 3 — Smart Swap: Thuật toán tìm vòng 3 bên, Đồng thuận & Chat nhóm
- **Nhiệm vụ**:
  - Xây dựng thuật toán đồ thị tìm vòng trao đổi 3 bên (`A → C → B → A`), tính phương án bù tiền cân bằng, màn hình Tìm vòng/Kết quả/Xem trước, Đồng thuận 3 bên, Chat nhóm & Đề xuất điều chỉnh tiền bù.
- **Nhánh Git**: `tv3/gd4-smartswap-core`
- **Source code đẩy lên GitHub**:
  - **Android Kotlin**:
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/remote/SmartSwapApi.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/repository/SmartSwapRepositoryImpl.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/model/SmartSwapModels.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/repository/SmartSwapRepository.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/smartswap/SmartSwapViewModel.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/smartswap/SmartSwapApp.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/smartswap/SmartSwapComponents.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/smartswap/SmartSwapDiscovery.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/smartswap/SmartSwapCircle.kt`
    - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/smartswap/SmartSwapChat.kt`
  - **Backend**:
    - `Backend/src/ReMarket.Application/SmartSwap/BoTimVongSmartSwap.cs`, `HopDongSmartSwap.cs`, `HopDongNghiepVuSmartSwap.cs`
    - `Backend/src/ReMarket.Infrastructure/SmartSwap/TimSmartSwapService.cs`, `VongSmartSwapService.cs`, `VongSmartSwapRead.cs`, `VongSmartSwapActions.cs`
    - `Backend/src/ReMarket.Api/Controllers/SmartSwapsController.cs`, `VongSmartSwapController.cs`
    - `Backend/src/ReMarket.Api/Authentication/HetHanSmartSwapWorker.cs`
    - `Backend/src/ReMarket.Infrastructure/Persistence/Migrations/20261112061936_TieuChiTimSmartSwap*`, `20261112070453_LoiMoiVaThuongLuongSmartSwap*`
  - `docs/SMART_SWAP_SEARCH.md`, `docs/SMART_SWAP_WORKFLOW.md`, `docs/SMART_SWAP_ANDROID.md`
- **Commit gợi ý**: `feat(smartswap): xay dung thuat toan tim vong 3 ben, dong thuan va chat nhom`

---

### GIAI ĐOẠN 5: Nâng cấp hoàn thiện (Vị trí, Online/Offline, Thanh toán, Chuẩn hóa UI), Kiểm thử & Đóng gói (Tuần 9–10)

#### Thành viên 1 — Lọc vị trí gần mình, Nâng cấp bộ lọc đa tiêu chí & Tinh chỉnh hồ sơ/UI
- **Nhiệm vụ**:
  - Thêm định vị thuần Android (`LocationManager` + `Geocoder`), thanh "Gần bạn" trên Trang chủ, chip 1 chạm "Gần tôi", chọn nhanh 10 tỉnh/thành, lọc Quận/Huyện, mức giá nhanh, sắp xếp "Gần tôi nhất", nhãn "Gần bạn" trên thẻ sản phẩm.
  - Bổ sung trường Tỉnh/Thành phố trong Chỉnh sửa hồ sơ và kiểm tra giao diện tổng thể.
- **Nhánh Git**: `tv1/gd5-location-filter-polish`
- **Source code đẩy lên GitHub**:
  - `Android/app/src/main/AndroidManifest.xml` (thêm quyền `ACCESS_COARSE_LOCATION`)
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/core/location/ViTriHelper.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/domain/model/TinDangModels.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/data/repository/TinDangRepositoryImpl.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/catalog/BanHangViewModel.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/catalog/BanHangComponents.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/catalog/BanHangApp.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/catalog/KhamPhaScreens.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/account/HoSoScreens.kt`
  - `Android/app/src/androidTest/java/com/ute/app_ban_do_cu/KiemTraGiaoDienTest.kt`
  - `BAO_CAO_KIEM_TRA_VA_PHAT_TRIEN.md`, `PHAN_CONG_NHIEM_VU_3_NGUOI_GITHUB.md`
- **Commit gợi ý**: `feat(location-filter): them loc vi tri gan toi, bo loc da tieu chi va tinh chinh UI`

#### Thành viên 2 — Nâng cấp Thanh toán thực tế, Giao hàng Online/Offline & Test Mua bán
- **Nhiệm vụ**:
  - Loại bỏ toàn bộ câu chữ "mô phỏng", thay bằng phương thức thanh toán thực tế (Ví MoMo, Thẻ tín dụng/Ghi nợ, Chuyển khoản ngân hàng, Ví ZaloPay, COD / Tiền mặt khi gặp mặt).
  - Nâng cấp giao hàng Online (Tiêu chuẩn / Nhanh) và Offline (Gặp mặt trực tiếp — điểm hẹn + khung giờ), đồng bộ chi tiết đơn hàng và nút thao tác người bán.
  - Chạy kiểm thử E2E Mua bán & kiểm thử HTTP/DB.
- **Nhánh Git**: `tv2/gd5-payment-delivery-upgrade`
- **Source code đẩy lên GitHub**:
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/commerce/GiaoNhanThanhToan.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/commerce/MuaBanViewModel.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/commerce/MuaBanComponents.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/commerce/DonHangScreens.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/commerce/MuaBanApp.kt`
  - `Android/app/src/androidTest/java/com/ute/app_ban_do_cu/MuaBanEndToEndTest.kt`
  - `Android/app/src/androidTest/java/com/ute/app_ban_do_cu/UiTestPacing.kt`
- **Commit gợi ý**: `feat(commerce): nang cap giao hang online/offline va phuong thuc thanh toan thuc te`

#### Thành viên 3 — Nâng cấp Online/Offline cho Trao đổi, Chuẩn hóa Smart Swap/Admin & Kiểm thử tổng thể
- **Nhiệm vụ**:
  - Thêm chọn Online/Offline cho Đề nghị Trao đổi 1–1 và lọc khu vực nhanh trong Khám phá Trao đổi.
  - Xóa toàn bộ chữ "mô phỏng" ở Smart Swap & Admin.
  - Chạy bộ kiểm thử E2E Trao đổi, Smart Swap, Quản trị và kiểm thử Backend `ReMarket.DatabaseChecks`.
- **Nhánh Git**: `tv3/gd5-swap-admin-polish-qa`
- **Source code đẩy lên GitHub**:
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/exchange/TraoDoiExplore.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/exchange/TraoDoiOfferScreens.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/smartswap/SmartSwapApp.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/smartswap/SmartSwapDeliveryScreens.kt`
  - `Android/app/src/main/java/com/ute/app_ban_do_cu/feature/admin/QuanTriTransactions.kt`
  - `Android/app/src/androidTest/java/com/ute/app_ban_do_cu/TraoDoiEndToEndTest.kt`
  - `Android/app/src/androidTest/java/com/ute/app_ban_do_cu/SmartSwapEndToEndTest.kt`
  - `Android/app/src/androidTest/java/com/ute/app_ban_do_cu/QuanTriEndToEndTest.kt`
  - `Backend/tests/ReMarket.DatabaseChecks/**`
  - `tools/Test-ReMarketLocal.ps1`
- **Commit gợi ý**: `feat(swap-admin-qa): nang cap giao nhan trao doi, chuan hoa cau chu va kiem thu E2E`

---

## 4. Quy trình lệnh Git chuẩn cho từng thành viên khi đẩy lên GitHub

Mỗi giai đoạn, từng thành viên thực hiện đúng 5 bước sau:

```powershell
# 1. Cập nhật nhánh main mới nhất trước khi tách nhánh
git checkout main
git pull origin main

# 2. Tạo nhánh cho giai đoạn của mình (ví dụ TV2 giai đoạn 5)
git checkout -b tv2/gd5-payment-delivery-upgrade

# 3. Thêm đúng các file thuộc nhiệm vụ của mình (tránh git add . bừa bãi)
git add Android/app/src/main/java/com/ute/app_ban_do_cu/feature/commerce/GiaoNhanThanhToan.kt
git add Android/app/src/main/java/com/ute/app_ban_do_cu/feature/commerce/DonHangScreens.kt
# ... (thêm các file còn lại theo danh sách ở mục 3)

# 4. Kiểm tra lại danh sách file sắp commit
git status

# 5. Commit và đẩy lên GitHub, sau đó tạo Pull Request vào main
git commit -m "feat(commerce): nang cap giao hang online/offline va phuong thuc thanh toan"
git push -u origin tv2/gd5-payment-delivery-upgrade
```

### Thứ tự Merge Pull Request cuối mỗi giai đoạn
1. **TV1** merge PR vào `main` trước → thông báo nhóm.
2. **TV2** chạy `git pull origin main` trên nhánh của mình, giải quyết xung đột (nếu có ở `AppContainer.kt` / `TaiKhoanApp.kt`), build test xanh → merge PR vào `main`.
3. **TV3** chạy `git pull origin main` trên nhánh của mình, build test xanh → merge PR vào `main`.
4. Sau khi cả 3 merge xong, **TV1** gắn tag phiên bản (ví dụ `v0.1-gd1`, `v0.2-gd2`, ..., `v1.0-final`) để dễ theo dõi tiến độ trên GitHub.
