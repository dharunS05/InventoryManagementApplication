(() => {
  'use strict';
  const auth = window.EMART_AUTH_CONFIG || {};
  const API_BASE = (window.EMART_API_BASE || window.location.origin).replace(/\/$/, '');
  const roles = {
    ADMIN: { title:'Administrator', page:'admin.html' },
    MANAGER: { title:'Manager', page:'manager.html' },
    STOCKHANDLER: { title:'Stock handler', page:'stock-handler.html' },
    STOCK_HANDLER: { title:'Stock handler', page:'stock-handler.html' },
    CUSTOMER: { title:'Customer', page:'shop.html' }
  };
  function normalizeRole(role) {
    const normalized = String(role || '').trim().toUpperCase().replace(/[ -]/g, '_');
    return normalized.startsWith('ROLE_') ? normalized.slice(5) : normalized;
  }
  function destinationFor(role) { return roles[normalizeRole(role)]?.page || 'login.html'; }
  function previewRole() {
    const params = new URLSearchParams(location.search);
    if (params.get('preview') !== '1') return null;
    const pageRole = document.body.dataset.role;
    return pageRole || null;
  }
  async function currentUser() {
    if (!auth.sessionUrl) return null;
    try {
      const response = await fetch(auth.sessionUrl, { credentials:'include', headers:{ Accept:'application/json' } });
      if (!response.ok) return null;
      const payload = await response.json();
      return payload.user || payload;
    } catch { return null; }
  }
  async function guard(requiredRole) {
    const preview = previewRole();
    if (preview) {
      return { ok:true, preview:true, user:{ name:`${preview[0].toUpperCase()}${preview.slice(1)} preview`, role:preview } };
    }
    if (!auth.sessionUrl) return { ok:false, reason:'auth-not-configured' };
    const user = await currentUser();
    if (!user) return { ok:false, reason:'signed-out' };
    const role = normalizeRole(user.role || user.authorities?.[0]);
    const allowed = Array.isArray(requiredRole) ? requiredRole.map(normalizeRole) : [normalizeRole(requiredRole)];
    if (allowed.length && !allowed.includes(role)) return { ok:false, reason:'wrong-role' };
    return { ok:true, preview:false, user:{ ...user, role } };
  }
  async function request(path, options = {}) {
    let response;
    try {
      response = await fetch(`${API_BASE}${path}`, {
        ...options,
        credentials:'include',
        headers:{ Accept:'application/json, text/plain, */*', ...(options.body ? {'Content-Type':'application/json'} : {}), ...options.headers }
      });
    } catch { throw new Error('Could not connect to EMart. Check that the application is running.'); }
    const raw = await response.text(); let data = raw;
    try { data = raw ? JSON.parse(raw) : null; } catch { /* Plain-text API responses are supported. */ }
    if (!response.ok) throw new Error(data && typeof data === 'object' ? data.detail || data.message || data.title || `Request failed (${response.status})` : data || `Request failed (${response.status})`);
    return data;
  }
  async function allProducts() {
    const products = []; let page = 0; let total = Infinity;
    while (products.length < total && page < 1000) {
      const result = await request(`/api/products?page=${page}&size=100`);
      const rows = Array.isArray(result?.products) ? result.products : Array.isArray(result) ? result : [];
      total = Number(result?.noOfProducts ?? rows.length); products.push(...rows);
      if (!rows.length) break;
      page++;
    }
    return products;
  }
  function escapeHtml(value) { return String(value ?? '').replace(/[&<>"']/g, (c) => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])); }
  function money(value) { return new Intl.NumberFormat('en-IN',{style:'currency',currency:'INR',maximumFractionDigits:2}).format(Number(value) || 0); }
  function rolePage(role) { return destinationFor(role); }
  window.EMartPortal = { guard, request, allProducts, escapeHtml, money, rolePage, normalizeRole, authConfig:auth };
})();
