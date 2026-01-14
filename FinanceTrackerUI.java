import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;

public class FinanceTrackerUI extends JFrame {

    private JTextField amountField, dateField;
    private JComboBox<String> categoryBox;
    private JTextField otherCategoryField;
    private JTextArea outputArea;

    private Account account;
    private CircleChartPanel chartPanel;

    public FinanceTrackerUI() {
        account = new Account();

        setTitle("💰 Personal Finance Tracker");
        setSize(1000, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(225, 235, 250));

       
        JLabel title = new JLabel("💰 PERSONAL FINANCE TRACKER", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 34));
        title.setForeground(new Color(30, 40, 90));
        title.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        add(title, BorderLayout.NORTH);

     
        JPanel formPanel = new JPanel(new GridLayout(9, 2, 12, 12));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 220), 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        formPanel.add(new JLabel("💵 Amount"));
        amountField = new JTextField();
        formPanel.add(amountField);

        formPanel.add(new JLabel("📂 Category"));
        categoryBox = new JComboBox<>(new String[]{
                "Food 🍔", "Rent 🏠", "Salary 💼", "Others ✏️"
        });
        formPanel.add(categoryBox);

        formPanel.add(new JLabel("✏ Specify Category"));
        otherCategoryField = new JTextField();
        otherCategoryField.setEnabled(false);
        formPanel.add(otherCategoryField);

        formPanel.add(new JLabel("📅 Date"));
        dateField = new JTextField(LocalDate.now().toString());
        formPanel.add(dateField);

        JButton incomeBtn = createButton("➕ Add Income", new Color(40, 167, 69));
        JButton expenseBtn = createButton("➖ Add Expense", new Color(220, 53, 69));
        JButton reportBtn = createButton("📊 View Report", new Color(0, 123, 255));
        JButton clearBtn = createButton("🧹 Clear All", new Color(108, 117, 125));

        formPanel.add(incomeBtn);
        formPanel.add(expenseBtn);
        formPanel.add(reportBtn);
        formPanel.add(clearBtn);


        outputArea = new JTextArea(7, 30);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Segoe UI", Font.BOLD, 15));
        outputArea.setBackground(new Color(245, 248, 255));
        outputArea.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(120, 150, 200), 2),
                "📤 OUTPUT"
        ));

        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(new Color(225, 235, 250));
        leftPanel.add(formPanel, BorderLayout.CENTER);
        leftPanel.add(new JScrollPane(outputArea), BorderLayout.SOUTH);

      
        chartPanel = new CircleChartPanel();
        chartPanel.setPreferredSize(new Dimension(420, 420));
        chartPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.DARK_GRAY, 2),
                "📈 Income vs Expense Distribution",
                0, 0,
                new Font("Segoe UI", Font.BOLD, 18)
        ));

        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(new Color(225, 235, 250));
        rightPanel.add(chartPanel);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                leftPanel,
                rightPanel
        );
        splitPane.setDividerLocation(550);
        add(splitPane, BorderLayout.CENTER);

       
        categoryBox.addActionListener(e ->
                otherCategoryField.setEnabled(
                        categoryBox.getSelectedItem().toString().contains("Others")
                )
        );

        incomeBtn.addActionListener(e -> addTransaction(true));
        expenseBtn.addActionListener(e -> addTransaction(false));
        reportBtn.addActionListener(e -> showReportWindow());
        clearBtn.addActionListener(e -> clearAll());
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        return btn;
    }

    private void addTransaction(boolean isIncome) {
        try {
            double amount = Double.parseDouble(amountField.getText());

            String category = categoryBox.getSelectedItem().toString();
            if (category.contains("Others")) {
                category = otherCategoryField.getText().trim();
            }

            if (isIncome)
                account.addTransaction(new Income(amount, category, dateField.getText()));
            else
                account.addTransaction(new Expense(amount, category, dateField.getText()));

            outputArea.setForeground(Color.BLACK);
            outputArea.setText(
                    (isIncome ? "Income Added: ₹" : "Expense Added: ₹") + amount +
                    "\nCategory: " + category
            );

            chartPanel.updateData(
                    account.getTotalIncome(),
                    account.getTotalExpense(),
                    account.getBalance()
            );

            amountField.setText(""); 

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid amount",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

 
    private void showReportWindow() {
        JFrame reportFrame = new JFrame("📊 Financial Report");
        reportFrame.setSize(400, 300);
        reportFrame.setLocationRelativeTo(this);

        JTextArea reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Segoe UI", Font.BOLD, 16));

        double balance = account.getBalance();

        reportArea.setText(
                "📊 REPORT SUMMARY\n\n" +
                "Total Income  : ₹" + account.getTotalIncome() + "\n" +
                "Total Expense : ₹" + account.getTotalExpense() + "\n" +
                "Balance       : ₹" + balance
        );

        reportFrame.add(new JScrollPane(reportArea));
        reportFrame.setVisible(true);
    }

    private void clearAll() {
        amountField.setText("");
        otherCategoryField.setText("");
        outputArea.setText("");
    }

    class CircleChartPanel extends JPanel {

        private double income, expense, balance;

        void updateData(double income, double expense, double balance) {
            this.income = income;
            this.expense = expense;
            this.balance = balance;
            repaint();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (income <= 0) return;

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int size = 240;
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            int x = cx - size / 2;
            int y = cy - size / 2;

            double expPct = (expense / income) * 100;
            int expAngle = (int) (expPct * 3.6);

            g2.setColor(new Color(220, 53, 69));
            g2.fillArc(x, y, size, size, 90, -expAngle);

            g2.setColor(new Color(40, 167, 69));
            g2.fillArc(x, y, size, size,
                    90 - expAngle,
                    -(360 - expAngle));

            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.setColor(Color.BLACK);

            g2.drawLine(cx, cy, cx + 110, cy - 60);
            g2.drawString(
                    "Expense: " + String.format("%.1f", expPct) +
                            "% (₹" + expense + ")",
                    cx + 115, cy - 60
            );

            g2.drawLine(cx, cy, cx - 140, cy + 60);
            g2.drawString(
                    "Income: " + String.format("%.1f", 100 - expPct) +
                            "% (₹" + balance + ")",
                    cx - 230, cy + 60
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FinanceTrackerUI().setVisible(true));
    }
}
