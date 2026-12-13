package com.ute.app_ban_do_cu.core.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.ute.app_ban_do_cu.domain.model.TinDang
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.Normalizer
import java.util.Locale

data class KetQuaViTri(val tinhThanh: String, val quanHuyen: String = "")

val TINH_THANH_PHO_BIEN = listOf(
    "Hà Nội",
    "TP. Hồ Chí Minh",
    "Đà Nẵng",
    "Hải Phòng",
    "Cần Thơ",
    "Bình Dương",
    "Đồng Nai",
    "Khánh Hòa",
    "Thừa Thiên Huế",
    "Nghệ An"
)

fun coQuyenViTri(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

@SuppressLint("MissingPermission")
suspend fun layViTriHienTai(context: Context): KetQuaViTri? = withContext(Dispatchers.IO) {
    if (!coQuyenViTri(context)) return@withContext null
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@withContext null
    val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.PASSIVE_PROVIDER)
    var best: Location? = null
    for (provider in providers) {
        val loc = runCatching { manager.getLastKnownLocation(provider) }.getOrNull() ?: continue
        if (best == null || loc.time > best.time) best = loc
    }
    val location = best ?: return@withContext null
    runCatching {
        @Suppress("DEPRECATION")
        val addresses = Geocoder(context, Locale.forLanguageTag("vi-VN")).getFromLocation(location.latitude, location.longitude, 1)
        val addr = addresses?.firstOrNull() ?: return@runCatching null
        val rawCity = addr.adminArea ?: addr.locality ?: return@runCatching null
        val district = addr.subAdminArea ?: addr.subLocality ?: ""
        KetQuaViTri(chuanHoaTinhThanh(rawCity), district.trim())
    }.getOrNull()
}

fun chuanHoaTinhThanh(raw: String): String {
    val clean = raw.trim()
    val norm = boDau(clean)
    return when {
        "ho chi minh" in norm || "sai gon" in norm || norm == "hcm" || norm == "tphcm" -> "TP. Hồ Chí Minh"
        "ha noi" in norm || "hanoi" in norm -> "Hà Nội"
        "da nang" in norm -> "Đà Nẵng"
        "hai phong" in norm -> "Hải Phòng"
        "can tho" in norm -> "Cần Thơ"
        "binh duong" in norm -> "Bình Dương"
        "dong nai" in norm -> "Đồng Nai"
        "khanh hoa" in norm || "nha trang" in norm -> "Khánh Hòa"
        "hue" in norm -> "Thừa Thiên Huế"
        "nghe an" in norm -> "Nghệ An"
        else -> clean
            .removePrefix("Thành phố ")
            .removePrefix("Tỉnh ")
            .trim()
    }
}

fun boDau(input: String): String {
    val normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
    return normalized.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        .replace('đ', 'd')
        .replace('Đ', 'D')
        .lowercase(Locale.ROOT)
        .trim()
}

fun khopKhuVuc(giaTri: String, tuKhoa: String): Boolean {
    if (tuKhoa.isBlank()) return true
    val a = boDau(giaTri)
    val b = boDau(tuKhoa)
    return a.contains(b) || b.contains(a)
}

fun tinhDiemGanNhat(tin: TinDang, tinhNguoiDung: String, quanHuyenNguoiDung: String = ""): Int {
    if (tinhNguoiDung.isBlank()) return 0
    val cungTinh = khopKhuVuc(tin.tinhThanh, tinhNguoiDung) || khopKhuVuc(tin.diaDiem, tinhNguoiDung)
    if (!cungTinh) return 0
    val cungQuan = quanHuyenNguoiDung.isNotBlank() && khopKhuVuc(tin.diaDiem, quanHuyenNguoiDung)
    return if (cungQuan) 2 else 1
}
