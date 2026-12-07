const API = '/api/v1/theatre-bookings';
const $ = (id) => document.getElementById(id);
let currentBookings = [];

function showAlert(message, type = 'danger') {
  $('alertArea').innerHTML = `<div class="alert alert-${type} alert-dismissible fade show" role="alert">${escapeHtml(message)}<button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button></div>`;
}
function escapeHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, ch => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[ch]));
}
async function request(url, options = {}) {
  const response = await fetch(url, {
    ...options,
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) }
  });
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try {
      const body = await response.json();
      message = body.messages ? Object.values(body.messages).join(', ') : (body.error || message);
    } catch (_) {}
    throw new Error(message);
  }
  if (response.status === 204) return null;
  return response.json();
}
function updatePreview() {
  const seats = Number($('seatsBooked').value || 0);
  const price = Number($('unitPrice').value || 0);
  $('amountPreview').textContent = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(seats * price);
}
function resetForm() {
  $('bookingForm').reset();
  $('bookingId').value = '';
  $('formHeading').textContent = 'Add New Booking';
  $('saveButton').textContent = 'Save Booking';
  updatePreview();
}
function renderRows(bookings) {
  currentBookings = bookings;
  $('bookingRows').innerHTML = bookings.length ? bookings.map(b => `
    <tr>
      <td>#${b.bookingId}</td>
      <td><strong>${escapeHtml(b.customerName)}</strong><div class="text-muted small">${escapeHtml(b.movieName)}</div></td>
      <td>${escapeHtml(b.showDate)}<div class="text-muted small">${escapeHtml(b.showTime)}</div></td>
      <td>${b.seatsBooked}</td>
      <td>${Number(b.totalAmount).toLocaleString('en-IN', {style:'currency', currency:'INR'})}</td>
      <td class="text-nowrap">
        <button class="btn btn-sm btn-outline-primary action-btn" onclick="editBooking(${b.bookingId})">Edit</button>
        <button class="btn btn-sm btn-outline-danger" onclick="cancelBooking(${b.bookingId})">Cancel</button>
      </td>
    </tr>`).join('') : '<tr><td colspan="6" class="text-center text-muted py-4">No bookings found.</td></tr>';
  $('recordCount').textContent = `${bookings.length} booking(s) displayed`;
  $('totalBookings').textContent = bookings.length;
  $('totalSeats').textContent = bookings.reduce((sum, b) => sum + Number(b.seatsBooked || 0), 0);
  const revenue = bookings.reduce((sum, b) => sum + Number(b.totalAmount || 0), 0);
  $('totalRevenue').textContent = revenue.toLocaleString('en-IN', {style:'currency', currency:'INR'});
}
async function loadBookings(url = API) {
  try { renderRows(await request(url)); }
  catch (error) { showAlert(error.message); }
}
$('bookingForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  const id = $('bookingId').value;
  const payload = {
    customerName: $('customerName').value.trim(),
    movieName: $('movieName').value.trim(),
    showDate: $('showDate').value,
    showTime: $('showTime').value,
    seatsBooked: Number($('seatsBooked').value),
    unitPrice: Number($('unitPrice').value)
  };
  try {
    await request(id ? `${API}/${id}` : API, { method: id ? 'PUT' : 'POST', body: JSON.stringify(payload) });
    showAlert(id ? 'Booking updated successfully.' : 'Booking created successfully.', 'success');
    resetForm();
    await loadBookings();
  } catch (error) { showAlert(error.message); }
});
window.editBooking = (id) => {
  const b = currentBookings.find(item => item.bookingId === id);
  if (!b) return;
  $('bookingId').value = b.bookingId;
  $('customerName').value = b.customerName;
  $('movieName').value = b.movieName;
  $('showDate').value = b.showDate;
  $('showTime').value = b.showTime;
  $('seatsBooked').value = b.seatsBooked;
  $('unitPrice').value = b.unitPrice;
  $('formHeading').textContent = `Edit Booking #${id}`;
  $('saveButton').textContent = 'Update Booking';
  updatePreview();
  window.scrollTo({ top: 0, behavior: 'smooth' });
};
window.cancelBooking = async (id) => {
  if (!confirm(`Cancel booking #${id}? This will delete the booking record.`)) return;
  try {
    await request(`${API}/${id}`, { method: 'DELETE' });
    showAlert('Booking cancelled successfully.', 'success');
    await loadBookings();
  } catch (error) { showAlert(error.message); }
};
function configureFilter() {
  const type = $('filterType').value;
  const input = $('filterValue');
  input.type = type === 'date' ? 'date' : 'text';
  input.placeholder = type === 'date' ? 'Select show date' : type === 'movie' ? 'Enter movie name' : type === 'customer' ? 'Enter customer name' : 'No filter required';
  input.disabled = type === 'all';
}
$('filterType').addEventListener('change', configureFilter);
$('filterButton').addEventListener('click', async () => {
  const type = $('filterType').value;
  const value = $('filterValue').value.trim();
  if (type === 'all') return loadBookings();
  if (!value) return showAlert('Please enter a value for the selected report.');
  const params = new URLSearchParams({ [type === 'date' ? 'showDate' : type === 'movie' ? 'movieName' : 'customerName']: value });
  const suffix = type === 'date' ? 'date' : type;
  await loadBookings(`${API}/reports/${suffix}?${params.toString()}`);
});
$('clearFilterButton').addEventListener('click', () => {
  $('filterType').value = 'all';
  $('filterValue').value = '';
  configureFilter();
  loadBookings();
});
$('resetButton').addEventListener('click', resetForm);
$('refreshButton').addEventListener('click', () => loadBookings());
$('seatsBooked').addEventListener('input', updatePreview);
$('unitPrice').addEventListener('input', updatePreview);
configureFilter();
loadBookings();
