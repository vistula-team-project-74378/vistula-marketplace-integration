const els = {
    meta: document.getElementById("storefront-meta"),
    localCount: document.getElementById("local-count"),
    partnerStatus: document.getElementById("partner-status"),
    externalCount: document.getElementById("external-count"),
    partnerEndpoint: document.getElementById("partner-endpoint"),
    globalSearch: document.getElementById("global-search"),
    categoryFilter: document.getElementById("category-filter"),
    applyFiltersBtn: document.getElementById("apply-filters-btn"),
    resetFiltersBtn: document.getElementById("reset-filters-btn"),
    statusBanner: document.getElementById("status-banner"),
    productForm: document.getElementById("product-form"),
    productId: document.getElementById("product-id"),
    productSku: document.getElementById("product-sku"),
    productCategory: document.getElementById("product-category"),
    productName: document.getElementById("product-name"),
    productDescription: document.getElementById("product-description"),
    productPrice: document.getElementById("product-price"),
    productStock: document.getElementById("product-stock"),
    productSubmit: document.getElementById("product-submit"),
    productCancel: document.getElementById("product-cancel"),
    localProducts: document.getElementById("local-products"),
    refreshExternalBtn: document.getElementById("refresh-external-btn"),
    partnerAlert: document.getElementById("partner-alert"),
    externalProducts: document.getElementById("external-products")
};

let localItems = [];

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll("\"", "&quot;");
}

function showBanner(message, isError = false) {
    els.statusBanner.textContent = message;
    els.statusBanner.className = `status-banner ${isError ? "is-error" : "is-success"}`;
    els.statusBanner.hidden = false;
}

async function apiFetch(url, options = {}) {
    const response = await fetch(url, {
        headers: { "Content-Type": "application/json", ...(options.headers || {}) },
        ...options
    });
    if (response.status === 204) {
        return null;
    }
    const payload = await response.json().catch(() => null);
    if (!response.ok) {
        const msg = payload?.fieldErrors
            ? Object.entries(payload.fieldErrors).map(([k, v]) => `${k}: ${v}`).join("; ")
            : payload?.message || `HTTP ${response.status}`;
        throw new Error(msg);
    }
    return payload;
}

function buildQueryParams() {
    const params = new URLSearchParams();
    const q = els.globalSearch.value.trim();
    const cat = els.categoryFilter.value.trim();
    if (q) params.set("q", q);
    if (cat) params.set("category", cat);
    const qs = params.toString();
    return qs ? `?${qs}` : "";
}

function renderLocalProducts(items) {
    els.localCount.textContent = `${items.length} items`;
    if (!items.length) {
        els.localProducts.innerHTML = `<p class="state-box">No local hardware products match your filter. Add a product above or reset filters.</p>`;
        return;
    }
    els.localProducts.innerHTML = items.map(p => `
        <article class="product-card">
            <div class="product-top">
                <h3 class="product-title">${escapeHtml(p.name)}</h3>
                <span class="sku-pill">${escapeHtml(p.sku)}</span>
            </div>
            <p class="product-desc">${escapeHtml(p.description || "No description provided.")}</p>
            <div class="product-meta">
                <span>Category: ${escapeHtml(p.category)}</span>
                <span class="price-readout">${Number(p.price).toFixed(2)} PLN</span>
                <span>Stock: ${p.stock}</span>
            </div>
            <div class="product-actions">
                <button type="button" class="btn btn-ghost" data-action="edit" data-id="${p.id}">Edit</button>
                <button type="button" class="btn btn-danger" data-action="delete" data-id="${p.id}">Delete</button>
            </div>
        </article>
    `).join("");
}

function renderExternalCatalog(data) {
    els.partnerEndpoint.textContent = `${data.partnerBaseUrl || "Unconfigured"} (${data.latencyMs} ms)`;
    if (!data.available) {
        els.partnerStatus.textContent = "OFFLINE";
        els.partnerStatus.className = "summary-value is-offline";
        els.externalCount.textContent = "0 items";
        els.partnerAlert.textContent = data.error || "External supplier API is currently unreachable. Local catalog operations continue working.";
        els.partnerAlert.hidden = false;
        els.externalProducts.innerHTML = `<p class="state-box">Supplier catalog unavailable right now. Click Sync Partner to retry.</p>`;
        return;
    }

    els.partnerStatus.textContent = "ONLINE";
    els.partnerStatus.className = "summary-value is-online";
    els.partnerAlert.hidden = true;
    const products = data.products || [];
    els.externalCount.textContent = `${products.length} items`;

    if (!products.length) {
        els.externalProducts.innerHTML = `<p class="state-box">Partner API is online, and zero external products match the current filter.</p>`;
        return;
    }

    els.externalProducts.innerHTML = products.map(p => `
        <article class="product-card">
            <div class="product-top">
                <h3 class="product-title">${escapeHtml(p.name)}</h3>
                <span class="sku-pill">${escapeHtml(p.sku)}</span>
            </div>
            <p class="product-desc">${escapeHtml(p.description || "Supplied by partner catalog.")}</p>
            <div class="product-meta">
                <span>Supplier: ${escapeHtml(p.supplierName || data.partnerName)}</span>
                <span>Category: ${escapeHtml(p.category)}</span>
                <span class="price-readout">${Number(p.price).toFixed(2)} PLN</span>
                <span>Stock: ${p.stock}</span>
            </div>
        </article>
    `).join("");
}

async function loadInfo() {
    try {
        const info = await apiFetch("/api/info");
        els.meta.textContent = `${info.storefrontName} | ${info.stack} | Partner: ${info.partnerName}`;
        els.partnerEndpoint.textContent = info.partnerApiUrl;
    } catch {
        // Retain static fallback header if metadata fails.
    }
}

async function loadLocal() {
    els.localProducts.innerHTML = `<p class="state-box">Loading local products...</p>`;
    try {
        localItems = await apiFetch(`/api/products${buildQueryParams()}`);
        renderLocalProducts(localItems);
    } catch (err) {
        els.localProducts.innerHTML = `<p class="state-box">Failed to load local products: ${escapeHtml(err.message)}</p>`;
    }
}

async function loadExternal() {
    els.refreshExternalBtn.disabled = true;
    els.externalProducts.innerHTML = `<p class="state-box">Fetching products from NordCampus (72564) backend...</p>`;
    try {
        const data = await apiFetch(`/api/external/products${buildQueryParams()}`);
        renderExternalCatalog(data);
    } catch (err) {
        els.partnerStatus.textContent = "ERROR";
        els.partnerStatus.className = "summary-value is-offline";
        els.partnerAlert.textContent = `Could not reach backend proxy: ${err.message}`;
        els.partnerAlert.hidden = false;
        els.externalProducts.innerHTML = `<p class="state-box">Failed to query external catalog.</p>`;
    } finally {
        els.refreshExternalBtn.disabled = false;
    }
}

function resetForm() {
    els.productId.value = "";
    els.productForm.reset();
    els.productSubmit.textContent = "Add Product";
    els.productCancel.hidden = true;
}

els.productForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const payload = {
        sku: els.productSku.value.trim(),
        name: els.productName.value.trim(),
        category: els.productCategory.value.trim(),
        description: els.productDescription.value.trim(),
        price: Number(els.productPrice.value),
        stock: Number(els.productStock.value)
    };
    const editId = els.productId.value;
    try {
        if (editId) {
            await apiFetch(`/api/products/${editId}`, { method: "PUT", body: JSON.stringify(payload) });
            showBanner(`Updated product #${editId} in local PostgreSQL catalog.`);
        } else {
            const created = await apiFetch("/api/products", { method: "POST", body: JSON.stringify(payload) });
            showBanner(`Added product #${created.id} (${created.sku}) to local catalog.`);
        }
        resetForm();
        await loadLocal();
    } catch (err) {
        showBanner(err.message, true);
    }
});

els.productCancel.addEventListener("click", resetForm);

els.localProducts.addEventListener("click", async (event) => {
    const button = event.target.closest("button[data-action]");
    if (!button) return;
    const id = button.dataset.id;
    const action = button.dataset.action;

    if (action === "edit") {
        const item = localItems.find(p => String(p.id) === id);
        if (!item) return;
        els.productId.value = String(item.id);
        els.productSku.value = item.sku;
        els.productName.value = item.name;
        els.productCategory.value = item.category;
        els.productDescription.value = item.description || "";
        els.productPrice.value = String(item.price);
        els.productStock.value = String(item.stock);
        els.productSubmit.textContent = "Save Changes";
        els.productCancel.hidden = false;
        els.productSku.focus();
        return;
    }

    if (action === "delete") {
        try {
            await apiFetch(`/api/products/${id}`, { method: "DELETE" });
            showBanner(`Deleted product #${id} from local catalog.`);
            await loadLocal();
        } catch (err) {
            showBanner(err.message, true);
        }
    }
});

els.applyFiltersBtn.addEventListener("click", () => {
    loadLocal();
    loadExternal();
});

els.resetFiltersBtn.addEventListener("click", () => {
    els.globalSearch.value = "";
    els.categoryFilter.value = "";
    loadLocal();
    loadExternal();
});

els.refreshExternalBtn.addEventListener("click", loadExternal);

loadInfo();
loadLocal();
loadExternal();
