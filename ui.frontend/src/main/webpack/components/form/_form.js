(function ($) {

    'use strict';
    var selectors = {
        self: '.cmp-form',
        inputTerms: '.cmp-form-options__field[name="input-term"]',
        inputSubmit: '.cmp-form-button[name="input-submit"]',
        formVideos: '#videos-form',
        formProveedores: '#proveedores-form',
        formBecomeProveedores: '#become-proveedores-form',
        formVideosHide: '#formulario-videos',
        formTextArea: '.cmp-container .cmp-form-text__textarea'
    };

    const formCMP = $(selectors.self);
    const formVideosCMP = $(selectors.formVideos);
    const formProveedoresCMP = $(selectors.formProveedores);
    const formBecomeProveedoresCMP = $(selectors.formBecomeProveedores);
    const formVideosHideCMP = $(selectors.formVideosHide);
    const formCMPTextArea = $(selectors.formTextArea);
    const langSelect = $('#header-language').find('.cmp-languagenavigation__dropbtn').data('lang');


    const MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5MB

    var regexEmail = new RegExp(
        "^([a-zA-Z0-9\\.\\!\\#\\$\\%\\&\\'\\*\\+\\/\\=\\?\\^\\_\\`\\{\\|\\}\\~\\-])+\\@(([a-zA-Z0-9\\-]{2,})+\\.)+([a-zA-Z0-9]{2,})+$"
    );
    var isInputValid = false;

    //function to able button to send form
    function ableButton() {
        formCMP.find(selectors.inputSubmit).attr("disabled", false);
        formCMP.find(selectors.inputSubmit).removeClass("--disable");
    }
    //function to disable button to send form
    function disableButton() {
        formCMP.find(selectors.inputSubmit).attr("disabled", true);
        formCMP.find(selectors.inputSubmit).addClass("--disable");
    }

    function showDownloadDocuemnts() {
        formProveedoresCMP.hide();
        $('.cmp-download.disabled').removeClass('disabled');
        $('#success-register-proveedores').parent().fadeIn();
    }

    function showSuccessMesage() {
        $('.container-new-form').hide();
        $('#success-register-become-proveedores').parent().fadeIn().removeClass('aem-GridColumn--default--hide');
    }

    function existUrl(textareaString) {
        const urlCheck = new RegExp("([a-zA-Z0-9]+://)?([a-zA-Z0-9_]+:[a-zA-Z0-9_]+@)?([a-zA-Z0-9.-]+\\.[A-Za-z]{2,4})(:[0-9]+)?(/.*)?");
        return urlCheck.test(textareaString)
    }

    function sendFormProveedores() {
        const form = document.getElementById('proveedores-form')

        var formData = new FormData(form);

        fetch($(form).attr('action'), {
            method: 'POST',
            body: new URLSearchParams(formData),
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            }
        }).then(function (response) {
            if (!response.ok) {
                throw new Error('Error en la respuesta de la solicitud.');
            }
            return response.json();
        }).then(function (jsonResponse) {
            console.log(jsonResponse);
            if (jsonResponse.success) {
                showDownloadDocuemnts();
                localStorage.setItem('allowDownload', jsonResponse.success)
            } else {

            }
        }).catch(function (error) {
            console.error('Error al enviar la solicitud: ', error);
        });
    }

    function sendFormBecomeProveedores() {

        const form = document.getElementById('become-proveedores-form');

        var formData = new FormData(form);

        fetch($(form).attr('action'), {
            method: 'POST',
            body: formData
        }).then(function (response) {
            if (!response.ok) {
                throw new Error('Error en la respuesta de la solicitud.');
            }
            return response.json();
        }).then(function (jsonResponse) {
            if (jsonResponse.success) {
                showSuccessMesage();
            } else {

            }
        }).catch(function (error) {
            console.error('Error al enviar la solicitud: ', error);
        });
    }

    function sendFormVideos() {

        fetch(document.getElementById('videos-form').action, {
            method: 'POST',
            body: new FormData(document.getElementById('videos-form'))
        }).then((response) => {
            if (!response.ok) {
                throw new Error(`HTTP error! Status: ${response.status}`);
            }
            return response.json();
        }).then((body) => {
            if (body.success) {
                localStorage.setItem('allowVideosMEM', true)
            }
            window.location.href = window.location.origin + body.redirectUrl;
        }).catch((error) => {
            console.error("Error send form videos: ", error);
        });
    }
    var doCounter = false;
    var detectUrls = false;

    var remainingCharacters = ' caracteres restantes',
        maxCharacters = ' Ha alcanzado el número máximo de caracteres',
        notURL = 'No se permiten links o urls';

    if (location.pathname.includes('/en/')) {
        remainingCharacters = ' remaining characters';
        maxCharacters = ' You have reached the maximum number of characters';
        notURL = 'Links or urls are not allowed';
    }

    if (localStorage.getItem('allowDownload')) showDownloadDocuemnts();

    if (formCMP.length > 0) {
        if (formCMPTextArea.length) {
            formCMPTextArea.attr("maxlength", "500");
            const maxlength = formCMPTextArea.attr("maxlength");
            var currentLength = formCMPTextArea.val() || formCMPTextArea.val().length || 0;
            formCMPTextArea.after("<span class='counter'>"
                + (Number(maxlength) - Number(currentLength))
                + remainingCharacters + "</span>");
        }

        formCMPTextArea.on("input keypress", function () {

            const maxlength = $(this).attr("maxlength");

            currentLength = $(this).val().length;
            $(this).siblings("span").show().text(Number(maxlength) - Number(currentLength) + remainingCharacters);

            if (currentLength >= maxlength) {
                disableButton();
                doCounter = false;
                $('.cmp-form-options__field[name="input-term"]').prop("checked", false);
                $(this).siblings("span").show().text(maxCharacters);
            } else {

                detectUrls = existUrl(formCMPTextArea.val());

                if (detectUrls) {
                    formCMPTextArea.siblings("span").show().attr("class", "error-url").text(notURL);
                    formCMP.find(selectors.inputTerms).prop("checked", false);
                    disableButton();
                } else {
                    $(".cmp-container .cmp-form-text__textarea .error-url").hide();
                }
            }
        });

        function onSubmit(event) {
            grecaptcha.ready(function () {
                grecaptcha.execute($('.g-recaptcha').data('sitekey'),
                    { action: 'homepage' }).then(function (token) {
                        $("#g-recaptcha-response").val(token);
                        formCMP.find(selectors.inputSubmit).attr('disabled', 'disabled').addClass('--disabled');
                        if (document.getElementById('videos-form')) {
                            sendFormVideos();
                        } else if (document.getElementById('contactenos-form')) {
                            document.getElementById('contactenos-form').submit();
                        } else if (document.getElementById('proveedores-form')) {
                            sendFormProveedores();
                        } else if (document.getElementById('become-proveedores-form')) {
                            sendFormBecomeProveedores();
                        }
                    });
            });
        }

        $(document).on('submit', '#videos-form', function (event) {
            event.preventDefault();
        });

        formCMP.find(selectors.inputSubmit).click(function (evt) {
            evt.preventDefault();
            onSubmit(evt);
        });

        //if form video is unlocked, block button
        if (localStorage.getItem('allowVideosMEM') === "true") {
            formVideosCMP.find(selectors.inputTerms).attr("disabled", true);
            formVideosCMP.find(selectors.inputTerms).addClass("--disable");
            formVideosHideCMP.addClass("hide");
        }

        function validarInputFormulario($this) {
            if ($this.val()) {
                isInputValid = true;
                if ($this.is('[type="email"]') && !$this.hasClass("invalid")) {
                    if (regexEmail.test($this.val())) {
                    } else {
                        isInputValid = false;
                    }
                } else if ($this.is('[type="number"]') && $this.is(":invalid") || $this.hasClass("invalid")) {
                    isInputValid = false;
                }
            } else if ($this.attr('required')) {
                isInputValid = false;
            } else {
                isInputValid = false;
            }
        }

        function validaFormulario(formElemnt, $this) {
            let isValidFormRequeridos = true;
            const checksConsumo = !!$('input[type="radio"]:checked').length,
                checkTeminos = $(selectors.inputTerms).is(':checked'),
                isFormvideo = formVideosCMP.length,
                isFormProveedores = formProveedoresCMP.length,
                isFormBecomeProveedores = formBecomeProveedoresCMP.length;
            $(formElemnt + ' [required]').each(function () {
                validarInputFormulario($(this));
                isValidFormRequeridos = isInputValid && isValidFormRequeridos;
            });
            if (isValidFormRequeridos && !existUrl(formCMPTextArea.val()) && checkTeminos && checksConsumo) {
                ableButton();
            } else if (isValidFormRequeridos && checkTeminos && (isFormvideo || isFormProveedores || isFormBecomeProveedores)) {
                ableButton();
            } else disableButton();

        }

        $('#contactenos-form input, #contactenos-form textarea').on('input', function (e) {
            validaFormulario('#contactenos-form', e.target);
        });

        $('input[type="checkbox"], input[type="radio"]').on('change', function (e) {
            const idForm = formCMP.attr('id')
            validaFormulario('#' + idForm, e.target);
        });

        formVideosCMP.find('input').on('input', function (e) {
            validaFormulario(selectors.formVideos, e.target);
        });

        formProveedoresCMP.find('input').on('input', function (e) {
            validaFormulario(selectors.formProveedores, e.target);
        });
        formBecomeProveedoresCMP.find('input').on('input', function (e) {
            validaFormulario(selectors.formBecomeProveedores, e.target);
        });

        $('input[name="company"]').on('input', function () {
            const thisValue = $(this).val();
            if (this._tippy) this._tippy.hide();
            if (thisValue && regexEmail.test(thisValue)) {
                $(this).addClass('invalid');
                if (this._tippy) {
                    this._tippy.setProps({
                        content: $(this).next().text()
                    });
                    this._tippy.show();
                } else {
                    $(this).next().show();
                }
                disableButton();
            } else {
                $(this).next().hide();
                $(this).removeClass('invalid');
            }
        });

        disableButton();

        $('input[type="email"]').on('input', function () {
            const emailsAllowed = $(this).data('emailreject').split(';'),
                thisServiceEmail = ($(this).val().split('@')[1] || '').split('.')[0];
            $(this).next().hide();
            $(this).removeClass('invalid');
            if (this._tippy) this._tippy.hide();

            if ((emailsAllowed && thisServiceEmail && emailsAllowed.includes(thisServiceEmail)) ||
                !regexEmail.test($(this).val())) {
                $(this).addClass('invalid');
                if (this._tippy) {
                    this._tippy.setProps({
                        content: $(this).next().text()
                    });
                    this._tippy.show();
                } else {
                    $(this).next().show();
                }
            }
            validaFormulario('#' + formCMP.attr('id'), this);
        });

        function validateLength($this, cleanError, hideTooltip) {
            const thisValue = $($this).val(),
                minValueLength = $($this).data('length-min');
            if (cleanError) $($this).removeClass('invalid');
            $($this).next().next().hide();
            if (cleanError && $this._tippy) $this._tippy.hide();
            if (thisValue.length < minValueLength) {
                $($this).addClass('invalid');
                if ($this._tippy) {
                    $this._tippy.setProps({
                        content: $($this).next().next().text()
                    });
                    $this._tippy.show();
                } else {
                    $($this).next().next().show();
                }
            }
            validaFormulario('#' + formCMP.attr('id'), $this);
        }

        $('input[data-length-min]').on('input', function (evt) {
            validateLength(evt.target, true);
        });

        $('input[name="first_name"], input[name="last_name"]').on('input focusout', function (evt) {
            const firstName = $('input[name="first_name"]').val().trim(),
                secondName = $('input[name="last_name"]').val().trim();
            $('input[name="first_name"], input[name="last_name"]').removeClass('invalid');
            $('input[name="first_name"] + .error-input, input[name="last_name"] + .error-input').hide();

            if (tippy) tippy.hideAll();
            if (firstName && secondName && firstName.toLowerCase() === secondName.toLowerCase()) {
                $(this).addClass('invalid');
                if (this._tippy) {
                    this._tippy.setProps({
                        content: $(this).next().text()
                    });
                    this._tippy.show();
                } else {
                    $(this).next().show();
                }
                validateLength(evt.target, undefined, false);
                return true;
            }

            validateLength(evt.target);
        });

        const textButton = $('#contactenos-form .button button').text();
        $('#contactenos-form .button button').html('<span>' + textButton + '</span>')
        $('#contactenos-form .button').on('click', 'span', function () {
            validaFormulario('#contactenos-form');
            if ($('.invalid').length) {
                $('.invalid')[0].focus();
                $('.invalid')[0]._tippy.show();
                return
            }
        });

        AOS.init({
            duration: 1000,
        });

    }

    $("input[type=file]").on('change', function () {
        const labelFile = $(this).next();
        if (this.files.length) {
            const fileSize = this.files[0].size;
            if (fileSize < MAX_FILE_SIZE_BYTES) {
                labelFile.text(this.files[0].name);
            } else {
                labelFile.text(labelFile.data('size-file-exceded'));
                $(this).val(null);
            }
        } else {
            labelFile.text(labelFile.data('empty-file'));
        }
    });


})(jQuery);
