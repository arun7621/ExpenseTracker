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
 * Handles editing an existing expense.
 * GET  -> loads expense data and shows edit form
 * POST -> processes the update
 */
public class EditExpenseServlet extends HttpServlet {

    private ExpenseDAO expenseDAO = new ExpenseDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        String idStr = request.getParameter("id");

        if (idStr == null || idStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/expenses");
            return;
        }

        int expenseId;
        try {
            expenseId = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/expenses");
            return;
        }

        Expense expense = expenseDAO.getExpenseById(expenseId, userId);
        if (expense == null) {
            session.setAttribute("errorMessage", "Expense not found or access denied.");
            response.sendRedirect(request.getContextPath() + "/expenses");
            return;
        }

        request.setAttribute("expense", expense);
        request.getRequestDispatcher("/jsp/editExpense.jsp").forward(request, response);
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

        int expenseId;
        try {
            expenseId = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/expenses");
            return;
        }

        String title = request.getParameter("title").trim();
        String amountStr = request.getParameter("amount").trim();
        String category = request.getParameter("category");
        String dateStr = request.getParameter("expenseDate");
        String notes = request.getParameter("notes");

        // Server-side validation
        if (title.isEmpty() || amountStr.isEmpty() || dateStr.isEmpty()) {
            request.setAttribute("error", "Title, Amount, and Date are required fields.");
            Expense expense = expenseDAO.getExpenseById(expenseId, userId);
            request.setAttribute("expense", expense);
            request.getRequestDispatcher("/jsp/editExpense.jsp").forward(request, response);
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                request.setAttribute("error", "Amount must be greater than zero.");
                Expense expense = expenseDAO.getExpenseById(expenseId, userId);
                request.setAttribute("expense", expense);
                request.getRequestDispatcher("/jsp/editExpense.jsp").forward(request, response);
                return;
            }
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid amount format.");
            Expense expense = expenseDAO.getExpenseById(expenseId, userId);
            request.setAttribute("expense", expense);
            request.getRequestDispatcher("/jsp/editExpense.jsp").forward(request, response);
            return;
        }

        Date expenseDate;
        try {
            expenseDate = Date.valueOf(dateStr);
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", "Invalid date format.");
            Expense expense = expenseDAO.getExpenseById(expenseId, userId);
            request.setAttribute("expense", expense);
            request.getRequestDispatcher("/jsp/editExpense.jsp").forward(request, response);
            return;
        }

        Expense expense = new Expense();
        expense.setId(expenseId);
        expense.setUserId(userId);
        expense.setTitle(title);
        expense.setAmount(amount);
        expense.setCategory(category);
        expense.setExpenseDate(expenseDate);
        expense.setNotes(notes);

        boolean success = expenseDAO.updateExpense(expense);

        if (success) {
            session.setAttribute("successMessage", "Expense updated successfully!");
            response.sendRedirect(request.getContextPath() + "/expenses");
        } else {
            request.setAttribute("error", "Failed to update expense. Please try again.");
            request.setAttribute("expense", expense);
            request.getRequestDispatcher("/jsp/editExpense.jsp").forward(request, response);
        }
    }
}
