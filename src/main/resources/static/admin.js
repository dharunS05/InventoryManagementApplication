(() => {
  'use strict';
  const portal = window.EMartPortal; const $ = (s) => document.querySelector(s);
  const money = portal.money, esc = portal.escapeHtml;
  function dateLabel() { $('#today').textContent = new Intl.DateTimeFormat(undefined,{weekday:'short',month:'short',day:'numeric'}).format(new Date()); }
  function toast(message, error = false) { const el=document.createElement('div');el.className=`toast${error?' error':''}`;el.textContent=message;$('#admin-toasts').append(el);setTimeout(()=>el.remove(),4000); }
  function gate(reason) { $('#access-gate').hidden=false; $('#access-gate').innerHTML=`<div class="gate-card"><span class="brand-symbol light">S</span><p class="overline">ADMIN WORKSPACE</p><h1>Sign in to continue</h1><p>${reason==='auth-not-configured'?'Connect your session endpoint in auth-config.js, or open this screen from the preview links on the sign-in page.':'This account does not have administrator access.'}</p><a class="btn btn-primary" href="login.html">Go to sign in →</a></div>`; }
  function orderRow(order) { const status=String(order.status||'PENDING').toLowerCase();const count=(order.orderlist||[]).reduce((n,i)=>n+Number(i.quantity||0),0);return `<tr><td><span class="table-strong">${esc(order.referenceId||'—')}</span></td><td>${count} unit${count===1?'':'s'}<span class="table-small">${(order.orderlist||[]).length} product line${(order.orderlist||[]).length===1?'':'s'}</span></td><td><span class="status ${esc(status)}">${esc(status)}</span></td><td class="table-strong">${money(order.totalAmount??order.TotalAmount)}</td></tr>`; }
  async function start() {
    const access=await portal.guard('ADMIN');if(!access.ok){gate(access.reason);return;}
    $('#workspace').hidden=false; $('#preview-banner').hidden=!access.preview;dateLabel();
    const name=access.user.name||access.user.fullName||'Administrator';$('#side-name').textContent=name;$('#user-name').textContent=name;$('#greeting-name').textContent=name.split(' ')[0];$('#side-avatar').textContent=$('#user-avatar').textContent=name.trim().charAt(0).toUpperCase();
    try {
      const [products,orders]=await Promise.all([portal.allProducts(),portal.request('/apis/orders')]);
      $('#a-products').textContent=products.length.toLocaleString('en-IN');$('#a-units').textContent=products.reduce((n,p)=>n+Number(p.stock||0),0).toLocaleString('en-IN');
      $('#a-orders').textContent=orders.length.toLocaleString('en-IN');$('#a-value').textContent=money(orders.reduce((n,o)=>n+Number(o.totalAmount??o.TotalAmount??0),0));
      $('#admin-orders').innerHTML=orders.length?orders.slice(0,5).map(orderRow).join(''):'<tr><td colspan="4"><div class="empty-state">No orders have been placed yet.</div></td></tr>';
    } catch(error) { toast(error.message,true); $('#admin-orders').innerHTML=`<tr><td colspan="4"><div class="empty-state">${esc(error.message)}</div></td></tr>`; }
  }
  document.querySelectorAll('[data-logout]').forEach(button=>button.addEventListener('click',async()=>{if(portal.authConfig.logoutUrl){try{await fetch(portal.authConfig.logoutUrl,{method:'POST',credentials:'include'});}catch{}}location.href='login.html';}));
  start();
})();
