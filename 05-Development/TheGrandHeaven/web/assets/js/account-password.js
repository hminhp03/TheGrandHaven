/** Live guidance for account password changes; the service independently enforces every rule. */
(function () {
  'use strict';
  function init() {
    var password = document.getElementById('newPass');
    var confirmation = document.getElementById('confirmPass');
    if (!password || !confirmation) return;
    function translate(message) { return window.GH_I18N ? window.GH_I18N.text(message) : message; }
    function update() {
      var value = password.value;
      var rules = {
        length: value.length >= 8 && value.length <= 32,
        upper: /[A-Z]/.test(value), lower: /[a-z]/.test(value),
        special: /[0-9]/.test(value) && /[^A-Za-z0-9]/.test(value)
      };
      document.querySelectorAll('[data-password-rule]').forEach(function (item) {
        item.classList.toggle('is-valid', !!value && rules[item.dataset.passwordRule]);
        item.classList.toggle('is-invalid', !!value && !rules[item.dataset.passwordRule]);
      });
      var valid = Object.keys(rules).every(function (key) { return rules[key]; });
      password.setCustomValidity(value && !valid ? translate('New password must contain 8–32 characters, including at least one uppercase letter, one lowercase letter, one digit and one special character.') : '');
      confirmation.setCustomValidity(confirmation.value && confirmation.value !== value
        ? translate('Confirmation password does not match.') : '');
    }
    password.addEventListener('input', update);
    confirmation.addEventListener('input', update);
    document.addEventListener('gh:langchange', update);
    password.form.addEventListener('submit', function (event) {
      update();
      if (!password.validity.valid || !confirmation.validity.valid) {
        event.preventDefault();
        (!password.validity.valid ? password : confirmation).reportValidity();
      }
    });
    update();
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
  else init();
})();
