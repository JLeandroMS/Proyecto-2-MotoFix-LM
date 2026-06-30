<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Detalle de venta rápida"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading">
    <div><h1><c:out value="${sale.saleNumber}"/></h1><p>Venta de repuestos realizada por <c:out value="${sale.sellerName}"/>.</p></div>
    <c:if test="${not empty document}"><a class="btn btn-primary" href="<c:url value='/invoices/${document.id}'/>">Ver comprobante</a></c:if>
</div>
<div class="order-summary">
    <div><span>Fecha</span><strong><c:out value="${sale.createdAt}"/></strong></div>
    <div><span>Método</span><strong><c:out value="${sale.paymentMethod.label}"/></strong></div>
    <div><span>Comprador</span><strong><c:out value="${empty sale.buyerName ? 'Consumidor final' : sale.buyerName}"/></strong></div>
    <div><span>Total</span><strong><fmt:formatNumber value="${sale.totalAmount}" type="currency" currencySymbol="₡"/></strong></div>
</div>
<section class="panel padded">
    <h2>Repuestos vendidos</h2>
    <div class="line-items">
        <c:forEach items="${items}" var="item"><div><span><c:out value="${item.partName}"/> × <c:out value="${item.quantity}"/></span><strong><fmt:formatNumber value="${item.subtotal}" type="currency" currencySymbol="₡"/></strong></div></c:forEach>
    </div>
</section>
<section class="panel padded totals">
    <div><span>Subtotal</span><strong><fmt:formatNumber value="${sale.subtotal}" type="currency" currencySymbol="₡"/></strong></div>
    <div><span>IVA</span><strong><fmt:formatNumber value="${sale.taxAmount}" type="currency" currencySymbol="₡"/></strong></div>
    <div class="grand-total"><span>Total pagado</span><strong><fmt:formatNumber value="${sale.totalAmount}" type="currency" currencySymbol="₡"/></strong></div>
</section>
<div class="form-actions"><a class="btn btn-ghost" href="<c:url value='/sales'/>">Volver</a></div>
<%@ include file="../fragments/footer.jspf" %>
