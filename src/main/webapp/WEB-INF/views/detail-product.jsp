<%@ include file="fragments/header.jsp" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<div class="card shadow-sm mx-auto" style="max-width: 640px;">
    <div class="card-header bg-white fw-semibold">Produit #${product.id}</div>
    <ul class="list-group list-group-flush">
        <li class="list-group-item d-flex justify-content-between">
            <span class="text-muted">Libelle</span><span class="fw-semibold"><c:out value="${product.libelle}"/></span>
        </li>
        <li class="list-group-item d-flex justify-content-between">
            <span class="text-muted">Prix</span>
            <span class="fw-semibold"><fmt:formatNumber value="${product.prix}" minFractionDigits="2" maxFractionDigits="2"/> FCFA</span>
        </li>
        <li class="list-group-item d-flex justify-content-between">
            <span class="text-muted">Type</span>
            <c:choose>
                <c:when test="${not empty product.type}">
                    <a href="${ctx}/type/${product.type.id}"><c:out value="${product.type.libelle}"/></a>
                </c:when>
                <c:otherwise><span class="text-muted">Non classe</span></c:otherwise>
            </c:choose>
        </li>
    </ul>
    <div class="card-body">
        <a href="${ctx}/product/edit/${product.id}" class="btn btn-primary">Modifier</a>
        <a href="${ctx}/product" class="btn btn-outline-secondary">Retour</a>
    </div>
</div>

<%@ include file="fragments/footer.jsp" %>
