package payroll;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates the tables if they do not exist.
 * Run once (or call Database.init() from main).
 */
public class database {

    public static void init() {
        String employeeTable = """
            IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='employees')
            CREATE TABLE employees (
                id      INT PRIMARY KEY,
                name    NVARCHAR(100) NOT NULL,
                type    NVARCHAR(50)  NOT NULL,
                salary  FLOAT         NOT NULL,
                bonus   FLOAT         NOT NULL DEFAULT 0
            )
            """;

        String attendanceTable = """
            IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='attendance')
            CREATE TABLE attendance (
                employee_id   INT           NOT NULL,
                work_date     DATE          NOT NULL,
                check_in      NVARCHAR(10),
                check_out     NVARCHAR(10),
                work_hours    FLOAT         DEFAULT 0,
                late_minutes  INT           DEFAULT 0,
                overtime_hours FLOAT        DEFAULT 0,
                undertime_hours FLOAT       DEFAULT 0,
                deduction     FLOAT         DEFAULT 0,
                net_pay       FLOAT         DEFAULT 0,
                CONSTRAINT pk_attendance PRIMARY KEY (employee_id, work_date),
                CONSTRAINT fk_att_emp FOREIGN KEY (employee_id)
                    REFERENCES employees(id) ON DELETE CASCADE
            )
            """;

        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement()) {
            st.execute(employeeTable);
            st.execute(attendanceTable);
            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.err.println("DB init error: " + e.getMessage());
        }
    }
}