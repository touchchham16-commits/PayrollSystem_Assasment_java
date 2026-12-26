package payroll;

import java.time.LocalDate;

public class Attendance {

    private int employeeId;
    private LocalDate workDate;
    private String checkIn;
    private String checkOut;
    private double workHours;
    private int lateMinutes;
    private double overtimeHours;
    private double undertimeHours;
    private double deduction;
    private double netPay;

    public Attendance() {}

    public Attendance(int employeeId, LocalDate workDate,
                      String checkIn, String checkOut,
                      double workHours, int lateMinutes,
                      double overtimeHours, double undertimeHours,
                      double deduction, double netPay) {
        this.employeeId = employeeId;
        this.workDate = workDate;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.workHours = workHours;
        this.lateMinutes = lateMinutes;
        this.overtimeHours = overtimeHours;
        this.undertimeHours = undertimeHours;
        this.deduction = deduction;
        this.netPay = netPay;
    }

    public int getEmployeeId()          { return employeeId; }
    public LocalDate getWorkDate()      { return workDate; }
    public String getCheckIn()          { return checkIn; }
    public String getCheckOut()         { return checkOut; }
    public double getWorkHours()        { return workHours; }
    public int getLateMinutes()         { return lateMinutes; }
    public double getOvertimeHours()    { return overtimeHours; }
    public double getUndertimeHours()   { return undertimeHours; }
    public double getDeduction()        { return deduction; }
    public double getNetPay()           { return netPay; }

    public void setEmployeeId(int v)        { this.employeeId = v; }
    public void setWorkDate(LocalDate v)    { this.workDate = v; }
    public void setCheckIn(String v)        { this.checkIn = v; }
    public void setCheckOut(String v)       { this.checkOut = v; }
    public void setWorkHours(double v)      { this.workHours = v; }
    public void setLateMinutes(int v)       { this.lateMinutes = v; }
    public void setOvertimeHours(double v)  { this.overtimeHours = v; }
    public void setUndertimeHours(double v) { this.undertimeHours = v; }
    public void setDeduction(double v)      { this.deduction = v; }
    public void setNetPay(double v)         { this.netPay = v; }
}