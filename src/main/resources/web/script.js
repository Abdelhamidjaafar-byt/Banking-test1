const API_BASE = 'http://localhost:8080';
let currentTransactionType = null;

document.addEventListener('DOMContentLoaded', () => {
    refreshStatement();
});

function showModal(type) {
    currentTransactionType = type;
    const modal = document.getElementById('transactionModal');
    const title = document.getElementById('modalTitle');
    const input = document.getElementById('amount');
    
    title.textContent = type.charAt(0).toUpperCase() + type.slice(1);
    input.value = '';
    modal.classList.remove('hidden');
    input.focus();
}

function closeModal() {
    const modal = document.getElementById('transactionModal');
    modal.classList.add('hidden');
    currentTransactionType = null;
}

async function submitTransaction() {
    const amountInput = document.getElementById('amount');
    const amount = amountInput.value;
    
    if (!amount || amount <= 0) {
        alert('Please enter a valid amount');
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/${currentTransactionType}?amount=${amount}`, {
            method: 'POST'
        });

        if (response.ok) {
            closeModal();
            refreshStatement();
        } else {
            const text = await response.text();
            alert('Error: ' + text);
        }
    } catch (error) {
        alert('Connection error: ' + error);
    }
}

async function refreshStatement() {
    const container = document.getElementById('statementContainer');
    // Don't clear immediately to avoid flickering
    
    try {
        const response = await fetch(`${API_BASE}/statement`);
        const text = await response.text();
        
        // Parse the text table into HTML
        // Format of text: header line, then data lines
        // DateAmountBalance
        // 24/12/2015||500||500
        
        const lines = text.trim().split('\n');
        
        // Extract balance from the first line of data (most recent) if available
        let currentBalance = 0;
        
        if (lines.length > 1) { // Has data
            const mostRecentParts = lines[1].split('||'); // 0: Date, 1: Amount, 2: Balance
             if (mostRecentParts.length >= 3) {
                 currentBalance = mostRecentParts[2].trim();
             }
        }
        
        updateBalanceDisplay(currentBalance);
        
        let html = `<table>
            <thead>
                <tr>
                    <th>Date</th>
                    <th>Amount</th>
                    <th>Balance</th>
                </tr>
            </thead>
            <tbody>`;
            
        // Skip header (index 0)
        for(let i = 1; i < lines.length; i++) {
            const parts = lines[i].split('||');
            if(parts.length < 3) continue;
            
            const date = parts[0].trim();
            const amount = parseInt(parts[1].trim());
            const balance = parts[2].trim();
            
            const amountClass = amount >= 0 ? 'amount-positive' : 'amount-negative';
            const amountDisplay = amount > 0 ? `+${amount}` : amount;
            
            html += `<tr>
                <td>${date}</td>
                <td class="${amountClass}">${amountDisplay}</td>
                <td>${balance}</td>
            </tr>`;
        }
        
        if (lines.length <= 1) {
             html += `<tr><td colspan="3" style="text-align:center; color: var(--text-gray)">No transactions yet</td></tr>`;
        }
        
        html += `</tbody></table>`;
        container.innerHTML = html;
        
    } catch (error) {
        container.innerHTML = `<p style="color: var(--amount-negative)">Failed to load statement</p>`;
        console.error(error);
    }
}

function updateBalanceDisplay(balance) {
    const el = document.getElementById('currentBalance');
    // Animate counter could be added here
    el.textContent = balance;
}

// Close modal on outside click
document.getElementById('transactionModal').addEventListener('click', (e) => {
    if (e.target === document.getElementById('transactionModal')) {
        closeModal();
    }
});
