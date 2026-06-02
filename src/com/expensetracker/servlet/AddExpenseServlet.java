package com.expensetracker.servlet;

import com.expensetracker.dao.ExpenseDAO;
import com.expensetracker.model.Expense;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;

/**
 * Handles adding a new expense.
 * GET  -> displays add expense form
 * POST -> processes form submission
 */
public class AddExpenseServlet extends HttpServlet {

    private ExpenseDAO expenseDAO = new ExpenseDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        request.getRequestDispatcher("/jsp/addExpense.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = (int) session.getAttribute("userId");

        String title = request.getParameter("title").trim();
        String amountStr = request.getParameter("amount").trim();
        String category = request.getParameter("category");
        String dateStr = request.getParameter("expenseDate");
        String notes = request.getParameter("notes");

        // Server-side validation
        if (title.isEmpty() || amountStr.isEmpty() || dateStr.isEmpty()) {
            request.setAttribute("error", "Title, Amount, and Date are required fields.");
            request.getRequestDispatcher("/jsp/addExpense.jsp").forward(request, response);
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                request.setAttribute("error", "Amount must be greater than zero.");
                request.getRequestDispatcher("/jsp/addExpense.jsp").forward(request, response);
                return;
            }
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid amount format.");
            request.getRequestDispatcher("/jsp/addExpense.jsp").forward(request, response);
            return;
        }

        Date expenseDate;
        try {
            expenseDate = Date.valueOf(dateStr);
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", "Invalid date format. Use YYYY-MM-DD.");
            request.getRequestDispatcher("/jsp/addExpense.jsp").forward(request, response);
            return;
        }

        Expense expense = new Expense(userId, title, amount, category, expenseDate, notes);
        boolean success = expenseDAO.addExpense(expense);

        if (success) {
            session.setAttribute("successMessage", "Expense added successfully!");
            response.sendRedirect(request.getContextPath() + "/expenses");
        } else {
            request.setAttribute("error", "Failed to add expense. Please try again.");
            request.getRequestDispatcher("/jsp/addExpense.jsp").forward(request, response);
        }
    }
}
