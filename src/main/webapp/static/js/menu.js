// Highlight the link of the current page in the top bar
$(document).ready(function () {
    var page = window.location.pathname.split('/').pop();

    // The root and /home also show the flights map
    if (page === '' || page === 'home') {
        page = 'flightsMap';
    }

    $('.admin-nav a[href="' + page + '"]').addClass('active').attr('aria-current', 'page');

    // All the admin sections belong to the "Admin" menu option
    if (page === 'adminAirports') {
        $('.topbar a[href="admin"]').addClass('active');
    }

    $('.topbar a[href="' + page + '"]').addClass('active').attr('aria-current', 'page');
});
