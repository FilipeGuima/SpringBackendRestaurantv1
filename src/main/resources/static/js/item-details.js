document.addEventListener('DOMContentLoaded', () => {
    const cartActionsContainer = document.getElementById('cart-actions-container');

    const handleCartAction = async (form) => {
        try {
            const formData = new FormData(form);
            const response = await fetch(form.action, {
                method: 'POST',
                body: new URLSearchParams(formData)
            });

            if (!response.ok) {
                throw new Error('Network response was not ok');
            }

            const itemId = response.url.split('/').pop();

            const pageResponse = await fetch(`/menu/item/${itemId}`);
            const newHtml = await pageResponse.text();

            const parser = new DOMParser();
            const doc = parser.parseFromString(newHtml, 'text/html');
            const newCartActions = doc.getElementById('cart-actions-container');

            if (newCartActions) {
                cartActionsContainer.innerHTML = newCartActions.innerHTML;
                attachFormListeners();
            }

        } catch (error) {
            console.error('There was a problem with your fetch operation:', error);
        }
    };

    const attachFormListeners = () => {
        const addForm = document.getElementById('add-item-form');
        const removeForm = document.getElementById('remove-item-form');

        if (addForm) {
            addForm.addEventListener('submit', (e) => {
                e.preventDefault();
                handleCartAction(addForm);
            });
        }

        if (removeForm) {
            removeForm.addEventListener('submit', (e) => {
                e.preventDefault();
                handleCartAction(removeForm);
            });
        }
    };

    attachFormListeners();
});