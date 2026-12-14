(() => {
  'use strict';
  const form = document.querySelector('#signup-form'); const message = document.querySelector('#signup-message'); const button = document.querySelector('#create-account');
  form.addEventListener('submit', async (event) => {
    event.preventDefault(); message.className = 'auth-message'; message.textContent = '';
    const endpoint = window.EMART_AUTH_CONFIG?.signupUrl;
    if (!endpoint) { message.classList.add('info'); message.textContent = 'Account creation is a frontend preview until your customer registration endpoint is configured.'; return; }
    button.disabled = true; button.textContent = 'Creating account…';
    try {
      const response = await fetch(endpoint, { method:'POST', credentials:'include', headers:{'Content-Type':'application/json',Accept:'application/json'}, body:JSON.stringify({name:document.querySelector('#name').value.trim(),email:document.querySelector('#email').value.trim(),password:document.querySelector('#password').value}) });
      const payload = await response.json().catch(() => ({}));
      if (!response.ok) throw new Error(payload.detail || payload.message || 'Could not create your account.');
      message.className = 'auth-message info'; message.textContent = 'Your account is ready. Continue to sign in.'; form.reset();
      setTimeout(() => { location.href = 'login.html'; }, 800);
    } catch (error) { message.textContent = error.message; }
    finally { button.disabled = false; button.innerHTML = 'Create account <span>→</span>'; }
  });
})();
