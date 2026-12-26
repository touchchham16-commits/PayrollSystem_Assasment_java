package payroll;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    public void upsert(int employeeId, LocalDate date,
                       String checkIn, String checkOut,
                       double workHours, int lateMinutes,
                       double overtimeHours, double undertimeHours,
                       double deduction, double netPay) throws SQLException {

        String sql = """
            MERGE attendance AS target
            USING (SELECT ? AS employee_id, ? AS work_date) AS src
               ON target.employee_id = src.employee_id
              AND target.work_date   = src.work_date
            WHEN MATCHED THEN
                UPDATE SET check_in = ?, check_out = ?, work_hours = ?,
                           late_minutes = ?, overtime_hours = ?,
                           undertime_hours = ?, deduction = ?, net_pay = ?
            WHEN NOT MATCHED THEN
                INSERT (employee_id, work_date, check_in, check_out,
                        work_hours, late_minutes, overtime_hours,
                        undertime_hours, deduction, net_pay)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
            """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, employeeId);
            ps.setDate(2, Date.valueOf(date));

            ps.setString(3, checkIn);
            ps.setString(4, checkOut);
            ps.setDouble(5, workHours);
            ps.setInt(6, lateMinutes);
            ps.setDouble(7, overtimeHours);
            ps.setDouble(8, undertimeHours);
            ps.setDouble(9, deduction);
            ps.setDouble(10, netPay);

            ps.setInt(11, employeeId);
            ps.setDate(12, Date.valueOf(date));
            ps.setString(13, checkIn);
            ps.setString(14, checkOut);
            ps.setDouble(15, workHours);
            ps.setInt(16, lateMinutes);
            ps.setDouble(17, overtimeHours);
            ps.setDouble(18, undertimeHours);
            ps.setDouble(19, deduction);
            ps.setDouble(20, netPay);

            ps.executeUpdate();
        }
    }

    public void delete(int employeeId, LocalDate date) throws SQLException {
        String sql = "DELETE FROM attendance WHERE employee_id=? AND work_date=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ps.setDate(2, Date.valueOf(date));
            ps.executeUpdate();
        }
    }

    public Attendance findByDate(int employeeId, LocalDate date) throws SQLException {
        String sql = "SELECT * FROM attendance WHERE employee_id=? AND work_date=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Attendance> findAll() throws SQLException {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT * FROM attendance ORDER BY work_date DESC, employee_id";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Attendance> findByMonth(int year, int month) throws SQLException {
        List<Attendance> list = new ArrayList<>();
        String sql = """
            SELECT * FROM attendance
            WHERE YEAR(work_date) = ? AND MONTH(work_date) = ?
            ORDER BY work_date, employee_id
            """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, year);
            ps.setInt(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance a = new Attendance();
        a.setEmployeeId(rs.getInt("employee_id"));
        a.setWorkDate(rs.getDate("work_date").toLocalDate());
        a.setCheckIn(rs.getString("check_in"));
        a.setCheckOut(rs.getString("check_out"));
        a.setWorkHours(rs.getDouble("work_hours"));
        a.setLateMinutes(rs.getInt("late_minutes"));
        a.setOvertimeHours(rs.getDouble("overtime_hours"));
        a.setUndertimeHours(rs.getDouble("undertime_hours"));
        a.setDeduction(rs.getDouble("deduction"));
        a.setNetPay(rs.getDouble("net_pay"));
        return a;
    }
}