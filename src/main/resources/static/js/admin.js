// ========== CUSTOMERS ==========
async function loadCustomers() {
    try {
        const res = await apiGet('/customers');
        if (res.success) renderCustomersTable(res.data);
    } catch (e) { showToast('Failed to load customers', 'danger'); }
}

function renderCustomersTable(customers) {
    const tbody = document.getElementById('customersTableBody');
    if (!tbody) return;
    if (!customers || customers.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center py-4 text-muted">No customers found</td></tr>';
        return;
    }
    tbody.innerHTML = customers.map(c => `
        <tr>
            <td>${c.customerId}</td>
            <td>${c.firstName} ${c.lastName}</td>
            <td>${c.email}</td>
            <td>${c.phone}</td>
            <td>${c.address}</td>
            <td>${c.driverLicenseNumber}</td>
            <td>
                <button class="btn btn-sm btn-outline-primary me-1" onclick="editCustomer('${c.customerId}')">Edit</button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteCustomer('${c.customerId}')">Delete</button>
            </td>
        </tr>
    `).join('');
}

async function addCustomer() {
    const form = document.getElementById('customerForm');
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
            showToast(res.message);
            bootstrap.Modal.getInstance(document.getElementById('customerModal')).hide();
            loadCustomers();
        } else showToast(res.message, 'danger');
    } catch (e) { showToast('Failed to add customer', 'danger'); }
}

async function editCustomer(id) {
    try {
        const res = await apiGet(`/customers/${id}`);
        if (res.success) {
            const c = res.data;
            const form = document.getElementById('customerForm');
            form.firstName.value = c.firstName;
            form.lastName.value = c.lastName;
            form.email.value = c.email;
            form.phone.value = c.phone;
            form.address.value = c.address;
            form.license.value = c.driverLicenseNumber;
            document.getElementById('customerModalTitle').textContent = 'Edit Customer';
            document.getElementById('customerForm').dataset.editId = id;
            new bootstrap.Modal(document.getElementById('customerModal')).show();
        }
    } catch (e) { showToast('Failed to load customer', 'danger'); }
}

async function saveCustomer() {
    const form = document.getElementById('customerForm');
    const editId = form.dataset.editId;
    if (editId) {
        const data = {
            firstName: form.firstName.value.trim(),
            lastName: form.lastName.value.trim(),
            email: form.email.value.trim(),
            phone: form.phone.value.trim(),
            address: form.address.value.trim(),
            driverLicenseNumber: form.license.value.trim()
        };
        try {
            const res = await apiPut(`/customers/${editId}`, data);
            if (res.success) {
                showToast(res.message);
                bootstrap.Modal.getInstance(document.getElementById('customerModal')).hide();
                loadCustomers();
            } else showToast(res.message, 'danger');
        } catch (e) { showToast('Failed to update customer', 'danger'); }
    } else addCustomer();
}

async function deleteCustomer(id) {
    if (!confirm('Delete customer ' + id + '? This will also remove their bookings.')) return;
    try {
        const res = await apiDelete(`/customers/${id}`);
        if (res.success) { showToast(res.message); loadCustomers(); }
        else showToast(res.message, 'danger');
    } catch (e) { showToast('Failed to delete customer', 'danger'); }
}

function resetCustomerForm() {
    document.getElementById('customerForm').reset();
    document.getElementById('customerForm').dataset.editId = '';
    document.getElementById('customerModalTitle').textContent = 'Add Customer';
}

// ========== VEHICLES ==========
async function loadVehicles() {
    try {
        const res = await apiGet('/vehicles');
        if (res.success) renderVehiclesTable(res.data);
    } catch (e) { showToast('Failed to load vehicles', 'danger'); }
}

function renderVehiclesTable(vehicles) {
    const tbody = document.getElementById('vehiclesTableBody');
    if (!tbody) return;
    if (!vehicles || vehicles.length === 0) {
        tbody.innerHTML = '<tr><td colspan="9" class="text-center py-4 text-muted">No vehicles found</td></tr>';
        return;
    }
    tbody.innerHTML = vehicles.map(v => `
        <tr>
            <td>${v.vehicleId}</td>
            <td>${v.make}</td>
            <td>${v.model}</td>
            <td>${v.year}</td>
            <td><span class="badge bg-secondary">${v.vehicleType}</span></td>
            <td>${v.licensePlateNumber}</td>
            <td>${formatCurrency(v.dailyRate)}</td>
            <td><span class="badge ${v.status === 'Available' ? 'bg-success' : v.status === 'Booked' ? 'bg-warning text-dark' : 'bg-secondary'}">${v.status}</span></td>
            <td>
                <button class="btn btn-sm btn-outline-primary me-1" onclick="editVehicle('${v.vehicleId}')">Edit</button>
                <button class="btn btn-sm btn-outline-info me-1" onclick="changeVehicleStatus('${v.vehicleId}','${v.status}')">Status</button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteVehicle('${v.vehicleId}')">Delete</button>
            </td>
        </tr>
    `).join('');
}

async function addVehicle() {
    const form = document.getElementById('vehicleForm');
    const data = {
        make: form.make.value.trim(),
        model: form.model.value.trim(),
        year: parseInt(form.year.value),
        vehicleType: form.vehicleType.value,
        licensePlateNumber: form.licensePlate.value.trim(),
        dailyRate: parseFloat(form.dailyRate.value),
        mileage: parseInt(form.mileage.value)
    };
    if (!data.make || !data.model || !data.year || !data.licensePlateNumber || !data.dailyRate) {
        showToast('Please fill all required fields', 'warning');
        return;
    }
    try {
        const res = await apiPost('/vehicles', data);
        if (res.success) {
            showToast(res.message);
            bootstrap.Modal.getInstance(document.getElementById('vehicleModal')).hide();
            loadVehicles();
        } else showToast(res.message, 'danger');
    } catch (e) { showToast('Failed to add vehicle', 'danger'); }
}

async function editVehicle(id) {
    try {
        const res = await apiGet(`/vehicles/${id}`);
        if (res.success) {
            const v = res.data;
            const form = document.getElementById('vehicleForm');
            form.make.value = v.make;
            form.model.value = v.model;
            form.year.value = v.year;
            form.vehicleType.value = v.vehicleType;
            form.licensePlate.value = v.licensePlateNumber;
            form.dailyRate.value = v.dailyRate;
            form.mileage.value = v.mileage;
            document.getElementById('vehicleModalTitle').textContent = 'Edit Vehicle';
            document.getElementById('vehicleForm').dataset.editId = id;
            new bootstrap.Modal(document.getElementById('vehicleModal')).show();
        }
    } catch (e) { showToast('Failed to load vehicle', 'danger'); }
}

async function saveVehicle() {
    const form = document.getElementById('vehicleForm');
    const editId = form.dataset.editId;
    const data = {
        make: form.make.value.trim(),
        model: form.model.value.trim(),
        year: parseInt(form.year.value),
        vehicleType: form.vehicleType.value,
        licensePlateNumber: form.licensePlate.value.trim(),
        dailyRate: parseFloat(form.dailyRate.value),
        mileage: parseInt(form.mileage.value)
    };
    if (editId) {
        try {
            const res = await apiPut(`/vehicles/${editId}`, data);
            if (res.success) {
                showToast(res.message);
                bootstrap.Modal.getInstance(document.getElementById('vehicleModal')).hide();
                loadVehicles();
            } else showToast(res.message, 'danger');
        } catch (e) { showToast('Failed to update vehicle', 'danger'); }
    } else addVehicle();
}

async function changeVehicleStatus(id, current) {
    const statuses = ['Available', 'Booked', 'In Service'];
    const options = statuses.map(s =>
        `<option value="${s}" ${s === current ? 'selected' : ''}>${s}</option>`
    ).join('');
    const html = `
        <div class="mb-3">
            <label class="form-label">Select new status</label>
            <select class="form-select" id="statusSelect">${options}</select>
        </div>
    `;
    Swal.fire({
        title: 'Change Vehicle Status',
        html: html,
        showCancelButton: true,
        confirmButtonText: 'Update'
    }).then(async (result) => {
        if (result.isConfirmed) {
            const status = document.getElementById('statusSelect').value;
            try {
                const res = await apiPut(`/vehicles/${id}/status`, { status });
                if (res.success) { showToast(res.message); loadVehicles(); }
                else showToast(res.message, 'danger');
            } catch (e) { showToast('Failed to update status', 'danger'); }
        }
    });
}

async function deleteVehicle(id) {
    if (!confirm('Delete vehicle ' + id + '?')) return;
    try {
        const res = await apiDelete(`/vehicles/${id}`);
        if (res.success) { showToast(res.message); loadVehicles(); }
        else showToast(res.message, 'danger');
    } catch (e) { showToast('Failed to delete vehicle', 'danger'); }
}

function resetVehicleForm() {
    document.getElementById('vehicleForm').reset();
    document.getElementById('vehicleForm').dataset.editId = '';
    document.getElementById('vehicleModalTitle').textContent = 'Add Vehicle';
}

// ========== BOOKINGS ==========
async function loadBookings() {
    try {
        const res = await apiGet('/bookings');
        if (res.success) renderBookingsTable(res.data);
    } catch (e) { showToast('Failed to load bookings', 'danger'); }
}

function renderBookingsTable(bookings) {
    const tbody = document.getElementById('bookingsTableBody');
    if (!tbody) return;
    if (!bookings || bookings.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center py-4 text-muted">No bookings found</td></tr>';
        return;
    }
    tbody.innerHTML = bookings.map(b => `
        <tr>
            <td>${b.bookingId}</td>
            <td>${b.customer ? b.customer.firstName + ' ' + b.customer.lastName : b.customerId}</td>
            <td>${b.vehicle ? b.vehicle.make + ' ' + b.vehicle.model : b.vehicleId}</td>
            <td>${formatDate(b.pickupDate)}</td>
            <td>${formatDate(b.returnDate)}</td>
            <td><span class="badge ${b.bookingStatus === 'Confirmed' ? 'bg-success' : b.bookingStatus === 'Cancelled' ? 'bg-danger' : 'bg-secondary'}">${b.bookingStatus}</span></td>
            <td>
                ${b.bookingStatus === 'Confirmed' ? `<button class="btn btn-sm btn-outline-danger" onclick="cancelBooking('${b.bookingId}')">Cancel</button>` : '-'}
            </td>
        </tr>
    `).join('');
}

async function cancelBooking(id) {
    if (!confirm('Cancel booking ' + id + '?')) return;
    try {
        const res = await apiPut(`/bookings/${id}/cancel`, {});
        if (res.success) { showToast(res.message); loadBookings(); }
        else showToast(res.message, 'danger');
    } catch (e) { showToast('Failed to cancel booking', 'danger'); }
}

// ========== BILLING ==========
async function loadInvoices() {
    try {
        const res = await apiGet('/billing');
        if (res.success) renderInvoicesTable(res.data);
    } catch (e) { showToast('Failed to load invoices', 'danger'); }
}

function renderInvoicesTable(invoices) {
    const tbody = document.getElementById('invoicesTableBody');
    if (!tbody) return;
    if (!invoices || invoices.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center py-4 text-muted">No invoices found</td></tr>';
        return;
    }
    tbody.innerHTML = invoices.map(inv => `
        <tr>
            <td>${inv.invoiceId}</td>
            <td>${inv.bookingId}</td>
            <td>${inv.totalDays}</td>
            <td>${formatCurrency(inv.totalAmount)}</td>
            <td>${formatDate(inv.paymentDate)}</td>
            <td><span class="badge bg-info text-dark">${inv.paymentMode}</span></td>
        </tr>
    `).join('');
}

async function generateInvoice() {
    const bookingId = document.getElementById('invoiceBookingId').value.trim();
    const paymentMode = document.getElementById('paymentMode').value;
    if (!bookingId) { showToast('Please enter Booking ID', 'warning'); return; }
    try {
        const res = await apiPost('/billing/generate', { bookingId, paymentMode });
        if (res.success) {
            showToast(res.message);
            document.getElementById('invoiceBookingId').value = '';
            loadInvoices();
            loadBookings();
            loadVehicles();
        } else showToast(res.message, 'danger');
    } catch (e) { showToast('Failed to generate invoice', 'danger'); }
}

// ========== DASHBOARD ==========
async function loadDashboardStats() {
    try {
        const [vRes, cRes, bRes, iRes] = await Promise.all([
            apiGet('/vehicles'),
            apiGet('/customers'),
            apiGet('/bookings'),
            apiGet('/billing')
        ]);
        const vehicles = vRes.data || [];
        const customers = cRes.data || [];
        const bookings = bRes.data || [];
        const invoices = iRes.data || [];

        document.getElementById('totalVehicles').textContent = vehicles.length;
        document.getElementById('totalCustomers').textContent = customers.length;
        document.getElementById('totalBookings').textContent = bookings.length;
        document.getElementById('totalRevenue').textContent = formatCurrency(
            invoices.reduce((sum, inv) => sum + (inv.totalAmount || 0), 0)
        );
    } catch (e) { showToast('Failed to load dashboard stats', 'danger'); }
}

// ========== INIT ==========
document.addEventListener('DOMContentLoaded', () => {
    const page = document.body.dataset.page;
    if (page === 'dashboard') loadDashboardStats();
    else if (page === 'customers') loadCustomers();
    else if (page === 'vehicles') loadVehicles();
    else if (page === 'bookings') loadBookings();
    else if (page === 'billing') loadInvoices();
});
