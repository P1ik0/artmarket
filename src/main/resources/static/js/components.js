import Auth from './auth.js';
import API from './api.js';

export function renderStars(rating) {
  const full = Math.floor(rating || 0);
  const half = (rating - full) >= 0.5;
  let html = '';
  for (let i = 0; i < 5; i++) {
    if (i < full) html += '<span class="star filled">★</span>';
    else if (i === full && half) html += '<span class="star half">★</span>';
    else html += '<span class="star empty">★</span>';
  }
  return `<span class="stars">${html}</span>`;
}

export function renderStatusBadge(status) {
  const labels = {
    PENDING: 'Pending', ACCEPTED: 'Accepted', DECLINED: 'Declined',
    IN_PROGRESS: 'In Progress', WAITING_REVIEW: 'In Review',
    COMPLETED: 'Completed', CANCELLED: 'Cancelled'
  };
  return `<span class="badge badge-${status}">${labels[status] || status}</span>`;
}

export function renderArtistCard(artist) {
  const stars = renderStars(artist.avgRating);
  const price = artist.minPrice ? `from ${artist.minPrice}` : 'price on request';
  const slotsTotal = artist.commissionSlotsTotal || 5;
  const slotsUsed = artist.commissionSlotsUsed || 0;
  const slotsOpen = Math.max(0, slotsTotal - slotsUsed);
  const slotPct = Math.min(100, Math.round((slotsUsed / slotsTotal) * 100));
  const openBadge = artist.openForCommissions
    ? '<span class="open-badge">✓ Open</span>'
    : '<span class="closed-badge">✗ Closed</span>';
  const avatar = artist.avatarUrl
    ? `<img src="${artist.avatarUrl}" alt="${escHtml(artist.displayName)}" class="card-avatar">`
    : `<div class="card-avatar-placeholder">${(artist.displayName || '?')[0].toUpperCase()}</div>`;
  const banner = artist.bannerUrl
    ? `<img src="${artist.bannerUrl}" class="card-banner-img" alt=""/>`
    : '';

  return `
    <div class="artist-card" onclick="location.href='/artist.html?id=${artist.id}'">
      <div class="card-banner">
        ${banner}
        <div class="card-avatar-wrap">${avatar}</div>
        <div class="card-top-right">
          ${openBadge}
          <button class="fav-btn" data-artist-id="${artist.id}" title="Add to favourites" onclick="event.stopPropagation()">♡</button>
        </div>
      </div>
      <div class="card-body">
        <h3 class="card-name">${escHtml(artist.displayName)}</h3>
        <div class="card-rating">${stars} <span class="rating-num">${(artist.avgRating || 0).toFixed(1)}</span></div>
        <div class="card-orders">${artist.totalOrders} orders</div>
        <div class="card-price">${price}</div>
      </div>
      <div class="slot-bar-wrap">
        <div class="slot-bar-label">
          <span>Slots</span>
          <span>${slotsOpen}/${slotsTotal} open</span>
        </div>
        <div class="slot-bar"><div class="slot-bar-fill" style="width:${slotPct}%"></div></div>
      </div>
      <div class="card-footer">
        <a href="/artist.html?id=${artist.id}" class="btn btn-primary btn-sm" onclick="event.stopPropagation()">View Profile</a>
      </div>
    </div>`;
}

export function renderOrderCard(order) {
  return `
    <div class="order-card">
      <div class="order-card-header">
        <span class="order-service">${escHtml(order.serviceName || 'Order #' + order.id)}</span>
        ${renderStatusBadge(order.status)}
      </div>
      <div class="order-card-body">
        <div class="order-meta">
          <span>💰 ${order.totalPrice || order.price} ${order.currency || ''}</span>
          <span>📅 ${formatDate(order.createdAt)}</span>
        </div>
      </div>
      <div class="order-card-footer">
        <a href="/order-detail.html?id=${order.id}" class="btn btn-secondary btn-sm">View Details</a>
      </div>
    </div>`;
}

export function showToast(message, type = 'info') {
  let container = document.getElementById('toast-container');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toast-container';
    document.body.appendChild(container);
  }
  const toast = document.createElement('div');
  toast.className = `toast toast-${type}`;
  toast.textContent = message;
  container.appendChild(toast);
  setTimeout(() => toast.classList.add('show'), 10);
  setTimeout(() => {
    toast.classList.remove('show');
    setTimeout(() => toast.remove(), 300);
  }, 4000);
}

export function showModal(title, content, onConfirm) {
  let overlay = document.getElementById('modal-overlay');
  if (!overlay) {
    overlay = document.createElement('div');
    overlay.id = 'modal-overlay';
    overlay.innerHTML = `
      <div class="modal-box">
        <div class="modal-header">
          <h3 id="modal-title"></h3>
          <button class="modal-close" id="modal-close-btn">✕</button>
        </div>
        <div class="modal-body" id="modal-body"></div>
        <div class="modal-footer" id="modal-footer"></div>
      </div>`;
    document.body.appendChild(overlay);
  }
  document.getElementById('modal-title').textContent = title;
  document.getElementById('modal-body').innerHTML = content;
  const footer = document.getElementById('modal-footer');
  footer.innerHTML = '';
  if (onConfirm) {
    const btn = document.createElement('button');
    btn.className = 'btn btn-primary';
    btn.textContent = 'Confirm';
    btn.onclick = () => { onConfirm(); closeModal(); };
    footer.appendChild(btn);
  }
  const closeBtn = document.createElement('button');
  closeBtn.className = 'btn btn-secondary';
  closeBtn.textContent = 'Close';
  closeBtn.onclick = closeModal;
  footer.appendChild(closeBtn);
  document.getElementById('modal-close-btn').onclick = closeModal;
  overlay.classList.add('active');
}

export function closeModal() {
  const overlay = document.getElementById('modal-overlay');
  if (overlay) overlay.classList.remove('active');
}

export function showSkeleton(container, count = 3) {
  container.innerHTML = Array.from({ length: count })
    .map(() => `<div class="skeleton-card"><div class="skeleton-line"></div><div class="skeleton-line short"></div><div class="skeleton-line"></div></div>`)
    .join('');
}

function escHtml(str) {
  return (str || '').replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
}

function formatDate(iso) {
  if (!iso) return '';
  return new Date(iso).toLocaleDateString('en-GB', { day: '2-digit', month: 'short', year: 'numeric' });
}

function formatNotifTime(iso) {
  if (!iso) return '';
  const d = new Date(iso);
  const diff = Date.now() - d.getTime();
  if (diff < 60000) return 'Just now';
  if (diff < 3600000) return Math.floor(diff / 60000) + 'm ago';
  if (diff < 86400000) return Math.floor(diff / 3600000) + 'h ago';
  return d.toLocaleDateString('en-GB', { day: '2-digit', month: 'short' });
}

async function loadNotificationsIntoPanel(list) {
  try {
    const notifications = await API.get('/notifications');
    if (!notifications.length) {
      list.innerHTML = '<p style="color:var(--muted);padding:16px;text-align:center;font-size:.875rem">No notifications yet.</p>';
      return;
    }
    list.innerHTML = notifications.map(n => `
      <div class="notif-item ${n.read ? '' : 'unread'}" data-id="${n.id}" data-link="${n.link || ''}">
        <div class="notif-msg">${escHtml(n.message)}</div>
        <div class="notif-time">${formatNotifTime(n.createdAt)}</div>
      </div>`).join('');
    list.querySelectorAll('.notif-item').forEach(item => {
      item.addEventListener('click', async e => {
        e.stopPropagation();
        try { await API.put('/notifications/' + item.dataset.id + '/read'); } catch {}
        item.classList.remove('unread');
        const link = item.dataset.link;
        if (link) location.href = link;
      });
    });
    const unread = notifications.filter(n => !n.read).length;
    const badge = document.getElementById('notif-badge');
    if (badge) {
      badge.textContent = unread;
      badge.style.display = unread > 0 ? 'inline' : 'none';
    }
  } catch {
    list.innerHTML = '<p style="color:var(--muted);padding:16px;text-align:center;font-size:.875rem">Failed to load.</p>';
  }
}

export function renderNavbar(container) {
  const user = Auth.getUser();
  const loggedIn = Auth.isLoggedIn();
  const isClient = user?.role === 'CLIENT';
  const isArtist = user?.role === 'ARTIST';
  container.innerHTML = `
    <nav class="navbar">
      <div class="nav-container">
        <a href="/index.html" class="nav-logo">🎨 ArtMarket</a>
        <div class="nav-links">
          <a href="/index.html">Browse</a>
          ${isClient ? `<a href="/orders.html">My Orders</a>` : ''}
          ${isClient ? `<a href="/orders.html#favorites">Favourites</a>` : ''}
          ${isArtist ? `<a href="/dashboard.html">Dashboard</a>` : ''}
          ${isArtist ? `<a href="/orders.html">Orders</a>` : ''}
          ${!loggedIn ? `<a href="/index.html#how-it-works">How It Works</a>` : ''}
        </div>
        <div class="nav-right">
          ${loggedIn ? `
            <div class="notif-anchor">
              <button class="notif-btn" id="notif-btn" title="Notifications">
                🔔 <span class="notif-badge" id="notif-badge" style="display:none">0</span>
              </button>
            </div>
            <div class="user-dropdown">
              <button class="user-btn">${user?.email?.split('@')[0] || 'Account'} ▾</button>
              <div class="dropdown-menu">
                ${isClient ? `<a href="/orders.html">My Orders</a><a href="/orders.html#favorites">Favourites</a>` : ''}
                ${isArtist ? `<a href="/dashboard.html">Dashboard</a><a href="/orders.html">My Orders</a>` : ''}
                <a href="#" id="logout-link">Logout</a>
              </div>
            </div>
          ` : `
            <a href="/login.html" class="btn btn-secondary btn-sm">Login</a>
            <a href="/register.html" class="btn btn-primary btn-sm">Register</a>
          `}
        </div>
        <button class="hamburger" id="hamburger">☰</button>
      </div>
      <div class="mobile-menu" id="mobile-menu">
        <a href="/index.html">Browse</a>
        ${isClient ? `<a href="/orders.html">My Orders</a><a href="/orders.html#favorites">Favourites</a>` : ''}
        ${isArtist ? `<a href="/dashboard.html">Dashboard</a><a href="/orders.html">Orders</a>` : ''}
        ${!loggedIn ? `<a href="/index.html#how-it-works">How It Works</a>` : ''}
        ${loggedIn ? `<a href="#" id="mobile-logout">Logout</a>` : `<a href="/login.html">Login</a><a href="/register.html">Register</a>`}
      </div>
    </nav>`;

  document.getElementById('hamburger')?.addEventListener('click', () => {
    document.getElementById('mobile-menu')?.classList.toggle('open');
  });
  document.getElementById('logout-link')?.addEventListener('click', e => { e.preventDefault(); Auth.logout(); });
  document.getElementById('mobile-logout')?.addEventListener('click', e => { e.preventDefault(); Auth.logout(); });

  const userBtn = container.querySelector('.user-btn');
  const userDropdown = container.querySelector('.user-dropdown');
  if (userBtn && userDropdown) {
    userBtn.addEventListener('click', e => {
      e.stopPropagation();
      userDropdown.classList.toggle('open');
    });
    if (!document.__navDropdownInit) {
      document.__navDropdownInit = true;
      document.addEventListener('click', () => {
        document.querySelectorAll('.user-dropdown').forEach(d => d.classList.remove('open'));
      });
    }
  }

  // Notification bell
  const notifBtn = document.getElementById('notif-btn');
  const notifAnchor = container.querySelector('.notif-anchor');
  if (notifBtn && notifAnchor) {
    // Load unread count on mount
    API.get('/notifications/unread-count').then(data => {
      const badge = document.getElementById('notif-badge');
      if (badge && data?.count > 0) {
        badge.textContent = data.count;
        badge.style.display = 'inline';
      }
    }).catch(() => {});

    notifBtn.addEventListener('click', e => {
      e.stopPropagation();
      let panel = document.getElementById('notif-panel');
      if (!panel) {
        panel = document.createElement('div');
        panel.id = 'notif-panel';
        panel.className = 'notif-panel';
        panel.innerHTML = `
          <div class="notif-panel-header">
            <span style="font-weight:700;font-size:.9rem">Notifications</span>
            <button class="btn btn-sm btn-secondary notif-mark-all" style="padding:3px 10px;font-size:.75rem">Mark all read</button>
          </div>
          <div class="notif-list" id="notif-list">
            <p style="color:var(--muted);padding:16px;text-align:center;font-size:.875rem">Loading…</p>
          </div>`;
        notifAnchor.appendChild(panel);

        panel.querySelector('.notif-mark-all').addEventListener('click', async ev => {
          ev.stopPropagation();
          try {
            await API.put('/notifications/read-all');
            const badge = document.getElementById('notif-badge');
            if (badge) { badge.style.display = 'none'; badge.textContent = '0'; }
            panel.querySelectorAll('.notif-item').forEach(i => i.classList.remove('unread'));
          } catch {}
        });

        if (!document.__notifCloseInit) {
          document.__notifCloseInit = true;
          document.addEventListener('click', e => {
            const p = document.getElementById('notif-panel');
            if (p && !notifAnchor.contains(e.target)) p.classList.remove('open');
          });
        }
      }

      const wasOpen = panel.classList.contains('open');
      panel.classList.toggle('open');
      if (!wasOpen) {
        loadNotificationsIntoPanel(panel.querySelector('.notif-list') || document.getElementById('notif-list'));
      }
    });
  }
}
