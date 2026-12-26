package payroll;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@SuppressWarnings({"serial"})
public class Main extends JFrame {

    // ===== ១. ពណ៌ =====
    private static final Color PRIMARY       = new Color(37, 99, 235);
    private static final Color PRIMARY_HOVER = new Color(29, 78, 216);
    private static final Color DANGER        = new Color(220, 38, 38);
    private static final Color DANGER_HOVER  = new Color(185, 28, 28);
    private static final Color SUCCESS       = new Color(22, 163, 74);
    private static final Color SUCCESS_HOVER = new Color(21, 128, 61);
    private static final Color WARNING       = new Color(217, 119, 6);
    private static final Color PURPLE        = new Color(124, 58, 237);
    private static final Color GRAY          = new Color(100, 116, 139);
    private static final Color BG            = new Color(241, 245, 249);
    private static final Color DARK          = new Color(15, 23, 42);
    private static final Color BORDER        = new Color(203, 213, 225);
    private static final Color MUTED         = new Color(148, 163, 184);
    private static final Color CARD_BG       = Color.WHITE;
    private static final Color DISABLED_BG   = new Color(241, 245, 249);
    private static final Color DISABLED_FG   = new Color(148, 163, 184);
    private static final Color ONTIME_FG     = new Color(22, 163, 74);

    // ===== ២. Font ខ្មែរ =====
    private static final String KH_FONT = pickKhmerFont();
    private static final String EN_FONT = "Segoe UI";

    private static String pickKhmerFont() {
        String[] candidates = {
                "Khmer OS System", "Khmer OS Battambang", "Khmer OS Siemreap",
                "Khmer OS", "Khmer UI", "Leelawadee UI", "Arial Unicode MS",
                "Arial", "SansSerif"
        };
        java.util.Set<String> available = new java.util.HashSet<>();
        for (String f : GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames()) {
            available.add(f);
        }
        for (String c : candidates) if (available.contains(c)) return c;
        return "SansSerif";
    }

    private static Font khFont(int style, int size) { return new Font(KH_FONT, style, size); }
    private static Font enFont(int style, int size) { return new Font(EN_FONT, style, size); }

    // ===== ៣. ការកំណត់ម៉ោងធ្វើការ =====
    private static final LocalTime WORK_START   = LocalTime.of(8, 0);
    private static final LocalTime WORK_END     = LocalTime.of(17, 0);
    private static final double STANDARD_HOURS  = 8.0;
    private static final double LATE_RATE       = 0.5;
    private static final double UNDERTIME_RATE  = 1.0;
    private static final double OVERTIME_RATE   = 1.5;
    private static final DateTimeFormatter TIME_FMT  = DateTimeFormatter.ofPattern("H:mm");
    private static final DateTimeFormatter TIME_FMT2 = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FMT  = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // ===== ៤. តួនាទី (លុប Admin ចេញ) =====
    private static final String[] ROLES = {
            "HR", "Accountant", "Cashier", "Staff", "Security", "Cleaner"
    };

    // ===== ៥. អថេរ =====
    private final PayrollService service       = new PayrollService();
    private final AttendanceDAO  attendanceDAO = new AttendanceDAO();

    // ===== ៥.១. អ្នកប្រើប្រាស់ (Login) =====
    private String loggedUser = "";
    private boolean isAdmin   = false;

    // Tab 1 fields
    private final JTextField id     = new JTextField();
    private final JTextField name   = new JTextField();
    private final JTextField salary = new JTextField();
    private final JTextField bonus  = new JTextField();
    private final JTextField search = new JTextField();

    // Tab 1 Spinners
    private final JSpinner checkInSpinner  = createTimeSpinner(8, 0);
    private final JSpinner checkOutSpinner = createTimeSpinner(17, 0);

    private final JLabel workHoursLbl = new JLabel("0.00 ម៉ោង");
    private final JLabel lateLbl      = new JLabel("0 នាទី");
    private final JLabel otLbl        = new JLabel("0.00 ម៉ោង");
    private final JLabel underLbl     = new JLabel("0.00 ម៉ោង");
    private final JLabel deductionLbl = new JLabel("$0.00");
    private final JLabel attStatusLbl = new JLabel("— មិនទាន់បំពេញ —");

    // Tab 2 fields
    private final JComboBox<String> dailyEmpCombo  = new JComboBox<>();
    private final JComboBox<String> dailyTypeCombo = new JComboBox<>(ROLES);
    private final JTextField dailySalary = new JTextField();
    private final JTextField dailyBonus  = new JTextField();

    // Tab 2 Spinners
    private final JSpinner dailyDateSpinner = createDateSpinner(LocalDate.now());
    private final JSpinner dailyInSpinner   = createTimeSpinner(8, 0);
    private final JSpinner dailyOutSpinner  = createTimeSpinner(17, 0);

    private final JLabel dailyHoursLbl  = new JLabel("0.00 ម៉ោង");
    private final JLabel dailyLateLbl   = new JLabel("0 នាទី");
    private final JLabel dailyOtLbl     = new JLabel("0.00 ម៉ោង");
    private final JLabel dailyUnderLbl  = new JLabel("0.00 ម៉ោង");
    private final JLabel dailyDeductLbl = new JLabel("$0.00");
    private final JLabel dailyNetLbl    = new JLabel("$0.00");
    private final JLabel dailyStatusLbl = new JLabel("— មិនទាន់បំពេញ —");

    private final DefaultTableModel dailyModel = new DefaultTableModel(
            new String[]{"Date", "ID", "Name", "Role", "Check-In", "Check-Out",
                         "Hours", "OT", "Under", "Deduction", "Net Pay"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable dailyTable = new JTable(dailyModel);

    // Tab 3 fields
    private final JComboBox<String> monthCombo = new JComboBox<>(new String[]{
            "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"
    });
    private final JSpinner yearSpinner = new JSpinner(
            new SpinnerNumberModel(LocalDate.now().getYear(), 2020, 2035, 1));
    private final JTextField monthlySearch = new JTextField();

    private final DefaultTableModel monthlyModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Role", "Work Days", "Total Hours",
                         "Total OT", "Total Under", "Total Deduction", "Net Pay"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable monthlyTable = new JTable(monthlyModel);
    private final JLabel monthlySummaryLbl = new JLabel(" ");

    private final JComboBox<String> type = new JComboBox<>(ROLES);

    // Tab 1 table
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Role", "Salary ($)", "Check-In", "Check-Out", "Net Pay"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JLabel totalEmployees = new JLabel("0");
    private final JLabel totalPayroll   = new JLabel("$0.00");
    private final JLabel totalDeduction = new JLabel("$0.00");
    private final JLabel status         = new JLabel(" មិនមានបុគ្គលិកត្រូវបានជ្រើសរើស ");

    private int editingId = -1;
    private boolean loading = false;

    // ===== Helper: Time & Date Spinner =====
    private static JSpinner createTimeSpinner(int hour, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);

        SpinnerDateModel spModel = new SpinnerDateModel(
                cal.getTime(), null, null, Calendar.MINUTE);

        JSpinner spinner = new JSpinner(spModel);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "HH:mm");
        spinner.setEditor(editor);
        spinner.setFont(new Font("Segoe UI", Font.BOLD, 13));
        editor.getTextField().setFont(new Font("Segoe UI", Font.BOLD, 13));
        editor.getTextField().setHorizontalAlignment(JTextField.CENTER);
        editor.getTextField().setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        spinner.setBorder(BorderFactory.createLineBorder(PRIMARY, 2));
        return spinner;
    }

    private static JSpinner createDateSpinner(LocalDate date) {
        Calendar cal = Calendar.getInstance();
        cal.set(date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth(), 0, 0, 0);

        SpinnerDateModel spModel = new SpinnerDateModel(
                cal.getTime(), null, null, Calendar.DAY_OF_MONTH);

        JSpinner spinner = new JSpinner(spModel);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd");
        spinner.setEditor(editor);
        spinner.setFont(new Font("Segoe UI", Font.BOLD, 13));
        editor.getTextField().setFont(new Font("Segoe UI", Font.BOLD, 13));
        editor.getTextField().setHorizontalAlignment(JTextField.CENTER);
        editor.getTextField().setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        spinner.setBorder(BorderFactory.createLineBorder(BORDER));
        return spinner;
    }

    private String getSpinnerTime(JSpinner sp) {
        Date d = (Date) sp.getValue();
        Calendar cal = Calendar.getInstance();
        cal.setTime(d);
        return String.format(Locale.US, "%02d:%02d",
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE));
    }

    private String getSpinnerDate(JSpinner sp) {
        Date d = (Date) sp.getValue();
        Calendar cal = Calendar.getInstance();
        cal.setTime(d);
        return String.format(Locale.US, "%04d-%02d-%02d",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH));
    }

    private void setSpinnerTime(JSpinner sp, String time) {
        try {
            LocalTime lt = parseTime(time.trim());
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, lt.getHour());
            cal.set(Calendar.MINUTE, lt.getMinute());
            cal.set(Calendar.SECOND, 0);
            sp.setValue(cal.getTime());
        } catch (Exception ignored) {}
    }

    private void setSpinnerDate(JSpinner sp, String date) {
        try {
            LocalDate ld = LocalDate.parse(date.trim(), DATE_FMT);
            Calendar cal = Calendar.getInstance();
            cal.set(ld.getYear(), ld.getMonthValue() - 1, ld.getDayOfMonth(), 0, 0, 0);
            sp.setValue(cal.getTime());
        } catch (Exception ignored) {}
    }

    // ===== Constructor =====
    public Main(String username, boolean admin) {
        this.loggedUser = username;
        this.isAdmin    = admin;

        setTitle("ប្រព័ន្ធគ្រប់គ្រងប្រាក់ខែ - Payroll Management System  [Admin: " + username + "]");
        setSize(1400, 960);
        setMinimumSize(new Dimension(1200, 820));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);
        top.add(header(), BorderLayout.NORTH);
        top.add(dashboard(), BorderLayout.CENTER);
        main.add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(khFont(Font.BOLD, 13));
        tabs.addTab("  ព័ត៌មានបុគ្គលិក & ប្រាក់ខែ  ", center());
        tabs.addTab("  ម៉ោងចេញចូលប្រចាំថ្ងៃ (Daily Attendance)  ", dailyAttendanceTab());
        tabs.addTab("  របាយការណ៍ថ្ងៃធ្វើការប្រចាំខែ (Monthly Report)  ", monthlyReportTab());

        main.add(tabs, BorderLayout.CENTER);
        add(main);

        type.addActionListener(e -> {
            if (!loading) { updateFieldStates(); calculateAttendance(); }
        });

        KeyAdapter recalc = new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { calculateAttendance(); }
        };
        salary.addKeyListener(recalc);
        bonus.addKeyListener(recalc);

        ChangeListener spListener = e -> calculateAttendance();
        checkInSpinner.addChangeListener(spListener);
        checkOutSpinner.addChangeListener(spListener);

        KeyAdapter dailyRecalc = new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { calculateDailyAttendance(); }
        };
        dailySalary.addKeyListener(dailyRecalc);
        dailyBonus.addKeyListener(dailyRecalc);

        ChangeListener dailySpListener = e -> calculateDailyAttendance();
        dailyInSpinner.addChangeListener(dailySpListener);
        dailyOutSpinner.addChangeListener(dailySpListener);

        dailyEmpCombo.addActionListener(e -> {
            loadDailyEmployeeInfo();
            calculateDailyAttendance();
        });
        dailyTypeCombo.addActionListener(e -> {
            updateDailyFieldStates();
            calculateDailyAttendance();
        });

        updateFieldStates();
        updateDailyFieldStates();
        refresh();
        refreshDailyEmpCombo();
        refreshDailyTable();
        refreshMonthlyReport();
        setVisible(true);
    }

    // ===== Field States =====
    private boolean isSalaryWithBonusRole(String t) {
        return "HR".equals(t) || "Accountant".equals(t);
    }

    private void updateFieldStates() {
        String t = (String) type.getSelectedItem();
        setFieldEnabled(salary, true);
        setFieldEnabled(bonus, isSalaryWithBonusRole(t));
    }

    private void setFieldEnabled(JTextField field, boolean enabled) {
        field.setEnabled(enabled);
        field.setBackground(enabled ? Color.WHITE : DISABLED_BG);
        field.setForeground(enabled ? DARK : DISABLED_FG);
        if (!enabled) field.setText("");
    }

    private void updateDailyFieldStates() {
        String t = (String) dailyTypeCombo.getSelectedItem();
        setDailyFieldEnabled(dailySalary, true);
        setDailyFieldEnabled(dailyBonus, isSalaryWithBonusRole(t));
    }

    private void setDailyFieldEnabled(JTextField field, boolean enabled) {
        field.setEnabled(enabled);
        field.setBackground(enabled ? Color.WHITE : DISABLED_BG);
        field.setForeground(enabled ? DARK : DISABLED_FG);
        if (!enabled) field.setText("");
    }

    // ===== Header & Dashboard =====
    private JPanel header() {
        JLabel t = new JLabel("PAYROLL MANAGEMENT SYSTEM");
        t.setFont(enFont(Font.BOLD, 22));
        t.setForeground(Color.WHITE);

        JLabel s = new JLabel("គ្រប់គ្រងព័ត៌មានបុគ្គលិក ម៉ោងចេញចូល និងប្រាក់ខែ");
        s.setFont(khFont(Font.PLAIN, 13));
        s.setForeground(MUTED);

        JPanel box = new JPanel(new GridLayout(2, 1, 0, 2));
        box.setOpaque(false);
        box.add(t);
        box.add(s);

        JLabel adminLbl = new JLabel("👤 " + loggedUser + "  (Admin)");
        adminLbl.setFont(enFont(Font.BOLD, 12));
        adminLbl.setForeground(new Color(134, 239, 172));

        JButton logoutBtn = new JButton("LOGOUT");
        logoutBtn.setFont(enFont(Font.BOLD, 11));
        logoutBtn.setBackground(DANGER);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorder(new EmptyBorder(6, 12, 6, 12));
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.setOpaque(true);
        logoutBtn.setBorderPainted(false);
        logoutBtn.addActionListener(e -> logout());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(adminLbl);
        right.add(logoutBtn);

        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(DARK);
        h.setBorder(new EmptyBorder(12, 20, 12, 20));
        h.add(box,   BorderLayout.WEST);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "ចាកចេញពីគណនីនេះ?", "បញ្ជាក់", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        dispose();
        SwingUtilities.invokeLater(() -> {
            LoginDialog login = new LoginDialog(null);
            login.setVisible(true);
            if (login.isAuthenticated()) {
                new Main(login.getLoggedUser(), true);
            } else {
                System.exit(0);
            }
        });
    }

    private JPanel dashboard() {
        JPanel d = new JPanel(new GridLayout(1, 3, 12, 0));
        d.setOpaque(false);
        d.add(card("TOTAL EMPLOYEES", "ចំនួនបុគ្គលិកសរុប", totalEmployees, PRIMARY));
        d.add(card("TOTAL PAYROLL",   "ប្រាក់ខែសរុប",       totalPayroll,   SUCCESS));
        d.add(card("TOTAL DEDUCTION", "ប្រាក់កាត់សរុប",     totalDeduction, DANGER));
        return d;
    }

    private JPanel card(String title, String khmer, JLabel value, Color color) {
        JPanel p = new JPanel(new BorderLayout(2, 2));
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, color),
                new EmptyBorder(10, 16, 10, 16)));

        JLabel l = new JLabel(title + "  (" + khmer + ")");
        l.setFont(khFont(Font.BOLD, 12));
        l.setForeground(Color.GRAY);

        value.setFont(enFont(Font.BOLD, 22));
        value.setForeground(color);

        p.add(l, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    // ===== TAB 1 =====
    private JPanel center() {
        JPanel c = new JPanel(new BorderLayout(8, 8));
        c.setOpaque(false);

        JPanel forms = new JPanel(new GridLayout(1, 2, 12, 0));
        forms.setOpaque(false);
        forms.add(form());
        forms.add(attendanceForm());

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setOpaque(false);
        bottom.add(buttons(), BorderLayout.NORTH);
        bottom.add(tablePane(), BorderLayout.CENTER);
        bottom.add(statusBar(), BorderLayout.SOUTH);

        c.add(forms, BorderLayout.NORTH);
        c.add(bottom, BorderLayout.CENTER);
        return c;
    }

    private JPanel form() {
        JPanel f = new JPanel(new GridBagLayout());
        f.setBackground(CARD_BG);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER),
                        " ព័ត៌មានបុគ្គលិក ",
                        TitledBorder.LEFT, TitledBorder.TOP,
                        khFont(Font.BOLD, 13), DARK),
                new EmptyBorder(8, 14, 8, 14)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        addField(f, gc, 0, 0, "Employee ID",   id);
        addField(f, gc, 0, 2, "Employee Name", name);
        addField(f, gc, 1, 0, "Role",          type);
        addField(f, gc, 1, 2, "Salary ($)",    salary);
        addField(f, gc, 2, 0, "Bonus ($)",     bonus);
        return f;
    }

    private JPanel attendanceForm() {
        JPanel f = new JPanel(new BorderLayout(6, 6));
        f.setBackground(CARD_BG);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER),
                        " ម៉ោងចេញចូលបុគ្គលិក (Attendance) ",
                        TitledBorder.LEFT, TitledBorder.TOP,
                        khFont(Font.BOLD, 13), PRIMARY),
                new EmptyBorder(8, 12, 8, 12)));

        JPanel top = new JPanel(new GridBagLayout());
        top.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(3, 3, 3, 3);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        top.add(lbl("ម៉ោងចូល៖"), gc);

        gc.gridx = 1; gc.weightx = 1;
        styleSpinner(checkInSpinner, 85, 32);
        top.add(checkInSpinner, gc);

        gc.gridx = 2; gc.weightx = 0;
        top.add(lbl("ម៉ោងចេញ៖"), gc);

        gc.gridx = 3; gc.weightx = 1;
        styleSpinner(checkOutSpinner, 85, 32);
        top.add(checkOutSpinner, gc);

        gc.gridx = 4; gc.weightx = 0;
        JButton quickBtn = new JButton("08:00 - 17:00");
        quickBtn.setFont(enFont(Font.BOLD, 11));
        quickBtn.setBackground(PRIMARY);
        quickBtn.setForeground(Color.WHITE);
        quickBtn.setFocusPainted(false);
        quickBtn.setBorder(new EmptyBorder(6, 10, 6, 10));
        quickBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        quickBtn.setOpaque(true);
        quickBtn.setBorderPainted(false);
        quickBtn.addActionListener(e -> {
            setSpinnerTime(checkInSpinner, "08:00");
            setSpinnerTime(checkOutSpinner, "17:00");
            calculateAttendance();
        });
        top.add(quickBtn, gc);

        JPanel result = new JPanel(new GridLayout(1, 5, 6, 0));
        result.setOpaque(false);
        result.setBorder(new EmptyBorder(6, 0, 6, 0));
        result.add(resultBox("ម៉ោងធ្វើការ", workHoursLbl, SUCCESS));
        result.add(resultBox("ម៉ោងយឺត",    lateLbl,      WARNING));
        result.add(resultBox("ម៉ោងលើស",    otLbl,        PURPLE));
        result.add(resultBox("ម៉ោងខ្វះ",    underLbl,     WARNING));
        result.add(resultBox("ប្រាក់កាត់",  deductionLbl, DANGER));

        JPanel bottom = new JPanel(new BorderLayout(4, 4));
        bottom.setOpaque(false);
        attStatusLbl.setFont(khFont(Font.BOLD, 12));
        attStatusLbl.setForeground(MUTED);
        attStatusLbl.setHorizontalAlignment(SwingConstants.CENTER);
        attStatusLbl.setBorder(new EmptyBorder(4, 0, 4, 0));

        JLabel note = new JLabel("<html><center><i>ម៉ោងស្តង់ដារ៖ 08:00 - 17:00 "
                + "| យឺតកាត់ " + (int)(LATE_RATE * 100) + "% "
                + "| ខ្វះកាត់ " + (int)(UNDERTIME_RATE * 100) + "% "
                + "| លើសបន្ថែម " + (int)(OVERTIME_RATE * 100) + "%</i></center></html>");
        note.setFont(khFont(Font.PLAIN, 11));
        note.setForeground(MUTED);
        note.setHorizontalAlignment(SwingConstants.CENTER);

        bottom.add(attStatusLbl, BorderLayout.NORTH);
        bottom.add(note, BorderLayout.SOUTH);

        f.add(top, BorderLayout.NORTH);
        f.add(result, BorderLayout.CENTER);
        f.add(bottom, BorderLayout.SOUTH);
        return f;
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(khFont(Font.BOLD, 12));
        l.setForeground(DARK);
        return l;
    }

    private void styleSpinner(JSpinner sp, int w, int h) {
        sp.setPreferredSize(new Dimension(w, h));
    }

    private JPanel resultBox(String title, JLabel value, Color color) {
        JPanel p = new JPanel(new BorderLayout(2, 2));
        p.setBackground(new Color(248, 250, 252));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(6, 6, 6, 6)));

        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(khFont(Font.PLAIN, 11));
        t.setForeground(GRAY);

        value.setFont(khFont(Font.BOLD, 13));
        value.setForeground(color);
        value.setHorizontalAlignment(SwingConstants.CENTER);

        p.add(t, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private void addField(JPanel p, GridBagConstraints gc, int row, int col,
                          String label, JComponent field) {
        gc.gridx = col;
        gc.gridy = row;
        gc.weightx = 0;
        JLabel l = new JLabel(label);
        l.setFont(hasKhmer(label) ? khFont(Font.BOLD, 12) : enFont(Font.BOLD, 12));
        l.setForeground(DARK);
        l.setPreferredSize(new Dimension(120, 18));
        p.add(l, gc);

        gc.gridx = col + 1;
        gc.weightx = 1;
        field.setPreferredSize(new Dimension(150, 30));
        if (field instanceof JTextField) {
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER),
                    new EmptyBorder(4, 8, 4, 8)));
            field.setFont(khFont(Font.PLAIN, 13));
        } else if (field instanceof JComboBox) {
            field.setFont(enFont(Font.PLAIN, 13));
            field.setBorder(BorderFactory.createLineBorder(BORDER));
        }
        p.add(field, gc);
    }

    private boolean hasKhmer(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) >= 0x1780 && s.charAt(i) <= 0x17FF) return true;
        }
        return false;
    }

    private JPanel buttons() {
        JButton addBtn    = btn("ADD",    PRIMARY, PRIMARY_HOVER);
        JButton updateBtn = btn("UPDATE", SUCCESS, SUCCESS_HOVER);
        JButton clearBtn  = btn("CLEAR",  GRAY,    GRAY.darker());
        JButton delBtn    = btn("DELETE", DANGER,  DANGER_HOVER);

        addBtn.setEnabled(isAdmin);
        updateBtn.setEnabled(isAdmin);
        delBtn.setEnabled(isAdmin);

        addBtn.addActionListener(e -> { if (isAdmin) addEmployee(); });
        updateBtn.addActionListener(e -> { if (isAdmin) updateEmployee(); });
        clearBtn.addActionListener(e -> clearForm());
        delBtn.addActionListener(e -> { if (isAdmin) deleteEmployee(); });

        search.setPreferredSize(new Dimension(190, 32));
        search.setFont(khFont(Font.PLAIN, 13));
        search.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(4, 8, 4, 8)));
        search.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { refresh(); }
        });

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(lbl("ស្វែងរក៖"));
        left.add(search);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(addBtn);
        right.add(updateBtn);
        right.add(clearBtn);
        right.add(delBtn);

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 1, 1, new Color(226, 232, 240)),
                new EmptyBorder(8, 12, 8, 12)));
        p.add(left,  BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private JButton btn(String text, Color normal, Color hover) {
        JButton b = new JButton(text);
        b.setBackground(normal);
        b.setForeground(Color.WHITE);
        b.setFont(enFont(Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setBorderPainted(false);

        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e)  { b.setBackground(normal); }
        });
        return b;
    }

    private JScrollPane tablePane() {
        setupTable(table, 42);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        for (int col : new int[]{0, 2, 4, 5}) {
            table.getColumnModel().getColumn(col).setCellRenderer(center);
        }
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(JLabel.RIGHT);
        table.getColumnModel().getColumn(3).setCellRenderer(right);
        table.getColumnModel().getColumn(6).setCellRenderer(right);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    int modelRow = table.convertRowIndexToModel(row);
                    Object idObj = model.getValueAt(modelRow, 0);
                    int empId = Integer.parseInt(String.valueOf(idObj));
                    Employee emp = findEmployeeById(empId);
                    if (emp != null) showDetails(emp);
                }
            }
        });

        JScrollPane s = new JScrollPane(table);
        s.setBorder(BorderFactory.createLineBorder(BORDER));
        s.getViewport().setBackground(Color.WHITE);
        return s;
    }

    private void setupTable(JTable t, int rowHeight) {
        t.setRowHeight(rowHeight);
        t.setFont(enFont(Font.PLAIN, 14));
        t.setSelectionBackground(new Color(191, 219, 254));
        t.setSelectionForeground(Color.BLACK);
        t.setGridColor(new Color(226, 232, 240));
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        t.getTableHeader().setFont(enFont(Font.BOLD, 13));
        t.getTableHeader().setBackground(DARK);
        t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setPreferredSize(new Dimension(0, 44));
        t.getTableHeader().setReorderingAllowed(false);
    }

    private JPanel statusBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(6, 12, 6, 12)));
        status.setFont(khFont(Font.PLAIN, 13));
        status.setForeground(GRAY);

        JLabel hint = new JLabel("ចុចលើជួរក្នុងតារាង ដើម្បីកែប្រែ ឬលុប");
        hint.setFont(khFont(Font.PLAIN, 12));
        hint.setForeground(MUTED);

        p.add(status, BorderLayout.WEST);
        p.add(hint,   BorderLayout.EAST);
        return p;
    }

    // ======================================================
    // ===== TAB 2: Daily Attendance =====
    // ======================================================
    private JPanel dailyAttendanceTab() {
        JPanel root = new JPanel(new BorderLayout(6, 6));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(6, 6, 6, 6));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER),
                        " បញ្ចូលម៉ោងចេញចូល និងគណនាតាមតួនាទីបុគ្គលិក ",
                        TitledBorder.LEFT, TitledBorder.TOP,
                        khFont(Font.BOLD, 13), PRIMARY),
                new EmptyBorder(6, 12, 6, 12)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        form.add(lbl("បុគ្គលិក៖"), gc);
        gc.gridx = 1; gc.weightx = 1;
        dailyEmpCombo.setPreferredSize(new Dimension(180, 30));
        dailyEmpCombo.setFont(enFont(Font.PLAIN, 13));
        form.add(dailyEmpCombo, gc);

        gc.gridx = 2; gc.weightx = 0;
        form.add(lbl("តួនាទី៖"), gc);
        gc.gridx = 3; gc.weightx = 1;
        dailyTypeCombo.setPreferredSize(new Dimension(130, 30));
        dailyTypeCombo.setFont(enFont(Font.PLAIN, 13));
        form.add(dailyTypeCombo, gc);

        gc.gridx = 4; gc.weightx = 0;
        form.add(lbl("កាលបរិច្ឆេទ៖"), gc);
        gc.gridx = 5; gc.weightx = 1;
        styleSpinner(dailyDateSpinner, 130, 32);
        form.add(dailyDateSpinner, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        form.add(lbl("ប្រាក់ខែ ($)៖"), gc);
        gc.gridx = 1; gc.weightx = 1;
        styleInputField(dailySalary);
        form.add(dailySalary, gc);

        gc.gridx = 2; gc.weightx = 0;
        form.add(lbl("Bonus ($)៖"), gc);
        gc.gridx = 3; gc.weightx = 1;
        styleInputField(dailyBonus);
        form.add(dailyBonus, gc);

        gc.gridx = 4; gc.weightx = 0;
        form.add(lbl("ម៉ោងចូល៖"), gc);
        gc.gridx = 5; gc.weightx = 1;
        styleSpinner(dailyInSpinner, 110, 32);
        form.add(dailyInSpinner, gc);

        gc.gridx = 0; gc.gridy = 2; gc.weightx = 0;
        form.add(lbl("ម៉ោងចេញ៖"), gc);
        gc.gridx = 1; gc.weightx = 1;
        styleSpinner(dailyOutSpinner, 110, 32);
        form.add(dailyOutSpinner, gc);

        gc.gridx = 2; gc.gridy = 2; gc.weightx = 0;
        JButton quickBtn = new JButton("08:00 - 17:00");
        quickBtn.setFont(enFont(Font.BOLD, 11));
        quickBtn.setBackground(PRIMARY);
        quickBtn.setForeground(Color.WHITE);
        quickBtn.setFocusPainted(false);
        quickBtn.setBorder(new EmptyBorder(5, 10, 5, 10));
        quickBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        quickBtn.setOpaque(true);
        quickBtn.setBorderPainted(false);
        quickBtn.addActionListener(e -> {
            setSpinnerTime(dailyInSpinner, "08:00");
            setSpinnerTime(dailyOutSpinner, "17:00");
            calculateDailyAttendance();
        });
        form.add(quickBtn, gc);

        JPanel result = new JPanel(new GridLayout(1, 6, 6, 0));
        result.setOpaque(false);
        result.setBorder(new EmptyBorder(6, 0, 4, 0));
        result.add(resultBox("ម៉ោងធ្វើការ", dailyHoursLbl,  SUCCESS));
        result.add(resultBox("ម៉ោងយឺត",    dailyLateLbl,   WARNING));
        result.add(resultBox("ម៉ោងលើស",    dailyOtLbl,     PURPLE));
        result.add(resultBox("ម៉ោងខ្វះ",    dailyUnderLbl,  WARNING));
        result.add(resultBox("ប្រាក់កាត់",  dailyDeductLbl, DANGER));
        result.add(resultBox("ប្រាក់សុទ្ធ", dailyNetLbl,    PRIMARY));

        dailyStatusLbl.setFont(khFont(Font.BOLD, 12));
        dailyStatusLbl.setForeground(MUTED);
        dailyStatusLbl.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel topBox = new JPanel(new BorderLayout(4, 4));
        topBox.setOpaque(false);
        topBox.add(form, BorderLayout.NORTH);
        topBox.add(result, BorderLayout.CENTER);
        topBox.add(dailyStatusLbl, BorderLayout.SOUTH);

        JButton saveBtn  = btn("SAVE ATTENDANCE",   SUCCESS, SUCCESS_HOVER);
        JButton delBtn   = btn("DELETE ATTENDANCE", DANGER,  DANGER_HOVER);
        JButton clearBtn = btn("CLEAR",             GRAY,    GRAY.darker());

        saveBtn.setEnabled(isAdmin);
        delBtn.setEnabled(isAdmin);

        saveBtn.addActionListener(e -> { if (isAdmin) saveDailyAttendance(); });
        delBtn.addActionListener(e -> { if (isAdmin) deleteDailyAttendance(); });
        clearBtn.addActionListener(e -> clearDailyForm());

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        btnBar.setOpaque(false);
        btnBar.add(saveBtn);
        btnBar.add(delBtn);
        btnBar.add(clearBtn);

        setupTable(dailyTable, 44);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        for (int col : new int[]{0, 1, 3, 4, 5, 6, 7, 8}) {
            dailyTable.getColumnModel().getColumn(col).setCellRenderer(center);
        }
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(JLabel.RIGHT);
        dailyTable.getColumnModel().getColumn(9).setCellRenderer(right);
        dailyTable.getColumnModel().getColumn(10).setCellRenderer(right);

        dailyTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = dailyTable.getSelectedRow();
                if (row != -1) {
                    int modelRow = dailyTable.convertRowIndexToModel(row);
                    String date = String.valueOf(dailyModel.getValueAt(modelRow, 0));
                    String empIdStr = String.valueOf(dailyModel.getValueAt(modelRow, 1));
                    String in  = String.valueOf(dailyModel.getValueAt(modelRow, 4));
                    String out = String.valueOf(dailyModel.getValueAt(modelRow, 5));

                    setSpinnerDate(dailyDateSpinner, date);
                    setSpinnerTime(dailyInSpinner, in);
                    setSpinnerTime(dailyOutSpinner, out);

                    for (int i = 0; i < dailyEmpCombo.getItemCount(); i++) {
                        if (dailyEmpCombo.getItemAt(i).startsWith(empIdStr + " - ")) {
                            dailyEmpCombo.setSelectedIndex(i);
                            break;
                        }
                    }
                    loadDailyEmployeeInfo();
                    calculateDailyAttendance();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(dailyTable);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel bottom = new JPanel(new BorderLayout(4, 4));
        bottom.setOpaque(false);
        bottom.add(btnBar, BorderLayout.NORTH);
        bottom.add(scroll, BorderLayout.CENTER);

        root.add(topBox, BorderLayout.NORTH);
        root.add(bottom, BorderLayout.CENTER);
        return root;
    }

    private void styleInputField(JTextField field) {
        field.setPreferredSize(new Dimension(110, 30));
        field.setFont(khFont(Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(4, 8, 4, 8)));
    }

    // ===== Daily Logic =====
    private void refreshDailyEmpCombo() {
        String selected = (String) dailyEmpCombo.getSelectedItem();
        dailyEmpCombo.removeAllItems();
        for (Employee e : service.getEmployees()) {
            dailyEmpCombo.addItem(e.getId() + " - " + e.getName());
        }
        if (selected != null) {
            for (int i = 0; i < dailyEmpCombo.getItemCount(); i++) {
                if (dailyEmpCombo.getItemAt(i).equals(selected)) {
                    dailyEmpCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void loadDailyEmployeeInfo() {
        Employee e = selectedDailyEmployee();
        if (e == null) return;

        dailyTypeCombo.setSelectedItem(e.getType());
        dailySalary.setText(fmt(e.getSalary()));
        dailyBonus.setText(fmt(e.getBonus()));
        updateDailyFieldStates();
        calculateDailyAttendance();
    }

    private Employee findEmployeeById(int id) {
        for (Employee e : service.getEmployees()) {
            if (e.getId() == id) return e;
        }
        return null;
    }

    private double[] calcAttendanceForEmployee(Employee e, String inText, String outText) {
        if (e == null) return new double[]{0,0,0,0,0,0};
        return calcAttendance(inText, outText, e.getHourlyRate(), e.calculatePay());
    }

    private double[] calcDailyAttendanceByType() {
        String t = (String) dailyTypeCombo.getSelectedItem();
        String inText = getSpinnerTime(dailyInSpinner);
        String outText = getSpinnerTime(dailyOutSpinner);

        double hourlyRate = 0;
        double baseSalary = 0;

        try {
            if (isSalaryWithBonusRole(t)) {
                double sal = parseNum(dailySalary);
                double bon = parseNum(dailyBonus);
                baseSalary = sal + bon;
                hourlyRate = sal / (STANDARD_HOURS * 22);
            } else {
                baseSalary = parseNum(dailySalary);
                hourlyRate = baseSalary / (STANDARD_HOURS * 22);
            }
        } catch (Exception ignored) {}

        return calcAttendance(inText, outText, hourlyRate, baseSalary);
    }

    private double parseNum(JTextField field) {
        if (!field.isEnabled()) return 0;
        String s = field.getText().trim();
        if (s.isEmpty()) return 0;
        try {
            double v = Double.parseDouble(s);
            return v < 0 ? 0 : v;
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private void calculateDailyAttendance() {
        double[] r = calcDailyAttendanceByType();

        dailyHoursLbl.setText(String.format(Locale.US, "%.2f ម៉ោង", r[0]));
        dailyLateLbl.setText(String.format(Locale.US, "%.0f នាទី", r[1]));
        dailyOtLbl.setText(String.format(Locale.US, "%.2f ម៉ោង", r[2]));
        dailyUnderLbl.setText(String.format(Locale.US, "%.2f ម៉ោង", r[3]));
        dailyDeductLbl.setText(String.format(Locale.US, "$%,.2f", r[4]));
        dailyNetLbl.setText(String.format(Locale.US, "$%,.2f", r[5]));

        if (getSpinnerTime(dailyInSpinner).isEmpty() || getSpinnerTime(dailyOutSpinner).isEmpty()) {
            dailyStatusLbl.setText("— មិនទាន់បំពេញម៉ោង —");
            dailyStatusLbl.setForeground(MUTED);
        } else if (r[1] == 0 && r[3] == 0 && r[2] == 0) {
            dailyStatusLbl.setText("✔ ទាន់ពេលវេលា ពេញម៉ោង");
            dailyStatusLbl.setForeground(ONTIME_FG);
        } else if (r[2] > 0) {
            dailyStatusLbl.setText("★ មានម៉ោងលើស " + String.format(Locale.US, "%.2f", r[2]) + " ម៉ោង");
            dailyStatusLbl.setForeground(PURPLE);
        } else if (r[3] > 0) {
            dailyStatusLbl.setText("✘ ខ្វះម៉ោង " + String.format(Locale.US, "%.2f", r[3]) + " ម៉ោង");
            dailyStatusLbl.setForeground(DANGER);
        } else {
            dailyStatusLbl.setText("⚠ យឺត " + (int)r[1] + " នាទី");
            dailyStatusLbl.setForeground(WARNING);
        }
    }

    private Employee selectedDailyEmployee() {
        String item = (String) dailyEmpCombo.getSelectedItem();
        if (item == null) return null;
        int idx = item.indexOf(" - ");
        if (idx <= 0) return null;
        try {
            int idVal = Integer.parseInt(item.substring(0, idx).trim());
            return findEmployeeById(idVal);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void saveDailyAttendance() {
        if (!isAdmin) { warn("តែ Admin ទេដែលអាចរក្សាទុកម៉ោងចេញចូលបាន"); return; }

        Employee e = selectedDailyEmployee();
        if (e == null) { warn("សូមជ្រើសរើសបុគ្គលិក"); return; }

        String dateStr = getSpinnerDate(dailyDateSpinner);
        String inText  = getSpinnerTime(dailyInSpinner);
        String outText = getSpinnerTime(dailyOutSpinner);

        if (inText.isEmpty() || outText.isEmpty()) {
            warn("សូមបញ្ចូលម៉ោងចូល និងម៉ោងចេញ");
            return;
        }

        LocalDate date = LocalDate.parse(dateStr, DATE_FMT);
        double[] r = calcAttendanceForEmployee(e, inText, outText);

        try {
            attendanceDAO.upsert(
                e.getId(), date, inText, outText,
                r[0], (int) r[1], r[2], r[3], r[4], r[5]
            );
            refreshDailyTable();
            refreshMonthlyReport();
            refresh();
            info("រក្សាទុកម៉ោងចេញចូលបានជោគជ័យ");
        } catch (SQLException ex) {
            err("មិនអាចរក្សាទុកបាន: " + ex.getMessage());
        }
    }

    private void deleteDailyAttendance() {
        if (!isAdmin) { warn("តែ Admin ទេដែលអាចលុបម៉ោងចេញចូលបាន"); return; }

        int row = dailyTable.getSelectedRow();
        if (row == -1) { warn("សូមជ្រើសរើសជួរក្នុងតារាង"); return; }

        int confirm = JOptionPane.showConfirmDialog(
                this, "លុបម៉ោងចេញចូលនេះ?", "បញ្ជាក់", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int modelRow = dailyTable.convertRowIndexToModel(row);
        String dateStr = String.valueOf(dailyModel.getValueAt(modelRow, 0));
        int empId = Integer.parseInt(String.valueOf(dailyModel.getValueAt(modelRow, 1)));

        try {
            attendanceDAO.delete(empId, LocalDate.parse(dateStr, DATE_FMT));
            refreshDailyTable();
            refreshMonthlyReport();
            refresh();
            clearDailyForm();
        } catch (SQLException ex) {
            err("មិនអាចលុបបាន: " + ex.getMessage());
        }
    }

    private void clearDailyForm() {
        setSpinnerDate(dailyDateSpinner, LocalDate.now().toString());
        setSpinnerTime(dailyInSpinner, "08:00");
        setSpinnerTime(dailyOutSpinner, "17:00");
        dailySalary.setText("");
        dailyBonus.setText("");
        dailyTable.clearSelection();
        calculateDailyAttendance();
    }

    private void refreshDailyTable() {
        dailyModel.setRowCount(0);
        try {
            for (Attendance a : attendanceDAO.findAll()) {
                Employee e = findEmployeeById(a.getEmployeeId());
                if (e == null) continue;

                dailyModel.addRow(new Object[]{
                        a.getWorkDate().toString(),
                        e.getId(),
                        e.getName(),
                        e.getType(),
                        a.getCheckIn(),
                        a.getCheckOut(),
                        String.format(Locale.US, "%.2f", a.getWorkHours()),
                        String.format(Locale.US, "%.2f", a.getOvertimeHours()),
                        String.format(Locale.US, "%.2f", a.getUndertimeHours()),
                        String.format(Locale.US, "$%,.2f", a.getDeduction()),
                        String.format(Locale.US, "$%,.2f", a.getNetPay())
                });
            }
        } catch (SQLException ex) {
            err("មិនអាចទាញទិន្នន័យបាន: " + ex.getMessage());
        }
    }

    // ======================================================
    // ===== TAB 3: Monthly Report =====
    // ======================================================
    private JPanel monthlyReportTab() {
        JPanel root = new JPanel(new BorderLayout(6, 6));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(6, 6, 6, 6));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filter.setBackground(CARD_BG);
        filter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(4, 10, 4, 10)));

        filter.add(lbl("ខែ៖"));
        monthCombo.setPreferredSize(new Dimension(60, 30));
        monthCombo.setFont(enFont(Font.BOLD, 13));
        filter.add(monthCombo);

        filter.add(lbl("ឆ្នាំ៖"));
        yearSpinner.setPreferredSize(new Dimension(85, 30));
        yearSpinner.setFont(enFont(Font.BOLD, 13));
        filter.add(yearSpinner);

        JButton refreshBtn = btn("REFRESH", PRIMARY, PRIMARY_HOVER);
        refreshBtn.addActionListener(e -> refreshMonthlyReport());
        filter.add(refreshBtn);

        filter.add(lbl("ស្វែងរក៖"));
        monthlySearch.setPreferredSize(new Dimension(170, 30));
        monthlySearch.setFont(khFont(Font.PLAIN, 13));
        monthlySearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(4, 8, 4, 8)));
        monthlySearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { refreshMonthlyReport(); }
        });
        filter.add(monthlySearch);

        monthlySummaryLbl.setFont(khFont(Font.BOLD, 13));
        monthlySummaryLbl.setForeground(GRAY);
        filter.add(monthlySummaryLbl);

        setupTable(monthlyTable, 44);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        for (int col : new int[]{0, 2, 3, 4, 5, 6}) {
            monthlyTable.getColumnModel().getColumn(col).setCellRenderer(center);
        }
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(JLabel.RIGHT);
        monthlyTable.getColumnModel().getColumn(7).setCellRenderer(right);
        monthlyTable.getColumnModel().getColumn(8).setCellRenderer(right);

        JScrollPane scroll = new JScrollPane(monthlyTable);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        root.add(filter, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        return root;
    }

    private void refreshMonthlyReport() {
        monthlyModel.setRowCount(0);
        int month = Integer.parseInt((String) monthCombo.getSelectedItem());
        int year  = (Integer) yearSpinner.getValue();
        String keyword = monthlySearch.getText().trim().toLowerCase();

        Map<Integer, double[]> perEmp = new HashMap<>();
        for (Employee e : service.getEmployees()) {
            perEmp.put(e.getId(), new double[]{0, 0, 0, 0, 0});
        }

        try {
            for (Attendance a : attendanceDAO.findByMonth(year, month)) {
                Employee e = findEmployeeById(a.getEmployeeId());
                if (e == null) continue;
                double[] acc = perEmp.get(a.getEmployeeId());
                if (acc == null) continue;
                acc[0] += 1;
                acc[1] += a.getWorkHours();
                acc[2] += a.getOvertimeHours();
                acc[3] += a.getUndertimeHours();
                acc[4] += a.getDeduction();
            }
        } catch (SQLException ex) {
            err("មិនអាចទាញរបាយការណ៍បាន: " + ex.getMessage());
            return;
        }

        int totalDays = 0, shown = 0;
        for (Employee e : service.getEmployees()) {
            if (!keyword.isEmpty()) {
                boolean matchName = e.getName().toLowerCase().contains(keyword);
                boolean matchId = String.valueOf(e.getId()).contains(keyword);
                if (!matchName && !matchId) continue;
            }

            double[] acc = perEmp.get(e.getId());
            if (acc == null) continue;

            double workDays   = acc[0];
            double totalHours = acc[1];
            double totalOT    = acc[2];
            double totalUnder = acc[3];
            double totalDed   = acc[4];

            double baseSalary = e.calculatePay();
            double hourlyRate = e.getHourlyRate();
            double otPay      = totalOT * hourlyRate * OVERTIME_RATE;
            double netPay     = baseSalary + otPay - totalDed;

            totalDays += (int) workDays;
            shown++;

            monthlyModel.addRow(new Object[]{
                    e.getId(),
                    e.getName(),
                    e.getType(),
                    (int) workDays,
                    String.format(Locale.US, "%.2f", totalHours),
                    String.format(Locale.US, "%.2f", totalOT),
                    String.format(Locale.US, "%.2f", totalUnder),
                    String.format(Locale.US, "$%,.2f", totalDed),
                    String.format(Locale.US, "$%,.2f", netPay)
            });
        }

        monthlySummaryLbl.setText("  សរុបថ្ងៃធ្វើការ៖ " + totalDays
                + "  |  បង្ហាញ " + shown + " នាក់"
                + "  |  ខែ " + String.format(Locale.US, "%02d/%04d", month, year));
    }

    // ===== គណនាម៉ោងចេញចូល =====
    private double[] calcAttendance(String inText, String outText,
                                    double hourlyRate, double baseSalary) {
        if (inText == null || outText == null
                || inText.trim().isEmpty() || outText.trim().isEmpty()) {
            return new double[]{0, 0, 0, 0, 0, baseSalary};
        }
        try {
            LocalTime in  = parseTime(inText.trim());
            LocalTime out = parseTime(outText.trim());

            if (out.isBefore(in) || out.equals(in)) {
                out = out.plusHours(12);
            }

            double workHours = Duration.between(in, out).toMinutes() / 60.0;

            long lateMinutes = 0;
            if (in.isAfter(WORK_START)) {
                lateMinutes = Duration.between(WORK_START, in).toMinutes();
            }

            double otHours = 0;
            if (out.isAfter(WORK_END)) {
                otHours = Duration.between(WORK_END, out).toMinutes() / 60.0;
            }

            double underHours = 0;
            if (out.isBefore(WORK_END)) {
                underHours = Duration.between(out, WORK_END).toMinutes() / 60.0;
            }

            double deduction = 0;
            if (lateMinutes > 0) {
                deduction += (lateMinutes / 60.0) * hourlyRate * LATE_RATE;
            }
            if (underHours > 0) {
                deduction += underHours * hourlyRate * UNDERTIME_RATE;
            }

            double otPay = otHours * hourlyRate * OVERTIME_RATE;
            double netPay = baseSalary + otPay - deduction;

            return new double[]{workHours, lateMinutes, otHours, underHours, deduction, netPay};
        } catch (DateTimeParseException ex) {
            return new double[]{0, 0, 0, 0, 0, baseSalary};
        }
    }

    private static LocalTime parseTime(String s) {
        try {
            return LocalTime.parse(s, TIME_FMT2);
        } catch (DateTimeParseException e) {
            return LocalTime.parse(s, TIME_FMT);
        }
    }

    private double getHourlyRate() {
        try {
            return num(salary) / (STANDARD_HOURS * 22);
        } catch (Exception ignored) {}
        return 0;
    }

    private double getBaseSalary() {
        String t = (String) type.getSelectedItem();
        try {
            if (isSalaryWithBonusRole(t)) {
                return num(salary) + num(bonus);
            }
            return num(salary);
        } catch (Exception ignored) {}
        return 0;
    }

    private void calculateAttendance() {
        double[] r = calcAttendance(getSpinnerTime(checkInSpinner),
                getSpinnerTime(checkOutSpinner),
                getHourlyRate(), getBaseSalary());

        workHoursLbl.setText(String.format(Locale.US, "%.2f ម៉ោង", r[0]));
        lateLbl.setText(String.format(Locale.US, "%.0f នាទី", r[1]));
        otLbl.setText(String.format(Locale.US, "%.2f ម៉ោង", r[2]));
        underLbl.setText(String.format(Locale.US, "%.2f ម៉ោង", r[3]));
        deductionLbl.setText(String.format(Locale.US, "$%,.2f", r[4]));

        if (r[1] == 0 && r[3] == 0 && r[2] == 0) {
            attStatusLbl.setText("✔ ទាន់ពេលវេលា ពេញម៉ោង");
            attStatusLbl.setForeground(ONTIME_FG);
        } else if (r[2] > 0) {
            attStatusLbl.setText("★ មានម៉ោងលើស " + String.format(Locale.US, "%.2f", r[2]) + " ម៉ោង");
            attStatusLbl.setForeground(PURPLE);
        } else if (r[3] > 0) {
            attStatusLbl.setText("✘ ខ្វះម៉ោង " + String.format(Locale.US, "%.2f", r[3]) + " ម៉ោង");
            attStatusLbl.setForeground(DANGER);
        } else {
            attStatusLbl.setText("⚠ យឺត " + (int)r[1] + " នាទី");
            attStatusLbl.setForeground(WARNING);
        }
    }

    // ===== CRUD (DB) =====
    private void showDetails(Employee e) {
        loading = true;
        clearFieldsOnly();
        editingId = e.getId();
        id.setText(String.valueOf(e.getId()));
        name.setText(e.getName());

        type.setSelectedItem(e.getType());
        salary.setText(fmt(e.getSalary()));
        bonus.setText(fmt(e.getBonus()));

        updateFieldStates();
        calculateAttendance();
        loading = false;
        status.setText(" កំពុងកែប្រែបុគ្គលិក ID: " + editingId + " - " + e.getName() + " ");
    }

    // ✅ លុប Admin ចេញ
    private Employee buildEmployee(int idVal) {
        String t = (String) type.getSelectedItem();
        String n = name.getText().trim();
        if ("HR".equals(t))         return new HR(idVal, n, num(salary), num(bonus));
        if ("Accountant".equals(t)) return new Accountant(idVal, n, num(salary), num(bonus));
        if ("Cashier".equals(t))    return new Cashier(idVal, n, num(salary));
        if ("Staff".equals(t))      return new Staff(idVal, n, num(salary));
        if ("Security".equals(t))   return new Security(idVal, n, num(salary));
        return new Cleaner(idVal, n, num(salary));
    }

    private void addEmployee() {
        if (!isAdmin) { warn("តែ Admin ទេដែលអាចបន្ថែមបុគ្គលិកបាន"); return; }

        try {
            String idText = id.getText().trim();
            String empName = name.getText().trim();
            if (idText.isEmpty())  { warn("សូមបញ្ចូល ID"); return; }
            if (empName.isEmpty()) { warn("សូមបញ្ចូលឈ្មោះ"); return; }

            int newId = Integer.parseInt(idText);
            if (service.isDuplicateId(newId, -1)) {
                warn("ID ស្ទួន សូមប្រើ ID ផ្សេង"); return;
            }

            service.addEmployee(buildEmployee(newId));

            refresh();
            refreshDailyEmpCombo();
            refreshMonthlyReport();
            clearForm();
            info("បន្ថែមបានជោគជ័យ");
        } catch (NumberFormatException e) {
            err("សូមបញ្ចូលលេខត្រឹមត្រូវ");
        } catch (Exception e) {
            err(e.getMessage());
        }
    }

    private void updateEmployee() {
        if (!isAdmin) { warn("តែ Admin ទេដែលអាចកែប្រែបុគ្គលិកបាន"); return; }

        try {
            if (editingId == -1) {
                warn("សូមចុចជ្រើសរើសបុគ្គលិកក្នុងតារាងជាមុន"); return;
            }
            String empName = name.getText().trim();
            if (empName.isEmpty()) { warn("សូមបញ្ចូលឈ្មោះ"); return; }

            int newId = editingId;
            String idText = id.getText().trim();
            if (!idText.isEmpty()) {
                try { newId = Integer.parseInt(idText); }
                catch (NumberFormatException ex) { err("ID ត្រូវជាលេខ"); return; }
            }

            if (newId != editingId && service.isDuplicateId(newId, editingId)) {
                warn("ID ថ្មីស្ទួន"); return;
            }

            Employee updated = buildEmployee(newId);
            boolean ok = service.updateEmployee(editingId, updated);

            if (ok) {
                refresh();
                refreshDailyEmpCombo();
                refreshDailyTable();
                refreshMonthlyReport();
                clearForm();
                info("កែប្រែបានជោគជ័យ");
            } else {
                err("រកមិនឃើញបុគ្គលិក ដែលត្រូវកែប្រែ");
            }
        } catch (NumberFormatException e) {
            err("សូមបញ្ចូលលេខត្រឹមត្រូវ");
        } catch (Exception e) {
            err(e.getMessage());
        }
    }

    private void deleteEmployee() {
        if (!isAdmin) { warn("តែ Admin ទេដែលអាចលុបបុគ្គលិកបាន"); return; }

        int row = table.getSelectedRow();
        if (row == -1) { warn("សូមជ្រើសរើសបុគ្គលិក"); return; }
        int confirm = JOptionPane.showConfirmDialog(
                this, "លុបបុគ្គលិកនេះ?\n(Attendance ទាំងអស់នឹងលុបដោយស្វ័យប្រវត្តិ)",
                "បញ្ជាក់", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        int modelRow = table.convertRowIndexToModel(row);
        Object idObj = model.getValueAt(modelRow, 0);
        int empId = Integer.parseInt(String.valueOf(idObj));
        Employee emp = findEmployeeById(empId);

        if (emp != null) {
            try {
                service.removeEmployee(emp);
                refresh();
                refreshDailyEmpCombo();
                refreshDailyTable();
                refreshMonthlyReport();
                clearForm();
                info("លុបបានជោគជ័យ");
            } catch (SQLException ex) {
                err("មិនអាចលុបបាន: " + ex.getMessage());
            }
        }
    }

    private void clearFieldsOnly() {
        id.setText(""); name.setText(""); salary.setText(""); bonus.setText("");
        setSpinnerTime(checkInSpinner, "08:00");
        setSpinnerTime(checkOutSpinner, "17:00");
        workHoursLbl.setText("0.00 ម៉ោង");
        lateLbl.setText("0 នាទី");
        otLbl.setText("0.00 ម៉ោង");
        underLbl.setText("0.00 ម៉ោង");
        deductionLbl.setText("$0.00");
        attStatusLbl.setText("— មិនទាន់បំពេញម៉ោង —");
        attStatusLbl.setForeground(MUTED);
        type.setSelectedIndex(0);
        updateFieldStates();
    }

    private void clearForm() {
        editingId = -1;
        clearFieldsOnly();
        table.clearSelection();
        status.setText(" មិនមានបុគ្គលិកត្រូវបានជ្រើសរើស ");
    }

    private void refresh() {
        model.setRowCount(0);
        List<Employee> list = service.searchByName(search.getText());
        double totalDeduct = 0;

        for (Employee e : list) {
            Attendance a = null;
            try {
                a = attendanceDAO.findByDate(e.getId(), LocalDate.now());
            } catch (SQLException ignored) {}

            String inStr  = (a != null && a.getCheckIn() != null && !a.getCheckIn().isEmpty())
                            ? a.getCheckIn() : "-";
            String outStr = (a != null && a.getCheckOut() != null && !a.getCheckOut().isEmpty())
                            ? a.getCheckOut() : "-";

            double baseSalary = e.calculatePay();
            double[] r = calcAttendance(
                    (a != null ? a.getCheckIn() : ""),
                    (a != null ? a.getCheckOut() : ""),
                    e.getHourlyRate(), baseSalary);

            totalDeduct += r[4];

            model.addRow(new Object[]{
                    e.getId(),
                    e.getName(),
                    e.getType(),
                    String.format(Locale.US, "$%,.2f", baseSalary),
                    inStr,
                    outStr,
                    String.format(Locale.US, "$%,.2f", r[5])
            });
        }

        totalEmployees.setText(String.valueOf(service.getTotalEmployees()));
        totalPayroll.setText(String.format(Locale.US, "$%,.2f", service.getTotalPayroll()));
        totalDeduction.setText(String.format(Locale.US, "$%,.2f", totalDeduct));
    }

    private double num(JTextField field) {
        if (!field.isEnabled()) return 0;
        String s = field.getText().trim();
        if (s.isEmpty()) return 0;
        double v = Double.parseDouble(s);
        if (v < 0) throw new IllegalArgumentException("លេខត្រូវ >= 0");
        return v;
    }

    private String fmt(double v) { return String.format(Locale.US, "%.2f", v); }

    private void warn(String m) { JOptionPane.showMessageDialog(this, m, "ព្រមាន", JOptionPane.WARNING_MESSAGE); }
    private void err(String m)  { JOptionPane.showMessageDialog(this, m, "កំហុស", JOptionPane.ERROR_MESSAGE); }
    private void info(String m) { JOptionPane.showMessageDialog(this, m, "ជោគជ័យ", JOptionPane.INFORMATION_MESSAGE); }

    // ===== Main =====
    public static void main(String[] args) {
        Font kh = khFont(Font.PLAIN, 13);
        UIManager.put("defaultFont", kh);

        if (!DBConnection.testConnection()) {
            JOptionPane.showMessageDialog(null,
                "មិនអាចភ្ជាប់ទៅ SQL Server បានទេ!\n\n"
              + "សូមពិនិត្យ:\n"
              + "  • SQL Server កំពុង RUNNING\n"
              + "  • Username/Password ក្នុង DBConnection.java ត្រឹមត្រូវ\n"
              + "  • Database 'PayrollDB' បានបង្កើត\n"
              + "  • mssql-jdbc.jar បានបន្ថែមក្នុង Libraries\n"
              + "  • TCP/IP Port 1433 បើក",
                "Database Connection Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        Runtime.getRuntime().addShutdownHook(new Thread(DBConnection::close));

        SwingUtilities.invokeLater(() -> {
            LoginDialog login = new LoginDialog(null);
            login.setVisible(true);

            if (!login.isAuthenticated()) {
                System.exit(0);
                return;
            }

            new Main(login.getLoggedUser(), true);
        });
    }
}