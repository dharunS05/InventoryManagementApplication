(() => {
  'use strict';

  const API_BASE = (window.EMART_API_BASE || window.location.origin).replace(/\/$/, '');
  const PAGE_SIZE = 5;
  const $ = (selector) => document.querySelector(selector);
  const state = { page: 0, total: 0, products: [], query: '', category: '', stock: '', searchTimer: null };
  const ui = {
    body: $('#products-body'), search: $('#search-input'), category: $('#category-filter'), stock: $('#stock-filter'),
    prev: $('#prev-page'), next: $('#next-page'), form: $('#product-form'), dialog: $('#product-dialog'),
    detail: $('#detail-dialog'), formMessage: $('#form-message'), save: $('#save-button')
  };

  $('#today-label').textContent = new Intl.DateTimeFormat(undefined, { weekday: 'short', month: 'short', day: 'numeric' }).format(new Date());
  $('#api-base-display').textContent = `API · ${API_BASE}/api/products`;

  async function request(path, options = {}) {
    let response;
    try {
      response = await fetch(`${API_BASE}${path}`, { ...options, headers: { Accept: 'application/json, text/plain, */*', ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...options.headers } });
    } catch (error) {
      const connection = error instanceof TypeError ? 'Could not reach the API. Check that EMart is running on port 8081.' : error.message;
      throw new Error(connection);
    }
    const raw = await response.text();
    let data = raw;
    try { data = raw ? JSON.parse(raw) : null; } catch { /* Plain text responses are valid for add/delete endpoints. */ }
    if (!response.ok) {
      const message = data && typeof data === 'object' ? (data.detail || data.message || data.title) : data;
      throw new Error(message || `Request failed (${response.status}).`);
    }
    return data;
  }

  function esc(value) {
    return String(value ?? '').replace(/[&<>"']/g, (char) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[char]);
  }
  function money(value) {
    const number = Number(value);
    if (!Number.isFinite(number)) return '—';
    return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(number);
  }
  function productId(product) { return product?.id ?? product?.productID ?? product?.productId; }
  function imageUrl(product) {
    const image = Array.isArray(product?.images) ? product.images[0] : null;
    return typeof image === 'string' ? image : image?.url || image?.publicId || '';
  }
  function toast(message, type = '') {
    const element = document.createElement('div');
    element.className = `toast ${type}`;
    element.textContent = message;
    $('#toast-region').append(element);
    window.setTimeout(() => element.remove(), 4200);
  }
  function setConnection(connected, message) {
    const status = $('.api-status');
    status.classList.toggle('connected', connected);
    status.classList.toggle('disconnected', !connected);
    $('#connection-label').textContent = message;
  }
  function showTableState(message, empty = false) {
    ui.body.innerHTML = `<tr><td colspan="6"><div class="table-state${empty ? ' empty' : ''}">${empty ? '<span class="empty-icon">⌕</span>' : '<span class="loader"></span>'}${esc(message)}</div></td></tr>`;
  }
  function normalizeArray(data) {
    if (Array.isArray(data)) return data;
    if (Array.isArray(data?.products)) return data.products;
    return data && productId(data) != null ? [data] : [];
  }

  async function loadProducts() {
    ui.body.setAttribute('aria-busy', 'true');
    showTableState('Loading inventory…');
    const query = state.query.trim();
    try {
      let products;
      if (query && /^\d+$/.test(query)) {
        try { products = normalizeArray(await request(`/api/products/${encodeURIComponent(query)}`)); }
        catch (error) {
          if (/404|not found/i.test(error.message)) products = [];
          else throw error;
        }
        state.total = products.length;
        state.page = 0;
      } else if (query || state.category) {
        const params = new URLSearchParams();
        if (query) params.set('keyword', query);
        if (state.category) params.set('category', state.category);
        params.set('rating', '0');
        products = normalizeArray(await request(`/api/products/search?${params}`));
        state.total = products.length;
        const start = state.page * PAGE_SIZE;
        products = products.slice(start, start + PAGE_SIZE);
      } else {
        const result = await request(`/api/products?page=${state.page}&size=${PAGE_SIZE}`);
        products = normalizeArray(result);
        state.total = Number(result?.noOfProducts ?? products.length);
      }
      state.products = products;
      setConnection(true, 'Connected to EMart API');
      renderProducts();
    } catch (error) {
      state.products = [];
      setConnection(false, 'Service unavailable');
      showTableState(error.message, true);
      $('#result-count').textContent = 'Unable to load products';
      updateMetrics([], true);
      toast(error.message, 'error');
    } finally {
      ui.body.removeAttribute('aria-busy');
    }
  }

  function renderProducts() {
    const list = state.products.filter((product) => {
      const stock = Number(product.stock ?? 0);
      if (state.stock === 'low' && (stock <= 0 || stock > 5)) return false;
      if (state.stock === 'out' && stock !== 0) return false;
      return true;
    });
    if (!list.length) showTableState(state.query || state.category || state.stock ? 'No products match those filters.' : 'Your inventory is empty. Add a product to get started.', true);
    else ui.body.innerHTML = list.map((product) => {
      const id = productId(product);
      const stock = Number(product.stock ?? 0);
      const image = imageUrl(product);
      const stockClass = stock === 0 ? 'out' : stock <= 5 ? 'low' : '';
      const stockLabel = stock === 0 ? 'Out of stock' : stock <= 5 ? `${stock} · Low` : `${stock} · In stock`;
      const thumb = image ? `<img class="product-thumb" src="${esc(image)}" alt="" loading="lazy" onerror="this.outerHTML='<span class=\'product-thumb placeholder\'>▤</span>'">` : '<span class="product-thumb placeholder">▤</span>';
      return `<tr><td><div class="product-cell">${thumb}<div><div class="product-name">${esc(product.name || 'Unnamed product')}</div><div class="product-id">ID ${esc(id ?? '—')}</div></div></div></td><td><span class="category-pill">${esc(product.category || 'Uncategorised')}</span></td><td class="price-cell">${money(product.price)}</td><td><span class="stock-pill ${stockClass}">${esc(stockLabel)}</span></td><td class="rating-cell"><span class="star">★</span>${Number(product.rating || 0).toFixed(1)} <span style="color:#a7acb5">(${Number(product.numOfReview || 0)})</span></td><td><div class="action-buttons"><button class="action-button" data-action="view" data-id="${esc(id)}" title="View details" aria-label="View ${esc(product.name)}">View</button><button class="action-button" data-action="edit" data-id="${esc(id)}" title="Edit product" aria-label="Edit ${esc(product.name)}">Edit</button><button class="action-button delete" data-action="delete" data-id="${esc(id)}" title="Delete product" aria-label="Delete ${esc(product.name)}">×</button></div></td></tr>`;
    }).join('');

    const filtered = state.stock ? list.length : state.total;
    $('#result-count').textContent = `Showing ${list.length ? state.page * PAGE_SIZE + 1 : 0}–${state.page * PAGE_SIZE + list.length} of ${filtered} product${filtered === 1 ? '' : 's'}`;
    $('#page-label').textContent = `Page ${state.page + 1}`;
    ui.prev.disabled = state.page <= 0;
    ui.next.disabled = (state.page + 1) * PAGE_SIZE >= state.total || state.query.trim().match(/^\d+$/);
    $('#nav-count').textContent = state.total > 99 ? '99+' : state.total;
  }

  function updateMetrics(products, partial) {
    if (partial) {
      $('#metric-products').textContent = '—';
      $('#metric-units').textContent = '—';
      $('#metric-value').textContent = '—';
      $('#metric-low').textContent = '—';
      return;
    }
    const units = products.reduce((sum, product) => sum + Number(product.stock || 0), 0);
    const value = products.reduce((sum, product) => sum + Number(product.stock || 0) * Number(product.price || 0), 0);
    const low = products.filter((product) => Number(product.stock || 0) <= 5).length;
    $('#metric-products').textContent = state.total.toLocaleString('en-IN');
    $('#metric-units').textContent = units.toLocaleString('en-IN');
    $('#metric-value').textContent = money(value);
    $('#metric-low').textContent = String(low);
  }

  function fillCategoryOptions(products) {
    const current = state.category;
    const categories = [...new Set(products.map((product) => product.category).filter(Boolean))].sort((a, b) => a.localeCompare(b));
    ui.category.innerHTML = '<option value="">All categories</option>' + categories.map((category) => `<option value="${esc(category)}">${esc(category)}</option>`).join('');
    ui.category.value = categories.includes(current) ? current : '';
  }

  async function refreshSummary() {
    try {
      const catalogue = normalizeArray(await request('/api/products/search?rating=0'));
      fillCategoryOptions(catalogue);
      updateMetrics(catalogue, false);
    } catch { /* The product table remains usable if the optional summary request fails. */ }
  }

  function openForm(product = null) {
    ui.form.reset();
    ui.formMessage.textContent = '';
    $('#product-id').value = product ? productId(product) : '';
    $('#form-title').textContent = product ? 'Edit product' : 'Add a product';
    $('#form-eyebrow').textContent = product ? `EDIT PRODUCT · ID ${productId(product)}` : 'NEW PRODUCT';
    $('#form-subtitle').textContent = product ? 'Update the details for this inventory item.' : 'Fill in the details to add to your inventory.';
    $('#save-button').textContent = product ? 'Save changes' : 'Save product';
    if (product) {
      $('#product-name').value = product.name || '';
      $('#product-category').value = product.category || '';
      $('#product-seller').value = product.seller || '';
      $('#product-price').value = product.price ?? '';
      $('#product-stock').value = product.stock ?? '';
      $('#product-description').value = product.description || '';
      $('#product-image').value = imageUrl(product);
    }
    ui.dialog.showModal();
  }

  async function getProduct(id) {
    let local = state.products.find((product) => String(productId(product)) === String(id));
    // Detail endpoint gives the entity even when the current table row came from a DTO.
    try { local = await request(`/api/products/${encodeURIComponent(id)}`); }
    catch { if (!local) throw new Error('Could not load this product. Try refreshing the inventory.'); }
    return local;
  }

  async function viewProduct(id) {
    try {
      const product = await getProduct(id);
      const image = imageUrl(product);
      $('#detail-content').innerHTML = `<div class="detail-top"><div><p class="eyebrow">PRODUCT DETAILS · ID ${esc(productId(product))}</p><h2>Inventory item</h2></div><button class="icon-button close-detail" type="button" aria-label="Close">×</button></div><div class="detail-hero">${image ? `<img src="${esc(image)}" alt="" onerror="this.style.visibility='hidden'">` : '<span class="product-thumb placeholder" style="width:65px;height:65px">▤</span>'}<div><div class="product-name">${esc(product.name || 'Unnamed product')}</div><div class="product-id">${esc(product.category || 'Uncategorised')}</div></div></div><div class="detail-grid"><div class="detail-field"><small>PRICE</small><strong>${money(product.price)}</strong></div><div class="detail-field"><small>STOCK</small><strong>${Number(product.stock || 0).toLocaleString('en-IN')} units</strong></div><div class="detail-field"><small>SELLER</small><strong>${esc(product.seller || '—')}</strong></div><div class="detail-field"><small>RATING</small><strong><span class="star">★</span>${Number(product.rating || 0).toFixed(1)} · ${Number(product.numOfReview || 0)} reviews</strong></div></div><p class="detail-description">${esc(product.description || 'No description provided.')}</p>`;
      ui.detail.showModal();
    } catch (error) { toast(error.message, 'error'); }
  }

  async function deleteProduct(id) {
    const product = state.products.find((item) => String(productId(item)) === String(id));
    if (!window.confirm(`Delete “${product?.name || `product ${id}`}”? This cannot be undone.`)) return;
    try {
      const result = await request(`/api/products/delete?productId=${encodeURIComponent(id)}`, { method: 'DELETE' });
      toast(typeof result === 'string' ? result : 'Product deleted.', 'success');
      if (state.products.length === 1 && state.page > 0) state.page -= 1;
      await Promise.all([loadProducts(), refreshSummary()]);
    } catch (error) { toast(error.message, 'error'); }
  }

  ui.form.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (!ui.form.reportValidity()) return;
    const id = $('#product-id').value;
    const image = $('#product-image').value.trim();
    const payload = {
      name: $('#product-name').value.trim(), category: $('#product-category').value.trim(), seller: $('#product-seller').value.trim(),
      price: Number($('#product-price').value), stock: Number($('#product-stock').value), description: $('#product-description').value.trim(),
      images: image ? [{ url: image }] : []
    };
    if (id) payload.productID = Number(id);
    ui.save.disabled = true;
    ui.save.textContent = id ? 'Saving…' : 'Adding…';
    ui.formMessage.textContent = '';
    try {
      const result = id
        ? await request('/api/products/update', { method: 'PATCH', body: JSON.stringify(payload) })
        : await request('/api/products/add', { method: 'POST', body: JSON.stringify(payload) });
      ui.dialog.close();
      toast(id ? 'Product updated successfully.' : `Product added${result?.id ? ` · ID ${result.id}` : ''}.`, 'success');
      state.query = '';
      ui.search.value = '';
      state.page = id ? state.page : 0;
      await Promise.all([loadProducts(), refreshSummary()]);
    } catch (error) {
      ui.formMessage.textContent = error.message;
    } finally {
      ui.save.disabled = false;
      ui.save.textContent = id ? 'Save changes' : 'Save product';
    }
  });

  $('#products-body').addEventListener('click', (event) => {
    const button = event.target.closest('[data-action]');
    if (!button) return;
    const { action, id } = button.dataset;
    if (action === 'view') viewProduct(id);
    if (action === 'edit') {
      getProduct(id).then(openForm).catch((error) => toast(error.message, 'error'));
    }
    if (action === 'delete') deleteProduct(id);
  });
  $('#add-top-button').addEventListener('click', () => openForm());
  document.querySelectorAll('.close-dialog').forEach((button) => button.addEventListener('click', () => ui.dialog.close()));
  $('#detail-content').addEventListener('click', (event) => { if (event.target.closest('.close-detail')) ui.detail.close(); });
  ui.search.addEventListener('input', () => {
    window.clearTimeout(state.searchTimer);
    state.searchTimer = window.setTimeout(() => { state.query = ui.search.value; state.page = 0; loadProducts(); }, 280);
  });
  ui.search.addEventListener('keydown', (event) => { if (event.key === 'Enter') { window.clearTimeout(state.searchTimer); state.query = ui.search.value; state.page = 0; loadProducts(); } });
  ui.category.addEventListener('change', () => { state.category = ui.category.value; state.page = 0; loadProducts(); });
  ui.stock.addEventListener('change', () => { state.stock = ui.stock.value; renderProducts(); });
  ui.prev.addEventListener('click', () => { if (state.page > 0) { state.page--; loadProducts(); } });
  ui.next.addEventListener('click', () => { if ((state.page + 1) * PAGE_SIZE < state.total) { state.page++; loadProducts(); } });
  $('#refresh-button').addEventListener('click', () => Promise.all([loadProducts(), refreshSummary()]));
  document.querySelectorAll('.nav-item').forEach((item) => item.addEventListener('click', (event) => {
    if (item.hash === '#add-product') { event.preventDefault(); openForm(); }
    document.querySelectorAll('.nav-item').forEach((nav) => nav.classList.remove('active'));
    item.classList.add('active');
  }));

  Promise.all([loadProducts(), refreshSummary()]);
})();
