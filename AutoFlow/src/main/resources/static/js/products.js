/** Catálogo público: los productos y el carrito se consultan y persisten en MySQL. */
const aTarjeta = producto => ({
    id: producto.id,
    category: producto.tipo === "PLAN" ? "plan" : "modulo",
    icon: producto.icono || "bi-box-seam",
    tag: producto.etiqueta || (producto.tipo === "PLAN" ? "Plan mensual" : "Módulo adicional"),
    isFeatured: producto.destacado,
    title: producto.nombre,
    description: producto.descripcion,
    price: Number(producto.precio),
    currency: "MXN / mes + IVA",
    features: producto.caracteristicas || []
});

document.addEventListener("DOMContentLoaded", async () => {
    try {
        const productos = await AutoFlowApi.get("/api/productos");
        const tarjetas = productos.map(aTarjeta);
        renderProductCards(tarjetas, "#products-grid");
        initFilterSystem(tarjetas);
    } catch (error) {
        console.error("No se pudo cargar el catálogo:", error);
        const grid = document.querySelector("#products-grid");
        if (grid) grid.innerHTML = `
            <div class="col-12 text-center text-muted py-5">
                <i class="bi bi-wifi-off fs-2 d-block mb-2"></i>
                No pudimos cargar el catálogo. Intenta recargar la página.
            </div>`;
    }
});

function renderProductCards(products, selector) {
    const container = document.querySelector(selector) || document.querySelector("#products-container");
    if (!container) return;
    container.innerHTML = "";

    products.forEach(product => {
        const featuredClass = product.isFeatured ? "featured" : "";
        const tagClass = product.isFeatured ? "plan-tag recommended" : "plan-tag";
        const buttonClass = product.isFeatured ? "btn btn-af-primary add-to-cart" : "btn btn-af-outline add-to-cart";
        const esc = AutoFlowApi.escapar;
        const featuresHtml = product.features.map(feature => `
            <li><i class="bi bi-check2"></i> <span>${esc(feature)}</span></li>`).join("");

        container.insertAdjacentHTML("beforeend", `
            <div class="col-md-6 col-lg-4 product-item" data-category="${product.category}">
                <div class="plan-card ${featuredClass}">
                    <div>
                        <div class="d-flex justify-content-between align-items-center mb-4">
                            <div class="plan-icon"><i class="bi ${esc(product.icon)}"></i></div>
                            <span class="${tagClass}">${esc(product.tag)}</span>
                        </div>
                        <h3 class="h4 fw-bold mb-1">${esc(product.title)}</h3>
                        <p class="text-muted small mb-4">${esc(product.description)}</p>
                        <div class="d-flex align-items-baseline gap-1 mb-2">
                            <span class="plan-price">$${product.price.toFixed(2)}</span>
                            <span class="plan-currency">${product.currency}</span>
                        </div>
                        <ul class="feature-list">${featuresHtml}</ul>
                    </div>
                    <button class="${buttonClass}" data-id="${product.id}">
                        Agregar al carrito <i class="bi bi-plus-lg ms-1"></i>
                    </button>
                </div>
            </div>`);
    });

    inicializarBotonesCarrito();
}

function inicializarBotonesCarrito() {
    document.querySelectorAll(".add-to-cart").forEach(button => {
        button.addEventListener("click", async () => {
            const original = button.innerHTML;
            button.disabled = true;
            try {
                const carrito = await AutoFlowApi.post("/api/carrito/items", {
                    productoId: Number(button.dataset.id),
                    cantidad: 1
                });
                const badge = document.querySelector(".badge-carrito");
                if (badge) badge.textContent = carrito.totalItems;
                button.innerHTML = 'Agregado <i class="bi bi-check2 ms-1"></i>';
                setTimeout(() => { button.innerHTML = original; button.disabled = false; }, 900);
            } catch (error) {
                console.error("No se pudo agregar el producto:", error);
                alert(error.message || "No se pudo agregar el producto al carrito.");
                button.disabled = false;
            }
        });
    });
}

function initFilterSystem(products) {
    const filterButtons = document.querySelectorAll(".filter-btn");
    const countLabel = document.getElementById("solutions-count");
    const countAll = document.getElementById("count-all");
    const countPlan = document.getElementById("count-plan");
    const countModulo = document.getElementById("count-modulo");

    if (countAll) countAll.textContent = products.length;
    if (countPlan) countPlan.textContent = products.filter(p => p.category === "plan").length;
    if (countModulo) countModulo.textContent = products.filter(p => p.category === "modulo").length;
    if (countLabel) countLabel.textContent = `${products.length} soluciones disponibles`;

    filterButtons.forEach(button => button.addEventListener("click", () => {
        filterButtons.forEach(item => item.classList.remove("active"));
        button.classList.add("active");
        const filtro = button.dataset.filter;
        let visibles = 0;
        document.querySelectorAll(".product-item").forEach(item => {
            const mostrar = filtro === "all" || item.dataset.category === filtro;
            item.style.display = mostrar ? "block" : "none";
            if (mostrar) visibles++;
        });
        if (countLabel) countLabel.textContent = `${visibles} ${visibles === 1 ? "solución disponible" : "soluciones disponibles"}`;
    }));
}
