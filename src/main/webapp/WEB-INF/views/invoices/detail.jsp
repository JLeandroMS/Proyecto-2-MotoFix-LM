<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Comprobante electrónico"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading">
    <div><h1><c:out value="${document.documentNumber}"/></h1><p><c:out value="${document.documentType.label}"/> generado para la operación.</p></div>
    <div class="heading-actions"><a class="btn btn-secondary" href="<c:url value='/invoices/${document.id}/xml'/>">Descargar XML</a><button class="btn btn-primary" type="button" onclick="window.print()">Imprimir</button></div>
</div>

<section class="invoice-sheet">
    <div class="invoice-head">
        <div><h2>MotoFix LM</h2><p>Golfito, Puntarenas, Costa Rica<br>Identificación: 3-101-123456<br>facturacion@motofix.local</p></div>
        <div class="invoice-title"><strong><c:out value="${document.documentType.label}"/></strong><span><c:out value="${document.documentNumber}"/></span></div>
    </div>
    <div class="invoice-grid">
        <div><span>Fecha de emisión</span><strong><c:out value="${document.issueDate}"/></strong></div>
        <div><span>Consecutivo</span><strong class="mono"><c:out value="${document.consecutiveNumber}"/></strong></div>
        <div class="invoice-wide"><span>Clave numérica</span><strong class="mono wrap"><c:out value="${document.clave}"/></strong></div>
        <div><span>Receptor</span><strong><c:out value="${empty document.receiverName ? 'Consumidor final' : document.receiverName}"/></strong></div>
        <div><span>Identificación</span><strong><c:out value="${empty document.receiverIdentification ? 'No indicada' : document.receiverIdentification}"/></strong></div>
        <div><span>Correo</span><strong><c:out value="${empty document.receiverEmail ? 'No indicado' : document.receiverEmail}"/></strong></div>
        <div><span>Método de pago</span><strong><c:out value="${document.paymentMethod.label}"/></strong></div>
    </div>
    <div class="table-wrap invoice-lines">
        <table>
            <thead><tr><th>#</th><th>Código</th><th>Detalle</th><th>Cantidad</th><th>Precio</th><th>Subtotal</th><th>IVA</th><th>Total</th></tr></thead>
            <tbody>
            <c:forEach items="${lines}" var="line">
                <tr>
                    <td><c:out value="${line.lineNumber}"/></td>
                    <td class="code"><c:out value="${line.itemCode}"/></td>
                    <td><c:out value="${line.description}"/></td>
                    <td><c:out value="${line.quantity}"/></td>
                    <td><fmt:formatNumber value="${line.unitPrice}" type="currency" currencySymbol="₡"/></td>
                    <td><fmt:formatNumber value="${line.subtotal}" type="currency" currencySymbol="₡"/></td>
                    <td><fmt:formatNumber value="${line.taxAmount}" type="currency" currencySymbol="₡"/></td>
                    <td><strong><fmt:formatNumber value="${line.totalLine}" type="currency" currencySymbol="₡"/></strong></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
    <section class="totals invoice-totals">
        <div><span>Subtotal</span><strong><fmt:formatNumber value="${document.subtotal}" type="currency" currencySymbol="₡"/></strong></div>
        <div><span>IVA</span><strong><fmt:formatNumber value="${document.taxAmount}" type="currency" currencySymbol="₡"/></strong></div>
        <div class="grand-total"><span>Total</span><strong><fmt:formatNumber value="${document.totalAmount}" type="currency" currencySymbol="₡"/></strong></div>
    </section>
    <p class="invoice-note"><c:out value="${document.responseMessage}"/></p>
</section>
<div class="form-actions"><a class="btn btn-ghost" href="<c:url value='/dashboard'/>">Ir al inicio</a></div>
<%@ include file="../fragments/footer.jspf" %>
