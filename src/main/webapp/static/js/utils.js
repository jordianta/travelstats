function numberWithThousandSeparator(x) {
    return x.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ".");
}

function logout() {
	$("#logoutForm").submit();
}

// Loads a JSON resource from the API. Returns a promise.
function loadJson(url) {
    return $.getJSON(url).fail(function (request, status, error) {
        console.error("Could not load " + url + ": " + request.status + " " + error);
    });
}
