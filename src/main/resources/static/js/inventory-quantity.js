document.addEventListener('DOMContentLoaded', () => {
    const unitsByBase = {
        KG: 'g', G: 'g', Liter: 'ml', ML: 'ml', Pcs: 'pcs'
    };

    document.querySelectorAll('form').forEach(form => {
        const itemSelect = form.querySelector('.quantity-item-select');
        const unitSelect = form.querySelector('.quantity-unit-select');
        if (!itemSelect || !unitSelect) return;

        const updateUnits = () => {
            const baseUnit = itemSelect.selectedOptions[0]?.dataset.baseUnit || '';
            const requiredUnit = unitsByBase[baseUnit] || baseUnit;
            let fallback = [...unitSelect.options].find(option => option.value === requiredUnit);
            if (!fallback && baseUnit) {
                fallback = new Option(baseUnit, requiredUnit);
                unitSelect.add(fallback);
            }
            if (requiredUnit && unitSelect.value !== requiredUnit) unitSelect.value = requiredUnit;
            if (!baseUnit) unitSelect.value = '';
        };

        itemSelect.addEventListener('change', updateUnits);
        updateUnits();
    });
});
