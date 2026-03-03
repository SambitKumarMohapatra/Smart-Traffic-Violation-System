// Check authentication on page load
document.addEventListener('DOMContentLoaded', function() {
    if (!checkAuth()) return;

    // Add search functionality
    document.getElementById('searchForm').addEventListener('submit', function(e) {
        e.preventDefault();
        const vehicleNo = document.getElementById('searchVehicle').value.trim().toUpperCase();
        if (vehicleNo) {
            searchChallans(vehicleNo);
        }
    });

    // Add logout functionality
    document.getElementById('logoutBtn').addEventListener('click', function() {
        logout();
    });
});

async function searchChallans(vehicleNo) {
    try {
        const response = await fetch(`/api/user/challans?vehicle=${vehicleNo}`, {
            headers: getAuthHeaders()
        });

        if (response.ok) {
            const challans = await response.json();
            displayChallans(challans);
        } else if (response.status === 403) {
            alert('Access denied. Please login again.');
            logout();
        } else {
            showMessage('challansContainer', 'Error loading challans', true);
        }
    } catch (error) {
        console.error('Error loading challans:', error);
        showMessage('challansContainer', 'Error loading challans: ' + error.message, true);
    }
}

function displayChallans(challans) {
    const container = document.getElementById('challansContainer');

    if (challans.length === 0) {
        container.innerHTML = '<div class="no-challans">No challans found for this vehicle number.</div>';
        return;
    }

    let html = '<div class="challans-grid">';
    challans.forEach(challan => {
        html += `
            <div class="challan-card">
                <h3>Challan No: ${challan.challanNo}</h3>
                <div class="challan-details">
                    <p><strong>Vehicle:</strong> ${challan.vehicleNo}</p>
                    <p><strong>Violation:</strong> ${challan.violationType}</p>
                    <p><strong>Amount:</strong> ₹${challan.amount}</p>
                    <p><strong>Status:</strong> <span class="status-${challan.status.toLowerCase()}">${challan.status}</span></p>
                    <p><strong>Issued:</strong> ${new Date(challan.issuedAt).toLocaleDateString()}</p>
                    ${challan.dueDate ? `<p><strong>Due Date:</strong> ${new Date(challan.dueDate).toLocaleDateString()}</p>` : ''}
                </div>
                ${challan.status === 'PENDING' ? `<button class="btn btn-primary" onclick="payChallan(${challan.id})">Pay Now</button>` : ''}
            </div>
        `;
    });
    html += '</div>';
    container.innerHTML = html;
}


// Payment integration
let razorpayLoaded = false;

// Load Razorpay script dynamically
function loadRazorpay() {
    return new Promise((resolve, reject) => {
        if (razorpayLoaded) {
            resolve();
            return;
        }

        const script = document.createElement('script');
        script.src = 'https://checkout.razorpay.com/v1/checkout.js';
        script.onload = () => {
            razorpayLoaded = true;
            console.log('✅ Razorpay loaded');
            resolve();
        };
        script.onerror = () => {
            console.error('❌ Failed to load Razorpay');
            reject(new Error('Failed to load Razorpay'));
        };
        document.head.appendChild(script);
    });
}

// Pay challan function
async function payChallan(challanId, amount) {
    try {
        console.log('💳 Starting payment for challan:', challanId);

        // Load Razorpay first
        await loadRazorpay();

        // Create order on server
        const orderResponse = await fetch('/api/payment/create-order', {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({ challanId })
        });

        if (!orderResponse.ok) {
            const error = await orderResponse.text();
            throw new Error('Failed to create order: ' + error);
        }

        const orderData = await orderResponse.json();
        console.log('✅ Order created:', orderData);
        console.log('✅ Order created:', orderData);

        // Razorpay options
        const options = {
            key: orderData.key, // Razorpay key
            amount: orderData.amount, // Amount in paise
            currency: orderData.currency,
            name: 'Traffic Violation System',
            description: 'Challan Payment',
            order_id: orderData.orderId,
            handler: async function (response) {
                console.log('✅ Payment successful:', response);

                // Verify payment with server
                try {
                    const verifyResponse = await fetch('/api/payment/verify', {
                        method: 'POST',
                        headers: getAuthHeaders(),
                        body: JSON.stringify({
                            challanId: challanId.toString(),
                            razorpay_payment_id: response.razorpay_payment_id,
                            razorpay_order_id: response.razorpay_order_id,
                            razorpay_signature: response.razorpay_signature
                        })
                    });

                    if (verifyResponse.ok) {
                        alert('✅ Payment successful! Challan status updated to PAID.');
                        // Refresh the challans list
                        const vehicleNo = document.getElementById('searchVehicle').value;
                        if (vehicleNo) {
                            searchChallans(vehicleNo);
                        }
                    } else {
                        const error = await verifyResponse.text();
                        alert('❌ Payment verification failed: ' + error);
                    }
                } catch (error) {
                    console.error('Verification error:', error);
                    alert('❌ Payment verification error: ' + error.message);
                }
            },
            prefill: {
                name: 'Test User',
                email: 'test@example.com',
                contact: '9999999999'
            },
            notes: {
                challanId: challanId.toString()
            },
            theme: {
                color: '#667eea'
            },
            modal: {
                ondismiss: function() {
                    console.log('Payment modal dismissed');
                }
            }
        };

        // Open Razorpay checkout
        const rzp = new Razorpay(options);
        rzp.open();

    } catch (error) {
        console.error('❌ Payment error:', error);
        alert('❌ Payment failed: ' + error.message);
    }
}

// Update displayChallans function to show payment status
function displayChallans(challans) {
    const container = document.getElementById('challansContainer');

    if (!challans || challans.length === 0) {
        container.innerHTML = '<div class="no-challans">No challans found for this vehicle number.</div>';
        return;
    }

    let html = '<div class="challans-grid">';
    challans.forEach(challan => {
        const isPending = challan.status === 'PENDING';
        const isPaid = challan.status === 'PAID';

        html += `
            <div class="challan-card">
                <h3>Challan No: ${challan.challanNo || 'N/A'}</h3>
                <div class="challan-details">
                    <p><strong>Vehicle:</strong> ${challan.vehicleNo}</p>
                    <p><strong>Violation:</strong> ${challan.violationType || 'N/A'}</p>
                    <p><strong>Amount:</strong> ₹${challan.amount || 0}</p>
                    <p><strong>Status:</strong>
                        <span class="status-${challan.status ? challan.status.toLowerCase() : 'pending'}">
                            ${challan.status || 'PENDING'}
                            ${isPaid ? ' ✅' : ''}
                        </span>
                    </p>
                    <p><strong>Issued:</strong> ${challan.issuedAt ? new Date(challan.issuedAt).toLocaleDateString() : 'N/A'}</p>
                    ${challan.dueDate ? `<p><strong>Due Date:</strong> ${new Date(challan.dueDate).toLocaleDateString()}</p>` : ''}
                    ${isPaid && challan.razorpayPaymentId ? `<p><strong>Payment ID:</strong> ${challan.razorpayPaymentId.substring(0, 8)}...</p>` : ''}
                </div>
                ${isPending ?
                    `<button class="btn btn-primary" onclick="payChallan(${challan.id}, ${challan.amount})">
                        Pay Now ₹${challan.amount}
                    </button>` :
                    ''
                }
                ${isPaid ?
                    `<button class="btn btn-success" disabled>
                        ✅ Paid
                    </button>` :
                    ''
                }
            </div>
        `;
    });
    html += '</div>';
    container.innerHTML = html;
}