<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Ventas rápidas"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading">
    <div><h1>Ventas rápidas</h1><p>Venta directa de piezas y repuestos sin registrar cliente, motocicleta u orden de trabajo.</p></div>
    <a class="btn btn-primary" href="<c:url value='/sales/new'/>">+ Nueva venta rápida</a>
</div>
<div class="panel">
    <div class="table-wrap">
        <table>
            <thead><tr><th>Número</th><th>Fecha</th><th>Vendedor</th><th>Comprador</th><th>Método</th><th>Total</th><th>Acciones</th></tr></thead>
            <tbody>
            <c:forEach items="${sales}" var="sale">
                <tr>
                    <td class="code"><c:out value="${sale.saleNumber}"/></td>
                    <td><c:out value="${sale.createdAt}"/></td>
                    <td><c:out value="${sale.sellerName}"/></td>
                    <td><c:out value="${empty sale.buyerName ? 'Consumidor final' : sale.buyerName}"/></td>
                    <td><c:out value="${sale.paymentMethod.label}"/></td>
                    <td><fmt:formatNumber value="${sale.totalAmount}" type="currency" currencySymbol="₡"/></td>
                    <td class="actions"><a href="<c:url value='/sales/${sale.id}'/>">Ver</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty sales}"><tr><td colspan="7" class="empty-state">Todavía no hay ventas rápidas.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>
<%@ include file="../fragments/footer.jspf" %>
