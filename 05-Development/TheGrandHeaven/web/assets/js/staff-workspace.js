/* Keep each staff account's own authorised shell while staging fresh server-rendered pages. */
(function () {
  'use strict';
  if (window.top !== window.self || window.__staffWorkspace) return;
  var script = document.currentScript || document.querySelector('script[src*="staff-workspace.js"]');
  var ctx = new URL(script.src).pathname.split('/assets/js/')[0];
  var contentSelector = '.rc-content,.hk-content,.content-4140,.content-3795,.content-36,.content-3304,.content-3551,.fnb-content,.gh-staff-body';
  var content = document.querySelector(contentSelector);
  var side = document.querySelector('.reception-experience .sidebar,.hk-sidebar,[class^="staff-navigation-"],.gh-staff-side,.fnb-sidebar,.fnb-side');
  if (!content || !side || document.body.classList.contains('admin-operations-page')) return;
  window.__staffWorkspace = true;
  document.body.classList.add('staff-workspace-page');
  if (side.matches('.gh-staff-side,.hk-sidebar,[class^="staff-navigation-"]')) {
    side.classList.add('staff-sidebar-standard');
    var parts = {
      brand: '.gh-staff-brand,[class^="wordmark-"],.hk-brand',
      name: '.gh-staff-brand__name,.hk-brand-name,.text-4110,.text-3763,.text-4,.text-3272,.text-3519',
      sub: '.gh-staff-brand__sub,.hk-brand-sub,.text-4111,.text-3764,.text-5,.text-3273,.text-3520',
      label: '.gh-staff-label,.hk-workspace,[class^="workspace-"]',
      badge: '.gh-staff-badge',
      nav: '.gh-staff-nav,.hk-nav,[class^="navigation-links-"]',
      property: '.gh-staff-property,[class^="shift-context-"]',
      'property-label': '.gh-staff-property__label,.text-4126,.text-3781,.text-22,.text-3290,.text-3537',
      'property-name': '.gh-staff-property__name,.text-4127,.text-3782,.text-23,.text-3291,.text-3538',
      'property-meta': '.gh-staff-property__meta,.text-4128,.text-3783,.text-24,.text-3292,.text-3539',
      user: '.gh-staff-user,[class^="staff-profile-"]'
    };
    Object.keys(parts).forEach(function (part) {
      var element = side.querySelector(parts[part]);
      if (element) element.setAttribute('data-sidebar-part', part);
    });
  }
  var current = null, pending = null, host = null, sequence = 0, refreshTimer;
  function css(doc, file) {
    if (doc.querySelector('link[data-staff-style="' + file + '"]')) return;
    var link = doc.createElement('link'); link.rel = 'stylesheet'; link.dataset.staffStyle = file;
    link.href = ctx + '/assets/css/' + file + '?v=20261104-heading-cascade-7'; doc.head.appendChild(link);
  }
  css(document, 'staff-workspace.css');
  function allowed(input) {
    var u = new URL(input, location.href), path = u.pathname.slice(ctx.length);
    if (u.origin !== location.origin || !u.pathname.startsWith(ctx + '/')) return null;
    if (!/^\/(reception|housekeeping|checkout)(\/|$)/.test(path)
        && !/^\/fnb\/chef(\/|$)/.test(path) && !/^\/spa\/therapist(\/|$)/.test(path)
        && !/^\/spa\/session(\/|$)/.test(path) && !/^\/spa-services(?:\/detail)?$/.test(path)
        && !/^\/admin\/(report|revenue-dashboard)$/.test(path)) return null;
    if (/export|download/i.test(path)) return null;
    return u;
  }
  function place() {
    if (!host) return;
    var box = content.getBoundingClientRect();
    var topbar = document.querySelector('.rc-topbar,.hk-topbar,[class^="top-bar-"],.fnb-topbar,.gh-staff-top');
    var top = topbar ? topbar.getBoundingClientRect().bottom : Math.max(0, box.top);
    host.style.left = Math.max(0, box.left) + 'px'; host.style.top = Math.max(0, top) + 'px';
  }
  function busy(value) {
    host.classList.toggle('is-busy', value); host.setAttribute('aria-busy', String(value));
    if (current) current.inert = value;
    content.inert = value || !!current;
    host.querySelector('[role="status"]').hidden = true;
  }
  function cancel() {
    if (!pending) return;
    clearInterval(pending.poll);
    clearTimeout(pending.slow);
    if (pending.failsafe) clearTimeout(pending.failsafe);
    pending.frame.remove();
    pending = null;
  }
  function sync(doc, url) {
    document.title = doc.title;
    var lang = new URL(url).searchParams.get('lang') || doc.documentElement.lang;
    if (window.GH_I18N && /^(vi|en)$/.test(lang)) window.GH_I18N.switchLanguage(lang);
    ['.breadcrumb', '.gh-staff-crumb', '.fnb-topbar__crumb', '.hk-lang-toggle'].forEach(function (selector) {
      var old = document.querySelector(selector), next = doc.querySelector(selector);
      if (old && next) old.innerHTML = next.innerHTML;
    });
    var newSide = doc.querySelector('.rc-sidebar,.hk-sidebar,[class^="staff-navigation-"],.gh-staff-side,.fnb-side');
    var newLinks = Array.from((newSide || doc).querySelectorAll('a[href]'));
    side.querySelectorAll('a[href]').forEach(function (a) {
      var u = new URL(a.href), match = newLinks.find(function (b) { return new URL(b.href).pathname === u.pathname && (b.classList.contains('active') || b.classList.contains('is-active') || b.querySelector('.hk-nav-active,.navigation-item-active')); });
      var selected = !!match || u.pathname === new URL(url).pathname;
      a.classList.toggle('active', selected); a.classList.toggle('is-active', selected);
      a.querySelectorAll('[class*="navigation-item"]').forEach(function (item) {
        item.classList.toggle('hk-nav-active', selected);
        item.classList.remove('navigation-item-active');
      });
      if (selected) a.setAttribute('aria-current', 'page'); else a.removeAttribute('aria-current');
    });
    ['[data-lang-switch]', '[data-lang-toggle]'].forEach(function (selector) {
      var old = document.querySelector(selector), next = doc.querySelector(selector);
      if (old && next) { old.innerHTML = next.innerHTML; if (next.hasAttribute('href')) old.setAttribute('href', next.getAttribute('href')); }
    });
  }
  function refreshLater(doc) {
    clearTimeout(refreshTimer);
    var seconds = doc.__staffRefreshSeconds;
    if (!seconds || seconds < 10) return;
    refreshTimer = setTimeout(function () {
      if (pending || document.hidden) refreshLater(doc);
      else stage(location.href, { replace: true });
    }, seconds * 1000);
  }
  function prepare(frame) {
    var doc = frame.contentDocument;
    if (!doc || !doc.body || doc.URL === 'about:blank') return false;
    if (new URL(doc.URL).pathname.startsWith(ctx + '/auth/')) { location.assign(doc.URL); return false; }
    doc.documentElement.classList.add('rc-admin-frame', 'spa-admin-embed', 'hk-admin-frame', 'fnb-admin-frame');
    doc.body.classList.add('spa-admin-embed', 'hk-admin-frame', 'fnb-admin-frame', 'staff-workspace-embedded');
    doc.body.classList.toggle('has-content-container', Array.from(doc.body.children).some(function (child) { return child.classList.contains('container'); }));
    var rc = doc.querySelector('.rc-shell'); if (rc) rc.classList.add('rc-embedded');
    css(doc, 'staff-workspace.css');
    bind(frame, doc);
    return true;
  }
  function stage(input, options) {
    var url = allowed(input); if (!url) return null;
    options = options || {};
    if (!host) {
      host = document.createElement('div'); host.className = 'staff-workspace-host';
      host.innerHTML = '<div class="staff-workspace-progress"></div><div class="staff-workspace-message" role="status" aria-live="polite" hidden></div>';
      document.body.appendChild(host);
    }
    place(); cancel();
    var frame = document.createElement('iframe'); frame.name = 'staffWorkspace' + (++sequence);
    frame.title = document.title; frame.className = 'staff-workspace-frame';
    var entry = { frame: frame }; pending = entry; host.appendChild(frame); busy(true);
    function ready() {
      if (pending !== entry || entry.ready) return;
      try {
        var doc = frame.contentDocument;
        if (!doc || doc.URL === 'about:blank' || doc.readyState === 'loading' || !prepare(frame)) return;
        entry.ready = true;
        clearInterval(entry.poll);
        clearTimeout(entry.slow);
        if (entry.failsafe) clearTimeout(entry.failsafe);
        requestAnimationFrame(function () { requestAnimationFrame(function () {
          if (pending !== entry) return;
          if (current) current.remove(); current = frame; frame.classList.add('is-current');
          content.inert = true; content.style.visibility = 'hidden';
          document.body.classList.add('staff-workspace-active'); pending = null; busy(false);
          var actual = frame.contentDocument.URL; sync(frame.contentDocument, actual);
          if (options.history !== false) history[options.replace ? 'replaceState' : 'pushState']({ staffWorkspace: true, url: actual }, '', actual);
          refreshLater(frame.contentDocument);
        }); });
      } catch (error) {
        if (error.name === 'SecurityError') { cancel(); busy(false); }
      }
    }
    frame.addEventListener('load', function () {
      if (pending === entry && !frame.contentDocument) {
        cancel(); busy(false);
        var message = host.querySelector('[role="status"]'); message.hidden = false;
        message.textContent = document.documentElement.lang === 'vi' ? 'Không thể mở trang này trong khu vực làm việc.' : 'This page could not be opened in the workspace.';
        return;
      }
      ready();
    });
    entry.poll = setInterval(ready, 25);
    entry.slow = setTimeout(function () {
      if (pending !== entry) return;
      var status = host.querySelector('[role="status"]');
      if (status) {
        status.hidden = false;
        status.textContent = document.documentElement.lang === 'vi' ? 'Đang chuyển trang...' : 'Loading page...';
      }
    }, 2000);
    entry.failsafe = setTimeout(function () {
      if (pending === entry && !entry.ready) {
        try {
          if (frame.contentDocument && frame.contentDocument.body) {
            ready();
          } else if (!options.form) {
            cancel(); busy(false);
            window.location.assign(url.href);
          }
        } catch (ignored) {
          cancel(); busy(false);
          if (!options.form) window.location.assign(url.href);
        }
      }
    }, 3500);
    if (!options.form) frame.src = url.href;
    return frame;
  }
  function click(event, doc) {
    if (event.defaultPrevented || event.button !== 0 || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
    var a = event.target.closest('a[href]');
    if (!a || a.hasAttribute('download') || (a.target && a.target !== '_self')) return;
    var u = new URL(a.href, doc.URL), old = new URL(doc.URL);
    if (u.pathname === old.pathname && u.search === old.search && u.hash) return;
    if (u.origin === location.origin && u.pathname.startsWith(ctx + '/auth/')) {
      if (doc !== document) { event.preventDefault(); location.assign(u); } return;
    }
    if (!allowed(u)) return;
    event.preventDefault(); event.stopImmediatePropagation(); stage(u);
  }
  function bind(frame, doc) {
    if (doc.__staffBound) return; doc.__staffBound = true;
    if (typeof frame.contentWindow.switchHkLanguage === 'function') {
      frame.contentWindow.switchHkLanguage = function (lang) {
        if (!/^(en|vi)$/.test(lang)) return;
        var url = new URL(doc === document ? location.href : doc.URL); url.searchParams.set('lang', lang);
        if (window.GH_I18N) window.GH_I18N.switchLanguage(lang);
        stage(url);
      };
    }
    doc.querySelectorAll('meta[http-equiv="refresh" i],meta[name="staff-refresh"]').forEach(function (meta) {
      if (/^\d+\s*$/.test(meta.content)) doc.__staffRefreshSeconds = Number(meta.content);
      meta.remove();
    });
    doc.addEventListener('click', function (event) { click(event, doc); }, true);
    function submit(form, button, event) {
      if (event && event.defaultPrevented || form.target && form.target !== '_self' || button && button.formTarget) return;
      var action = new URL(button && button.getAttribute('formaction') || form.getAttribute('action') || doc.URL, doc.URL);
      if (action.pathname.startsWith(ctx + '/auth/')) { form.target = '_top'; return; }
      if (!allowed(action) || /export|download/i.test(form.querySelector('[name="action"]')?.value || '')) return;
      var target = stage(action, { form: true }); if (!target) return;
      var previous = form.getAttribute('target'); form.target = target.name;
      setTimeout(function () {
        if (previous === null) form.removeAttribute('target'); else form.setAttribute('target', previous);
        if (event && event.defaultPrevented && pending && pending.frame === target) { cancel(); busy(false); }
      }, 0);
    }
    doc.addEventListener('submit', function (event) { submit(event.target, event.submitter, event); });
    var prototype = frame.contentWindow.HTMLFormElement.prototype, nativeSubmit = prototype.submit;
    prototype.submit = function () { submit(this, null, null); return nativeSubmit.call(this); };
  }
  // Install before existing per-module navigation handlers; preserve native validation and POST semantics.
  bind({ contentWindow: window }, document);
  sync(document, location.href);
  refreshLater(document);
  document.querySelectorAll('meta[http-equiv="refresh" i]').forEach(function (meta) { meta.remove(); });
  window.addEventListener('resize', place);
  window.addEventListener('popstate', function () { stage(location.href, { history: false }); });
  history.replaceState({ staffWorkspace: true, url: location.href }, '', location.href);
  document.addEventListener('gh:langchange', function () {
    if (current && current.contentWindow.GH_I18N) current.contentWindow.GH_I18N.switchLanguage(document.documentElement.lang);
  });
})();
