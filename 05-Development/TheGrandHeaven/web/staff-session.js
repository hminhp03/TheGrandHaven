(function () {
  'use strict';
  var body = document.body;
  if (!body.classList.contains('staff-operations-page')) return;
  var contextPath = body.getAttribute('data-context-path') || '';
  var controls = body.querySelector('[class^="header-controls-"]');
  if (!controls || controls.querySelector('.staff-logout-form')) return;

  controls.querySelectorAll('a[href*="/auth/login"]').forEach(function (link) {
    var wrapper = link.closest('p');
    if (wrapper) wrapper.remove(); else link.remove();
  });

  var form = document.createElement('form');
  form.className = 'staff-logout-form';
  form.method = 'post';
  form.action = contextPath + '/auth/logout';
  var button = document.createElement('button');
  button.type = 'submit';
  button.className = 'staff-logout-button';
  button.textContent = 'Logout';
  form.appendChild(button);
  controls.appendChild(form);
}());
