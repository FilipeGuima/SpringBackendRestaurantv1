document.addEventListener('DOMContentLoaded', () => {
    const nameFilter = document.getElementById('nameFilter');
    const emailFilter = document.getElementById('emailFilter');
    const dateFilter = document.getElementById('dateFilter');
    const customerContainer = document.getElementById('customer-list-container');
    let debounceTimer;

    const fetchCustomers = async () => {
        const name = nameFilter.value;
        const email = emailFilter.value;
        const creationDate = dateFilter.value;

        const params = new URLSearchParams();
        if (name) params.append('name', name);
        if (email) params.append('email', email);
        if (creationDate) params.append('creationDate', creationDate);

        const url = `/api/customers?${params.toString()}`;

        try {
            const response = await fetch(url);
            if (!response.ok) {
                throw new Error('Network response was not ok');
            }
            const customers = await response.json();
            updateCustomerList(customers);
        } catch (error) {
            console.error('Failed to fetch customers:', error);
            customerContainer.innerHTML = '<div class="alert alert-danger">Failed to load customers.</div>';
        }
    };

    const debounceFetch = () => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(fetchCustomers, 300);
    };

    nameFilter.addEventListener('input', debounceFetch);
    emailFilter.addEventListener('input', debounceFetch);
    dateFilter.addEventListener('change', fetchCustomers);

    function updateCustomerList(customers) {
        customerContainer.innerHTML = '';

        if (customers.length === 0) {
            customerContainer.innerHTML = '<div class="alert alert-info">No customers match the current filter.</div>';
            return;
        }

        customers.forEach(customer => {
            const cardHtml = generateCustomerCard(customer);
            customerContainer.insertAdjacentHTML('beforeend', cardHtml);
        });
    }

    function generateCustomerCard(customer) {
        const creationDate = new Date(customer.creationDate).toLocaleDateString('en-GB', {
            day: '2-digit', month: 'short', year: 'numeric'
        });

        return `
            <div class="col-12 col-md-6 col-xl-3 mb-4">
                <div class="card h-100 shadow-sm text-center">
                    <img src="/images/default.png" class="card-img-top" alt="Customer Avatar"
                         style="height: 150px; width: 150px; object-fit: cover; margin: 1rem auto 0;">
                    <div class="card-body">
                        <h5 class="card-title">${customer.firstName} ${customer.lastName}</h5>
                        <p class="card-text text-muted">
                            <i class="bi bi-envelope-fill me-1"></i>
                            <span>${customer.email}</span>
                        </p>
                        <button type="button" class="btn btn-sm btn-outline-danger delete-btn"
                                data-customer-id="${customer.id}"
                                data-bs-toggle="modal" data-bs-target="#deleteCustomerModal">
                            <i class="bi bi-trash"></i> Delete
                        </button>
                        <button type="button" class="btn btn-sm btn-outline-info view-orders-btn"
                                data-customer-id="${customer.id}"
                                data-customer-name="${customer.firstName} ${customer.lastName}"
                                data-bs-toggle="modal" data-bs-target="#customerOrdersModal">
                            <i class="bi bi-card-list"></i> View Orders
                        </button>
                    </div>
                    <div class="card-footer">
                        <small class="text-muted">Customer since: ${creationDate}</small>
                    </div>
                </div>
            </div>
        `;
    }
});