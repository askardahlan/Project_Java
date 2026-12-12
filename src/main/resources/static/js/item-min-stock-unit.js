document.addEventListener('DOMContentLoaded', () => {
    const unitSelect = document.querySelector('select[name="baseUnit"]');
    const unitIndicator = document.querySelector('.item-min-stock-unit');
    if (!unitSelect || !unitIndicator) return;

    const updateUnitIndicator = () => {
        const selectedUnit = unitSelect.value;
        const label = { ML: 'ml', G: 'g', Pcs: 'pcs' }[selectedUnit] || 'Pilih satuan';
        unitIndicator.textContent = label;
        unitIndicator.dataset.unit = selectedUnit;
    };

    unitSelect.addEventListener('change', updateUnitIndicator);
    updateUnitIndicator();
});
