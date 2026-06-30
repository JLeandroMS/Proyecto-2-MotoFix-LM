<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Detalle del cliente"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading">
    <div><h1><c:out value="${client.fullName}"/></h1><p>Información del cliente.</p></div>
    <c:if test="${currentUser.admin}"><a class="btn btn-primary" href="<c:url value='/clients/${client.id}/edit'/>">Editar</a></c:if>
</div>
<div class="detail-grid">
    <div class="detail-card"><span>Identificación</span><strong><c:out value="${client.identification}"/></strong></div>
    <div class="detail-card"><span>Teléfono</span><strong><c:out value="${client.phone}"/></strong></div>
    <div class="detail-card"><span>Correo</span><strong><c:out value="${empty client.email ? 'No registrado' : client.email}"/></strong></div>
    <div class="detail-card"><span>Estado</span><strong><c:out value="${client.active ? 'Activo' : 'Inactivo'}"/></strong></div>
    <div class="detail-card detail-wide"><span>Dirección</span><strong><c:out value="${empty client.address ? 'No registrada' : client.address}"/></strong></div>
</div>
<div class="form-actions"><a class="btn btn-ghost" href="<c:url value='/clients'/>">Volver</a></div>
<%@ include file="../fragments/footer.jspf" %>
