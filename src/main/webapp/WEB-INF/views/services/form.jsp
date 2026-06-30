<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<c:set var="editing" value="${not empty serviceItem.id}"/><c:set var="pageTitle" value="${editing ? 'Editar servicio' : 'Nuevo servicio'}"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading"><div><h1><c:out value="${pageTitle}"/></h1><p>Configure el catálogo y el precio base.</p></div></div>
<div class="form-panel"><form:form method="post" modelAttribute="serviceItem" cssClass="form-grid">
<form:errors path="*" cssClass="alert alert-error form-full" element="div"/>
<label class="form-full">Nombre *<form:input path="name" maxlength="100"/></label>
<label class="form-full">Descripción<form:textarea path="description" rows="4" maxlength="250"/></label>
<label>Precio base (₡) *<form:input path="basePrice" type="number" min="0" step="0.01"/></label>
<label class="check-field"><form:checkbox path="active"/> Servicio activo</label>
<div class="form-actions form-full"><a class="btn btn-ghost" href="<c:url value='/services'/>">Cancelar</a><button class="btn btn-primary" type="submit">Guardar servicio</button></div>
</form:form></div>
<%@ include file="../fragments/footer.jspf" %>
