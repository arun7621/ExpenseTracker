<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.expensetracker.model.User, com.expensetracker.model.Expense" %>
<%@ page import="java.util.List, java.util.Map, java.math.BigDecimal" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect(request.getContextPath() + "/login"); return; }

    BigDecimal todayTotal = (BigDecimal) request.getAttribute("todayTotal");
    BigDecimal monthTotal = (BigDecimal) request.getAttribute("monthTotal");
    Map<String, BigDecimal> categoryBreakdown = (Map<String, BigDecimal>) request.getAttribute("categoryBreakdown");
    List<Expense> recentExpenses = (List<Expense>) request.getAttribute("recentExpenses");

    // Calculate max for bar chart
    BigDecimal maxCat = BigDecimal.ZERO;
    if (categoryBreakdown != null) {
        for (BigDecimal val : categoryBreakdown.values()) {
            if (val.compareTo(maxCat) > 0) maxCat = val;
        }
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - Expense Tracker</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="app-layout">
    <button class="mobile-toggle" onclick="toggleSidebar()">&#9776;</button>

    <!-- Sidebar -->
    <aside class="sidebar" id="sidebar">
        <div class="sidebar-brand">
            <h2><span class="brand-icon">&#128176;</span> ExpenseTracker</h2>
            <span>Manage your finances</span>
        </div>
        <nav class="sidebar-nav">
            <div class="nav-label">Menu</div>
            <a href="${pageContext.request.contextPath}/dashboard" class="active">
                <span class="nav-icon">&#128200;</span> Dashboard
            </a>
            <a href="${pageContext.request.contextPath}/addExpense">
                <span class="nav-icon">&#10133;</span> Add Expense
            </a>
            <a href="${pageContext.request.contextPath}/expenses">
                <span class="nav-icon">&#128196;</span> View All
            </a>
            <div class="nav-label">Account</div>
            <a href="${pageContext.request.contextPath}/logout">
                <span class="nav-icon">&#128682;</span> Logout
            </a>
        </nav>
        <div class="sidebar-user">
            <div class="avatar"><%= user.getUsername().substring(0, 1).toUpperCase() %></div>
            <div class="user-info">
                <div class="name"><%= user.getUsername() %></div>
                <div class="role">Member</div>
            </div>
        </div>
    </aside>

    <!-- Main Content -->
    <main class="main-content">
        <div class="page-header">
            <h1>Dashboard</h1>
            <p>Welcome back, <strong><%= user.getUsername() %></strong>! Here's your expense overview.</p>
        </div>

        <!-- Stats Cards -->
        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-icon green">&#128178;</div>
                <div class="stat-info">
                    <h4>Today's Spending</h4>
                    <div class="amount">&#8377; <%= todayTotal != null ? todayTotal : "0.00" %></div>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon blue">&#128197;</div>
                <div class="stat-info">
                    <h4>This Month</h4>
                    <div class="amount">&#8377; <%= monthTotal != null ? monthTotal : "0.00" %></div>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon orange">&#128202;</div>
                <div class="stat-info">
                    <h4>Categories</h4>
                    <div class="amount"><%= categoryBreakdown != null ? categoryBreakdown.size() : 0 %></div>
                </div>
            </div>
        </div>

        <div class="form-row" style="gap: 20px; margin-bottom: 0;">
            <!-- Category Breakdown -->
            <div class="card">
                <div class="card-header">
                    <h3>&#128202; Category Breakdown (This Month)</h3>
                </div>
                <div class="card-body">
                    <% if (categoryBreakdown != null && !categoryBreakdown.isEmpty()) { %>
                        <ul class="category-list">
                            <% for (Map.Entry<String, BigDecimal> entry : categoryBreakdown.entrySet()) {
                                int percentage = maxCat.compareTo(BigDecimal.ZERO) > 0
                                    ? entry.getValue().multiply(new BigDecimal(100)).divide(maxCat, 0, BigDecimal.ROUND_HALF_UP).intValue()
                                    : 0;
                            %>
                            <li class="category-item">
                                <div class="cat-header">
                                    <span class="cat-name"><%= entry.getKey() %></span>
                                    <span class="cat-amount">&#8377; <%= entry.getValue() %></span>
                                </div>
                                <div class="bar-bg">
                                    <div class="bar-fill" style="width: <%= percentage %>%"></div>
                                </div>
                            </li>
                            <% } %>
                        </ul>
                    <% } else { %>
                        <div class="empty-state">
                            <div class="empty-icon">&#128200;</div>
                            <h3>No data yet</h3>
                            <p>Add expenses to see category breakdown</p>
                        </div>
                    <% } %>
                </div>
            </div>

            <!-- Recent Transactions -->
            <div class="card">
                <div class="card-header">
                    <h3>&#128337; Recent Transactions</h3>
                    <a href="${pageContext.request.contextPath}/expenses" class="btn btn-outline btn-sm">View All</a>
                </div>
                <div class="card-body" style="padding: 0;">
                    <% if (recentExpenses != null && !recentExpenses.isEmpty()) { %>
                        <div class="table-responsive">
                            <table>
                                <thead>
                                    <tr>
                                        <th>Title</th>
                                        <th>Amount</th>
                                        <th>Category</th>
                                        <th>Date</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% for (Expense exp : recentExpenses) {
                                        String badgeClass = "badge-" + exp.getCategory().toLowerCase();
                                    %>
                                    <tr>
                                        <td><strong><%= exp.getTitle() %></strong></td>
                                        <td>&#8377; <%= exp.getAmount() %></td>
                                        <td><span class="badge <%= badgeClass %>"><%= exp.getCategory() %></span></td>
                                        <td><%= exp.getExpenseDate() %></td>
                                    </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    <% } else { %>
                        <div class="empty-state">
                            <div class="empty-icon">&#128203;</div>
                            <h3>No transactions</h3>
                            <p>Start by adding your first expense</p>
                            <a href="${pageContext.request.contextPath}/addExpense" class="btn btn-primary btn-sm">Add Expense</a>
                        </div>
                    <% } %>
                </div>
            </div>
        </div>
    </main>
</div>

<script>
function toggleSidebar() {
    document.getElementById('sidebar').classList.toggle('open');
}
</script>
</body>
</html>
