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
import java.util.List;
import java.util.Map;

/**
 * Dashboard servlet that shows expense summaries.
 */
public class DashboardServlet extends HttpServlet {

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

        // Dashboard data
        BigDecimal todayTotal = expenseDAO.getTodayTotal(userId);
        BigDecimal monthTotal = expenseDAO.getMonthTotal(userId);
        Map<String, BigDecimal> categoryBreakdown = expenseDAO.getCategoryBreakdown(userId);
        List<Expense> recentExpenses = expenseDAO.getRecentExpenses(userId, 5);

        request.setAttribute("todayTotal", todayTotal);
        request.setAttribute("monthTotal", monthTotal);
        request.setAttribute("categoryBreakdown", categoryBreakdown);
        request.setAttribute("recentExpenses", recentExpenses);

        request.getRequestDispatcher("/jsp/dashboard.jsp").forward(request, response);
    }
}
