<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Error"/>
<%@ include file="../fragments/header.jspf" %>
<div class="error-card"><div class="error-code">!</div><h1><c:out value="${errorTitle}"/></h1><p><c:out value="${errorMessage}"/></p><a class="btn btn-primary" href="<c:url value='/dashboard'/>">Volver al inicio</a></div>
<%@ include file="../fragments/footer.jspf" %>
