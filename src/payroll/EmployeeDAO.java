package payroll;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public void insert(Employee e) throws SQLException {
        String sql = "INSERT INTO employees (id, name, type, salary, bonus) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, e.getId());
            ps.setString(2, e.getName());
            ps.setString(3, e.getType());
            ps.setDouble(4, e.getSalary());
            ps.setDouble(5, e.getBonus());
            ps.executeUpdate();
        }
    }

    public boolean update(int oldId, Employee e) throws SQLException {
        String sql = "UPDATE employees SET id=?, name=?, type=?, salary=?, bonus=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, e.getId());
            ps.setString(2, e.getName());
            ps.setString(3, e.getType());
            ps.setDouble(4, e.getSalary());
            ps.setDouble(5, e.getBonus());
            ps.setInt(6, oldId);
            return ps.executeUpdate() > 0;
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM employees WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Employee> findAll() throws SQLException {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM employees ORDER BY id";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Employee findById(int id) throws SQLException {
        String sql = "SELECT * FROM employees WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public boolean exists(int id) throws SQLException {
        String sql = "SELECT 1 FROM employees WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM employees";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public double totalPayroll() throws SQLException {
        String sql = """
            SELECT SUM(salary + CASE
                       WHEN type IN ('Admin','HR','Accountant') THEN bonus
                       ELSE 0 END)
            FROM employees
            """;
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        }
        return 0;
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        String type = rs.getString("type");
        double salary = rs.getDouble("salary");
        double bonus = rs.getDouble("bonus");

        return switch (type) {
            
            case "HR"         -> new HR(id, name, salary, bonus);
            case "Accountant" -> new Accountant(id, name, salary, bonus);
            case "Cashier"    -> new Cashier(id, name, salary);
            case "Staff"      -> new Staff(id, name, salary);
            case "Security"   -> new Security(id, name, salary);
            case "Cleaner"    -> new Cleaner(id, name, salary);
            default           -> new Staff(id, name, salary);
        };
    }
}