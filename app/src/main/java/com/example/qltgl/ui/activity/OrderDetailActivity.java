package com.example.qltgl.ui.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.qltgl.adapter.OrderDetailAdapter;
import com.example.qltgl.databinding.ActivityOrderDetailBinding;
import com.example.qltgl.db.DatabaseHelper;
import com.example.qltgl.model.ChiTietDonHang;
import com.example.qltgl.model.DonHang;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderDetailActivity extends AppCompatActivity {

    private ActivityOrderDetailBinding binding;
    private DatabaseHelper dbHelper;
    private int donHangId = -1;
    private DonHang donHang;
    private List<ChiTietDonHang> detailList = new ArrayList<>();
    private OrderDetailAdapter adapter;
    private DecimalFormat formatter = new DecimalFormat("#,###");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        donHangId = getIntent().getIntExtra("DON_HANG_ID", -1);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.rvOrderDetails.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderDetailAdapter(this, detailList);
        binding.rvOrderDetails.setAdapter(adapter);

        binding.btnNextStatus.setOnClickListener(v -> changeStatusNext());
        binding.btnSendSms.setOnClickListener(v -> sendSmsToCustomer());
        binding.btnConfirmPayment.setOnClickListener(v -> confirmPayment());

        loadOrderDetail();
    }

    private void loadOrderDetail() {
        if (donHangId == -1) finish();

        donHang = dbHelper.getDonHangById(donHangId);
        if (donHang == null) {
            finish();
            return;
        }

        binding.tvMaDonHang.setText("Mã đơn: " + donHang.getMaDonHang());
        binding.tvTenKhachHang.setText("Khách: " + donHang.getTenKhachHang() + " (" + donHang.getSoDienThoai() + ")");
        binding.tvNgayNhan.setText("Ngày nhận: " + donHang.getNgayNhan());
        binding.tvTongTien.setText(formatter.format(donHang.getTongTien()) + " đ");

        updateStatusUI();

        detailList.clear();
        detailList.addAll(dbHelper.getChiTietByDonHangId(donHangId));
        adapter.notifyDataSetChanged();
    }

    private void updateStatusUI() {
        switch (donHang.getTrangThai()) {
            case "MOI_NHAN":
                binding.tvTrangThai.setText("Mới nhận");
                binding.btnNextStatus.setText("CHUYỂN SANG: ĐANG GIẶT");
                break;
            case "DANG_GIAT":
                binding.tvTrangThai.setText("Đang giặt");
                binding.btnNextStatus.setText("CHUYỂN SANG: SẴN SÀNG TRẢ");
                break;
            case "DA_XONG":
                binding.tvTrangThai.setText("Sẵn sàng trả");
                binding.btnNextStatus.setText("CHUYỂN SANG: ĐÃ GIAO KHÁCH");
                break;
            case "DA_GIAO":
                binding.tvTrangThai.setText("Đã giao");
                binding.btnNextStatus.setText("ĐƠN HÀNG HOÀN THÀNH");
                binding.btnNextStatus.setEnabled(false);
                break;
        }

        boolean isPaid = "DA_THANH_TOAN".equals(donHang.getTrangThaiThanhToan());
        if (isPaid) {
            binding.layoutUnpaidContainer.setVisibility(View.GONE);
            binding.layoutPaidContainer.setVisibility(View.VISIBLE);

            String methodText = "CHUYEN_KHOAN".equals(donHang.getPhuongThucThanhToan()) ? "Chuyển khoản" : "Tiền mặt";
            binding.tvPaidMethod.setText("Phương thức: " + methodText);

            double amount = donHang.getSoTienDaThanhToan() > 0 ? donHang.getSoTienDaThanhToan() : donHang.getTongTien();
            binding.tvPaidAmount.setText("Số tiền đã nhận: " + formatter.format(amount) + " đ");

            String paidTime = donHang.getNgayGioThanhToan() != null && !donHang.getNgayGioThanhToan().isEmpty() 
                    ? donHang.getNgayGioThanhToan() : "Đã xác nhận";
            binding.tvPaidTime.setText("Thời gian thanh toán: " + paidTime);
        } else {
            binding.layoutUnpaidContainer.setVisibility(View.VISIBLE);
            binding.layoutPaidContainer.setVisibility(View.GONE);
        }
    }

    private void confirmPayment() {
        if (donHang == null) return;

        if ("DA_THANH_TOAN".equals(donHang.getTrangThaiThanhToan())) {
            Toast.makeText(this, "Đơn hàng này đã được xác nhận thanh toán trước đó!", Toast.LENGTH_SHORT).show();
            return;
        }

        final String selectedMethod = binding.rbChuyenKhoan.isChecked() ? "CHUYEN_KHOAN" : "TIEN_MAT";
        String methodDisplayName = "CHUYEN_KHOAN".equals(selectedMethod) ? "Chuyển khoản" : "Tiền mặt";

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận đã nhận tiền")
                .setMessage("Bạn xác nhận nhân viên đã kiểm tra và nhận đủ " + formatter.format(donHang.getTongTien()) + 
                        "đ bằng hình thức [" + methodDisplayName + "] từ khách hàng?")
                .setPositiveButton("Xác nhận", (dialog, which) -> {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                    String now = sdf.format(new Date());

                    boolean success = dbHelper.updatePaymentDetail(
                            donHangId,
                            selectedMethod,
                            donHang.getTongTien(),
                            now,
                            "Đã thu đủ qua " + methodDisplayName
                    );

                    if (success) {
                        Toast.makeText(OrderDetailActivity.this, "Đã xác nhận thanh toán thành công!", Toast.LENGTH_SHORT).show();
                        loadOrderDetail();
                    } else {
                        Toast.makeText(OrderDetailActivity.this, "Lỗi khi cập nhật thanh toán", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void changeStatusNext() {
        String nextStatus = "DANG_GIAT";
        switch (donHang.getTrangThai()) {
            case "MOI_NHAN":
                nextStatus = "DANG_GIAT";
                break;
            case "DANG_GIAT":
                nextStatus = "DA_XONG";
                break;
            case "DA_XONG":
                nextStatus = "DA_GIAO";
                break;
            default:
                return;
        }

        if ("DA_GIAO".equals(nextStatus) && !"DA_THANH_TOAN".equals(donHang.getTrangThaiThanhToan())) {
            new AlertDialog.Builder(this)
                    .setTitle("Chưa thể giao hàng")
                    .setMessage("Đơn hàng chưa được xác nhận thanh toán!\n\nVui lòng kiểm tra và bấm [XÁC NHẬN ĐÃ NHẬN TIỀN] trước khi chuyển trạng thái ĐÃ GIAO KHÁCH.")
                    .setPositiveButton("Đã hiểu", null)
                    .show();
            return;
        }

        if (dbHelper.updateDonHangStatus(donHangId, nextStatus)) {
            Toast.makeText(this, "Đã cập nhật trạng thái đơn", Toast.LENGTH_SHORT).show();
            loadOrderDetail();

            if ("DA_XONG".equals(nextStatus)) {
                new AlertDialog.Builder(this)
                        .setTitle("Gửi tin nhắn SMS")
                        .setMessage("Đơn giặt #" + donHang.getMaDonHang() + " đã giặt xong. Bạn có muốn gửi tin nhắn SMS thông báo cho khách hàng (" + donHang.getSoDienThoai() + ") không?")
                        .setPositiveButton("Gửi SMS", (dialog, which) -> sendSmsToCustomer())
                        .setNegativeButton("Để sau", null)
                        .show();
            }
        }
    }

    private void sendSmsToCustomer() {
        if (donHang == null || donHang.getSoDienThoai() == null || donHang.getSoDienThoai().trim().isEmpty()) {
            Toast.makeText(this, "Không có số điện thoại của khách hàng", Toast.LENGTH_SHORT).show();
            return;
        }

        String message = "Chào " + (donHang.getTenKhachHang() != null ? donHang.getTenKhachHang() : "Khách hàng") +
                ", đơn giặt là #" + donHang.getMaDonHang() +
                " của bạn tại Tiệm Giặt Ủi đã giặt xong và sẵn sàng trả! Tổng tiền: " +
                formatter.format(donHang.getTongTien()) + "đ. Mời bạn qua cửa hàng nhận đồ nhé!";

        Intent smsIntent = new Intent(Intent.ACTION_VIEW);
        smsIntent.setData(Uri.parse("smsto:" + donHang.getSoDienThoai().trim()));
        smsIntent.putExtra("sms_body", message);
        try {
            startActivity(smsIntent);
        } catch (Exception e) {
            Toast.makeText(this, "Không thể mở ứng dụng nhắn tin SMS: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
