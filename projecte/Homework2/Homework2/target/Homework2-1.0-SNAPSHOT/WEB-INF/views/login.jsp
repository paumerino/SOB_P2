<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="ca">
<head>
    <meta charset="UTF-8">
    <title>Login</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/estil.css">
</head>
<body>

    <nav class="navbar">
        <div class="logo">
            <a href="${pageContext.request.contextPath}/Web/Models" style="color:white; text-decoration:none;">CATÀLEG MODELS IA SOB</a>
        </div>
    </nav>

    <div class="login-container">
        <h2 style="color:#555;">INICIA SESSIÓ</h2>
        
        <%-- Si el servidor envia un atribut anomenat error, aquest bloc s'activa i mostra una alerta --%>
        <c:if test="${not empty error}">
            <div class="alert-box alert-danger">
                <span style="font-size: 1.2em;">⚠️</span> 
                <span>${error}</span>
            </div>
        </c:if>
        
        <%-- Es mostra un missatge quan l'usuari surt de la seva sessió iniciada --%>
        <c:if test="${not empty logoutMsg}">
            <div class="alert-box alert-success">
                <span style="font-size: 1.2em;">✅</span>
                <span>${logoutMsg}</span>
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/Web/login" method="POST">
            <%-- Token per evitar atacs de falsificacions de peticions --%>
            <input type="hidden" name="${mvc.csrf.name}" value="${mvc.csrf.token}"/>
            
            <div class="form-group">
                <div style="position:relative;">
                    <span style="position:absolute; left:10px; top:12px; color:#ccc;">👤</span>
                    <input type="text" name="username" class="form-control" style="padding-left:35px;" placeholder="Enter your username" required>
                </div>
            </div>
            
            <div class="form-group">
                <div style="position:relative;">
                    <span style="position:absolute; left:10px; top:12px; color:#ccc;">🔒</span>
                    <input type="password" name="password" class="form-control" style="padding-left:35px;" placeholder="Enter your password" required>
                </div>
            </div>
            
            <%-- Comunicació entre login.jsp i accesDenegat.jsp per moure's entre vistes --%>
            <input type="hidden" name="redirectUrl" value="${param.redirect}">

            <button type="submit" class="btn-login" style="background-color:#444;">LOGIN NOW</button>
        </form>
            
        <div style="margin-top: 20px; border-top: 1px solid #eee; padding-top: 20px;">
            <a href="${pageContext.request.contextPath}/Web/Models" style="text-decoration: none; color: #666; font-weight: bold;">
                ← Tornar al Catàleg
            </a>
        </div>
    </div>

</body>
</html>