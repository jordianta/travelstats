var flightsStatsByYear;
var flightsStatsByCarrier;

function initializeAll() {

    $.when(
        loadJson("/api/stats/flights/year"),
        loadJson("/api/stats/flights/carrier"),
        loadJson("/api/flights"),
        loadJson("/api/stats/airports")
    ).done(function (yearResponse, carrierResponse, flightsResponse, airportsResponse) {
        flightsStatsByYear = yearResponse[0];
        flightsStatsByCarrier = carrierResponse[0];

        createSummaryCards(airportsResponse[0]);
        createAverageData();
        createFlightStatsTable();
        createYearCharts();
        createCarrierCharts();
        createAllFlightsTable(flightsResponse[0]);
        createAirportsStatsTable(airportsResponse[0]);

        $("#tabs").tabs();
    });
}

function createSummaryCards(airportsStats) {
    $("#totalFlights").text(numberWithThousandSeparator(sum(yearValues("flights"))));
    $("#totalDistance").text(numberWithThousandSeparator(sum(yearValues("distance"))));
    $("#totalHours").text(numberWithThousandSeparator(Math.round(sum(yearValues("time")))));
    $("#totalAirports").text(airportsStats.length);
}

// Makes the canvas as wide as its card. Must run before the tabs hide the content.
function getChartContext(canvasId) {
    var canvas = $("#" + canvasId).get(0);
    canvas.width = $(canvas).parent().width();
    canvas.height = Math.max(260, Math.min(420, Math.round(canvas.width * 0.7)));
    return canvas.getContext("2d");
}

function createAverageData() {
    $.each(flightsStatsByYear, function (i, flightStat) {
        flightStat.average = Math.ceil(flightStat.distance / flightStat.flights);
    });
}

function yearValues(field) {
    return flightsStatsByYear.map(function (flightStat) {
        return flightStat[field];
    });
}

function sum(values) {
    return values.reduce(function (total, value) {
        return total + value;
    }, 0);
}

function createFlightStatsTable() {

    var fields = ["flights", "distance", "average", "time", "averageTime"];
    var max = {};
    var min = {};

    $.each(fields, function (i, field) {
        max[field] = Math.max.apply(null, yearValues(field));
        min[field] = Math.min.apply(null, yearValues(field));
    });

    var total = {
        "year": "Total",
        "flights": sum(yearValues("flights")),
        "distance": sum(yearValues("distance")),
        "time": sum(yearValues("time"))
    };
    total.average = Math.ceil(total.distance / total.flights);
    total.averageTime = total.time / total.flights;

	$('#flightsSummary').DataTable( {
		"data": flightsStatsByYear.concat(total),
		"columns": [
			{ "data": "year" },
			{ "data": "flights" },
			{ "data": "distance" },
			{ "data": "average" },
			{ "data": "time" },
			{ "data": "averageTime" }
		],
		"dom": "rtip",
		"pageLength": 30,
       // "scrollY": 800,
		"orderClasses": true,
		"columnDefs": [{
						  "targets": [0,1],
						  "className": "flightsSummaryColumn"
						},
						{
						  "targets": [2,3],
						  "className": "flightsSummaryColumn",
						  "render": function ( data, type, row, meta ) {
                              return numberWithThousandSeparator(data) + ($.isNumeric(data) ? " Km" : "");
                          },
						},
                        {
                          "targets": [4,5],
                          "className": "flightsSummaryColumn",
                          "render": function ( data, type, row, meta ) {
                               if($.isNumeric(data)) {
                                   var rounded = Math.round(data * 10) / 10;
                                   return rounded + " Hours"
                          	   }
                          }
                        }
		],
		"createdRow": function( row, data, dataIndex ) {
            if ( data['year'] == "Total" ) {
                $(row).addClass( 'flightsSummaryTotal' );
            }
            $.each(fields, function (i, field) {
                var cell = $('td', row).eq(i + 1);
                if (data[field] == max[field]) {
                    cell.addClass('flightsSummaryMax');
                }
                if (data[field] == min[field]) {
                    cell.addClass('flightsSummaryMin');
                }
            });
        }
	});
}

function createAllFlightsTable(allFlights) {

	$('#allFlights').DataTable( {
		"data": allFlights,
		"columns": [
		    { "data": "date" },
			{ "data": "number" },
			{ "data": "origin"},
			{ "data": "destination"},
			{ "data": "carrier.name" },
			{ "data": "distance" },
			{ "data": "duration" }
		],
		"dom": "rtip",
		"pageLength": 25,
		"orderClasses": true,
		"columnDefs": [{
						  "targets": [0],
						  "className": "allFlightsColumnRight",
						  "type": "date-euro",
						  "width": "5%"
						},
						{
                          "targets": [1],
                          "className": "allFlightsColumnRight",
                          "width": "5%"
                        },
                        {
                          "targets": [2],
                          "className": "allFlightsColumnLeft",
                          "render": function ( data, type, row, meta ) {
                            return data.name + ' (' + data.iataCode + ')';
                          },
                          "width": "15%"
                        },
                        {
                          "targets": [3],
                          "className": "allFlightsColumnLeft",
                          "render": function ( data, type, row, meta ) {
                            return data.name + ' (' + data.iataCode + ')';
                          },
                          "width": "15%"
                        },
                        {
                          "targets": [4],
                          "className": "allFlightsColumnLeft",
                          "width": "10%"
                        },
                        {
                          "targets": [5],
                          "className": "allFlightsColumnRight",
                          "width": "5%",
                          "render": function ( data, type, row, meta ) {
                              return numberWithThousandSeparator(data) + ($.isNumeric(data) ? " Km" : "");
                          },
                        },
                        {
                          "targets": [6],
                          "className": "allFlightsColumnRight",
                          "width": "5%"
                        }
		]
	});
}

function createAirportsStatsTable(airportsStats) {

	$('#airportsSummary').DataTable( {
		"data": airportsStats,
		"columns": [
		    { "data": "name" },
			{ "data": "origin"},
			{ "data": "destination"},
			{ "data": "total" }
		],
		"dom": "rtip",
		"pageLength": 25,
		"orderClasses": true,
		"columnDefs": [{
						  "targets": [0],
						  "className": "airportsSummaryColumnLeft",
						  "width": "5%"
						},
						{
                          "targets": [1],
                          "className": "airportsSummaryColumnRight",
                          "width": "5%"
                        },
                        {
                          "targets": [2],
                          "className": "airportsSummaryColumnRight",
                          "width": "15%"
                        },
                        {
                          "targets": [3],
                          "className": "airportsSummaryColumnRight",
                          "width": "15%"
                        }
		]
	});
}

function createYearCharts() {
    createYearChart("flights", "Flights By Year", "yearFlightsChart");
    createYearChart("distance", "Distance By Year", "yearDistanceChart");
    createYearChart("average", "Average By Year", "yearAverageChart");
    createYearChart("time", "Time By Year", "yearTimeChart");
    createYearChart("averageTime", "Average Time By Year", "yearTimeAverageChart", roundOneDecimal);
}

// One point for each year between the first and the last; years without flights worth 0
function createYearChart(field, title, canvasId, format) {
    var labels = [];
    var values = [];
    var lastYear = flightsStatsByYear[flightsStatsByYear.length - 1].year;

    for (var year = flightsStatsByYear[0].year; year <= lastYear; year++) {
        var stat = flightsStatsByYear.find(function (flightStat) {
            return flightStat.year == year;
        });
        var value = stat ? stat[field] : 0;

        labels.push(year);
        values.push(format ? format(value) : value);
    }

    createLineChart(values, labels, title, canvasId);
}

function createCarrierCharts() {
    createCarrierChart("flights", "Flights By Carrier", "carrierFlightsChart");
    createCarrierChart("distance", "Distance By Carrier", "carrierDistanceChart");
    createCarrierChart("average", "Average By Carrier", "carrierAverageChart");
    createCarrierChart("time", "Time By Carrier", "timeCarrierChart");
    createCarrierChart("averageTime", "Average Time By Carrier", "timeCarrierAverageChart", roundOneDecimal);
}

function createCarrierChart(field, title, canvasId, format) {
    var labels = [];
    var values = [];

    $.each(flightsStatsByCarrier, function (i, flightStat) {
        labels.push(flightStat.carrier);
        values.push(format ? format(flightStat[field]) : flightStat[field]);
    });

    createBarChart(values, labels, title, canvasId);
}

function roundOneDecimal(value) {
    return Math.round(value * 10) / 10;
}

function createLineChart(dataValues, labelsValues, labelName, canvasID) {	
	
	var data = {
		labels: labelsValues,
		datasets: [
			{
				label: labelName,
				fillColor: "#DBEAFE",
				strokeColor: "#2563EB",
				pointColor: "#F59E0B",
				pointStrokeColor: "#2563EB",
				pointHighlightFill: "#F59E0B",
				pointHighlightStroke: "#2563EB",
				data: dataValues
			}]
	};
		
	var ctx = getChartContext(canvasID);
	
	var myLineChart = new Chart(ctx).Line(data, lineOptions);	
}

function createBarChart(dataValues, labelsValues, labelName, canvasID) {
	
	var data = {
		labels: labelsValues,
		datasets: [
			{
				label: labelName,
				fillColor: "#DBEAFE",
				strokeColor: "#2563EB",
				highlightFill: "#F59E0B",
				highlightStroke: "#0B2E59",
				data: dataValues
			}]
	};
		
	var ctx = getChartContext(canvasID);
	
	var myBarChart = new Chart(ctx).Bar(data, barOptions);	
}
