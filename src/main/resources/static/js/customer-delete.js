document.addEventListener('DOMContentLoaded', () => {
    const deleteModal = document.getElementById('deleteCustomerModal');
    let customerIdToDelete = null;

    if (deleteModal) {
        deleteModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            customerIdToDelete = button.getAttribute('data-customer-id');
        });
    }

    const confirmButton = document.getElementById('confirmDeleteBtn');
    if (confirmButton) {
        confirmButton.addEventListener('click', () => {
            if (customerIdToDelete) {
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = `/customers/${customerIdToDelete}/delete`;

                const csrfToken = document.querySelector('meta[name="_csrf"]').content;
                const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;
                const csrfParameterName = document.querySelector('meta[name="_csrf_parameter_name"]').getAttribute('content');


                const csrfInput = document.createElement('input');
                csrfInput.type = 'hidden';
                csrfInput.name = csrfHeader;
                csrfInput.name = csrfParameterName;
                csrfInput.value = csrfToken;
                form.appendChild(csrfInput);

                document.body.appendChild(form);
                form.submit();
            }
        });
    }
});