document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('add-customer-form');
    const errorContainer = document.getElementById('form-errors');
    const fields = ['firstName', 'lastName', 'email'];

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        clearAllErrors();

        const customerData = {
            firstName: document.getElementById('firstName').value,
            lastName: document.getElementById('lastName').value,
            email: document.getElementById('email').value,
        };

        try {
            const response = await fetch('/api/customers', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(customerData),
            });

            if (response.ok) {
                window.location.href = '/customers?successMessage=Customer+created+successfully!';
            } else if (response.status === 400) {
                const errors = await response.json();
                displayFieldErrors(errors);
            } else {
                throw new Error('An unexpected server error occurred. Please try again.');
            }
        } catch (error) {
            displayGeneralError(error.message);
        }
    });

    function displayFieldErrors(errors) {
        for (const field in errors) {
            const errorElement = document.getElementById(`${field}-error`);
            const inputElement = document.getElementById(field);
            if (errorElement && inputElement) {
                errorElement.textContent = errors[field];
                inputElement.classList.add('is-invalid');
                errorElement.style.display = 'block';
            }
        }
    }

    function displayGeneralError(message) {
        errorContainer.innerHTML = `<p>${message}</p>`;
        errorContainer.classList.remove('d-none');
    }

    function clearAllErrors() {
        errorContainer.classList.add('d-none');
        errorContainer.innerHTML = '';
        fields.forEach(field => {
            const errorElement = document.getElementById(`${field}-error`);
            const inputElement = document.getElementById(field);
            if (errorElement && inputElement) {
                errorElement.textContent = '';
                inputElement.classList.remove('is-invalid');
                errorElement.style.display = 'none';
            }
        });
    }
});