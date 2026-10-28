(() => {
    'use strict';
    const triggers = document.querySelectorAll('.profile-menu-trigger');
    triggers.forEach((trigger) => {
        if (trigger.dataset.menuInitialized === 'true') return;
        trigger.dataset.menuInitialized = 'true';
        const wrapper = trigger.closest('.profile-menu');
        const panel = wrapper ? wrapper.querySelector('.profile-menu-panel') : null;
        if (!wrapper || !panel) return;
        function setOpen(open) {
            trigger.setAttribute('aria-expanded', open ? 'true' : 'false');
            panel.classList.toggle('is-open', open);
        }
        trigger.addEventListener('click', (e) => {
            e.stopPropagation();
            const isOpen = trigger.getAttribute('aria-expanded') === 'true';
            setOpen(!isOpen);
        });
        document.addEventListener('click', (e) => {
            if (trigger.getAttribute('aria-expanded') === 'true' && !wrapper.contains(e.target)) {
                setOpen(false);
            }
        });
        document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape' && trigger.getAttribute('aria-expanded') === 'true') {
                setOpen(false);
                trigger.focus();
            }
        });
    });
})();