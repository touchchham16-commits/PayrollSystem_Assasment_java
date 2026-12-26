package payroll;

public class Accountant extends Employee {
    public Accountant(int id, String name, double salary, double bonus) {
        super(id, name, "Accountant", salary, bonus);
    }
}