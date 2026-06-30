<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<c:set var="editing" value="${not empty motorcycle.id}"/>
<c:set var="pageTitle" value="${editing ? 'Editar motocicleta' : 'Nueva motocicleta'}"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading"><div><h1><c:out value="${pageTitle}"/></h1><p>Registre la motocicleta y su propietario.</p></div></div>
<div class="form-panel"><form:form method="post" modelAttribute="motorcycle" cssClass="form-grid">
<form:errors path="*" cssClass="alert alert-error form-full" element="div"/>
<label class="form-full">Cliente *<form:select path="clientId"><form:option value="" label="Seleccione un cliente"/><form:options items="${clients}" itemValue="id" itemLabel="fullName"/></form:select></label>
<label>Placa *<form:input path="plate" maxlength="20"/></label>
<label>Marca *<form:input path="brand" maxlength="60"/></label>
<label>Modelo *<form:input path="model" maxlength="80"/></label>
<label>Año<form:input path="modelYear" type="number" min="1950" max="2100"/></label>
<label>Color<form:input path="color" maxlength="40"/></label>
<label>VIN / chasis<form:input path="vin" maxlength="60"/></label>
<label class="check-field form-full"><form:checkbox path="active"/> Motocicleta activa</label>
<div class="form-actions form-full"><a class="btn btn-ghost" href="<c:url value='/motorcycles'/>">Cancelar</a><button class="btn btn-primary" type="submit">Guardar motocicleta</button></div>
</form:form></div>
<%@ include file="../fragments/footer.jspf" %>
