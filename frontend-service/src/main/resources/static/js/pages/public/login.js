/**
 * DonaTrack - Login Interaction & Validation
 * Provee accesibilidad mejorada (show/hide password, live validation y loading state).
 */
document.addEventListener('DOMContentLoaded', () => {
    const loginForm = document.getElementById('login-form');
    const usernameInput = document.getElementById('login-username');
    const passwordInput = document.getElementById('login-password');
    const togglePasswordBtn = document.getElementById('toggle-password');
    const submitBtn = document.getElementById('btn-submit-login');
    const usernameError = document.getElementById('username-error');
    const passwordError = document.getElementById('password-error');
    const clientAlert = document.getElementById('login-client-error');
    const clientAlertText = document.getElementById('login-client-error-text');
    const serverAlert = document.getElementById('login-server-error');

    if (serverAlert && usernameInput) {
        usernameInput.focus();
    }


    // ---------------------------------------------------------
    // 1. Mostrar / Ocultar Contraseña
    // ---------------------------------------------------------
    if (togglePasswordBtn && passwordInput) {
        togglePasswordBtn.addEventListener('click', () => {
            const isPassword = passwordInput.type === 'password';
            passwordInput.type = isPassword ? 'text' : 'password';


            const eyeIcon = togglePasswordBtn.querySelector('.icon-eye');
            const eyeOffIcon = togglePasswordBtn.querySelector('.icon-eye-off');


            if (eyeIcon && eyeOffIcon) {
                eyeIcon.classList.toggle('is-hidden', isPassword);
                eyeOffIcon.classList.toggle('is-hidden', !isPassword);
            }


            const nuevoEstado = isPassword ? 'true' : 'false';
            const nuevoLabel = isPassword ? 'Ocultar contraseña' : 'Mostrar contraseña';
            togglePasswordBtn.setAttribute('aria-pressed', nuevoEstado);
            togglePasswordBtn.setAttribute('aria-label', nuevoLabel);


            // Mantener foco en el input para comodidad del usuario
            passwordInput.focus();
        });
    }


    // ---------------------------------------------------------
    // 2. Validación de campos y accesibilidad
    // ---------------------------------------------------------
    function validarUsername(username) {
        if (!username || username.trim().length === 0) {
            return 'El usuario es obligatorio';
        }
        if (username.trim().length < 3) {
            return 'El usuario debe contener al menos 3 caracteres';
        }
        return '';
    }


    function validarPassword(pass) {
        if (!pass || pass.trim().length === 0) {
            return 'La contraseña es requerida';
        }
        return '';
    }


    function mostrarError(input, errorElement, mensaje) {
        if (!input) return;
        const wrapper = input.closest('.input-wrapper');
        if (wrapper) wrapper.classList.add('has-error');
        input.setAttribute('aria-invalid', 'true');


        if (errorElement) {
            errorElement.textContent = mensaje;
            errorElement.classList.remove('is-hidden');
        }
    }


    function limpiarError(input, errorElement) {
        if (!input) return;
        const wrapper = input.closest('.input-wrapper');
        if (wrapper) wrapper.classList.remove('has-error');
        input.removeAttribute('aria-invalid');


        if (errorElement) {
            errorElement.textContent = '';
            errorElement.classList.add('is-hidden');
        }
    }


    // Limpiar errores al tipear y validar al perder el foco
    if (usernameInput) {
        usernameInput.addEventListener('input', () => {
            limpiarError(usernameInput, usernameError);
            ocultarAlertaGeneral();
        });
        usernameInput.addEventListener('blur', () => {
            if (usernameInput.value.trim().length > 0) {
                const error = validarUsername(usernameInput.value);
                if (error) mostrarError(usernameInput, usernameError, error);
            }
        });
    }


    if (passwordInput) {
        passwordInput.addEventListener('input', () => {
            limpiarError(passwordInput, passwordError);
            ocultarAlertaGeneral();
        });
        passwordInput.addEventListener('blur', () => {
            if (passwordInput.value.trim().length > 0) {
                const error = validarPassword(passwordInput.value);
                if (error) mostrarError(passwordInput, passwordError, error);
            }
        });
    }


    function ocultarAlertaGeneral() {
        if (clientAlert) {
            clientAlert.classList.add('is-hidden');
            if (clientAlertText) clientAlertText.textContent = '';
        }
        if (serverAlert) {
            serverAlert.classList.add('is-hidden');
        }
    }


    // ---------------------------------------------------------
    // 3. Manejo de Submit y estado de carga
    // ---------------------------------------------------------
    if (loginForm) {
        loginForm.addEventListener('submit', (e) => {
            let hayErrores = false;


            // Validación de usuario
            const errorUsernameMsg = validarUsername(usernameInput ? usernameInput.value : '');
            if (errorUsernameMsg) {
                mostrarError(usernameInput, usernameError, errorUsernameMsg);
                hayErrores = true;
            }


            // Validación de contraseña
            const errorPassMsg = validarPassword(passwordInput ? passwordInput.value : '');
            if (errorPassMsg) {
                mostrarError(passwordInput, passwordError, errorPassMsg);
                hayErrores = true;
            }


            if (hayErrores) {
                e.preventDefault();
                if (errorUsernameMsg && usernameInput) {
                    usernameInput.focus();
                } else if (errorPassMsg && passwordInput) {
                    passwordInput.focus();
                }
                return;
            }


            // Activar estado de carga para evitar doble envío
            if (submitBtn) {
                submitBtn.disabled = true;
                submitBtn.classList.add('btn-loading');
                const textSpan = submitBtn.querySelector('.btn-text');
                const spinner = submitBtn.querySelector('.btn-spinner');
                const icon = submitBtn.querySelector('.btn-submit-icon, .btn-icon');


                if (textSpan) textSpan.textContent = 'Ingresando...';
                if (spinner) spinner.classList.remove('is-hidden');
                if (icon) icon.classList.add('is-hidden');
            }
        });
    }
});
