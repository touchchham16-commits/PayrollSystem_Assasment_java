package payroll;

public abstract class Employee implements Payable {
    private int id;
    private String name;
    private String type;
    private double salary;
    private double bonus;

    public Employee(int id, String name, String type, double salary, double bonus) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.salary = salary;
        this.bonus = bonus;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public double getBonus() { return bonus; }
    public void setBonus(double bonus) { this.bonus = bonus; }

    public double getHourlyRate() {
        return salary / (8.0 * 22);
    }

    @Override
    public double calculatePay() {
        return salary + bonus;
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + type + ")";
    }
}