/*
 * Live countdown for an unpaid booking: every element with data-hold-seconds shows the time left to pay
 * as mm:ss. The server (database clock) sets the starting value and releases the villa at zero, so when
 * the clock runs out the page is reloaded and the server shows the real state.
 */
(function () {
    'use strict';

    var nodes = document.querySelectorAll('[data-hold-seconds]');
    if (!nodes.length) { return; }

    var URGENT_SECONDS = 300;
    var items = Array.prototype.map.call(nodes, function (node) {
        var seconds = parseInt(node.getAttribute('data-hold-seconds'), 10);
        return { node: node, endsAt: Date.now() + (isNaN(seconds) ? 0 : Math.max(0, seconds)) * 1000 };
    });
    var reloading = false;

    function pad(n) { return (n < 10 ? '0' : '') + n; }

    function render() {
        var expired = false;
        items.forEach(function (item) {
            var left = Math.max(0, Math.ceil((item.endsAt - Date.now()) / 1000));
            var text = pad(Math.floor(left / 60)) + ':' + pad(left % 60);
            var out = item.node.querySelector('[data-hold-text]') || item.node;
            out.textContent = left > 0 ? text : 'Expired';
            item.node.classList.toggle('is-urgent', left > 0 && left <= URGENT_SECONDS);
            item.node.classList.toggle('is-expired', left === 0);
            item.node.setAttribute('data-hold-left', String(left));
            if (left === 0) { expired = true; }
        });
        if (expired && !reloading) {
            reloading = true;
            // the server cancels the booking on the next request and explains it to the guest
            setTimeout(function () { window.location.reload(); }, 1500);
        }
    }

    render();
    setInterval(render, 1000);
})();
