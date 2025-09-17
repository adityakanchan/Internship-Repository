// This file contains the JavaScript code for the application. It handles the interactivity and dynamic behavior of the webpage.

document.addEventListener('DOMContentLoaded', () => {
    const button = document.getElementById('myButton');
    const output = document.getElementById('output');

    button.addEventListener('click', () => {
        output.textContent = 'Button was clicked!';
    });
});

const apiBase = '/api/orders';

document.getElementById('createOrderForm').onsubmit = async function(e) {
    e.preventDefault();
    const userId = document.getElementById('createUserId').value;
    let items;
    try {
        items = JSON.parse(document.getElementById('createOrderItems').value || '[]');
    } catch {
        document.getElementById('createOrderResult').innerText = 'Invalid items JSON!';
        return;
    }
    const res = await fetch(`${apiBase}?userId=${encodeURIComponent(userId)}`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(items)
    });
    document.getElementById('createOrderResult').innerText = await res.text();
};

document.getElementById('getOrderForm').onsubmit = async function(e) {
    e.preventDefault();
    const id = document.getElementById('getOrderId').value;
    const res = await fetch(`${apiBase}/${id}`);
    document.getElementById('getOrderResult').innerText = await res.text();
};

document.getElementById('updateStatusForm').onsubmit = async function(e) {
    e.preventDefault();
    const id = document.getElementById('updateOrderId').value;
    const newStatus = document.getElementById('newStatus').value;
    const comment = document.getElementById('statusComment').value;
    const params = new URLSearchParams({newStatus, comment});
    const res = await fetch(`${apiBase}/${id}/status?${params}`, {method: 'PUT'});
    document.getElementById('updateStatusResult').innerText = await res.text();
};

document.getElementById('cancelOrderForm').onsubmit = async function(e) {
    e.preventDefault();
    const id = document.getElementById('cancelOrderId').value;
    const res = await fetch(`${apiBase}/${id}/cancel`, {method: 'POST'});
    document.getElementById('cancelOrderResult').innerText = await res.text();
};

document.getElementById('orderHistoryForm').onsubmit = async function(e) {
    e.preventDefault();
    const id = document.getElementById('historyOrderId').value;
    const res = await fetch(`${apiBase}/${id}/history`);
    document.getElementById('orderHistoryResult').innerText = await res.text();
};

document.getElementById('loadOrdersBtn').addEventListener('click', loadOrders);

function loadOrders() {
    fetch('http://localhost:8080/orders') // Adjust endpoint if needed
        .then(response => response.json())
        .then(data => displayOrders(data))
        .catch(error => {
            document.getElementById('orders').innerHTML = '<p style="color:red;">Failed to load orders.</p>';
            console.error(error);
        });
}

function displayOrders(orders) {
    const container = document.getElementById('orders');
    if (!orders.length) {
        container.innerHTML = '<p>No orders found.</p>';
        return;
    }
    container.innerHTML = orders.map(order => `
        <div class="order-card">
            <strong>Order ID:</strong> ${order.id}<br>
            <strong>Status:</strong> ${order.status}<br>
            <strong>Created:</strong> ${order.createdAt}<br>
            <strong>Items:</strong>
            <ul>
                ${(order.items || []).map(item => `<li>${item.productName} x ${item.quantity}</li>`).join('')}
            </ul>
        </div>
    `).join('');
}