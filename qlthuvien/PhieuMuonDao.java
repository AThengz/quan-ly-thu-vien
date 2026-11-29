package qlthuvien;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class PhieuMuonDAO {

    public static final String DANG_MUON = "\u0110ang m\u01b0\u1ee3n";
    public static final String DA_TRA = "\u0110\u00e3 tr\u1ea3";
    public static final double PHAT_MOI_NGAY = 5000;

    private static final String SELECT_PM =
            "SELECT pm.MaPM, pm.NgayMuon, pm.HanTra, pm.MaNV, pm.MaDG, dg.HoTen, pm.TrangThai "
            + "FROM PhieuMuon pm JOIN DocGia dg ON pm.MaDG = dg.MaDG ";
    private static final String ORDER_PM = "ORDER BY pm.NgayMuon DESC, pm.MaPM DESC";

    public static class PhieuMuon {
        private final String maPM;
        private final LocalDate ngayMuon;
        private final LocalDate hanTra;
        private final String maNV;
        private final String maDG;
        private final String tenDG;
        private final String trangThai;

        public PhieuMuon(String maPM, LocalDate ngayMuon, LocalDate hanTra,
                         String maNV, String maDG, String tenDG, String trangThai) {
            this.maPM = maPM;
            this.ngayMuon = ngayMuon;
            this.hanTra = hanTra;
            this.maNV = maNV;
            this.maDG = maDG;
            this.tenDG = tenDG;
            this.trangThai = trangThai;
        }

        public String getMaPM() { return maPM; }
        public LocalDate getNgayMuon() { return ngayMuon; }
        public LocalDate getHanTra() { return hanTra; }
        public String getMaNV() { return maNV; }
        public String getMaDG() { return maDG; }
        public String getTenDG() { return tenDG; }
        public String getTrangThai() { return trangThai; }
    }

    public static class ChiTiet {
        private final String maSach;
        private final String tenSach;
        private final int soLuong;
        private final LocalDate ngayTra;
        private final double tienPhat;

        public ChiTiet(String maSach, String tenSach, int soLuong, LocalDate ngayTra, double tienPhat) {
            this.maSach = maSach;
            this.tenSach = tenSach;
            this.soLuong = soLuong;
            this.ngayTra = ngayTra;
            this.tienPhat = tienPhat;
        }

        public String getMaSach() { return maSach; }
        public String getTenSach() { return tenSach; }
        public int getSoLuong() { return soLuong; }
        public LocalDate getNgayTra() { return ngayTra; }
        public double getTienPhat() { return tienPhat; }
    }

    public static class DongMuon {
        private final String maSach;
        private final int soLuong;

        public DongMuon(String maSach, int soLuong) {
            this.maSach = maSach;
            this.soLuong = soLuong;
        }

        public String getMaSach() { return maSach; }
        public int getSoLuong() { return soLuong; }
    }

    public List<PhieuMuon> getAll() throws SQLException {
        List<PhieuMuon> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_PM + ORDER_PM);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapPhieu(rs));
            }
        }
        return list;
    }

    public List<PhieuMuon> search(String keyword) throws SQLException {
        List<PhieuMuon> list = new ArrayList<>();
        String sql = SELECT_PM + "WHERE pm.MaPM LIKE ? OR dg.HoTen LIKE ? " + ORDER_PM;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setNString(2, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPhieu(rs));
                }
            }
        }
        return list;
    }

    public List<ChiTiet> getChiTiet(String maPM) throws SQLException {
        String sql = "SELECT ct.MaSach, s.TenSach, ct.SoLuong, ct.NgayTra, ct.TienPhat "
                   + "FROM ChiTietPhieuMuon ct JOIN Sach s ON ct.MaSach = s.MaSach "
                   + "WHERE ct.MaPM = ? ORDER BY ct.MaSach";
        List<ChiTiet> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPM);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date d = rs.getDate("NgayTra");
                    list.add(new ChiTiet(
                            rs.getString("MaSach"),
                            rs.getNString("TenSach"),
                            rs.getInt("SoLuong"),
                            d == null ? null : d.toLocalDate(),
                            rs.getDouble("TienPhat")));
                }
            }
        }
        return list;
    }

    public String nextMaPM() throws SQLException {
        int max = 0;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT MaPM FROM PhieuMuon");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String ma = rs.getString(1);
                if (ma != null && ma.startsWith("PM")) {
                    try {
                        max = Math.max(max, Integer.parseInt(ma.substring(2)));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return String.format("PM%02d", max + 1);
    }

    public void taoPhieu(PhieuMuon pm, List<DongMuon> dongs) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO PhieuMuon (MaPM, NgayMuon, HanTra, MaNV, MaDG, TrangThai) "
                        + "VALUES (?, ?, ?, ?, ?, ?)")) {
                    ps.setString(1, pm.getMaPM());
                    ps.setDate(2, Date.valueOf(pm.getNgayMuon()));
                    ps.setDate(3, Date.valueOf(pm.getHanTra()));
                    ps.setString(4, pm.getMaNV());
                    ps.setString(5, pm.getMaDG());
                    ps.setNString(6, DANG_MUON);
                    ps.executeUpdate();
                }
                try (PreparedStatement ins = conn.prepareStatement(
                        "INSERT INTO ChiTietPhieuMuon (MaPM, MaSach, SoLuong, NgayTra, TienPhat) "
                        + "VALUES (?, ?, ?, NULL, 0)");
                     PreparedStatement upd = conn.prepareStatement(
                        "UPDATE Sach SET SoLuong = SoLuong - ? WHERE MaSach = ? AND SoLuong >= ?")) {
                    for (DongMuon d : dongs) {
                        upd.setInt(1, d.getSoLuong());
                        upd.setString(2, d.getMaSach());
                        upd.setInt(3, d.getSoLuong());
                        if (upd.executeUpdate() == 0) {
                            throw new IllegalArgumentException(
                                    "Sach " + d.getMaSach() + " khong du so luong trong kho!");
                        }
                        ins.setString(1, pm.getMaPM());
                        ins.setString(2, d.getMaSach());
                        ins.setInt(3, d.getSoLuong());
                        ins.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public double traSach(String maPM, LocalDate ngayTra) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                LocalDate hanTra = null;
                String trangThai = null;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT HanTra, TrangThai FROM PhieuMuon WHERE MaPM = ?")) {
                    ps.setString(1, maPM);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Khong tim thay phieu muon!");
                        }
                        hanTra = rs.getDate("HanTra").toLocalDate();
                        trangThai = rs.getNString("TrangThai");
                    }
                }
                if (DA_TRA.equals(trangThai)) {
                    throw new IllegalArgumentException("Phieu nay da tra het sach!");
                }

                List<String> dsSach = new ArrayList<>();
                List<Integer> dsSoLuong = new ArrayList<>();
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT MaSach, SoLuong FROM ChiTietPhieuMuon WHERE MaPM = ? AND NgayTra IS NULL")) {
                    ps.setString(1, maPM);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            dsSach.add(rs.getString("MaSach"));
                            dsSoLuong.add(rs.getInt("SoLuong"));
                        }
                    }
                }

                long soNgayTre = Math.max(0, ChronoUnit.DAYS.between(hanTra, ngayTra));
                double tongPhat = 0;
                try (PreparedStatement updCt = conn.prepareStatement(
                        "UPDATE ChiTietPhieuMuon SET NgayTra = ?, TienPhat = ? WHERE MaPM = ? AND MaSach = ?");
                     PreparedStatement updSach = conn.prepareStatement(
                        "UPDATE Sach SET SoLuong = SoLuong + ? WHERE MaSach = ?")) {
                    for (int i = 0; i < dsSach.size(); i++) {
                        int sl = dsSoLuong.get(i);
                        double phat = soNgayTre * PHAT_MOI_NGAY * sl;
                        tongPhat += phat;
                        updCt.setDate(1, Date.valueOf(ngayTra));
                        updCt.setDouble(2, phat);
                        updCt.setString(3, maPM);
                        updCt.setString(4, dsSach.get(i));
                        updCt.executeUpdate();
                        updSach.setInt(1, sl);
                        updSach.setString(2, dsSach.get(i));
                        updSach.executeUpdate();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE PhieuMuon SET TrangThai = ? WHERE MaPM = ?")) {
                    ps.setNString(1, DA_TRA);
                    ps.setString(2, maPM);
                    ps.executeUpdate();
                }
                conn.commit();
                return tongPhat;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void xoaPhieu(String maPM) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                List<String> dsSach = new ArrayList<>();
                List<Integer> dsSoLuong = new ArrayList<>();
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT MaSach, SoLuong FROM ChiTietPhieuMuon WHERE MaPM = ? AND NgayTra IS NULL")) {
                    ps.setString(1, maPM);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            dsSach.add(rs.getString("MaSach"));
                            dsSoLuong.add(rs.getInt("SoLuong"));
                        }
                    }
                }
                try (PreparedStatement updSach = conn.prepareStatement(
                        "UPDATE Sach SET SoLuong = SoLuong + ? WHERE MaSach = ?")) {
                    for (int i = 0; i < dsSach.size(); i++) {
                        updSach.setInt(1, dsSoLuong.get(i));
                        updSach.setString(2, dsSach.get(i));
                        updSach.executeUpdate();
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM PhieuMuon WHERE MaPM = ?")) {
                    ps.setString(1, maPM);
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalArgumentException("Khong tim thay phieu muon can xoa!");
                    }
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private PhieuMuon mapPhieu(ResultSet rs) throws SQLException {
        return new PhieuMuon(
                rs.getString("MaPM"),
                rs.getDate("NgayMuon").toLocalDate(),
                rs.getDate("HanTra").toLocalDate(),
                rs.getString("MaNV"),
                rs.getString("MaDG"),
                rs.getNString("HoTen"),
                rs.getNString("TrangThai"));
    }
}