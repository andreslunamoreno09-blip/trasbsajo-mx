(function () {
    "use strict";

    var STORAGE_PREFIX = "enel.darksite.";
    var OPEN_CLASS = "cmp-darksite--open";
    var EDIT_CLASS = "cmp-darksite--edit";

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
            /* storage disabled: the notice will simply reappear */
        }
    }

    function init(root) {
        if (root.classList.contains(EDIT_CLASS) || root.getAttribute("data-darksite-ready") === "true") {
            return;
        }

        var dialog = root.querySelector(".cmp-darksite__dialog");
        var trigger = root.querySelector(".cmp-darksite__trigger");
        var closeButton = root.querySelector(".cmp-darksite__close");
        if (!dialog || !trigger || !closeButton) {
            return;
        }

        root.setAttribute("data-darksite-ready", "true");

        /* fixed positioning must not depend on transformed or clipped ancestors */
        document.body.insertBefore(root, document.body.firstChild);

        var isModal = root.getAttribute("data-size") === "big" && typeof dialog.showModal === "function";
        var storageKey = STORAGE_PREFIX + (root.getAttribute("data-storage-key") || "darksite");

        function isOpen() {
            return dialog.hasAttribute("open");
        }

        function open(byUser) {
            if (isOpen()) {
                return;
            }
            if (isModal) {
                dialog.showModal();
            } else {
                dialog.setAttribute("open", "");
            }
            root.classList.add(OPEN_CLASS);
            trigger.setAttribute("aria-expanded", "true");
            if (byUser) {
                closeButton.focus();
            }
        }

        function afterClose() {
            if (isOpen() || !root.classList.contains(OPEN_CLASS)) {
                return;
            }
            root.classList.remove(OPEN_CLASS);
            trigger.setAttribute("aria-expanded", "false");
            saveDismissed(storageKey);
            trigger.focus();
        }

        function close() {
            if (!isOpen()) {
                return;
            }
            if (isModal) {
                dialog.close();
            } else {
                dialog.removeAttribute("open");
            }
            afterClose();
        }

        trigger.addEventListener("click", function () {
            open(true);
        });
        closeButton.addEventListener("click", close);
        /* native close of the modal dialog, e.g. with the Escape key */
        dialog.addEventListener("close", afterClose);

        root.addEventListener("keydown", function (event) {
            if (event.key === "Escape" && !isModal) {
                close();
            }
        });

        if (root.getAttribute("data-auto-open") === "true" && !readDismissed(storageKey)) {
            open(false);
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
