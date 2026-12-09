/* BR-04: explicit consent is required for every save of the account holder's health profile. */
(function () {
    'use strict';
    var consent = document.getElementById('consentGiven');
    if (!consent || !consent.form) return;
    var form = consent.form;
    var buttons = form.querySelectorAll('.btn-save-changes');
    consent.required = true;
    consent.checked = false;
    function update() {
        buttons.forEach(function (button) {
            button.disabled = !consent.checked;
        });
    }
    consent.addEventListener('change', update);
    form.addEventListener('submit', function (event) {
        if (!consent.checked) {
            event.preventDefault();
            consent.reportValidity();
            consent.focus();
        }
    });
    form.addEventListener('reset', function () { window.setTimeout(update, 0); });
    window.addEventListener('pageshow', function () {
        // Require a fresh choice when entering, reloading or restoring this page.
        consent.checked = false;
        update();
    });
    update();
})();
