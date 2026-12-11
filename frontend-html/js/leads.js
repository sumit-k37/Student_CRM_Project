// Leads Management Module
const leads = {
    init() {
        console.log('=== LEADS MODULE INIT CALLED ===');
        this.bindModalEvents();
    },

    bindModalEvents() {
        // Lead modal
        const leadModal = document.getElementById('lead-modal');
        const leadModalClose = document.getElementById('lead-modal-close');
        const leadForm = document.getElementById('lead-form');

        if (leadModalClose) {
            leadModalClose.addEventListener('click', () => this.hideLeadModal());
        }

        if (leadForm) {
            leadForm.addEventListener('submit', this.handleLeadSubmit.bind(this));
        }

        // Import modal
        const importModal = document.getElementById('import-modal');
        const importModalClose = document.getElementById('import-modal-close');
        const importBtn = document.getElementById('import-btn');

        if (importModalClose) {
            importModalClose.addEventListener('click', () => this.hideImportModal());
        }

        if (importBtn) {
            importBtn.addEventListener('click', this.handleImport.bind(this));
        }

        // Search form
        const searchForm = document.getElementById('search-form');
        if (searchForm) {
            searchForm.addEventListener('submit', this.handleSearch.bind(this));
        }

        // Close modals when clicking outside
        window.addEventListener('click', (e) => {
            if (e.target === leadModal) {
                this.hideLeadModal();
            }
            if (e.target === importModal) {
                this.hideImportModal();
            }
        });
    },

    async loadLeads() {
        try {
            console.log('[Leads] Loading all leads...');
            const response = await leadsAPI.getAllLeads();
            console.log('[Leads] Response:', response);
            
            if (response.success && response.leads) {
                console.log('[Leads] Rendering', response.leads.length, 'leads');
                this.renderLeads(response.leads);
            } else {
                console.warn('[Leads] Invalid response format');
                this.renderLeads([]);
            }
        } catch (error) {
            console.error('[Leads] Error loading leads:', error);
            showError('Failed to load leads: ' + error.message);
            this.renderLeads([]);
        }
    },

    renderLeads(leads) {
        const tbody = document.getElementById('leads-tbody');
        tbody.innerHTML = '';

        leads.forEach(lead => {
            const counselorName = lead.assignedCounselor ? lead.assignedCounselor.name : 'Unassigned';
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${lead.studentName}</td>
                <td>${lead.phone}</td>
                <td>${lead.email}</td>
                <td>${lead.course}</td>
                <td>${lead.source}</td>
                <td><span class="status-badge ${this.getStatusBadgeClass(lead.status)}">${lead.status.replace('_', ' ')}</span></td>
                <td>${counselorName}</td>
                <td>
                    <button class="btn-sm" onclick="leads.viewLead(${lead.enquiryId})">View</button>
                    <button class="btn-sm" onclick="leads.editLead(${lead.enquiryId})">Edit</button>
                    <button class="btn-sm btn-danger" onclick="leads.deleteLead(${lead.enquiryId})">Delete</button>
                </td>
            `;
            tbody.appendChild(row);
        });
    },

    getStatusBadgeClass(status) {
        const statusMap = {
            'NEW_ENQUIRY': 'status-new',
            'CONTACTED': 'status-contacted',
            'INTERESTED': 'status-interested',
            'DEMO_SCHEDULED': 'status-demo',
            'FOLLOW_UP': 'status-followup',
            'ADMISSION_CONFIRMED': 'status-admission',
            'FEES_PAID': 'status-paid',
            'STUDENT_ENROLLED': 'status-enrolled',
            'NOT_INTERESTED': 'status-not-interested',
            'LOST': 'status-lost'
        };
        return statusMap[status] || 'status-new';
    },

    showAddLeadModal() {
        document.getElementById('lead-modal-title').textContent = 'Add New Lead';
        document.getElementById('lead-id').value = '';
        document.getElementById('lead-form').reset();
        document.getElementById('lead-modal').style.display = 'flex';
    },

    showImportModal() {
        document.getElementById('csv-data').value = '';
        document.getElementById('import-modal').style.display = 'flex';
    },

    async viewLead(leadId) {
        try {
            const response = await leadsAPI.getAllLeads();
            if (response.success) {
                const lead = response.leads.find(l => l.enquiryId === leadId);
                if (lead) {
                    const counselorName = lead.assignedCounselor ? lead.assignedCounselor.name : 'Unassigned';
                    alert(`Lead Details:\n\nName: ${lead.studentName}\nPhone: ${lead.phone}\nEmail: ${lead.email}\nCourse: ${lead.course}\nSource: ${lead.source}\nStatus: ${lead.status}\nLocation: ${lead.location || 'N/A'}\nAssigned To: ${counselorName}\nCreated: ${formatDate(lead.createdDate)}`);
                }
            }
        } catch (error) {
            showError('Failed to load lead details');
        }
    },

    editLead(leadId) {
        // Find lead and populate form - simplified version
        // In a real app, you'd fetch the lead details from the API
        document.getElementById('lead-modal-title').textContent = 'Edit Lead';
        document.getElementById('lead-id').value = leadId;
        // You would need to fetch lead details here
        document.getElementById('lead-modal').style.display = 'flex';
    },

    async updateLeadStatus(leadId, newStatus) {
        try {
            const user = currentUser ? currentUser.username : 'System';
            await leadsAPI.updateLeadStatus(leadId, newStatus, user);
            showSuccess('Lead status updated successfully!');
            this.loadLeads();
        } catch (error) {
            showError(error.message);
        }
    },

    async assignLead(leadId, counselorId) {
        try {
            const user = currentUser ? currentUser.username : 'System';
            await leadsAPI.assignLead(leadId, counselorId, user);
            showSuccess('Lead assigned successfully!');
            this.loadLeads();
        } catch (error) {
            showError(error.message);
        }
    },

    async assignLeadRoundRobin(leadId) {
        try {
            const user = currentUser ? currentUser.username : 'System';
            await leadsAPI.assignLeadRoundRobin(leadId, user);
            showSuccess('Lead assigned via round-robin successfully!');
            this.loadLeads();
        } catch (error) {
            showError(error.message);
        }
    },

    async checkDuplicate(phone) {
        try {
            const response = await leadsAPI.checkDuplicate(phone);
            if (response.success && response.duplicateLeads.length > 0) {
                alert(`Warning: ${response.duplicateLeads.length} duplicate lead(s) found with this phone number:\n\n` + 
                    response.duplicateLeads.map(l => `- ${l.studentName} (${l.status})`).join('\n'));
            }
        } catch (error) {
            console.error('Error checking duplicates:', error);
        }
    },

    async handleSearch(e) {
        e.preventDefault();
        
        const filters = {
            name: document.getElementById('search-name')?.value || '',
            phone: document.getElementById('search-phone')?.value || '',
            course: document.getElementById('search-course')?.value || '',
            counselorId: document.getElementById('search-counselor')?.value || '',
            source: document.getElementById('search-source')?.value || '',
            status: document.getElementById('search-status')?.value || '',
            location: document.getElementById('search-location')?.value || '',
            startDate: document.getElementById('search-start-date')?.value || '',
            endDate: document.getElementById('search-end-date')?.value || ''
        };

        try {
            const response = await leadsAPI.searchLeads(filters);
            if (response.success) {
                this.renderLeads(response.leads);
                showSuccess(`Found ${response.count} lead(s)`);
            }
        } catch (error) {
            showError(error.message);
        }
    },

    hideLeadModal() {
        document.getElementById('lead-modal').style.display = 'none';
    },

    hideImportModal() {
        document.getElementById('import-modal').style.display = 'none';
    },

    async handleLeadSubmit(e) {
        e.preventDefault();

        console.log('handleLeadSubmit called');

        const leadId = document.getElementById('lead-id').value;
        const leadData = {
            studentName: document.getElementById('lead-student-name').value,
            phone: document.getElementById('lead-phone').value,
            email: document.getElementById('lead-email').value,
            collegeName: document.getElementById('lead-college')?.value || '',
            university: document.getElementById('lead-university')?.value || '',
            qualification: document.getElementById('lead-qualification')?.value || '',
            location: document.getElementById('lead-location')?.value || '',
            course: document.getElementById('lead-course').value,
            source: document.getElementById('lead-source').value,
            status: document.getElementById('lead-status').value,
            stage: document.getElementById('lead-stage').value,
            user: currentUser ? currentUser.username : 'System'
        };

        console.log('Lead Data:', leadData);

        try {
            if (leadId) {
                // Update lead
                const response = await leadsAPI.updateLead(leadId, leadData);
                console.log('Update Response:', response);
                showSuccess('Lead updated successfully! ✓');
            } else {
                // Add new lead
                const response = await leadsAPI.addLead(leadData);
                console.log('Add Response:', response);
                showSuccess('Lead added successfully! ✓');
            }

            this.hideLeadModal();
            this.loadLeads();
        } catch (error) {
            console.error('Error handling lead:', error);
            showError('Error: ' + error.message);
        }
    },

    async handleImport() {
        const csvData = document.getElementById('csv-data').value.trim();
        if (!csvData) {
            showError('Please enter CSV data');
            return;
        }

        try {
            // Parse CSV
            const lines = csvData.split('\n');
            const headers = lines[0].split(',').map(h => h.trim());
            const leadsData = [];

            for (let i = 1; i < lines.length; i++) {
                const values = lines[i].split(',').map(v => v.trim());
                const lead = {};
                headers.forEach((header, index) => {
                    lead[header] = values[index];
                });
                leadsData.push(lead);
            }

            await leadsAPI.importLeads(leadsData);
            showSuccess(`${leadsData.length} leads imported successfully!`);
            this.hideImportModal();
            this.loadLeads();
        } catch (error) {
            showError(error.message);
        }
    },

    async deleteLead(leadId) {
        if (confirm('Are you sure you want to delete this lead?')) {
            try {
                await leadsAPI.deleteLead(leadId);
                showSuccess('Lead deleted successfully!');
                this.loadLeads();
            } catch (error) {
                showError(error.message);
            }
        }
    }
};
