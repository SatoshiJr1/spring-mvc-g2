<%@ include file="fragments/header.jsp" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<div class="card shadow-sm mb-4">
    <div class="card-body">
        <h2 class="card-title mb-1"><c:out value="${type.libelle}"/></h2>
        <p class="text-muted mb-0"><c:out value="${empty type.description ? 'Aucune description' : type.description}"/></p>
    </div>
    <div class="card-footer bg-white">
        <a href="${ctx}/type/edit/${type.id}" class="btn btn-sm btn-primary">Modifier</a>
        <a href="${ctx}/type" class="btn btn-sm btn-outline-secondary">Retour aux types</a>
    </div>
</div>

<h5 class="mb-3">Produits de ce type <span class="badge bg-secondary">${fn:length(products)}</span></h5>

<div class="card shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
            <tr>
                <th>#</th>
                <th>Libelle</th>
                <th>Prix</th>
                <th class="text-end">Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="product" items="${products}">
                <tr>
                    <td>${product.id}</td>
                    <td><c:out value='${product.libelle}'/></td>
                    <td><fmt:formatNumber value="${product.prix}" minFractionDigits="2" maxFractionDigits="2"/> FCFA</td>
                    <td class="text-end">
                        <a href="${ctx}/product/edit/${product.id}" class="btn btn-sm btn-outline-primary">Modifier</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty products}">
                <tr>
                    <td colspan="4" class="text-center text-muted py-4">Aucun produit pour ce type</td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="fragments/footer.jsp" %>
