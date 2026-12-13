package com.ute.app_ban_do_cu.feature.commerce

enum class HinhThucGiaoHang(val code: String, val label: String, val shortLabel: String, val moTa: String) {
    ONLINE("Online", "Giao hàng tận nơi", "Giao tận nơi (Online)", "Đơn vị vận chuyển giao đến địa chỉ bạn chọn"),
    OFFLINE("Offline", "Gặp mặt trực tiếp", "Gặp trực tiếp (Offline)", "Hẹn gặp người bán để kiểm tra và nhận hàng trực tiếp")
}

enum class GoiVanChuyen(val code: String, val label: String, val thoiGian: String) {
    TIEU_CHUAN("TieuChuan", "Giao hàng tiêu chuẩn", "Dự kiến 2–3 ngày"),
    NHANH("Nhanh", "Giao hàng nhanh", "Dự kiến 1–2 ngày")
}

enum class PhuongThucThanhToan(
    val code: String,
    val label: String,
    val moTa: String,
    val hoTroOnline: Boolean = true,
    val hoTroOffline: Boolean = true
) {
    MOMO("MoMo", "Ví MoMo", "Thanh toán nhanh qua ví điện tử MoMo"),
    THE_TIN_DUNG("TheTinDung", "Thẻ tín dụng / Ghi nợ", "Hỗ trợ Visa, Mastercard, JCB"),
    CHUYEN_KHOAN("ChuyenKhoan", "Chuyển khoản ngân hàng", "VietQR / Chuyển khoản nhanh 24/7"),
    ZALOPAY("ZaloPay", "Ví ZaloPay", "Thanh toán tiện lợi qua ví ZaloPay"),
    COD("COD", "Thanh toán khi nhận hàng (COD)", "Trả tiền mặt cho nhân viên giao hàng khi nhận", hoTroOnline = true, hoTroOffline = false),
    TIEN_MAT("TienMat", "Tiền mặt khi gặp mặt", "Kiểm tra món đồ và thanh toán trực tiếp cho người bán", hoTroOnline = false, hoTroOffline = true);

    companion object {
        fun theoHinhThuc(hinhThuc: HinhThucGiaoHang): List<PhuongThucThanhToan> =
            entries.filter { if (hinhThuc == HinhThucGiaoHang.ONLINE) it.hoTroOnline else it.hoTroOffline }

        fun tuMa(code: String?): PhuongThucThanhToan =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) || it.label.equals(code, ignoreCase = true) } ?: MOMO
    }
}

data class ThongTinGiaoNhanParsed(
    val hinhThuc: HinhThucGiaoHang,
    val goiVanChuyen: GoiVanChuyen?,
    val khungGioHen: String?,
    val phuongThuc: PhuongThucThanhToan,
    val diaChiSach: String
)

private val headerRegex = Regex("^\\[([^\\]]+)]\\s*(.*)$", setOf(RegexOption.DOT_MATCHES_ALL))

fun dongGoiThongTinGiaoNhan(
    hinhThuc: HinhThucGiaoHang,
    goiVanChuyen: GoiVanChuyen,
    khungGioHen: String,
    phuongThuc: PhuongThucThanhToan,
    diaChi: String
): String {
    val parts = buildList {
        add("GH:${hinhThuc.code}")
        if (hinhThuc == HinhThucGiaoHang.ONLINE) add("GOI:${goiVanChuyen.code}")
        else if (khungGioHen.isNotBlank()) add("GIO:${khungGioHen.trim().replace("|", "-")}")
        add("TT:${phuongThuc.code}")
    }
    return "[${parts.joinToString("|")}] ${diaChi.trim()}".take(500)
}

fun tachThongTinGiaoNhan(diaChiRaw: String): ThongTinGiaoNhanParsed {
    val match = headerRegex.matchEntire(diaChiRaw.trim())
    if (match != null) {
        val meta = match.groupValues[1].split("|").mapNotNull { token ->
            val idx = token.indexOf(':')
            if (idx > 0) token.substring(0, idx) to token.substring(idx + 1) else null
        }.toMap()
        if ("GH" in meta || "TT" in meta) {
            val hinhThuc = if (meta["GH"].equals("Offline", ignoreCase = true)) HinhThucGiaoHang.OFFLINE else HinhThucGiaoHang.ONLINE
            val goi = if (hinhThuc == HinhThucGiaoHang.ONLINE) {
                GoiVanChuyen.entries.firstOrNull { it.code.equals(meta["GOI"], ignoreCase = true) } ?: GoiVanChuyen.TIEU_CHUAN
            } else null
            val gio = meta["GIO"]?.takeIf { it.isNotBlank() }
            val phuongThuc = PhuongThucThanhToan.tuMa(meta["TT"])
            return ThongTinGiaoNhanParsed(hinhThuc, goi, gio, phuongThuc, match.groupValues[2].trim())
        }
    }
    return ThongTinGiaoNhanParsed(
        hinhThuc = HinhThucGiaoHang.ONLINE,
        goiVanChuyen = GoiVanChuyen.TIEU_CHUAN,
        khungGioHen = null,
        phuongThuc = PhuongThucThanhToan.MOMO,
        diaChiSach = diaChiRaw.trim()
    )
}

fun lamSachChuHeThong(text: String): String = text
    .replace("thanh toán mô phỏng", "thanh toán", ignoreCase = true)
    .replace("vận chuyển mô phỏng", "vận chuyển", ignoreCase = true)
    .replace("bàn giao mô phỏng", "bàn giao", ignoreCase = true)
    .replace("hoàn tiền mô phỏng", "hoàn tiền", ignoreCase = true)
    .replace("giải ngân mô phỏng", "giải ngân", ignoreCase = true)
    .replace("mô phỏng", "", ignoreCase = true)
    .replace(Regex("\\s{2,}"), " ")
    .trim()
