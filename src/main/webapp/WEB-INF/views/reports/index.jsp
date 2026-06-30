<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Reportes"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading"><div><h1>Reporte de órdenes</h1><p>Filtre por fecha, estado o cliente y exporte el resultado.</p></div></div>
<form class="report-filters" method="get" action="<c:url value='/reports'/>">
<label>Desde<input type="date" name="fromDate" value="<c:out value='${filter.fromDate}'/>"/></label>
<label>Hasta<input type="date" name="toDate" value="<c:out value='${filter.toDate}'/>"/></label>
<label>Estado<select name="status"><option value="">Todos</option><c:forEach items="${allStatuses}" var="status"><option value="${status}" ${filter.status == status ? 'selected' : ''}><c:out value="${status.label}"/></option></c:forEach></select></label>
<label>Cliente<select name="clientId"><option value="">Todos</option><c:forEach items="${clients}" var="client"><option value="${client.id}" ${filter.clientId == client.id ? 'selected' : ''}><c:out value="${client.fullName}"/></option></c:forEach></select></label>
<div class="filter-actions"><button class="btn btn-secondary" type="submit">Aplicar filtros</button><a class="btn btn-ghost" href="<c:url value='/reports'/>">Limpiar</a></div>
</form>
<div class="report-summary"><div><span>Órdenes encontradas</span><strong><c:out value="${fn:length(orders)}"/></strong></div><div><span>Monto total</span><strong><fmt:formatNumber value="${totalAmount}" type="currency" currencySymbol="₡"/></strong></div>
<c:url var="csvUrl" value="/reports/csv"><c:param name="fromDate" value="${filter.fromDate}"/><c:param name="toDate" value="${filter.toDate}"/><c:param name="status" value="${filter.status}"/><c:param name="clientId" value="${filter.clientId}"/></c:url><a class="btn btn-primary" href="${csvUrl}">Exportar CSV</a></div>
<div class="panel"><div class="table-wrap"><table><thead><tr><th>Código</th><th>Fecha</th><th>Cliente</th><th>Motocicleta</th><th>Estado</th><th>Total</th></tr></thead><tbody>
<c:forEach items="${orders}" var="order"><tr><td class="code"><a href="<c:url value='/orders/${order.id}'/>"><c:out value="${order.orderNumber}"/></a></td><td><c:out value="${order.entryDate}"/></td><td><c:out value="${order.clientName}"/></td><td><c:out value="${order.motorcycleDescription}"/></td><td><span class="status status-${order.status}"><c:out value="${order.status.label}"/></span></td><td><fmt:formatNumber value="${order.totalCost}" type="currency" currencySymbol="₡"/></td></tr></c:forEach>
<c:if test="${empty orders}"><tr><td colspan="6" class="empty-state">No hay datos para los filtros seleccionados.</td></tr></c:if></tbody></table></div></div>
<%@ include file="../fragments/footer.jspf" %>
