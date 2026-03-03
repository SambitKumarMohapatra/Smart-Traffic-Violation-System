
// Debug version with extensive logging
console.log('🔄 admin-dashboard.js loaded');

// Global variable to track if form is being submitted
let isSubmitting = false;

// Check authentication on page load
document.addEventListener('DOMContentLoaded', function() {
    console.log('📄 DOM Content Loaded');

    // Check auth
    const auth = checkAuth();
    if (!auth) {
        console.error('❌ Authentication failed');
        return;
    }
    console.log('✅ User authenticated:', auth.role);


    // Add create challan functionality
    const createForm = document.getElementById('createForm');
    if (createForm) {
        console.log('✅ Create form found');
        createForm.addEventListener('submit', function(e) {
            e.preventDefault();
            console.log('📝 Create form submitted');

            if (!isSubmitting) {
                isSubmitting = true;
                createChallan();
            } else {
                console.log('⚠️ Form already submitting, please wait...');
            }
        });
    } else {
        console.error('❌ Create form not found - check HTML IDs');
    }

    // Add search functionality
    const searchBtn = document.getElementById('searchBtn');
    if (searchBtn) {
        console.log('✅ Search button found');
        searchBtn.addEventListener('click', function() {
            const vehicleNo = document.getElementById('searchV').value.trim();
            console.log('🔍 Search clicked for vehicle:', vehicleNo);
            if (vehicleNo) {
                searchChallans(vehicleNo);
            } else {
                console.log('⚠️ No vehicle number entered');
                showMessage('searchResults', 'Please enter a vehicle number to search.', true);
            }
        });
    }

    // Show all challans button
    const showAllBtn = document.getElementById('showAllBtn');
    if (showAllBtn) {
        console.log('✅ Show All button found');
        showAllBtn.addEventListener('click', function () {
            console.log('📋 Show All clicked');
            loadAllChallans();
        });
    }

    // Add logout functionality
    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        console.log('✅ Logout button found');
        logoutBtn.addEventListener('click', function() {
            console.log('🚪 Logout clicked');
            logout();
        });
    }

    // Test form inputs
    testFormInputs();
});

function testFormInputs() {
    console.log('🧪 Testing form inputs...');
    const inputs = ['vnum', 'vtype', 'amount', 'duedate'];
    inputs.forEach(id => {
        const element = document.getElementById(id);
        if (element) {
            console.log(`✅ Input ${id}:`, element.value);
            // Add input event listeners for debugging
            element.addEventListener('input', function() {
                console.log(`📝 ${id} changed:`, this.value);
            });
        } else {
            console.error(`❌ Input ${id} not found`);
        }
    });
}

async function loadAllChallans() {
    console.log('📋 Loading all challans...');
    try {
        const headers = getAuthHeaders();
        console.log('🔑 Request headers:', headers);

        const response = await fetch('/api/admin/challans', {
            headers: headers
        });

        console.log('📡 Response status:', response.status);

        if (response.ok) {
            const challans = await response.json();
            console.log('✅ Loaded challans:', challans);
            displayChallans(challans, 'searchResults');
        } else if (response.status === 403) {
            console.error('❌ Access denied - 403 Forbidden');
            alert('Access denied. Admin privileges required.');
            logout();
        } else {
            const errorText = await response.text();
            console.error('❌ Failed to load challans:', response.status, errorText);
            showMessage('searchResults', 'Error loading challans: ' + errorText, true);
        }
    } catch (error) {
        console.error('❌ Network error loading challans:', error);
        showMessage('searchResults', 'Network error: ' + error.message, true);
    }
}

async function createChallan() {
    console.log('🔄 Starting createChallan function');

    // Get form values
    const vehicleNo = document.getElementById('vnum').value.trim();
    const violationType = document.getElementById('vtype').value.trim();
    const amount = document.getElementById('amount').value;
    const dueDate = document.getElementById('duedate').value;

    console.log('📊 Form data captured:', {
        vehicleNo,
        violationType,
        amount,
        dueDate
    });

    // Basic validation
    if (!vehicleNo) {
        console.error('❌ Vehicle number is required');
        alert('Vehicle number is required');
        isSubmitting = false;
        return;
    }

    try {
        // Prepare data - only send what we have
        const challanData = {
            vehicleNo: vehicleNo,
            violationType: violationType || 'Traffic Violation',
            amount: amount ? parseFloat(amount) : 500.0
        };

        // Only add dueDate if provided
        if (dueDate) {
            challanData.dueDate = new Date(dueDate).toISOString();
        }

        console.log('📦 Final challan data to send:', challanData);

        const headers = getAuthHeaders();
        console.log('🔑 Request headers:', headers);

        const response = await fetch('/api/admin/challans', {
            method: 'POST',
            headers: headers,
            body: JSON.stringify(challanData)
        });

        console.log('📡 Create challan response status:', response.status);

        if (response.ok) {
            const createdChallan = await response.json();
            console.log('✅ Challan created successfully:', createdChallan);
            showMessage('createMsg', `✅ Challan created successfully! ID: ${createdChallan.id}`, false);
            document.getElementById('createForm').reset();
            loadAllChallans(); // Refresh the list
        } else {
            const errorText = await response.text();
            console.error('❌ Error creating challan:', response.status, errorText);
            showMessage('createMsg', `❌ Error: ${errorText}`, true);
        }
    } catch (error) {
        console.error('❌ Exception creating challan:', error);
        showMessage('createMsg', `❌ Network error: ${error.message}`, true);
    } finally {
        isSubmitting = false; // Reset submission flag
    }
}

async function searchChallans(vehicleNo) {
    console.log('🔍 Searching challans for vehicle:', vehicleNo);
    try {
        const response = await fetch(`/api/admin/challans/search?vehicle=${encodeURIComponent(vehicleNo)}`, {
            headers: getAuthHeaders()
        });

        if (response.ok) {
            const challans = await response.json();
            console.log('✅ Search results:', challans);
            displayChallans(challans, 'searchResults');
        } else {
            console.error('❌ Search failed:', response.status);
            showMessage('searchResults', 'Search failed', true);
        }
    } catch (error) {
        console.error('❌ Error searching challans:', error);
        showMessage('searchResults', 'Error searching challans: ' + error.message, true);
    }
}

function displayChallans(challans, containerId) {
    console.log('🎨 Displaying challans in container:', containerId);
    const container = document.getElementById(containerId);

    if (!container) {
        console.error('❌ Container not found:', containerId);
        return;
    }

    if (!challans || challans.length === 0) {
        console.log('ℹ️ No challans to display');
        container.innerHTML = '<div class="no-challans">No challans found.</div>';
        return;
    }

    console.log('🎨 Rendering', challans.length, 'challans');
    let html = '<div class="challans-grid">';
    challans.forEach(challan => {
        html += `
            <div class="challan-card">
                <h3>Challan No: ${challan.challanNo || 'N/A'}</h3>
                <div class="challan-details">
                    <p><strong>Vehicle:</strong> ${challan.vehicleNo}</p>
                    <p><strong>Violation:</strong> ${challan.violationType || 'N/A'}</p>
                    <p><strong>Amount:</strong> ₹${challan.amount || 0}</p>
                    <p><strong>Status:</strong> <span class="status-${challan.status ? challan.status.toLowerCase() : 'pending'}">${challan.status || 'PENDING'}</span></p>
                    <p><strong>Issued:</strong> ${challan.issuedAt ? new Date(challan.issuedAt).toLocaleDateString() : 'N/A'}</p>
                    ${challan.dueDate ? `<p><strong>Due Date:</strong> ${new Date(challan.dueDate).toLocaleDateString()}</p>` : ''}
                </div>
            </div>
            <hr class="challan-divider">
        `;
    });
    html += '</div>';
    container.innerHTML = html;
    console.log('✅ Challans displayed successfully');
}

// Remove editChallan function if not needed, or keep it simple
function editChallan(challanId) {
    console.log('✏️ Edit challan:', challanId);
    alert('Edit functionality for challan ID: ' + challanId);
}