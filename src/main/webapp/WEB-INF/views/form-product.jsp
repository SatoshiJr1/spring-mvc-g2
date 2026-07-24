<%@ include file="fragments/header.jsp" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<div class="card shadow-sm mx-auto" style="max-width: 640px;">
    <div class="card-header bg-white fw-semibold">
        <c:choose>
            <c:when test="${not empty product.id}">Modifier le produit #${product.id}</c:when>
            <c:otherwise>Nouveau produit</c:otherwise>
        </c:choose>
    </div>
    <div class="card-body">
        <form action="${ctx}/product" method="post">
            <input type="hidden" name="id" value="${product.id}">

            <div class="mb-3">
                <label for="libelle" class="form-label">Libelle</label>
                <input type="text" id="libelle" name="libelle" class="form-control"
                       value="${fn:escapeXml(product.libelle)}" required>
            </div>

            <div class="mb-3">
                <label for="prix" class="form-label">Prix (FCFA)</label>
                <input type="number" step="0.01" min="0" id="prix" name="prix" class="form-control"
                       value="${product.prix}" required>
            </div>

            <div class="mb-4">
                <label for="typeId" class="form-label">Type</label>
                <select id="typeId" name="typeId" class="form-select">
                    <option value="">-- Aucun type --</option>
                    <c:forEach var="t" items="${types}">
                        <option value="${t.id}" ${not empty product.type and product.type.id == t.id ? 'selected' : ''}><c:out value='${t.libelle}'/></option>
                    </c:forEach>
                </select>
                <div class="form-text">
                    Pas encore de type ? <a href="${ctx}/type/new">Creer un type</a>
                </div>
            </div>

            <button type="submit" class="btn btn-primary">Enregistrer</button>
            <a href="${ctx}/product" class="btn btn-outline-secondary">Annuler</a>
        </form>
    </div>
</div>

<%@ include file="fragments/footer.jsp" %>
