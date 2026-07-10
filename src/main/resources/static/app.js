const API_BASE = '/api';

// --- Tab Management ---
function switchTab(tabId) {
    // Hide all contents
    document.querySelectorAll('.tab-content').forEach(el => el.classList.add('hidden'));
    
    // Reset all tabs UI
    document.querySelectorAll('[id^="tab-"]').forEach(el => {
        el.classList.remove('text-blue-400', 'border-b-2', 'border-blue-400', 'font-semibold');
        el.classList.add('text-gray-400', 'hover:text-white');
    });

    // Show selected content
    document.getElementById(`content-${tabId}`).classList.remove('hidden');
    
    // Highlight selected tab
    const activeTab = document.getElementById(`tab-${tabId}`);
    activeTab.classList.remove('text-gray-400', 'hover:text-white');
    activeTab.classList.add('text-blue-400', 'border-b-2', 'border-blue-400', 'font-semibold');

    // Load data based on tab
    if (tabId === 'products') loadProducts();
    if (tabId === 'users') loadUsers();
    if (tabId === 'orders') loadOrders();
    if (tabId === 'analytics') loadAllAnalytics();
}

// --- Utilitários de UI ---
function showToast(message, type = 'info') {
    const container = document.getElementById('toastContainer');
    const toast = document.createElement('div');
    
    const colors = {
        success: 'bg-green-500/20 border-green-500/50 text-green-300',
        error: 'bg-red-500/20 border-red-500/50 text-red-300',
        info: 'bg-blue-500/20 border-blue-500/50 text-blue-300'
    };
    
    toast.className = `glass-panel px-4 py-3 rounded-lg border flex items-center gap-3 toast-enter pointer-events-auto ${colors[type]}`;
    
    const icons = {
        success: '<i class="fa-solid fa-check-circle"></i>',
        error: '<i class="fa-solid fa-circle-exclamation"></i>',
        info: '<i class="fa-solid fa-info-circle"></i>'
    };

    toast.innerHTML = `${icons[type]} <span>${message}</span>`;
    container.appendChild(toast);

    setTimeout(() => {
        toast.classList.replace('toast-enter', 'toast-exit');
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}

function updatePerformance(timeMs) {
    const display = document.getElementById('latencyDisplay');
    const start = parseInt(display.innerText) || 0;
    const end = Math.round(timeMs);
    const duration = 500;
    const startTime = performance.now();
    
    function animate(currentTime) {
        const elapsed = currentTime - startTime;
        const progress = Math.min(elapsed / duration, 1);
        display.innerText = Math.round(start + (end - start) * progress);
        if (progress < 1) requestAnimationFrame(animate);
    }
    requestAnimationFrame(animate);

    const container = document.getElementById('dbStatusContainer');
    const icon = document.getElementById('dbStatusIcon');
    const title = document.getElementById('dbStatusTitle');
    const desc = document.getElementById('dbStatusDesc');
    
    if (timeMs < 20) { 
        container.className = 'rounded-xl p-4 text-center border transition-all duration-300 bg-green-900/20 border-green-500/50';
        icon.innerHTML = '<i class="fa-solid fa-bolt text-green-400"></i>';
        title.className = 'font-semibold text-green-400';
        title.innerText = 'Leitura Rápida';
        desc.innerText = 'Resposta rápida do Neo4j';
    } else {
        container.className = 'rounded-xl p-4 text-center border transition-all duration-300 bg-blue-900/20 border-blue-500/50';
        icon.innerHTML = '<i class="fa-solid fa-database text-blue-400"></i>';
        title.className = 'font-semibold text-blue-400';
        title.innerText = 'Database Fetch';
        desc.innerText = 'Processado pelo Neo4j';
    }
}

// --- Funções da API CORE ---
async function apiFetch(endpoint, options = {}) {
    const startTime = performance.now();
    try {
        const response = await fetch(API_BASE + endpoint, options);
        const endTime = performance.now();
        updatePerformance(endTime - startTime);

        if (!response.ok) {
            if (response.status !== 204) throw new Error(`Erro: ${response.status}`);
        }
        
        const contentType = response.headers.get("content-type");
        if (contentType && contentType.indexOf("application/json") !== -1) {
            return await response.json();
        }
        return null;
    } catch (error) {
        showToast(error.message, 'error');
        throw error;
    }
}

function formatMoney(value) {
    return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(value);
}
function formatDate(isoString) {
    if (!isoString) return '-';
    const date = new Date(isoString);
    return date.toLocaleDateString('pt-BR') + ' ' + date.toLocaleTimeString('pt-BR', {hour: '2-digit', minute:'2-digit'});
}
function truncateId(id) {
    if (id === undefined || id === null) return '...';
    return id.toString().length > 8 ? id.toString().substring(0,8) + '...' : id;
}

// ==========================================
// PRODUCTS
// ==========================================

async function loadProducts() {
    try {
        const products = await apiFetch('/products');
        renderProducts(products);
    } catch (e) { console.error(e); }
}

async function loadLowStockProducts() {
    try {
        const products = await apiFetch('/products/low-stock?threshold=10');
        renderProducts(products);
    } catch (e) { console.error(e); }
}

async function searchProducts() {
    const input = document.getElementById('searchProductInput').value;
    if (!input) return loadProducts();
    try {
        const products = await apiFetch(`/products/search?name=${encodeURIComponent(input)}`);
        renderProducts(products);
    } catch (e) { console.error(e); }
}

async function deleteProduct(id) {
    if(!confirm('Tem certeza que deseja excluir o produto?')) return;
    try {
        await apiFetch(`/products/${id}`, { method: 'DELETE' });
        showToast('Produto excluído com sucesso.', 'success');
        loadProducts();
    } catch (e) { console.error(e); }
}

function renderProducts(products) {
    const tbody = document.getElementById('productsTableBody');
    tbody.innerHTML = '';
    if (!products || products.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center py-8 text-gray-500">Nenhum produto encontrado</td></tr>';
        return;
    }
    products.forEach(p => {
        const tr = document.createElement('tr');
        tr.className = 'border-b border-white/5 hover:bg-white/5 transition-colors group';
        tr.innerHTML = `
            <td class="py-4 px-4 text-gray-400">#${truncateId(p.id)}</td>
            <td class="py-4 px-4 font-medium">${p.name}</td>
            <td class="py-4 px-4 text-blue-300">${formatMoney(p.price)}</td>
            <td class="py-4 px-4">
                <span class="px-2 py-1 rounded-full text-xs ${p.stock > 0 ? 'bg-green-500/20 text-green-300' : 'bg-red-500/20 text-red-300'}">
                    ${p.stock} unid.
                </span>
            </td>
            <td class="py-4 px-4 text-right">
                <div class="opacity-0 group-hover:opacity-100 transition-opacity flex justify-end gap-2">
                    <button onclick="openProductModal('${p.id}', '${p.name.replace(/'/g, "\\'")}', ${p.price}, ${p.stock})" class="p-2 text-gray-400 hover:text-yellow-400 transition-colors" title="Editar">
                        <i class="fa-solid fa-pen"></i>
                    </button>
                    <button onclick="deleteProduct('${p.id}')" class="p-2 text-gray-400 hover:text-red-400 transition-colors" title="Excluir">
                        <i class="fa-solid fa-trash"></i>
                    </button>
                </div>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

async function saveProduct(e) {
    e.preventDefault();
    const id = document.getElementById('productFormId').value;
    const isEdit = !!id;
    const payload = {
        name: document.getElementById('productFormName').value,
        price: parseFloat(document.getElementById('productFormPrice').value),
        stock: parseInt(document.getElementById('productFormStock').value)
    };
    try {
        const endpoint = isEdit ? `/products/${id}` : '/products';
        await apiFetch(endpoint, {
            method: isEdit ? 'PUT' : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        showToast(`Produto ${isEdit ? 'atualizado' : 'criado'} com sucesso!`, 'success');
        closeModal('productModal');
        loadProducts();
    } catch (err) { console.error(err); }
}


// ==========================================
// USERS
// ==========================================

async function loadUsers() {
    try {
        const users = await apiFetch('/users');
        renderUsers(users);
    } catch (e) { console.error(e); }
}

async function searchUserByEmail() {
    const input = document.getElementById('searchUserInput').value;
    if (!input) return loadUsers();
    try {
        const user = await apiFetch(`/users/email/${encodeURIComponent(input)}`);
        renderUsers(user ? [user] : []);
    } catch (e) { console.error(e); }
}

async function deleteUser(id) {
    if(!confirm('Tem certeza que deseja excluir este usuário?')) return;
    try {
        await apiFetch(`/users/${id}`, { method: 'DELETE' });
        showToast('Usuário excluído com sucesso.', 'success');
        loadUsers();
    } catch (e) { console.error(e); }
}

function renderUsers(users) {
    const tbody = document.getElementById('usersTableBody');
    tbody.innerHTML = '';
    if (!users || users.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center py-8 text-gray-500">Nenhum usuário encontrado</td></tr>';
        return;
    }
    users.forEach(u => {
        const tr = document.createElement('tr');
        tr.className = 'border-b border-white/5 hover:bg-white/5 transition-colors group';
        tr.innerHTML = `
            <td class="py-4 px-4 text-gray-400">#${truncateId(u.id)}</td>
            <td class="py-4 px-4 font-medium">${u.name}</td>
            <td class="py-4 px-4 text-gray-300">${u.email}</td>
            <td class="py-4 px-4 text-gray-400 text-sm">${formatDate(u.createdAt)}</td>
            <td class="py-4 px-4 text-right">
                <div class="opacity-0 group-hover:opacity-100 transition-opacity flex justify-end gap-2">
                    <button onclick="openUserModal('${u.id}', '${u.name.replace(/'/g, "\\'")}', '${u.email}')" class="p-2 text-gray-400 hover:text-yellow-400 transition-colors" title="Editar">
                        <i class="fa-solid fa-pen"></i>
                    </button>
                    <button onclick="deleteUser('${u.id}')" class="p-2 text-gray-400 hover:text-red-400 transition-colors" title="Excluir">
                        <i class="fa-solid fa-trash"></i>
                    </button>
                </div>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

async function saveUser(e) {
    e.preventDefault();
    const id = document.getElementById('userFormId').value;
    const isEdit = !!id;
    const payload = {
        name: document.getElementById('userFormName').value,
        email: document.getElementById('userFormEmail').value
    };
    try {
        const endpoint = isEdit ? `/users/${id}` : '/users';
        await apiFetch(endpoint, {
            method: isEdit ? 'PUT' : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        showToast(`Usuário ${isEdit ? 'atualizado' : 'criado'} com sucesso!`, 'success');
        closeModal('userModal');
        loadUsers();
    } catch (err) { console.error(err); }
}


// ==========================================
// ORDERS
// ==========================================

async function loadOrders() {
    try {
        const orders = await apiFetch('/orders');
        renderOrders(orders);
    } catch (e) { console.error(e); }
}

async function filterOrdersByStatus() {
    const status = document.getElementById('orderStatusFilter').value;
    if (!status) return loadOrders();
    try {
        const orders = await apiFetch(`/orders/status/${status}`);
        renderOrders(orders);
    } catch (e) { console.error(e); }
}

async function searchOrdersByUser() {
    const userId = document.getElementById('searchOrderUserInput').value;
    if (!userId) return loadOrders();
    try {
        const orders = await apiFetch(`/orders/user/${userId}`);
        renderOrders(orders);
    } catch (e) { console.error(e); }
}

async function payOrder(id) {
    try {
        await apiFetch(`/orders/${id}/pay`, { method: 'POST' });
        showToast('Pedido pago com sucesso!', 'success');
        loadOrders();
    } catch (e) { console.error(e); }
}

async function cancelOrder(id) {
    if(!confirm('Deseja realmente cancelar este pedido?')) return;
    try {
        await apiFetch(`/orders/${id}/cancel`, { method: 'POST' });
        showToast('Pedido cancelado.', 'info');
        loadOrders();
    } catch (e) { console.error(e); }
}

function getStatusBadge(status) {
    const map = {
        'CREATED': 'bg-blue-500/20 text-blue-300',
        'PAID': 'bg-green-500/20 text-green-300',
        'DELIVERED': 'bg-purple-500/20 text-purple-300',
        'CANCELLED': 'bg-red-500/20 text-red-300'
    };
    return `<span class="px-2 py-1 rounded-full text-xs font-semibold ${map[status] || 'bg-gray-500/20 text-gray-300'}">${status}</span>`;
}

function renderOrders(orders) {
    const tbody = document.getElementById('ordersTableBody');
    tbody.innerHTML = '';
    if (!orders || orders.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center py-8 text-gray-500">Nenhum pedido encontrado</td></tr>';
        return;
    }
    orders.forEach(o => {
        const numItems = o.items ? o.items.reduce((acc, item) => acc + item.quantity, 0) : 0;
        const tr = document.createElement('tr');
        tr.className = 'border-b border-white/5 hover:bg-white/5 transition-colors group';
        tr.innerHTML = `
            <td class="py-4 px-4 text-gray-400">#${truncateId(o.id)}</td>
            <td class="py-4 px-4">${getStatusBadge(o.status)}</td>
            <td class="py-4 px-4 text-gray-400 text-sm">${formatDate(o.createdAt)}</td>
            <td class="py-4 px-4 text-gray-300">${numItems} itens</td>
            <td class="py-4 px-4 text-green-300 font-medium">${formatMoney(o.total)}</td>
            <td class="py-4 px-4 text-right">
                <div class="opacity-0 group-hover:opacity-100 transition-opacity flex justify-end gap-2">
                    ${o.status === 'CREATED' ? `<button onclick="payOrder('${o.id}')" class="p-2 text-gray-400 hover:text-green-400 transition-colors" title="Pagar"><i class="fa-solid fa-check"></i></button>` : ''}
                    ${o.status === 'CREATED' ? `<button onclick="cancelOrder('${o.id}')" class="p-2 text-gray-400 hover:text-red-400 transition-colors" title="Cancelar"><i class="fa-solid fa-ban"></i></button>` : ''}
                </div>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

// Order Modal Logic
let orderProductsCache = [];
async function fetchOrderModalData() {
    try {
        const users = await apiFetch('/users');
        const userSelect = document.getElementById('orderFormUser');
        userSelect.innerHTML = '<option value="">Selecione um Usuário...</option>';
        if(users) users.forEach(u => {
            userSelect.innerHTML += `<option value="${u.id}">${u.name} (${u.email})</option>`;
        });

        orderProductsCache = await apiFetch('/products') || [];
    } catch(e) { console.error(e); }
}

function addOrderItemRow() {
    const container = document.getElementById('orderItemsContainer');
    const rowId = 'item-row-' + Date.now();
    
    let productOptions = '<option value="">Selecione um Produto...</option>';
    orderProductsCache.forEach(p => {
        if(p.stock > 0) productOptions += `<option value="${p.id}">${p.name} - ${formatMoney(p.price)} (Estoque: ${p.stock})</option>`;
    });

    const div = document.createElement('div');
    div.id = rowId;
    div.className = 'flex gap-2 items-center';
    div.innerHTML = `
        <select required class="order-item-product glass-input w-full px-3 py-2 rounded-lg outline-none bg-gray-800 border-gray-600 focus:border-blue-400/50">
            ${productOptions}
        </select>
        <input type="number" required min="1" value="1" placeholder="Qtd" class="order-item-quantity glass-input w-24 px-3 py-2 rounded-lg outline-none focus:border-blue-400/50">
        <button type="button" onclick="document.getElementById('${rowId}').remove()" class="p-2 text-red-400 hover:text-red-300"><i class="fa-solid fa-trash"></i></button>
    `;
    container.appendChild(div);
}

async function saveOrder(e) {
    e.preventDefault();
    const userId = document.getElementById('orderFormUser').value;
    
    const itemRows = document.querySelectorAll('#orderItemsContainer > div');
    if (itemRows.length === 0) {
        showToast('Adicione pelo menos um item.', 'error');
        return;
    }

    const items = [];
    itemRows.forEach(row => {
        const pId = row.querySelector('.order-item-product').value;
        const qty = parseInt(row.querySelector('.order-item-quantity').value);
        if (pId && qty > 0) {
            items.push({ productId: parseInt(pId), quantity: qty });
        }
    });

    try {
        await apiFetch('/orders', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ userId: parseInt(userId), items: items })
        });
        showToast('Pedido criado com sucesso!', 'success');
        closeModal('orderModal');
        loadOrders();
    } catch (err) { console.error(err); }
}


// ==========================================
// ANALYTICS
// ==========================================

async function loadAllAnalytics() {
    try {
        // Top Selling
        const topSelling = await apiFetch('/products/top-selling?limit=10').catch(e => null);
        const tbSelling = document.getElementById('analyticsTopSelling');
        tbSelling.innerHTML = '';
        if(topSelling && Array.isArray(topSelling)) topSelling.forEach(p => {
            tbSelling.innerHTML += `<tr class="border-b border-white/5"><td class="py-2">${p.name}</td><td class="py-2 text-right text-blue-300">Em Alta</td></tr>`;
        });

        // Top Revenue
        const topRevenue = await apiFetch('/products/top-revenue?limit=10').catch(e => null);
        const tbRevenue = document.getElementById('analyticsTopRevenue');
        tbRevenue.innerHTML = '';
        if(topRevenue && Array.isArray(topRevenue)) topRevenue.forEach(p => {
            tbRevenue.innerHTML += `<tr class="border-b border-white/5"><td class="py-2">${p.name}</td><td class="py-2 text-right text-green-300">${formatMoney(p.price)}</td></tr>`;
        });

        // Sales by Status
        const salesStatus = await apiFetch('/orders/analytics/sales-by-status').catch(e => null);
        const stContainer = document.getElementById('analyticsSalesByStatus');
        stContainer.innerHTML = '';
        if(salesStatus && Array.isArray(salesStatus)) {
            salesStatus.forEach(stat => {
                const status = stat.status || stat.orderStatus || 'UNKNOWN';
                const count = stat.count || stat.total || stat.orderCount || 0;
                stContainer.innerHTML += `
                    <div class="flex justify-between items-center bg-white/5 p-3 rounded-lg">
                        ${getStatusBadge(status)}
                        <span class="font-bold">${count}</span>
                    </div>
                `;
            });
        }

        // Avg Value (Returns List of Maps per user)
        const avgList = await apiFetch('/orders/analytics/average-value').catch(e => null);
        let globalAvg = 0;
        if(avgList && Array.isArray(avgList) && avgList.length > 0) {
            let sum = 0;
            let validCount = 0;
            avgList.forEach(a => {
                const val = a.avgOrderValue || a.averageValue || a.averageTotal || a.avgValue || a.average || 0;
                if(val > 0) { sum += val; validCount++; }
            });
            if(validCount > 0) globalAvg = sum / validCount;
        }
        document.getElementById('analyticsAvgValue').innerText = formatMoney(globalAvg);

        // VIP Customers
        const vips = await apiFetch('/orders/analytics/vip-customers?minOrders=2').catch(e => null);
        document.getElementById('analyticsVipCustomers').innerText = vips && Array.isArray(vips) ? vips.length : 0;

        // Abandoned Carts
        const carts = await apiFetch('/orders/abandoned-carts?hours=24').catch(e => null);
        document.getElementById('analyticsAbandonedCarts').innerText = carts && Array.isArray(carts) ? carts.length : 0;

    } catch (e) { 
        console.error(e); 
        showToast('Erro ao processar Analytics.', 'error');
    }
}


// ==========================================
// MODALS
// ==========================================

function openProductModal(id = '', name = '', price = '', stock = '') {
    document.getElementById('productModalTitle').innerText = id ? 'Editar Produto' : 'Novo Produto';
    document.getElementById('productForm').reset();
    document.getElementById('productFormId').value = id;
    if(id) {
        document.getElementById('productFormName').value = name;
        document.getElementById('productFormPrice').value = price;
        document.getElementById('productFormStock').value = stock;
    }
    showModal('productModal');
}

function openUserModal(id = '', name = '', email = '') {
    document.getElementById('userModalTitle').innerText = id ? 'Editar Usuário' : 'Novo Usuário';
    document.getElementById('userForm').reset();
    document.getElementById('userFormId').value = id;
    if(id) {
        document.getElementById('userFormName').value = name;
        document.getElementById('userFormEmail').value = email;
    }
    showModal('userModal');
}

async function openOrderModal() {
    document.getElementById('orderForm').reset();
    document.getElementById('orderItemsContainer').innerHTML = '';
    await fetchOrderModalData();
    addOrderItemRow(); // Add first empty row
    showModal('orderModal');
}

function showModal(modalId) {
    const modal = document.getElementById(modalId);
    const content = modal.firstElementChild;
    modal.classList.remove('hidden');
    void modal.offsetWidth; // reflow
    modal.classList.remove('opacity-0');
    content.classList.remove('scale-95');
}

function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    const content = modal.firstElementChild;
    modal.classList.add('opacity-0');
    content.classList.add('scale-95');
    setTimeout(() => {
        modal.classList.add('hidden');
    }, 300);
}

// Init
window.onload = () => {
    switchTab('products');
};
