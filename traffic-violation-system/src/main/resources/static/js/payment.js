// Check payment status
async function checkPaymentStatus(challanId) {
    try {
        const response = await fetch(`/api/payment/status/${challanId}`, {
            headers: this.getAuthHeaders()
        });

        if (response.ok) {
            const statusData = await response.json();
            return statusData.paymentStatus;
        }
        return 'UNKNOWN';
    } catch (error) {
        console.error('Error checking payment status:', error);
        return 'ERROR';
    }
}

// Get payment details
async function getPaymentDetails(challanId) {
    try {
        const response = await fetch(`/api/payment/details/${challanId}`, {
            headers: this.getAuthHeaders()
        });

        if (response.ok) {
            return await response.json();
        }
        return null;
    } catch (error) {
        console.error('Error getting payment details:', error);
        return null;
    }
}