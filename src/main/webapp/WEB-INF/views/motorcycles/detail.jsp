<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Detalle de motocicleta"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading"><div><h1><c:out value="${motorcycle.brand} ${motorcycle.model}"/></h1><p><c:out value="${motorcycle.plate}"/></p></div><c:if test="${currentUser.admin}"><a class="btn btn-primary" href="<c:url value='/motorcycles/${motorcycle.id}/edit'/>">Editar</a></c:if></div>
<div class="detail-grid">
<div class="detail-card"><span>Propietario</span><strong><c:out value="${motorcycle.clientName}"/></strong></div>
<div class="detail-card"><span>Placa</span><strong><c:out value="${motorcycle.plate}"/></strong></div>
<div class="detail-card"><span>Año</span><strong><c:out value="${empty motorcycle.modelYear ? 'No registrado' : motorcycle.modelYear}"/></strong></div>
<div class="detail-card"><span>Color</span><strong><c:out value="${empty motorcycle.color ? 'No registrado' : motorcycle.color}"/></strong></div>
<div class="detail-card"><span>VIN / chasis</span><strong><c:out value="${empty motorcycle.vin ? 'No registrado' : motorcycle.vin}"/></strong></div>
<div class="detail-card"><span>Estado</span><strong><c:out value="${motorcycle.active ? 'Activa' : 'Inactiva'}"/></strong></div>
</div>
<div class="form-actions"><a class="btn btn-ghost" href="<c:url value='/motorcycles'/>">Volver</a></div>
<%@ include file="../fragments/footer.jspf" %>
