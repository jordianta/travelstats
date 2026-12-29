var editedAirportId;

function initializeAll() {

    var table = createAirportsTable();

    $('#adminAirports tbody')
        .on('click', '.edit', function () {
            openEditor(table.row($(this).closest('tr')).data());
        })
        .on('click', '.delete', function () {
            deleteAirport(table, table.row($(this).closest('tr')).data());
        })
        .on('click', '.restore', function () {
            restoreAirport(table, table.row($(this).closest('tr')).data());
        });

    $('#airportFilter').on('change', function () {
        loadAirports(table);
    });

    $('#newAirport').on('click', function () {
        openEditor(null);
    });
    $('#cancelEdit').on('click', showList);

    $('#airportForm').on('submit', function (e) {
        e.preventDefault();
        saveAirport(table);
    });

    loadCountries();
    loadAirports(table);
}

function escapeHtml(value) {
    return $('<span>').text(value == null ? '' : value).html();
}

function createAirportsTable() {
    var text = {"render": escapeHtml, "defaultContent": ""};

    return $('#adminAirports').DataTable({
        "columns": [
            $.extend({"data": "iataCode"}, text),
            $.extend({"data": "name"}, text),
            $.extend({"data": "city"}, text),
            $.extend({"data": "country.name"}, text),
            {"data": "latitude"},
            {"data": "longitude"},
            {
                "data": null,
                "orderable": false,
                "searchable": false,
                "render": function () {
                    return showingDeleted() ? '<button type="button" class="restore">Restore</button>' :
                        '<button type="button" class="edit">Edit</button> ' +
                        '<button type="button" class="delete">Delete</button>';
                }
            }
        ],
        "order": [[0, "asc"]],
        "dom": "frtip",
        "pageLength": 25
    });
}

function showingDeleted() {
    return $('#airportFilter').val() === 'deleted';
}

function loadAirports(table) {
    // Emptied first, so the buttons of the other filter are never shown
    table.clear().draw();

    var deleted = showingDeleted();
    loadJson(deleted ? "/api/admin/airports/deleted" : "/api/airports").done(function (airports) {
        // Ignore the answer if the filter has changed while waiting
        if (deleted === showingDeleted()) {
            table.clear().rows.add(airports).draw();
        }
    });
}

function loadCountries() {
    loadJson("/api/countries").done(function (countries) {
        countries.sort(function (a, b) {
            return a.name.localeCompare(b.name);
        });

        var $select = $('#country').append('<option value=""></option>');
        $.each(countries, function (i, country) {
            $select.append($('<option>').val(country.id).text(country.name));
        });
    });
}

// Without an airport, the form creates a new one
function openEditor(airport) {
    $('#airportForm')[0].reset();
    editedAirportId = airport ? airport.id : null;
    $('#editorTitle').text(airport ? 'Edit airport' : 'New airport');

    if (airport) {
        $.each(['name', 'city', 'iataCode', 'latitude', 'longitude'], function (i, field) {
            $('#' + field).val(airport[field]);
        });
        $('#country').val(airport.country ? airport.country.id : '');
    }

    $('#airportList').prop('hidden', true);
    $('#airportEditor').prop('hidden', false);
}

function showList() {
    $('#airportEditor').prop('hidden', true);
    $('#airportList').prop('hidden', false);
}

function showError(message, response) {
    alert(response.responseJSON && response.responseJSON.detail || message);
    console.log(response);
}

function saveAirport(table) {
    var airport = {
        name: $('#name').val().trim(),
        city: $('#city').val().trim(),
        iataCode: $('#iataCode').val().toUpperCase(),
        latitude: $('#latitude').val(),
        longitude: $('#longitude').val(),
        country: {id: $('#country').val()}
    };

    var send = function () {
        $.ajax({
            type: editedAirportId ? "PUT" : "POST",
            url: "/api/admin/airports" + (editedAirportId ? "/" + editedAirportId : ""),
            data: JSON.stringify(airport),
            contentType: "application/json"
        }).done(function () {
            showList();
            loadAirports(table);
        }).fail(function (response) {
            showError("The airport could not be saved", response);
        });
    };

    if (!editedAirportId) {
        send();
        return;
    }

    // Changes to an airport with flights must be confirmed first
    withFlights(editedAirportId, function (flights) {
        if (flights.length) {
            confirmWithFlights("Saving these changes affects", flights, "Save", send);
        } else {
            send();
        }
    });
}

function deleteAirport(table, airport) {
    var name = airport.name + " (" + airport.iataCode + ")";
    var send = function () {
        $.ajax({
            type: "DELETE",
            url: "/api/admin/airports/" + airport.id
        }).done(function () {
            loadAirports(table);
        }).fail(function (response) {
            showError("The airport could not be deleted", response);
        });
    };

    withFlights(airport.id, function (flights) {
        if (flights.length) {
            confirmWithFlights("Deleting " + name + " hides it from the lists, and you can restore it later. It is used by", flights, "Delete", send);
        } else if (confirm("Delete the airport " + name + "? It has no flights. You can restore it later from the deleted airports.")) {
            send();
        }
    });
}

function restoreAirport(table, airport) {
    $.ajax({
        type: "POST",
        url: "/api/admin/airports/" + airport.id + "/restore"
    }).done(function () {
        loadAirports(table);
    }).fail(function (response) {
        showError("The airport could not be restored", response);
    });
}

// Nothing is changed if the flights of the airport cannot be checked
function withFlights(airportId, callback) {
    loadJson("/api/admin/airports/" + airportId + "/flights")
        .done(callback)
        .fail(function () {
            alert("The flights of this airport could not be checked");
        });
}

// Dialog with the affected flights; the operation only runs if it is confirmed
function confirmWithFlights(text, flights, action, onConfirm) {
    $('#warningText').text(text + " " + flights.length + (flights.length === 1 ? " flight:" : " flights:"));

    var $list = $('#warningFlights').empty();
    $.each(flights, function (i, row) {
        var flight = row.flight;
        $list.append($('<li>').text(flight.date + " " + (flight.number || "") + " " +
            flight.origin.iataCode + " - " + flight.destination.iataCode + " (" + row.owner + ")"));
    });

    var buttons = {};
    buttons[action] = function () {
        $(this).dialog('close');
        onConfirm();
    };
    buttons.Cancel = function () {
        $(this).dialog('close');
    };

    $('#flightsWarning').prop('hidden', false).dialog({
        title: "Please confirm",
        modal: true,
        width: Math.min(480, $(window).width() - 32),
        buttons: buttons
    });
}
