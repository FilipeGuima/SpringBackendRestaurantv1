document.addEventListener('DOMContentLoaded', () => {
    const statusFilter = document.getElementById('statusFilter');
    const orderContainer = document.getElementById('order-list-container');

    statusFilter.addEventListener('change', async () => {
        const status = statusFilter.value;
        const url = status ? `/api/orders?status=${status}` : '/api/orders';

        try {
            const response = await fetch(url);
            if (!response.ok) {
                throw new Error('Network response was not ok');
            }
            const orders = await response.json();
            updateOrderList(orders);
        } catch (error) {
            console.error('Failed to fetch orders:', error);
            orderContainer.innerHTML = '<div class="alert alert-danger">Failed to load orders.</div>';
        }
    });

    function updateOrderList(orders) {
        orderContainer.innerHTML = '';

        if (orders.length === 0) {
            orderContainer.innerHTML = '<div class="alert alert-info">No orders found with the selected status.</div>';
            return;
        }

        orders.forEach(order => {
            const cardHtml = generateOrderCard(order);
            orderContainer.insertAdjacentHTML('beforeend', cardHtml);
        });
    }

    function generateOrderCard(order) {
        const isAdmin = orderContainer.getAttribute('data-is-admin') === 'true' ;

        const statusClasses = {
            PENDING: 'text-bg-warning',
            PREPARING: 'text-bg-info',
            DELIVERED: 'text-bg-success'
        };
        const badgeClass = statusClasses[order.status] || 'text-bg-secondary';
        const orderDate = new Date(order.date).toLocaleDateString('en-GB', { day: '2-digit', month: 'short', year: 'numeric' });

        const deleteButtonHtml = isAdmin ? `
            <button type="button" class="btn btn-outline-danger delete-btn"
                    data-order-id="${order.id}"
                    data-bs-toggle="modal" data-bs-target="#deleteConfirmationModal">
                <i class="bi bi-trash"></i>
            </button>
        ` : '';

        return `
            <div class="col-12 col-md-6 col-xl-3 mb-4">
                <div class="card h-100 shadow-sm">
                    <div class="card-body d-flex flex-column">
                        <h5 class="card-title">Order #${order.id}</h5>
                        <p class="card-text mb-4">
                            <strong>Customer:</strong> <span>${order.customerName}</span><br/>
                            <strong>Date:</strong> <span>${orderDate}</span>
                        </p>
                        <div class="mt-auto d-flex justify-content-between">
                            <a href="/orders/${order.id}" class="btn btn-outline-primary">View Details</a>
                            ${deleteButtonHtml}
                        </div>
                    </div>
                    <div class="card-footer">
                        <span class="badge rounded-pill ${badgeClass}">
                            ${order.status}
                        </span>
                    </div>
                </div>
            </div>`;
    }
});