
// const showDialogBtn = document.getElementById('close-modal');
// const newDialog = document.getElementById('newDialog');
// showDialogBtn.addEventListener('click', () => newDialog.close());
// newDialog.showModal()


(function ($) {
    'use strict';

    var selectors = {
        self: '.cmp-modal-popup',
        languageFooter: '.language-flag',

    };

    const modalCMP = $(selectors.self);
    const modalContainer = modalCMP.find('dialog');

    if (modalContainer.length > 0) {
        modalContainer[0].showModal();

        modalCMP.find('.close, [name=close-modal]').on('click', function () {
            modalContainer[0].close();
        });

        modalCMP.find('[name=redirect]').on('click', function () {
            window.location.href = modalContainer.data('redirect');
        });
    }



})(jQuery);