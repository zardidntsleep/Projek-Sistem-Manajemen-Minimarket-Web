
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

(() => {

    // ELEMENT HELPER
    const $ = (selector, root = document) =>
        root.querySelector(selector);

    const $$ = (selector, root = document) =>
        [...root.querySelectorAll(selector)];


    // MENGAMBIL BAGIAN HALAMAN
    const cards = $$('main .content-card');

    if (cards.length < 6) {
        console.error('Struktur halaman transaksi tidak lengkap.');
        return;
    }

    const customerCard = cards[0];
    const productCard = cards[1];
    const chosenCard = cards[2];
    const cartCard = cards[3];
    const checkoutCard = cards[4];
    const receiptCard = cards[5];

    const summaryCard = $('.summary-column', checkoutCard);
    const paymentCard = $('.method-column', checkoutCard);

    const productBody = $('tbody', productCard);
    const cartBody = $('tbody', cartCard);

    const search = $('#cariProduk');
    const selected = $('#produkDipilih');
    const qty = $('#jumlah');
    const phone = $('#nomorTelepon');
    const status = $('input[readonly]', customerCard);

    const checkMemberButton =
        $('button.primary-button', customerCard);

    const addCartButton =
        $('button.primary-button', chosenCard);

    const processButton =
        $('button.primary-button', paymentCard);

    const printButton =
        $('.print-button', receiptCard);


    // DATA TRANSAKSI
    let products = [];
    let customers = [];
    let cart = [];
    let selectedProduct = null;
    let customer = null;


    // FORMAT DATA
    const fmt = value =>
        'Rp ' + Number(value || 0).toLocaleString('id-ID');


    const normalizePhone = value =>
        String(value || '').replace(/\D/g, '');


    const esc = value =>
        String(value == null ? '' : value).replace(/[&<>"']/g, char => ({
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#39;'
        }[char]));


    // MEMBACA RESPONS JSON
    async function readJson(response) {

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || 'Permintaan gagal.');
        }

        return data;
    }


    // MENGAMBIL DATA PRODUK DAN PELANGGAN
    async function load() {

        try {

            const response = await fetch('transaksi');

            const data = await readJson(response);

            products = data.produk || [];
            customers = data.pelanggan || [];

            renderProducts();

        } catch (error) {

            console.error('Gagal memuat data:', error);

            productBody.innerHTML = `
                <tr>
                    <td colspan="6" class="empty-data">
                        Gagal mengambil data produk:
                        ${esc(error.message)}
                    </td>
                </tr>
            `;

            showNotice(error.message);
        }
    }


    // MENAMPILKAN PRODUK
    function renderProducts() {

        const keyword = (search.value || '').toLowerCase();

        const rows = products.filter(product =>
            (product.nama + ' ' + product.kode)
                .toLowerCase()
                .includes(keyword)
        );

        if (rows.length === 0) {

            productBody.innerHTML = `
                <tr>
                    <td colspan="6" class="empty-data">
                        Produk tidak ditemukan.
                    </td>
                </tr>
            `;

            return;
        }

        productBody.innerHTML = rows.map((product, index) => `
            <tr>
                <td>${index + 1}</td>
                <td>${esc(product.kode)}</td>
                <td>${esc(product.nama)}</td>
                <td>${fmt(product.harga)}</td>
                <td>${product.stok}</td>
                <td>
                    <button
                        type="button"
                        class="action-button choose-button"
                        data-kode="${esc(product.kode)}"
                        ${product.stok < 1 ? 'disabled' : ''}>
                        Pilih
                    </button>
                </td>
            </tr>
        `).join('');
    }


    // PERHITUNGAN DISKON MEMBER
    function discount(subtotal) {

        if (subtotal >= 1000000) return subtotal * 0.25;
        if (subtotal >= 800000) return subtotal * 0.20;
        if (subtotal >= 600000) return subtotal * 0.15;
        if (subtotal >= 400000) return subtotal * 0.10;
        if (subtotal >= 200000) return subtotal * 0.05;

        return 0;
    }


    // MENAMPILKAN DAFTAR BELANJA
    function renderCart() {

        if (cart.length === 0) {

            cartBody.innerHTML = `
                <tr>
                    <td colspan="7" class="empty-data">
                        Belum ada produk dalam daftar belanja.
                    </td>
                </tr>
            `;

        } else {

            cartBody.innerHTML = cart.map((item, index) => `
                <tr>
                    <td>${index + 1}</td>
                    <td>${esc(item.kode)}</td>
                    <td>${esc(item.nama)}</td>
                    <td>${fmt(item.harga)}</td>
                    <td>${item.jumlah}</td>
                    <td>${fmt(item.harga * item.jumlah)}</td>
                    <td>
                        <button
                            type="button"
                            class="action-button delete-button"
                            data-index="${index}">
                            Hapus
                        </button>
                    </td>
                </tr>
            `).join('');
        }

        const subtotal = cart.reduce(
            (sum, item) => sum + item.harga * item.jumlah,
            0
        );

        const diskon = customer && customer.member
            ? discount(subtotal)
            : 0;

        const pajak = (subtotal - diskon) * 0.1;

        const total = subtotal - diskon + pajak;

        const values = [
            subtotal,
            diskon,
            pajak,
            total
        ];

        $$('.summary-row span:last-child', summaryCard)
            .forEach((element, index) => {

                element.textContent = fmt(values[index] || 0);

            });
    }


    // MEMERIKSA MEMBER
    checkMemberButton.addEventListener('click', () => {

        const rawPhone = phone.value.trim();

        // Jika nomor kosong, gunakan pelanggan umum
        if (!rawPhone) {

            customer = null;
            status.value = 'Pelanggan umum';

            renderCart();
            return;
        }

        // Memastikan nomor hanya berisi angka
        if (!/^[0-9]+$/.test(rawPhone)) {

            customer = null;
            status.value = 'Nomor tidak valid';

            renderCart();

            return showNotice(
                'Nomor telepon hanya boleh berisi angka.'
            );
        }

        // Memastikan panjang nomor 10 sampai 15 angka
        if (rawPhone.length < 10 || rawPhone.length > 15) {

            customer = null;
            status.value = 'Nomor tidak valid';

            renderCart();

            return showNotice(
                'Nomor telepon harus terdiri dari 10 sampai 15 angka.'
            );
        }

        const inputPhone = normalizePhone(rawPhone);

        // Mencari pelanggan berdasarkan nomor telepon
        customer = customers.find(item =>
            normalizePhone(item.telepon) === inputPhone
        ) || null;

        if (customer) {

            status.value = customer.nama +
                (customer.member
                    ? ' (Member)'
                    : ' (Non-member)');

        } else {

            status.value = 'Pelanggan tidak ditemukan';
        }

        renderCart();
    });


    // MEMILIH PRODUK
    productBody.addEventListener('click', event => {

        const button = event.target.closest('[data-kode]');

        if (!button) return;

        selectedProduct = products.find(product =>
            product.kode === button.dataset.kode
        );

        if (!selectedProduct) return;

        selected.value =
            selectedProduct.kode + ' - ' + selectedProduct.nama;

    });


    // MENAMBAHKAN PRODUK KE KERANJANG
    addCartButton.addEventListener('click', () => {

        if (!selectedProduct) {

            return showNotice('Pilih produk terlebih dahulu.');
        }

        const amount = Number(qty.value);

        if (!Number.isInteger(amount) || amount < 1) {

            return showNotice(
                'Jumlah harus bilangan bulat positif.'
            );
        }

        const existing = cart.find(item =>
            item.kode === selectedProduct.kode
        );

        const alreadyAdded = existing
            ? existing.jumlah
            : 0;

        if (amount + alreadyAdded > selectedProduct.stok) {

            return showNotice(
                'Jumlah melebihi stok tersedia.'
            );
        }

        if (existing) {

            existing.jumlah += amount;

        } else {

            cart.push({
                ...selectedProduct,
                jumlah: amount
            });
        }

        qty.value = '';

        selected.value = '';

        selectedProduct = null;

        renderCart();
    });


    // MENGHAPUS PRODUK DARI KERANJANG
    cartBody.addEventListener('click', event => {

        const button = event.target.closest('[data-index]');

        if (!button) return;

        const index = Number(button.dataset.index);

        cart.splice(index, 1);

        renderCart();
    });


    // MEMPROSES PEMBAYARAN
    processButton.addEventListener('click', async () => {

        if (cart.length === 0) {

            return showNotice(
                'Daftar belanja masih kosong.'
            );
        }

        const methodInput =
            $('input[name="metode"]:checked', paymentCard);

        if (!methodInput) {

            return showNotice(
                'Pilih metode pembayaran.'
            );
        }

        const body = new URLSearchParams();

        if (customer) {

            body.set('pelangganId', customer.id);
        }

        cart.forEach(item => {

            body.append('kode', item.kode);

            body.append('jumlah', item.jumlah);
        });

        body.set('metode', methodInput.value);

        body.set('uangDibayar', $('#uang').value);

        body.set('referensi', $('#referensi').value);

        try {

            const response = await fetch('transaksi', {
                method: 'POST',
                body: body
            });

            const result = await readJson(response);

            const notaResponse = await fetch(
                'nota?id=' + encodeURIComponent(result.id)
            );

            const nota = await readJson(notaResponse);

            showReceipt(nota, result);

            cart = [];

            customer = null;

            selectedProduct = null;

            selected.value = '';

            phone.value = '';

            status.value = 'Belum diperiksa';

            renderCart();

            await load();

            showNotice(
                'Transaksi berhasil. ID: ' + result.id
            );

        } catch (error) {

            console.error('Transaksi gagal:', error);

            showNotice(error.message);
        }
    });


    // MENAMPILKAN NOTA
    function showReceipt(nota, payment) {

        const info = $$('.receipt-info div span:last-child', receiptCard);

        const infoValues = [
            nota.id,
            nota.tanggal,
            nota.kasir,
            nota.pelanggan
        ];

        info.forEach((element, index) => {

            element.textContent = infoValues[index] || '-';

        });

        const tableBody = $('.receipt-table tbody', receiptCard);

        tableBody.innerHTML = (nota.detail || []).map(item => `
            <tr>
                <td>${esc(item.nama)}</td>
                <td>${item.jumlah}</td>
                <td>${fmt(item.subtotal)}</td>
            </tr>
        `).join('');

        const values = [
            nota.subtotal,
            nota.diskon,
            nota.pajak,
            nota.total,
            nota.metode,
            payment.dibayar,
            payment.kembalian
        ];

        $$('.receipt-total div span:last-child', receiptCard)
            .forEach((element, index) => {

                element.textContent = index === 4
                    ? (values[index] || '-')
                    : fmt(values[index]);

            });
    }


    // NOTIFIKASI
    function showNotice(message) {

        let modal = $('#transaksiNotice');

        if (!modal) {

            modal = document.createElement('div');

            modal.id = 'transaksiNotice';

            modal.className = 'notice-overlay';

            modal.innerHTML = `
                <div class="notice-dialog">

                    <p id="transaksiNoticeText"></p>

                    <button
                        type="button"
                        id="transaksiNoticeClose"
                        class="action-button primary-action">
                        Tutup
                    </button>

                </div>
            `;

            document.body.append(modal);

            $('#transaksiNoticeClose', modal)
                .addEventListener('click', () => modal.remove());

            modal.addEventListener('click', event => {

                if (event.target === modal) {
                    modal.remove();
                }

            });
        }

        $('#transaksiNoticeText', modal).textContent = message;
    }


    // CETAK NOTA
    printButton.addEventListener('click', () => {

        window.print();

    });


    // PENCARIAN PRODUK
    search.addEventListener('input', renderProducts);


    // MEMUAT DATA SAAT HALAMAN DIBUKA
    renderCart();

    load();

})();
