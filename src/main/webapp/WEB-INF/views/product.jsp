<%@ include file="fragments/header.jsp" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h2 class="mb-0">Liste des produits</h2>
    <a href="${ctx}/product/new" class="btn btn-primary">+ Ajouter un produit</a>
</div>

<form method="get" action="${ctx}/product" class="row g-2 mb-3">
    <div class="col-auto">
        <select name="typeId" class="form-select" onchange="this.form.submit()">
            <option value="">-- Tous les types --</option>
            <c:forEach var="t" items="${types}">
                <option value="${t.id}" ${selectedTypeId == t.id ? 'selected' : ''}><c:out value='${t.libelle}'/></option>
            </c:forEach>
        </select>
    </div>
    <c:if test="${not empty selectedTypeId}">
        <div class="col-auto">
            <a href="${ctx}/product" class="btn btn-outline-secondary">Reinitialiser</a>
        </div>
    </c:if>
</form>

<div class="card shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-dark">
            <tr>
                <th>#</th>
                <th>Libelle</th>
                <th>Prix</th>
                <th>Type</th>
                <th class="text-end">Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="product" items="${products}">
                <tr>
                    <td>${product.id}</td>
                    <td><c:out value='${product.libelle}'/></td>
                    <td><fmt:formatNumber value="${product.prix}" minFractionDigits="2" maxFractionDigits="2"/> FCFA</td>
                    <td>
                        <c:choose>
                            <c:when test="${not empty product.type}">
                                <a href="${ctx}/type/${product.type.id}" class="badge bg-success text-decoration-none"><c:out value="${product.type.libelle}"/></a>
                            </c:when>
                            <c:otherwise>
                                <span class="badge bg-secondary">Non classe</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td class="text-end">
                        <a href="${ctx}/product/${product.id}" class="btn btn-sm btn-outline-secondary">Voir</a>
                        <a href="${ctx}/product/edit/${product.id}" class="btn btn-sm btn-outline-primary">Modifier</a>
                        <a href="${ctx}/product/delete/${product.id}" class="btn btn-sm btn-outline-danger"
                           onclick="return confirm('Supprimer ce produit ?');">Supprimer</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty products}">
                <tr>
                    <td colspan="5" class="text-center text-muted py-4">Aucun produit enregistre</td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="fragments/footer.jsp" %>
