/**
 * BlueTrust Online Banking - Client-Side Enhancements
 */
document.addEventListener("DOMContentLoaded", () => {
    initSidebarToggle();
    initCopyButtons();
    initAmountOperationPreview();
    initTransferLookup();
    initTransactionSearch();
    initPasswordCheck();
});

function initSidebarToggle() {
    const toggleBtn = document.getElementById("mobileMenuToggle");
    const sidebar = document.getElementById("sidebar");
    const backdrop = document.getElementById("sidebarBackdrop");

    if (!toggleBtn || !sidebar || !backdrop) return;

    const closeMenu = () => {
        sidebar.classList.remove("open");
        backdrop.classList.remove("open");
    };

    toggleBtn.addEventListener("click", () => {
        sidebar.classList.toggle("open");
        backdrop.classList.toggle("open");
    });

    backdrop.addEventListener("click", closeMenu);
    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape") closeMenu();
    });
}

function initCopyButtons() {
    document.querySelectorAll("[data-copy]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const text = btn.getAttribute("data-copy");
            if (!text) return;
            if (navigator.clipboard && navigator.clipboard.writeText) {
                navigator.clipboard.writeText(text).then(() => showToast("Copied: " + text));
            } else {
                showToast("Account Number: " + text);
            }
        });
    });
}

function initAmountOperationPreview() {
    const accountSelect = document.querySelector("[data-balance-select]");
    const amountInput = document.querySelector("[data-amount-input]");
    const modeEl = document.querySelector("[data-operation-mode]");

    if (!accountSelect || !amountInput || !modeEl) return;

    const mode = modeEl.getAttribute("data-operation-mode");
    const currentBalEl = document.getElementById("previewCurrentBalance");
    const amountEl = document.getElementById("previewAmount");
    const afterEl = document.getElementById("previewAfterBalance");
    const warningEl = document.getElementById("clientBalanceWarning");
    const submitBtn = document.getElementById("operationSubmitBtn");

    const formatMoney = (val) =>
        "$" + Number(val).toLocaleString("en-US", { minimumFractionDigits: 2, maximumFractionDigits: 2 });

    const updatePreview = () => {
        const selectedOption = accountSelect.options[accountSelect.selectedIndex];
        const currentBal = selectedOption ? parseFloat(selectedOption.getAttribute("data-balance") || "0") : 0;
        const entered = parseFloat(amountInput.value || "0");
        const validAmount = isNaN(entered) || entered < 0 ? 0 : entered;

        let afterBal = currentBal;
        let insufficient = false;

        if (mode === "deposit") {
            afterBal = currentBal + validAmount;
        } else {
            afterBal = currentBal - validAmount;
            if (validAmount > currentBal) {
                insufficient = true;
            }
        }

        if (currentBalEl) currentBalEl.textContent = formatMoney(currentBal);
        if (amountEl) amountEl.textContent = formatMoney(validAmount);
        if (afterEl) {
            afterEl.textContent = insufficient ? "Insufficient Funds" : formatMoney(afterBal);
            afterEl.style.color = insufficient ? "#dc2626" : "#0a2540";
        }
        if (warningEl) {
            warningEl.style.display = insufficient ? "block" : "none";
        }
        if (submitBtn) {
            submitBtn.disabled = insufficient;
            submitBtn.style.opacity = insufficient ? "0.6" : "1";
        }
    };

    document.querySelectorAll("[data-quick-amount]").forEach((chip) => {
        chip.addEventListener("click", () => {
            amountInput.value = chip.getAttribute("data-quick-amount");
            updatePreview();
        });
    });

    accountSelect.addEventListener("change", updatePreview);
    amountInput.addEventListener("input", updatePreview);
    updatePreview();
}

function initTransferLookup() {
    const targetInput = document.getElementById("targetAccountNumber");
    const lookupStatus = document.getElementById("recipientLookupStatus");

    if (!targetInput || !lookupStatus) return;

    let debounceTimer = null;

    const performLookup = () => {
        const acct = targetInput.value.trim();
        if (acct.length < 6) {
            lookupStatus.className = "lookup-status";
            lookupStatus.textContent = "";
            return;
        }

        fetch("/api/accounts/lookup?accountNumber=" + encodeURIComponent(acct))
            .then((res) => res.json())
            .then((data) => {
                if (data.found) {
                    lookupStatus.className = "lookup-status show ok";
                    lookupStatus.innerHTML =
                        "<strong>Verified Recipient:</strong> " +
                        escapeHtml(data.holderName) +
                        " &bull; " +
                        escapeHtml(data.accountName) +
                        " (" +
                        escapeHtml(data.accountType) +
                        ")";
                } else {
                    lookupStatus.className = "lookup-status show err";
                    lookupStatus.textContent = data.message || "Recipient account not found.";
                }
            })
            .catch(() => {
                lookupStatus.className = "lookup-status";
            });
    };

    targetInput.addEventListener("input", () => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(performLookup, 250);
    });

    document.querySelectorAll("[data-fill-target]").forEach((btn) => {
        btn.addEventListener("click", () => {
            targetInput.value = btn.getAttribute("data-fill-target");
            performLookup();
        });
    });

    if (targetInput.value.trim().length >= 6) {
        performLookup();
    }
}

function initTransactionSearch() {
    const searchInput = document.getElementById("txSearchInput");
    const tableBody = document.getElementById("txTableBody");
    if (!searchInput || !tableBody) return;

    searchInput.addEventListener("input", () => {
        const query = searchInput.value.trim().toLowerCase();
        tableBody.querySelectorAll("tr").forEach((row) => {
            const text = row.textContent.toLowerCase();
            row.style.display = text.includes(query) ? "" : "none";
        });
    });
}

function initPasswordCheck() {
    const pwd = document.getElementById("password");
    const confirmPwd = document.getElementById("confirmPassword");
    const meter = document.getElementById("passwordStrengthNote");
    if (!pwd || !meter) return;

    const evaluate = () => {
        const val = pwd.value;
        if (!val) {
            meter.textContent = "Minimum 8 characters recommended.";
            meter.style.color = "#64748b";
            return;
        }
        let score = 0;
        if (val.length >= 8) score++;
        if (/[A-Z]/.test(val)) score++;
        if (/[0-9]/.test(val)) score++;
        if (/[^A-Za-z0-9]/.test(val)) score++;

        const labels = ["Weak password", "Fair password", "Good password", "Strong password"];
        const colors = ["#dc2626", "#d97706", "#2563eb", "#059669"];
        const idx = Math.max(0, score - 1);
        meter.textContent = labels[idx];
        meter.style.color = colors[idx];
    };

    pwd.addEventListener("input", evaluate);
    if (confirmPwd) {
        confirmPwd.addEventListener("input", () => {
            if (confirmPwd.value && confirmPwd.value !== pwd.value) {
                confirmPwd.setCustomValidity("Passwords do not match.");
            } else {
                confirmPwd.setCustomValidity("");
            }
        });
    }
}

function fillDemoCredentials(email, password) {
    const emailInput = document.getElementById("email");
    const passInput = document.getElementById("password");
    if (emailInput && passInput) {
        emailInput.value = email;
        passInput.value = password;
        showToast("Demo credentials filled for " + email);
    }
}

function showToast(message) {
    let toast = document.getElementById("globalToast");
    if (!toast) {
        toast = document.createElement("div");
        toast.id = "globalToast";
        toast.className = "toast";
        document.body.appendChild(toast);
    }
    toast.textContent = message;
    toast.classList.add("show");
    clearTimeout(toast._timer);
    toast._timer = setTimeout(() => toast.classList.remove("show"), 2600);
}

function escapeHtml(str) {
    if (!str) return "";
    return str
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
}
