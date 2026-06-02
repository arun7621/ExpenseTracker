<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.expensetracker.model.User, com.expensetracker.model.Expense" %>
<%@ page import="java.util.List" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect(request.getContextPath() + "/login"); return; }

    List<Expense> expenses = (List<Expense>) request.getAttribute("expenses");

    // Flash messages
    String successMsg = (String) session.getAttribute("successMessage");
    String errorMsg = (String) session.getAttribute("errorMessage");
    if (successMsg != null) session.removeAttribute("successMessage");
    if (errorMsg != null) session.removeAttribute("errorMessage");

    // Filter values
    String startDate = (String) request.getAttribute("startDate");
    String endDate = (String) request.getAttribute("endDate");
    String selectedCategory = (String) request.getAttribute("selectedCategory");
    String keyword = (String) request.getAttribute("keyword");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>All Expenses - Expense Tracker</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="app-layout">
    <button class="mobile-toggle" onclick="toggleSidebar()">&#9776;</button>

    <aside class="sidebar" id="sidebar">
        <div class="sidebar-brand">
            <h2><span class="brand-icon">&#128176;</span> ExpenseTracker</h2>
            <span>Manage your finances</span>
        </div>
        <nav class="sidebar-nav">
            <div class="nav-label">Menu</div>
            <a href="${pageContext.request.contextPath}/dashboard">
                <span class="nav-icon">&#128200;</span> Dashboard
            </a>
            <a href="${pageContext.request.contextPath}/addExpense">
                <span class="nav-icon">&#10133;</span> Add Expense
            </a>
            <a href="${pageContext.request.contextPath}/expenses" class="active">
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

    <main class="main-content">
        <div class="page-header" style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:12px;">
            <div>
                <h1>All Expenses</h1>
                <p>View and manage all your expense records</p>
            </div>
            <a href="${pageContext.request.contextPath}/addExpense" class="btn btn-success btn-sm">&#10133; New Expense</a>
        </div>

        <% if (successMsg != null) { %>
            <div class="alert alert-success">&#10004; <%= successMsg %></div>
        <% } %>
        <% if (errorMsg != null) { %>
            <div class="alert alert-error">&#9888; <%= errorMsg %></div>
        <% } %>

        <!-- Filter Bar -->
        <div class="filter-bar">
            <form action="${pageContext.request.contextPath}/expenses" method="get">
                <div class="filter-group">
                    <label>From Date</label>
                    <input type="date" name="startDate" value="<%= startDate != null ? startDate : "" %>">
                </div>
                <div class="filter-group">
                    <label>To Date</label>
                    <input type="date" name="endDate" value="<%= endDate != null ? endDate : "" %>">
                </div>
                <div class="filter-group">
                    <label>Category</label>
                    <select name="category">
                        <option value="">All Categories</option>
                        <option value="Food" <%= "Food".equals(selectedCategory) ? "selected" : "" %>>Food</option>
                        <option value="Travel" <%= "Travel".equals(selectedCategory) ? "selected" : "" %>>Travel</option>
                        <option value="Shopping" <%= "Shopping".equals(selectedCategory) ? "selected" : "" %>>Shopping</option>
                        <option value="Bills" <%= "Bills".equals(selectedCategory) ? "selected" : "" %>>Bills</option>
                        <option value="Entertainment" <%= "Entertainment".equals(selectedCategory) ? "selected" : "" %>>Entertainment</option>
                        <option value="Other" <%= "Other".equals(selectedCategory) ? "selected" : "" %>>Other</option>
                    </select>
                </div>
                <div class="filter-group">
                    <label>Search</label>
                    <input type="text" name="keyword" placeholder="Search by title..." value="<%= keyword != null ? keyword : "" %>">
                </div>
                <div class="filter-actions">
                    <button type="submit" class="btn btn-primary btn-sm">&#128269; Filter</button>
                    <a href="${pageContext.request.contextPath}/expenses" class="btn btn-outline btn-sm">Clear</a>
                </div>
            </form>
        </div>

        <!-- Expenses Table -->
        <div class="card">
            <div class="card-body" style="padding: 0;">
                <% if (expenses != null && !expenses.isEmpty()) { %>
                    <div class="table-responsive">
                        <table>
                            <thead>
                                <tr>
                                    <th>#</th>
                                    <th>Title</th>
                                    <th>Amount</th>
                                    <th>Category</th>
                                    <th>Date</th>
                                    <th>Notes</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <% int count = 1;
                                   for (Expense exp : expenses) {
                                    String badgeClass = "badge-" + exp.getCategory().toLowerCase();
                                %>
                                <tr>
                                    <td><%= count++ %></td>
                                    <td><strong><%= exp.getTitle() %></strong></td>
                                    <td>&#8377; <%= exp.getAmount() %></td>
                                    <td><span class="badge <%= badgeClass %>"><%= exp.getCategory() %></span></td>
                                    <td><%= exp.getExpenseDate() %></td>
                                    <td><%= exp.getNotes() != null && !exp.getNotes().isEmpty() ? exp.getNotes() : "-" %></td>
                                    <td>
                                        <div class="table-actions">
                                            <a href="${pageContext.request.contextPath}/editExpense?id=<%= exp.getId() %>" class="edit-btn">Edit</a>
                                            <a href="javascript:void(0)" onclick="confirmDelete(<%= exp.getId() %>)" class="delete-btn">Delete</a>
                                        </div>
                                    </td>
                                </tr>
                                <% } %>
                            </tbody>
                        </table>
                    </div>
                <% } else { %>
                    <div class="empty-state">
                        <div class="empty-icon">&#128203;</div>
                        <h3>No expenses found</h3>
                        <p>Try adjusting your filters or add a new expense</p>
                        <a href="${pageContext.request.contextPath}/addExpense" class="btn btn-primary btn-sm">&#10133; Add Expense</a>
                    </div>
                <% } %>
            </div>
        </div>
    </main>
</div>

<script>
function confirmDelete(id) {
    if (confirm('Are you sure you want to delete this expense? This action cannot be undone.')) {
        window.location.href = '${pageContext.request.contextPath}/deleteExpense?id=' + id;
    }
}
function toggleSidebar() { document.getElementById('sidebar').classList.toggle('open'); }
</script>
</body>
</html>
