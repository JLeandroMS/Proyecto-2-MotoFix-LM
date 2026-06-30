<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<c:set var="editing" value="${not empty userForm.id}"/><c:set var="pageTitle" value="${editing ? 'Editar usuario' : 'Nuevo usuario'}"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading"><div><h1><c:out value="${pageTitle}"/></h1><p><c:out value="${editing ? 'Deje la contraseña vacía para conservar la actual.' : 'La contraseña debe tener al menos 8 caracteres.'}"/></p></div></div>
<div class="form-panel"><form:form method="post" modelAttribute="userForm" cssClass="form-grid"><form:errors path="*" cssClass="alert alert-error form-full" element="div"/>
<label class="form-full">Nombre completo *<form:input path="fullName" maxlength="120"/></label><label>Correo electrónico *<form:input path="email" type="email" maxlength="120"/></label><label>Rol *<form:select path="roleName"><form:option value="ADMIN" label="Administrador"/><form:option value="MECHANIC" label="Mecánico"/><form:option value="VENDOR" label="Vendedor"/></form:select></label><label>Contraseña <c:if test="${not editing}">*</c:if><form:password path="password" autocomplete="new-password"/></label><label>Confirmar contraseña <c:if test="${not editing}">*</c:if><form:password path="confirmPassword" autocomplete="new-password"/></label><label class="check-field form-full"><form:checkbox path="active"/> Usuario activo</label>
<div class="form-actions form-full"><a class="btn btn-ghost" href="<c:url value='/users'/>">Cancelar</a><button class="btn btn-primary" type="submit">Guardar usuario</button></div></form:form></div>
<%@ include file="../fragments/footer.jspf" %>
