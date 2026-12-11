// Reports Module
const reports = {
    init() {
        console.log('=== REPORTS MODULE INIT CALLED ===');
        this.bindEvents();
    },

    bindEvents() {
        // Refresh reports button
        const refreshBtn = document.getElementById('refresh-reports-btn');
        if (refreshBtn) {
            refreshBtn.addEventListener('click', this.loadAllReports.bind(this));
        }
    },

    async loadAllReports() {
        try {
            await Promise.all([
                this.loadOverviewStats(),
                this.loadCounselorPerformance(),
                this.loadAdmissionsReport()
            ]);
        } catch (error) {
            console.error('Error loading reports:', error);
            showError('Failed to load reports');
        }
    },

    async loadOverviewStats() {
        try {
            const response = await reportsAPI.getOverviewStats();
            if (response.success) {
                this.renderOverviewStats(response.stats);
            }
        } catch (error) {
            console.error('Error loading overview stats:', error);
        }
    },

    renderOverviewStats(stats) {
        const statsGrid = document.getElementById('reports-stats-grid');
        statsGrid.innerHTML = '';

        const statCards = [
            { title: 'Total Enquiries', value: stats.totalEnquiries || 0, icon: '📞' },
            { title: 'Total Admissions', value: stats.totalAdmissions || 0, icon: '🎓' },
            { title: 'Total Counselors', value: stats.totalCounselors || 0, icon: '👥' },
            { title: 'Conversion Rate', value: `${stats.conversionRate || 0}%`, icon: '📈' },
        ];

        statCards.forEach(card => {
            const cardElement = document.createElement('div');
            cardElement.className = 'stat-card';
            cardElement.innerHTML = `
                <h3>${card.title}</h3>
                <p class="stat-number">${card.value}</p>
            `;
            statsGrid.appendChild(cardElement);
        });

        // Add stage breakdown
        if (stats.stageStats) {
            const stageSection = document.createElement('div');
            stageSection.className = 'report-breakdown';
            stageSection.innerHTML = '<h4>Lead Stage Breakdown</h4>';
            
            const stageList = document.createElement('ul');
            Object.entries(stats.stageStats).forEach(([stage, count]) => {
                const li = document.createElement('li');
                li.textContent = `${stage}: ${count}`;
                stageList.appendChild(li);
            });
            stageSection.appendChild(stageList);
            statsGrid.appendChild(stageSection);
        }

        // Add status breakdown
        if (stats.statusStats) {
            const statusSection = document.createElement('div');
            statusSection.className = 'report-breakdown';
            statusSection.innerHTML = '<h4>Lead Status Breakdown</h4>';
            
            const statusList = document.createElement('ul');
            Object.entries(stats.statusStats).forEach(([status, count]) => {
                const li = document.createElement('li');
                li.textContent = `${status}: ${count}`;
                statusList.appendChild(li);
            });
            statusSection.appendChild(statusList);
            statsGrid.appendChild(statusSection);
        }

        // Add source breakdown
        if (stats.sourceStats) {
            const sourceSection = document.createElement('div');
            sourceSection.className = 'report-breakdown';
            sourceSection.innerHTML = '<h4>Lead Source Breakdown</h4>';
            
            const sourceList = document.createElement('ul');
            Object.entries(stats.sourceStats).forEach(([source, count]) => {
                const li = document.createElement('li');
                li.textContent = `${source}: ${count}`;
                sourceList.appendChild(li);
            });
            sourceSection.appendChild(sourceList);
            statsGrid.appendChild(sourceSection);
        }
    },

    async loadCounselorPerformance() {
        try {
            const response = await reportsAPI.getCounselorPerformance();
            if (response.success) {
                this.renderCounselorPerformance(response.performanceData);
            }
        } catch (error) {
            console.error('Error loading counselor performance:', error);
        }
    },

    renderCounselorPerformance(performanceData) {
        const tableContainer = document.getElementById('counselor-performance-table');
        tableContainer.innerHTML = '';

        if (performanceData.length === 0) {
            tableContainer.innerHTML = '<p>No counselor performance data available.</p>';
            return;
        }

        const table = document.createElement('table');
        table.className = 'table table-striped';
        table.innerHTML = `
            <thead>
                <tr>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Assigned Leads</th>
                    <th>Converted</th>
                    <th>Conversion Rate</th>
                    <th>Stage Breakdown</th>
                </tr>
            </thead>
            <tbody>
                ${performanceData.map(counselor => {
                    const stageBreakdown = counselor.stageBreakdown || {};
                    return `
                    <tr>
                        <td>${counselor.name}</td>
                        <td>${counselor.email}</td>
                        <td>${counselor.totalAssignedLeads}</td>
                        <td>${counselor.convertedLeads}</td>
                        <td>${counselor.conversionRate}%</td>
                        <td>
                            <small>
                                Open: ${stageBreakdown.open || 0}, 
                                CNR: ${stageBreakdown.cnr || 0}, 
                                Call Back: ${stageBreakdown.call_back || 0}, 
                                Stage 2: ${stageBreakdown.stage_2 || 0}, 
                                Stage 2.5: ${stageBreakdown.stage_2_5 || 0}, 
                                Admission Done: ${stageBreakdown.admission_done || 0}
                            </small>
                        </td>
                    </tr>
                `;}).join('')}
            </tbody>
        `;
        tableContainer.appendChild(table);
    },

    async loadAdmissionsReport() {
        try {
            const response = await reportsAPI.getAdmissionsReport();
            if (response.success) {
                this.renderAdmissionsReport(response.report);
            }
        } catch (error) {
            console.error('Error loading admissions report:', error);
        }
    },

    renderAdmissionsReport(report) {
        const reportContainer = document.getElementById('admissions-report');
        reportContainer.innerHTML = '';

        const reportCard = document.createElement('div');
        reportCard.className = 'admissions-report-card';
        reportCard.innerHTML = `
            <h4>Admissions Summary</h4>
            <div class="report-stats">
                <div class="report-stat">
                    <label>Total Admissions:</label>
                    <span>${report.totalAdmissions}</span>
                </div>
                <div class="report-stat">
                    <label>Total Fee Collected:</label>
                    <span>₹${report.totalFeeCollected || 0}</span>
                </div>
                <div class="report-stat">
                    <label>Total Fee Pending:</label>
                    <span>₹${report.totalFeePending || 0}</span>
                </div>
            </div>
        `;
        reportContainer.appendChild(reportCard);

        // Add course breakdown
        if (report.courseBreakdown) {
            const courseSection = document.createElement('div');
            courseSection.className = 'report-breakdown';
            courseSection.innerHTML = '<h4>Course Breakdown</h4>';
            
            const courseList = document.createElement('ul');
            Object.entries(report.courseBreakdown).forEach(([course, count]) => {
                const li = document.createElement('li');
                li.textContent = `${course}: ${count} admissions`;
                courseList.appendChild(li);
            });
            courseSection.appendChild(courseList);
            reportContainer.appendChild(courseSection);
        }

        // Add status breakdown
        if (report.statusBreakdown) {
            const statusSection = document.createElement('div');
            statusSection.className = 'report-breakdown';
            statusSection.innerHTML = '<h4>Admission Status Breakdown</h4>';
            
            const statusList = document.createElement('ul');
            Object.entries(report.statusBreakdown).forEach(([status, count]) => {
                const li = document.createElement('li');
                li.textContent = `${status}: ${count}`;
                statusList.appendChild(li);
            });
            statusSection.appendChild(statusList);
            reportContainer.appendChild(statusSection);
        }
    }
};
