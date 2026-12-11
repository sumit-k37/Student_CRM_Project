// Dashboard Module
const dashboard = {
    currentTab: 'overview',

    init() {
        console.log('=== DASHBOARD INIT CALLED ===');
        this.bindEvents();
        // Force load overview data
        this.loadOverview();
        this.loadTab('overview');
    },

    bindEvents() {
        // Menu buttons
        const menuBtns = document.querySelectorAll('#dashboard .menu-btn');
        menuBtns.forEach(btn => {
            btn.addEventListener('click', (e) => {
                const tab = e.target.dataset.tab;
                this.switchTab(tab);
            });
        });

        // User management
        const addUserBtn = document.getElementById('add-user-btn');
        if (addUserBtn) {
            addUserBtn.addEventListener('click', () => users.showAddUserModal());
        }

        // List management
        const addListBtn = document.getElementById('add-list-btn');
        if (addListBtn) {
            addListBtn.addEventListener('click', () => lists.showAddListModal());
        }

        // Lead management
        const addLeadBtn = document.getElementById('add-lead-btn');
        if (addLeadBtn) {
            addLeadBtn.addEventListener('click', () => leads.showAddLeadModal());
        }

        const importLeadsBtn = document.getElementById('import-leads-btn');
        if (importLeadsBtn) {
            importLeadsBtn.addEventListener('click', () => leads.showImportModal());
        }
    },

    switchTab(tabName) {
        // Update menu active state
        const menuBtns = document.querySelectorAll('#dashboard .menu-btn');
        menuBtns.forEach(btn => {
            btn.classList.remove('active');
            if (btn.dataset.tab === tabName) {
                btn.classList.add('active');
            }
        });

        // Hide all tabs
        const tabs = document.querySelectorAll('#dashboard .tab-content');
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
                case 'overview':
                    await this.loadOverview();
                    break;
                case 'users':
                    await users.loadUsers();
                    break;
                case 'lists':
                    await lists.loadLists();
                    break;
                case 'leads':
                    await leads.loadLeads();
                    break;
                case 'reports':
                    await reports.loadAllReports();
                    break;
            }
        } catch (error) {
            console.error(`Error loading ${tabName} tab:`, error);
            showError(`Failed to load ${tabName} data`);
        }
    },

    async loadOverview() {
        try {
            const response = await dashboardAPI.getStats();
            if (response.success) {
                this.renderStats(response.stats);
            }
        } catch (error) {
            console.error('Error loading dashboard stats:', error);
        }
    },

    renderStats(stats) {
        const statsGrid = document.getElementById('stats-grid');
        statsGrid.innerHTML = '';

        const statCards = [
            { title: 'Total Leads', value: stats.totalLeads || 0, icon: '📊' },
            { title: 'Total Users', value: stats.totalUsers || 0, icon: '👥' },
            { title: 'Total Lists', value: stats.totalLists || 0, icon: '📋' },
            { title: 'Converted Leads', value: stats.statusStats?.converted || 0, icon: '✅' },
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
    }
};
