document.addEventListener('DOMContentLoaded', function () {
    const deleteModal = document.getElementById('deleteConfirmationModal');
    if (deleteModal) {
        let orderIdToDelete = null;
        let orderCardToDelete = null;

        deleteModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            orderIdToDelete = button.getAttribute('data-order-id');
            orderCardToDelete = button.closest('.col-12');
        });

        const confirmDeleteButton = deleteModal.querySelector('#confirmDeleteBtn');
        confirmDeleteButton.addEventListener('click', async () => {
            if (!orderIdToDelete) return;

            try {
                const csrfToken = document.querySelector('meta[name="_csrf"]').content;
                const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;

                const response = await fetch(`/api/orders/${orderIdToDelete}`, {
                    method: 'DELETE',
                    headers: {
                        [csrfHeader]: csrfToken
                    }
                });

                if (response.ok) {
                    if (orderCardToDelete) {
                        orderCardToDelete.remove();
                    }
                    const modalInstance = bootstrap.Modal.getInstance(deleteModal);
                    modalInstance.hide();
                } else {
                    alert('Failed to delete the order.');
                }
            } catch (error) {
                alert(`An error occurred: ${error.message}`);
            }
        });
    }
});