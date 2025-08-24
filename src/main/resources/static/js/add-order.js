document.addEventListener('DOMContentLoaded', function() {
    const customerSelect = document.getElementById('customerId');
    const statusSelect = document.getElementById('status');
    const clearCartForm = document.getElementById('clear-cart-form');

    restoreSelection(customerSelect, 'selectedCustomer');
    restoreSelection(statusSelect, 'selectedStatus');

    if (clearCartForm) {
        clearCartForm.addEventListener('submit', () => {
            clearBrowserState();
        });
    }

    function clearBrowserState() {
        localStorage.removeItem('selectedCustomer');
        localStorage.removeItem('selectedStatus');

        if (customerSelect) {
            customerSelect.selectedIndex = 0;
        }
        if (statusSelect) {
            statusSelect.selectedIndex = 0;
        }
    }

    function restoreSelection(selectElement, storageKey) {
        if (!selectElement) return;
        const savedValue = localStorage.getItem(storageKey);
        if (savedValue) {
            selectElement.value = savedValue;
        }
        selectElement.addEventListener('change', () => {
            localStorage.setItem(storageKey, selectElement.value);
        });
    }
});

window.addEventListener('pageshow', function(event) {
    if (event.persisted) {
        window.location.reload();
    }
});