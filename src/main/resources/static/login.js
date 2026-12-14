(() => {
  'use strict';
  const $ = (s) => document.querySelector(s);
  const form = $('#login-form'); let mode = 'staff';
  const next = new URLSearchParams(location.search).get('next');
  document.querySelectorAll('.auth-tab').forEach((tab) => tab.addEventListener('click', () => {
    document.querySelectorAll('.auth-tab').forEach((item) => { item.classList.toggle('active', item === tab); item.setAttribute('aria-selected', String(item === tab)); });
    mode = tab.dataset.mode;
    $('#email').placeholder = mode === 'customer' ? 'you@email.com' : 'you@company.com';
    $('#sign-in').innerHTML = mode === 'customer' ? 'Sign in to your account <span>→</span>' : 'Sign in <span>→</span>';
  }));
  $('#toggle-password').addEventListener('click', () => {
    const input = $('#password'); const showing = input.type === 'text'; input.type = showing ? 'password' : 'text'; $('#toggle-password').textContent = showing ? 'Show' : 'Hide';
  });
  $('#forgot-link').addEventListener('click', (event) => { event.preventDefault(); $('#auth-message').className = 'auth-message info'; $('#auth-message').textContent = window.EMART_AUTH_CONFIG?.resetUrl ? 'Password reset is available from your account recovery flow.' : 'Password recovery will be available when the authentication API is connected.'; });
  form.addEventListener('submit', async (event) => {
    event.preventDefault(); const config = window.EMART_AUTH_CONFIG || {}; const message = $('#auth-message'); const button = $('#sign-in'); message.className = 'auth-message'; message.textContent = '';
    if (!config.loginUrl) { message.classList.add('info'); message.textContent = 'Sign-in is a frontend preview until your authentication endpoint is configured. Use the workspace previews below.'; return; }
    button.disabled = true; button.textContent = 'Signing in…';
    try {
      const response = await fetch(config.loginUrl, { method:'POST', credentials:'include', headers:{'Content-Type':'application/json',Accept:'application/json'}, body:JSON.stringify({ email:$('#email').value.trim(), password:$('#password').value, rememberMe:$('#remember').checked, accountType:mode }) });
      const payload = await response.json().catch(() => ({}));
      if (!response.ok) throw new Error(payload.detail || payload.message || 'We could not sign you in. Check your details and try again.');
      const user = payload.user || payload; const role = String(user.role || user.authorities?.[0] || '').toUpperCase().replace(/[ -]/g,'_');
      const routes = {ADMIN:'admin.html',MANAGER:'manager.html',STOCKHANDLER:'stock-handler.html',STOCK_HANDLER:'stock-handler.html',CUSTOMER:'shop.html'};
      const destination = routes[role];
      if (!destination) throw new Error('Your account does not have a recognized workspace role.');
      location.href = next && /^[a-z0-9-]+\.html$/i.test(next) ? next : destination;
    } catch (error) { message.textContent = error.message; }
    finally { button.disabled = false; button.innerHTML = mode === 'customer' ? 'Sign in to your account <span>→</span>' : 'Sign in <span>→</span>'; }
  });
})();
