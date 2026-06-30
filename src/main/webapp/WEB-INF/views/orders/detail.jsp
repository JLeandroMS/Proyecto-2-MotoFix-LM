<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Detalle de orden"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading">
    <div><h1><c:out value="${order.orderNumber}"/></h1><p>Orden de trabajo de <c:out value="${order.clientName}"/>.</p></div>
    <div class="heading-actions">
        <c:if test="${currentUser.admin and not order.paid}"><a class="btn btn-secondary" href="<c:url value='/orders/${order.id}/edit'/>">Editar orden</a></c:if>
        <c:if test="${currentUser.salesAllowed and not order.paid and order.finalized}"><a class="btn btn-primary" href="<c:url value='/orders/${order.id}/pay'/>">Pagar orden</a></c:if>
        <c:if test="${not empty document}"><a class="btn btn-primary" href="<c:url value='/invoices/${document.id}'/>">Ver comprobante</a></c:if>
    </div>
</div>
<div class="order-summary">
    <div><span>Estado</span><strong class="status status-${order.status}"><c:out value="${order.status.label}"/></strong></div>
    <div><span>Pago</span><strong class="status ${order.paid ? 'status-active' : 'status-PENDIENTE'}"><c:out value="${order.paid ? 'Pagada' : 'Pendiente'}"/></strong></div>
    <div><span>Ingreso</span><strong><c:out value="${order.entryDate}"/></strong></div>
    <div><span>Entrega estimada</span><strong><c:out value="${empty order.estimatedDelivery ? 'Sin fecha' : order.estimatedDelivery}"/></strong></div>
    <div><span>Mecánico</span><strong><c:out value="${empty order.mechanicName ? 'Sin asignar' : order.mechanicName}"/></strong></div>
</div>
<div class="two-column">
    <section class="panel padded"><h2>Cliente y motocicleta</h2><dl class="detail-list"><dt>Cliente</dt><dd><c:out value="${order.clientName}"/></dd><dt>Motocicleta</dt><dd><c:out value="${order.motorcycleDescription}"/></dd><dt>Trabajo solicitado</dt><dd><c:out value="${order.problemDescription}"/></dd><dt>Observaciones</dt><dd><c:out value="${empty order.observations ? 'Sin observaciones' : order.observations}"/></dd></dl></section>
    <section class="panel padded">
        <h2>Actualizar estado</h2>
        <c:choose>
            <c:when test="${order.paid}"><div class="alert alert-success">La orden está pagada y debe conservar el estado finalizada.</div></c:when>
            <c:otherwise><form method="post" action="<c:url value='/orders/${order.id}/status'/>" class="status-form"><select name="status"><c:forEach items="${allStatuses}" var="status"><option value="${status}" ${order.status == status ? 'selected' : ''}><c:out value="${status.label}"/></option></c:forEach></select><button class="btn btn-secondary" type="submit">Guardar estado</button></form><p class="section-help">El mecánico y el vendedor pueden actualizar el avance sin editar los costos.</p></c:otherwise>
        </c:choose>
    </section>
</div>
<div class="two-column">
    <section class="panel padded"><h2>Servicios aplicados</h2><div class="line-items"><c:forEach items="${serviceItems}" var="item"><div><span><c:out value="${item.serviceName}"/></span><strong><fmt:formatNumber value="${item.subtotal}" type="currency" currencySymbol="₡"/></strong></div></c:forEach><c:if test="${empty serviceItems}"><p class="empty-state">Sin servicios seleccionados.</p></c:if></div></section>
    <section class="panel padded"><h2>Repuestos utilizados</h2><div class="line-items"><c:forEach items="${partItems}" var="item"><div><span><c:out value="${item.partName}"/> × <c:out value="${item.quantity}"/></span><strong><fmt:formatNumber value="${item.subtotal}" type="currency" currencySymbol="₡"/></strong></div></c:forEach><c:if test="${empty partItems}"><p class="empty-state">Sin repuestos seleccionados.</p></c:if></div></section>
</div>
<section class="panel padded totals">
    <div><span>Servicios</span><strong><fmt:formatNumber value="${order.servicesCost}" type="currency" currencySymbol="₡"/></strong></div>
    <div><span>Repuestos</span><strong><fmt:formatNumber value="${order.partsCost}" type="currency" currencySymbol="₡"/></strong></div>
    <div><span>Mano de obra</span><strong><fmt:formatNumber value="${order.laborCost}" type="currency" currencySymbol="₡"/></strong></div>
    <div><span>Subtotal</span><strong><fmt:formatNumber value="${quote.subtotal}" type="currency" currencySymbol="₡"/></strong></div>
    <div><span>IVA <c:out value="${taxPercentage}"/>%</span><strong><fmt:formatNumber value="${quote.tax}" type="currency" currencySymbol="₡"/></strong></div>
    <div class="grand-total"><span>Total a pagar</span><strong><fmt:formatNumber value="${quote.total}" type="currency" currencySymbol="₡"/></strong></div>
</section>
<c:if test="${not empty payment}">
<section class="panel padded payment-panel">
    <div class="panel-header-inline"><h2>Pago registrado</h2><span class="status status-active">Pagada</span></div>
    <dl class="detail-list"><dt>Número</dt><dd><c:out value="${payment.paymentNumber}"/></dd><dt>Método</dt><dd><c:out value="${payment.paymentMethod.label}"/></dd><dt>Recibido por</dt><dd><c:out value="${payment.receivedByName}"/></dd><dt>Fecha</dt><dd><c:out value="${payment.paidAt}"/></dd><dt>Total pagado</dt><dd><strong><fmt:formatNumber value="${payment.totalAmount}" type="currency" currencySymbol="₡"/></strong></dd></dl>
</section>
</c:if>
<c:if test="${currentUser.salesAllowed and not order.paid and not order.finalized}"><div class="alert alert-warning">Para habilitar el pago, primero cambie el estado de la orden a “Finalizada”.</div></c:if>
<div class="form-actions"><a class="btn btn-ghost" href="<c:url value='/orders'/>">Volver</a></div>
<%@ include file="../fragments/footer.jspf" %>
