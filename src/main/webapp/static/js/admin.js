var editedFlightId;

function initializeAll() {

    var table = createAdminFlightsTable();

    $('#adminFlights tbody')
        .on('click', '.edit', function () {
            editFlight(table.row($(this).closest('tr')).data());
        })
        .on('click', '.delete', function () {
            deleteFlight(table, table.row($(this).closest('tr')).data());
        });

    $('#cancelEdit').on('click', showList);
    $('#swapAirports').on('click', swapAirports);

    $('#editFlightForm').on('submit', function (e) {
        e.preventDefault();
        saveFlight(table);
    });

    // The edit buttons only work once the airports and carriers are loaded
    $.when(loadJson("/api/airports"), loadJson("/api/carriers"))
        .done(function (airportsResponse, carriersResponse) {
            var airports = airportsResponse[0];
            var carriers = carriersResponse[0];

            createSelectOptionsForAirports(airports, "origin");
            createSelectOptionsForAirports(airports, "destination");
            createSelectOptionsForCarriers(carriers);
            setFieldHelpers(airports, carriers, true);
            loadFlights(table);
        });
}

// User names and flight numbers are typed by users, so they must not be read as HTML
function escapeHtml(value) {
    return $('<span>').text(value == null ? '' : value).html();
}

function describeAirport(airport) {
    return escapeHtml(airport.name + ' (' + airport.iataCode + ')');
}

function createAdminFlightsTable() {
    return $('#adminFlights').DataTable({
        "columns": [
            {"data": "owner", "render": escapeHtml},
            {"data": "flight.date", "type": "date-euro"},
            {"data": "flight.number", "render": escapeHtml},
            {"data": "flight.origin", "render": describeAirport},
            {"data": "flight.destination", "render": describeAirport},
            {"data": "flight.carrier.name", "render": escapeHtml},
            {"data": "flight.distance"},
            {"data": "flight.duration"},
            {
                "data": null,
                "orderable": false,
                "searchable": false,
                "defaultContent": '<button type="button" class="edit">Edit</button> ' +
                    '<button type="button" class="delete">Delete</button>'
            }
        ],
        "order": [[1, "desc"]],
        "dom": "frtip",
        "pageLength": 25
    });
}

function loadFlights(table) {
    loadJson("/api/admin/flights").done(function (flights) {
        // draw(false) keeps the current page
        table.clear().rows.add(flights).draw(false);
    });
}

function editFlight(row) {
    var flight = row.flight;
    editedFlightId = flight.id;

    $('#editOwner').text(row.owner);
    addMissingAirports([flight.origin, flight.destination]);
    setAirport("origin", flight.origin.id);
    setAirport("destination", flight.destination.id);
    setAirport("carrier", flight.carrier.id);
    // The server sends dd-mm-yyyy, but the date input expects yyyy-mm-dd
    $('#date').val(flight.date.split('-').reverse().join('-'));
    $('#number').val(flight.number);
    $('#distance').val(flight.distance);
    $('#duration').val(flight.duration);

    $('#flightList').prop('hidden', true);
    $('#flightEditor').prop('hidden', false);
}

// Deleted airports are not in the lists, so they are added just for this flight
function addMissingAirports(airports) {
    $('#origin, #destination').each(function () {
        var $select = $(this);
        $select.children('.deleted-airport').remove();

        $.each(airports, function (i, airport) {
            if (!$select.children('option[value="' + airport.id + '"]').length) {
                $('<option class="deleted-airport">').val(airport.id)
                    .text(airport.name + ' (' + airport.iataCode + ')')
                    .appendTo($select);
            }
        });
    });
}

function showList() {
    $('#flightEditor').prop('hidden', true);
    $('#flightList').prop('hidden', false);
}

function saveFlight(table) {
    var complete = $('#origin').val() && $('#destination').val() && $('#carrier').val() &&
        $('#date').val() && $('#distance').val() && $('#duration').val();

    if (!complete) {
        alert("Only the flight number can be left empty");
        return;
    }

    $.ajax({
        type: "PUT",
        url: "/api/admin/flights/" + editedFlightId,
        data: flightFormToJson("#editFlightForm"),
        contentType: "application/json"
    }).done(function () {
        showList();
        loadFlights(table);
    }).fail(function (e) {
        alert("The flight could not be saved");
        console.log(e);
    });
}

function deleteFlight(table, row) {
    var flight = row.flight;
    var question = "Delete the flight " + flight.origin.iataCode + " - " + flight.destination.iataCode +
        " of " + flight.date + " (user " + row.owner + ")?";

    if (!confirm(question)) {
        return;
    }

    $.ajax({
        type: "DELETE",
        url: "/api/admin/flights/" + flight.id
    }).done(function () {
        loadFlights(table);
    }).fail(function (e) {
        alert("The flight could not be deleted");
        console.log(e);
    });
}
