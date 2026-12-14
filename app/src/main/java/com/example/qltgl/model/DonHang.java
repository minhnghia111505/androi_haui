package com.example.qltgl.model;

public class DonHang {
    private int id;
    private String maDonHang;
    private int khachHangId;
    private String tenKhachHang;
    private String soDienThoai;
    private String ngayNhan;
    private String ngayHenTra;
    private double tongTien;
    private String trangThai; // "MOI_NHAN", "DANG_GIAT", "DA_XONG", "DA_GIAO"
    private String trangThaiThanhToan; // "CHUA_THANH_TOAN", "DA_THANH_TOAN"
    private String phuongThucThanhToan; // "TIEN_MAT", "CHUYEN_KHOAN"
    private double soTienDaThanhToan;
    private String ngayGioThanhToan;
    private String ghiChuThanhToan;
    private String ghiChu;

    public DonHang() {}

    public DonHang(int id, String maDonHang, int khachHangId, String tenKhachHang, String soDienThoai,
                   String ngayNhan, String ngayHenTra, double tongTien, String trangThai,
                   String trangThaiThanhToan, String ghiChu) {
        this.id = id;
        this.maDonHang = maDonHang;
        this.khachHangId = khachHangId;
        this.tenKhachHang = tenKhachHang;
        this.soDienThoai = soDienThoai;
        this.ngayNhan = ngayNhan;
        this.ngayHenTra = ngayHenTra;
        this.tongTien = tongTien;
        this.trangThai = trangThai;
        this.trangThaiThanhToan = trangThaiThanhToan;
        this.ghiChu = ghiChu;
    }

    public DonHang(int id, String maDonHang, int khachHangId, String tenKhachHang, String soDienThoai,
                   String ngayNhan, String ngayHenTra, double tongTien, String trangThai,
                   String trangThaiThanhToan, String phuongThucThanhToan, double soTienDaThanhToan,
                   String ngayGioThanhToan, String ghiChuThanhToan, String ghiChu) {
        this.id = id;
        this.maDonHang = maDonHang;
        this.khachHangId = khachHangId;
        this.tenKhachHang = tenKhachHang;
        this.soDienThoai = soDienThoai;
        this.ngayNhan = ngayNhan;
        this.ngayHenTra = ngayHenTra;
        this.tongTien = tongTien;
        this.trangThai = trangThai;
        this.trangThaiThanhToan = trangThaiThanhToan;
        this.phuongThucThanhToan = phuongThucThanhToan;
        this.soTienDaThanhToan = soTienDaThanhToan;
        this.ngayGioThanhToan = ngayGioThanhToan;
        this.ghiChuThanhToan = ghiChuThanhToan;
        this.ghiChu = ghiChu;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMaDonHang() { return maDonHang; }
    public void setMaDonHang(String maDonHang) { this.maDonHang = maDonHang; }

    public int getKhachHangId() { return khachHangId; }
    public void setKhachHangId(int khachHangId) { this.khachHangId = khachHangId; }

    public String getTenKhachHang() { return tenKhachHang; }
    public void setTenKhachHang(String tenKhachHang) { this.tenKhachHang = tenKhachHang; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getNgayNhan() { return ngayNhan; }
    public void setNgayNhan(String ngayNhan) { this.ngayNhan = ngayNhan; }

    public String getNgayHenTra() { return ngayHenTra; }
    public void setNgayHenTra(String ngayHenTra) { this.ngayHenTra = ngayHenTra; }

    public double getTongTien() { return tongTien; }
    public void setTongTien(double tongTien) { this.tongTien = tongTien; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getTrangThaiThanhToan() { return trangThaiThanhToan; }
    public void setTrangThaiThanhToan(String trangThaiThanhToan) { this.trangThaiThanhToan = trangThaiThanhToan; }

    public String getPhuongThucThanhToan() { return phuongThucThanhToan; }
    public void setPhuongThucThanhToan(String phuongThucThanhToan) { this.phuongThucThanhToan = phuongThucThanhToan; }

    public double getSoTienDaThanhToan() { return soTienDaThanhToan; }
    public void setSoTienDaThanhToan(double soTienDaThanhToan) { this.soTienDaThanhToan = soTienDaThanhToan; }

    public String getNgayGioThanhToan() { return ngayGioThanhToan; }
    public void setNgayGioThanhToan(String ngayGioThanhToan) { this.ngayGioThanhToan = ngayGioThanhToan; }

    public String getGhiChuThanhToan() { return ghiChuThanhToan; }
    public void setGhiChuThanhToan(String ghiChuThanhToan) { this.ghiChuThanhToan = ghiChuThanhToan; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}
