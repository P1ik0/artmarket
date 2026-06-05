const API = {
  baseUrl: '/api',

  getHeaders() {
    const token = localStorage.getItem('jwt_token');
    const h = { 'Content-Type': 'application/json' };
    if (token) h['Authorization'] = 'Bearer ' + token;
    return h;
  },

  async _fetch(path, options = {}) {
    const res = await fetch(this.baseUrl + path, {
      headers: this.getHeaders(),
      ...options
    });
    if (res.status === 204) return null;
    const text = await res.text();
    const data = text ? JSON.parse(text) : null;
    if (!res.ok) {
      const msg = data?.message || data?.error || `HTTP ${res.status}`;
      throw new Error(msg);
    }
    return data;
  },

  get(path) { return this._fetch(path); },

  post(path, body) {
    return this._fetch(path, { method: 'POST', body: JSON.stringify(body) });
  },

  put(path, body) {
    return this._fetch(path, {
      method: 'PUT',
      body: body !== undefined ? JSON.stringify(body) : undefined
    });
  },

  delete(path) { return this._fetch(path, { method: 'DELETE' }); },

  async upload(path, formData) {
    const token = localStorage.getItem('jwt_token');
    const headers = {};
    if (token) headers['Authorization'] = 'Bearer ' + token;
    const res = await fetch(this.baseUrl + path, {
      method: 'POST',
      headers,
      body: formData
    });
    const text = await res.text();
    const data = text ? JSON.parse(text) : null;
    if (!res.ok) throw new Error(data?.message || `HTTP ${res.status}`);
    return data;
  }
};

export default API;
