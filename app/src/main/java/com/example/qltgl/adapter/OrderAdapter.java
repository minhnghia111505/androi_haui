package com.example.qltgl.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qltgl.R;
import com.example.qltgl.model.DonHang;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    public interface OnOrderClickListener {
        void onOrderClick(DonHang donHang);
        void onStatusChangeClick(DonHang donHang);
    }

    private Context context;
    private List<DonHang> list;
    private OnOrderClickListener listener;
    private DecimalFormat formatter = new DecimalFormat("#,###");
    private SimpleDateFormat dateOnlySdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    public OrderAdapter(Context context, List<DonHang> list, OnOrderClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        DonHang dh = list.get(position);
        holder.tvMaDonHang.setText(dh.getMaDonHang());
        holder.tvTenKhachHang.setText(dh.getTenKhachHang() + " (" + dh.getSoDienThoai() + ")");
        holder.tvNgayNhan.setText("Nhận: " + (dh.getNgayNhan() != null ? dh.getNgayNhan() : "---"));
        holder.tvNgayHenTra.setText("Hẹn trả: " + (dh.getNgayHenTra() != null ? dh.getNgayHenTra() : "Chưa hẹn"));
        holder.tvTongTien.setText(formatter.format(dh.getTongTien()) + " đ");

        // Trạng thái thanh toán
        if ("DA_THANH_TOAN".equals(dh.getTrangThaiThanhToan())) {
            holder.tvPaymentBadge.setText("[ĐÃ THANH TOÁN]");
            holder.tvPaymentBadge.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            holder.tvPaymentBadge.setText("[CHƯA THANH TOÁN]");
            holder.tvPaymentBadge.setTextColor(Color.parseColor("#D32F2F"));
        }

        // Trạng thái đơn
        switch (dh.getTrangThai()) {
            case "MOI_NHAN":
                holder.tvTrangThai.setText("Mới nhận");
                holder.tvTrangThai.setBackgroundColor(Color.parseColor("#2196F3"));
                break;
            case "DANG_GIAT":
                holder.tvTrangThai.setText("Đang giặt");
                holder.tvTrangThai.setBackgroundColor(Color.parseColor("#FF9800"));
                break;
            case "DA_XONG":
                holder.tvTrangThai.setText("Sẵn sàng trả");
                holder.tvTrangThai.setBackgroundColor(Color.parseColor("#4CAF50"));
                break;
            case "DA_GIAO":
                holder.tvTrangThai.setText("Đã giao");
                holder.tvTrangThai.setBackgroundColor(Color.parseColor("#9E9E9E"));
                break;
            default:
                holder.tvTrangThai.setText(dh.getTrangThai());
                holder.tvTrangThai.setBackgroundColor(Color.parseColor("#2196F3"));
                break;
        }

        // Cảnh báo quá hạn / sắp đến hạn / chờ khách lấy
        bindWarningBadge(holder, dh);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOrderClick(dh);
        });

        holder.tvTrangThai.setOnClickListener(v -> {
            if (listener != null) listener.onStatusChangeClick(dh);
        });
    }

    private void bindWarningBadge(OrderViewHolder holder, DonHang dh) {
        if ("DA_GIAO".equals(dh.getTrangThai())) {
            holder.tvWarningTag.setVisibility(View.GONE);
            return;
        }

        String ngayHenStr = dh.getNgayHenTra();
        if (ngayHenStr == null || ngayHenStr.trim().isEmpty()) {
            if ("DA_XONG".equals(dh.getTrangThai())) {
                holder.tvWarningTag.setText("📦 CHỜ KHÁCH LẤY");
                holder.tvWarningTag.setBackgroundColor(Color.parseColor("#388E3C"));
                holder.tvWarningTag.setVisibility(View.VISIBLE);
            } else {
                holder.tvWarningTag.setVisibility(View.GONE);
            }
            return;
        }

        try {
            Date today = dateOnlySdf.parse(dateOnlySdf.format(new Date()));
            String cleanNgayHen = ngayHenStr.trim();
            if (cleanNgayHen.length() > 10) cleanNgayHen = cleanNgayHen.substring(0, 10);
            Date dueDate = dateOnlySdf.parse(cleanNgayHen);

            if (today != null && dueDate != null) {
                long diffMillis = today.getTime() - dueDate.getTime();
                long diffDays = diffMillis / (24 * 60 * 60 * 1000);

                if (diffDays > 0) {
                    // Đã quá hạn
                    holder.tvWarningTag.setText("🚨 QUÁ HẠN " + diffDays + " NGÀY");
                    holder.tvWarningTag.setBackgroundColor(Color.parseColor("#D32F2F"));
                    holder.tvWarningTag.setVisibility(View.VISIBLE);
                    return;
                } else if (diffDays == 0 || diffDays == -1) {
                    // Sắp đến hạn (hôm nay hoặc ngày mai)
                    holder.tvWarningTag.setText("⏰ SẮP ĐẾN HẠN");
                    holder.tvWarningTag.setBackgroundColor(Color.parseColor("#F57C00"));
                    holder.tvWarningTag.setVisibility(View.VISIBLE);
                    return;
                }
            }
        } catch (Exception ignored) {}

        if ("DA_XONG".equals(dh.getTrangThai())) {
            holder.tvWarningTag.setText("📦 CHỜ KHÁCH LẤY");
            holder.tvWarningTag.setBackgroundColor(Color.parseColor("#388E3C"));
            holder.tvWarningTag.setVisibility(View.VISIBLE);
        } else {
            holder.tvWarningTag.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvMaDonHang, tvTenKhachHang, tvNgayNhan, tvNgayHenTra, tvTongTien, tvTrangThai, tvWarningTag, tvPaymentBadge;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMaDonHang = itemView.findViewById(R.id.tvMaDonHang);
            tvTenKhachHang = itemView.findViewById(R.id.tvTenKhachHang);
            tvNgayNhan = itemView.findViewById(R.id.tvNgayNhan);
            tvNgayHenTra = itemView.findViewById(R.id.tvNgayHenTra);
            tvTongTien = itemView.findViewById(R.id.tvTongTien);
            tvTrangThai = itemView.findViewById(R.id.tvTrangThai);
            tvWarningTag = itemView.findViewById(R.id.tvWarningTag);
            tvPaymentBadge = itemView.findViewById(R.id.tvPaymentBadge);
        }
    }
}
