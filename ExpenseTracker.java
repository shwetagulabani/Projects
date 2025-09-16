import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import javax.swing.*;

public class ExpenseTracker {
    private double balance = 0.0;
    private final JLabel balanceLabel;
    private final JTextArea incomeDetails, expenseDetails;
    private HashMap<String, Double> incomeCategories;
    private HashMap<String, Double> expenseCategories;

    // Currency formatter for INR
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    public ExpenseTracker() {
        incomeCategories = new HashMap<>();
        expenseCategories = new HashMap<>();
        // Initialize default categories
        incomeCategories.put("Salary", 0.0);
        incomeCategories.put("Bonus", 0.0);
        incomeCategories.put("Side Income", 0.0);
        incomeCategories.put("Renting Yield", 0.0);
        incomeCategories.put("Dividend From Stocks", 0.0);

        expenseCategories.put("Food", 0.0);
        expenseCategories.put("Travel", 0.0);
        expenseCategories.put("Bills", 0.0);
        expenseCategories.put("Loan Interest", 0.0);
        expenseCategories.put("Health", 0.0);
        expenseCategories.put("Education", 0.0);
        expenseCategories.put("Miscellaneous", 0.0);

        Font iosFont = loadCustomFont();

        JFrame frame = new JFrame("Expense Tracker");
        frame.setSize(700, 800);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JPanel balancePanel = new JPanel();
        balancePanel.setBackground(new Color(255, 229, 180));
        balancePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        balanceLabel = new JLabel("Current Balance: " + currencyFormat.format(0.0), SwingConstants.CENTER);
        balanceLabel.setFont(iosFont.deriveFont(24f));
        balanceLabel.setForeground(new Color(0, 128, 128));
        balancePanel.add(balanceLabel);
        frame.add(balancePanel, BorderLayout.NORTH);

        JPanel dashboardPanel = new JPanel();
        dashboardPanel.setLayout(new GridLayout(4, 1, 10, 10));
        dashboardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        dashboardPanel.setBackground(new Color(255, 229, 180));

        // Income card
        JPanel incomeCard = createCardPanel("Add Income", new Color(210, 180, 140), iosFont);
        JTextField incomeField = new JTextField(10);
        incomeField.setFont(iosFont);
        JComboBox<String> incomeCategoryBox = new JComboBox<>(incomeCategories.keySet().toArray(String[]::new));
        incomeCategoryBox.setFont(iosFont);
        JButton incomeButton = createStyledButton("Add", new Color(58, 91, 58), iosFont);
        incomeButton.addActionListener((ActionEvent e) -> {
            try {
                double income = Double.parseDouble(incomeField.getText());
                String category = (String) incomeCategoryBox.getSelectedItem();
                if (category != null) {
                    balance += income;
                    incomeCategories.put(category, incomeCategories.get(category) + income);
                    updateBalance();
                    updateIncomeDetails();
                    incomeField.setText("");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Invalid amount. Please enter a number.");
            }
        });
        incomeCard.add(new JLabel("Enter Amount:", SwingConstants.LEFT));
        incomeCard.add(incomeField);
        incomeCard.add(new JLabel("Category:", SwingConstants.LEFT));
        incomeCard.add(incomeCategoryBox);
        incomeCard.add(incomeButton);
        dashboardPanel.add(incomeCard);

        // Expense card
        JPanel expenseCard = createCardPanel("Add Expense", new Color(200, 162, 200), iosFont);
        JTextField expenseField = new JTextField(10);
        expenseField.setFont(iosFont);
        JComboBox<String> expenseCategoryBox = new JComboBox<>(expenseCategories.keySet().toArray(String[]::new));
        expenseCategoryBox.setFont(iosFont);
        JButton expenseButton = createStyledButton("Add", new Color(58, 91, 58), iosFont);
        expenseButton.addActionListener((ActionEvent e) -> {
            try {
                double expense = Double.parseDouble(expenseField.getText());
                String category = (String) expenseCategoryBox.getSelectedItem();
                if (category != null) {
                    balance -= expense;
                    expenseCategories.put(category, expenseCategories.get(category) + expense);
                    updateBalance();
                    updateExpenseDetails();
                    expenseField.setText("");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Invalid amount. Please enter a number.");
            }
        });
        expenseCard.add(new JLabel("Enter Amount:", SwingConstants.LEFT));
        expenseCard.add(expenseField);
        expenseCard.add(new JLabel("Category:", SwingConstants.LEFT));
        expenseCard.add(expenseCategoryBox);
        expenseCard.add(expenseButton);
        dashboardPanel.add(expenseCard);

        // Income breakdown
        JPanel incomeBreakdownCard = createCardPanel("Income Breakdown", new Color(128, 128, 128), iosFont);
        incomeDetails = new JTextArea(6, 25);
        incomeDetails.setFont(iosFont);
        incomeDetails.setEditable(false);
        JScrollPane incomeScrollPane = new JScrollPane(incomeDetails);
        incomeBreakdownCard.add(incomeScrollPane);
        updateIncomeDetails();
        dashboardPanel.add(incomeBreakdownCard);

        // Expense breakdown
        JPanel expenseBreakdownCard = createCardPanel("Expense Breakdown", new Color(174, 159, 128), iosFont);
        expenseDetails = new JTextArea(6, 25);
        expenseDetails.setFont(iosFont);
        expenseDetails.setEditable(false);
        JScrollPane expenseScrollPane = new JScrollPane(expenseDetails);
        expenseBreakdownCard.add(expenseScrollPane);
        updateExpenseDetails();
        dashboardPanel.add(expenseBreakdownCard);

        frame.add(dashboardPanel, BorderLayout.CENTER);

        frame.setVisible(true);
    }

    private Font loadCustomFont() {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new java.io.File("path/to/SF-Pro-Text-Regular.otf")).deriveFont(14f);
        } catch (FontFormatException | IOException ex) {
            return new Font("Arial", Font.PLAIN, 14);
        }
    }

    private JPanel createCardPanel(String title, Color backgroundColor, Font font) {
        JPanel card = new JPanel();
        card.setLayout(new FlowLayout());
        card.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(backgroundColor.darker(), 2),
                title,
                0,
                0,
                font.deriveFont(16f),
                backgroundColor.darker()
        ));
        card.setBackground(backgroundColor);
        return card;
    }

    private JButton createStyledButton(String text, Color color, Font font) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(font);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(80, 30));
        return button;
    }

    private void updateBalance() {
        balanceLabel.setText("Current Balance: " + currencyFormat.format(balance));
    }

    private void updateIncomeDetails() {
        StringBuilder details = new StringBuilder("Income Sources:\n");
        for (String category : incomeCategories.keySet()) {
            details.append(String.format("%-20s : %s\n", category, currencyFormat.format(incomeCategories.get(category))));
        }
        incomeDetails.setText(details.toString());
    }

    private void updateExpenseDetails() {
        StringBuilder details = new StringBuilder("Category-wise Expenses:\n");
        for (String category : expenseCategories.keySet()) {
            details.append(String.format("%-20s : %s\n", category, currencyFormat.format(expenseCategories.get(category))));
        }
        expenseDetails.setText(details.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ExpenseTracker::new);
    }
}

