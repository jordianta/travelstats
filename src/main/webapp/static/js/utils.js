function numberWithThousandSeparator(x) {
    return x.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ".");
}

function logout() {
	$("#logoutForm").submit();
}

function loadJson(url) {
    var response = $.ajax({
        dataType: "json",
        url: url,
        async: false
    }).responseText;

    return JSON.parse(response);
}
