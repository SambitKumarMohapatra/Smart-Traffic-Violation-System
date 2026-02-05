document.getElementById('registerForm').addEventListener('submit', async function(e){
  e.preventDefault();
  const name = document.getElementById('name').value.trim();
  const email = document.getElementById('email').value.trim();
  const mobile = document.getElementById('mobile').value.trim();
  const password = document.getElementById('password').value;
  const vehicles = document.getElementById('vehicles').value.split(',').map(s=>s.trim()).filter(Boolean);

  const res = await fetch('/api/auth/register', {
    method: 'POST',
    headers: {'Content-Type':'application/json'},
    body: JSON.stringify({name, email, mobile, password, vehicleNumbers: vehicles})
  });
  const msg = document.getElementById('msg');
  if (res.ok) {
    msg.style.color = 'green';
    msg.innerText = 'Registered successfully — please login.';
  } else {
    msg.style.color = 'red';
    msg.innerText = 'Error: ' + await res.text();
  }
});
