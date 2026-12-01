(function () {
    "use strict";

    function toNumber(value) {
        var number = parseInt(value, 10);
        return number > 0 ? number : 6;
    }

    function init(root) {
        var button = root.querySelector(".cmp-darksite-content__more");
        if (!button || root.getAttribute("data-edit") === "true") {
            return;
        }

        var items = Array.prototype.slice.call(root.querySelectorAll(".cmp-darksite-content__item"));
        var step = toNumber(root.getAttribute("data-step"));
        var visible = toNumber(root.getAttribute("data-initial"));

        function render() {
            items.forEach(function (item, index) {
                item.hidden = index >= visible;
            });
            button.hidden = visible >= items.length;
        }

        button.addEventListener("click", function () {
            var next = items[visible];
            visible += step;
            render();
            var link = next && next.querySelector("a");
            if (link) {
                link.focus();
            }
        });

        render();
    }

    function start() {
        var nodes = document.querySelectorAll('[data-cmp-is="darksite-content"]');
        Array.prototype.forEach.call(nodes, init);
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", start);
    } else {
        start();
    }
}());
