package dao;

import database.DBConnection;
import com.expensetracker.model.Transaction;
import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
public class TransactionDAO {

    public boolean addTransaction(Transaction transaction, String type) {

        String sql = "INSERT INTO transactions " +
                "(type, amount, category, description, transaction_date) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, type);
            ps.setDouble(2, transaction.getAmount());
            ps.setString(3, transaction.getCategory());
            ps.setString(4, transaction.getDescription());
            ps.setDate(5, java.sql.Date.valueOf(
                    transaction.getTransactionDate()));

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Error saving transaction: " + e.getMessage());
            return false;
        }
    }
    public void viewTransactions() {

        String sql = "SELECT * FROM transactions";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== ALL TRANSACTIONS =====");

            while (rs.next()) {

                System.out.println("-------------------------");
                System.out.println("ID: " + rs.getInt("transaction_id"));
                System.out.println("Type: " + rs.getString("type"));
                System.out.println("Amount: " + rs.getDouble("amount"));
                System.out.println("Category: " + rs.getString("category"));
                System.out.println("Description: " + rs.getString("description"));
                System.out.println("Date: " + rs.getDate("transaction_date"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public boolean updateTransaction(int id, double amount,
                                     String category, String description) {

        String sql = "UPDATE transactions SET amount=?, " +
                "category=?, description=? WHERE transaction_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, amount);
            ps.setString(2, category);
            ps.setString(3, description);
            ps.setInt(4, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean deleteTransaction(int id) {

        String sql = "DELETE FROM transactions WHERE transaction_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
        public void showFinancialSummary() {

            double totalIncome = 0;
            double totalExpense = 0;

            String sql = "SELECT type, SUM(amount) AS total " +
                    "FROM transactions GROUP BY type";

            try {
                Connection con = DBConnection.getConnection();
                Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(sql);

                while (rs.next()) {

                    String type = rs.getString("type");
                    double total = rs.getDouble("total");

                    if (type.equalsIgnoreCase("INCOME")) {
                        totalIncome = total;
                    }
                    else if (type.equalsIgnoreCase("EXPENSE")) {
                        totalExpense = total;
                    }
                }

                double balance = totalIncome - totalExpense;

                System.out.println("\n===== FINANCIAL SUMMARY =====");
                System.out.println();
                System.out.println("Total Income: Rs." + totalIncome);
                System.out.println("Total Expense: Rs." + totalExpense);
                System.out.println("Available Balance: Rs." + balance);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    public void showMonthlySummary(int month, int year) {

        String sql = "SELECT " +
                "COALESCE(SUM(CASE WHEN type='INCOME' THEN amount ELSE 0 END), 0) AS income, " +
                "COALESCE(SUM(CASE WHEN type='EXPENSE' THEN amount ELSE 0 END), 0) AS expense " +
                "FROM transactions " +
                "WHERE MONTH(transaction_date)=? AND YEAR(transaction_date)=?";

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, month);
            ps.setInt(2, year);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                double income = rs.getDouble("income");
                double expense = rs.getDouble("expense");
                double balance = income - expense;

                System.out.println("\n===== MONTHLY SUMMARY =====");
                System.out.println();
                System.out.println("Total Income: Rs." + income);
                System.out.println("Total Expense: Rs." + expense);
                System.out.println("Available Balance: Rs." + balance);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void categoryWiseExpenseReport() {

        String sql = "SELECT category, SUM(amount) AS total " +
                "FROM transactions " +
                "WHERE type = 'EXPENSE' " +
                "GROUP BY category";

        double totalExpense = 0;

        try {
            Connection con = DBConnection.getConnection();
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            System.out.println("\n===== CATEGORY-WISE EXPENSE REPORT =====\n");

            while (rs.next()) {

                String category = rs.getString("category");
                double amount = rs.getDouble("total");

                System.out.println(category + " : Rs." + amount);

                totalExpense += amount;
            }

            System.out.println("\nTotal Expense : Rs." + totalExpense);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public boolean setMonthlyBudget(int month, int year, double limit) {

        String sql = "INSERT INTO monthly_budgets (month, year, budget_limit) " +
                "VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE budget_limit = ?";

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, month);
            ps.setInt(2, year);
            ps.setDouble(3, limit);
            ps.setDouble(4, limit);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public void checkBudget(int month, int year) {

        String budgetSQL = "SELECT budget_limit FROM monthly_budgets " +
                "WHERE month = ? AND year = ?";

        String expenseSQL = "SELECT COALESCE(SUM(amount), 0) AS total " +
                "FROM transactions " +
                "WHERE type = 'EXPENSE' " +
                "AND MONTH(transaction_date) = ? " +
                "AND YEAR(transaction_date) = ?";

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps1 = con.prepareStatement(budgetSQL);
            ps1.setInt(1, month);
            ps1.setInt(2, year);

            ResultSet rs1 = ps1.executeQuery();

            if (!rs1.next()) {
                System.out.println("No budget found for this month!");
                return;
            }

            double budget = rs1.getDouble("budget_limit");

            PreparedStatement ps2 = con.prepareStatement(expenseSQL);
            ps2.setInt(1, month);
            ps2.setInt(2, year);

            ResultSet rs2 = ps2.executeQuery();

            double expense = 0;

            if (rs2.next()) {
                expense = rs2.getDouble("total");
            }

            System.out.println("\n===== BUDGET STATUS =====\n");
            System.out.println("Monthly Budget : Rs." + budget);
            System.out.println("Total Expense  : Rs." + expense);

            if (expense > budget) {

                System.out.println("\nWARNING! Budget Exceeded!");
                System.out.println("Exceeded Amount: Rs." + (expense - budget));

            } else {

                System.out.println("\nBudget is within limit!");
                System.out.println("Remaining Amount: Rs." + (budget - expense));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    }
