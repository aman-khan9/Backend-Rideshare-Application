/**
 * RideShare Frontend — Interactive Booking Demo
 * Connects to Spring Boot backend APIs
 */

const API_BASE = 'http://localhost:8080'; // API Gateway
const AUTH_API = 'http://localhost:8081'; // Direct auth (fallback if gateway isn't running)
const RIDE_API = 'http://localhost:8083'; // Direct ride service
const DRIVER_API = 'http://localhost:8084'; // Direct driver service

// ============================
// State
// ============================
let state = {
    token: localStorage.getItem('rs_token') || null,
    user: JSON.parse(localStorage.getItem('rs_user') || 'null'),
    currentRide: null,
    selectedRideType: 'STANDARD',
    fareEstimate: null
};

// ============================
// Initialize
// ============================
document.addEventListener('DOMContentLoaded', () => {
    // Navigation listeners
    document.querySelectorAll('.nav-link').forEach(link => {
        link.addEventListener('click', (e) => {
            e.preventDefault();
            navigateTo(link.dataset.page);
        });
    });

    // Role option listeners
    document.querySelectorAll('.role-option').forEach(opt => {
        opt.addEventListener('click', () => {
            document.querySelectorAll('.role-option').forEach(o => o.classList.remove('active'));
            opt.classList.add('active');
        });
    });

    // Check if user is logged in
    if (state.token && state.user) {
        updateAuthUI(true);
    }
});

// ============================
// Navigation
// ============================
function navigateTo(page) {
    document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
    document.querySelectorAll('.nav-link').forEach(l => l.classList.remove('active'));

    document.getElementById(`page-${page}`).classList.add('active');
    document.querySelector(`[data-page="${page}"]`)?.classList.add('active');

    if (page === 'history' && state.token) {
        loadHistory();
    }
}

// ============================
// Modal Management
// ============================
function showModal(id) {
    document.getElementById(id).classList.add('active');
}

function hideModal(id) {
    document.getElementById(id).classList.remove('active');
}

// ============================
// Toast Notifications
// ============================
function showToast(message, type = 'info') {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = `toast ${type} show`;
    setTimeout(() => toast.classList.remove('show'), 3500);
}

// ============================
// Auth
// ============================
async function handleRegister(e) {
    e.preventDefault();
    const email = document.getElementById('regEmail').value;
    const password = document.getElementById('regPassword').value;
    const role = document.querySelector('input[name="role"]:checked').value;

    const btn = document.getElementById('regSubmitBtn');
    btn.innerHTML = '<span class="spinner"></span> Creating...';
    btn.disabled = true;

    try {
        const res = await apiCall('/api/auth/register', 'POST', { email, password, role }, false);
        showToast('Account created successfully! Please login.', 'success');
        hideModal('registerModal');
        setTimeout(() => showModal('loginModal'), 500);
    } catch (err) {
        showToast(err.message || 'Registration failed', 'error');
    } finally {
        btn.innerHTML = '<i class="fas fa-user-plus"></i> Create Account';
        btn.disabled = false;
    }
}

async function handleLogin(e) {
    e.preventDefault();
    const email = document.getElementById('loginEmail').value;
    const password = document.getElementById('loginPassword').value;

    const btn = document.getElementById('loginSubmitBtn');
    btn.innerHTML = '<span class="spinner"></span> Logging in...';
    btn.disabled = true;

    try {
        const res = await apiCall('/api/auth/login', 'POST', { email, password }, false);
        state.token = res.data?.accessToken || res.accessToken;
        state.user = { email, role: res.data?.role || 'RIDER' };
        localStorage.setItem('rs_token', state.token);
        localStorage.setItem('rs_user', JSON.stringify(state.user));

        updateAuthUI(true);
        hideModal('loginModal');
        showToast(`Welcome back, ${email}!`, 'success');
    } catch (err) {
        showToast(err.message || 'Login failed', 'error');
    } finally {
        btn.innerHTML = '<i class="fas fa-sign-in-alt"></i> Login';
        btn.disabled = false;
    }
}

function logout() {
    state.token = null;
    state.user = null;
    localStorage.removeItem('rs_token');
    localStorage.removeItem('rs_user');
    updateAuthUI(false);
    navigateTo('home');
    showToast('Logged out successfully', 'info');
}

function updateAuthUI(isLoggedIn) {
    document.getElementById('nav-auth').style.display = isLoggedIn ? 'none' : 'flex';
    document.getElementById('nav-user').style.display = isLoggedIn ? 'flex' : 'none';
    if (isLoggedIn && state.user) {
        document.getElementById('userName').textContent = state.user.email.split('@')[0];
    }
}

// ============================
// Ride Booking
// ============================
function selectRideType(card) {
    document.querySelectorAll('.ride-type-card').forEach(c => c.classList.remove('active'));
    card.classList.add('active');
    state.selectedRideType = card.dataset.type;
}

function swapLocations() {
    const pickup = document.getElementById('pickupLocation');
    const dropoff = document.getElementById('dropoffLocation');
    const temp = pickup.value;
    pickup.value = dropoff.value;
    dropoff.value = temp;
}

async function estimateFare() {
    const pickup = document.getElementById('pickupLocation').value;
    const dropoff = document.getElementById('dropoffLocation').value;

    if (!pickup || !dropoff) {
        showToast('Please select both pickup and drop-off locations', 'error');
        return;
    }

    if (pickup === dropoff) {
        showToast('Pickup and drop-off cannot be the same', 'error');
        return;
    }

    const [pickupLat, pickupLng] = pickup.split(',').map(Number);
    const [dropoffLat, dropoffLng] = dropoff.split(',').map(Number);

    try {
        const res = await apiCall('/api/rides/estimate-fare', 'POST', {
            pickupLat, pickupLng, dropoffLat, dropoffLng,
            rideType: state.selectedRideType
        });

        state.fareEstimate = res.data || res;

        // Update fare display
        const fare = state.fareEstimate;
        document.getElementById('fareAmount').textContent = `₹${fare.estimatedFare}`;
        document.getElementById('fareDistance').textContent = `${fare.distanceKm} km`;
        document.getElementById('fareDuration').textContent = `${fare.estimatedDurationMins} mins`;
        document.getElementById('fareBase').textContent = `₹${fare.baseFare}`;
        document.getElementById('fareRate').textContent = `₹${fare.perKmRate}/km`;

        if (fare.poolDiscount && parseFloat(fare.poolDiscount) > 0) {
            document.getElementById('fareDiscountRow').style.display = 'flex';
            document.getElementById('fareDiscount').textContent = `-₹${fare.poolDiscount}`;
        } else {
            document.getElementById('fareDiscountRow').style.display = 'none';
        }

        // Show fare step
        document.getElementById('step-location').style.display = 'none';
        document.getElementById('step-fare').style.display = 'block';

        // Update map visualization
        updateMapVisualization(pickupLat, pickupLng, dropoffLat, dropoffLng);

    } catch (err) {
        showToast(err.message || 'Failed to estimate fare', 'error');
    }
}

function backToLocation() {
    document.getElementById('step-location').style.display = 'block';
    document.getElementById('step-fare').style.display = 'none';
}

async function confirmBooking() {
    if (!state.token) {
        showToast('Please login to book a ride', 'error');
        showModal('loginModal');
        return;
    }

    const pickup = document.getElementById('pickupLocation');
    const dropoff = document.getElementById('dropoffLocation');
    const [pickupLat, pickupLng] = pickup.value.split(',').map(Number);
    const [dropoffLat, dropoffLng] = dropoff.value.split(',').map(Number);

    const pickupText = pickup.options[pickup.selectedIndex].text;
    const dropoffText = dropoff.options[dropoff.selectedIndex].text;

    try {
        const res = await apiCall('/api/rides', 'POST', {
            riderId: 1,
            pickupLat, pickupLng, dropoffLat, dropoffLng,
            pickupAddress: pickupText,
            dropoffAddress: dropoffText,
            rideType: state.selectedRideType
        });

        state.currentRide = res.data || res;

        // Show confirmed step
        document.getElementById('step-fare').style.display = 'none';
        document.getElementById('step-confirmed').style.display = 'block';

        // Update ride info
        document.getElementById('summaryRideId').textContent = `#${state.currentRide.id}`;
        document.getElementById('summaryStatus').textContent = state.currentRide.status;
        document.getElementById('summaryFare').textContent = `₹${state.currentRide.fare}`;

        showToast('Ride booked successfully!', 'success');

        // Simulate driver matching
        simulateDriverMatching();

    } catch (err) {
        showToast(err.message || 'Failed to book ride', 'error');
    }
}

function simulateDriverMatching() {
    document.getElementById('rideStatusText').textContent = 'Finding your driver...';
    document.getElementById('rideStatusSubtext').textContent = 'Searching nearby drivers using Haversine matching';

    // Simulate 3-second matching delay
    setTimeout(() => {
        document.getElementById('rideStatusText').textContent = 'Driver found!';
        document.getElementById('rideStatusSubtext').textContent = 'Your driver is on the way';
        document.getElementById('driverInfo').style.display = 'flex';

        // Random driver details
        const drivers = [
            { name: 'Rajesh Kumar', rating: '4.9', vehicle: 'SEDAN', plate: 'DL 01 AB 1234' },
            { name: 'Amit Singh', rating: '4.7', vehicle: 'SUV', plate: 'DL 02 CD 5678' },
            { name: 'Priya Sharma', rating: '4.8', vehicle: 'HATCHBACK', plate: 'HR 26 EF 9012' },
            { name: 'Vikram Patel', rating: '4.6', vehicle: 'SEDAN', plate: 'UP 16 GH 3456' }
        ];
        const driver = drivers[Math.floor(Math.random() * drivers.length)];

        document.getElementById('driverName').textContent = driver.name;
        document.getElementById('driverRating').textContent = driver.rating;
        document.getElementById('driverVehicle').textContent = driver.vehicle;
        document.getElementById('driverPlate').textContent = driver.plate;

        document.getElementById('summaryStatus').textContent = 'ACCEPTED';
        document.getElementById('summaryStatus').style.background = 'rgba(34, 197, 94, 0.15)';
        document.getElementById('summaryStatus').style.color = '#22c55e';

        // Show complete button after driver arrives
        setTimeout(() => {
            document.getElementById('rideStatusText').textContent = 'Driver arrived!';
            document.getElementById('rideStatusSubtext').textContent = 'Tap complete when your ride ends';
            document.getElementById('summaryStatus').textContent = 'IN_PROGRESS';
            document.getElementById('completeRideBtn').style.display = 'flex';
        }, 3000);

    }, 3000);
}

async function cancelRide() {
    if (!state.currentRide) return;

    try {
        await apiCall(`/api/rides/${state.currentRide.id}/cancel`, 'POST');
        document.getElementById('summaryStatus').textContent = 'CANCELLED';
        document.getElementById('summaryStatus').style.background = 'rgba(239, 68, 68, 0.15)';
        document.getElementById('summaryStatus').style.color = '#ef4444';
        document.getElementById('rideStatusText').textContent = 'Ride Cancelled';
        document.getElementById('rideStatusSubtext').textContent = 'Your ride has been cancelled';
        document.getElementById('cancelRideBtn').style.display = 'none';
        document.getElementById('completeRideBtn').style.display = 'none';
        document.getElementById('newRideBtn').style.display = 'flex';
        document.getElementById('driverInfo').style.display = 'none';
        showToast('Ride cancelled', 'info');
    } catch (err) {
        // Even if API fails, update UI for demo
        document.getElementById('summaryStatus').textContent = 'CANCELLED';
        document.getElementById('cancelRideBtn').style.display = 'none';
        document.getElementById('newRideBtn').style.display = 'flex';
        showToast('Ride cancelled', 'info');
    }
}

async function completeRide() {
    if (!state.currentRide) return;

    try {
        await apiCall(`/api/rides/${state.currentRide.id}/status?status=COMPLETED`, 'PUT');
    } catch (err) {
        // Continue with UI update for demo
    }

    document.getElementById('summaryStatus').textContent = 'COMPLETED';
    document.getElementById('summaryStatus').style.background = 'rgba(34, 197, 94, 0.15)';
    document.getElementById('summaryStatus').style.color = '#22c55e';
    document.getElementById('rideStatusText').textContent = '🎉 Ride Complete!';
    document.getElementById('rideStatusSubtext').textContent = 'Thank you for riding with RideShare';
    document.getElementById('cancelRideBtn').style.display = 'none';
    document.getElementById('completeRideBtn').style.display = 'none';
    document.getElementById('newRideBtn').style.display = 'flex';
    showToast('Ride completed! Thank you.', 'success');
}

function newRide() {
    state.currentRide = null;
    state.fareEstimate = null;
    document.getElementById('step-location').style.display = 'block';
    document.getElementById('step-fare').style.display = 'none';
    document.getElementById('step-confirmed').style.display = 'none';
    document.getElementById('pickupLocation').value = '';
    document.getElementById('dropoffLocation').value = '';
    document.getElementById('driverInfo').style.display = 'none';
    document.getElementById('cancelRideBtn').style.display = 'flex';
    document.getElementById('completeRideBtn').style.display = 'none';
    document.getElementById('newRideBtn').style.display = 'none';

    // Reset map
    document.getElementById('mapMarkers').innerHTML = `
        <div class="map-info-box">
            <i class="fas fa-map-marked-alt"></i>
            <p>Select pickup & drop-off to see the route</p>
        </div>`;
}

// ============================
// History
// ============================
async function loadHistory() {
    try {
        const res = await apiCall('/api/rides/history/1', 'GET');
        const rides = res.data || res || [];
        renderHistory(rides);
    } catch (err) {
        // Show empty state
        renderHistory([]);
    }
}

function renderHistory(rides) {
    const container = document.getElementById('historyList');

    if (!rides || rides.length === 0) {
        container.innerHTML = `
            <div class="empty-state">
                <i class="fas fa-car"></i>
                <h3>No rides yet</h3>
                <p>Your completed rides will appear here</p>
                <button class="btn btn-primary" onclick="navigateTo('book')">Book Your First Ride</button>
            </div>`;
        return;
    }

    container.innerHTML = rides.map(ride => `
        <div class="history-card">
            <div class="history-header">
                <span class="history-id">Ride #${ride.id}</span>
                <span class="status-badge" style="background:${getStatusColor(ride.status)}">${ride.status}</span>
            </div>
            <div class="history-route">
                <div>
                    <div style="display:flex;align-items:center;gap:0.5rem;margin-bottom:0.5rem">
                        <span class="route-dot pickup"></span>
                        <span class="route-text">${ride.pickupAddress || `${ride.pickupLat?.toFixed(4)}, ${ride.pickupLng?.toFixed(4)}`}</span>
                    </div>
                    <div style="display:flex;align-items:center;gap:0.5rem">
                        <span class="route-dot dropoff"></span>
                        <span class="route-text">${ride.dropoffAddress || `${ride.dropoffLat?.toFixed(4)}, ${ride.dropoffLng?.toFixed(4)}`}</span>
                    </div>
                </div>
            </div>
            <div class="history-meta">
                <span><i class="fas fa-indian-rupee-sign"></i> ₹${ride.fare}</span>
                <span><i class="fas fa-road"></i> ${ride.distanceKm} km</span>
                <span><i class="fas fa-clock"></i> ${ride.estimatedDurationMins} mins</span>
                <span><i class="fas fa-tag"></i> ${ride.rideType}</span>
            </div>
        </div>
    `).join('');
}

function getStatusColor(status) {
    switch (status) {
        case 'COMPLETED': return 'rgba(34,197,94,0.15)';
        case 'CANCELLED': return 'rgba(239,68,68,0.15)';
        case 'IN_PROGRESS': return 'rgba(245,158,11,0.15)';
        default: return 'rgba(99,102,241,0.15)';
    }
}

// ============================
// Map Visualization
// ============================
function updateMapVisualization(pickupLat, pickupLng, dropoffLat, dropoffLng) {
    const container = document.getElementById('mapMarkers');
    const mapEl = document.getElementById('bookingMap');
    const width = mapEl.offsetWidth;
    const height = mapEl.offsetHeight;

    // Position points with some padding
    const pad = 80;
    const pickupX = pad + Math.random() * 60;
    const pickupY = height / 2 + (Math.random() - 0.5) * 100;
    const dropoffX = width - pad - Math.random() * 60;
    const dropoffY = height / 2 + (Math.random() - 0.5) * 100;

    const pickup = document.getElementById('pickupLocation');
    const dropoff = document.getElementById('dropoffLocation');
    const pickupName = pickup.options[pickup.selectedIndex].text.split(',')[0];
    const dropoffName = dropoff.options[dropoff.selectedIndex].text.split(',')[0];

    // Calculate line angle and length
    const dx = dropoffX - pickupX;
    const dy = dropoffY - pickupY;
    const length = Math.sqrt(dx * dx + dy * dy);
    const angle = Math.atan2(dy, dx) * 180 / Math.PI;

    // Add simulated nearby drivers
    const driverDots = [];
    for (let i = 0; i < 3; i++) {
        const dx2 = pickupX + (Math.random() - 0.5) * 150;
        const dy2 = pickupY + (Math.random() - 0.5) * 150;
        driverDots.push(`
            <div class="map-point driver" style="left:${dx2}px;top:${dy2}px;animation-delay:${i * 0.2}s">
                <div class="point-dot" style="animation:pulse 2s infinite ${i * 0.3}s"></div>
            </div>
        `);
    }

    container.innerHTML = `
        <div class="map-route">
            <div class="map-route-line" style="left:${pickupX + 9}px;top:${pickupY + 9}px;width:${length}px;transform:rotate(${angle}deg)"></div>
            <div class="map-point pickup" style="left:${pickupX}px;top:${pickupY}px">
                <div class="point-dot"></div>
                <span class="point-label">${pickupName}</span>
            </div>
            <div class="map-point dropoff" style="left:${dropoffX}px;top:${dropoffY}px">
                <div class="point-dot"></div>
                <span class="point-label">${dropoffName}</span>
            </div>
            ${driverDots.join('')}
        </div>
    `;
}

// ============================
// API Helper
// ============================
async function apiCall(endpoint, method = 'GET', body = null, requireAuth = true) {
    // Try gateway first, fall back to direct service
    const urls = [API_BASE, getDirectUrl(endpoint)].filter(Boolean);

    let lastError = null;
    for (const base of urls) {
        try {
            const headers = { 'Content-Type': 'application/json' };
            if (requireAuth && state.token) {
                headers['Authorization'] = `Bearer ${state.token}`;
            }

            const config = { method, headers };
            if (body && method !== 'GET') {
                config.body = JSON.stringify(body);
            }

            const res = await fetch(`${base}${endpoint}`, config);
            const data = await res.json();

            if (!res.ok) {
                throw new Error(data.message || `Request failed (${res.status})`);
            }

            return data;
        } catch (err) {
            lastError = err;
            if (err.message && !err.message.includes('Failed to fetch')) {
                throw err; // Re-throw non-network errors
            }
            continue; // Try next URL
        }
    }

    throw lastError || new Error('All API endpoints unreachable');
}

function getDirectUrl(endpoint) {
    if (endpoint.startsWith('/api/auth')) return AUTH_API;
    if (endpoint.startsWith('/api/rides')) return RIDE_API;
    if (endpoint.startsWith('/api/drivers')) return DRIVER_API;
    return null;
}
