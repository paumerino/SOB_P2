<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="ca">
    <head>
        <meta charset="UTF-8">
        <title>Accés Denegat</title>
        <%-- ${pageContext...} busca la ruta arrel del projecte automàticament. Carrega el CSS general de la web --%>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/estil.css">
        <style>
            .error-container {      /* centra el contingut a la pantalla i afegeix marges */
                text-align: center;
                padding: 50px;
                margin-top: 50px;
                max-width: 600px;
                margin-left: auto;
                margin-right: auto;
            }
            .warning-icon {     /* defineix tamany i color del icono d'advertència */
                font-size: 80px;
                /* Fem servir la variable de color del CSS principal per fer-lo coincidir amb el danger-color */
                color: var(--danger-color, #d9534f);
                margin-bottom: 20px;
            }
            /* Botó específic per aquesta pàgina */
            .btn-alert {
                background-color: #007bff;  /* Blau estàndard */
                color: white;
                padding: 10px 20px;
                text-decoration: none;
                border-radius: 5px;     /* Cantons arrodonits */
                font-weight: bold;
                display: inline-block;  /* Important per a que no ocupi 100% ample */
            }
            .btn-alert:hover {
                background-color: #0056b3;
            }
        </style>
    </head>
    <body>
        <nav class="navbar">
            <div class="logo">
                <%-- Enllaç que porta a la pàgina principal de models --%>
                <a href="${pageContext.request.contextPath}/Web/Models" style="color:white; text-decoration:none;">CATÀLEG MODELS IA SOB</a>
            </div>
        </nav>

        <main class="error-container">
            <div class="warning-icon">⚠️</div>
        
            <h1 style="color: #333;">Accés Denegat</h1>
        
            <p style="font-size: 1.2em; color: #666; margin-bottom: 30px;">
                Aquest model és privat. <br>
                Per visualitzar els detalls tècnics d'aquest model, necessites credencials d'accés.
            </p>
        
            <%-- Porta a l'usuari a la pàgina de login --%>
            <%-- Passem un paràmetre extra a la URL anomenat redirect --%>
            <%-- A ${targetId} s'injecta l'ID del model que l'usuari estava intentant veure --%>
            <%-- Quan l'usuari acabi d'iniciar sessió, el sistema de login llegirà el paràmetre i el redigirà automàticament al model específic --%>
            <a href="${pageContext.request.contextPath}/Web/login?redirect=ModelDetall/${targetId}" class="btn-alert">
                INICIAR SESSIÓ
            </a>
            <br><br>
            <%-- Oferim la opció de tornar al catàleg si no volem iniciar sessió directament --%>
            <a href="${pageContext.request.contextPath}/Web/Models" style="color: #666;">
                ← TORNAR AL CATÀLEG
            </a>
        </main>
    </body>
</html>