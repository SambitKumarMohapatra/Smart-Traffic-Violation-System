
const RAZORPAY_KEY_ID = "razorpay.key_id";

async function payChallan(challanId, amount) {
  const token = localStorage.getItem('token');
  if (!token) { alert('Login first'); window.location.href = '/user-login.html'; return; }
  // Create order on server
  const res = await fetch('/api/payment/create-order', {
    method: 'POST',
    headers: {'Content-Type':'application/json', 'Authorization':'Bearer ' + token},
    body: JSON.stringify({ challanId })
  });
  if (!res.ok) { alert('Error creating order: ' + await res.text()); return; }
  const order = await res.json();
  const options = {
    "key": RAZORPAY_KEY_ID,
    "amount": order.amount,
    "currency": order.currency,
    "name": "Smart Traffic",
    "description": "Challan Payment",
    "order_id": order.orderId,
    "handler": async function (response){
      // send payment data to server to verify & mark paid
      const payload = {
        challanId: challanId.toString(),
        razorpay_payment_id: response.razorpay_payment_id,
        razorpay_order_id: response.razorpay_order_id,
        razorpay_signature: response.razorpay_signature
      };
      const verifyRes = await fetch('/api/payment/verify', {
        method:'POST',
        headers: {'Content-Type':'application/json', 'Authorization':'Bearer ' + token},
        body: JSON.stringify(payload)
      });
      if (verifyRes.ok) {
        alert('Payment successful and verified!');
        location.reload();
      } else {
        alert('Payment verification failed: ' + await verifyRes.text());
      }
    },
    "prefill": {
      "name": "",
      "email": ""
    },
    "theme": { "color": "#2a9df4" }
  };
  const rzp = new Razorpay(options);
  rzp.open();
}
