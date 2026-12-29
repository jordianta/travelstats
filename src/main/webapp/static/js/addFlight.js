function initializeAll() {

    $('#addFlightForm').on('submit', function (e) {
        e.preventDefault();
        addFlight();
    });

    $('#swapAirports').on('click', swapAirports);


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

    $.ajax({
        type: "POST",
        url: "/api/flights",
        data: formData,
        success: function () {
            alert("Flight added!")
        },
        error: function (e) {
            alert("Something was wrong...")
            console.log(e)
        },
        contentType: "application/json"
    });
}
