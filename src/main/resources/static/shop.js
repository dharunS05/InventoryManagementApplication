(() => {
  'use strict';
  const API = (window.EMART_API_BASE || window.location.origin).replace(/\/$/, '');
  const $ = (selector) => document.querySelector(selector);
  const state = { products: [], category: '', query: '', cart: readCart() };

  function readCart() { try { return JSON.parse(localStorage.getItem('stockroom-cart') || '[]').filter((line) => line && line.id != null && Number(line.quantity) > 0); } catch { return []; } }
  function saveCart() { localStorage.setItem('stockroom-cart', JSON.stringify(state.cart)); }
  function escapeHtml(value) { return String(value ?? '').replace(/[&<>"']/g, (c) => ({ '&':'&amp;', '<':'&lt;', '>':'&gt;', '"':'&quot;', "'":'&#39;' })[c]); }
  function productId(product) { return product?.id ?? product?.productId ?? product?.productID; }
  function productImage(product) { const image = product?.images?.[0]; return typeof image === 'string' ? image : image?.url || image?.publicId || ''; }
  function safeImage(url) {
    if (!url) return '';
    try { const parsed = new URL(url, window.location.origin); return ['http:', 'https:'].includes(parsed.protocol) ? parsed.href : ''; } catch { return ''; }
  }
  function money(amount) { return new Intl.NumberFormat('en-IN', { style:'currency', currency:'INR', maximumFractionDigits:2 }).format(Number(amount) || 0); }
  async function api(path, options = {}) {
    let response;
    try { response = await fetch(`${API}${path}`, { ...options, headers: { Accept:'application/json, text/plain, */*', ...(options.body ? {'Content-Type':'application/json'} : {}), ...options.headers } }); }
    catch { throw new Error('Could not connect to EMart. Check that the backend is running.'); }
    const raw = await response.text(); let data = raw;
    try { data = raw ? JSON.parse(raw) : null; } catch { /* plain text response */ }
    if (!response.ok) throw new Error(data && typeof data === 'object' ? (data.detail || data.message || data.title || `Request failed (${response.status})`) : (data || `Request failed (${response.status})`));
    return data;
  }
  function toast(message, error = false) {
    const element = document.createElement('div'); element.className = `toast${error ? ' error' : ' success'}`; element.textContent = message; $('#shop-toast').append(element); setTimeout(() => element.remove(), 4000);
  }
  function setLoading(message) { $('#shop-grid').innerHTML = `<div class="shop-loading"><span class="loader"></span>${escapeHtml(message)}</div>`; }

  function drawProducts() {
    const search = state.query.trim().toLocaleLowerCase();
    const list = state.products.filter((product) => (!state.category || product.category === state.category) && (!search || `${product.name || ''} ${product.category || ''} ${product.description || ''}`.toLocaleLowerCase().includes(search)));
    $('#catalogue-caption').textContent = `${list.length} ${list.length === 1 ? 'product' : 'products'} in the collection.`;
    if (!list.length) {
      const emptyMessage = state.products.length
        ? 'Nothing here just yet. Try another search or collection.'
        : 'No products have been added yet. Add products in Inventory and they will appear here.';
      $('#shop-grid').innerHTML = `<div class="shop-empty">${escapeHtml(emptyMessage)}</div>`;
      return;
    }
    $('#shop-grid').innerHTML = list.map((product) => {
      const id = productId(product); const stock = Number(product.stock || 0); const image = safeImage(productImage(product));
      const cartQty = state.cart.find((line) => String(line.id) === String(id))?.quantity || 0;
      const stockClass = stock <= 0 ? 'out' : stock <= 5 ? 'low' : '';
      const stockText = stock <= 0 ? 'Currently unavailable' : stock <= 5 ? `Only ${stock} left` : 'Ready to ship';
      const imgTag = image ? `<img class="shop-image" src="${escapeHtml(image)}" alt="${escapeHtml(product.name)}" loading="lazy" onerror="this.hidden=true;this.nextElementSibling.hidden=false"><div class="shop-placeholder" hidden>✧</div>` : '<div class="shop-placeholder">✧</div>';
      return `<article class="shop-card"><div class="shop-image-wrap">${imgTag}<span class="shop-badge">${escapeHtml(product.category || 'EMart find')}</span></div><div class="shop-card-info"><div class="shop-category">${escapeHtml(product.seller || 'STOCKROOM PICK')}</div><div class="shop-product-name" title="${escapeHtml(product.name)}">${escapeHtml(product.name || 'Unnamed product')}</div><div class="shop-description">${escapeHtml(product.description || 'A new find from the EMart collection.')}</div><div class="shop-price-row"><span class="shop-price">${money(product.price)}</span><span class="shop-rating"><b>★</b> ${Number(product.rating || 0).toFixed(1)}</span></div></div><div class="shop-card-actions"><span class="stock-caption ${stockClass}">${stockText}</span><button class="add-button" data-add="${escapeHtml(id)}" ${stock <= cartQty ? 'disabled' : ''}>${cartQty ? `In bag · ${cartQty}` : 'Add to bag ＋'}</button></div></article>`;
    }).join('');
  }

  function drawCart() {
    const validCart = state.cart.filter((line) => state.products.some((p) => String(productId(p)) === String(line.id)));
    if (validCart.length !== state.cart.length) { state.cart = validCart; saveCart(); }
    const count = state.cart.reduce((sum, line) => sum + line.quantity, 0);
    $('#cart-count').textContent = String(count); $('#cart-title-count').textContent = `(${count})`;
    const enriched = state.cart.map((line) => ({ line, product: state.products.find((p) => String(productId(p)) === String(line.id)) })).filter(({ product }) => product);
    const subtotal = enriched.reduce((sum, { line, product }) => sum + Number(product.price || 0) * line.quantity, 0);
    $('#cart-subtotal').textContent = money(subtotal); $('#checkout-button').disabled = !count;
    if (!enriched.length) { $('#cart-items').innerHTML = '<div class="cart-empty">Your bag is waiting for a good find.<br>Browse the collection and add something you love.</div>'; }
    else $('#cart-items').innerHTML = enriched.map(({ line, product }) => {
      const image = safeImage(productImage(product));
      const thumb = image ? `<img class="cart-line-image" src="${escapeHtml(image)}" alt="" onerror="this.hidden=true">` : '<span class="cart-line-image shop-placeholder">✧</span>';
      return `<div class="cart-line">${thumb}<div><div class="cart-line-name">${escapeHtml(product.name)}</div><div class="cart-line-price">${money(product.price)} each</div><div class="cart-qty"><button data-qty="-1" data-id="${escapeHtml(line.id)}" aria-label="Decrease quantity">−</button><span>${line.quantity}</span><button data-qty="1" data-id="${escapeHtml(line.id)}" aria-label="Increase quantity" ${line.quantity >= Number(product.stock || 0) ? 'disabled' : ''}>＋</button><button class="cart-remove" data-remove="${escapeHtml(line.id)}">Remove</button></div></div><span class="cart-line-total">${money(Number(product.price || 0) * line.quantity)}</span></div>`;
    }).join('');
    drawProducts();
  }

  function openCart(open) {
    $('#cart-drawer').classList.toggle('open', open); $('#cart-shade').classList.toggle('open', open);
    $('#cart-drawer').setAttribute('aria-hidden', String(!open)); document.body.classList.toggle('cart-open', open);
  }

  async function loadProducts() {
    setLoading('Loading the collection…');
    try {
      const products = [];
      let page = 0;
      let total = Infinity;
      while (products.length < total && page < 1000) {
        const response = await api(`/api/products?page=${page}&size=100`);
        const pageProducts = Array.isArray(response?.products) ? response.products : Array.isArray(response) ? response : [];
        total = Number(response?.noOfProducts ?? pageProducts.length);
        products.push(...pageProducts);
        if (!pageProducts.length) break;
        page++;
      }
      state.products = products;
      const categories = [...new Set(state.products.map((p) => p.category).filter(Boolean))].sort((a,b) => a.localeCompare(b));
      $('#shop-category').innerHTML = '<option value="">All collections</option>' + categories.map((category) => `<option value="${escapeHtml(category)}">${escapeHtml(category)}</option>`).join('');
      $('#collection-tags').innerHTML = ['All', ...categories].map((category, index) => `<button class="collection-tag${index === 0 ? ' active' : ''}" data-category="${index === 0 ? '' : escapeHtml(category)}">${escapeHtml(category)}</button>`).join('');
      drawCart();
    } catch (error) { $('#shop-grid').innerHTML = `<div class="shop-empty">${escapeHtml(error.message)}<br><br><button class="button button-secondary" id="retry-products">Try again</button></div>`; }
  }

  $('#shop-grid').addEventListener('click', (event) => {
    if (event.target.closest('#retry-products')) { loadProducts(); return; }
    const button = event.target.closest('[data-add]'); if (!button) return;
    const id = button.dataset.add; const product = state.products.find((p) => String(productId(p)) === String(id));
    if (!product) return;
    const existing = state.cart.find((line) => String(line.id) === String(id));
    if ((existing?.quantity || 0) >= Number(product.stock || 0)) { toast('There are no more units available for this product.', true); return; }
    existing ? existing.quantity++ : state.cart.push({ id, quantity:1 }); saveCart(); drawCart();
  });
  $('#collection-tags').addEventListener('click', (event) => { const button = event.target.closest('[data-category]'); if (!button) return; state.category = button.dataset.category; $('#shop-category').value = state.category; document.querySelectorAll('.collection-tag').forEach((el) => el.classList.toggle('active', el === button)); drawProducts(); });
  $('#shop-category').addEventListener('change', () => { state.category = $('#shop-category').value; document.querySelectorAll('.collection-tag').forEach((el) => el.classList.toggle('active', el.dataset.category === state.category)); drawProducts(); });
  $('#shop-search').addEventListener('input', () => { state.query = $('#shop-search').value; drawProducts(); });
  $('#cart-items').addEventListener('click', (event) => {
    const remove = event.target.closest('[data-remove]');
    if (remove) state.cart = state.cart.filter((line) => String(line.id) !== String(remove.dataset.remove));
    const quantity = event.target.closest('[data-qty]');
    if (quantity) { const line = state.cart.find((item) => String(item.id) === String(quantity.dataset.id)); if (line) { line.quantity += Number(quantity.dataset.qty); if (line.quantity <= 0) state.cart = state.cart.filter((item) => item !== line); } }
    saveCart(); drawCart();
  });
  $('#cart-open').addEventListener('click', () => openCart(true)); $('#cart-close').addEventListener('click', () => openCart(false)); $('#cart-shade').addEventListener('click', () => openCart(false));
  $('#checkout-button').addEventListener('click', async () => {
    const message = $('#checkout-message'); const button = $('#checkout-button'); message.textContent = '';
    const lines = state.cart.map((line) => ({ productId:Number(line.id), quantity:Number(line.quantity) }));
    if (!lines.length) return;
    button.disabled = true; button.textContent = 'Placing order…';
    try {
      const result = await api('/apis/orders/create', { method:'POST', body:JSON.stringify({ orderlist:lines }) });
      state.cart = []; saveCart(); drawCart(); openCart(false);
      $('#success-reference').textContent = result?.referenceId || 'Reference unavailable';
      if (result?.referenceId) localStorage.setItem('stockroom-last-order', result.referenceId);
      $('#success-copy').textContent = `${result?.status || 'Pending'} · ${money(result?.totalAmount)} total. Your order has been sent to EMart.`;
      $('#order-success').showModal();
    } catch (error) { message.textContent = error.message; toast(error.message, true); }
    finally { button.disabled = state.cart.length === 0; button.innerHTML = 'Place order <span>→</span>'; }
  });
  $('#success-close').addEventListener('click', () => $('#order-success').close()); $('#success-shop').addEventListener('click', () => $('#order-success').close());
  $('#success-orders').addEventListener('click', () => { window.location.href = 'my-orders.html'; });
  document.addEventListener('keydown', (event) => { if (event.key === 'Escape') openCart(false); });
  loadProducts();
})();
