/* Read the policy without navigating away from an unsaved health form. */
(function () {
    'use strict';
    var link = document.getElementById('healthPolicyLink');
    var dialog = document.getElementById('healthPolicyDialog');
    if (!link || !dialog || typeof dialog.showModal !== 'function') return;
    var overflow;
    var content = dialog.querySelector('.health-policy-content');
    var loading;
    function loadPolicy() {
        var source = content.dataset.policySrc;
        if (!source || content.dataset.loaded || loading) return;
        content.setAttribute('aria-busy', 'true');
        loading = fetch(source, {credentials:'same-origin', cache:'no-cache'})
            .then(function (response) {
                if (!response.ok) throw new Error('Policy unavailable');
                return response.text();
            }).then(function (html) {
                var page = new DOMParser().parseFromString(html, 'text/html');
                var main = page.querySelector('main');
                if (!main) throw new Error('Policy unavailable');
                content.replaceChildren(document.importNode(main, true));
                content.dataset.loaded = 'true';
            }).catch(function () {
                content.textContent = 'Chưa tải được nội dung. Vui lòng đóng và mở lại để thử lại.';
            }).finally(function () {
                loading = null;
                content.removeAttribute('aria-busy');
            });
    }
    link.addEventListener('click', function (event) {
        event.preventDefault();
        event.stopPropagation();
        if (dialog.open) return;
        overflow = document.body.style.overflow;
        dialog.querySelector('.health-policy-content').scrollTop = 0;
        dialog.showModal();
        loadPolicy();
        document.body.style.overflow = 'hidden';
    });
    dialog.querySelectorAll('[data-policy-close]').forEach(function (button) {
        button.addEventListener('click', function () { dialog.close(); });
    });
    dialog.addEventListener('click', function (event) {
        if (event.target !== dialog) return;
        var rect = dialog.getBoundingClientRect();
        if (event.clientX < rect.left || event.clientX > rect.right
                || event.clientY < rect.top || event.clientY > rect.bottom) dialog.close();
    });
    dialog.addEventListener('close', function () {
        document.body.style.overflow = overflow;
        link.focus({preventScroll:true});
    });
})();
