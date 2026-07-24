<%@ include file="fragments/header.jsp" %>

<div class="p-5 mb-4 bg-white rounded-3 shadow-sm">
    <h1 class="display-6 fw-bold">Gestion des produits</h1>
    <p class="text-muted mb-0">
        Application Spring MVC 5 &middot; Hibernate/JPA &middot; PostgreSQL &middot; relation
        <span class="badge bg-secondary">Type 1 &mdash; N Product</span>
    </p>
</div>

<div class="row g-3">
    <div class="col-md-6">
        <div class="card shadow-sm h-100">
            <div class="card-body">
                <h5 class="card-title">Produits</h5>
                <p class="display-5 fw-bold text-primary">${nbProducts}</p>
                <a href="${ctx}/product" class="btn btn-primary">Gerer les produits</a>
            </div>
        </div>
    </div>
    <div class="col-md-6">
        <div class="card shadow-sm h-100">
            <div class="card-body">
                <h5 class="card-title">Types</h5>
                <p class="display-5 fw-bold text-success">${nbTypes}</p>
                <a href="${ctx}/type" class="btn btn-success">Gerer les types</a>
            </div>
        </div>
    </div>
</div>

<div class="card shadow-sm mt-4">
    <div class="card-header bg-white fw-semibold">API REST disponible</div>
    <ul class="list-group list-group-flush small font-monospace">
        <li class="list-group-item">GET / POST /api/product &middot; GET / PUT / DELETE /api/product/{id}</li>
        <li class="list-group-item">GET / POST /api/type &middot; GET / PUT / DELETE /api/type/{id}</li>
        <li class="list-group-item">GET /api/type/{id}/products &middot; GET /api/product?typeId={id}</li>
        <li class="list-group-item">GET /api/health</li>
    </ul>
</div>

<%@ include file="fragments/footer.jsp" %>
