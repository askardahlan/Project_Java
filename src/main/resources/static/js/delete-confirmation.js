(() => {
    if (window.deleteConfirmationInitialized) return;
    window.deleteConfirmationInitialized = true;

    const modals = [...document.querySelectorAll('#global-delete-confirmation')];
    const modal = modals.shift();
    if (!modal) return;
    modals.forEach(duplicate => duplicate.remove());
    document.body.appendChild(modal);

    let pendingForm = null;
    let pendingSubmitter = null;
    let pendingLink = null;
    let lastFocused = null;
    let allowSubmit = false;

    const close = () => {
        modal.hidden = true;
        pendingForm = null;
        pendingSubmitter = null;
        pendingLink = null;
        lastFocused?.focus();
    };

    document.addEventListener('submit', event => {
        const form = event.target.closest('form[data-confirm-delete], form[action*="/delete"]');
        if (!form || allowSubmit) {
            allowSubmit = false;
            return;
        }
        event.preventDefault();
        pendingForm = form;
        pendingSubmitter = event.submitter || null;
        lastFocused = document.activeElement;
        modal.hidden = false;
        modal.querySelector('[data-delete-confirm-yes]').focus();
    });

    document.addEventListener('click', event => {
        const link = event.target.closest('a[data-confirm-delete], a[href*="/delete"]');
        if (!link) return;
        event.preventDefault();
        pendingLink = link.href;
        lastFocused = document.activeElement;
        modal.hidden = false;
        modal.querySelector('[data-delete-confirm-yes]').focus();
    });

    modal.querySelector('[data-delete-confirm-yes]').addEventListener('click', () => {
        if (pendingForm) {
            allowSubmit = true;
            if (pendingSubmitter) pendingForm.requestSubmit(pendingSubmitter);
            else pendingForm.requestSubmit();
            allowSubmit = false;
        } else if (pendingLink) {
            window.location.assign(pendingLink);
        }
        modal.hidden = true;
    });

    modal.querySelector('[data-delete-confirm-no]').addEventListener('click', close);
    document.addEventListener('keydown', event => {
        if (event.key === 'Escape' && !modal.hidden) close();
    });
})();
