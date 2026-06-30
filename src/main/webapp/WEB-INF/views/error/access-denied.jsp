<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Acceso denegado"/>
<%@ include file="../fragments/header.jspf" %>
<div class="error-card"><div class="error-code">403</div><h1>Acceso denegado</h1><p>Su rol no tiene permiso para abrir esta sección o ejecutar esta acción.</p><a class="btn btn-primary" href="<c:url value='/dashboard'/>">Volver al inicio</a></div>
<%@ include file="../fragments/footer.jspf" %>
