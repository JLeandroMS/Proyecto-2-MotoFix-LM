(() => {
    const toggle = document.querySelector('[data-sidebar-toggle]');
    const sidebar = document.getElementById('sidebar');
    if (toggle && sidebar) {
        toggle.addEventListener('click', () => sidebar.classList.toggle('open'));
    }

    document.querySelectorAll('form[data-confirm]').forEach((form) => {
        form.addEventListener('submit', (event) => {
            const message = form.dataset.confirm || '¿Desea continuar?';
            if (!window.confirm(message)) event.preventDefault();
        });
    });

    const clientSelect = document.querySelector('[data-client-select]');
    const motorcycleSelect = document.querySelector('[data-motorcycle-select]');
    if (clientSelect && motorcycleSelect) {
        const filterMotorcycles = () => {
            const clientId = clientSelect.value;
            let selectedStillVisible = false;
            [...motorcycleSelect.options].forEach((option, index) => {
                if (index === 0) return;
                const visible = clientId !== '' && option.dataset.clientId === clientId;
                option.hidden = !visible;
                option.disabled = !visible;
                if (visible && option.selected) selectedStillVisible = true;
            });
            if (!selectedStillVisible) motorcycleSelect.value = '';
        };
        clientSelect.addEventListener('change', filterMotorcycles);
        filterMotorcycles();
    }

    const saleForm = document.querySelector('[data-quick-sale-form]');
    if (saleForm) {
        const currency = new Intl.NumberFormat('es-CR', { style: 'currency', currency: 'CRC' });
        const taxRate = Number(window.motofixTaxRate || 0.13);
        const subtotalElement = document.getElementById('saleSubtotal');
        const taxElement = document.getElementById('saleTax');
        const totalElement = document.getElementById('saleTotal');

        const recalculate = () => {
            let subtotal = 0;
            saleForm.querySelectorAll('.sale-part-row').forEach((row) => {
                const price = Number(row.dataset.unitPrice || 0);
                const input = row.querySelector('.sale-quantity');
                const quantity = Math.max(0, Number(input?.value || 0));
                subtotal += price * quantity;
            });
            const tax = Math.round(subtotal * taxRate * 100) / 100;
            const total = subtotal + tax;
            if (subtotalElement) subtotalElement.textContent = currency.format(subtotal);
            if (taxElement) taxElement.textContent = currency.format(tax);
            if (totalElement) totalElement.textContent = currency.format(total);
        };

        saleForm.querySelectorAll('.sale-quantity').forEach((input) => input.addEventListener('input', recalculate));
        recalculate();
    }
})();
