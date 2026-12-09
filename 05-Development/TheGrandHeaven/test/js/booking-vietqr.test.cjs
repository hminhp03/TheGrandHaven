const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

const source = fs.readFileSync(path.join(__dirname, '../../web/assets/js/booking-vietqr.js'), 'utf8');
const settle = () => new Promise(resolve => setImmediate(resolve));

function setup(fetch, reference = 'VQR1R1X0123456789abcdef') {
    const timers = new Map();
    const events = {};
    const elements = {};
    let sequence = 0;
    const destinations = [];
    for (const id of ['vietQrPayment', 'vietQrStatus', 'vietQrHelp', 'vietQrCheck', 'vietQrLogin']) {
        elements[id] = { dataset: { reference }, hidden: true, addEventListener(name, fn) { this[name] = fn; } };
    }
    const document = {
        body: { dataset: { ctx: '/resort', lang: 'vi' } }, documentElement: { lang: 'vi' }, hidden: false,
        getElementById: id => elements[id], addEventListener: (event, fn) => { events[event] = fn; }
    };
    const window = {
        fetch, location: { assign: url => destinations.push(url) },
        setTimeout(fn, delay) { const id = ++sequence; timers.set(id, { fn, delay }); return id; },
        clearTimeout: id => timers.delete(id), addEventListener: (event, fn) => { events[event] = fn; }
    };
    vm.runInNewContext(source, { document, window, AbortController, Date, Number, Array, encodeURIComponent });
    return { elements, destinations, timers, events, document, window,
        runTimer(delay) { const entry = [...timers].find(([, value]) => value.delay === delay); assert.ok(entry); timers.delete(entry[0]); entry[1].fn(); } };
}

function reply(status, bookingIds, extra = {}) {
    return { ok: true, status: 200, redirected: false,
        headers: { get: () => 'application/json;charset=UTF-8' },
        json: async () => ({ status, bookingIds }), ...extra };
}

test('pending stays on QR; a later verified completion opens only returned booking IDs', async () => {
    const calls = [];
    const app = setup(async (url, options) => {
        calls.push({ url, options });
        return calls.length === 1 ? reply('pending', [7, 8]) : reply('completed', [7, 8]);
    });
    await settle();
    assert.equal(app.destinations.length, 0);
    assert.equal(calls[0].options.credentials, 'same-origin');
    assert.equal(calls[0].options.cache, 'no-store');
    assert.match(calls[0].url, /^\/resort\/my-bookings\/vietqr-status\?reference=VQR/);
    app.runTimer(5000);
    await settle();
    assert.deepEqual(app.destinations, ['/resort/booking/confirmation?ids=7,8']);
    assert.equal(app.timers.size, 0);
});

for (const response of [reply('', [], { status: 401 }), reply('', [], { status: 403 }), reply('', [], { redirected: true })]) {
    test(`expired/redirected session stops polling without claiming payment success (${response.status}/${response.redirected})`, async () => {
        const app = setup(async () => response);
        await settle();
        assert.equal(app.elements.vietQrLogin.hidden, false);
        assert.equal(app.destinations.length, 0);
        assert.equal(app.timers.size, 0);
    });
}

test('unknown reference stops polling and gives a useful message', async () => {
    const app = setup(async () => reply('', [], { status: 404 }));
    await settle();
    assert.match(app.elements.vietQrStatus.textContent, /Không tìm thấy/);
    assert.equal(app.timers.size, 0);
});

test('network failure retries and never treats a completed bank-app screen as server confirmation', async () => {
    let calls = 0;
    const app = setup(async () => { calls++; throw new Error('offline'); });
    await settle();
    assert.match(app.elements.vietQrStatus.textContent, /Chưa thể/);
    assert.equal(app.destinations.length, 0);
    app.runTimer(5000);
    await settle();
    assert.equal(calls, 2);
});

test('malformed confirmation cannot become a redirect URL', async () => {
    for (const ids of [[], ['//evil.example'], [0], [-1], [1.5]]) {
        const app = setup(async () => reply('completed', ids));
        await settle();
        assert.equal(app.destinations.length, 0);
        assert.match(app.elements.vietQrStatus.textContent, /Chưa thể/);
    }
});

test('manual check cannot overlap an in-flight request', async () => {
    let resolve;
    let calls = 0;
    const app = setup(() => { calls++; return new Promise(done => { resolve = done; }); });
    app.elements.vietQrCheck.click();
    assert.equal(calls, 1);
    resolve(reply('pending', [1]));
    await settle();
    app.elements.vietQrCheck.click();
    assert.equal(calls, 2);
    resolve(reply('pending', [1]));
    await settle();
});

test('missing reference does not make a request; navigation cancels future checks', async () => {
    const empty = setup(() => { throw new Error('must not fetch'); }, '');
    assert.match(empty.elements.vietQrStatus.textContent, /Không tìm thấy/);
    const app = setup(async () => reply('pending', [1]));
    await settle();
    app.events.pagehide();
    assert.equal(app.timers.size, 0);
    app.events.pageshow({ persisted: true });
    await settle();
    assert.equal(app.timers.size, 1);
});

test('language changes preserve current payment state', async () => {
    const app = setup(async () => reply('pending', [1]));
    await settle();
    app.document.body.dataset.lang = 'en';
    app.events['gh:langchange']();
    assert.equal(app.elements.vietQrCheck.textContent, 'Check again');
    assert.equal(app.elements.vietQrStatus.textContent, 'Waiting for bank confirmation...');
});
