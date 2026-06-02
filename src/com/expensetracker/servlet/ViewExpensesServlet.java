package com.expensetracker.servlet;

import com.expensetracker.dao.ExpenseDAO;
import com.expensetracker.model.Expense;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Date;
import java.util.List;

/**
 * Handles viewing all expenses with filter/search capabilities.
 */
public class ViewExpensesServlet extends HttpServlet {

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

        // Get filter parameters
        String startDateStr = request.getParameter("startDate");
        String endDateStr = request.getParameter("endDate");
        String category = request.getParameter("category");
        String keyword = request.getParameter("keyword");

        List<Expense> expenses;

        // Check if any filters are applied
        boolean hasFilters = (startDateStr != null && !startDateStr.isEmpty()) ||
                             (endDateStr != null && !endDateStr.isEmpty()) ||
                             (category != null && !category.isEmpty()) ||
                             (keyword != null && !keyword.isEmpty());

        if (hasFilters) {
            Date startDate = null;
            Date endDate = null;

            try {
                if (startDateStr != null && !startDateStr.isEmpty()) {
                    startDate = Date.valueOf(startDateStr);
                }
                if (endDateStr != null && !endDateStr.isEmpty()) {
                    endDate = Date.valueOf(endDateStr);
                }
            } catch (IllegalArgumentException e) {
                // Invalid date, ignore filters
            }

            expenses = expenseDAO.filterExpenses(userId, startDate, endDate, category, keyword);

            // Preserve filter values in request attributes
            request.setAttribute("startDate", startDateStr);
            request.setAttribute("endDate", endDateStr);
            request.setAttribute("selectedCategory", category);
            request.setAttribute("keyword", keyword);
        } else {
            expenses = expenseDAO.getAllExpenses(userId);
        }

        request.setAttribute("expenses", expenses);
        request.getRequestDispatcher("/jsp/viewExpenses.jsp").forward(request, response);
    }
}
