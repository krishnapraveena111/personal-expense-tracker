//package com.docsence;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.

import database.DBConnection;
import java.sql.Connection;

import dao.TransactionDAO;
import com.expensetracker.model.Income;
import com.expensetracker.model.Expense;

import java.time.LocalDate;
import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);
    static TransactionDAO dao = new TransactionDAO();

    public static void main(String[] args) {

        while (true) {

            System.out.println("\n===== PERSONAL EXPENSE TRACKER =====");
            System.out.println("1. Add Income");
            System.out.println("2. Add Expense");
            System.out.println("3. View All Transactions");
            System.out.println("4. Update Transaction");
            System.out.println("5. Delete Transaction");
            System.out.println("6. Financial Summary");
            System.out.println("7. Monthly Summary");
            System.out.println("8. Category-wise Expense Report");
            System.out.println("9. Set Monthly Budget");
            System.out.println("10. Check Budget Status");
            System.out.println(". Exit");
            System.out.print("Enter your choice: ");
            int choice;

            try {
                choice = Integer.parseInt(sc.nextLine());

            } catch (NumberFormatException e) {
                System.out.println("Invalid choice! Enter numbers only.");
                continue;
            }

            switch (choice) {

                case 1:
                    addIncome();
                    break;

                case 2:
                    addExpense();
                    break;

                case 3:
                    dao.viewTransactions();
                    break;

                case 4:
                    updateTransaction();
                    break;

                case 5:
                    deleteTransaction();
                    break;
                case 6:
                    dao.showFinancialSummary();
                    break;
                case 7:
                    monthlySummary();
                    break;
                case 8:
                    dao.categoryWiseExpenseReport();
                    break;
                case 9:
                    setMonthlyBudget();
                    break;

                case 10:
                    checkBudget();
                    break;
                case 11:
                    System.out.println("Thank you!");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
    static void addIncome() {
        double amount = getValidAmount();
        System.out.print("Enter amount: ");
        amount = Double.parseDouble(sc.nextLine());

        System.out.print("Enter category: ");
        String category = sc.nextLine();

        System.out.print("Enter description: ");
        String description = sc.nextLine();
        LocalDate date = getValidDate();
        //System.out.print("Enter date (YYYY-MM-DD): ");
        //LocalDate date = LocalDate.parse(sc.nextLine());

        Income income = new Income(
                amount, category, description, date
        );

        if (dao.addTransaction(income, "INCOME")) {
            System.out.println("Income added successfully!");
        } else {
            System.out.println("Failed to add income.");
        }
    }
    static void addExpense() {
        double amount = getValidAmount();
        System.out.print("Enter amount: ");
         amount = Double.parseDouble(sc.nextLine());

        System.out.print("Enter category: ");
        String category = sc.nextLine();

        System.out.print("Enter description: ");
        String description = sc.nextLine();
        LocalDate date = getValidDate();
        //System.out.print("Enter date (YYYY-MM-DD): ");
        //LocalDate date = LocalDate.parse(sc.nextLine());

        Expense expense = new Expense(
                amount, category, description, date
        );

        if (dao.addTransaction(expense, "EXPENSE")) {
            System.out.println("Expense added successfully!");
        } else {
            System.out.println("Failed to add expense.");
        }
    }
    static void updateTransaction() {

        System.out.print("Enter transaction ID: ");
        int id = Integer.parseInt(sc.nextLine());

        System.out.print("Enter new amount: ");
        double amount = Double.parseDouble(sc.nextLine());

        System.out.print("Enter new category: ");
        String category = sc.nextLine();

        System.out.print("Enter new description: ");
        String description = sc.nextLine();

        if (dao.updateTransaction(id, amount, category, description)) {
            System.out.println("Transaction updated successfully!");
        } else {
            System.out.println("Transaction not found or update failed!");
        }
    }
    static void deleteTransaction() {

        System.out.print("Enter transaction ID: ");
        int id = Integer.parseInt(sc.nextLine());

        System.out.print("Are you sure? (yes/no): ");
        String confirm = sc.nextLine();

        if (confirm.equalsIgnoreCase("yes")) {

            if (dao.deleteTransaction(id)) {
                System.out.println("Transaction deleted successfully!");
            } else {
                System.out.println("Transaction not found or deletion failed!");
            }

        } else {
            System.out.println("Deletion cancelled.");
        }
    }
    static void monthlySummary() {

        System.out.print("Enter Month (1-12): ");
        int month = Integer.parseInt(sc.nextLine());

        System.out.print("Enter Year: ");
        int year = Integer.parseInt(sc.nextLine());

        dao.showMonthlySummary(month, year);
    }
    static void setMonthlyBudget() {

        System.out.print("Enter month (1-12): ");
        int month = Integer.parseInt(sc.nextLine());

        System.out.print("Enter year: ");
        int year = Integer.parseInt(sc.nextLine());

        System.out.print("Enter spending limit: ");
        double limit = Double.parseDouble(sc.nextLine());

        if (month < 1 || month > 12 || year < 1 || limit <= 0) {
            System.out.println("Invalid input!");
            return;
        }

        if (dao.setMonthlyBudget(month, year, limit)) {
            System.out.println("Monthly budget set successfully!");
        } else {
            System.out.println("Failed to set budget.");
        }
    }

    static void checkBudget() {

        System.out.print("Enter month (1-12): ");
        int month = Integer.parseInt(sc.nextLine());

        System.out.print("Enter year: ");
        int year = Integer.parseInt(sc.nextLine());

        if (month < 1 || month > 12 || year < 1) {
            System.out.println("Invalid month or year!");
            return;
        }

        dao.checkBudget(month, year);
    }
    static double getValidAmount() {

        while (true) {
            try {
                System.out.print("Enter amount: ");
                double amount = Double.parseDouble(sc.nextLine());

                if (amount <= 0) {
                    System.out.println("Amount must be greater than zero!");
                    continue;
                }

                return amount;

            } catch (NumberFormatException e) {
                System.out.println("Invalid amount! Enter numbers only.");
            }
        }
    }
    static LocalDate getValidDate() {

        while (true) {
            try {
                System.out.print("Enter date (YYYY-MM-DD): ");
                LocalDate date = LocalDate.parse(sc.nextLine());

                return date;

            } catch (Exception e) {
                System.out.println("Invalid date! Please use YYYY-MM-DD.");
            }
        }
    }
}