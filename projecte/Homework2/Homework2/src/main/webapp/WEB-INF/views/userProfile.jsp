<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="ca">
<head>
    <meta charset="UTF-8">
    <title>Info Usuari</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/estil.css">
</head>
<body>

    <nav class="navbar">
        <div class="logo">
            <a href="${pageContext.request.contextPath}/Web/Models" style="color:white; text-decoration:none;">CATÀLEG MODELS IA SOB</a>
        </div>
        <div id="auth-section" class="nav-actions">
            <a href="${pageContext.request.contextPath}/Web/login/logout" class="nav-btn logout">
                🚪 Sortir
            </a>
        </div>
    </nav>

    <div class="login-container" style="text-align: center; margin-top: 80px;">
        
        <div style="font-size: 4rem; margin-bottom: 20px;">
            ℹ️
        </div>

        <h2 style="color: #333; margin-bottom: 30px;">Detalls de l'usuari</h2>

        <div style="background-color: #f9f9f9; padding: 20px; border-radius: 8px; border: 1px solid #ddd; display: inline-block; width: 100%; box-sizing: border-box;">
            
            <p style="font-size: 1.1rem; color: #555; margin: 10px 0;">
                <strong>Usuari actiu:</strong> 
                <span style="color: #007bff;">${sessionScope.user.user}</span>
            </p>
        </div>

        <a href="${pageContext.request.contextPath}/Web/Models" 
           class="btn-login" 
           style="display: block; text-decoration: none; margin-top: 30px; background-color: #6c757d; color: white;">
           TORNAR AL CATÀLEG
        </a>

    </div>

</body>
</html>