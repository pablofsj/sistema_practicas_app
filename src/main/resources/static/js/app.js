(function () {
    'use strict';

    // Menú lateral en móvil.
    const body = document.body;
    document.querySelectorAll('[data-menu-toggle]').forEach(function (boton) {
        boton.addEventListener('click', function () {
            body.classList.add('menu-open');
        });
    });
    document.querySelectorAll('[data-menu-close]').forEach(function (boton) {
        boton.addEventListener('click', function () {
            body.classList.remove('menu-open');
        });
    });
    document.addEventListener('keydown', function (evento) {
        if (evento.key === 'Escape') {
            body.classList.remove('menu-open');
        }
    });

    // Filtros que se aplican al cambiar el select.
    document.querySelectorAll('[data-auto-submit]').forEach(function (select) {
        select.addEventListener('change', function () {
            if (select.form) {
                select.form.submit();
            }
        });
    });

    // Confirmación para acciones destructivas.
    document.querySelectorAll('[data-confirm]').forEach(function (formulario) {
        formulario.addEventListener('submit', function (evento) {
            if (!window.confirm(formulario.dataset.confirm)) {
                evento.preventDefault();
            }
        });
    });

    // La fecha de término no puede ser anterior a la de inicio.
    document.querySelectorAll('[data-form-fechas]').forEach(function (formulario) {
        const inicio = formulario.querySelector('[name="fechaInicio"]');
        const termino = formulario.querySelector('[name="fechaTermino"]');
        if (!inicio || !termino) {
            return;
        }
        function sincronizar() {
            if (inicio.value) {
                termino.min = inicio.value;
                if (termino.value && termino.value < inicio.value) {
                    termino.value = inicio.value;
                }
            }
        }
        inicio.addEventListener('change', sincronizar);
        sincronizar();
    });

    // Acceso rápido de demostración en el login.
    document.querySelectorAll('[data-demo-email]').forEach(function (elemento) {
        elemento.addEventListener('click', function () {
            const email = document.querySelector('#username');
            const password = document.querySelector('#password');
            if (email && password) {
                email.value = elemento.dataset.demoEmail;
                password.value = elemento.dataset.demoPassword;
                password.focus();
            }
        });
    });
})();
