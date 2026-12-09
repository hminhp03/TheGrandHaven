/** Persistent Admin shell with fresh, staged same-origin staff pages. No response/data cache. */
(function () {
  'use strict';
  // Embedded documents keep their own business scripts, but never create another Admin shell.
  if (window.top !== window.self) return;
  var main = document.querySelector('main.page-main');
  var ctx = document.body.dataset.ctx || location.pathname.replace(/\/admin\/.*$/, '');
  if (!main) {
    if (/\/admin\/(revenue-dashboard|report)$/.test(location.pathname)) location.replace(ctx + '/admin/dashboard?workspace=' + encodeURIComponent(location.pathname.slice(ctx.length) + location.search));
    return;
  }
  var current = document.getElementById('staffOpsFrame');
  var host, pending, sequence = 0, activeRoute = null;
  var routes = {
    Receptionist: { dashboard: '/reception/dashboard', arrivals: '/reception/arrivals', bookings: '/reception/bookings', villas: '/reception/villas', spa: '/spa/reception', checkout: '/reception/checkout/invoice' },
    Housekeeper: { dashboard: '/housekeeping/dashboard', cleaning: '/housekeeping/tasks', minibar: '/housekeeping/minibar', laundry: '/housekeeping/laundry', maintenance: '/housekeeping/maintenance' },
    'Spa Therapist': { schedule: '/spa/therapist/schedule', services: '/spa-services' },
    Chef: { dashboard: '/fnb/chef/dashboard', queue: '/fnb/chef/dashboard#queue', details: '/fnb/chef/dashboard#queue' },
    'F&B Staff': { dashboard: '/fnb/chef/dashboard', queue: '/fnb/chef/dashboard#queue', details: '/fnb/chef/dashboard#queue' }
  };
  function completeSidebar() {
    var primary = document.querySelector('.sidebar-nav');
    if (primary) [['/admin/revenue-dashboard', 'Revenue dashboard'], ['/admin/report', 'Monthly reports & Excel']].forEach(function (item) {
      if (primary.querySelector('a[href="' + ctx + item[0] + '"]')) return;
      var li = document.createElement('li'), a = document.createElement('a');
      a.href = ctx + item[0]; a.textContent = item[1]; li.appendChild(a); primary.appendChild(li);
    });
    if (primary) ['/admin/revenue-dashboard', '/admin/report', '/admin/dashboard', '/admin/staff', '/admin/master-data'].forEach(function (path) {
      var link = Array.from(primary.querySelectorAll('a')).find(function (a) { return new URL(a.href).pathname === ctx + path; });
      if (link) primary.appendChild(link.closest('li'));
    });
    var labels = { dashboard: 'Dashboard', arrivals: 'Arrivals', bookings: 'Bookings', villas: 'Villa status', spa: 'Spa & Therapy', checkout: 'Checkout', cleaning: 'Cleaning', minibar: 'Minibar', laundry: 'Laundry', maintenance: 'Maintenance', schedule: 'My schedule', services: 'Spa treatments', queue: 'Orders' };
    Object.keys(routes).forEach(function (role) {
      var links = Array.from(document.querySelectorAll('.sidebar-nav a[href]'));
      var link = links.find(function (a) { var u = new URL(a.href); return u.pathname === ctx + '/admin/staff' && u.searchParams.get('role') === role; });
      if (!link) return;
      var group = link.closest('.sidebar-nav > li');
      var oldButton = group && group.querySelector('.sidebar-menu-toggle');
      var label = oldButton ? oldButton.textContent.replace('⌄', '').trim() : link.textContent.trim();
      if (!group) return;
      var id = 'admin-ops-' + role.replace(/[^a-z]/gi, '-');
      var button = document.createElement('button'); button.type = 'button'; button.className = 'sidebar-menu-toggle';
      button.textContent = label; button.setAttribute('aria-controls', id); button.setAttribute('aria-expanded', 'false');
      group.replaceChildren(button);
      var list = document.createElement('ul'); list.id = id; list.className = 'sidebar-subnav';
      var choices = Object.keys(routes[role]).filter(function (view) { return view !== 'details'; }).map(function (view) { return [view, labels[view] || view]; });
      choices.forEach(function (choice) {
        var li = document.createElement('li'), a = document.createElement('a');
        a.href = ctx + '/admin/staff?role=' + encodeURIComponent(role) + '&view=' + choice[0]; a.textContent = choice[1];
        li.appendChild(a); list.appendChild(li);
      });
      group.appendChild(list);
    });
  }
  function language() { return window.GH_I18N ? window.GH_I18N.detect() : (document.documentElement.lang || 'en'); }
  function message(vi, en) { return language() === 'vi' ? vi : en; }
  function staffUrl(input) {
    var url = new URL(input, location.href);
    if (url.origin !== location.origin || !url.pathname.startsWith(ctx + '/')) return null;
    var path = url.pathname.slice(ctx.length);
    if (!/^\/(reception|housekeeping|spa|fnb|checkout)(\/|$)/.test(path) && path !== '/spa-services' && !adminUrl(url)
        && !/^\/admin\/(staff|master-data)\/(save|toggle)$/.test(path)) return null;
    url.searchParams.set('embed', 'admin'); url.searchParams.set('lang', language());
    return url;
  }
  function adminUrl(input) {
    var url = new URL(input, location.href);
    return url.origin === location.origin && /^\/admin\/(dashboard|staff|master-data|revenue-dashboard|report)$/.test(url.pathname.slice(ctx.length));
  }
  function route(input) {
    var url = new URL(input, location.href);
    if (!adminUrl(url)) return null;
    var role = url.searchParams.get('role'), view = url.searchParams.get('view');
    if (url.pathname !== ctx + '/admin/staff' || !routes[role] || !routes[role][view]) {
      url.searchParams.delete('workspace'); url.searchParams.delete('embed');
      return { kind: 'admin', role: role, view: view, outer: url.href, inner: url.href };
    }
    return { role: role, view: view, outer: url.href, inner: new URL(ctx + routes[role][view], location.origin).href };
  }
  function setupHost() {
    if (host) return;
    if (current) host = current.parentElement;
    else {
      main.style.position = 'relative'; host = document.createElement('div');
      host.style.background = 'transparent'; main.appendChild(host);
    }
    host.classList.add('admin-workspace-host');
    var progress = document.createElement('div'); progress.className = 'admin-workspace-progress'; host.appendChild(progress);
    var status = document.createElement('div'); status.className = 'admin-workspace-status'; status.hidden = true;
    status.setAttribute('role', 'status'); status.setAttribute('aria-live', 'polite'); host.appendChild(status);
  }
  function shell() {
    setupHost(); document.body.classList.add('admin-workspace-active'); host.style.background = '#f5f4ef';
    Array.from(main.children).forEach(function (child) { if (child !== host) child.style.display = 'none'; });
    window.scrollTo(0, 0);
  }
  function busy(value) {
    if (current) current.inert = value;
    host.classList.toggle('is-busy', value); host.setAttribute('aria-busy', String(value));
    host.querySelector('.admin-workspace-status').hidden = true;
  }
  function status(text) {
    var element = host.querySelector('.admin-workspace-status'); element.textContent = text; element.hidden = false;
  }
  function prepare(frame) {
    var doc = frame.contentDocument;
    if (!doc || !doc.body) return false;
    var path = new URL(doc.URL).pathname;
    if (path.startsWith(ctx + '/auth/')) { location.assign(doc.URL); return false; }
    doc.documentElement.classList.add('hk-admin-frame', 'fnb-admin-frame', 'spa-admin-embed');
    doc.body.classList.add('hk-admin-frame', 'fnb-admin-frame', 'spa-admin-embed');
    doc.body.classList.toggle('has-content-container', Array.from(doc.body.children).some(function (child) { return child.classList.contains('container'); }));
    if (!doc.getElementById('admin-workspace-headings')) {
      var headings = doc.createElement('link'); headings.id = 'admin-workspace-headings'; headings.rel = 'stylesheet';
      headings.href = ctx + '/assets/css/admin-workspace-headings.css?v=20261112-black-7'; doc.head.appendChild(headings);
    }
    if (!doc.getElementById('admin-embed-stable-style')) {
      var style = doc.createElement('style'); style.id = 'admin-embed-stable-style';
      style.textContent = 'html,body{min-height:100%;height:auto!important;overflow:auto!important;scrollbar-gutter:stable}'
        + 'body.admin-operations-page>.sidebar,body.admin-operations-page>.main-content>.topbar{display:none!important}'
        + 'body.admin-operations-page{display:block!important}body.admin-operations-page>.main-content{margin-left:0!important;width:100%!important;min-height:0!important}'
        + '.gh-staff-side,.gh-staff-top,.gh-devbar,.hk-sidebar,.hk-topbar,.fnb-sidebar,.fnb-topbar{display:none!important}'
        + '.gh-staff-main{margin-left:0!important;width:100%!important}'
        + '@view-transition{navigation:none}'
        + '::view-transition-group(root){animation:none!important}';
      doc.head.appendChild(style);
    }
    if (frame.contentWindow.GH_I18N) frame.contentWindow.GH_I18N.switchLanguage(language());
    bindDocument(frame, doc);
    return true;
  }
  function sidebar(info) {
    document.querySelectorAll('.sidebar-nav a').forEach(function (link) {
      var match = route(link.href), selected = match && (info.kind === 'admin'
        ? match.kind === 'admin' && new URL(match.outer).pathname === new URL(info.outer).pathname && (info.role || '') === (match.role || '')
        : match.kind !== 'admin' && match.role === info.role && match.view === info.view);
      link.classList.toggle('active', !!selected);
      if (selected) link.setAttribute('aria-current', 'page'); else link.removeAttribute('aria-current');
      if (match && info.kind !== 'admin' && match.role === info.role) {
        var list = link.closest('.sidebar-subnav');
        if (list) {
          list.classList.add('is-open');
          var button = document.querySelector('[aria-controls="' + list.id + '"]');
          if (button) { button.classList.add('is-expanded'); button.setAttribute('aria-expanded', 'true'); }
        }
      }
    });
    document.querySelectorAll('.sidebar-menu-toggle[aria-controls]').forEach(function (button) {
      var list = document.getElementById(button.getAttribute('aria-controls'));
      button.classList.toggle('active', !!list && !!list.querySelector('a.active'));
    });
  }
  function remember(info, url, replace) {
    if (info.kind === 'admin') {
      var actual = new URL(url); actual.searchParams.delete('embed'); actual.searchParams.delete('workspace');
      info = route(actual) || info;
    }
    activeRoute = info; sidebar(info);
    var outer = new URL(info.outer);
    if (info.kind !== 'admin') outer.searchParams.set('workspace', new URL(url).pathname.slice(ctx.length) + new URL(url).search + new URL(url).hash);
    history[replace ? 'replaceState' : 'pushState']({ adminWorkspace: true, inner: url, info: info }, '', outer);
  }
  function cancelPending() {
    if (!pending) return;
    clearInterval(pending.poll);
    clearTimeout(pending.slow);
    if (pending.failsafe) clearTimeout(pending.failsafe);
    pending.frame.remove();
    pending = null;
  }
  function stage(info, input, options) {
    var url = staffUrl(input); if (!url) return null;
    options = options || {}; setupHost(); cancelPending();
    var frame = document.createElement('iframe');
    frame.name = 'adminWorkspace' + (++sequence); frame.className = 'admin-workspace-frame';
    frame.title = info.role + ' workspace'; frame.setAttribute('loading', 'eager');
    var entry = { frame: frame, info: info, url: url.href, options: options, committed: false };
    pending = entry; host.appendChild(frame); busy(true);
    function ready() {
      if (pending !== entry || entry.committed) return;
      try {
        var doc = frame.contentDocument;
        if (!doc || doc.URL === 'about:blank' || doc.readyState === 'loading') return;
        if (!prepare(frame)) return;
        entry.committed = true;
        clearInterval(entry.poll);
        clearTimeout(entry.slow);
        if (entry.failsafe) clearTimeout(entry.failsafe);
        requestAnimationFrame(function () { requestAnimationFrame(function () {
          if (pending !== entry) return;
          shell();
          if (current) current.remove();
          current = frame; frame.id = 'staffOpsFrame'; frame.classList.add('is-current');
          pending = null; busy(false);
          if (options.history !== false) remember(info, frame.contentDocument.URL, !!options.replace);
          else { activeRoute = info; sidebar(info); }
          document.dispatchEvent(new CustomEvent('admin:workspace-ready', { detail: { role: info.role, view: info.view } }));
        }); });
      } catch (error) {
        if (error.name !== 'SecurityError') return;
        cancelPending(); busy(false); status(message('Không thể mở trang này trong khung Admin.', 'This page cannot be opened in the Admin workspace.'));
      }
    }
    frame.addEventListener('load', ready);
    frame.addEventListener('load', function () {
      if (frame === current) { try { prepare(frame); busy(false); } catch (ignored) { } }
    });
    entry.poll = setInterval(ready, 25);
    entry.slow = setTimeout(function () {
      if (pending === entry) status(message('Đang chuyển trang...', 'Loading page...'));
    }, 2000);
    entry.failsafe = setTimeout(function () {
      if (pending === entry && !entry.committed) {
        try {
          if (frame.contentDocument && frame.contentDocument.body) {
            ready();
          } else if (!options.form) {
            cancelPending(); busy(false);
            window.location.assign(url.href);
          }
        } catch (ignored) {
          cancelPending(); busy(false);
          if (!options.form) window.location.assign(url.href);
        }
      }
    }, 3500);
    if (!options.form) frame.src = url.href;
    return frame;
  }
  function bindDocument(frame, doc) {
    if (doc.__adminWorkspaceBound) return;
    doc.__adminWorkspaceBound = true;
    doc.addEventListener('click', function (event) {
      if (event.defaultPrevented || event.button !== 0 || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
      var link = event.target.closest('a[href]');
      if (!link || link.hasAttribute('download') || (link.target && link.target !== '_self')) return;
      var url = new URL(link.href, doc.URL);
      if (url.origin === location.origin && /^\/(?:auth|admin)(\/|$)/.test(url.pathname.slice(ctx.length))) {
        var info = route(url);
        if (info) { event.preventDefault(); stage(info, info.inner); }
        else if (url.pathname.includes('/auth/')) { event.preventDefault(); location.assign(url); }
        return;
      }
      var destination = staffUrl(url); if (!destination || /\/(export|download)(\/|$)/i.test(url.pathname)) return;
      if (url.pathname === new URL(doc.URL).pathname && url.search === new URL(doc.URL).search && url.hash) return;
      event.preventDefault(); stage(activeRoute, destination);
    });
    function forwardForm(form, button, event) {
      if (event && event.defaultPrevented || !activeRoute) return;
      if (form.target && form.target !== '_self' || button && button.formTarget) return;
      var action = new URL(button && button.getAttribute('formaction') || form.getAttribute('action') || doc.URL, doc.URL);
      if (/\/(export|download)(\/|$)/i.test(action.pathname) || /export|download/i.test(form.querySelector('[name="action"]')?.value || '')) return;
      var destination = staffUrl(action); if (!destination) return;
      var method = (button && button.getAttribute('formmethod') || form.method || 'get').toLowerCase();
      if (method === 'dialog') return;
      // Native form submission keeps CSRF tokens, validation, submitter values, files and redirects intact.
      var target = stage(activeRoute, destination, { form: true }); if (!target) return;
      var oldTarget = form.getAttribute('target'), oldAction = form.getAttribute('action');
      var oldButtonAction = button && button.getAttribute('formaction');
      var temporaryFields = [];
      // Browsers replace the action query on GET; retain the embedded layout and language.
      if (method === 'get') ['embed', 'lang'].forEach(function (name) {
        if (form.querySelector('[name="' + name + '"]')) return;
        var field = doc.createElement('input'); field.type = 'hidden'; field.name = name;
        field.value = destination.searchParams.get(name); form.appendChild(field); temporaryFields.push(field);
      });
      form.target = target.name; form.action = destination.href;
      if (oldButtonAction !== null && oldButtonAction !== undefined) button.setAttribute('formaction', destination.href);
      setTimeout(function () {
        if (event && event.defaultPrevented && pending && pending.frame === target) { cancelPending(); busy(false); }
        if (oldTarget === null) form.removeAttribute('target'); else form.setAttribute('target', oldTarget);
        if (oldAction === null) form.removeAttribute('action'); else form.setAttribute('action', oldAction);
        if (oldButtonAction !== null && oldButtonAction !== undefined) button.setAttribute('formaction', oldButtonAction);
        temporaryFields.forEach(function (field) { field.remove(); });
      }, 0);
    }
    doc.addEventListener('submit', function (event) { forwardForm(event.target, event.submitter, event); });
    // Autosubmit filters often call form.submit(), which intentionally skips submit events.
    var prototype = frame.contentWindow.HTMLFormElement.prototype, nativeSubmit = prototype.submit;
    prototype.submit = function () { forwardForm(this, null, null); return nativeSubmit.call(this); };
  }
  document.addEventListener('click', function (event) {
    if (event.defaultPrevented || event.button !== 0 || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
    var link = event.target.closest('a[href]');
    if (!link || link.target || link.hasAttribute('download')) return;
    var info = route(link.href), destination = info && info.inner;
    if (!info && staffUrl(link.href)) {
      var target = new URL(link.href), path = target.pathname.slice(ctx.length);
      Object.keys(routes).some(function (role) {
        return Object.keys(routes[role]).some(function (view) {
          if (routes[role][view].split('#')[0] !== path) return false;
          info = { role: role, view: view, outer: new URL(ctx + '/admin/staff?role=' + encodeURIComponent(role) + '&view=' + view, location.origin).href };
          destination = target.href; return true;
        });
      });
    }
    if (!info) return;
    event.preventDefault(); stage(info, destination);
  });
  document.addEventListener('click', function (event) {
    var button = event.target.closest('.sidebar .sidebar-menu-toggle[aria-controls]');
    if (!button) return;
    var list = document.getElementById(button.getAttribute('aria-controls')); if (!list) return;
    event.preventDefault(); event.stopPropagation();
    var open = !list.classList.contains('is-open'); list.classList.toggle('is-open', open);
    button.classList.toggle('is-expanded', open); button.setAttribute('aria-expanded', String(open));
  }, true);
  window.addEventListener('popstate', function (event) {
    if (event.state && event.state.adminWorkspace && staffUrl(event.state.inner)) stage(event.state.info, event.state.inner, { history: false });
    else location.reload();
  });
  document.addEventListener('gh:langchange', function () {
    if (current) { try { if (current.contentWindow.GH_I18N) current.contentWindow.GH_I18N.switchLanguage(language()); } catch (ignored) { } }
  });
  completeSidebar();
  var pageRoute = route(location.href);
  if (pageRoute) sidebar(pageRoute);
  if (!current) {
    var initialRoute = route(location.href), restoredPage = new URL(location.href).searchParams.get('workspace');
    if (initialRoute) history.replaceState({ adminWorkspace: true, inner: initialRoute.inner, info: initialRoute }, '', location.href);
    if (restoredPage && adminUrl(new URL(ctx + restoredPage, location.origin))) {
      var restoredRoute = route(new URL(ctx + restoredPage, location.origin)); stage(restoredRoute, restoredRoute.inner, { replace: true });
    }
  }
  if (current) {
    activeRoute = route(location.href);
    shell(); current.classList.add('admin-workspace-frame'); busy(true);
    var initial = current;
    function firstReady() {
      if (initial !== current) { clearInterval(initialPoll); return; }
      if (pending) return;
      try {
        if (!initial.contentDocument || initial.contentDocument.URL === 'about:blank' || initial.contentDocument.readyState === 'loading') return;
        if (prepare(initial)) { initial.classList.add('is-current'); busy(false); clearInterval(initialPoll); }
      } catch (ignored) { }
    }
    initial.addEventListener('load', firstReady);
    var initialPoll = setInterval(firstReady, 40); firstReady();
    var restored = new URL(location.href).searchParams.get('workspace');
    if (restored && activeRoute && staffUrl(new URL(ctx + restored, location.origin))) stage(activeRoute, new URL(ctx + restored, location.origin), { replace: true });
    else if (activeRoute) history.replaceState({ adminWorkspace: true, inner: initial.src, info: activeRoute }, '', location.href);
  }
})();
