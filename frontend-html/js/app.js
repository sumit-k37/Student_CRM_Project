// Main Application Entry Point
document.addEventListener('DOMContentLoaded', function() {
    // Initialize all modules
    auth.init();
    users.init();
    lists.init();
    leads.init();
    counselorDashboard.init();
    trainerDashboard.init();
    studentDashboard.init();
    reports.init();

    console.log('Student CRM Admin Dashboard initialized');
});
