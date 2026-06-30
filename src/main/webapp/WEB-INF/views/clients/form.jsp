<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<c:set var="editing" value="${not empty client.id}"/>
<c:set var="pageTitle" value="${editing ? 'Editar cliente' : 'Nuevo cliente'}"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading"><div><h1><c:out value="${pageTitle}"/></h1><p>Complete la información de contacto.</p></div></div>
<div class="form-panel">
<form:form method="post" modelAttribute="client" cssClass="form-grid">
    <form:errors path="*" cssClass="alert alert-error form-full" element="div"/>
    <label>Identificación *<form:input path="identification" maxlength="30"/></label>
    <label>Nombre completo *<form:input path="fullName" maxlength="120"/></label>
    <label>Teléfono *<form:input path="phone" maxlength="30"/></label>
    <label>Correo electrónico<form:input path="email" type="email" maxlength="120"/></label>
    <label class="form-full">Dirección<form:textarea path="address" rows="3" maxlength="250"/></label>
    <label class="check-field"><form:checkbox path="active"/> Cliente activo</label>
    <div class="form-actions form-full"><a class="btn btn-ghost" href="<c:url value='/clients'/>">Cancelar</a><button class="btn btn-primary" type="submit">Guardar cliente</button></div>
</form:form>
</div>
<%@ include file="../fragments/footer.jspf" %>
