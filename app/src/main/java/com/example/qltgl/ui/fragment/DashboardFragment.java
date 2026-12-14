package com.example.qltgl.ui.fragment;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.qltgl.adapter.OrderAdapter;
import com.example.qltgl.databinding.FragmentDashboardBinding;
import com.example.qltgl.db.DatabaseHelper;
import com.example.qltgl.model.DonHang;
import com.example.qltgl.ui.activity.CreateOrderActivity;
import com.example.qltgl.ui.activity.CustomerManagementActivity;
import com.example.qltgl.ui.activity.OrderDetailActivity;
import com.example.qltgl.ui.activity.ServiceManagementActivity;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private DatabaseHelper dbHelper;
    private OrderAdapter orderAdapter;
    private List<DonHang> orderList = new ArrayList<>();
    private DecimalFormat formatter = new DecimalFormat("#,###");

    private final String[] timeFilterOptions = {"Hôm nay", "Tuần này", "Tháng này", "Tùy chọn khoảng ngày..."};
    private final String[] statusFilters = {"Tất cả trạng thái", "Mới nhận", "Đang giặt", "Sẵn sàng trả", "Đã giao"};
    private final String[] statusCodes = {"ALL", "MOI_NHAN", "DANG_GIAT", "DA_XONG", "DA_GIAO"};

    private String selectedFromDate = "";
    private String selectedToDate = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = new DatabaseHelper(requireContext());

        setupTimeFilterSpinner();
        setupStatusFilterSpinner();

        binding.etSearchOrder.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterOrders();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        orderAdapter = new OrderAdapter(requireContext(), orderList, new OrderAdapter.OnOrderClickListener() {
            @Override
            public void onOrderClick(DonHang donHang) {
                Intent intent = new Intent(requireContext(), OrderDetailActivity.class);
                intent.putExtra("DON_HANG_ID", donHang.getId());
                startActivity(intent);
            }

            @Override
            public void onStatusChangeClick(DonHang donHang) {
                Intent intent = new Intent(requireContext(), OrderDetailActivity.class);
                intent.putExtra("DON_HANG_ID", donHang.getId());
                startActivity(intent);
            }
        });
        binding.rvOrders.setAdapter(orderAdapter);

        binding.btnCreateOrder.setOnClickListener(v -> startActivity(new Intent(requireContext(), CreateOrderActivity.class)));
        binding.btnManageServices.setOnClickListener(v -> startActivity(new Intent(requireContext(), ServiceManagementActivity.class)));
        binding.btnManageCustomers.setOnClickListener(v -> startActivity(new Intent(requireContext(), CustomerManagementActivity.class)));

        loadDashboardData();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void setupStatusFilterSpinner() {
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, statusFilters);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerFilterStatus.setAdapter(spinnerAdapter);

        binding.spinnerFilterStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterOrders();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupTimeFilterSpinner() {
        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, timeFilterOptions);
        timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerTimeFilter.setAdapter(timeAdapter);

        binding.spinnerTimeFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateDateRangeByOption(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        binding.btnFromDate.setOnClickListener(v -> showDatePicker(true));
        binding.btnToDate.setOnClickListener(v -> showDatePicker(false));
    }

    private void updateDateRangeByOption(int optionIndex) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar cal = Calendar.getInstance();

        switch (optionIndex) {
            case 0: // Hôm nay
                binding.layoutCustomDateRange.setVisibility(View.GONE);
                selectedFromDate = sdf.format(cal.getTime());
                selectedToDate = selectedFromDate;
                binding.tvRevenueTitle.setText("DOANH THU HÔM NAY");
                break;
            case 1: // Tuần này
                binding.layoutCustomDateRange.setVisibility(View.GONE);
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
                selectedFromDate = sdf.format(cal.getTime());
                cal.add(Calendar.DAY_OF_WEEK, 6);
                selectedToDate = sdf.format(cal.getTime());
                binding.tvRevenueTitle.setText("DOANH THU TUẦN NÀY");
                break;
            case 2: // Tháng này
                binding.layoutCustomDateRange.setVisibility(View.GONE);
                cal.set(Calendar.DAY_OF_MONTH, 1);
                selectedFromDate = sdf.format(cal.getTime());
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
                selectedToDate = sdf.format(cal.getTime());
                binding.tvRevenueTitle.setText("DOANH THU THÁNG NÀY");
                break;
            case 3: // Tùy chọn khoảng ngày...
                binding.layoutCustomDateRange.setVisibility(View.VISIBLE);
                if (selectedFromDate.isEmpty()) selectedFromDate = sdf.format(cal.getTime());
                if (selectedToDate.isEmpty()) selectedToDate = sdf.format(cal.getTime());
                binding.btnFromDate.setText("Từ: " + selectedFromDate);
                binding.btnToDate.setText("Đến: " + selectedToDate);
                binding.tvRevenueTitle.setText("DOANH THU KHOẢNG NGÀY");
                break;
        }

        loadDashboardData();
    }

    private void showDatePicker(boolean isFromDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar cal = Calendar.getInstance();
        try {
            String currentDate = isFromDate ? selectedFromDate : selectedToDate;
            if (!currentDate.isEmpty()) {
                Date parsed = sdf.parse(currentDate);
                if (parsed != null) cal.setTime(parsed);
            }
        } catch (Exception ignored) {}

        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(year, month, dayOfMonth);
                    String formatted = sdf.format(chosen.getTime());
                    if (isFromDate) {
                        selectedFromDate = formatted;
                        binding.btnFromDate.setText("Từ: " + selectedFromDate);
                    } else {
                        selectedToDate = formatted;
                        binding.btnToDate.setText("Đến: " + selectedToDate);
                    }
                    loadDashboardData();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void loadDashboardData() {
        if (binding == null) return;

        if (selectedFromDate.isEmpty() || selectedToDate.isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String today = sdf.format(new Date());
            selectedFromDate = today;
            selectedToDate = today;
        }

        DatabaseHelper.RevenueStat stat = dbHelper.getRevenueStatistics(selectedFromDate, selectedToDate);

        binding.tvTotalRevenue.setText(formatter.format(stat.totalRevenue) + " đ");
        binding.tvCashRevenue.setText(formatter.format(stat.cashRevenue) + " đ");
        binding.tvTransferRevenue.setText(formatter.format(stat.transferRevenue) + " đ");
        binding.tvUnpaidOrders.setText(stat.unpaidCount + " đơn");
        binding.tvDeliveredOrders.setText(stat.deliveredCount + " đơn");

        filterOrders();
    }

    private void filterOrders() {
        if (binding == null) return;

        String query = binding.etSearchOrder.getText() != null ? binding.etSearchOrder.getText().toString().trim() : "";
        int selectedStatusIndex = binding.spinnerFilterStatus.getSelectedItemPosition();
        String selectedStatusCode = (selectedStatusIndex >= 0 && selectedStatusIndex < statusCodes.length) ? statusCodes[selectedStatusIndex] : "ALL";

        orderList.clear();
        List<DonHang> rawList;
        if (query.isEmpty()) {
            rawList = dbHelper.getDonHangByStatus(selectedStatusCode);
        } else {
            List<DonHang> searchResults = dbHelper.searchDonHang(query);
            if ("ALL".equalsIgnoreCase(selectedStatusCode)) {
                rawList = searchResults;
            } else {
                rawList = new ArrayList<>();
                for (DonHang dh : searchResults) {
                    if (selectedStatusCode.equalsIgnoreCase(dh.getTrangThai())) {
                        rawList.add(dh);
                    }
                }
            }
        }

        orderList.addAll(rawList);
        orderAdapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
