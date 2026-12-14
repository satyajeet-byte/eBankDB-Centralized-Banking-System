/* Progressive enhancement only. All banking validation remains server-side. */
'use strict';
document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('form[data-confirm]').forEach(form => {
    form.addEventListener('submit', event => {
      if (!window.confirm(form.dataset.confirm)) event.preventDefault();
    });
  });
  const recipient = document.querySelector('[data-recipient-picker]');
  const target = document.getElementById('toAccount');
  if (recipient && target) {
    if (Array.from(recipient.options).some(option => option.value === target.value)) recipient.value = target.value;
    recipient.addEventListener('change', () => { if (recipient.value) target.value = recipient.value; });
    target.addEventListener('input', () => { recipient.value = target.value; });
  }
  const estimate = document.getElementById('fd-estimate');
  const amount = document.getElementById('amount');
  const maturity = document.getElementById('maturity');
  if (estimate && amount && maturity) {
    const format = new Intl.NumberFormat('en-IN', {style: 'currency', currency: 'INR'});
    const utc = value => Date.parse(value + 'T00:00:00Z');
    const calculate = () => {
      const principal = Number(amount.value);
      const days = (utc(maturity.value) - utc(estimate.dataset.start)) / 86400000;
      if (!amount.value || !amount.validity.valid || !maturity.value || !maturity.validity.valid || !Number.isFinite(days) || days <= 0 || principal < 1000) {
        estimate.textContent = 'Enter a valid amount and future maturity date to see the estimate.';
        return;
      }
      const months = Math.floor(days / 30);
      const rate = months <= 6 ? 5 : months <= 12 ? 6 : months <= 24 ? 7 : months <= 36 ? 7.5 : 8;
      const value = principal + principal * rate / 100 * days / 365;
      estimate.textContent = `Estimated maturity value: ${format.format(value)} · ${rate}% p.a. · ${days} days. Indicative only.`;
    };
    amount.addEventListener('input', calculate);
    maturity.addEventListener('input', calculate);
    calculate();
  }
});
