<%@ include file="fragments/header.jsp" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h2 class="mb-0">Liste des types</h2>
    <a href="${ctx}/type/new" class="btn btn-success">+ Ajouter un type</a>
</div>

<div class="card shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-dark">
            <tr>
                <th>#</th>
                <th>Libelle</th>
                <th>Description</th>
                <th class="text-end">Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="type" items="${types}">
                <tr>
                    <td>${type.id}</td>
                    <td class="fw-semibold"><c:out value="${type.libelle}"/></td>
                    <td class="text-muted"><c:out value="${empty type.description ? '-' : type.description}"/></td>
                    <td class="text-end">
                        <a href="${ctx}/type/${type.id}" class="btn btn-sm btn-outline-secondary">Produits</a>
                        <a href="${ctx}/type/edit/${type.id}" class="btn btn-sm btn-outline-primary">Modifier</a>
                        <a href="${ctx}/type/delete/${type.id}" class="btn btn-sm btn-outline-danger"
                           onclick="return confirm('Supprimer ce type ? Tous les produits rattaches seront supprimes aussi.');">Supprimer</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty types}">
                <tr>
                    <td colspan="4" class="text-center text-muted py-4">Aucun type enregistre</td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="fragments/footer.jsp" %>
