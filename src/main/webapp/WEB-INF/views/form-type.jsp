<%@ include file="fragments/header.jsp" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<div class="card shadow-sm mx-auto" style="max-width: 640px;">
    <div class="card-header bg-white fw-semibold">
        <c:choose>
            <c:when test="${not empty type.id}">Modifier le type #${type.id}</c:when>
            <c:otherwise>Nouveau type</c:otherwise>
        </c:choose>
    </div>
    <div class="card-body">
        <form action="${ctx}/type" method="post">
            <input type="hidden" name="id" value="${type.id}">

            <div class="mb-3">
                <label for="libelle" class="form-label">Libelle</label>
                <input type="text" id="libelle" name="libelle" class="form-control"
                       value="${fn:escapeXml(type.libelle)}" required>
            </div>

            <div class="mb-4">
                <label for="description" class="form-label">Description</label>
                <textarea id="description" name="description" class="form-control" rows="3"><c:out value="${type.description}"/></textarea>
            </div>

            <button type="submit" class="btn btn-success">Enregistrer</button>
            <a href="${ctx}/type" class="btn btn-outline-secondary">Annuler</a>
        </form>
    </div>
</div>

<%@ include file="fragments/footer.jsp" %>
