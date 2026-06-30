<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Nueva venta rápida"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading"><div><h1>Nueva venta rápida</h1><p>Seleccione repuestos, cobre el total y genere el comprobante sin crear un cliente.</p></div></div>
<form:form method="post" modelAttribute="saleForm" cssClass="order-form" data-quick-sale-form="true">
    <form:errors path="*" cssClass="alert alert-error" element="div"/>
    <section class="form-section">
        <h2>Repuestos a vender</h2>
        <p class="section-help">Ingrese una cantidad únicamente en los productos que desea incluir.</p>
        <div class="parts-selection">
            <c:forEach items="${availableParts}" var="part">
                <div class="part-row sale-part-row" data-unit-price="${part.unitPrice}">
                    <div>
                        <strong><c:out value="${part.name}"/></strong>
                        <small><c:out value="${part.code}"/> · Disponible: <c:out value="${part.stock}"/> · <fmt:formatNumber value="${part.unitPrice}" type="currency" currencySymbol="₡"/></small>
                    </div>
                    <form:input path="partQuantities[${part.id}]" type="number" min="0" max="${part.stock}" cssClass="sale-quantity"/>
                </div>
            </c:forEach>
            <c:if test="${empty availableParts}"><p class="empty-state">No hay repuestos activos disponibles.</p></c:if>
        </div>
    </section>

    <section class="form-section">
        <h2>Pago y comprobante</h2>
        <div class="form-grid">
            <label>Método de pago *
                <form:select path="paymentMethod"><c:forEach items="${allPaymentMethods}" var="method"><form:option value="${method}" label="${method.label}"/></c:forEach></form:select>
            </label>
            <label>Tipo de comprobante *
                <form:select path="documentType" data-document-type="true"><c:forEach items="${allDocumentTypes}" var="type"><form:option value="${type}" label="${type.label}"/></c:forEach></form:select>
            </label>
            <label>Nombre del comprador<form:input path="buyerName" maxlength="120" placeholder="Opcional para tiquete"/></label>
            <label>Identificación<form:input path="buyerIdentification" maxlength="30" placeholder="Obligatoria para factura"/></label>
            <label class="form-full">Correo del comprador<form:input path="buyerEmail" type="email" maxlength="120" placeholder="Opcional"/></label>
            <label class="form-full">Notas<form:textarea path="notes" rows="3" maxlength="500"/></label>
        </div>
    </section>

    <section class="panel padded sale-calculator">
        <div><span>Subtotal</span><strong id="saleSubtotal">₡0,00</strong></div>
        <div><span>IVA <c:out value="${taxPercentage}"/>%</span><strong id="saleTax">₡0,00</strong></div>
        <div class="grand-total"><span>Total a cobrar</span><strong id="saleTotal">₡0,00</strong></div>
    </section>
    
    <div class="form-actions"><a class="btn btn-ghost" href="<c:url value='/sales'/>">Cancelar</a><button class="btn btn-primary" type="submit">Cobrar y generar comprobante</button></div>
</form:form>
<script>window.motofixTaxRate = Number("${taxRate}");</script>
<%@ include file="../fragments/footer.jspf" %>
