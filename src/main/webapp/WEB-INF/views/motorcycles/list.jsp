<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Motocicletas"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading">
    <div><h1>Motocicletas</h1><p>Vehículos asociados a los clientes.</p></div>
    <c:if test="${currentUser.admin}"><a class="btn btn-primary" href="<c:url value='/motorcycles/new'/>">+ Nueva motocicleta</a></c:if>
</div>
<form class="search-bar" method="get">
    <input type="search" name="search" value="<c:out value='${search}'/>" placeholder="Buscar por placa, marca, modelo o cliente">
    <button class="btn btn-secondary" type="submit">Buscar</button><a class="btn btn-ghost" href="<c:url value='/motorcycles'/>">Limpiar</a>
</form>
<div class="panel"><div class="table-wrap"><table>
<thead><tr><th>Placa</th><th>Motocicleta</th><th>Año</th><th>Cliente</th><th>Estado</th><th>Acciones</th></tr></thead>
<tbody>
<c:forEach items="${motorcycles}" var="motorcycle">
<tr>
    <td class="code"><c:out value="${motorcycle.plate}"/></td>
    <td><c:out value="${motorcycle.brand} ${motorcycle.model}"/></td>
    <td><c:out value="${motorcycle.modelYear}"/></td>
    <td><c:out value="${motorcycle.clientName}"/></td>
    <td><span class="status ${motorcycle.active ? 'status-active' : 'status-inactive'}"><c:out value="${motorcycle.active ? 'Activa' : 'Inactiva'}"/></span></td>
    <td class="actions"><a href="<c:url value='/motorcycles/${motorcycle.id}'/>">Ver</a>
    <c:if test="${currentUser.admin}"><a href="<c:url value='/motorcycles/${motorcycle.id}/edit'/>">Editar</a>
    <form action="<c:url value='/motorcycles/${motorcycle.id}/toggle'/>" method="post" data-confirm="¿Cambiar el estado de esta motocicleta?"><button class="link-button" type="submit"><c:out value="${motorcycle.active ? 'Desactivar' : 'Activar'}"/></button></form></c:if></td>
</tr>
</c:forEach>
<c:if test="${empty motorcycles}"><tr><td colspan="6" class="empty-state">No se encontraron motocicletas.</td></tr></c:if>
</tbody></table></div></div>
<%@ include file="../fragments/footer.jspf" %>
