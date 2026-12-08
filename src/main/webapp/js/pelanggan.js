
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

(() => {
    const $ = (selector, root = document) => root.querySelector(selector);
    const card = $('.content-card');
    if (!card) return;

    const tbody = $('tbody', card);
    const addButton = $('.add-button', card);
    if (!tbody || !addButton) return;

    const modal = document.createElement('div');
    modal.className = 'customer-modal-overlay';
    modal.innerHTML = `
        <div class="customer-modal">
            <h2>Tambah Pelanggan</h2>
            <form id="formPelanggan">
                <label for="namaPelanggan">Nama</label>
                <input id="namaPelanggan" name="nama" required maxlength="100" placeholder="Masukkan nama pelanggan">

                <label for="teleponPelanggan">Nomor Telepon</label>
                <input id="teleponPelanggan" name="telepon" type="tel" required maxlength="20" placeholder="Masukkan nomor telepon">

                <label class="member-check">
                    <input type="checkbox" name="member" value="true" checked>
                    Terdaftar sebagai member
                </label>

                <p id="pesanPelanggan" role="alert"></p>
                <div class="customer-modal-actions">
                    <button type="button" id="batalPelanggan" class="modal-button secondary-button">Batal</button>
                    <button type="submit" class="modal-button primary-action">Simpan</button>
                </div>
            </form>
        </div>`;
    document.body.append(modal);

    function closeModal() {
        modal.classList.remove('is-open');
    }

    addButton.addEventListener('click', () => {
        $('#formPelanggan').reset();
        $('#pesanPelanggan').textContent = '';
        modal.classList.add('is-open');
        $('#namaPelanggan').focus();
    });

    $('#batalPelanggan').addEventListener('click', closeModal);

    modal.addEventListener('click', event => {
        if (event.target === modal) closeModal();
    });

    async function load() {
        const response = await fetch('pelanggan');
        const data = await response.json();

        if (!response.ok) throw new Error(data.message || 'Gagal memuat pelanggan.');

        tbody.innerHTML = data.length ? data.map((item, index) => `
            <tr>
                <td>${index + 1}</td>
                <td>${escapeHtml(item.id)}</td>
                <td>${escapeHtml(item.nama)}</td>
                <td>${escapeHtml(item.telepon)}</td>
                <td><span class="member-badge">${item.member ? 'Member' : 'Non-member'}</span></td>
            </tr>
        `).join('') : '<tr><td colspan="5" class="empty-data">Belum ada data pelanggan.</td></tr>';
    }

    $('#formPelanggan').addEventListener('submit', async event => {
        event.preventDefault();

        const form = event.currentTarget;
        const formData = new FormData(form);
        const body = new URLSearchParams();

        body.set('nama', String(formData.get('nama') || '').trim());
        body.set('telepon', String(formData.get('telepon') || '').trim());
        body.set('member', formData.has('member') ? 'true' : 'false');

        try {
            const response = await fetch('pelanggan', { method: 'POST', body });
            const result = await response.json();

            if (!response.ok) throw new Error(result.message || 'Gagal menyimpan pelanggan.');

            closeModal();
            await load();
        } catch (error) {
            $('#pesanPelanggan').textContent = error.message;
        }
    });

    function escapeHtml(value) {
        return String(value).replace(/[&<>"']/g, char => ({
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#39;'
        }[char]));
    }

    load().catch(error => {
        tbody.innerHTML = `<tr><td colspan="5" class="empty-data">${escapeHtml(error.message)}</td></tr>`;
    });
})();
