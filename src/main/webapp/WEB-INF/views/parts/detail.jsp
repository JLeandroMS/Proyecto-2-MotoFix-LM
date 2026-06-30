<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Detalle del repuesto"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading"><div><h1><c:out value="${part.name}"/></h1><p><c:out value="${part.code}"/></p></div><c:if test="${currentUser.admin}"><a class="btn btn-primary" href="<c:url value='/parts/${part.id}/edit'/>">Editar</a></c:if></div>
<div class="detail-grid"><div class="detail-card"><span>Inventario actual</span><strong><c:out value="${part.stock}"/></strong></div><div class="detail-card"><span>Inventario mínimo</span><strong><c:out value="${part.minimumStock}"/></strong></div><div class="detail-card"><span>Precio unitario</span><strong><fmt:formatNumber value="${part.unitPrice}" type="currency" currencySymbol="₡"/></strong></div><div class="detail-card"><span>Estado</span><strong><c:out value="${part.active ? 'Activo' : 'Inactivo'}"/></strong></div><div class="detail-card detail-wide"><span>Descripción</span><strong><c:out value="${empty part.description ? 'Sin descripción' : part.description}"/></strong></div></div>
<c:if test="${part.lowStock}"><div class="alert alert-warning">Este repuesto está en el nivel mínimo o por debajo.</div></c:if><div class="form-actions"><a class="btn btn-ghost" href="<c:url value='/parts'/>">Volver</a></div>
<%@ include file="../fragments/footer.jspf" %>
