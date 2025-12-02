document.getElementById('loginForm').addEventListener('submit', onSubmitLogin);

async function onSubmitLogin(e) {
  e.preventDefault();

  const dniInput  = document.getElementById('dni');
  const passInput = document.getElementById('password');
  const msg = document.getElementById('msg');
  const btn = document.querySelector('#loginForm button[type="submit"]');

  const documento = (dniInput?.value || '').trim();
  const password  = (passInput?.value || '').trim();

  msg.textContent = '';

  // Validación rápida de DNI
  if (!/^\d{8}$/.test(documento)) {
    msg.textContent = 'Ingresa un DNI válido de 8 dígitos.';
    dniInput?.focus();
    return;
  }

  // Validar que haya contraseña
  if (!password) {
    msg.textContent = 'Ingresa tu contraseña.';
    passInput?.focus();
    return;
  }

  const apiUrl = '/api/login';

  // UI: estado cargando
  if (btn) {
    btn.setAttribute('disabled', 'disabled');
    btn.setAttribute('data-prev-text', btn.textContent);
    btn.textContent = 'Ingresando…';
  }

  try {
    const res = await fetch(apiUrl, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      cache: 'no-store',
      credentials: 'same-origin',
      body: JSON.stringify({ documento, password })  // ⬅️ AHORA ENVÍA AMBOS
    });

    const raw = await res.text();
    let data = null;
    try { data = raw ? JSON.parse(raw) : null; } catch { /* puede venir HTML */ }

    if (!res.ok) {
      let detail =
        (data && (data.detail || data.message)) ||
        (res.status === 400 ? 'Solicitud inválida.' :
         res.status === 401 ? 'DNI o contraseña incorrectos.' :
         res.status === 403 ? 'Acceso denegado.' :
         res.status === 404 ? 'Servicio no encontrado.' :
         `Error del servidor (${res.status}).`);

      msg.textContent = detail;
      return;
    }

    if (!data || !data.rol) {
      msg.textContent = 'Respuesta inesperada del servidor.';
      console.error('Respuesta login sin rol:', data);
      return;
    }

    const rolUpper = String(data.rol).toUpperCase().trim();
    data.rol = rolUpper;
    localStorage.setItem('user', JSON.stringify(data));

    if (rolUpper === 'SUPERVISOR') {
      window.location.href = '/dashboard-supervisor.html';
    } else if (rolUpper === 'COLABORADOR') {
      window.location.href = '/dashboard-colaborador.html';
    } else {
      msg.textContent = 'Rol desconocido: ' + rolUpper;
    }

  } catch (err) {
    msg.textContent = 'Error de conexión con el servidor.';
    console.error(err);
  } finally {
    if (btn) {
      btn.textContent = btn.getAttribute('data-prev-text') || 'Ingresar';
      btn.removeAttribute('data-prev-text');
      btn.removeAttribute('disabled');
    }
  }
}
