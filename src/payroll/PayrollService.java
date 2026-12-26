package payroll;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Business-logic facade used by Main.
 */
public class PayrollService {

    private final EmployeeDAO dao = new EmployeeDAO();

    public List<Employee> getEmployees() {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            System.err.println("getEmployees error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Employee> searchByName(String keyword) {
        List<Employee> all = getEmployees();
        if (keyword == null || keyword.trim().isEmpty()) return all;

        String k = keyword.trim().toLowerCase();
        List<Employee> result = new ArrayList<>();
        for (Employee e : all) {
            if (e.getName().toLowerCase().contains(k)
                    || String.valueOf(e.getId()).contains(k)
                    || e.getType().toLowerCase().contains(k)) {
                result.add(e);
            }
        }
        return result;
    }

    public void addEmployee(Employee e) throws SQLException {
        dao.insert(e);
    }

    public boolean updateEmployee(int oldId, Employee e) throws SQLException {
        return dao.update(oldId, e);
    }

    public void removeEmployee(Employee e) throws SQLException {
        dao.delete(e.getId());
    }

    public boolean isDuplicateId(int id, int excludeId) {
        if (id == excludeId) return false;
        try {
            return dao.exists(id);
        } catch (SQLException ex) {
            return false;
        }
    }

    public int getTotalEmployees() {
        try {
            return dao.count();
        } catch (SQLException e) {
            return 0;
        }
    }

    public double getTotalPayroll() {
        try {
            return dao.totalPayroll();
        } catch (SQLException e) {
            return 0;
        }
    }
}