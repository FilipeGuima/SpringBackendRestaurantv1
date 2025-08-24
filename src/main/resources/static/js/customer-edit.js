document.addEventListener('DOMContentLoaded', () => {
    const editModalEl = document.getElementById('editCustomerModal');
    if (!editModalEl) return;

    const editForm = document.getElementById('editCustomerForm');
    const errorContainer = document.getElementById('edit-form-errors');
    const modalInstance = new bootstrap.Modal(editModalEl);

    editModalEl.addEventListener('show.bs.modal', (event) => {
        const button = event.relatedTarget;

        const customerId = button.getAttribute('data-customer-id');
        const firstName = button.getAttribute('data-customer-firstname');
        const lastName = button.getAttribute('data-customer-lastname');
        const email = button.getAttribute('data-customer-email');

        clearErrors();

        editForm.querySelector('#editCustomerId').value = customerId;
        editForm.querySelector('#editFirstName').value = firstName;
        editForm.querySelector('#editLastName').value = lastName;
        editForm.querySelector('#editEmail').value = email;
    });

    editForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        clearErrors();

        const customerId = editForm.querySelector('#editCustomerId').value;
        const customerData = {
            firstName: editForm.querySelector('#editFirstName').value,
            lastName: editForm.querySelector('#editLastName').value,
            email: editForm.querySelector('#editEmail').value,
        };

        try {
            const csrfToken = document.querySelector('meta[name="_csrf"]').getAttribute('content');
            const csrfHeader = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

            const response = await fetch(`/api/customers/${customerId}`, {
                method: 'PATCH',
                headers: {
                    'Content-Type': 'application/json',
                    [csrfHeader]: csrfToken
                },
                body: JSON.stringify(customerData),
            });

            if (response.ok) {
                const updatedCustomer = await response.json();
                updateCustomerCard(updatedCustomer);
                modalInstance.hide();
            } else if (response.status === 400) {
                const errors = await response.json();
                displayErrors(errors);
            } else {
                throw new Error(`Server error: ${response.status}`);
            }
        } catch (error) {
            displayErrors({ general: `An error occurred: ${error.message}` });
        }
    });

    function updateCustomerCard(customer) {
        const card = document.querySelector(`.customer-card[data-customer-id='${customer.id}']`);
        if (card) {
            card.querySelector('.card-title').textContent = `${customer.firstName} ${customer.lastName}`;
            card.querySelector('.card-text span').textContent = customer.email;

            const editButton = card.querySelector('.edit-btn');
            if (editButton) {
                editButton.setAttribute('data-customer-firstname', customer.firstName);
                editButton.setAttribute('data-customer-lastname', customer.lastName);
                editButton.setAttribute('data-customer-email', customer.email);
            }
        }
    }

    function displayErrors(errors) {
        let errorList = '<ul>';
        for (const field in errors) {
            errorList += `<li>${errors[field]}</li>`;
        }
        errorList += '</ul>';
        errorContainer.innerHTML = errorList;
        errorContainer.classList.remove('d-none');
    }

    function clearErrors() {
        errorContainer.innerHTML = '';
        errorContainer.classList.add('d-none');
    }
});