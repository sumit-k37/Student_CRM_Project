// Counselor Dashboard Module
const counselorDashboard = {
    // Make handleAddLead accessible globally
    handleAddLead: async function(e) {
        if (e) {
            e.preventDefault();
        }
        
        console.log('=== HANDLE ADD LEAD CALLED ===');
        const username = localStorage.getItem('username');
        console.log('Username from localStorage:', username);
        
        // Check if user is logged in
        if (!username) {
            showError('Please login first to add leads');
            return;
        }
        
        // Inline validation for required fields
        const studentName = document.getElementById('counselor-lead-name').value.trim();
        const phone = document.getElementById('counselor-lead-phone').value.trim();
        const email = document.getElementById('counselor-lead-email').value.trim();
        
        // Clear previous error messages
        this.clearValidationErrors();
        
        let hasError = false;
        
        if (!studentName) {
            this.showValidationError('counselor-lead-name', 'Student Name is required');
            hasError = true;
        }
        
        if (!phone) {
            this.showValidationError('counselor-lead-phone', 'Phone is required');
            hasError = true;
        } else if (!/^\d{10}$/.test(phone)) {
            this.showValidationError('counselor-lead-phone', 'Phone must be 10 digits');
            hasError = true;
        }
        
        if (!email) {
            this.showValidationError('counselor-lead-email', 'Email is required');
            hasError = true;
        } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            this.showValidationError('counselor-lead-email', 'Please enter a valid email');
            hasError = true;
        }
        
        if (hasError) {
            return;
        }
        
        const leadData = {
            studentName: studentName,
            phone: phone,
            email: email,
            course: document.getElementById('counselor-lead-course').value || '',
            college: document.getElementById('counselor-lead-college').value || '',
            university: document.getElementById('counselor-lead-university').value || '',
            qualification: document.getElementById('counselor-lead-qualification').value || '',
            location: document.getElementById('counselor-lead-location').value || '',
            source: document.getElementById('counselor-lead-source').value,
            username: username
        };

        console.log('Lead Data:', leadData);

        try {
            const response = await counselorAPI.addLead(leadData);
            console.log('API Response:', response);
            
            if (response.success) {
                showSuccess('Lead added successfully! ✓');
                document.getElementById('add-lead-form').reset();
                // Refresh leads list in background without switching tabs
                await this.loadMyLeads();
            } else {
                throw new Error(response.message || 'Unknown error occurred');
            }
        } catch (error) {
            console.error('Error adding lead:', error);
            showError('Failed to add lead: ' + error.message);
        }
    },
    currentTab: 'counselor-overview',

    init() {
        console.log('=== COUNSELOR DASHBOARD INIT CALLED ==='); // Debug log
        if (!this._initialized) {
            this._initialized = true;
            this.bindEvents();
            this.setupModalHandlers();
        }
        const role = (typeof currentUser !== 'undefined' && currentUser && currentUser.role || '').toLowerCase();
        if (role === 'counselor') {
            // Force load overview data
            this.loadOverview();
            this.loadTab('counselor-overview');
        }
    },

    bindEvents() {
        // Menu buttons for counselor dashboard
        const menuBtns = document.querySelectorAll('#counselor-dashboard .menu-btn');
        menuBtns.forEach(btn => {
            btn.addEventListener('click', (e) => {
                const tab = e.target.dataset.tab;
                this.switchTab(tab);
            });
        });

        // Add lead form
        this.bindAddLeadForm();

        // Refresh leads button
        const refreshLeadsBtn = document.getElementById('refresh-leads-btn');
        if (refreshLeadsBtn) {
            refreshLeadsBtn.addEventListener('click', () => this.loadMyLeads());
        }

        // Add call record button
        const addCallRecordBtn = document.getElementById('add-call-record-btn');
        if (addCallRecordBtn) {
            addCallRecordBtn.addEventListener('click', () => this.showAddCallRecordModal());
        }

        // Add follow-up button
        const addFollowUpBtn = document.getElementById('add-follow-up-btn');
        if (addFollowUpBtn) {
            addFollowUpBtn.addEventListener('click', () => this.showAddFollowUpModal());
        }

        // Filters
        const statusFilter = document.getElementById('status-filter');
        const stageFilter = document.getElementById('stage-filter');
        if (statusFilter) {
            statusFilter.addEventListener('change', () => this.loadMyLeads());
        }
        if (stageFilter) {
            stageFilter.addEventListener('change', () => this.loadMyLeads());
        }
    },

    switchTab(tabName) {
        // Update menu active state
        const menuBtns = document.querySelectorAll('#counselor-dashboard .menu-btn');
        menuBtns.forEach(btn => {
            btn.classList.remove('active');
            if (btn.dataset.tab === tabName) {
                btn.classList.add('active');
            }
        });

        // Hide all tabs
        const tabs = document.querySelectorAll('#counselor-dashboard .tab-content');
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
                case 'counselor-overview':
                    await this.loadOverview();
                    break;
                case 'my-leads':
                    await this.loadMyLeads();
                    break;
                case 'add-lead':
                    this.bindAddLeadForm();
                    break;
                case 'call-records':
                    await this.loadCallRecords();
                    break;
                case 'follow-ups':
                    await this.loadFollowUps();
                    break;
                case 'performance':
                    await this.loadPerformance();
                    break;
            }
        } catch (error) {
            console.error(`Error loading ${tabName} tab:`, error);
            showError(`Failed to load ${tabName} data`);
        }
    },

    bindAddLeadForm() {
        if (this._addLeadBound) {
            return;
        }
        const addLeadForm = document.getElementById('add-lead-form');
        if (addLeadForm) {
            this._addLeadBound = true;
            addLeadForm.addEventListener('submit', this.handleAddLead.bind(this));
            console.log('Add lead form event handler bound');
        }
    },

    async loadOverview() {
        try {
            console.log('[Counselor] Loading overview...');
            const username = localStorage.getItem('username');
            console.log('[Counselor] Username:', username);
            
            const response = await counselorAPI.getMyStats(username);
            console.log('[Counselor] Stats Response:', response);
            
            if (response.success && response.stats) {
                this.renderCounselorStats(response.stats);
            } else {
                console.warn('[Counselor] Invalid stats response');
            }
            
            // Load notifications
            await this.loadNotifications();
        } catch (error) {
            console.error('[Counselor] Error loading counselor stats:', error);
        }
    },

    renderCounselorStats(stats) {
        const statsGrid = document.getElementById('counselor-stats-grid');
        statsGrid.innerHTML = '';

        const statCards = [
            { title: 'Today\'s New Enquiries', value: stats.todayNewEnquiries || 0, icon: '📞' },
            { title: 'Today\'s Follow-ups', value: stats.todayFollowUps || 0, icon: '📅' },
            { title: 'Missed Follow-ups', value: stats.missedFollowUps || 0, icon: '⚠️' },
            { title: 'Admissions Done', value: stats.admissionsDone || 0, icon: '✅' },
            { title: 'Pending Leads', value: stats.pendingLeads || 0, icon: '⏳' },
            { title: 'Total Calls Made', value: stats.totalCallsMade || 0, icon: '📝' },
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

    async loadNotifications() {
        try {
            const username = localStorage.getItem('username');
            // Get counselor ID from username - need to call counselor API first
            const counselorResponse = await counselorAPI.getMyStats(username);
            if (counselorResponse.success && counselorResponse.stats.counselorId) {
                const counselorId = counselorResponse.stats.counselorId;
                const response = await notificationAPI.getCounselorNotifications(counselorId);
                if (response.success) {
                    this.renderNotifications(response.notifications);
                }
            }
        } catch (error) {
            console.error('Error loading notifications:', error);
        }
    },

    renderNotifications(notifications) {
        const notificationsContainer = document.getElementById('counselor-notifications');
        if (!notificationsContainer) {
            // Create notifications container if it doesn't exist
            const overviewTab = document.getElementById('counselor-overview-tab');
            const notifDiv = document.createElement('div');
            notifDiv.id = 'counselor-notifications';
            notifDiv.className = 'notifications-section';
            notifDiv.innerHTML = '<h3>Notifications</h3>';
            overviewTab.appendChild(notifDiv);
            return this.renderNotifications(notifications);
        }

        if (notifications.length === 0) {
            notificationsContainer.innerHTML = '<h3>Notifications</h3><p>No notifications at this time.</p>';
            return;
        }

        let html = '<h3>Notifications</h3><div class="notifications-list">';
        notifications.forEach(notif => {
            const typeClass = notif.type.toLowerCase().replace('_', '-');
            html += `
                <div class="notification-item notification-${typeClass}">
                    <div class="notification-type">${notif.type.replace('_', ' ')}</div>
                    <div class="notification-message">${notif.message}</div>
                    ${notif.scheduledTime ? `<div class="notification-time">${new Date(notif.scheduledTime).toLocaleString()}</div>` : ''}
                </div>
            `;
        });
        html += '</div>';
        notificationsContainer.innerHTML = html;
    },

    async loadMyLeads() {
        try {
            console.log('[Counselor] Loading my leads...');
            const username = localStorage.getItem('username');
            console.log('[Counselor] Username:', username);
            
            const statusFilter = document.getElementById('status-filter')?.value || '';
            const stageFilter = document.getElementById('stage-filter')?.value || '';
            console.log('[Counselor] Filters - Status:', statusFilter, 'Stage:', stageFilter);

            const response = await counselorAPI.getMyLeads(username, statusFilter, stageFilter);
            console.log('[Counselor] My Leads Response:', response);
            
            if (response.success && response.leads) {
                this.renderMyLeads(response.leads);
            } else {
                console.warn('[Counselor] No leads in response');
                this.renderMyLeads([]);
            }
        } catch (error) {
            console.error('[Counselor] Error loading my leads:', error);
        }
    },

    renderMyLeads(leads) {
        const leadsTable = document.getElementById('my-leads-table');
        leadsTable.innerHTML = '';

        if (leads.length === 0) {
            leadsTable.innerHTML = '<p>No leads found.</p>';
            return;
        }

        const table = document.createElement('table');
        table.className = 'data-table';
        table.innerHTML = `
            <thead>
                <tr>
                    <th>Name</th>
                    <th>Phone</th>
                    <th>Email</th>
                    <th>Course</th>
                    <th>Stage</th>
                    <th>Status</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody></tbody>
        `;

        const tbody = table.querySelector('tbody');
        leads.forEach(lead => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${lead.studentName || lead.name}</td>
                <td>${lead.phone}</td>
                <td>${lead.email}</td>
                <td>${lead.course || '-'}</td>
                <td><span class="stage-badge stage-${lead.stage}">${lead.stage}</span></td>
                <td><span class="status-badge status-${lead.status}">${lead.status}</span></td>
                <td>
                    <button class="btn btn-sm btn-primary" onclick="counselorDashboard.updateLeadStatus(${lead.enquiryId})">Update</button>
                    <button class="btn btn-sm btn-secondary" onclick="counselorDashboard.addCallRecord(${lead.enquiryId})">Call</button>
                    <button class="btn btn-sm btn-info" onclick="counselorDashboard.scheduleFollowUp(${lead.enquiryId})">Follow-up</button>
                    <button class="btn btn-sm btn-success" onclick="counselorDashboard.convertToAdmission(${lead.enquiryId}, '${lead.studentName || lead.name}', '${lead.course || ''}')">Admit</button>
                    <button class="btn btn-sm btn-warning" onclick="counselorDashboard.viewActivityTimeline(${lead.enquiryId}, '${lead.studentName || lead.name}')">Timeline</button>
                </td>
            `;
            tbody.appendChild(row);
        });

        leadsTable.appendChild(table);
    },

    showValidationError(fieldId, message) {
        const field = document.getElementById(fieldId);
        if (!field) {
            console.error('Field not found:', fieldId);
            return;
        }
        
        // Remove existing error if any
        const existingError = field.parentNode.querySelector('.validation-error');
        if (existingError) {
            existingError.remove();
        }
        
        // Add error message directly after field
        const errorDiv = document.createElement('div');
        errorDiv.className = 'validation-error';
        errorDiv.style.color = '#dc3545';
        errorDiv.style.fontSize = '0.875rem';
        errorDiv.style.marginTop = '0.25rem';
        errorDiv.textContent = message;
        field.parentNode.insertBefore(errorDiv, field.nextSibling);
        
        // Add red border to field
        field.style.borderColor = '#dc3545';
    },

    clearValidationErrors() {
        const errorMessages = document.querySelectorAll('.validation-error');
        errorMessages.forEach(error => error.remove());
        
        const fields = document.querySelectorAll('#add-lead-form input, #add-lead-form select');
        fields.forEach(field => {
            field.style.borderColor = '';
        });
    },

    async loadCallRecords() {
        try {
            const username = localStorage.getItem('username');
            const response = await counselorAPI.getMyCallRecords(username);
            if (response.success) {
                this.renderCallRecords(response.callRecords);
            }
        } catch (error) {
            console.error('Error loading call records:', error);
        }
    },

    renderCallRecords(callRecords) {
        const callRecordsTable = document.getElementById('call-records-table');
        callRecordsTable.innerHTML = '';

        if (callRecords.length === 0) {
            callRecordsTable.innerHTML = '<p>No call records found.</p>';
            return;
        }

        const table = document.createElement('table');
        table.className = 'data-table';
        table.innerHTML = `
            <thead>
                <tr>
                    <th>Date</th>
                    <th>Lead Name</th>
                    <th>Phone</th>
                    <th>Status</th>
                    <th>Remarks</th>
                </tr>
            </thead>
            <tbody></tbody>
        `;

        const tbody = table.querySelector('tbody');
        callRecords.forEach(record => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${new Date(record.callDate).toLocaleDateString()}</td>
                <td>${record.leadName}</td>
                <td>${record.leadPhone}</td>
                <td><span class="status-badge status-${record.callStatus}">${record.callStatus}</span></td>
                <td>${record.remarks || '-'}</td>
            `;
            tbody.appendChild(row);
        });

        callRecordsTable.appendChild(table);
    },

    async loadFollowUps() {
        try {
            const username = localStorage.getItem('username');
            const response = await counselorAPI.getMyFollowUps(username);
            if (response.success) {
                this.renderFollowUps(response.followUps);
            }
        } catch (error) {
            console.error('Error loading follow-ups:', error);
        }
    },

    renderFollowUps(followUps) {
        const followUpsCalendar = document.getElementById('follow-ups-calendar');
        followUpsCalendar.innerHTML = '';

        if (followUps.length === 0) {
            followUpsCalendar.innerHTML = '<p>No follow-ups scheduled.</p>';
            return;
        }

        const list = document.createElement('div');
        list.className = 'follow-ups-list';
        
        followUps.forEach(followUp => {
            const item = document.createElement('div');
            item.className = 'follow-up-item';
            item.innerHTML = `
                <div class="follow-up-date">${new Date(followUp.followupDate).toLocaleDateString()}</div>
                <div class="follow-up-lead">${followUp.leadName}</div>
                <div class="follow-up-status">${followUp.status}</div>
                <div class="follow-up-remarks">${followUp.remarks || '-'}</div>
            `;
            list.appendChild(item);
        });

        followUpsCalendar.appendChild(list);
    },

    async loadPerformance() {
        try {
            const username = localStorage.getItem('username');
            const response = await counselorAPI.getMyPerformance(username);
            if (response.success) {
                this.renderPerformance(response.performance);
            }
        } catch (error) {
            console.error('Error loading performance:', error);
        }
    },

    renderPerformance(performance) {
        const performanceStats = document.getElementById('performance-stats');
        performanceStats.innerHTML = '';

        const stats = [
            { label: 'Total Calls Made', value: performance.totalCalls || 0 },
            { label: 'Leads Converted', value: performance.convertedLeads || 0 },
            { label: 'Conversion Rate', value: `${performance.conversionRate || 0}%` },
            { label: 'Follow-ups Completed', value: performance.completedFollowUps || 0 },
        ];

        stats.forEach(stat => {
            const statElement = document.createElement('div');
            statElement.className = 'performance-stat';
            statElement.innerHTML = `
                <h4>${stat.label}</h4>
                <p class="stat-value">${stat.value}</p>
            `;
            performanceStats.appendChild(statElement);
        });
    },

    async populateLeadSelect(selectId, selectedLeadId) {
        const select = document.getElementById(selectId);
        if (!select) return;
        select.innerHTML = '<option value="">Select Lead</option>';
        try {
            const username = localStorage.getItem('username');
            const response = await counselorAPI.getMyLeads(username);
            const leads = (response.success && response.leads) ? response.leads : [];
            this._leadOptions = leads;
            leads.forEach(lead => {
                const option = document.createElement('option');
                option.value = lead.enquiryId;
                option.textContent = `${lead.studentName || lead.name || ''} - ${lead.phone || ''}`;
                select.appendChild(option);
            });
            if (selectedLeadId) {
                select.value = String(selectedLeadId);
            }
        } catch (error) {
            console.error('Error loading leads for select:', error);
        }
    },

    async showAddCallRecordModal(leadId) {
        const modal = document.getElementById('call-record-modal');
        const dateInput = document.getElementById('call-record-date');

        await this.populateLeadSelect('call-record-lead', leadId);
        dateInput.value = new Date().toISOString().slice(0, 16);

        modal.style.display = 'block';
    },

    async showAddFollowUpModal(leadId) {
        const modal = document.getElementById('follow-up-modal');
        const dateInput = document.getElementById('follow-up-date');

        await this.populateLeadSelect('follow-up-lead', leadId);
        dateInput.value = new Date().toISOString().slice(0, 16);

        modal.style.display = 'block';
    },

    async showAdmissionModal(leadId, studentName, course) {
        const modal = document.getElementById('admission-modal');
        const nameInput = document.getElementById('admission-student-name');
        const courseInput = document.getElementById('admission-course');

        await this.populateLeadSelect('admission-lead', leadId);
        nameInput.value = studentName || '';
        courseInput.value = course || '';

        modal.style.display = 'block';
    },

    onAdmissionLeadChange() {
        const leadId = document.getElementById('admission-lead')?.value;
        const lead = (this._leadOptions || []).find(l => String(l.enquiryId) === String(leadId));
        if (lead) {
            document.getElementById('admission-student-name').value = lead.studentName || lead.name || '';
            document.getElementById('admission-course').value = lead.course || '';
        }
    },

    async handleCallRecordSubmit(e) {
        e.preventDefault();
        
        console.log('handleCallRecordSubmit called');
        
        const callRecordData = {
            leadId: document.getElementById('call-record-lead').value,
            callType: document.getElementById('call-record-type').value,
            callOutcome: document.getElementById('call-record-outcome').value,
            callDate: document.getElementById('call-record-date').value,
            followUpDate: document.getElementById('call-record-followup-date').value || null,
            notes: document.getElementById('call-record-notes').value || ''
        };

        console.log('Call Record Data:', callRecordData);

        try {
            if (!callRecordData.leadId) {
                throw new Error('Lead ID is required. Please select a lead first.');
            }
            
            const username = localStorage.getItem('username');
            const response = await counselorAPI.addCallRecord(callRecordData.leadId, username, callRecordData);
            console.log('API Response:', response);
            
            if (response.success) {
                showSuccess('Call record added successfully! ✓');
                document.getElementById('call-record-form').reset();
                document.getElementById('call-record-modal').style.display = 'none';
                this.loadCallRecords();
            } else {
                throw new Error(response.message || 'Failed to add call record');
            }
        } catch (error) {
            console.error('Error adding call record:', error);
            showError('Failed to add call record: ' + error.message);
        }
    },

    async handleFollowUpSubmit(e) {
        e.preventDefault();
        
        console.log('handleFollowUpSubmit called');
        
        const followUpData = {
            leadId: document.getElementById('follow-up-lead').value,
            type: document.getElementById('follow-up-type').value,
            scheduledDate: document.getElementById('follow-up-date').value,
            notes: document.getElementById('follow-up-notes').value || ''
        };

        console.log('Follow-up Data:', followUpData);

        try {
            if (!followUpData.leadId) {
                throw new Error('Lead ID is required. Please select a lead first.');
            }
            
            const username = localStorage.getItem('username');
            const response = await counselorAPI.addFollowUp(followUpData.leadId, username, followUpData);
            console.log('API Response:', response);
            
            if (response.success) {
                showSuccess('Follow-up scheduled successfully! ✓');
                document.getElementById('follow-up-form').reset();
                document.getElementById('follow-up-modal').style.display = 'none';
                this.loadFollowUps();
            } else {
                throw new Error(response.message || 'Failed to schedule follow-up');
            }
        } catch (error) {
            console.error('Error scheduling follow-up:', error);
            showError('Failed to schedule follow-up: ' + error.message);
        }
    },

    async handleAdmissionSubmit(e) {
        e.preventDefault();
        
        console.log('handleAdmissionSubmit called');
        
        const admissionData = {
            leadId: document.getElementById('admission-lead').value,
            course: document.getElementById('admission-course').value,
            fee: document.getElementById('admission-fee').value,
            paymentMode: document.getElementById('admission-payment-mode').value,
            remarks: document.getElementById('admission-remarks').value || ''
        };

        console.log('Admission Data:', admissionData);

        try {
            if (!admissionData.leadId) {
                throw new Error('Lead ID is required. Please select a lead first.');
            }
            
            const username = localStorage.getItem('username');
            const response = await counselorAPI.convertToAdmission(
                admissionData.leadId, 
                username, 
                admissionData
            );
            console.log('API Response:', response);
            
            if (response.success) {
                showSuccess('Lead converted to admission successfully! ✓');
                document.getElementById('admission-form').reset();
                document.getElementById('admission-modal').style.display = 'none';
                this.loadMyLeads();
            } else {
                throw new Error(response.message || 'Failed to convert to admission');
            }
        } catch (error) {
            console.error('Error converting to admission:', error);
            showError('Failed to convert to admission: ' + error.message);
        }
    },

    updateLeadStatus(leadId) {
        const newStatus = prompt('Enter new status (NEW_ENQUIRY, CONTACTED, INTERESTED, DEMO_SCHEDULED, FOLLOW_UP, ADMISSION_CONFIRMED, FEES_PAID, STUDENT_ENROLLED, NOT_INTERESTED, LOST):');
        const newStage = prompt('Enter new stage (Open, CNR, Call_Back, Stage_2, Stage_2_5, Admission_done):');
        
        if (newStatus && newStage) {
            this.performStatusUpdate(leadId, newStatus, newStage);
        }
    },

    async performStatusUpdate(leadId, status, stage) {
        try {
            const username = localStorage.getItem('username');
            const response = await counselorAPI.updateLeadStatus(leadId, username, status, stage);
            if (response.success) {
                showSuccess('Lead status updated successfully!');
                this.loadMyLeads();
            } else {
                throw new Error(response.message);
            }
        } catch (error) {
            showError('Failed to update lead status: ' + error.message);
        }
    },

    addCallRecord(leadId) {
        this.showAddCallRecordModal(leadId);
    },

    scheduleFollowUp(leadId) {
        this.showAddFollowUpModal(leadId);
    },

    convertToAdmission(leadId, studentName, course) {
        this.showAdmissionModal(leadId, studentName, course);
    },

    async viewActivityTimeline(leadId, studentName) {
        try {
            const response = await activityLogAPI.getActivitiesByLead(leadId);
            if (response.success) {
                this.showActivityTimelineModal(studentName, response.activities);
            } else {
                showError('Failed to load activity timeline');
            }
        } catch (error) {
            console.error('Error loading activity timeline:', error);
            showError('Failed to load activity timeline');
        }
    },

    showActivityTimelineModal(studentName, activities) {
        // Create modal if it doesn't exist
        let modal = document.getElementById('activity-timeline-modal');
        if (!modal) {
            modal = document.createElement('div');
            modal.id = 'activity-timeline-modal';
            modal.className = 'modal';
            modal.style.display = 'block';
            modal.innerHTML = `
                <div class="modal-content">
                    <span class="close" id="activity-timeline-modal-close">&times;</span>
                    <h3>Activity Timeline - ${studentName}</h3>
                    <div id="activity-timeline-content" class="activity-timeline-content"></div>
                </div>
            `;
            document.body.appendChild(modal);

            // Add close handler
            document.getElementById('activity-timeline-modal-close').addEventListener('click', () => {
                modal.style.display = 'none';
            });

            // Close on outside click
            window.addEventListener('click', (e) => {
                if (e.target === modal) {
                    modal.style.display = 'none';
                }
            });
        } else {
            modal.style.display = 'block';
            modal.querySelector('h3').textContent = `Activity Timeline - ${studentName}`;
        }

        const content = document.getElementById('activity-timeline-content');
        if (activities.length === 0) {
            content.innerHTML = '<p>No activity recorded for this lead.</p>';
            return;
        }

        let html = '<div class="timeline">';
        activities.forEach(activity => {
            html += `
                <div class="timeline-item">
                    <div class="timeline-date">${new Date(activity.timestamp).toLocaleString()}</div>
                    <div class="timeline-action">${activity.action}</div>
                    <div class="timeline-user">By: ${activity.user}</div>
                    ${activity.details ? `<div class="timeline-details">${activity.details}</div>` : ''}
                </div>
            `;
        });
        html += '</div>';
        content.innerHTML = html;
    },

    setupModalHandlers() {
        // Call record modal
        const callRecordModal = document.getElementById('call-record-modal');
        const callRecordClose = document.getElementById('call-record-modal-close');
        const callRecordForm = document.getElementById('call-record-form');

        if (callRecordClose) {
            callRecordClose.addEventListener('click', () => {
                callRecordModal.style.display = 'none';
            });
        }

        if (callRecordForm) {
            callRecordForm.addEventListener('submit', this.handleCallRecordSubmit.bind(this));
        }

        // Follow-up modal
        const followUpModal = document.getElementById('follow-up-modal');
        const followUpClose = document.getElementById('follow-up-modal-close');
        const followUpForm = document.getElementById('follow-up-form');

        if (followUpClose) {
            followUpClose.addEventListener('click', () => {
                followUpModal.style.display = 'none';
            });
        }

        if (followUpForm) {
            followUpForm.addEventListener('submit', this.handleFollowUpSubmit.bind(this));
        }

        // Admission modal
        const admissionModal = document.getElementById('admission-modal');
        const admissionClose = document.getElementById('admission-modal-close');
        const admissionForm = document.getElementById('admission-form');

        if (admissionClose) {
            admissionClose.addEventListener('click', () => {
                admissionModal.style.display = 'none';
            });
        }

        if (admissionForm) {
            admissionForm.addEventListener('submit', this.handleAdmissionSubmit.bind(this));
        }

        const admissionLeadSelect = document.getElementById('admission-lead');
        if (admissionLeadSelect) {
            admissionLeadSelect.addEventListener('change', () => this.onAdmissionLeadChange());
        }

        // Close modals on outside click
        window.addEventListener('click', (e) => {
            if (e.target === callRecordModal) {
                callRecordModal.style.display = 'none';
            }
            if (e.target === followUpModal) {
                followUpModal.style.display = 'none';
            }
            if (e.target === admissionModal) {
                admissionModal.style.display = 'none';
            }
        });
    }
};
