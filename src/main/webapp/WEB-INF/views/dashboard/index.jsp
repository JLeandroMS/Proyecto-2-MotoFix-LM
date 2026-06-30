<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Inicio"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading">
    <div><h1>Panel principal</h1><p>Resumen operativo del taller.</p></div>
    <c:if test="${currentUser.admin}"><a class="btn btn-primary" href="<c:url value='/orders/new'/>">+ Nueva orden</a></c:if>
</div>
<div class="stats-grid">
    <article class="stat-card"><span>Pendientes</span><strong><c:out value="${stats.pendingOrders}"/></strong><small>Órdenes por iniciar</small></article>
    <article class="stat-card accent-cyan"><span>En proceso</span><strong><c:out value="${stats.inProgressOrders}"/></strong><small>Trabajos activos</small></article>
    <article class="stat-card"><span>Finalizadas</span><strong><c:out value="${stats.completedOrders}"/></strong><small>Órdenes completadas</small></article>
    <article class="stat-card"><span>Repuestos</span><strong><c:out value="${stats.registeredParts}"/></strong><small><c:out value="${stats.lowStockParts}"/> con inventario bajo</small></article>
</div>
<div class="panel">
    <div class="panel-header"><h2>Órdenes de trabajo recientes</h2><a href="<c:url value='/orders'/>">Ver todas</a></div>
    <div class="table-wrap">
        <table>
            <thead><tr><th>Código</th><th>Cliente</th><th>Motocicleta</th><th>Estado</th><th>Fecha</th><th>Total</th><th></th></tr></thead>
            <tbody>
            <c:forEach items="${recentOrders}" var="order">
                <tr>
                    <td class="code"><c:out value="${order.orderNumber}"/></td>
                    <td><c:out value="${order.clientName}"/></td>
                    <td><c:out value="${order.motorcycleDescription}"/></td>
                    <td><span class="status status-${order.status}"><c:out value="${order.status.label}"/></span></td>
                    <td><c:out value="${order.entryDate}"/></td>
                    <td><fmt:formatNumber value="${order.totalCost}" type="currency" currencySymbol="₡"/></td>
                    <td><a class="link-action" href="<c:url value='/orders/${order.id}'/>">Ver</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty recentOrders}"><tr><td colspan="7" class="empty-state">No hay órdenes registradas.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>
<%@ include file="../fragments/footer.jspf" %>
