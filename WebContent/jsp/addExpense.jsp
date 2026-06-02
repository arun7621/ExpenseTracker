<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.expensetracker.model.User" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect(request.getContextPath() + "/login"); return; }
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Add Expense - Expense Tracker</title>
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
            <a href="${pageContext.request.contextPath}/addExpense" class="active">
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

    <main class="main-content">
        <div class="page-header">
            <h1>Add New Expense</h1>
            <p>Record a new expense entry</p>
        </div>

        <div class="card">
            <div class="card-header">
                <h3>&#128221; Expense Details</h3>
            </div>
            <div class="card-body">
                <% if (error != null) { %>
                    <div class="alert alert-error">&#9888; <%= error %></div>
                <% } %>

                <form action="${pageContext.request.contextPath}/addExpense" method="post" id="expenseForm">
                    <div class="form-row">
                        <div class="form-group">
                            <label for="title">Title *</label>
                            <input type="text" id="title" name="title" placeholder="e.g. Lunch, Uber ride" required maxlength="100">
                        </div>
                        <div class="form-group">
                            <label for="amount">Amount (&#8377;) *</label>
                            <input type="number" id="amount" name="amount" placeholder="0.00" step="0.01" min="0.01" required>
                        </div>
                    </div>

                    <div class="form-row">
                        <div class="form-group">
                            <label for="category">Category</label>
                            <select id="category" name="category">
                                <option value="Food">&#127828; Food</option>
                                <option value="Travel">&#9992; Travel</option>
                                <option value="Shopping">&#128717; Shopping</option>
                                <option value="Bills">&#128179; Bills</option>
                                <option value="Entertainment">&#127910; Entertainment</option>
                                <option value="Other">&#128230; Other</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label for="expenseDate">Date *</label>
                            <input type="date" id="expenseDate" name="expenseDate" required>
                        </div>
                    </div>

                    <div class="form-group">
                        <label for="notes">Notes (Optional)</label>
                        <textarea id="notes" name="notes" placeholder="Add any additional details..." rows="3"></textarea>
                    </div>

                    <div style="display: flex; gap: 12px; margin-top: 8px;">
                        <button type="submit" class="btn btn-success">&#10004; Save Expense</button>
                        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline">Cancel</a>
                    </div>
                </form>
            </div>
        </div>
    </main>
</div>

<script>
// Set today's date as default
document.getElementById('expenseDate').valueAsDate = new Date();

document.getElementById('expenseForm').addEventListener('submit', function(e) {
    var title = document.getElementById('title').value.trim();
    var amount = parseFloat(document.getElementById('amount').value);
    var date = document.getElementById('expenseDate').value;

    if (title === '') { e.preventDefault(); alert('Please enter a title.'); return; }
    if (isNaN(amount) || amount <= 0) { e.preventDefault(); alert('Please enter a valid amount.'); return; }
    if (date === '') { e.preventDefault(); alert('Please select a date.'); return; }
});

function toggleSidebar() {
    document.getElementById('sidebar').classList.toggle('open');
}
</script>
</body>
</html>
