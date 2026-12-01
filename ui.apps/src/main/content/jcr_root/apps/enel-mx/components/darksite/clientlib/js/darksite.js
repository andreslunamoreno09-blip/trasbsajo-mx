(function () {
    "use strict";

    var STORAGE_PREFIX = "enel.darksite.";

    function readDismissed(key) {
        try {
            return window.localStorage.getItem(key) === "1";
        } catch (error) {
            return false;
        }
    }

    function saveDismissed(key) {
        try {
            window.localStorage.setItem(key, "1");
        } catch (error) {
            /* storage disabled: the dialog will simply reappear */
        }
    }

    function init(root) {
        var dialog = root.querySelector(".cmp-darksite__dialog");
        if (!dialog) {
            return;
        }

        var trigger = root.querySelector(".cmp-darksite__trigger");
        var storageKey = STORAGE_PREFIX + (root.getAttribute("data-storage-key") || "darksite");

        function open() {
            if (typeof dialog.showModal === "function") {
                dialog.showModal();
            } else {
                dialog.setAttribute("open", "open");
            }
        }

        function close() {
            if (typeof dialog.close === "function") {
                dialog.close();
            } else {
                dialog.removeAttribute("open");
            }
        }

        if (trigger) {
            trigger.addEventListener("click", open);
        }

        dialog.addEventListener("close", function () {
            saveDismissed(storageKey);
            if (trigger) {
                trigger.focus();
            }
        });

        /* click on the backdrop closes the dialog */
        dialog.addEventListener("click", function (event) {
            if (event.target === dialog) {
                close();
            }
        });

        if (root.getAttribute("data-auto-open") === "true" && !readDismissed(storageKey)) {
            window.setTimeout(open, 300);
        }
    }

    function start() {
        var nodes = document.querySelectorAll('[data-cmp-is="darksite"]');
        Array.prototype.forEach.call(nodes, init);
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", start);
    } else {
        start();
    }
}());
