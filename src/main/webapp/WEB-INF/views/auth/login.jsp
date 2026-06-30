<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Iniciar sesión | MotoFix LM</title>
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
</head>
<body class="login-body">
<div class="login-card">
    <div class="login-brand"><span>🏍</span><h1>MotoFix LM</h1><p>Gestión del taller de motocicletas</p></div>
    <c:if test="${param.logout != null}"><div class="alert alert-success">Sesión cerrada correctamente.</div></c:if>
    <c:if test="${not empty loginError}"><div class="alert alert-error"><c:out value="${loginError}"/></div></c:if>
    <form:form method="post" action="${pageContext.request.contextPath}/login" modelAttribute="loginForm" cssClass="form-stack">
        <form:errors path="*" cssClass="alert alert-error" element="div"/>
        <label>Correo electrónico
            <form:input path="email" type="email" autocomplete="username" placeholder="admin@motofix.com"/>
        </label>
        <label>Contraseña
            <form:password path="password" autocomplete="current-password" placeholder="Contraseña"/>
        </label>
        <button class="btn btn-primary btn-block" type="submit">Ingresar</button>
    </form:form>
</div>
</body>
</html>
