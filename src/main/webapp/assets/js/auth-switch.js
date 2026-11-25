(() => {
    function initAuthSwitch() {
        const shell = document.getElementById('authSwitchShell');
        const toggle = document.getElementById('authModeToggle');
        if (!shell || !toggle) return;

        function setMode(mode) {
            const register = mode === 'register';
            toggle.checked = register;
            shell.classList.toggle('is-register', register);
            shell.setAttribute('data-auth-state', register ? 'register' : 'login');

            window.setTimeout(function () {
                const selector = register
                    ? '.auth-register-view input'
                    : '.auth-login-view input';
                const target = shell.querySelector(selector);
                if (target) target.focus();
            }, 360);
        }

        shell.querySelectorAll('[data-auth-show]').forEach(function (button) {
            button.addEventListener('click', function () {
                setMode(button.getAttribute('data-auth-show'));
            });
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initAuthSwitch);
    } else {
        initAuthSwitch();
    }
})();
