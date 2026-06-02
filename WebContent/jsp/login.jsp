<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.expensetracker.model.User" %>
<%
    // Redirect to dashboard if already logged in
    User loggedUser = (User) session.getAttribute("user");
    if (loggedUser != null) {
        response.sendRedirect(request.getContextPath() + "/dashboard");
        return;
    }

    String error = (String) request.getAttribute("error");
    String successMessage = (String) session.getAttribute("successMessage");
    if (successMessage != null) session.removeAttribute("successMessage");
    String username = (String) request.getAttribute("username");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Expense Tracker</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="auth-wrapper">
    <div class="auth-card">
        <div class="logo">
            <h1>
                <span class="icon">&#128176;</span>
                ExpenseTracker
            </h1>
            <p>Track your daily expenses effortlessly</p>
        </div>

        <h2>Welcome Back</h2>

        <% if (error != null) { %>
            <div class="alert alert-error">&#9888; <%= error %></div>
        <% } %>

        <% if (successMessage != null) { %>
            <div class="alert alert-success">&#10004; <%= successMessage %></div>
        <% } %>

        <form action="${pageContext.request.contextPath}/login" method="post" id="loginForm">
            <div class="form-group">
                <label for="username">Username</label>
                <input type="text" id="username" name="username" 
                       placeholder="Enter your username"
                       value="<%= username != null ? username : "" %>" required>
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" 
                       placeholder="Enter your password" required>
            </div>

            <button type="submit" class="btn btn-primary">Sign In &#8594;</button>
        </form>

        <div class="auth-link">
            Don't have an account? <a href="${pageContext.request.contextPath}/register">Create one</a>
        </div>
    </div>
</div>

<script>
document.getElementById('loginForm').addEventListener('submit', function(e) {
    var username = document.getElementById('username').value.trim();
    var password = document.getElementById('password').value;
    if (username === '' || password === '') {
        e.preventDefault();
        alert('Please fill in all fields.');
    }
});
</script>
</body>
</html>
