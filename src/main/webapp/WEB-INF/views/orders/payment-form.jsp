<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Pagar orden"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading"><div><h1>Pagar <c:out value="${order.orderNumber}"/></h1><p>Registre el cobro completo y genere el comprobante electrónico.</p></div></div>
<div class="two-column">
    <section class="panel padded">
        <h2>Resumen de la orden</h2>
        <dl class="detail-list"><dt>Cliente</dt><dd><c:out value="${order.clientName}"/></dd><dt>Motocicleta</dt><dd><c:out value="${order.motorcycleDescription}"/></dd><dt>Estado</dt><dd><span class="status status-${order.status}"><c:out value="${order.status.label}"/></span></dd></dl>
    </section>
    <section class="panel padded totals payment-quote">
        <div><span>Subtotal</span><strong><fmt:formatNumber value="${quote.subtotal}" type="currency" currencySymbol="₡"/></strong></div>
        <div><span>IVA <c:out value="${taxPercentage}"/>%</span><strong><fmt:formatNumber value="${quote.tax}" type="currency" currencySymbol="₡"/></strong></div>
        <div class="grand-total"><span>Total a cobrar</span><strong><fmt:formatNumber value="${quote.total}" type="currency" currencySymbol="₡"/></strong></div>
    </section>
</div>
<div class="form-panel">
<form:form method="post" modelAttribute="paymentForm" cssClass="form-grid">
    <form:errors path="*" cssClass="alert alert-error form-full" element="div"/>
    <label>Método de pago *<form:select path="paymentMethod"><c:forEach items="${allPaymentMethods}" var="method"><form:option value="${method}" label="${method.label}"/></c:forEach></form:select></label>
    <label>Tipo de comprobante *<form:select path="documentType"><c:forEach items="${allDocumentTypes}" var="type"><form:option value="${type}" label="${type.label}"/></c:forEach></form:select></label>
    <label>Nombre del receptor<form:input path="receiverName" maxlength="120"/></label>
    <label>Identificación<form:input path="receiverIdentification" maxlength="30"/></label>
    <label class="form-full">Correo electrónico<form:input path="receiverEmail" type="email" maxlength="120"/></label>
    <label class="form-full">Notas del pago<form:textarea path="notes" rows="3" maxlength="500"/></label>
    
    <div class="form-actions form-full"><a class="btn btn-ghost" href="<c:url value='/orders/${order.id}'/>">Cancelar</a><button class="btn btn-primary" type="submit">Registrar pago</button></div>
</form:form>
</div>
<%@ include file="../fragments/footer.jspf" %>
