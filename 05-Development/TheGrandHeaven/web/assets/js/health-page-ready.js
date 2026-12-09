/* Show the health form after its initial selections and language have settled. */
(function () {
    'use strict';
    var root = document.documentElement;
    root.classList.add('hc-initializing');
    function reveal() { root.classList.remove('hc-initializing'); }
    document.addEventListener('DOMContentLoaded', function () {
        // Run after all form-initialization listeners registered by this document.
        window.requestAnimationFrame(function () {
            try {
                if (window.GH_I18N && window.GH_I18N.translate) window.GH_I18N.translate(document.body);
            } finally {
                reveal();
            }
        });
    }, {once: true});
    window.addEventListener('pageshow', function (event) {
        if (event.persisted) reveal();
    });
    // A failed asset must never leave the form permanently hidden.
    window.setTimeout(reveal, 2000);
})();
