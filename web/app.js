// ============================================
// SATE MARANGGI — Premium POS System
// Mode: Local Data (No Server Required)
// ============================================

// ======= LANDING PAGE NAVIGATION =======
const goToLogin = () => {
    const landing = document.getElementById('landing-view');
    const login   = document.getElementById('login-view');
    const ambient = document.getElementById('ambient-bg');

    landing.style.opacity = '0';
    landing.style.transition = 'opacity 0.4s ease';
    setTimeout(() => {
        landing.style.display = 'none';
        login.classList.remove('hidden');
        login.classList.add('active');
        if (ambient) ambient.style.display = 'block';
    }, 400);
};

const goToLanding = () => {
    document.querySelectorAll('.view').forEach(v => {
        v.classList.remove('active');
        v.classList.add('hidden');
    });
    const landing = document.getElementById('landing-view');
    const ambient = document.getElementById('ambient-bg');
    landing.style.display = 'block';
    landing.style.opacity = '0';
    setTimeout(() => {
        landing.style.transition = 'opacity 0.4s ease';
        landing.style.opacity = '1';
    }, 50);
    if (ambient) ambient.style.display = 'none';
};

// ======= LANDING MENU FILTER =======
const filterMenu = (cat, btn) => {
    document.querySelectorAll('.land-filter').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    document.querySelectorAll('.land-menu-card').forEach(card => {
        const show = cat === 'semua' || card.dataset.cat === cat;
        card.style.display = show ? 'block' : 'none';
    });
};

// ======= LANDING FORM SUBMIT =======
const submitKontak = (e) => {
    e.preventDefault();
    const nama = document.getElementById('kontak-nama').value;
    alert(`✅ Terima kasih, ${nama}!\n\nPesan Anda telah kami terima. Tim kami akan segera menghubungi Anda.`);
    e.target.reset();
};

// ======= SCROLL REVEAL + NAVBAR =======
document.addEventListener('DOMContentLoaded', () => {
    // Navbar scroll effect
    const nav = document.getElementById('main-nav');
    window.addEventListener('scroll', () => {
        if (nav) nav.style.boxShadow = window.scrollY > 50 ? '0 4px 20px rgba(0,0,0,0.1)' : '';
    }, { passive: true });

    // Scroll reveal animation
    const observer = new IntersectionObserver((entries) => {
        entries.forEach((e, i) => {
            if (e.isIntersecting) {
                setTimeout(() => e.target.classList.add('visible'), i * 80);
            }
        });
    }, { threshold: 0.12 });
    document.querySelectorAll('.reveal').forEach(el => observer.observe(el));
});

// Emoji untuk menu
const MENU_EMOJIS = ['🍢', '🍢', '🍚', '🧊', '💧', '🍗', '🫓', '🥤', '🍜'];
const getEmoji = (i) => MENU_EMOJIS[i % MENU_EMOJIS.length];

// ======= DATA STORE =======
let menus = [
    { id: 1, nama: "Sate Maranggi Original", harga: 30000, img: "Sate Meranggi.jpg" },
    { id: 2, nama: "Sate Maranggi Jumbo", harga: 40000, img: "Sate_Maranggi_Sapi.jpeg" },
    { id: 3, nama: "Nasi Putih", harga: 5000, img: "Nasi_Putih.png" },
    { id: 4, nama: "Es Teh Manis", harga: 5000, img: "Es_Teh_Manis.jpg" },
    { id: 5, nama: "Air Mineral", harga: 4000, img: "Air_Mineral.jpeg" },
    { id: 7, nama: "Lontong", harga: 5000, img: "Lontong.jpg" }
];

let bahanBaku = [
    { id: 1, nama: "Daging Sapi",    stok: 50, harga: 120000 },
    { id: 2, nama: "Bumbu Maranggi", stok: 20, harga: 30000  },
    { id: 3, nama: "Kecap",          stok: 15, harga: 25000  },
    { id: 4, nama: "Arang",          stok: 10, harga: 15000  }
];

let users = [
    { id: 1, username: "admin",   password: "123", role: "Admin"   },
    { id: 2, username: "kasir",   password: "123", role: "Kasir"   },
    { id: 3, username: "pemilik", password: "123", role: "Pemilik" }
];

let transaksiList = [
    { id: 1, pembeli: "Budi",  total: 104500, tanggal: "2026-06-26 08:00" },
    { id: 2, pembeli: "Siti",  total: 55000,  tanggal: "2026-06-26 09:30" },
    { id: 3, pembeli: "Andi",  total: 75000,  tanggal: "2026-06-26 11:00" }
];

let nextMenuId = 8;
let cart = [];
let currentTotals = { sub: 0, disk: 0, pjk: 0, tot: 0 };

// ======= UTILITY =======
const fmt = (n) => new Intl.NumberFormat('id-ID', { style: 'currency', currency: 'IDR', minimumFractionDigits: 0 }).format(n);

const showToast = (msg) => {
    const toast = document.getElementById('toast');
    document.getElementById('toast-msg').textContent = msg;
    toast.classList.remove('hidden');
    toast.classList.add('show');
    clearTimeout(window._toastTimer);
    window._toastTimer = setTimeout(() => {
        toast.classList.remove('show');
        setTimeout(() => toast.classList.add('hidden'), 400);
    }, 3000);
};

const switchView = (id) => {
    document.querySelectorAll('.view').forEach(v => {
        v.classList.remove('active');
        v.classList.add('hidden');
    });
    const el = document.getElementById(id);
    el.classList.remove('hidden');
    requestAnimationFrame(() => el.classList.add('active'));
};

// ======= AUTH =======
document.getElementById('login-form').addEventListener('submit', (e) => {
    e.preventDefault();
    const u = document.getElementById('username').value.trim().toLowerCase();
    const p = document.getElementById('password').value;
    const err = document.getElementById('login-error');

    const user = users.find(x => x.username.toLowerCase() === u && x.password === p);

    if (user) {
        err.textContent = '';
        const roleLabel = user.role;
        showToast(`🎉 Selamat datang, ${roleLabel}!`);
        if (user.role === 'Admin') {
            switchView('admin-view');
            renderAdminMenu();
        } else if (user.role === 'Kasir') {
            switchView('kasir-view');
            renderKasirMenu();
            renderCart();
        } else if (user.role === 'Pemilik') {
            switchView('pemilik-view');
            fetchStats();
            renderPemilikTrx();
        }
    } else {
        err.textContent = '❌ Username atau password salah!';
        document.getElementById('password').value = '';
    }
});

const logout = () => {
    document.getElementById('login-form').reset();
    document.getElementById('login-error').textContent = '';
    kosongkanKeranjang();
    switchView('login-view');
};

// ======= ADMIN LOGIC =======
const switchAdminTab = (tabId, btn) => {
    document.querySelectorAll('.tab-content').forEach(t => t.classList.add('hidden'));
    document.getElementById(tabId).classList.remove('hidden');
    document.getElementById(tabId).classList.add('active');

    document.querySelectorAll('#sidebar-admin .nav-item').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');

    const headers = {
        'tab-admin-menu': ['Kelola Menu Makanan', 'Tambah, ubah, dan hapus menu restoran'],
        'tab-admin-bahan': ['Kelola Bahan Baku', 'Pantau stok dan harga bahan'],
        'tab-admin-user': ['Kelola Pengguna', 'Manajemen akun akses sistem']
    };
    if (headers[tabId]) {
        document.getElementById('admin-header-title').textContent = headers[tabId][0];
        document.getElementById('admin-header-sub').textContent = headers[tabId][1];
    }

    const actionBtn = document.getElementById('btn-admin-action');
    if (tabId === 'tab-admin-menu') {
        actionBtn.style.display = 'block';
        actionBtn.textContent = '+ Tambah Menu';
        actionBtn.onclick = tambahMenuAPI;
        renderAdminMenu();
    } else if (tabId === 'tab-admin-bahan') {
        actionBtn.style.display = 'block';
        actionBtn.textContent = '+ Tambah Bahan';
        actionBtn.onclick = tambahBahan;
        renderAdminBahan();
    } else if (tabId === 'tab-admin-user') {
        actionBtn.style.display = 'block';
        actionBtn.textContent = '+ Tambah Pengguna';
        actionBtn.onclick = tambahUser;
        renderAdminUser();
    }
};

const renderAdminMenu = () => {
    const tbody = document.querySelector('#admin-menu-table tbody');
    tbody.innerHTML = '';
    menus.forEach((m, i) => {
        tbody.innerHTML += `
        <tr>
            <td><span style="color:var(--text-muted)">${i + 1}</span></td>
            <td style="font-weight:500">${getEmoji(i)} ${m.nama}</td>
            <td style="color:var(--primary);font-weight:600">${fmt(m.harga)}</td>
            <td><button class="btn-danger" onclick="hapusMenu(${m.id})">Hapus</button></td>
        </tr>`;
    });
};

const tambahMenuAPI = () => {
    const nama = prompt('Nama Menu Baru:');
    if (!nama || !nama.trim()) return;
    const harga = parseInt(prompt('Harga (contoh: 30000):'));
    if (isNaN(harga) || harga <= 0) return alert('Harga tidak valid!');
    menus.push({ id: nextMenuId++, nama: nama.trim(), harga });
    renderAdminMenu();
    showToast(`✅ Menu "${nama}" berhasil ditambahkan!`);
};

const hapusMenu = (id) => {
    if (!confirm('Hapus menu ini dari daftar?')) return;
    menus = menus.filter(m => m.id !== id);
    renderAdminMenu();
    showToast('🗑️ Menu berhasil dihapus!');
};

const renderAdminBahan = () => {
    const tbody = document.querySelector('#admin-bahan-table tbody');
    tbody.innerHTML = '';
    bahanBaku.forEach((b, i) => {
        const stokColor = b.stok < 10 ? 'var(--red)' : b.stok < 20 ? '#eab308' : 'var(--green)';
        tbody.innerHTML += `
        <tr>
            <td><span style="color:var(--text-muted)">${i + 1}</span></td>
            <td style="font-weight:500">🥩 ${b.nama}</td>
            <td><span style="color:${stokColor};font-weight:600">${b.stok} unit</span></td>
            <td style="color:var(--text-muted)">${fmt(b.harga)}</td>
            <td>
                <button class="btn-secondary" style="padding:4px 10px;font-size:0.75rem" onclick="editBahan(${b.id})">Edit</button>
                <button class="btn-danger" style="padding:4px 10px;font-size:0.75rem;margin-left:4px" onclick="hapusBahan(${b.id})">Hapus</button>
            </td>
        </tr>`;
    });
};

let nextBahanId = 5;

const tambahBahan = () => {
    document.getElementById('bahan-id').value = '';
    document.getElementById('bahan-form').reset();
    document.getElementById('bahan-modal-title').textContent = 'Tambah Bahan Baku Baru';
    document.getElementById('bahan-modal').classList.remove('hidden');
};

const editBahan = (id) => {
    const b = bahanBaku.find(x => x.id === id);
    if (!b) return;
    document.getElementById('bahan-id').value = b.id;
    document.getElementById('bahan-nama').value = b.nama;
    document.getElementById('bahan-stok').value = b.stok;
    document.getElementById('bahan-harga').value = b.harga;
    document.getElementById('bahan-modal-title').textContent = 'Edit Bahan Baku';
    document.getElementById('bahan-modal').classList.remove('hidden');
};

const hapusBahan = (id) => {
    if (!confirm('Hapus bahan baku ini?')) return;
    bahanBaku = bahanBaku.filter(x => x.id !== id);
    renderAdminBahan();
    showToast('🗑️ Bahan baku berhasil dihapus!');
};

const simpanBahan = (e) => {
    e.preventDefault();
    const id = document.getElementById('bahan-id').value;
    const nama = document.getElementById('bahan-nama').value.trim();
    const stok = parseInt(document.getElementById('bahan-stok').value);
    const harga = parseInt(document.getElementById('bahan-harga').value);
    
    if (id) {
        // Edit
        const idx = bahanBaku.findIndex(x => x.id == parseInt(id));
        if (idx !== -1) bahanBaku[idx] = { id: parseInt(id), nama, stok, harga };
        showToast('✅ Bahan baku berhasil diperbarui!');
    } else {
        // Tambah
        bahanBaku.push({ id: nextBahanId++, nama, stok, harga });
        showToast('✅ Bahan baku berhasil ditambahkan!');
    }
    tutupBahanModal();
    renderAdminBahan();
};

const tutupBahanModal = () => {
    document.getElementById('bahan-modal').classList.add('hidden');
};

const renderAdminUser = () => {
    const tbody = document.querySelector('#admin-user-table tbody');
    tbody.innerHTML = '';
    const badgeMap = { Admin: 'badge-admin', Kasir: 'badge-kasir', Pemilik: 'badge-pemilik' };
    users.forEach((u, i) => {
        tbody.innerHTML += `
        <tr>
            <td><span style="color:var(--text-muted)">${i + 1}</span></td>
            <td style="font-weight:500">👤 ${u.username}</td>
            <td><span class="badge ${badgeMap[u.role] || ''}">${u.role}</span></td>
            <td>
                <button class="btn-secondary" style="padding:4px 10px;font-size:0.75rem" onclick="editUser(${u.id})">Edit</button>
                <button class="btn-danger" style="padding:4px 10px;font-size:0.75rem;margin-left:4px" onclick="hapusUser(${u.id})">Hapus</button>
            </td>
        </tr>`;
    });
};

let nextUserId = 4;

const tambahUser = () => {
    document.getElementById('user-id').value = '';
    document.getElementById('user-form').reset();
    document.getElementById('user-modal-title').textContent = 'Tambah Pengguna Baru';
    document.getElementById('user-modal').classList.remove('hidden');
};

const editUser = (id) => {
    const u = users.find(x => x.id === id);
    if (!u) return;
    document.getElementById('user-id').value = u.id;
    document.getElementById('user-username').value = u.username;
    document.getElementById('user-password').value = u.password;
    document.getElementById('user-role').value = u.role;
    document.getElementById('user-modal-title').textContent = 'Edit Pengguna';
    document.getElementById('user-modal').classList.remove('hidden');
};

const hapusUser = (id) => {
    if (!confirm('Hapus pengguna ini?')) return;
    users = users.filter(x => x.id !== id);
    renderAdminUser();
    showToast('🗑️ Pengguna berhasil dihapus!');
};

const simpanUser = (e) => {
    e.preventDefault();
    const id = document.getElementById('user-id').value;
    const username = document.getElementById('user-username').value.trim();
    const password = document.getElementById('user-password').value;
    const role = document.getElementById('user-role').value;
    
    if (id) {
        // Edit
        const idx = users.findIndex(x => x.id == parseInt(id));
        if (idx !== -1) users[idx] = { id: parseInt(id), username, password, role };
        showToast('✅ Pengguna berhasil diperbarui!');
    } else {
        // Tambah
        if (users.find(x => x.username.toLowerCase() === username.toLowerCase())) {
            return alert('Username sudah digunakan!');
        }
        users.push({ id: nextUserId++, username, password, role });
        showToast('✅ Pengguna berhasil ditambahkan!');
    }
    tutupUserModal();
    renderAdminUser();
};

const tutupUserModal = () => {
    document.getElementById('user-modal').classList.add('hidden');
};

// ======= KASIR LOGIC =======
const switchKasirTab = (tabId, btn) => {
    document.querySelectorAll('.pos-layout, #tab-kasir-riwayat').forEach(t => {
        t.classList.add('hidden');
        t.classList.remove('active');
    });
    const target = document.getElementById(tabId);
    target.classList.remove('hidden');
    target.classList.add('active');

    document.querySelectorAll('#sidebar-kasir .nav-item').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');

    if (tabId === 'tab-kasir-riwayat') renderRiwayat();
};

const renderKasirMenu = () => {
    const grid = document.getElementById('pos-menu-grid');
    grid.innerHTML = '';
    document.getElementById('menu-count').textContent = `${menus.length} item`;

    menus.forEach((m, i) => {
        const card = document.createElement('div');
        card.className = 'menu-card';
        card.innerHTML = `
            <div class="menu-emoji" style="margin-bottom: 5px;"><img src="${m.img || 'hero.png'}" style="width: 50px; height: 50px; object-fit: contain; border-radius: 8px;"></div>
            <h4>${m.nama}</h4>
            <p class="menu-price">${fmt(m.harga)}</p>
        `;
        card.addEventListener('click', () => addToCart(m));
        grid.appendChild(card);
    });
};

const addToCart = (menu) => {
    const existing = cart.find(i => i.id === menu.id);
    if (existing) existing.qty++;
    else cart.push({ ...menu, qty: 1 });
    renderCart();
    showToast(`🍢 ${menu.nama} ditambahkan!`);
};

const updateQty = (id, delta) => {
    const item = cart.find(i => i.id === id);
    if (!item) return;
    item.qty += delta;
    if (item.qty <= 0) cart = cart.filter(i => i.id !== id);
    renderCart();
};

const renderCart = () => {
    const cartList = document.getElementById('cart-items');
    const emptyState = document.getElementById('cart-empty');

    cartList.innerHTML = '';

    if (cart.length === 0) {
        emptyState.style.display = 'flex';
        cartList.style.display = 'none';
    } else {
        emptyState.style.display = 'none';
        cartList.style.display = 'block';
        cart.forEach(item => {
            cartList.innerHTML += `
            <div class="cart-item">
                <div class="cart-item-info">
                    <h5>${item.nama}</h5>
                    <p>${fmt(item.harga)} × ${item.qty} = ${fmt(item.harga * item.qty)}</p>
                </div>
                <div class="cart-qty">
                    <button class="qty-btn" onclick="updateQty(${item.id}, -1)">−</button>
                    <span class="qty-num">${item.qty}</span>
                    <button class="qty-btn" onclick="updateQty(${item.id}, 1)">+</button>
                </div>
            </div>`;
        });
    }

    const sub = cart.reduce((s, i) => s + i.harga * i.qty, 0);
    const disk = sub >= 100000 ? sub * 0.05 : 0;
    const pajak = (sub - disk) * 0.10;
    const tot = (sub - disk) + pajak;

    currentTotals = { sub, disk, pjk: pajak, tot };

    document.getElementById('pos-subtotal').textContent = fmt(sub);
    document.getElementById('pos-diskon').textContent = disk > 0 ? `− ${fmt(disk)}` : '−';
    document.getElementById('pos-pajak').textContent = fmt(pajak);
    document.getElementById('pos-total').textContent = fmt(Math.round(tot));
};

const kosongkanKeranjang = () => {
    cart = [];
    const el = document.getElementById('nama-pembeli');
    if (el) el.value = '';
    renderCart();
};

const prosesPembayaranAPI = () => {
    if (cart.length === 0) return showToast('⚠️ Keranjang masih kosong!');
    const pembeli = document.getElementById('nama-pembeli').value.trim() || 'Pelanggan';

    const tanggal = new Date().toLocaleString('id-ID');
    const trxId = transaksiList.length + 1;
    
    transaksiList.unshift({
        id: trxId,
        pembeli,
        total: Math.round(currentTotals.tot),
        tanggal: tanggal
    });

    // Populate Struk Print Area
    document.getElementById('struk-id').textContent = trxId;
    document.getElementById('struk-tanggal').textContent = tanggal;
    document.getElementById('struk-pelanggan').textContent = pembeli;
    
    const tbodyStruk = document.getElementById('struk-items');
    tbodyStruk.innerHTML = '';
    cart.forEach(c => {
        tbodyStruk.innerHTML += `<tr>
            <td>${c.nama}</td>
            <td class="text-right">${c.qty}</td>
            <td class="text-right">${fmt(c.harga * c.qty)}</td>
        </tr>`;
    });
    document.getElementById('struk-total').textContent = fmt(Math.round(currentTotals.tot));

    showToast(`✅ Pembayaran ${pembeli} sebesar ${fmt(Math.round(currentTotals.tot))} berhasil!`);
    
    // Trigger Print Dialog
    window.print();
    
    kosongkanKeranjang();
};

const fetchTransaksi = () => renderRiwayat();
const renderRiwayat = () => {
    const tbody = document.querySelector('#riwayat-table tbody');
    tbody.innerHTML = '';
    transaksiList.forEach(t => {
        tbody.innerHTML += `<tr>
            <td><span style="color:var(--text-muted)">${t.id}</span></td>
            <td style="color:var(--text-muted)">${t.tanggal}</td>
            <td style="font-weight:500">👤 ${t.pembeli}</td>
            <td style="color:var(--primary);font-weight:700">${fmt(t.total)}</td>
        </tr>`;
    });
};

// ======= PEMILIK LOGIC =======
let laporanChartInstance = null;

const fetchStats = () => {
    const filterVal = document.getElementById('filter-waktu') ? document.getElementById('filter-waktu').value : 'semua';
    const todayDateStr = new Date().toLocaleDateString('id-ID'); // e.g. "26/06/2026"
    
    const filteredTrx = transaksiList.filter(t => {
        if (filterVal === 'semua') return true;
        
        // t.tanggal formatnya biasanya "26/06/2026, 13:00:00"
        const trxDatePart = t.tanggal.split(',')[0].split(' ')[0];
        
        if (filterVal === 'harian') {
            return trxDatePart === todayDateStr;
        } else if (filterVal === 'bulanan') {
            const parts = trxDatePart.split('/');
            const todayParts = todayDateStr.split('/');
            if (parts.length >= 3 && todayParts.length >= 3) {
                return parts[1] === todayParts[1] && parts[2] === todayParts[2]; // Bulan dan Tahun sama
            }
            return false;
        }
        return true;
    });

    const masuk  = filteredTrx.reduce((s, t) => s + t.total, 0);
    // Asumsi pengeluaran = total nilai aset bahan baku (stok * harga beli)
    const keluar = bahanBaku.reduce((s, b) => s + (b.harga * b.stok), 0);
    const untung = masuk - keluar;

    document.getElementById('stat-masuk').textContent  = fmt(masuk);
    document.getElementById('stat-keluar').textContent = fmt(keluar);
    document.getElementById('stat-untung').textContent = fmt(untung);
    
    // Render Grafik Laporan - Combo Chart (Bar + Line)
    const ctx = document.getElementById('laporanChart');
    if (!ctx || typeof Chart === 'undefined') return;

    const labels = filteredTrx.map(t => t.pembeli || `Trx #${t.id}`).reverse();
    const data = filteredTrx.map(t => t.total).reverse();

    if (laporanChartInstance) {
        laporanChartInstance.destroy();
    }

    const barColors = [
        'rgba(255, 165, 0, 0.9)',
        'rgba(0, 176, 230, 0.9)',
        'rgba(0, 170, 130, 0.9)',
        'rgba(255, 105, 180, 0.9)',
        'rgba(220, 50, 50, 0.9)',
        'rgba(153, 102, 255, 0.9)'
    ];
    const barBorderColors = barColors.map(c => c.replace('0.9', '1'));

    // Gunakan warna berulang untuk tiap batang
    const bgColors = data.map((_, i) => barColors[i % barColors.length]);
    const borderColors = data.map((_, i) => barBorderColors[i % barBorderColors.length]);

    laporanChartInstance = new Chart(ctx, {
        data: {
            labels: labels,
            datasets: [
                {
                    type: 'bar',
                    label: 'Pendapatan',
                    data: data,
                    backgroundColor: bgColors,
                    borderColor: borderColors,
                    borderWidth: 2,
                    borderRadius: 6,
                    order: 2,
                    yAxisID: 'y'
                },
                {
                    type: 'line',
                    label: 'Tren',
                    data: data,
                    borderColor: '#333333',
                    borderWidth: 2.5,
                    tension: 0.3,
                    fill: false,
                    pointBackgroundColor: data.map((_, i) => barColors[i % barColors.length]),
                    pointBorderColor: '#fff',
                    pointBorderWidth: 2,
                    pointRadius: 6,
                    order: 1,
                    yAxisID: 'y'
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: false
                },
                tooltip: {
                    backgroundColor: 'rgba(0,0,0,0.85)',
                    titleFont: { family: "'Inter', sans-serif", size: 13 },
                    bodyFont: { family: "'Inter', sans-serif", size: 12 },
                    padding: 10,
                    cornerRadius: 8,
                    displayColors: true,
                    callbacks: {
                        label: function(context) {
                            if (context.dataset.type === 'line') return null;
                            return ' Rp ' + context.parsed.y.toLocaleString('id-ID');
                        }
                    }
                }
            },
            scales: {
                x: {
                    grid: { display: false },
                    ticks: { font: { family: "'Inter', sans-serif", size: 12 }, color: '#555' }
                },
                y: {
                    beginAtZero: true,
                    grid: { color: 'rgba(0,0,0,0.06)', borderDash: [4, 4] },
                    ticks: {
                        font: { family: "'Inter', sans-serif", color: '#888' },
                        callback: function(value) { return 'Rp ' + value.toLocaleString('id-ID'); }
                    }
                }
            }
        }
    });

    renderPemilikTrx(filteredTrx);
    renderPemilikBahan();
};

const renderPemilikTrx = (trxList = transaksiList) => {
    const tbody = document.querySelector('#pemilik-trx-table tbody');
    if (!tbody) return;
    tbody.innerHTML = '';
    // Tampilkan maksimal 20 transaksi terbaru dari list yang difilter
    trxList.slice(0, 20).forEach((t, i) => {
        tbody.innerHTML += `<tr>
            <td><span style="color:var(--text-muted)">${t.id}</span></td>
            <td style="color:var(--text-muted)">${t.tanggal}</td>
            <td style="font-weight:500">👤 ${t.pembeli}</td>
            <td style="color:var(--primary);font-weight:700">${fmt(t.total)}</td>
        </tr>`;
    });
};

const renderPemilikBahan = () => {
    const tbody = document.querySelector('#pemilik-bahan-table tbody');
    if (!tbody) return;
    tbody.innerHTML = '';
    bahanBaku.forEach((b, i) => {
        const stokColor = b.stok < 10 ? 'var(--red)' : b.stok < 20 ? '#eab308' : 'var(--green)';
        const totalNilai = b.stok * b.harga;
        tbody.innerHTML += `<tr>
            <td><span style="color:var(--text-muted)">${i + 1}</span></td>
            <td style="font-weight:500">🥩 ${b.nama}</td>
            <td><span style="color:${stokColor};font-weight:600">${b.stok} unit</span></td>
            <td style="color:var(--text-muted)">${fmt(totalNilai)}</td>
        </tr>`;
    });
};

// EXPOSE TO GLOBAL WINDOW (UNTUK INLINE HTML EVENTS)
window.simpanUser = simpanUser;
window.tutupUserModal = tutupUserModal;
window.editUser = editUser;
window.hapusUser = hapusUser;
window.simpanBahan = simpanBahan;
window.tutupBahanModal = tutupBahanModal;
window.editBahan = editBahan;
window.hapusBahan = hapusBahan;


window.renderRiwayat = renderRiwayat;
window.fetchStats = fetchStats;
window.renderPemilikTrx = renderPemilikTrx;


window.goToLogin = goToLogin;
window.filterMenu = filterMenu;
window.goToLanding = goToLanding;
window.switchAdminTab = switchAdminTab;
window.logout = logout;
window.tambahMenuAPI = tambahMenuAPI;
window.switchKasirTab = switchKasirTab;
window.kosongkanKeranjang = kosongkanKeranjang;
window.prosesPembayaranAPI = prosesPembayaranAPI;
window.tambahKeranjang = tambahKeranjang;
window.hapusMenu = hapusMenu;
window.tambahBahan = tambahBahan;
window.tambahUser = tambahUser;

