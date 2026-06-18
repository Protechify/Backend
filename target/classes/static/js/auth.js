function setSession(role, data) {
    const session = { role: role, ...data };
    localStorage.setItem('vrbs_session', JSON.stringify(session));
}

function getSession() {
    try {
        const s = localStorage.getItem('vrbs_session');
        return s ? JSON.parse(s) : null;
    } catch { return null; }
}

function clearSession() {
    localStorage.removeItem('vrbs_session');
}

function isLoggedIn() {
    return getSession() !== null;
}

function isAdmin() {
    const s = getSession();
    return s && s.role === 'admin';
}

function getLoggedInCustomerId() {
    const s = getSession();
    return s && s.role === 'user' ? s.customerId : null;
}

function getLoggedInCustomerName() {
    const s = getSession();
    return s && s.role === 'user' ? s.name : '';
}

function requireAuth(role) {
    const s = getSession();
    if (!s) {
        window.location.href = '../index.html';
        return false;
    }
    if (role && s.role !== role) {
        window.location.href = '../index.html';
        return false;
    }
    return true;
}

function logout() {
    clearSession();
    window.location.href = '../index.html';
}
