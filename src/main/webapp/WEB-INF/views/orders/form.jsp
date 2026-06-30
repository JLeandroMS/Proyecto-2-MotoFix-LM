<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="editing" value="${not empty orderForm.id}"/><c:set var="pageTitle" value="${editing ? 'Editar orden' : 'Nueva orden de trabajo'}"/>
<%@ include file="../fragments/header.jspf" %>
<div class="page-heading"><div><h1><c:out value="${pageTitle}"/></h1><p><c:out value="${editing ? orderNumber : 'Registre los datos del cliente, motocicleta, servicios y repuestos.'}"/></p></div></div>
<form:form method="post" modelAttribute="orderForm" cssClass="order-form" data-order-form="true">
<form:errors path="*" cssClass="alert alert-error" element="div"/>
<section class="form-section"><h2>1. Cliente y motocicleta</h2><div class="form-grid">
<label>Cliente *<select id="clientId" name="clientId" data-client-select><option value="">Seleccione un cliente</option><c:forEach items="${clients}" var="client"><option value="${client.id}" ${orderForm.clientId == client.id ? 'selected' : ''}><c:out value="${client.fullName}"/> — <c:out value="${client.identification}"/></option></c:forEach></select><form:errors path="clientId" cssClass="field-error"/></label>
<label>Motocicleta *<select id="motorcycleId" name="motorcycleId" data-motorcycle-select><option value="">Seleccione una motocicleta</option><c:forEach items="${motorcycles}" var="motorcycle"><option value="${motorcycle.id}" data-client-id="${motorcycle.clientId}" ${orderForm.motorcycleId == motorcycle.id ? 'selected' : ''}><c:out value="${motorcycle.brand} ${motorcycle.model} (${motorcycle.plate})"/></option></c:forEach></select><form:errors path="motorcycleId" cssClass="field-error"/></label>
</div></section>
<section class="form-section"><h2>2. Información del trabajo</h2><div class="form-grid">
<label>Mecánico encargado<form:select path="mechanicId"><form:option value="" label="Sin asignar"/><form:options items="${mechanics}" itemValue="id" itemLabel="fullName"/></form:select></label>
<label>Estado *<form:select path="status"><form:options items="${allStatuses}" itemLabel="label"/></form:select></label>
<label>Fecha de ingreso *<form:input path="entryDate" type="date"/><form:errors path="entryDate" cssClass="field-error"/></label>
<label>Entrega estimada<form:input path="estimatedDelivery" type="date"/></label>
<label class="form-full">Problema o trabajo solicitado *<form:textarea path="problemDescription" rows="4" maxlength="1000"/><form:errors path="problemDescription" cssClass="field-error"/></label>
<label class="form-full">Observaciones internas<form:textarea path="observations" rows="3" maxlength="1000"/></label>
<label>Costo de mano de obra (₡) *<form:input path="laborCost" type="number" min="0" step="0.01"/><form:errors path="laborCost" cssClass="field-error"/></label>
</div></section>
<section class="form-section"><h2>3. Servicios</h2><p class="section-help">Seleccione los servicios aplicados. Cada servicio toma su precio base actual.</p><div class="selection-grid">
<c:forEach items="${catalogServices}" var="serviceItem"><c:set var="serviceChecked" value="false"/><c:forEach items="${orderForm.serviceIds}" var="selectedId"><c:if test="${selectedId == serviceItem.id}"><c:set var="serviceChecked" value="true"/></c:if></c:forEach><label class="selection-card"><input type="checkbox" name="serviceIds" value="${serviceItem.id}" ${serviceChecked ? 'checked' : ''}><span><strong><c:out value="${serviceItem.name}"/></strong><small><fmt:formatNumber value="${serviceItem.basePrice}" type="currency" currencySymbol="₡"/></small></span></label></c:forEach>
<c:if test="${empty catalogServices}"><p>No hay servicios activos.</p></c:if></div></section>
<section class="form-section"><h2>4. Repuestos</h2><p class="section-help">Escriba una cantidad mayor que cero solamente en los repuestos utilizados.</p><div class="parts-selection"><c:forEach items="${availableParts}" var="part"><div class="part-row"><div><strong><c:out value="${part.name}"/></strong><small><c:out value="${part.code}"/> · Disponible: <c:out value="${part.stock}"/> · <fmt:formatNumber value="${part.unitPrice}" type="currency" currencySymbol="₡"/></small></div><input type="number" min="0" max="${part.stock + (empty orderForm.partQuantities[part.id] ? 0 : orderForm.partQuantities[part.id])}" name="partQuantities[${part.id}]" value="${empty orderForm.partQuantities[part.id] ? 0 : orderForm.partQuantities[part.id]}" aria-label="Cantidad de ${part.name}"></div></c:forEach><c:if test="${empty availableParts}"><p>No hay repuestos activos.</p></c:if></div></section>
<div class="form-actions"><a class="btn btn-ghost" href="<c:url value='/orders'/>">Cancelar</a><button class="btn btn-primary" type="submit">Guardar orden</button></div>
</form:form>
<%@ include file="../fragments/footer.jspf" %>
