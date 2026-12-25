var DEFAULT_ANIMATION_SPEED = 3000;
var MAP_CONTAINER = "map-canvas";
var DATA_MAP_CONTAINER ="datamaps-container";
var BUBBLE_RADIUS = 10;
var BUBBLE_COLOR_ORIGIN = "#DBEAFE";//"rgba(184,33,58, 0.75)";
var BUBBLE_COLOR_DESTINATION = "#DBEAFE";//"rgba(184,33,58, 0.75)";//"rgba(255, 0, 0, 0.75)";
var BUBBLE_COLOR_POINT = "#0B2E59";
var MAXIMUM_NUMBER_OF_ARCHES = 0; // if 0 --> no maximum number of arches
var FILL_COLOR = "#E2E8F0";
var YEARS = []; // filled from the flights
// One color per year, repeated when there are more years than colors
var YEAR_PALETTE = ["#2563EB", "#F59E0B", "#10B981", "#EF4444", "#8B5CF6", "#06B6D4",
    "#EC4899", "#84CC16", "#F97316", "#0B2E59", "#14B8A6", "#A16207"];

var YEARS_COLORS = [];

function getYearsColors() {
    return YEARS.map(function (year, i) {
        return {"year": year, "color": YEAR_PALETTE[i % YEAR_PALETTE.length]};
    });
}

var currentPointers = [];
var flights = [];
var selectedYears = [];
var tmpArchInsertedTimeOut;
var currentAnimationSpeed = DEFAULT_ANIMATION_SPEED;
var animated = true;
var mapContainerOriginalWidth;
var mapContainerOriginalHeight;

function initializeAll() {

    mapContainerOriginalWidth = document.getElementById(MAP_CONTAINER).clientWidth;
    mapContainerOriginalHeight = document.getElementById(MAP_CONTAINER).clientHeight;

    loadJson("/api/flights").done(function (loadedFlights) {
        flights = loadedFlights;
        YEARS = getFlightYears(flights);
        YEARS_COLORS = getYearsColors();
        createYearFilters();

        setEvents();
        checkAllYearsSelectors();
        initializeMap();
    });
}

// Sorted list of the years that have at least one flight
function getFlightYears(flights) {
    var years = $.map(flights, function (flight) {
        return Number(flight.date.split("-")[2]);
    });

    return Array.from(new Set(years)).sort();
}

// Adds one button for each year
function createYearFilters() {
    $.each(YEARS, function (i, year) {
        $("<button type='button'>").attr("id", "checkYear" + year).text(year).appendTo("#yearFilters");
    });
}

// Selected years are filled with their color, the others are grey
function paintYearButton($button, year, selected) {
    $button.css({
        "background-color": selected ? getColor(year) : FILL_COLOR,
        "color": selected ? "#FFFFFF" : ""
    });
}


function initializeMap() {

    document.getElementById(MAP_CONTAINER).innerHTML ="";
    document.getElementById(DATA_MAP_CONTAINER).innerHTML ="";

    //adapt sizes to the screen
    var mapWidth =  mapContainerOriginalWidth * 0.95;
    var mapHeight =  mapContainerOriginalHeight * 0.95;


    var map = new Datamap({
        element: document.getElementById(MAP_CONTAINER),
        projection: 'mercator',
        height: mapHeight,
        width: mapWidth,
		fills: {
		  defaultFill: FILL_COLOR
		},
		responsive: true
    });
	
	currentPointers = [];

    archChargeFlights(map);
}

function getColor(year) {
	
	var color = "#000000";
	
	
	$.each(YEARS_COLORS, function(index, element) {
		if(element.year == year) {
			color = element.color;			
		}		
	});

    return color;
}

function archChargeFlights(map) {
    var archsInMap = [];
    var archArray = [];

    $.each(flights, function (i, flight) {

        var orig = flight.origin.iataCode;
        var origName = flight.origin.name;
        var dest = flight.destination.iataCode;
        var destName = flight.destination.name;
		
		var date = flight.date.split("-");
		var day = date[0];
		var month = date[1];
		var year = date[2];
		
		if($.inArray(year, selectedYears) >= 0) {
		
			var dateString = ('0' + day).slice(-2) + "/" + ('0' + month).slice(-2) + "/" + year;

			var arch = {
				origin: {
					latitude: flight.origin.latitude,
					longitude: flight.origin.longitude
				},
				destination: {
					latitude: flight.destination.latitude,
					longitude: flight.destination.longitude
				},
				options: {
					strokeWidth: 2,
					strokeColor: getColor(year),
					greatArc: true
				},
				originCity: orig,
				originCityName: origName,
				destinationCity: dest,
				destinationCityName: destName,
				date:dateString,
				distance:flight.distance,
				carrier:flight.carrier.name,
				flightYear:year
			};

			archArray.push(arch);
		}
    });
	
	archArray.reverse();

    tempArchInsert(map, archArray, archsInMap);
}

function tempArchInsert(map, archsToInsert, archsInserted) {

    if (archsToInsert.length > 0) {
        var insertedArchsNumber = archsInserted.length;
        if(MAXIMUM_NUMBER_OF_ARCHES!=0 && insertedArchsNumber>=MAXIMUM_NUMBER_OF_ARCHES){
            archsInserted = [];
        }

        var arch = archsToInsert.pop();

        archsInserted.push(arch);

        clearCityLabels();


        //paint the flight data into the lower panel
		if(animated) {
			$("#depCityFlightInfoPanel").html(arch.originCityName);
			$("#depCodeCityFlightInfoPanel").html("(" + arch.originCity + ")");
			$("#arrCityFlightInfoPanel").html(arch.destinationCityName);
			$("#arrCodeCityFlightInfoPanel").html("(" + arch.destinationCity + ")");
			$("#depDateFlightInfoPanel").html(arch.date);
			$("#carrierFlightInfoPanel").html(arch.carrier);
			$("#distanceFlightInfoPanel").html(numberWithThousandSeparator(arch.distance) + " km");		
			
			$(".flightInfoPanel").show();
		}

        createBubbles(map, arch.origin.latitude, arch.origin.longitude, arch.destination.latitude, arch.destination.longitude);

        //insert the arch into the map
        map.arc(archsInserted, {
            greatArc: true,
            animationSpeed: currentAnimationSpeed
        });


        tmpArchInsertedTimeOut = setTimeout(function () {
            tempArchInsert(map, archsToInsert, archsInserted)
        }, currentAnimationSpeed);

    }else{
		
		map.bubbles(currentPointers, {
            highlightOnHover: false
			}
		);
		
		clearCityLabels();
		
		hideFlightPanel();	
		
    }
}

function clearCityLabels() {
    $("#"+DATA_MAP_CONTAINER).html("");
}

function hideFlightPanel() {
	$(".flightInfoPanel").hide();
	$("#flightImageContainer").hide();
}

function createBubbles(map, latOrigin, lngOrigin, latDestination, lngDestination) {

    var bubbleOrigin = { name: "", radius: BUBBLE_RADIUS, color: BUBBLE_COLOR_ORIGIN, latitude: latOrigin, longitude: lngOrigin};
    var bubbleDestination = { name: "", radius: BUBBLE_RADIUS, color: BUBBLE_COLOR_DESTINATION, latitude: latDestination, longitude: lngDestination};

    var bubblePointOrigin = { name: "", radius: 3, color: BUBBLE_COLOR_POINT, borderColor:BUBBLE_COLOR_POINT, latitude: latOrigin, longitude: lngOrigin};
    var bubblePointDestination = { name: "", radius: 3, color: BUBBLE_COLOR_POINT, borderColor:BUBBLE_COLOR_POINT, latitude: latDestination, longitude: lngDestination};

    currentPointers.push(bubblePointOrigin);
    currentPointers.push(bubblePointDestination);

    var bubbles = [];

    bubbles.push(bubbleOrigin);
    bubbles.push(bubbleDestination);
    bubbles = bubbles.concat(currentPointers);

    map.bubbles(bubbles,
        {
            highlightOnHover: false
        }
    );
}

function setEvents() {
	 
	$("[id^=checkYear]").click(function() {
		
		var initializeMapFlag = selectedYears.length <= 0;

		var id = $(this).attr('id');

		var year = id.substring(id.indexOf("checkYear") + 9);
		
		clearTimeout(tmpArchInsertedTimeOut);

		if($.inArray(year, selectedYears) >= 0) {
			
			paintYearButton($(this), year, false);
			selectedYears.splice(selectedYears.indexOf(year), 1);
			
			if(selectedYears.length <= 0) {
				hideFlightPanel();
			}
			
			if(animated) {
				initializeMap();
			} else {
				$("[id=datamaps-arc-" + year + "]").each(function() {
					$(this).css("visibility", "hidden");
				});
			}			
		} else {
			paintYearButton($(this), year, true);
			selectedYears.push(year);
			
			if(animated) {
				initializeMap();
			} else {
				$("[id=datamaps-arc-" + year + "]").each(function() {
					$(this).css("visibility", "visible");
				});
			}
		}
	});	
	
	$("#checkAll").click(function() {
		
		if(animated) {		
			clearTimeout(tmpArchInsertedTimeOut);
			checkAllYearsSelectors();
			initializeMap();
		
		} else {
			checkAllYearsSelectors();
			showAllArchs();
		}
	});	

	$("#checkClear").click(function() {
		
		selectedYears = [];		
		
		$("[id^=checkYear]").each(function() {
			paintYearButton($(this), null, false);
		});
		
		hideFlightPanel();
		clearTimeout(tmpArchInsertedTimeOut);
		
		if(animated) {
			selectedYears = [];
			initializeMap();
			
		} else {
			hideFlightPanel();
			hideAllArchs();
		}
	});	

	$("#checkAnimated").click(function() {
		
		if(animated) {
			animated = false;
			currentAnimationSpeed = 0;
			$(this).attr("class", "checkAnimated-unselected");
		} else {
			animated = true;
			currentAnimationSpeed = DEFAULT_ANIMATION_SPEED;
			$(this).attr("class", "checkAnimated-selected");
		}
		checkAllYearsSelectors();
		clearTimeout(tmpArchInsertedTimeOut);
		initializeMap();
	});
}

function showAllArchs() {
	$("[id^=datamaps-arc-]").each(function() {
		$(this).css("visibility", "visible");
	});
}

function hideAllArchs() {
	$("[id^=datamaps-arc-]").each(function() {
		$(this).css("visibility", "hidden");
	});
}

function checkAllYearsSelectors() {

	selectedYears = [];	
	 
	$("[id^=checkYear]").each(function() {

		var id = $(this).attr('id');

		var year = id.substring(id.indexOf("checkYear") + 9);

		paintYearButton($(this), year, true);
		
		selectedYears.push(year);
	});
}