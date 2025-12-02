// /js/app-auth.js

function getStoredUser() {
  try {
    const raw = localStorage.getItem('user');
    if (!raw) return null;
    return JSON.parse(raw);
  } catch (e) {
    console.error('Error leyendo user de localStorage', e);
    return null;
  }
}

function getUserOrRedirect(expectedRole) {
  const user = getStoredUser();

  if (!user) {
    console.warn('Sin usuario en localStorage, redirigiendo a login');
    window.location.replace('/index.html');
    return null;
  }

  if (expectedRole) {
    const rolUser = String(user.rol || '').toUpperCase().trim();
    const rolEsperado = String(expectedRole).toUpperCase().trim();

    if (rolUser !== rolEsperado) {
      console.warn('Rol no coincide. Esperado:', rolEsperado, 'pero es:', rolUser);
      window.location.replace('/index.html');
      return null;
    }
  }

  return user;
}

function logout() {
  localStorage.removeItem('user');
  window.location.replace('/index.html');
}