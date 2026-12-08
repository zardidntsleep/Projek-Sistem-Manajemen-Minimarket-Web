/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

(() => {
    const container = document.querySelector('.report-placeholder');
    if (!container) return;

    const now = new Date();
    const monthNames = Array.from({ length: 12 }, (_, index) =>
        new Date(2000, index, 1).toLocaleString('id-ID', { month: 'long' })
    );

    container.classList.add('report-dashboard');
    container.innerHTML = `
        <div class="report-filter">
            <div class="filter-field">
                <label for="lapBulan">Bulan</label>
                <select id="lapBulan">${monthNames.map((name, index) => `<option value="${index + 1}" ${index + 1 === now.getMonth() + 1 ? 'selected' : ''}>${name}</option>`).join('')}</select>
            </div>
            <div class="filter-field">
                <label for="lapTahun">Tahun</label>
                <input id="lapTahun" type="number" min="2000" max="2100" value="${now.getFullYear()}">
            </div>
            <button type="button" id="muatLaporan" class="report-button">Tampilkan</button>
        </div>
        <div id="isiLaporan" aria-live="polite">Memuat laporan...</div>`;

    const $ = selector => document.querySelector(selector);
    const money = value => 'Rp ' + Number(value || 0).toLocaleString('id-ID');
    const safe = value => String(value == null ? '-' : value).replace(/[&<>"']/g, char => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[char]));

    async function loadReport() {
        const month = $('#lapBulan').value;
        const year = $('#lapTahun').value;
        if (!year || Number(year) < 2000 || Number(year) > 2100) {
            throw new Error('Masukkan tahun antara 2000 sampai 2100.');
        }

        const response = await fetch(`laporan?bulan=${encodeURIComponent(month)}&tahun=${encodeURIComponent(year)}`);
        const data = await response.json();
        if (!response.ok) throw new Error(data.message || 'Gagal memuat laporan.');

        $('#isiLaporan').innerHTML = `
            <div class="report-summary-grid">
                <article class="report-stat"><span>Total Transaksi</span><strong>${data.jumlahTransaksi || 0}</strong><small>Transaksi berhasil</small></article>
                <article class="report-stat"><span>Total Pendapatan</span><strong>${money(data.pendapatan)}</strong><small>Akumulasi penjualan</small></article>
                <article class="report-stat"><span>Total Pajak</span><strong>${money(data.pajak)}</strong><small>Pajak penjualan</small></article>
                <article class="report-stat"><span>Pembayaran Tunai</span><strong>${money(data.tunai)}</strong><small>Total pembayaran tunai</small></article>
                <article class="report-stat"><span>Pembayaran QRIS</span><strong>${money(data.qris)}</strong><small>Total pembayaran QRIS</small></article>
                <article class="report-stat"><span>Rata-rata Transaksi</span><strong>${money(data.rataRata)}</strong><small>Per transaksi berhasil</small></article>
            </div>
            <section class="history-panel">
                <div class="history-heading">
                    <div>
                        <h3>Riwayat Transaksi</h3>
                        <p>${monthNames[Number(month) - 1]} ${year}</p>
                    </div>
                    <span>${(data.transaksi || []).length} transaksi</span>
                </div>
                <div class="table-wrapper">
                    <table class="history-table">
                        <thead>
                            <tr>
                                <th>No.</th>
                                <th>ID Transaksi</th>
                                <th>Tanggal</th>
                                <th>Metode Pembayaran</th>
                                <th>Total</th>
                            </tr>
                        </thead>
                        <tbody>${data.transaksi && data.transaksi.length ? data.transaksi.map((item, index) => `
                            <tr>
                                <td>${index + 1}</td>
                                <td class="transaction-id">${safe(item.id)}</td>
                                <td>${safe(item.tanggal)}</td>
                                <td><span class="payment-badge">${safe(item.metode)}</span></td>
                                <td class="amount-cell">${money(item.total)}</td>
                            </tr>
                        `).join('') : '<tr><td colspan="5" class="empty-data">Belum ada transaksi pada periode ini.</td></tr>'}</tbody>
                    </table>
                </div>
            </section>`;
    }

    $('#muatLaporan').addEventListener('click', () => {
        $('#isiLaporan').innerHTML = '<p class="report-loading">Memuat laporan...</p>';
        loadReport().catch(error => {
            $('#isiLaporan').innerHTML = `<p class="report-error">${safe(error.message)}</p>`;
        });
    });

    loadReport().catch(error => {
        $('#isiLaporan').innerHTML = `<p class="report-error">${safe(error.message)}</p>`;
    });
})();