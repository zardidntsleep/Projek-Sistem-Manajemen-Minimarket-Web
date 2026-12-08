/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

(() => {
    const card = document.querySelector('.content-card');
    if (!card) return;

    const tbody = card.querySelector('tbody');
    const fmt = n => 'Rp ' + Number(n || 0).toLocaleString('id-ID');

    async function load() {
        const r = await fetch('produk');
        const data = await r.json();

        tbody.innerHTML = data.length ? data.map((p, i) => `
            <tr>
                <td>${i + 1}</td>
                <td>${p.kode}</td>
                <td>${String(p.nama).replace(/[&<>"']/g, c => ({
                    '&': '&amp;',
                    '<': '&lt;',
                    '>': '&gt;',
                    '"': '&quot;',
                    "'": '&#39;'
                }[c]))}</td>
                <td>${fmt(p.harga)}</td>
                <td>${p.stok}</td>
            </tr>
        `).join('') : '<tr><td colspan="5">Belum ada produk.</td></tr>';
    }

    load().catch(e => tbody.innerHTML = `<tr><td colspan="5">${e.message}</td></tr>`);
})();