<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Usuarios"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading"><div><h1>Usuarios</h1><p>Administradores, mecánicos y vendedores con acceso al sistema.</p></div><a class="btn btn-primary" href="<c:url value='/users/new'/>">+ Nuevo usuario</a></div>
<div class="panel"><div class="table-wrap"><table><thead><tr><th>Nombre</th><th>Correo</th><th>Rol</th><th>Estado</th><th>Acciones</th></tr></thead><tbody>
<c:forEach items="${users}" var="user"><tr><td><strong><c:out value="${user.fullName}"/></strong></td><td><c:out value="${user.email}"/></td><td><span class="status status-role"><c:choose><c:when test="${user.roleName == 'ADMIN'}">Administrador</c:when><c:when test="${user.roleName == 'VENDOR'}">Vendedor</c:when><c:otherwise>Mecánico</c:otherwise></c:choose></span></td><td><span class="status ${user.active ? 'status-active' : 'status-inactive'}"><c:out value="${user.active ? 'Activo' : 'Inactivo'}"/></span></td><td class="actions"><a href="<c:url value='/users/${user.id}/edit'/>">Editar</a><form action="<c:url value='/users/${user.id}/toggle'/>" method="post" data-confirm="¿Cambiar el estado de este usuario?"><button class="link-button" type="submit"><c:out value="${user.active ? 'Desactivar' : 'Activar'}"/></button></form></td></tr></c:forEach>
<c:if test="${empty users}"><tr><td colspan="5" class="empty-state">No hay usuarios registrados.</td></tr></c:if></tbody></table></div></div>
<%@ include file="../fragments/footer.jspf" %>
