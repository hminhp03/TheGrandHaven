/* Progressive, native same-origin navigation. No HTML router, prefetch or response cache. */
(function () {
  'use strict';
  if (window.__siteMotionInstalled) return;
  window.__siteMotionInstalled = true;
  var root = document.documentElement;
  var script = document.currentScript;
  var ctx = new URL(script.src).pathname.split('/assets/js/')[0];
  function initialLanguage() {
    var u = new URL(location.href), value = u.searchParams.get('lang') || u.searchParams.get('language');
    if (!value) {
      var cookie = document.cookie.match(/(?:^|;\s*)(?:lang|gh_lang)=([^;]+)/);
      value = cookie ? decodeURIComponent(cookie[1]) : root.lang;
    }
    return /^vi/i.test(value || '') ? 'vi' : 'en';
  }
  function guest(input) {
    try {
      var url = new URL(input, location.href), path = url.pathname.slice(ctx.length);
      return window.top === window.self && url.origin === location.origin && url.pathname.startsWith(ctx + '/')
        && !/^\/(admin|reception|housekeeping|checkout)(\/|$)/.test(path)
        && !/^\/fnb\/chef(\/|$)/.test(path) && !/^\/spa\/(therapist|reception)(\/|$)/.test(path);
    } catch (ignored) { return false; }
  }
  window.addEventListener('pageswap', function (event) {
    var to = event.activation && event.activation.entry;
    if (event.viewTransition && (!guest(location.href) || !to || !guest(to.url))) event.viewTransition.skipTransition();
  });
  window.addEventListener('pagereveal', function (event) {
    if (!guest(location.href)) { if (event.viewTransition) event.viewTransition.skipTransition(); return; }

    // Avoid a second entry animation beneath the browser's document transition.
    if (event.viewTransition) root.setAttribute('data-gh-nav', 'fade');
  });
  if (!guest(location.href)) return;
  window.GH_SITE_MOTION = true;
  root.dataset.ghInitialLang = initialLanguage();
  root.lang = root.dataset.ghInitialLang;
  root.classList.add('gh-site-motion');

  function reset() {
    root.classList.remove('gh-site-loading');
    document.querySelectorAll('form[data-site-pending]').forEach(function (form) { delete form.dataset.sitePending; });
  }
  window.addEventListener('pageshow', reset);
  window.addEventListener('pagehide', reset);
  document.addEventListener('click', function (event) {
    if (event.defaultPrevented || event.button !== 0 || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
    var link = event.target.closest('a[href]');
    if (!link || link.getAttribute('href').startsWith('#') || link.hasAttribute('download') || (link.target && link.target !== '_self')) return;
    var url;
    try { url = new URL(link.href, location.href); } catch (ignored) { return; }
    if (url.origin !== location.origin || !/^https?:$/.test(url.protocol)) return;
    if (url.pathname === location.pathname && url.search === location.search && url.hash) return;
    if (/\/(export|download)([/-]|$)/i.test(url.pathname)) return;
    setTimeout(function () { if (!event.defaultPrevented) root.classList.add('gh-site-loading'); }, 0);
  });
  document.addEventListener('submit', function (event) {
    var form = event.target, button = event.submitter;
    if (event.defaultPrevented || (form.target && form.target !== '_self') || (button && button.formTarget)) return;
    var action = new URL(button && button.getAttribute('formaction') || form.action || location.href, location.href);
    if (action.origin !== location.origin || /export|download/i.test(action.pathname)
        || /export|download/i.test(form.querySelector('[name="action"]')?.value || '')
        || /export|download/i.test(button && button.value || '')) return;
    // Keep native validation, CSRF, submitter values and file uploads intact.
    if (form.dataset.sitePending) { event.preventDefault(); return; }
    form.dataset.sitePending = 'true';
    setTimeout(function () {
      if (event.defaultPrevented) { delete form.dataset.sitePending; return; }
      root.classList.add('gh-site-loading');
    }, 0);
  });
})();
