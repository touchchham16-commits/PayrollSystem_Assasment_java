package payroll;

public class Staff extends Employee {
    public Staff(int id, String name, double salary) {
        super(id, name, "Staff", salary, 0);
    }
}