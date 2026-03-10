<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- Importar llibreria de funcions (per manipular les etiquetes i capacitats) --%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="ca">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Catàleg Models IA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/estil.css"> 
</head>
<body>

    <nav class="navbar">
        <div class="logo">CATÀLEG MODELS IA SOB</div>
        <%-- Barra de navegació intel·ligent (varia de dimensions segons si té usuari o no i els botons que contingui) --%>
        <div id="auth-section" class="nav-actions">
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                     <%-- Si hi ha usuari, mostrem botó de Benvingut! per veure detalls de l'usuari i botó per tancar sessió --%>
                    <a href="${pageContext.request.contextPath}/Web/login/profile" class="nav-btn">
                        👤 Benvingut ${sessionScope.user.user}!
                    </a>
                    <a href="${pageContext.request.contextPath}/Web/login/logout" class="nav-btn logout">
                        🚪 Sortir
                    </a>
                </c:when>
                <c:otherwise>
                    <%-- Si no hi ha usuari, mostrem només botó per iniciar sessió i redirigir a la vista login --%>
                    <a href="${pageContext.request.contextPath}/Web/login" class="nav-btn">
                    🔑 Iniciar Sessió
                </a>
                </c:otherwise>
            </c:choose>
        </div>
    </nav>

    <section class="filters">
        <%-- Obtenim la selecció de capacitats i proveïdors que vulgui l'usuari --%>
        <form action="${pageContext.request.contextPath}/Web/Models" method="GET" style="display:flex; gap:15px;">
            <select name="capability" multiple style="height: 120px;">
                <c:set var="selCaps" value="${paramValues.capability}" />

                <option value="chat-completion" ${fn:contains(fn:join(selCaps, ','), 'chat-completion') ? 'selected' : ''}>Chat Completion</option>
                <option value="code-generation" ${fn:contains(fn:join(selCaps, ','), 'code-generation') ? 'selected' : ''}>Code Generation</option>
                <option value="image-to-text" ${fn:contains(fn:join(selCaps, ','), 'image-to-text') ? 'selected' : ''}>Image to Text</option>
                <option value="text-to-image" ${fn:contains(fn:join(selCaps, ','), 'text-to-image') ? 'selected' : ''}>Text to Image</option>
                <option value="text-to-speech" ${fn:contains(fn:join(selCaps, ','), 'text-to-speech') ? 'selected' : ''}>Text to Speech</option>
                <option value="reasoning" ${fn:contains(fn:join(selCaps, ','), 'reasoning') ? 'selected' : ''}>Reasoning</option>
                <option value="audio-generation" ${fn:contains(fn:join(selCaps, ','), 'audio-generation') ? 'selected' : ''}>Audio Generation</option>
                <option value="multimodal" ${fn:contains(fn:join(selCaps, ','), 'multimodal') ? 'selected' : ''}>Multimodal</option>
                <option value="multilingual" ${fn:contains(fn:join(selCaps, ','), 'multilingual') ? 'selected' : ''}>Multilingual</option>
                <option value="coding" ${fn:contains(fn:join(selCaps, ','), 'coding') ? 'selected' : ''}>Coding</option>
            </select>
            
            <select name="provider" style="height: 120px;">
                <option value="">Tots els proveïdors</option>
                <option value="OpenAI" ${param.provider == 'OpenAI' ? 'selected' : ''}>OpenAI</option>
                <option value="Google" ${param.provider == 'Google' ? 'selected' : ''}>Google</option>
                <option value="Meta" ${param.provider == 'Meta' ? 'selected' : ''}>Meta</option>
                <option value="Anthropic" ${param.provider == 'Anthropic' ? 'selected' : ''}>Anthropic</option>
                <option value="Mistral" ${param.provider == 'Mistral' ? 'selected' : ''}>Mistral</option>
                <option value="NovaAI" ${param.provider == 'NovaAI' ? 'selected' : ''}>NovaAI</option>
                <option value="OpenDev" ${param.provider == 'OpenDev' ? 'selected' : ''}>OpenDev</option>
                <option value="DeepWorks" ${param.provider == 'DeepWorks' ? 'selected' : ''}>DeepWorks</option>
                <option value="Cohere" ${param.provider == 'Cohere' ? 'selected' : ''}>Cohere</option>
                <option value="ElevenLabs" ${param.provider == 'ElevenLabs' ? 'selected' : ''}>ElevenLabs</option>
                <option value="AI21" ${param.provider == 'AI21' ? 'selected' : ''}>AI21</option>
                <option value="Stability" ${param.provider == 'Stability' ? 'selected' : ''}>Stability</option>
                <option value="AlephAlpha" ${param.provider == 'AlephAlpha' ? 'selected' : ''}>AlephAlpha</option>
                <option value="OpenSourceLab" ${param.provider == 'OpenSourceLab' ? 'selected' : ''}>OpenSourceLab</option>
                <option value="HarmoniaAI" ${param.provider == 'HarmoniaAI' ? 'selected' : ''}>HarmoniaAI</option>
                <option value="Baidu" ${param.provider == 'Baidu' ? 'selected' : ''}>Baidu</option>
                <option value="LexAI" ${param.provider == 'LexAI' ? 'selected' : ''}>LexAI</option>
                <option value="HuggingFace" ${param.provider == 'HuggingFace' ? 'selected' : ''}>HuggingFace</option>
                <option value="ResearchCorp" ${param.provider == 'ResearchCorp' ? 'selected' : ''}>ResearchCorp</option>
                <option value="SmallAI" ${param.provider == 'SmallAI' ? 'selected' : ''}>SmallAI</option>
            </select>
            
            <%-- Botó per confirmar la selecció de l'usuari --%>
            <button type="submit" class="nav-btn" style="height: 40px; border:none; cursor:pointer;">
                Filtrar
            </button>
            
        </form>
    </section>

    <main>
        <div class="models-grid">
            <c:forEach var="model" items="${models}">
                <%-- Accedim al model específic pel seu ID --%>
                <div class="model-card" onclick="location.href='${pageContext.request.contextPath}/Web/ModelDetall/${model.id}'">
                    
                    <div class="card-header">
                        <img src="${pageContext.request.contextPath}/resources/img/AImodel.png" 
                            class="provider-logo" 
                            alt="AI Model Icon">
                        
                        <h3 class="model-title">${model.name}</h3>
                        
                        <%-- Si el model és privat, mostrem un candado visual --%>
                        <c:if test="${model.isPrivate}">
                            <span class="private-icon">🔒</span>
                        </c:if>
                    </div>
                    
                    <p class="description">
                        ${fn:substring(model.description, 0, 100)}${fn:length(model.description) > 100 ? '...' : ''}
                    </p>
                    
                    <c:set var="caps" value="${fn:split(model.capabilities, ',')}" />
                    <span class="badge">${caps[0]}</span>
                    
                </div>
            </c:forEach>
            
            <%-- Si no s'han trobat models, mostrem missatge a la pantalla --%>
            <c:if test="${empty models}">
                <p style="text-align:center; width:100%;">No s'han trobat models.</p>
            </c:if>
        </div>
    </main>

</body>
</html>