/**
 * Muestra el catálogo desde GET /api/productos y maneja los filtros.
 * El carrito sigue en localStorage (clave af_cart); cada renglón guarda el id numérico del producto.
 */
const CART_KEY = 'af_cart';

// Convierte el producto de la API al formato que usan las tarjetas
const aTarjeta = (p) => ({
    id: p.id,
    category: p.tipo === 'PLAN' ? 'plan' : 'modulo',
    icon: p.icono || 'bi-box-seam',
    tag: p.etiqueta || (p.tipo === 'PLAN' ? 'Plan mensual' : 'Módulo adicional'),
    isFeatured: p.destacado,
    title: p.nombre,
    description: p.descripcion,
    price: Number(p.precio),
    currency: 'MXN / mes + IVA',
    features: p.caracteristicas || []
});

document.addEventListener('DOMContentLoaded', () => {
    updateNavbarBadge();
    setTimeout(updateNavbarBadge, 300); // Por si components.js tarda en inyectar el header

    AutoFlowApi.get('/api/productos')
        .then(productos => {
            const tarjetas = productos.map(aTarjeta);
            renderProductCards(tarjetas, '#products-grid');
            initFilterSystem(tarjetas);
        })
        .catch(err => {
            console.error('No se pudo cargar el catálogo:', err);
            const grid = document.querySelector('#products-grid');
            if (grid) {
                grid.innerHTML = `
                    <div class="col-12 text-center text-muted py-5">
                        <i class="bi bi-wifi-off fs-2 d-block mb-2"></i>
                        No pudimos cargar el catálogo. Intenta recargar la página.
                    </div>`;
            }
        });
});

function renderProductCards(products, containerSelector) {
    const container = document.querySelector(containerSelector) || document.querySelector('#products-container');
    if (!container) return;

    container.innerHTML = '';

    products.forEach(product => {
        const featuredClass = product.isFeatured ? 'featured' : '';
        const tagClass = product.isFeatured ? 'plan-tag recommended' : 'plan-tag';
        const buttonClass = product.isFeatured ? 'btn btn-af-primary add-to-cart' : 'btn btn-af-outline add-to-cart';

        const esc = AutoFlowApi.escapar;
        const featuresHtml = product.features.map(feature => `
            <li><i class="bi bi-check2"></i> <span>${esc(feature)}</span></li>
        `).join('');

        const cardHtml = `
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
                    <span class="plan-price">$${product.price}</span>
                    <span class="plan-currency">${product.currency}</span>
                  </div>
      
                  <ul class="feature-list">
                    ${featuresHtml}
                  </ul>
                </div>
                <button class="${buttonClass}" 
                        data-id="${product.id}" 
                        data-product="${esc(product.title)}" 
                        data-price="${product.price}"
                        data-icon="${esc(product.icon)}">
                  Agregar al Carrito <i class="bi bi-plus-lg ms-1"></i>
                </button>
              </div>
            </div>
        `;

        container.insertAdjacentHTML('beforeend', cardHtml);
    });

    initCartListeners();
}

function initCartListeners() {
    const cartButtons = document.querySelectorAll('.add-to-cart');

    cartButtons.forEach(button => {
        button.addEventListener('click', (e) => {
            const btn = e.currentTarget;
            const name = btn.getAttribute('data-product');
            const id = Number(btn.getAttribute('data-id'));
            const price = parseFloat(btn.getAttribute('data-price'));
            const icon = btn.getAttribute('data-icon') || 'bi-box-seam';

            let cart = JSON.parse(localStorage.getItem(CART_KEY)) || [];
            const existingIndex = cart.findIndex(item => item.id === id);

            if (existingIndex > -1) {
                cart[existingIndex].quantity += 1;
            } else {
                cart.push({ id, name, price, icon, quantity: 1 });
            }

            localStorage.setItem(CART_KEY, JSON.stringify(cart));
            updateNavbarBadge();

            // Confirmación visual en el botón sin bloquear con alert()
            const originalHTML = btn.innerHTML;
            btn.innerHTML = 'Agregado <i class="bi bi-check2 ms-1"></i>';
            btn.classList.add('disabled');
            setTimeout(() => {
                btn.innerHTML = originalHTML;
                btn.classList.remove('disabled');
            }, 900);
        });
    });
}

function updateNavbarBadge() {
    const cart = JSON.parse(localStorage.getItem(CART_KEY)) || [];
    const total = cart.reduce((acc, item) => acc + item.quantity, 0);
    const badge = document.querySelector('.badge-carrito');
    if (badge) badge.textContent = total;
}

function initFilterSystem(products) {
    const filterButtons = document.querySelectorAll('.filter-btn');
    const countLabel = document.getElementById('solutions-count');

    // Actualizar contadores de las pestañas dinámicamente
    const countAll = document.getElementById('count-all');
    const countPlan = document.getElementById('count-plan');
    const countModulo = document.getElementById('count-modulo');
    if (countAll) countAll.textContent = products.length;
    if (countPlan) countPlan.textContent = products.filter(p => p.category === 'plan').length;
    if (countModulo) countModulo.textContent = products.filter(p => p.category === 'modulo').length;
    if (countLabel) countLabel.textContent = `${products.length} soluciones disponibles`;

    filterButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            filterButtons.forEach(b => b.classList.remove('active'));
            btn.classList.add('active');

            const filterValue = btn.getAttribute('data-filter');
            const productItems = document.querySelectorAll('.product-item');
            let visibleCount = 0;

            productItems.forEach(item => {
                if (filterValue === 'all' || item.getAttribute('data-category') === filterValue) {
                    item.style.display = 'block';
                    visibleCount++;
                } else {
                    item.style.display = 'none';
                }
            });

            if (countLabel) {
                countLabel.textContent = `${visibleCount} ${visibleCount === 1 ? 'solución disponible' : 'soluciones disponibles'}`;
            }
        });
    });
}
