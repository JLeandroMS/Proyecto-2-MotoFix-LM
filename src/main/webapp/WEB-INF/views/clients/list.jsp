<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Clientes"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading">
    <div><h1>Clientes</h1><p>Registro y consulta de clientes del taller.</p></div>
    <c:if test="${currentUser.admin}"><a class="btn btn-primary" href="<c:url value='/clients/new'/>">+ Nuevo cliente</a></c:if>
</div>
<form class="search-bar" method="get">
    <input type="search" name="search" value="<c:out value='${search}'/>" placeholder="Buscar por nombre, identificación o teléfono">
    <button class="btn btn-secondary" type="submit">Buscar</button>
    <a class="btn btn-ghost" href="<c:url value='/clients'/>">Limpiar</a>
</form>
<div class="panel"><div class="table-wrap"><table>
    <thead><tr><th>Identificación</th><th>Nombre</th><th>Teléfono</th><th>Correo</th><th>Estado</th><th>Acciones</th></tr></thead>
    <tbody>
    <c:forEach items="${clients}" var="client">
        <tr>
            <td class="code"><c:out value="${client.identification}"/></td>
            <td><c:out value="${client.fullName}"/></td>
            <td><c:out value="${client.phone}"/></td>
            <td><c:out value="${client.email}"/></td>
            <td><span class="status ${client.active ? 'status-active' : 'status-inactive'}"><c:out value="${client.active ? 'Activo' : 'Inactivo'}"/></span></td>
            <td class="actions">
                <a href="<c:url value='/clients/${client.id}'/>">Ver</a>
                <c:if test="${currentUser.admin}"><a href="<c:url value='/clients/${client.id}/edit'/>">Editar</a>
                    <form action="<c:url value='/clients/${client.id}/toggle'/>" method="post" data-confirm="¿Cambiar el estado de este cliente?">
                        <button type="submit" class="link-button"><c:out value="${client.active ? 'Desactivar' : 'Activar'}"/></button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty clients}"><tr><td colspan="6" class="empty-state">No se encontraron clientes.</td></tr></c:if>
    </tbody>
</table></div></div>
<%@ include file="../fragments/footer.jspf" %>
