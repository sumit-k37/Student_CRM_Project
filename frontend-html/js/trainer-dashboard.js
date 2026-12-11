// Trainer Dashboard Module
const trainerDashboard = {
    currentTab: 'trainer-overview',

    init() {
        console.log('=== TRAINER DASHBOARD INIT CALLED ===');
        if (!this._initialized) {
            this._initialized = true;
            this.bindEvents();
        }
        const role = (typeof currentUser !== 'undefined' && currentUser && currentUser.role || '').toLowerCase();
        if (role === 'trainer') {
            // Force load overview data
            this.loadOverview();
            this.loadTab('trainer-overview');
        }
    },

    bindEvents() {
        // Menu buttons for trainer dashboard
        const menuBtns = document.querySelectorAll('#trainer-dashboard .menu-btn');
        menuBtns.forEach(btn => {
            btn.addEventListener('click', (e) => {
                const tab = e.target.dataset.tab;
                this.switchTab(tab);
            });
        });
    },

    switchTab(tabName) {
        // Update menu active state
        const menuBtns = document.querySelectorAll('#trainer-dashboard .menu-btn');
        menuBtns.forEach(btn => {
            btn.classList.remove('active');
            if (btn.dataset.tab === tabName) {
                btn.classList.add('active');
            }
        });

        // Hide all tabs
        const tabs = document.querySelectorAll('#trainer-dashboard .tab-content');
        tabs.forEach(tab => tab.classList.remove('active'));

        // Show selected tab
        const selectedTab = document.getElementById(`${tabName}-tab`);
        if (selectedTab) {
            selectedTab.classList.add('active');
        }

        this.currentTab = tabName;
        this.loadTab(tabName);
    },

    async loadTab(tabName) {
        try {
            switch (tabName) {
                case 'trainer-overview':
                    await this.loadOverview();
                    break;
                case 'trainer-students':
                    await this.loadStudents();
                    break;
                case 'trainer-attendance':
                    await this.loadAttendance();
                    break;
            }
        } catch (error) {
            console.error(`Error loading ${tabName} tab:`, error);
            showError(`Failed to load ${tabName} data`);
        }
    },

    async loadOverview() {
        try {
            const username = localStorage.getItem('username');
            const response = await trainerAPI.getTrainerStats(username);
            if (response.success) {
                this.renderStats(response.stats);
            }
        } catch (error) {
            console.error('Error loading trainer stats:', error);
        }
    },

    renderStats(stats) {
        const statsGrid = document.getElementById('trainer-stats-grid');
        statsGrid.innerHTML = '';

        const statCards = [
            { title: 'Total Students', value: stats.totalStudents || 0, icon: '👨‍🎓' },
            { title: 'Active Students', value: stats.activeStudents || 0, icon: '✅' },
            { title: 'Average Attendance', value: `${stats.avgAttendance || 0}%`, icon: '📊' },
            { title: 'Total Classes', value: stats.totalClasses || 0, icon: '📅' },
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
    },

    async loadStudents() {
        try {
            const username = localStorage.getItem('username');
            const response = await trainerAPI.getMyStudents(username);
            if (response.success) {
                this.renderStudents(response.students);
            }
        } catch (error) {
            console.error('Error loading students:', error);
            showError('Failed to load students');
        }
    },

    renderStudents(students) {
        const tbody = document.getElementById('trainer-students-table');
        tbody.innerHTML = '';

        if (students.length === 0) {
            tbody.innerHTML = '<p>No students assigned yet.</p>';
            return;
        }

        const table = document.createElement('table');
        table.className = 'table table-striped';
        table.innerHTML = `
            <thead>
                <tr>
                    <th>Name</th>
                    <th>Phone</th>
                    <th>Email</th>
                    <th>Course</th>
                    <th>Attendance %</th>
                    <th>Status</th>
                </tr>
            </thead>
            <tbody>
                ${students.map(student => `
                    <tr>
                        <td>${student.name}</td>
                        <td>${student.phone}</td>
                        <td>${student.email}</td>
                        <td>${student.course}</td>
                        <td>${student.attendancePercentage || 0}%</td>
                        <td><span class="status-badge ${getStatusBadgeClass(student.status)}">${student.status}</span></td>
                    </tr>
                `).join('')}
            </tbody>
        `;
        tbody.appendChild(table);
    },

    async loadAttendance() {
        try {
            const username = localStorage.getItem('username');
            const response = await trainerAPI.getMyStudents(username);
            if (response.success) {
                this.renderAttendance(response.students);
            }
        } catch (error) {
            console.error('Error loading attendance:', error);
            showError('Failed to load attendance');
        }
    },

    renderAttendance(students) {
        const tbody = document.getElementById('trainer-attendance-table');
        tbody.innerHTML = '';

        if (students.length === 0) {
            tbody.innerHTML = '<p>No students assigned yet.</p>';
            return;
        }

        const table = document.createElement('table');
        table.className = 'table table-striped';
        table.innerHTML = `
            <thead>
                <tr>
                    <th>Name</th>
                    <th>Course</th>
                    <th>Total Classes</th>
                    <th>Attended</th>
                    <th>Attendance %</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                ${students.map(student => `
                    <tr>
                        <td>${student.name}</td>
                        <td>${student.course}</td>
                        <td>${student.totalClasses || 0}</td>
                        <td>${student.attendedClasses || 0}</td>
                        <td>${student.attendancePercentage || 0}%</td>
                        <td>
                            <button class="btn btn-sm btn-success" onclick="trainerDashboard.markAttendance(${student.studentId}, true)">Present</button>
                            <button class="btn btn-sm btn-danger" onclick="trainerDashboard.markAttendance(${student.studentId}, false)">Absent</button>
                        </td>
                    </tr>
                `).join('')}
            </tbody>
        `;
        tbody.appendChild(table);
    },

    async markAttendance(studentId, attended) {
        try {
            const response = await studentAPI.markAttendance(studentId, attended);
            if (response.success) {
                showSuccess('Attendance marked successfully');
                this.loadAttendance();
            }
        } catch (error) {
            console.error('Error marking attendance:', error);
            showError('Failed to mark attendance');
        }
    }
};
