const nevativeRegex = {
    alphawithspace: /[^a-zA-Z\u00c0-\u017e ]/g,
    alphanumericwithspace: /[^a-zA-Z0-9\u00c0-\u017e ]/g,
    numeric: /[^0-9]/g,
    company: /[^a-zA-Z\u00c0-\u017e0-9\- ]/g
}

function keypressCustomValidate(event, regexStr) {
    if (event.which == 8 || (event.which === 35 && event.which <= 40)) return;
    var regex = new RegExp(regexStr);
    var key = String.fromCharCode(!event.charCode ? event.which : event.charCode);

    if (!key || !event.which || event.which == 0) key = event.originalEvent.data;
    if (!key && event.which == 0 && event.charCode) return false;

    if (!regex.test(key)) {
        event.preventDefault();
        event.stopPropagation();
        return false;
    }
}

function keyupCustomValidate(e, regex, regex2) {
    var pastedData = $(e.currentTarget).val();

    const regxDuplicado = /\b(\w+)\1\b/g;
    if (regex.test(pastedData)) {
        pastedData = pastedData.replace(regex, '');
        let matches;
        if ((matches = regxDuplicado.exec(pastedData)) !== null) pastedData = matches[1];
    }

    if (regex2) pastedData = pastedData.replace(regex2, '');
    $(e.target).val(pastedData);
}

function excentKeys(key) {
    return key == 8 ||
        key == 0 ||
        key == 9 ||
        key == 91 ||
        key == 92 ||
        (key > 15 && key < 20) ||
        (key > 32 && key < 47);
}

function isTextSelected(input) {
    if (typeof input.selectionStart == "number") {
        return input.selectionStart == 0 && input.selectionEnd == input.value.length;
    } else if (typeof document.selection != "undefined") {
        input.focus();
        return document.selection.createRange().text == input.value;
    }
}

$('input[data-length-max]').on('keydown', function (evt) {
    var keyPressed = evt.which || evt.keyCode;
    if (excentKeys(keyPressed)) return true;

    var tamElement = $(this).val().length;

    if (tamElement > Number($(this).attr("data-length-max")) - 1) {
        if (isTextSelected(this)) return true;

        evt.stopPropagation();
        evt.preventDefault();
        return false;
    }
    return tamElement <= Number($(this).attr("data-length-max"));
});

$('input').on('paste', function (evt) {
    evt.preventDefault();
    let pastedText = (evt.originalEvent.clipboardData || window.clipboardData).getData('text');
    const maxlength = $(this).attr("data-length-max");
    const textValidate = $(this).attr("data-textvalidate");

    if (textValidate) pastedText = pastedText.replace(nevativeRegex[textValidate], '');
    maxlength ? $(this).val(pastedText.substring(0, Number(maxlength))) :
        $(this).val(pastedText);
});

$('[data-textvalidate="alphawithspace"]').on('input keypress', function (event) {
    keypressCustomValidate(event, '^[a-zA-Z\u00c0-\u017e ]$');
}).bind('keyup blur', function (e) {
    keyupCustomValidate(e, /[^a-zA-Z\u00c0-\u017e ]/g, /[×÷]/g);
});

$('[data-textvalidate="alphanumericwithspace"]').on('input keypress', function (event) {
    keypressCustomValidate(event, '^[a-zA-Z0-9\u00c0-\u017e ]$');
}).bind('keyup blur', function (e) {
    keyupCustomValidate(e, /[^a-zA-Z0-9\u00c0-\u017e ]/g, /[×÷]/g);
});

$('[data-textvalidate="numeric"]').on('input keypress', function (event) {
    keypressCustomValidate(event, '^[0-9]$');
}).bind('keyup blur', function (e) {
    keyupCustomValidate(e, /[^0-9]/g);
});

$('[data-textvalidate="company"]').on('input keypress', function (event) {
    keypressCustomValidate(event, '^[a-zA-Z\u00c0-\u017e0-9\- ]+$');
}).bind('keyup blur', function (e) {
    keyupCustomValidate(e, /[^a-zA-Z\u00c0-\u017e0-9\- ]/g);
});
