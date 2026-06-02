package com.expensetracker.servlet;

import com.expensetracker.dao.ExpenseDAO;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Handles expense deletion.
 * GET -> deletes expense and redirects to expense list.
 */
public class DeleteExpenseServlet extends HttpServlet {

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

        boolean success = expenseDAO.deleteExpense(expenseId, userId);

        if (success) {
            session.setAttribute("successMessage", "Expense deleted successfully!");
        } else {
            session.setAttribute("errorMessage", "Failed to delete expense.");
        }

        response.sendRedirect(request.getContextPath() + "/expenses");
    }
}
