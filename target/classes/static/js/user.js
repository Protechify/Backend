// ========== PROFILE ==========
async function registerCustomer() {
    const form = document.getElementById('registerForm');
    const data = {
        firstName: form.firstName.value.trim(),
        lastName: form.lastName.value.trim(),
        email: form.email.value.trim(),
        phone: form.phone.value.trim(),
        address: form.address.value.trim(),
        driverLicenseNumber: form.license.value.trim()
    };
    if (!data.firstName || !data.lastName || !data.email || !data.phone || !data.address || !data.driverLicenseNumber) {
        showToast('All fields are required', 'warning');
        return;
    }
    try {
        const res = await apiPost('/customers', data);
        if (res.success) {
            const customer = res.data;
            setSession('user', { customerId: customer.customerId, name: customer.firstName + ' ' + customer.lastName });
            showToast('Registered successfully! ID: ' + customer.customerId);
            setTimeout(() => { window.location.href = 'dashboard.html'; }, 1500);
        } else showToast(res.message, 'danger');
    } catch (e) { showToast('Registration failed', 'danger'); }
}

async function loginCustomer() {
    const customerId = document.getElementById('loginCustomerId').value.trim();
    if (!customerId) { showToast('Please enter your Customer ID', 'warning'); return; }
    try {
        const res = await apiPost('/customers/check', { customerId });
        if (res.success) {
            const c = res.data;
            setSession('user', { customerId: c.customerId, name: c.firstName + ' ' + c.lastName });
            showToast('Welcome back, ' + c.firstName + '!');
            setTimeout(() => { window.location.href = 'dashboard.html'; }, 1000);
        } else showToast('Customer ID not found. Please register first.', 'danger');
    } catch (e) { showToast('Login failed', 'danger'); }
}

async function loadProfile() {
    const customerId = getLoggedInCustomerId();
    if (!customerId) return;
    try {
        const res = await apiGet(`/customers/${customerId}`);
        if (res.success) {
            const c = res.data;
            const container = document.getElementById('profileContainer');
            if (!container) return;
            container.innerHTML = `
                <div class="card">
                    <div class="card-header"><h5 class="mb-0">My Profile</h5></div>
                    <div class="card-body">
                        <p><strong>Customer ID:</strong> ${c.customerId}</p>
                        <p><strong>Name:</strong> ${c.firstName} ${c.lastName}</p>
                        <p><strong>Email:</strong> ${c.email}</p>
                        <p><strong>Phone:</strong> ${c.phone}</p>
                        <p><strong>Address:</strong> ${c.address}</p>
                        <p><strong>License:</strong> ${c.driverLicenseNumber}</p>
                        <button class="btn btn-primary" onclick="showEditProfile()">Edit Profile</button>
                    </div>
                </div>
            `;
        }
    } catch (e) { showToast('Failed to load profile', 'danger'); }
}

function showEditProfile() {
    const customerId = getLoggedInCustomerId();
    if (!customerId) return;
    apiGet(`/customers/${customerId}`).then(res => {
        if (res.success) {
            const c = res.data;
            const form = document.getElementById('editProfileForm');
            form.firstName.value = c.firstName;
            form.lastName.value = c.lastName;
            form.email.value = c.email;
            form.phone.value = c.phone;
            form.address.value = c.address;
            form.license.value = c.driverLicenseNumber;
            new bootstrap.Modal(document.getElementById('editProfileModal')).show();
        }
    });
}

async function saveProfile() {
    const customerId = getLoggedInCustomerId();
    if (!customerId) return;
    const form = document.getElementById('editProfileForm');
    const data = {
        firstName: form.firstName.value.trim(),
        lastName: form.lastName.value.trim(),
        email: form.email.value.trim(),
        phone: form.phone.value.trim(),
        address: form.address.value.trim(),
        driverLicenseNumber: form.license.value.trim()
    };
    try {
        const res = await apiPut(`/customers/${customerId}`, data);
        if (res.success) {
            showToast('Profile updated');
            bootstrap.Modal.getInstance(document.getElementById('editProfileModal')).hide();
            loadProfile();
        } else showToast(res.message, 'danger');
    } catch (e) { showToast('Failed to update profile', 'danger'); }
}

// ========== BROWSE VEHICLES ==========
async function loadUserVehicles() {
    try {
        const res = await apiGet('/vehicles');
        if (res.success) renderUserVehicles(res.data);
    } catch (e) { showToast('Failed to load vehicles', 'danger'); }
}

function renderUserVehicles(vehicles) {
    const container = document.getElementById('vehiclesContainer');
    if (!container) return;
    if (!vehicles || vehicles.length === 0) {
        container.innerHTML = '<div class="col-12 text-center py-5 text-muted">No vehicles available</div>';
        return;
    }
    container.innerHTML = vehicles.map(v => `
        <div class="col-md-6 col-lg-4 mb-4">
            <div class="card h-100">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-start mb-2">
                        <h5 class="card-title mb-0">${v.make} ${v.model}</h5>
                        <span class="badge ${v.status === 'Available' ? 'bg-success' : v.status === 'Booked' ? 'bg-warning text-dark' : 'bg-secondary'}">${v.status}</span>
                    </div>
                    <p class="text-muted mb-1"><small>${v.vehicleType} | ${v.year} | ${v.licensePlateNumber}</small></p>
                    <p class="mb-1"><strong>${formatCurrency(v.dailyRate)}</strong> / day</p>
                    <p class="text-muted mb-0"><small>Mileage: ${v.mileage} km</small></p>
                </div>
            </div>
        </div>
    `).join('');
}

async function checkAvailability() {
    const pickup = document.getElementById('checkPickupDate').value;
    const ret = document.getElementById('checkReturnDate').value;
    if (!pickup || !ret) { showToast('Please select both dates', 'warning'); return; }
    if (new Date(ret) <= new Date(pickup)) { showToast('Return date must be after pickup date', 'warning'); return; }
    try {
        const res = await apiGet(`/vehicles/available?pickupDate=${pickup}&returnDate=${ret}`);
        if (res.success) {
            const vehicles = res.data || [];
            const container = document.getElementById('availableVehicles');
            if (vehicles.length === 0) {
                container.innerHTML = '<div class="alert alert-info">No vehicles available for these dates.</div>';
            } else {
                container.innerHTML = `<h6 class="mb-3">${vehicles.length} vehicle(s) available</h6>` +
                    vehicles.map(v => `
                        <div class="card mb-2">
                            <div class="card-body py-2 d-flex justify-content-between align-items-center">
                                <div>
                                    <strong>${v.make} ${v.model}</strong>
                                    <span class="badge bg-secondary ms-2">${v.vehicleType}</span>
                                    <span class="ms-3">${formatCurrency(v.dailyRate)}/day</span>
                                </div>
                                <button class="btn btn-sm btn-primary" onclick="selectVehicle('${v.vehicleId}')">Select</button>
                            </div>
                        </div>
                    `).join('');
                container.innerHTML += '<div class="mt-3"><a href="bookings.html" class="btn btn-success">Go to Bookings to confirm</a></div>';
            }
        }
    } catch (e) { showToast('Failed to check availability', 'danger'); }
}

function selectVehicle(id) {
    localStorage.setItem('selectedVehicleId', id);
    showToast('Vehicle selected! Go to Bookings page.');
}

// ========== USER BOOKINGS ==========
async function loadUserBookings() {
    const customerId = getLoggedInCustomerId();
    if (!customerId) return;
    try {
        const res = await apiGet(`/bookings/customer/${customerId}`);
        if (res.success) renderUserBookings(res.data || []);
    } catch (e) { showToast('Failed to load bookings', 'danger'); }
}

function renderUserBookings(bookings) {
    const tbody = document.getElementById('userBookingsBody');
    if (!tbody) return;
    if (!bookings || bookings.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center py-4 text-muted">No bookings yet</td></tr>';
        return;
    }
    tbody.innerHTML = bookings.map(b => `
        <tr>
            <td>${b.bookingId}</td>
            <td>${b.vehicle ? b.vehicle.make + ' ' + b.vehicle.model : b.vehicleId}</td>
            <td>${formatDate(b.pickupDate)}</td>
            <td>${formatDate(b.returnDate)}</td>
            <td><span class="badge ${b.bookingStatus === 'Confirmed' ? 'bg-success' : b.bookingStatus === 'Cancelled' ? 'bg-danger' : 'bg-secondary'}">${b.bookingStatus}</span></td>
            <td>
                ${b.bookingStatus === 'Confirmed' ? `<button class="btn btn-sm btn-outline-danger" onclick="cancelUserBooking('${b.bookingId}')">Cancel</button>` : '-'}
            </td>
        </tr>
    `).join('');
}

async function cancelUserBooking(id) {
    if (!confirm('Cancel booking ' + id + '?')) return;
    try {
        const res = await apiPut(`/bookings/${id}/cancel`, {});
        if (res.success) { showToast(res.message); loadUserBookings(); }
        else showToast(res.message, 'danger');
    } catch (e) { showToast('Failed to cancel booking', 'danger'); }
}

async function createUserBooking() {
    const customerId = getLoggedInCustomerId();
    if (!customerId) { showToast('Please login first', 'warning'); return; }
    const vehicleId = document.getElementById('bookVehicleId').value.trim();
    const pickup = document.getElementById('bookPickupDate').value;
    const ret = document.getElementById('bookReturnDate').value;
    if (!vehicleId || !pickup || !ret) { showToast('All fields are required', 'warning'); return; }
    if (new Date(ret) <= new Date(pickup)) { showToast('Return date must be after pickup date', 'warning'); return; }
    try {
        const res = await apiPost('/bookings', { customerId, vehicleId, pickupDate: pickup, returnDate: ret });
        if (res.success) {
            showToast(res.message);
            document.getElementById('bookVehicleId').value = '';
            document.getElementById('bookPickupDate').value = '';
            document.getElementById('bookReturnDate').value = '';
            loadUserBookings();
        } else showToast(res.message, 'danger');
    } catch (e) { showToast('Failed to create booking', 'danger'); }
}

async function loadUserVehiclesForBooking() {
    try {
        const res = await apiGet('/vehicles');
        if (res.success && res.data) {
            const select = document.getElementById('bookVehicleId');
            if (!select) return;
            const available = res.data.filter(v => v.status === 'Available');
            select.innerHTML = '<option value="">Select vehicle</option>' +
                available.map(v => `<option value="${v.vehicleId}">${v.make} ${v.model} (${v.vehicleType}) - ${formatCurrency(v.dailyRate)}/day</option>`).join('');
            if (available.length === 0) select.innerHTML = '<option value="">No vehicles available</option>';
        }
    } catch (e) { showToast('Failed to load vehicles', 'danger'); }
}

// ========== USER BILLING ==========
async function loadUserBill() {
    const bookingId = document.getElementById('userBillBookingId').value.trim();
    if (!bookingId) { showToast('Please enter Booking ID', 'warning'); return; }
    try {
        const res = await apiGet(`/billing/booking/${bookingId}`);
        const container = document.getElementById('billResult');
        if (res.success) {
            const inv = res.data;
            container.innerHTML = `
                <div class="card mt-3">
                    <div class="card-header bg-success text-white"><h5 class="mb-0">Invoice #${inv.invoiceId}</h5></div>
                    <div class="card-body">
                        <p><strong>Booking ID:</strong> ${inv.bookingId}</p>
                        <p><strong>Total Days:</strong> ${inv.totalDays}</p>
                        <p><strong>Total Amount:</strong> ${formatCurrency(inv.totalAmount)}</p>
                        <p><strong>Payment Date:</strong> ${formatDate(inv.paymentDate)}</p>
                        <p><strong>Payment Mode:</strong> ${inv.paymentMode}</p>
                    </div>
                </div>
            `;
        } else {
            container.innerHTML = `<div class="alert alert-warning mt-3">${res.message}</div>`;
        }
    } catch (e) { showToast('Failed to load bill', 'danger'); }
}

async function payInvoice() {
    const bookingId = document.getElementById('payBookingId').value.trim();
    const paymentMode = document.getElementById('payPaymentMode').value;
    if (!bookingId) { showToast('Please enter Booking ID', 'warning'); return; }
    try {
        const res = await apiPost('/billing/generate', { bookingId, paymentMode });
        if (res.success) {
            showToast('Payment successful! ' + res.message);
            document.getElementById('payBookingId').value = '';
            loadUserBookings();
        } else showToast(res.message, 'danger');
    } catch (e) { showToast('Payment failed', 'danger'); }
}

// ========== DASHBOARD ==========
async function loadUserDashboardStats() {
    const customerId = getLoggedInCustomerId();
    if (!customerId) return;
    document.getElementById('userName').textContent = getLoggedInCustomerName() || 'User';
    try {
        const [bRes, vRes] = await Promise.all([
            apiGet(`/bookings/customer/${customerId}`),
            apiGet('/vehicles')
        ]);
        const bookings = bRes.data || [];
        const vehicles = vRes.data || [];
        document.getElementById('userTotalBookings').textContent = bookings.length;
        document.getElementById('userActiveBookings').textContent = bookings.filter(b => b.bookingStatus === 'Confirmed').length;
        document.getElementById('userAvailableVehicles').textContent = vehicles.filter(v => v.status === 'Available').length;
        const totalSpent = bookings.filter(b => b.bookingStatus === 'Completed').length;
        document.getElementById('userCompletedTrips').textContent = totalSpent;

        const recentBookings = bookings.slice(0, 5);
        const tbody = document.getElementById('userRecentBookings');
        if (tbody) {
            if (recentBookings.length === 0) {
                tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-3">No bookings yet</td></tr>';
            } else {
                tbody.innerHTML = recentBookings.map(b => `
                    <tr>
                        <td>${b.bookingId}</td>
                        <td>${b.vehicle ? b.vehicle.make + ' ' + b.vehicle.model : '-'}</td>
                        <td>${formatDate(b.pickupDate)} - ${formatDate(b.returnDate)}</td>
                        <td><span class="badge ${b.bookingStatus === 'Confirmed' ? 'bg-success' : b.bookingStatus === 'Cancelled' ? 'bg-danger' : 'bg-secondary'}">${b.bookingStatus}</span></td>
                    </tr>
                `).join('');
            }
        }
    } catch (e) { showToast('Failed to load dashboard', 'danger'); }
}

// ========== MAIN PAGE LANDING ==========
function loadFeaturedVehicles() {
    apiGet('/vehicles').then(res => {
        const container = document.getElementById('featuredVehicles');
        if (!container) return;
        const vehicles = (res.data || []).filter(v => v.status === 'Available').slice(0, 6);
        if (vehicles.length === 0) {
            container.innerHTML = '<div class="col-12 text-center text-muted">No vehicles available at the moment.</div>';
            return;
        }
        container.innerHTML = vehicles.map(v => `
            <div class="col-md-4 mb-4">
                <div class="card h-100">
                    <div class="card-body">
                        <h5 class="card-title">${v.make} ${v.model}</h5>
                        <p class="text-muted mb-1">${v.vehicleType} | ${v.year}</p>
                        <p class="mb-0"><strong>${formatCurrency(v.dailyRate)}</strong> / day</p>
                    </div>
                </div>
            </div>
        `).join('');
    }).catch(() => {});
}

// ========== INIT ==========
document.addEventListener('DOMContentLoaded', () => {
    const page = document.body.dataset.page;
    if (page === 'user-dashboard') loadUserDashboardStats();
    else if (page === 'user-profile') loadProfile();
    else if (page === 'user-vehicles') { loadUserVehicles(); }
    else if (page === 'user-bookings') { loadUserBookings(); loadUserVehiclesForBooking(); }
    else if (page === 'user-billing') { loadUserBookings(); }
    else if (page === 'index') loadFeaturedVehicles();
});
