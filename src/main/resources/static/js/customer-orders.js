document.addEventListener('DOMContentLoaded', () => {
    const customerOrdersModal = document.getElementById('customerOrdersModal');

    if (customerOrdersModal) {
        customerOrdersModal.addEventListener('show.bs.modal', async (event) => {
            const button = event.relatedTarget;
            const customerId = button.getAttribute('data-customer-id');
            const customerName = button.getAttribute('data-customer-name');
            const modalTitle = customerOrdersModal.querySelector('.modal-title');
            const modalBody = customerOrdersModal.querySelector('.modal-body');

            modalTitle.textContent = `Orders for ${customerName}`;
            await loadOrders(customerId, modalBody);
        });
    }
});

async function loadOrders(customerId, modalBody) {
    modalBody.innerHTML = '<p>Loading...</p>';
    try {
        const response = await fetch(`/api/customers/${customerId}/orders`);
        if (!response.ok) {
            modalBody.innerHTML = response.status === 404
                ? '<div class="alert alert-info">This customer has no orders.</div>'
                : '<div class="alert alert-danger">Failed to fetch orders.</div>';
            return;
        }

        const orders = await response.json();
        let content = '<ul class="list-group">';
        orders.forEach(order => {
            content += `
                <li class="list-group-item d-flex justify-content-between align-items-center" data-order-list-item-id="${order.id}">
                    <span>Order #${order.id} on ${order.date} - Status: <strong>${order.status}</strong></span>
                    <button class="btn btn-sm btn-outline-danger delete-order-from-modal-btn" data-order-id="${order.id}">
                        <i class="bi bi-trash-fill pe-none"></i> </button>
                </li>
            `;
        });
        content += '</ul>';
        modalBody.innerHTML = content;

        attachDeleteListeners(modalBody);

    } catch (error) {
        modalBody.innerHTML = `<div class="alert alert-danger">Error: ${error.message}</div>`;
    }
}

function attachDeleteListeners(modalBody) {
    const deleteButtons = modalBody.querySelectorAll('.delete-order-from-modal-btn');
    deleteButtons.forEach(button => {
        button.addEventListener('click', async (event) => {
            const orderId = event.target.getAttribute('data-order-id');
            if (confirm(`Are you sure you want to delete Order #${orderId}?`)) {

                const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute('content');
                const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

                const response = await fetch(`/api/orders/${orderId}`, {
                    method: 'DELETE',
                    headers: {
                        [csrfHeader]: csrfToken
                    }
                });

                if (response.ok) {
                    const listItem = modalBody.querySelector(`[data-order-list-item-id="${orderId}"]`);
                    if (listItem) {
                        listItem.remove();
                    }
                } else {
                    alert('Failed to delete the order.');
                }
            }
        });
    });
}