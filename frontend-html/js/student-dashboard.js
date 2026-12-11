// Student Dashboard Module
const studentDashboard = {
    currentTab: 'student-overview',

    init() {
        console.log('=== STUDENT DASHBOARD INIT CALLED ===');
        if (!this._initialized) {
            this._initialized = true;
            this.bindEvents();
        }
        const role = (typeof currentUser !== 'undefined' && currentUser && currentUser.role || '').toLowerCase();
        if (role === 'student') {
            // Force load overview data
            this.loadOverview();
            this.loadTab('student-overview');
        }
    },

    bindEvents() {
        // Menu buttons for student dashboard
        const menuBtns = document.querySelectorAll('#student-dashboard .menu-btn');
        menuBtns.forEach(btn => {
            btn.addEventListener('click', (e) => {
                const tab = e.target.dataset.tab;
                this.switchTab(tab);
            });
        });
    },

    switchTab(tabName) {
        // Update menu active state
        const menuBtns = document.querySelectorAll('#student-dashboard .menu-btn');
        menuBtns.forEach(btn => {
            btn.classList.remove('active');
            if (btn.dataset.tab === tabName) {
                btn.classList.add('active');
            }
        });

        // Hide all tabs
        const tabs = document.querySelectorAll('#student-dashboard .tab-content');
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
                case 'student-overview':
                    await this.loadOverview();
                    break;
                case 'student-details':
                    await this.loadDetails();
                    break;
                case 'student-attendance':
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
            const response = await studentAPI.getStudentByUsername(username);
            if (response.success) {
                this.renderStats(response.student);
            }
        } catch (error) {
            console.error('Error loading student stats:', error);
        }
    },

    renderStats(student) {
        const statsGrid = document.getElementById('student-stats-grid');
        statsGrid.innerHTML = '';

        const statCards = [
            { title: 'Course', value: student.course || 'N/A', icon: '📚' },
            { title: 'Total Classes', value: student.totalClasses || 0, icon: '📅' },
            { title: 'Attended Classes', value: student.attendedClasses || 0, icon: '✅' },
            { title: 'Attendance %', value: `${student.attendancePercentage || 0}%`, icon: '📊' },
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

    async loadDetails() {
        try {
            const username = localStorage.getItem('username');
            const response = await studentAPI.getStudentByUsername(username);
            if (response.success) {
                this.renderDetails(response.student);
            }
        } catch (error) {
            console.error('Error loading student details:', error);
            showError('Failed to load student details');
        }
    },

    renderDetails(student) {
        const detailsDiv = document.getElementById('student-details');
        detailsDiv.innerHTML = '';

        const detailsCard = document.createElement('div');
        detailsCard.className = 'details-card';
        detailsCard.innerHTML = `
            <h3>Student Information</h3>
            <div class="detail-row">
                <label>Name:</label>
                <span>${student.name}</span>
            </div>
            <div class="detail-row">
                <label>Email:</label>
                <span>${student.email}</span>
            </div>
            <div class="detail-row">
                <label>Phone:</label>
                <span>${student.phone}</span>
            </div>
            <div class="detail-row">
                <label>Course:</label>
                <span>${student.course}</span>
            </div>
            <div class="detail-row">
                <label>Trainer:</label>
                <span>${student.trainer ? student.trainer.name : 'Not Assigned'}</span>
            </div>
            <div class="detail-row">
                <label>Counselor:</label>
                <span>${student.counselor ? student.counselor.name : 'Not Assigned'}</span>
            </div>
            <div class="detail-row">
                <label>Status:</label>
                <span><span class="status-badge ${getStatusBadgeClass(student.status)}">${student.status}</span></span>
            </div>
            <div class="detail-row">
                <label>Enrollment Date:</label>
                <span>${formatDate(student.enrollmentDate)}</span>
            </div>
        `;
        detailsDiv.appendChild(detailsCard);
    },

    async loadAttendance() {
        try {
            const username = localStorage.getItem('username');
            const response = await studentAPI.getStudentByUsername(username);
            if (response.success) {
                this.renderAttendance(response.student);
            }
        } catch (error) {
            console.error('Error loading attendance:', error);
            showError('Failed to load attendance');
        }
    },

    renderAttendance(student) {
        const attendanceDiv = document.getElementById('student-attendance-display');
        attendanceDiv.innerHTML = '';

        const attendanceCard = document.createElement('div');
        attendanceCard.className = 'attendance-card';
        attendanceCard.innerHTML = `
            <h3>Attendance Summary</h3>
            <div class="attendance-stats">
                <div class="attendance-stat">
                    <label>Total Classes:</label>
                    <span>${student.totalClasses || 0}</span>
                </div>
                <div class="attendance-stat">
                    <label>Attended Classes:</label>
                    <span>${student.attendedClasses || 0}</span>
                </div>
                <div class="attendance-stat">
                    <label>Attendance Percentage:</label>
                    <span class="${student.attendancePercentage >= 75 ? 'text-success' : 'text-danger'}">${student.attendancePercentage || 0}%</span>
                </div>
            </div>
            <div class="attendance-progress">
                <label>Attendance Progress:</label>
                <div class="progress">
                    <div class="progress-bar ${student.attendancePercentage >= 75 ? 'bg-success' : 'bg-danger'}" 
                         style="width: ${student.attendancePercentage || 0}%"></div>
                </div>
            </div>
        `;
        attendanceDiv.appendChild(attendanceCard);
    }
};
