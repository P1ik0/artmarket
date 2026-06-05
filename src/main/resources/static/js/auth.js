const Auth = {
  getToken() {
    return localStorage.getItem('jwt_token');
  },

  getUser() {
    try {
      return JSON.parse(localStorage.getItem('user'));
    } catch {
      return null;
    }
  },

  isLoggedIn() {
    return !!this.getToken();
  },

  isArtist() {
    return this.getUser()?.role === 'ARTIST';
  },

  isClient() {
    return this.getUser()?.role === 'CLIENT';
  },

  saveAuth(data) {
    localStorage.setItem('jwt_token', data.token);
    localStorage.setItem('user', JSON.stringify({
      email: data.email,
      role: data.role,
      userId: data.userId,
      artistProfileId: data.artistProfileId
    }));
  },

  logout() {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('user');
    window.location.href = '/login.html';
  },

  redirectIfNotLoggedIn(requiredRole) {
    if (!this.isLoggedIn()) {
      window.location.href = '/login.html';
      return false;
    }
    if (requiredRole && this.getUser()?.role !== requiredRole) {
      window.location.href = '/index.html';
      return false;
    }
    return true;
  }
};

export default Auth;
