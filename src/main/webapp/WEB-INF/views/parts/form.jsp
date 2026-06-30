<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<c:set var="editing" value="${not empty part.id}"/><c:set var="pageTitle" value="${editing ? 'Editar repuesto' : 'Nuevo repuesto'}"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading"><div><h1><c:out value="${pageTitle}"/></h1><p>Registre inventario, mínimo y precio unitario.</p></div></div>
<div class="form-panel"><form:form method="post" modelAttribute="part" cssClass="form-grid"><form:errors path="*" cssClass="alert alert-error form-full" element="div"/>
<label>Código *<form:input path="code" maxlength="40"/></label><label>Nombre *<form:input path="name" maxlength="120"/></label><label class="form-full">Descripción<form:textarea path="description" rows="3" maxlength="250"/></label><label>Inventario *<form:input path="stock" type="number" min="0"/></label><label>Inventario mínimo *<form:input path="minimumStock" type="number" min="0"/></label><label>Precio unitario (₡) *<form:input path="unitPrice" type="number" min="0" step="0.01"/></label><label class="check-field"><form:checkbox path="active"/> Repuesto activo</label>
<div class="form-actions form-full"><a class="btn btn-ghost" href="<c:url value='/parts'/>">Cancelar</a><button class="btn btn-primary" type="submit">Guardar repuesto</button></div></form:form></div>
<%@ include file="../fragments/footer.jspf" %>
