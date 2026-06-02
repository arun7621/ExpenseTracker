<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.expensetracker.model.User, com.expensetracker.model.Expense" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect(request.getContextPath() + "/login"); return; }
    Expense expense = (Expense) request.getAttribute("expense");
    if (expense == null) { response.sendRedirect(request.getContextPath() + "/expenses"); return; }
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Expense - Expense Tracker</title>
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
            <h1>Edit Expense</h1>
            <p>Update the details of your expense</p>
        </div>

        <div class="card">
            <div class="card-header">
                <h3>&#9998; Update Expense</h3>
            </div>
            <div class="card-body">
                <% if (error != null) { %>
                    <div class="alert alert-error">&#9888; <%= error %></div>
                <% } %>

                <form action="${pageContext.request.contextPath}/editExpense" method="post" id="editForm">
                    <input type="hidden" name="id" value="<%= expense.getId() %>">

                    <div class="form-row">
                        <div class="form-group">
                            <label for="title">Title *</label>
                            <input type="text" id="title" name="title" value="<%= expense.getTitle() %>" required maxlength="100">
                        </div>
                        <div class="form-group">
                            <label for="amount">Amount (&#8377;) *</label>
                            <input type="number" id="amount" name="amount" value="<%= expense.getAmount() %>" step="0.01" min="0.01" required>
                        </div>
                    </div>

                    <div class="form-row">
                        <div class="form-group">
                            <label for="category">Category</label>
                            <select id="category" name="category">
                                <option value="Food" <%= "Food".equals(expense.getCategory()) ? "selected" : "" %>>&#127828; Food</option>
                                <option value="Travel" <%= "Travel".equals(expense.getCategory()) ? "selected" : "" %>>&#9992; Travel</option>
                                <option value="Shopping" <%= "Shopping".equals(expense.getCategory()) ? "selected" : "" %>>&#128717; Shopping</option>
                                <option value="Bills" <%= "Bills".equals(expense.getCategory()) ? "selected" : "" %>>&#128179; Bills</option>
                                <option value="Entertainment" <%= "Entertainment".equals(expense.getCategory()) ? "selected" : "" %>>&#127910; Entertainment</option>
                                <option value="Other" <%= "Other".equals(expense.getCategory()) ? "selected" : "" %>>&#128230; Other</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label for="expenseDate">Date *</label>
                            <input type="date" id="expenseDate" name="expenseDate" value="<%= expense.getExpenseDate() %>" required>
                        </div>
                    </div>

                    <div class="form-group">
                        <label for="notes">Notes (Optional)</label>
                        <textarea id="notes" name="notes" rows="3"><%= expense.getNotes() != null ? expense.getNotes() : "" %></textarea>
                    </div>

                    <div style="display: flex; gap: 12px; margin-top: 8px;">
                        <button type="submit" class="btn btn-success">&#10004; Update Expense</button>
                        <a href="${pageContext.request.contextPath}/expenses" class="btn btn-outline">Cancel</a>
                    </div>
                </form>
            </div>
        </div>
    </main>
</div>

<script>
document.getElementById('editForm').addEventListener('submit', function(e) {
    var title = document.getElementById('title').value.trim();
    var amount = parseFloat(document.getElementById('amount').value);
    var date = document.getElementById('expenseDate').value;
    if (title === '') { e.preventDefault(); alert('Please enter a title.'); return; }
    if (isNaN(amount) || amount <= 0) { e.preventDefault(); alert('Please enter a valid amount.'); return; }
    if (date === '') { e.preventDefault(); alert('Please select a date.'); return; }
});
function toggleSidebar() { document.getElementById('sidebar').classList.toggle('open'); }
</script>
</body>
</html>
