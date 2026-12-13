package com.ute.app_ban_do_cu.feature.commerce

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import com.ute.app_ban_do_cu.core.designsystem.*
import com.ute.app_ban_do_cu.feature.catalog.*

@Composable
fun CheckoutScreen(s:MuaBanState,vm:MuaBanViewModel,loader:ImageLoader) {
    Column(Modifier.fillMaxSize().testTag("checkout").verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        MbNote("Mua hàng an toàn cùng ReMarket","Khoản thanh toán được bảo vệ đến khi bạn nhận và kiểm tra đúng món đồ.")
        val q=s.quote
        if(q!=null) {
            MonHangMini(q.sanPham,loader,if(q.soTienGiam>0) "Đã chốt giá giảm" else "Giá niêm yết")
            ChonHinhThucGiaoHang(s.hinhThucGiaoHang, !s.busy, vm::chonHinhThucGiaoHang)
            val isOffline = s.hinhThucGiaoHang == HinhThucGiaoHang.OFFLINE
            if (!isOffline) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoiVanChuyen.entries.forEach { goi ->
                        FilterChip(
                            selected = s.goiVanChuyen == goi,
                            onClick = { vm.chonGoiVanChuyen(goi) },
                            enabled = !s.busy,
                            label = { Text("${goi.label} (${goi.thoiGian})", style = rmText(11)) },
                            modifier = Modifier.weight(1f).testTag("ship_pack_${goi.code.lowercase()}")
                        )
                    }
                }
            }
            RmSectionTitle(if (isOffline) "Thông tin hẹn gặp" else "Thông tin giao hàng", "Kiểm tra thông tin trước khi tạo đơn.")
            RmField("Người nhận",s.ten,{vm.giaoHang(name=it)},"Nhập tên người nhận","checkout_name",enabled=!s.busy,isError="ten" in s.formErrors);LoiTruong(s.formErrors,"ten")
            RmField("Số điện thoại",s.phone,{vm.giaoHang(phone=it)},"09xx xxx xxx","checkout_phone",keyboard=KeyboardType.Phone,enabled=!s.busy,isError="phone" in s.formErrors);LoiTruong(s.formErrors,"phone")
            RmField(
                if (isOffline) "Điểm hẹn gặp mặt" else "Địa chỉ nhận hàng",
                s.diaChi,
                {vm.giaoHang(address=it)},
                if (isOffline) "Ví dụ: Cổng trường ĐH, quán cà phê, TTTM..." else "Nhập địa chỉ chi tiết",
                "checkout_address",
                multiline=true,
                minimumHeight=90,
                enabled=!s.busy,
                isError="diaChi" in s.formErrors
            );LoiTruong(s.formErrors,"diaChi")
            if (isOffline) {
                RmField("Khung giờ hẹn (không bắt buộc)", s.khungGioHen, vm::chonKhungGioHen, "Ví dụ: Chiều nay 17:30 - 19:00", "checkout_meeting_time", enabled = !s.busy)
            }
            if(q.phieuKhaDung.isNotEmpty()) LuaChon("Phiếu giảm giá",q.phieuThuongLuongId.orEmpty(),
                listOf("" to "Không áp dụng")+q.phieuKhaDung.map{it.id to "Giảm ${tien(it.soTienGiam)}"},{vm.apDungPhieu(it.ifBlank{null})},tag="checkout_coupon",enabled=!s.busy)
            else Text("Chưa có phiếu giảm giá được người bán chấp nhận.",style=rmText(12),color=MuaBanColors.Muted)
            TongTien(q.giaNiemYet,q.soTienGiam,q.phiVanChuyen,q.tongTien, offline = isOffline)
            ChonPhuongThucThanhToan(
                selected = s.phuongThucThanhToan,
                options = PhuongThucThanhToan.theoHinhThuc(s.hinhThucGiaoHang),
                enabled = !s.busy,
                onSelect = vm::chonPhuongThucThanhToan
            )
            Text("Món đồ được giữ tối đa 15 phút sau khi tạo đơn để bạn hoàn tất xác nhận thanh toán.",style=rmText(12),color=MuaBanColors.Muted)
        }
        TextButton({vm.donHang()}){Text("Đơn hàng của tôi")}
    }
}

@Composable
fun DonHangListScreen(s:MuaBanState,vm:MuaBanViewModel,loader:ImageLoader) {
    Column(Modifier.fillMaxSize().testTag("orders").verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        if(s.selectingSupportOrder) MbNote("Chọn đơn cần hỗ trợ","Bạn có thể chọn trong đơn mua hoặc đơn bán của mình.")
        Row(Modifier.fillMaxWidth().background(ReMarketPalette.SurfaceMuted, RoundedCornerShape(16.dp)).padding(4.dp), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            listOf("mua" to "Đơn mua","ban" to "Đơn bán").forEach{(role,label)->FilterChip(s.orderRole==role,{vm.donHang(role,null,selectSupport=s.selectingSupportOrder)},
                enabled=!s.busy,label={Text(label,Modifier.fillMaxWidth(),textAlign=TextAlign.Center)},modifier=Modifier.weight(1f).testTag("orders_$role"))}
        }
        Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            FilterChip(s.orderStatus==null,{vm.donHang(s.orderRole,null,selectSupport=s.selectingSupportOrder)},label={Text("Tất cả")},enabled=!s.busy)
            donStates.forEach{(status,label)->FilterChip(s.orderStatus==status,{vm.donHang(s.orderRole,status,selectSupport=s.selectingSupportOrder)},enabled=!s.busy,
                label={Text(label,style=rmText(12))},modifier=Modifier.testTag("order_status_$status"))}
        }
        val page=s.orders
        page?.items?.forEach{order->
            val orderInfo = tachThongTinGiaoNhan(order.diaChi)
            MbCard(Modifier.clickable(enabled=!s.busy){vm.docDon(order.id)}.testTag("order_${order.id}")) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(8.dp), verticalAlignment=Alignment.CenterVertically) {
                Text(order.ma, Modifier.weight(1f), style=rmText(11,FontWeight.Medium), color=MuaBanColors.Muted,maxLines=1,overflow=TextOverflow.Ellipsis)
                RmBadge(tenTrangThai(order.trangThai),tone=when(order.trangThai){"ChoThanhToan"->RmTone.PENDING;"DaHuy"->RmTone.NEUTRAL;else->RmTone.POSITIVE})
            }
            MonHangMini(order.sanPham,loader,framed=false)
            Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(8.dp), verticalAlignment=Alignment.CenterVertically) {
                RmBadge(orderInfo.hinhThuc.shortLabel, tone = if (orderInfo.hinhThuc == HinhThucGiaoHang.OFFLINE) RmTone.PENDING else RmTone.NEUTRAL)
                Text(orderInfo.phuongThuc.label, Modifier.weight(1f), style=rmText(11), color=MuaBanColors.Muted, maxLines=1, overflow=TextOverflow.Ellipsis, textAlign=TextAlign.End)
            }
            HorizontalDivider(color=MuaBanColors.Border)
            RmKeyValue("Tổng thanh toán",tien(order.tongTien),emphasized=true)
        }}
        if(page!=null) {
            if(page.items.isEmpty()) TrangRong("Chưa có đơn hàng","Các đơn mua bán của bạn sẽ xuất hiện tại đây.",Modifier.testTag("orders_empty"))
            PhanTrang(page.trang,page.tongTrang,!s.busy,{vm.donHang(s.orderRole,s.orderStatus,page.trang-1,s.selectingSupportOrder)},{vm.donHang(s.orderRole,s.orderStatus,page.trang+1,s.selectingSupportOrder)})
        }
    }
}

@Composable
fun DonHangDetailScreen(s:MuaBanState,vm:MuaBanViewModel,loader:ImageLoader) {
    val o=s.order?:return
    val info=remember(o.diaChi){tachThongTinGiaoNhan(o.diaChi)}
    val isOffline=info.hinhThuc==HinhThucGiaoHang.OFFLINE
    Column(Modifier.fillMaxSize().testTag("order_detail").verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(18.dp)) {
        MbNote(tenTrangThai(o.trangThai),when(o.trangThai){
            "ChoThanhToan"->"Vui lòng hoàn tất thanh toán (${info.phuongThuc.label}) trước ${ngayGio(o.hanThanhToan)}."
            "DangGiao"->if(isOffline)"Gặp mặt trực tiếp: ${tenTrangThai(o.vanChuyen?.trangThai.orEmpty())}." else "Vận chuyển: ${tenTrangThai(o.vanChuyen?.trangThai.orEmpty())}."
            "DaNhan"->"Người mua đã xác nhận nhận hàng. Đơn hàng đã hoàn tất."
            "DaHuy"->lamSachChuHeThong(o.lyDoHuy?:"Đơn hàng đã hủy.")
            else->"Đơn hàng đang được xử lý trên hệ thống ReMarket."
        })
        MonHangMini(o.sanPham,loader,"${tien(o.tongTien)} · Số lượng: 1")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Mã đơn: ${o.ma}", Modifier.weight(1f), style=rmText(12), color=MuaBanColors.Muted)
            RmBadge(info.hinhThuc.shortLabel, tone = if (isOffline) RmTone.PENDING else RmTone.POSITIVE)
        }
        MbCard { RmKeyValue("Người mua",o.nguoiMua); RmKeyValue("Người bán",o.nguoiBan) }
        TextButton(vm::chatDon,modifier=Modifier.testTag("order_contact"),enabled=!s.busy){Text("Liên hệ trong chat")}
        Text("Lịch sử đơn hàng",style=rmText(17,FontWeight.SemiBold),color=MuaBanColors.Heading)
        MbCard {
            val history = buildList {
                o.lichSu.filter{it.trangThai=="DaDatHang"||it.trangThai=="DaThanhToan"}.forEach{add(Triple(lamSachChuHeThong(it.moTa),ngayGio(it.thoiDiem),true))}
                o.vanChuyen?.lichSu?.forEach{add(Triple(tenTrangThai(it.trangThai),ngayGio(it.thoiDiem),true))}
                o.lichSu.filter{it.trangThai=="DaNhan"||it.trangThai=="DaHuy"}.forEach{add(Triple(lamSachChuHeThong(it.moTa),ngayGio(it.thoiDiem),true))}
                if(o.trangThai!in listOf("DaNhan","DaHuy"))add(Triple("Đã nhận hàng",if(isOffline)"Xác nhận sau khi gặp mặt và kiểm tra món đồ." else "Xác nhận sau khi nhận và kiểm tra món đồ.",false))
            }
            history.forEachIndexed{index,event->RmTimelineItem(event.first,event.second,event.third,last=index==history.lastIndex)}
        }
        o.vanChuyen?.let{
            if (isOffline) Text("Mã giao nhận: ${it.maVanDon}",style=rmText(12),color=MuaBanColors.Muted)
            else Text("Mã vận đơn: ${it.maVanDon}\nDự kiến giao: ${ngayGio(it.ngayGiaoDuKien)}",style=rmText(12),color=MuaBanColors.Muted)
        }
        MbCard {
            Text(if (isOffline) "Thông tin gặp mặt trực tiếp" else "Thông tin giao hàng",style=rmText(14,FontWeight.SemiBold))
            RmKeyValue("Hình thức", info.hinhThuc.label)
            info.goiVanChuyen?.let { RmKeyValue("Gói vận chuyển", "${it.label} (${it.thoiGian})") }
            info.khungGioHen?.let { RmKeyValue("Khung giờ hẹn", it) }
            HorizontalDivider(color = MuaBanColors.Border)
            Text("${o.tenNguoiNhan}\n${o.soDienThoai}\n${info.diaChiSach}",style=rmText(13))
        }
        TongTien(o.giaNiemYet,o.soTienGiam,o.phiVanChuyen,o.tongTien, offline = isOffline)
        MbCard {
            Text("Thanh toán: ${tenTrangThai(o.thanhToan.trangThai)}",style=rmText(13,FontWeight.SemiBold))
            RmKeyValue("Phương thức", info.phuongThuc.label)
            Text(when{
                o.thanhToan.ngayGiaiNgan!=null->"Đã giải ngân cho người bán lúc ${ngayGio(o.thanhToan.ngayGiaiNgan)}."
                o.thanhToan.ngayHoanTien!=null->"Đã hoàn tiền cho người mua lúc ${ngayGio(o.thanhToan.ngayHoanTien)}."
                o.thanhToan.dangGiuTien->"Khoản thanh toán đang được bảo vệ đến khi người mua xác nhận nhận hàng."
                else->"Đơn hàng đang chờ xác nhận thanh toán."
            },style=rmText(12),color=MuaBanColors.Muted)
        }
        o.danhGia?.let{MbCard{Text("Đánh giá đã gửi",style=rmText(14,FontWeight.SemiBold));Text("Sản phẩm: ${it.soSaoSanPham?:it.soSaoNguoiBan}/5 · Người bán: ${it.soSaoNguoiBan}/5",style=rmText(12));Text(it.noiDung,style=rmText(13))}}
    }
}

@Composable
fun DanhGiaScreen(s:MuaBanState,vm:MuaBanViewModel,loader:ImageLoader) {
    val o=s.order?:return
    Column(Modifier.fillMaxSize().testTag("order_rating").verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(24.dp)) {
        MonHangMini(o.sanPham,loader)
        Text("Bạn đánh giá sản phẩm thế nào?",style=rmText(17,FontWeight.SemiBold))
        HangSao(s.saoSanPham,"product_star"){vm.danhGiaForm(product=it)}
        Text("Đánh giá người bán: ${o.nguoiBan}",style=rmText(17,FontWeight.SemiBold))
        HangSao(s.saoNguoiBan,"seller_star"){vm.danhGiaForm(seller=it)}
        RmField("Nhận xét của bạn",s.nhanXet,{vm.danhGiaForm(text=it)},"Mô tả trải nghiệm thực tế...","rating_text",multiline=true,enabled=!s.busy)
        Text("Chỉ đánh giá sau khi bạn đã nhận và kiểm tra món đồ.",style=rmText(12),color=MuaBanColors.Muted)
    }
}
@Composable
private fun HangSao(value:Int,tag:String,select:(Int)->Unit) {
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly) {(1..5).forEach{star->
        TextButton({select(star)},modifier=Modifier.weight(1f).heightIn(min=48.dp).testTag("${tag}_$star"),contentPadding=PaddingValues(0.dp)) {
            Text(if(star<=value)"★" else "☆",style=rmText(32),color=if(star<=value) MuaBanColors.Green else MuaBanColors.Muted)
        }
    }}
}
@Composable
fun DanhGiaXongScreen() {
    Column(Modifier.fillMaxSize().testTag("rating_success").padding(24.dp),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally) {
        Text("✓",style=rmText(64,FontWeight.Bold),color=MuaBanColors.Green)
        Text("Đánh giá thành công",style=rmText(22,FontWeight.SemiBold));Spacer(Modifier.height(18.dp))
        Text("Cảm ơn bạn đã dành thời gian chia sẻ trải nghiệm về sản phẩm.",style=rmText(14),color=MuaBanColors.Muted)
    }
}
