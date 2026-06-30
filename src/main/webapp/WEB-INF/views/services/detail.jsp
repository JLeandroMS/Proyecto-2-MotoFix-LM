<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Detalle del servicio"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading"><div><h1><c:out value="${serviceItem.name}"/></h1><p>Detalle del servicio del taller.</p></div><c:if test="${currentUser.admin}"><a class="btn btn-primary" href="<c:url value='/services/${serviceItem.id}/edit'/>">Editar</a></c:if></div>
<div class="detail-grid"><div class="detail-card"><span>Precio base</span><strong><fmt:formatNumber value="${serviceItem.basePrice}" type="currency" currencySymbol="₡"/></strong></div><div class="detail-card"><span>Estado</span><strong><c:out value="${serviceItem.active ? 'Activo' : 'Inactivo'}"/></strong></div><div class="detail-card detail-wide"><span>Descripción</span><strong><c:out value="${empty serviceItem.description ? 'Sin descripción' : serviceItem.description}"/></strong></div></div>
<div class="form-actions"><a class="btn btn-ghost" href="<c:url value='/services'/>">Volver</a></div>
<%@ include file="../fragments/footer.jspf" %>
