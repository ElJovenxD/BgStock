import { login } from '../auth/auth.js';

export function renderLogin(container, onSuccess) {
  container.innerHTML = `
    <div class="login-page">
      <section class="login-visual">
        <div class="login-brand">
          <span class="brand-mark">B</span>
          <div>
            <strong class="d-block">BGStock</strong>
            <span class="text-white-50 small">Ballenas Galeanas</span>
          </div>
        </div>

        <div class="login-visual-copy">
          <span class="login-kicker"><i class="bi bi-shield-lock"></i> Acceso interno</span>
          <h1>El inventario,<br />bajo control.</h1>
          <p>
            Consulta existencias, registra movimientos y mantén los catálogos de
            BGStock actualizados desde un solo lugar.
          </p>
          <div class="login-benefits">
            <div class="login-benefit">
              <i class="bi bi-box-seam"></i>
              <span>Control claro de productos, stock mínimo y agotados.</span>
            </div>
            <div class="login-benefit">
              <i class="bi bi-arrow-left-right"></i>
              <span>Entradas, salidas y ajustes registrados con trazabilidad.</span>
            </div>
            <div class="login-benefit">
              <i class="bi bi-people"></i>
              <span>Accesos diferenciados para administración y operación.</span>
            </div>
          </div>
        </div>

        <div class="login-visual-footer">Sistema interno de inventarios · BGStock</div>
      </section>

      <section class="login-panel">
        <div class="login-card">
          <div class="d-flex align-items-center gap-2 mb-4">
            <span class="brand-mark small">B</span>
            <div>
              <div class="fw-bold">BGStock</div>
              <div class="small text-muted-soft">Panel administrativo</div>
            </div>
          </div>

          <h2>Iniciar sesión</h2>
          <p class="text-muted-soft mb-4">Ingresa con tu cuenta autorizada.</p>

          <div class="alert login-alert d-none" id="login-error" role="alert"></div>

          <form id="login-form" novalidate>
            <div class="mb-3">
              <label class="form-label" for="correo">Correo electrónico</label>
              <div class="input-group">
                <span class="input-group-text"><i class="bi bi-envelope"></i></span>
                <input
                  class="form-control"
                  id="correo"
                  name="correo"
                  type="email"
                  autocomplete="username"
                  placeholder="nombre@ballenasgaleanas.com"
                  required
                />
              </div>
            </div>

            <div class="mb-4">
              <label class="form-label" for="contrasena">Contraseña</label>
              <div class="input-group">
                <span class="input-group-text"><i class="bi bi-lock"></i></span>
                <input
                  class="form-control"
                  id="contrasena"
                  name="contrasena"
                  type="password"
                  autocomplete="current-password"
                  placeholder="Tu contraseña"
                  required
                />
                <button class="btn btn-outline-secondary" type="button" id="toggle-password" aria-label="Mostrar contraseña">
                  <i class="bi bi-eye"></i>
                </button>
              </div>
            </div>

            <button class="btn btn-brand w-100 py-2" type="submit" id="login-submit">
              <i class="bi bi-box-arrow-in-right me-2"></i>Acceder a BGStock
            </button>
          </form>

          <p class="login-footnote mt-4 mb-0">
            El acceso es exclusivo para personal autorizado. No hay registro público.
          </p>
        </div>
      </section>
    </div>
  `;

  const form = container.querySelector('#login-form');
  const errorBox = container.querySelector('#login-error');
  const submitButton = container.querySelector('#login-submit');
  const passwordInput = container.querySelector('#contrasena');
  const togglePassword = container.querySelector('#toggle-password');

  const showError = (message) => {
    errorBox.textContent = message;
    errorBox.classList.remove('d-none');
  };

  const clearError = () => {
    errorBox.textContent = '';
    errorBox.classList.add('d-none');
  };

  togglePassword.addEventListener('click', () => {
    const isPassword = passwordInput.type === 'password';
    passwordInput.type = isPassword ? 'text' : 'password';
    togglePassword.innerHTML = isPassword
      ? '<i class="bi bi-eye-slash"></i>'
      : '<i class="bi bi-eye"></i>';
    togglePassword.setAttribute(
      'aria-label',
      isPassword ? 'Ocultar contraseña' : 'Mostrar contraseña'
    );
  });

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    clearError();

    if (!form.reportValidity()) {
      return;
    }

    const data = new FormData(form);
    const correo = String(data.get('correo') || '').trim();
    const contrasena = String(data.get('contrasena') || '');

    submitButton.disabled = true;
    submitButton.innerHTML =
      '<span class="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>Validando acceso';

    try {
      const user = await login(correo, contrasena);
      onSuccess(user);
    } catch (error) {
      showError(error?.message || 'No se pudo iniciar sesión.');
    } finally {
      submitButton.disabled = false;
      submitButton.innerHTML =
        '<i class="bi bi-box-arrow-in-right me-2"></i>Acceder a BGStock';
    }
  });
}
