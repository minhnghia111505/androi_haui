package com.example.qltgl.ui.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.qltgl.R;
import com.example.qltgl.adapter.OrderAdapter;
import com.example.qltgl.databinding.ActivityCustomerDetailBinding;
import com.example.qltgl.db.DatabaseHelper;
import com.example.qltgl.model.DonHang;
import com.example.qltgl.model.KhachHang;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class CustomerDetailActivity extends AppCompatActivity {

    private ActivityCustomerDetailBinding binding;
    private DatabaseHelper dbHelper;
    private int khachHangId = -1;
    private KhachHang khachHang;
    private OrderAdapter orderAdapter;
    private List<DonHang> orderList = new ArrayList<>();
    private DecimalFormat formatter = new DecimalFormat("#,###");

    private final String[] filterOptions = {
            "Tất cả đơn hàng",
            "Đã giao",
            "Đang xử lý",
            "Chưa thanh toán",
            "Đã thanh toán"
    };
    private final String[] filterCodes = {
            "ALL",
            "DA_GIAO",
            "IN_PROGRESS",
            "UNPAID",
            "PAID"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCustomerDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        khachHangId = getIntent().getIntExtra("KHACH_HANG_ID", -1);

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.rvCustomerOrders.setLayoutManager(new LinearLayoutManager(this));
        orderAdapter = new OrderAdapter(this, orderList, new OrderAdapter.OnOrderClickListener() {
            @Override
            public void onOrderClick(DonHang donHang) {
                Intent intent = new Intent(CustomerDetailActivity.this, OrderDetailActivity.class);
                intent.putExtra("DON_HANG_ID", donHang.getId());
                startActivity(intent);
            }

            @Override
            public void onStatusChangeClick(DonHang donHang) {
                Intent intent = new Intent(CustomerDetailActivity.this, OrderDetailActivity.class);
                intent.putExtra("DON_HANG_ID", donHang.getId());
                startActivity(intent);
            }
        });
        binding.rvCustomerOrders.setAdapter(orderAdapter);

        setupFilterSpinner();
        binding.btnEditCustomer.setOnClickListener(v -> showEditCustomerDialog());

        loadCustomerData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCustomerData();
    }

    private void setupFilterSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, filterOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerOrderFilter.setAdapter(adapter);

        binding.spinnerOrderFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadOrderHistory();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadCustomerData() {
        if (khachHangId == -1) {
            finish();
            return;
        }

        List<KhachHang> all = dbHelper.getAllKhachHang();
        khachHang = null;
        for (KhachHang kh : all) {
            if (kh.getId() == khachHangId) {
                khachHang = kh;
                break;
            }
        }

        if (khachHang == null) {
            finish();
            return;
        }

        binding.tvTenKhachHang.setText(khachHang.getTenKhachHang());
        binding.tvSoDienThoai.setText("📞 " + khachHang.getSoDienThoai());
        binding.tvDiaChi.setText("🏠 " + (khachHang.getDiaChi() != null && !khachHang.getDiaChi().trim().isEmpty() ? khachHang.getDiaChi() : "Chưa cập nhật địa chỉ"));

        DatabaseHelper.CustomerSummary summary = dbHelper.getCustomerSummary(khachHang.getId(), khachHang.getSoDienThoai());

        binding.tvTotalOrders.setText(String.valueOf(summary.totalOrders));
        binding.tvPaidTotalAmount.setText(formatter.format(summary.paidTotalAmount) + " đ");
        binding.tvUnpaidOrdersCount.setText(summary.unpaidOrdersCount + " đơn");

        loadOrderHistory();
    }

    private void loadOrderHistory() {
        if (khachHang == null) return;

        int filterIndex = binding.spinnerOrderFilter.getSelectedItemPosition();
        String filterCode = (filterIndex >= 0 && filterIndex < filterCodes.length) ? filterCodes[filterIndex] : "ALL";

        orderList.clear();
        List<DonHang> history = dbHelper.getDonHangByCustomerFiltered(khachHang.getId(), khachHang.getSoDienThoai(), filterCode);

        if (history.isEmpty()) {
            binding.tvEmptyHistory.setVisibility(View.VISIBLE);
            binding.rvCustomerOrders.setVisibility(View.GONE);
        } else {
            binding.tvEmptyHistory.setVisibility(View.GONE);
            binding.rvCustomerOrders.setVisibility(View.VISIBLE);
            orderList.addAll(history);
        }

        orderAdapter.notifyDataSetChanged();
    }

    private void showEditCustomerDialog() {
        if (khachHang == null) return;

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_customer, null);
        EditText etTen = view.findViewById(R.id.etTenKhachHang);
        EditText etSdt = view.findViewById(R.id.etSoDienThoai);
        EditText etDiaChi = view.findViewById(R.id.etDiaChi);

        etTen.setText(khachHang.getTenKhachHang());
        etSdt.setText(khachHang.getSoDienThoai());
        etDiaChi.setText(khachHang.getDiaChi());

        new AlertDialog.Builder(this)
                .setTitle("Chỉnh Sửa Thông Tin Khách Hàng")
                .setView(view)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String ten = etTen.getText().toString().trim();
                    String sdt = etSdt.getText().toString().trim();
                    String diaChi = etDiaChi.getText().toString().trim();

                    if (ten.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập tên khách hàng", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (sdt.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    khachHang.setTenKhachHang(ten);
                    khachHang.setSoDienThoai(sdt);
                    khachHang.setDiaChi(diaChi);

                    if (dbHelper.updateKhachHang(khachHang)) {
                        Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                        loadCustomerData();
                    } else {
                        Toast.makeText(this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
