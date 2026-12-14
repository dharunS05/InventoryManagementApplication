(() => {
  'use strict';
  const API = (window.EMART_API_BASE || window.location.origin).replace(/\/$/, '');
  const $ = (selector) => document.querySelector(selector);
  const state = { orders: [], filter: '' };
  function esc(value) { return String(value ?? '').replace(/[&<>"']/g, (c) => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])); }
  function money(amount) { return new Intl.NumberFormat('en-IN', {style:'currency',currency:'INR',maximumFractionDigits:2}).format(Number(amount) || 0); }
  function orderTotal(order) { return order.totalAmount ?? order.TotalAmount ?? 0; }
  function items(order) { return Array.isArray(order.orderlist) ? order.orderlist : []; }
  function image(item) { return item.image || item.url || ''; }
  async function api(path, options = {}) {
    let response; try { response = await fetch(`${API}${path}`, { ...options, headers:{Accept:'application/json, text/plain, */*', ...(options.body ? {'Content-Type':'application/json'} : {}), ...options.headers} }); }
    catch { throw new Error('Could not connect to EMart. Check that the backend is running.'); }
    const raw = await response.text(); let data = raw; try { data = raw ? JSON.parse(raw) : null; } catch { /* plain text */ }
    if (!response.ok) throw new Error(data && typeof data === 'object' ? data.detail || data.message || data.title || `Request failed (${response.status})` : data || `Request failed (${response.status})`);
    return data;
  }
  function toast(message, error = false) { const el = document.createElement('div'); el.className = `toast${error ? ' error' : ' success'}`; el.textContent = message; $('#orders-toast').append(el); setTimeout(() => el.remove(), 4000); }
  function setConnection(ok, message) { const el = $('.api-status'); el.classList.toggle('connected', ok); el.classList.toggle('disconnected', !ok); $('#connection-label').textContent = message; }
  function orderRef(order) { return order.referenceId || order.referenceID || 'Reference unavailable'; }
  function statusClass(status) { return String(status || 'pending').toLowerCase(); }

  function render() {
    const filtered = state.orders.filter((order) => !state.filter || String(order.status || 'PENDING').toUpperCase() === state.filter);
    $('#orders-count').textContent = `Showing ${filtered.length} of ${state.orders.length} order${state.orders.length === 1 ? '' : 's'}`;
    if (!filtered.length) {
      $('#orders-list').innerHTML = state.orders.length ? '<div class="order-empty"><strong>No orders in this status</strong>Choose another status filter.</div>' : '<div class="order-empty"><strong>No orders yet</strong>When a customer places an order in the storefront, it will appear here.<br><br><a href="shop.html">Open the storefront ↗</a></div>';
      return;
    }
    $('#orders-list').innerHTML = filtered.map((order) => {
      const list = items(order); const first = list[0]; const totalQuantity = list.reduce((sum, item) => sum + Number(item.quantity || 0), 0);
      const thumb = first?.image ? `<img src="${esc(first.image)}" alt="" onerror="this.hidden=true">` : '<span class="order-mini-placeholder">▤</span>';
      const status = String(order.status || 'PENDING').toUpperCase();
      const statusDisplay = `<span class="order-status ${esc(statusClass(status))}">${esc(status.toLowerCase())}</span>`;
      const statusControl = status === 'PENDING' ? `<select class="order-status-select" data-status="${esc(orderRef(order))}" aria-label="Update status for ${esc(orderRef(order))}"><option value="PENDING" selected>Pending</option><option value="COMPLETED">Mark completed</option><option value="REJECTED">Reject order</option><option value="CANCELLED">Cancel order</option></select>` : statusDisplay;
      return `<article class="order-record"><div><div class="order-reference">${esc(orderRef(order))}</div><div class="order-date-note">${list.length} product${list.length === 1 ? '' : 's'} · ${totalQuantity} unit${totalQuantity === 1 ? '' : 's'}</div></div><div class="order-items-preview">${thumb}<span class="order-items-text">${esc(first?.name || 'Order item')}${list.length > 1 ? ` + ${list.length - 1} more` : ''}<small>${first ? `${Number(first.quantity || 0)} × ${money(first.price)}` : ''}</small></span></div><strong class="order-total">${money(orderTotal(order))}</strong>${statusControl}<div class="order-actions"><button class="order-action" data-view="${esc(orderRef(order))}">Details</button><button class="order-action delete" data-delete="${esc(orderRef(order))}" aria-label="Delete order">Delete</button></div></article>`;
    }).join('');
  }
  function renderMetrics() {
    $('#orders-total').textContent = state.orders.length.toLocaleString('en-IN');
    $('#orders-pending').textContent = state.orders.filter((order) => String(order.status || 'PENDING').toUpperCase() === 'PENDING').length.toLocaleString('en-IN');
    $('#orders-completed').textContent = state.orders.filter((order) => String(order.status || '').toUpperCase() === 'COMPLETED').length.toLocaleString('en-IN');
    $('#orders-value').textContent = money(state.orders.reduce((sum, order) => sum + Number(orderTotal(order) || 0), 0));
  }
  async function loadOrders() {
    $('#orders-list').innerHTML = '<div class="table-state"><span class="loader"></span>Loading orders…</div>';
    try { const result = await api('/apis/orders'); state.orders = Array.isArray(result) ? result : []; setConnection(true, 'Connected to EMart API'); renderMetrics(); render(); }
    catch (error) { setConnection(false, 'Service unavailable'); $('#orders-list').innerHTML = `<div class="order-empty"><strong>Could not load orders</strong>${esc(error.message)}<br><br><button class="button button-secondary" id="retry-orders">Try again</button></div>`; $('#orders-count').textContent = 'Unable to load orders'; toast(error.message, true); }
  }
  async function updateStatus(ref, status) {
    if ((status === 'CANCELLED' || status === 'REJECTED') && !confirm(`${status === 'CANCELLED' ? 'Cancel' : 'Reject'} this order? The reserved stock will be returned to inventory.`)) { render(); return; }
    try { await api(`/apis/orders/${encodeURIComponent(ref)}/status`, {method:'PATCH',body:JSON.stringify({status})}); toast(`Order marked ${status.toLowerCase()}.`); await loadOrders(); }
    catch (error) { toast(error.message, true); await loadOrders(); }
  }
  async function deleteOrder(ref) {
    if (!confirm(`Permanently delete order ${ref}? Pending order stock will be returned to inventory.`)) return;
    try { await api(`/apis/orders/${encodeURIComponent(ref)}`, {method:'DELETE'}); toast('Order deleted.'); await loadOrders(); }
    catch (error) { toast(error.message, true); }
  }
  function showDetails(ref) {
    const order = state.orders.find((item) => orderRef(item) === ref); if (!order) return;
    const rows = items(order).map((item) => `<div class="order-detail-line">${item.image ? `<img src="${esc(item.image)}" alt="" onerror="this.hidden=true">` : '<span class="order-mini-placeholder">▤</span>'}<span><strong>${esc(item.name || `Product ${item.id || ''}`)}</strong><small>Quantity ${Number(item.quantity || 0)} · ${money(item.price)} each</small></span><span>${money(Number(item.price || 0) * Number(item.quantity || 0))}</span></div>`).join('');
    $('#order-detail-content').innerHTML = `<div class="order-detail-head"><div><p class="eyebrow">ORDER DETAILS</p><h2>${esc(ref)}</h2></div><button class="icon-button close-order-details" aria-label="Close">×</button></div><div class="order-detail-items">${rows || '<p>No item details returned by the API.</p>'}</div><div class="order-detail-totals"><div><span>Items total</span><strong>${money(order.totalItemPrice)}</strong></div><div><span>Tax</span><strong>${money(order.taxPrice)}</strong></div><div><span>Total · ${esc(String(order.status || 'pending').toLowerCase())}</span><strong>${money(orderTotal(order))}</strong></div></div>`;
    $('#order-details').showModal();
  }

  $('#orders-list').addEventListener('click', (event) => {
    if (event.target.closest('#retry-orders')) { loadOrders(); return; }
    const view = event.target.closest('[data-view]'); if (view) showDetails(view.dataset.view);
    const remove = event.target.closest('[data-delete]'); if (remove) deleteOrder(remove.dataset.delete);
  });
  $('#orders-list').addEventListener('change', (event) => { const select = event.target.closest('[data-status]'); if (select && select.value !== 'PENDING') updateStatus(select.dataset.status, select.value); });
  $('#orders-list').addEventListener('click', (event) => { if (event.target.closest('.order-status')) { /* status badge is informational */ } });
  $('#order-detail-content').addEventListener('click', (event) => { if (event.target.closest('.close-order-details')) $('#order-details').close(); });
  $('#status-filter').addEventListener('change', () => { state.filter = $('#status-filter').value; render(); });
  $('#orders-refresh').addEventListener('click', loadOrders); $('#orders-refresh-bottom').addEventListener('click', loadOrders);
  loadOrders();
})();
