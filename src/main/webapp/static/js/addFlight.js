function initializeAll() {
    setTodayAsDate();

    $('#addFlightForm').on('submit', function (e) {
        e.preventDefault();
        addFlight();
    });

    $('#swapAirports').on('click', swapAirports);
    $('#returnFlight').on('click', prepareReturnFlight);
    $('#newFlight').on('click', prepareNewFlight);


    $.when(loadJson("/api/airports"), loadJson("/api/carriers"))
        .done(function (airportsResponse, carriersResponse) {
            var airports = airportsResponse[0];
            var carriers = carriersResponse[0];

            createSelectOptionsForAirports(airports, "origin");
            createSelectOptionsForAirports(airports, "destination");
            createSelectOptionsForCarriers(carriers);
            setFieldHelpers(airports, carriers);
        });
}

function addFlight() {
    var formData = flightFormToJson("#addFlightForm");
    // Read the summary before sending, in case the form changes while waiting
    var summary = readFlightSummary();
    var $submit = $("#addFlightForm input[type=submit]").prop("disabled", true);

    $.ajax({
        type: "POST",
        url: "/api/flights",
        data: formData,
        success: function () {
            showFlightAdded(summary);
        },
        error: function (e) {
            alert("Something was wrong...")
            console.log(e)
        },
        complete: function () {
            $submit.prop("disabled", false);
        },
        contentType: "application/json"
    });
}

function readFlightSummary() {
    var date = $("#date").val().split("-").reverse().join("/");
    var distance = $("#distance").val();

    return {
        origin: $("#origin option:selected").text(),
        destination: $("#destination option:selected").text(),
        details: [
            date,
            $("#carrier option:selected").text(),
            $("#number").val(),
            distance && numberWithThousandSeparator(distance) + " km",
            $("#duration").val()
        ].filter(Boolean).join(" · ")
    };
}

function showFlightAdded(summary) {
    $("#addedOrigin").text(summary.origin);
    $("#addedDestination").text(summary.destination);
    $("#addedDetails").text(summary.details);
    $("#flightAddedDialog")[0].showModal();
}

// Swaps the airports and keeps the carrier; the rest of the flight is different
function prepareReturnFlight() {
    swapAirports();
    $("#number, #duration").val("");
    setTodayAsDate();
    $("#flightAddedDialog")[0].close();
}

function prepareNewFlight() {
    $("#addFlightForm")[0].reset();
    $("#addFlightForm .custom-combobox input").val("");
    setTodayAsDate();
    $("#flightAddedDialog")[0].close();
}

// Uses the local date: toISOString() would give the UTC one
function setTodayAsDate() {
    var today = new Date();
    var month = String(today.getMonth() + 1).padStart(2, "0");
    var day = String(today.getDate()).padStart(2, "0");

    $("#date").val(today.getFullYear() + "-" + month + "-" + day);
}
