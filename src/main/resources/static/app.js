const $ = id => document.getElementById(id);
let products = [];

// stops text from the database being run as HTML
const safe = t => String(t).replace(/[&<>"']/g, c => '&#' + c.charCodeAt(0) + ';');

function toast(message) {
  const box = document.createElement('div');
  box.className = 'toast';
  box.textContent = message;
  document.body.appendChild(box);
  setTimeout(() => box.remove(), 2000);
}

const sendJson = (url, data) => fetch(url, {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify(data)
});

async function register(event) {
  event.preventDefault();
  const res = await sendJson('/api/register', {
    name: $('name').value, email: $('email').value,
    password: $('password').value, phone: $('phone').value
  });
  if (res.ok) location.href = 'login.html';
  else toast(await res.text());
}

async function login(event) {
  event.preventDefault();
  const res = await sendJson('/api/login', { email: $('email').value, password: $('password').value });
  if (res.ok) location.href = 'menu.html';
  else toast(await res.text());
}

async function logout() {
  await fetch('/api/logout', { method: 'POST' });
  location.href = 'login.html';
}

async function loadMenu() {
  products = await (await fetch('/api/menu')).json();
  showMenu();
}

function showMenu() {
  const word = $('search').value.toLowerCase();
  const list = products.filter(p => p.name.toLowerCase().includes(word));
  $('menu').innerHTML = list.map(p => `
    <article class="card">
      <div class="photo"><img src="${safe(p.imageUrl)}" alt="${safe(p.name)}" onerror="this.replaceWith('🍽️')"></div>
      <div class="info">
        <h3>${safe(p.name)}</h3>
        <span class="price">Rs. ${p.price}</span>
        <button onclick="addToCart(${p.id})">Add to cart</button>
      </div>
    </article>`).join('') || '<p>No snacks found.</p>';
}

async function addToCart(id) {
  const res = await fetch('/api/cart/add/' + id, { method: 'POST' });
  if (!res.ok) return toast('Could not add item');
  toast('Added to cart');
  loadCart();
}

async function loadCart() {
  const cart = await (await fetch('/api/cart')).json();
  if ($('count')) $('count').textContent = cart.items.reduce((sum, i) => sum + i.quantity, 0);
  if (!$('items')) return;
  $('items').innerHTML = cart.items.map(i => `
    <div class="row">
      <span>${safe(i.name)} × ${i.quantity}</span>
      <strong>Rs. ${i.price * i.quantity}</strong>
      <button class="small" onclick="removeItem(${i.id})">Remove</button>
    </div>`).join('') || '<p class="muted">Your cart is empty.</p>';
  $('total').textContent = 'Total: Rs. ' + cart.total;
  $('order').hidden = cart.items.length === 0;
}

async function removeItem(id) {
  await fetch('/api/cart/remove/' + id, { method: 'DELETE' });
  loadCart();
}

async function orderNow() {
  const res = await fetch('/api/orders/place', { method: 'POST' });
  if (!res.ok) return toast(await res.text());
  const order = await res.json();
  location.href = `success.html?id=${order.orderId}&total=${order.total}`;
}

// run the right code for the page that is open
if ($('menu')) loadMenu();
if ($('count')) loadCart();
if ($('summary')) {
  const q = new URLSearchParams(location.search);
  $('summary').textContent = `Order #${q.get('id')} · Total: Rs. ${q.get('total')}`;
}
