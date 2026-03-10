<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- Importar llibreria de funcions (per manipular les etiquetes i capacitats) --%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="ca">
<head>
    <meta charset="UTF-8">
    <title>Model Específic - ${model.name}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/estil.css">
</head>
<body>

    <nav class="navbar">
        <div class="logo">
            <a href="${pageContext.request.contextPath}/Web/Models" style="color:white; text-decoration:none;">CATÀLEG MODELS IA SOB</a>
        </div>
        <%-- Barra de navegació intel·ligent (varia de dimensions segons si té usuari o no i els botons que contingui) --%>
        <div id="auth-section" class="nav-actions">
             <c:if test="${not empty sessionScope.user}">
                 <%-- Si hi ha usuari, mostrem botó de Benvingut! per veure detalls de l'usuari i botó per tancar sessió --%>
                <a href="${pageContext.request.contextPath}/Web/login/profile" class="nav-btn">
                    👤 Benvingut ${sessionScope.user.user}!
                </a>
                <a href="${pageContext.request.contextPath}/Web/login/logout" class="nav-btn logout">
                    🚪 Sortir
                </a>
            </c:if>
            <c:if test="${empty sessionScope.user}">
                <%-- Si no hi ha usuari, mostrem només botó per iniciar sessió i redirigir a la vista login --%>
                <a href="${pageContext.request.contextPath}/Web/login" class="nav-btn">
                    🔑 Iniciar Sessió
                </a>
            </c:if>
        </div>
    </nav>

            
    <main>
        <div id="detail-content" class="detail-container">
            
            <div style="margin-bottom: 20px;">
                <a href="${pageContext.request.contextPath}/Web/Models" class="btn-secondary" 
                   style="margin-top: 0; padding: 8px 15px; font-size: 0.9rem;">
                    ← Tornar al Catàleg
                </a>
            </div>
            
            <%-- Mostrem els detalls de cada model accedint a les variables amb model.variable --%>
            <div class="card-header">
                <img src="${pageContext.request.contextPath}/resources/img/AImodel.png" 
                    class="provider-logo" 
                    width="80" 
                    alt="AI Model Icon">
                <div>
                    <h1 style="margin:0; font-size:2em;">
                        ${model.name} 
                        <span style="font-size:0.5em; border:1px solid #ccc; border-radius:10px; padding:2px 8px; color:#666;">
                            Version: ${model.version}
                        </span>
                    </h1>
                    <p style="color:#666; margin:5px 0;">
                        ${model.publisher} • Last updated: ${model.lastUpdate}
                    </p>
                </div>
            </div>
            
            <p style="font-size:1.1em; line-height:1.6; margin: 20px 0;">
                ${model.description}
            </p>
            
            <div style="margin-bottom:30px;">
                <%-- Amb la llibreria de funcions utilitzem fn (amb les capacitats, cada cop que hi ha una coma tallem el text i fem una etiqueta) --%>
                <c:set var="caps" value="${fn:split(model.capabilities, ',')}" />
                <c:forEach var="cap" items="${caps}">
                    <span class="badge" style="margin-right:5px;">${cap}</span>
                </c:forEach>
            </div>
            
            <h2 style="border-bottom:1px solid #eee; padding-bottom:10px;">Model Specifications</h2>
            <div class="specs-list">
                <div class="spec-item"><span class="spec-label">Context Length</span> <span class="spec-value">${model.contextLength}</span></div>
                <div class="spec-item"><span class="spec-label">Quality Index</span> <span class="spec-value">${model.qualityIndex}</span></div>
                <div class="spec-item"><span class="spec-label">License</span> <span class="spec-value">${model.license}</span></div>
                <div class="spec-item"><span class="spec-label">Training Data</span> <span class="spec-value">${model.trainingData}</span></div>
                <div class="spec-item"><span class="spec-label">Input Type</span> <span class="spec-value">${model.inputType}</span></div>
                <div class="spec-item"><span class="spec-label">Output Type</span> <span class="spec-value">${model.outputType}</span></div>
                <div class="spec-item"><span class="spec-label">Languages</span> <span class="spec-value">${model.languages}</span></div>
            </div>
            
        </div>
    </main>

</body>
</html>