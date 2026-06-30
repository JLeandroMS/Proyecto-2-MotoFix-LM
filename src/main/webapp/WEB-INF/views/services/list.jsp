<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Servicios"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading"><div><h1>Servicios</h1><p>Catálogo de trabajos ofrecidos por el taller.</p></div><c:if test="${currentUser.admin}"><a class="btn btn-primary" href="<c:url value='/services/new'/>">+ Nuevo servicio</a></c:if></div>
<form class="search-bar" method="get"><input type="search" name="search" value="<c:out value='${search}'/>" placeholder="Buscar por nombre o descripción"><button class="btn btn-secondary" type="submit">Buscar</button><a class="btn btn-ghost" href="<c:url value='/services'/>">Limpiar</a></form>
<div class="panel"><div class="table-wrap"><table>
<thead><tr><th>Servicio</th><th>Descripción</th><th>Precio base</th><th>Estado</th><th>Acciones</th></tr></thead>
<tbody><c:forEach items="${services}" var="serviceItem"><tr>
<td><strong><c:out value="${serviceItem.name}"/></strong></td><td><c:out value="${serviceItem.description}"/></td><td><fmt:formatNumber value="${serviceItem.basePrice}" type="currency" currencySymbol="₡"/></td>
<td><span class="status ${serviceItem.active ? 'status-active' : 'status-inactive'}"><c:out value="${serviceItem.active ? 'Activo' : 'Inactivo'}"/></span></td>
<td class="actions"><a href="<c:url value='/services/${serviceItem.id}'/>">Ver</a><c:if test="${currentUser.admin}"><a href="<c:url value='/services/${serviceItem.id}/edit'/>">Editar</a><form action="<c:url value='/services/${serviceItem.id}/toggle'/>" method="post" data-confirm="¿Cambiar el estado de este servicio?"><button class="link-button" type="submit"><c:out value="${serviceItem.active ? 'Desactivar' : 'Activar'}"/></button></form></c:if></td>
</tr></c:forEach><c:if test="${empty services}"><tr><td colspan="5" class="empty-state">No se encontraron servicios.</td></tr></c:if></tbody>
</table></div></div>
<%@ include file="../fragments/footer.jspf" %>
