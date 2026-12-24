const API_BASE_URL = "http://localhost:8080";
const TOKEN_STORAGE_KEY = "otel_token";
const USER_STORAGE_KEY = "otel_user";

function saveSession(authResponse) {
    if (!authResponse || !authResponse.token) {
        return;
    }
    localStorage.setItem(TOKEN_STORAGE_KEY, authResponse.token);
    const userInfo = {
        kullaniciId: authResponse.kullaniciId ?? null,
        kullaniciAdi: authResponse.kullaniciAdi ?? "",
        rol: authResponse.rol ?? "",
        misafirId: authResponse.misafirId ?? null,
        personelId: authResponse.personelId ?? null
    };
    localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(userInfo));
}

function getToken() {
    return localStorage.getItem(TOKEN_STORAGE_KEY);
}

function getCurrentUser() {
    const raw = localStorage.getItem(USER_STORAGE_KEY);
    if (!raw) {
        return null;
    }
    try {
        return JSON.parse(raw);
    } catch (err) {
        clearSession();
        return null;
    }
}

function clearSession() {
    localStorage.removeItem(TOKEN_STORAGE_KEY);
    localStorage.removeItem(USER_STORAGE_KEY);
}

function formatApiErrorMessage(data, status) {
    if (!data) {
        return "Sunucudan beklenmeyen bir hata döndü (HTTP " + status + ").";
    }
    const baseMessage = data.message || ("İşlem başarısız oldu (HTTP " + status + ").");
    if (data.fieldErrors && typeof data.fieldErrors === "object") {
        const entries = Object.entries(data.fieldErrors);
        if (entries.length > 0) {
            const details = entries.map(([field, msg]) => field + ": " + msg).join(" | ");
            return baseMessage + " (" + details + ")";
        }
    }
    return baseMessage;
}

async function apiFetch(endpoint, options = {}) {
    const url = endpoint.startsWith("http") ? endpoint : API_BASE_URL + endpoint;
    const headers = {
        Accept: "application/json",
        ...(options.headers || {})
    };

    const hasBody = options.body !== undefined && options.body !== null;
    if (hasBody && !(options.body instanceof FormData) && !headers["Content-Type"]) {
        headers["Content-Type"] = "application/json";
    }

    const token = getToken();
    if (token && options.skipAuth !== true) {
        headers.Authorization = "Bearer " + token;
    }

    let response;
    try {
        response = await fetch(url, {
            ...options,
            headers
        });
    } catch (networkErr) {
        throw new Error(
            "Sunucuya bağlanılamadı. Backend uygulamasının " + API_BASE_URL + " adresinde çalıştığından emin olun."
        );
    }

    const contentType = response.headers.get("content-type") || "";
    let data = null;
    if (contentType.includes("application/json")) {
        try {
            data = await response.json();
        } catch (parseErr) {
            data = null;
        }
    } else {
        const text = await response.text();
        if (text) {
            data = { message: text };
        }
    }

    const isAuthEndpoint = endpoint.includes("/api/auth/login") || endpoint.includes("/api/auth/register");
    if (response.status === 401 && !isAuthEndpoint) {
        clearSession();
        window.location.href = "login.html";
        throw new Error("Oturum süresi doldu veya geçersiz token. Lütfen tekrar giriş yapın.");
    }

    if (!response.ok) {
        const error = new Error(formatApiErrorMessage(data, response.status));
        error.status = response.status;
        error.fieldErrors = data && data.fieldErrors ? data.fieldErrors : null;
        throw error;
    }

    return data;
}

function getPanelHrefByRole(rol) {
    if (rol === "YONETICI") {
        return "yonetici.html";
    }
    if (rol === "RESEPSIYON") {
        return "resepsiyon.html";
    }
    return "misafir.html";
}

async function redirectByRole(rol) {
    const roleTargets = {
        MISAFIR: "misafir.html",
        RESEPSIYON: "resepsiyon.html",
        YONETICI: "yonetici.html"
    };

    const target = roleTargets[rol];
    if (!target) {
        return {
            redirected: false,
            target: null,
            message: "Tanimsiz kullanici rolu alindi: " + (rol || "bilinmiyor")
        };
    }

    window.location.href = target;
    return { redirected: true, target };
}

function requireAuth(allowedRoles = []) {
    const token = getToken();
    const user = getCurrentUser();
    if (!token || !user) {
        clearSession();
        window.location.href = "login.html";
        return null;
    }
    if (allowedRoles.length > 0 && !allowedRoles.includes(user.rol)) {
        return null;
    }
    return user;
}

function escapeHtml(value) {
    if (value === null || value === undefined) {
        return "";
    }
    return String(value)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

function formatCurrency(amount) {
    const num = Number(amount);
    if (Number.isNaN(num)) {
        return "-";
    }
    return new Intl.NumberFormat("tr-TR", {
        style: "currency",
        currency: "TRY",
        minimumFractionDigits: 2
    }).format(num);
}

function formatDate(isoDate) {
    if (!isoDate) {
        return "-";
    }
    const parts = String(isoDate).split("T")[0].split("-");
    if (parts.length !== 3) {
        return isoDate;
    }
    return parts[2] + "." + parts[1] + "." + parts[0];
}

function formatDateTime(isoDateTime) {
    if (!isoDateTime) {
        return "-";
    }
    const raw = String(isoDateTime);
    const [datePart, timePart] = raw.split("T");
    const dateFormatted = formatDate(datePart);
    if (!timePart) {
        return dateFormatted;
    }
    return dateFormatted + " " + timePart.slice(0, 5);
}

function formatLocalDateInput(dateObj) {
    const year = dateObj.getFullYear();
    const month = String(dateObj.getMonth() + 1).padStart(2, "0");
    const day = String(dateObj.getDate()).padStart(2, "0");
    return year + "-" + month + "-" + day;
}

function showAlert(container, type, message, fieldErrors = null) {
    if (!container) {
        return;
    }
    let detailHtml = "";
    if (fieldErrors && typeof fieldErrors === "object") {
        const items = Object.entries(fieldErrors)
            .map(([field, msg]) => "<li><strong>" + escapeHtml(field) + ":</strong> " + escapeHtml(msg) + "</li>")
            .join("");
        if (items) {
            detailHtml = "<ul class=\"mb-0 mt-2 ps-3\">" + items + "</ul>";
        }
    }

    container.innerHTML =
        "<div class=\"alert alert-" +
        escapeHtml(type) +
        " alert-dismissible fade show shadow-sm\" role=\"alert\">" +
        "<div>" +
        escapeHtml(message) +
        detailHtml +
        "</div>" +
        "<button type=\"button\" class=\"btn-close\" data-bs-dismiss=\"alert\" aria-label=\"Kapat\"></button>" +
        "</div>";
}

function clearAlert(container) {
    if (container) {
        container.innerHTML = "";
    }
}

window.OtelApi = {
    API_BASE_URL,
    saveSession,
    getToken,
    getCurrentUser,
    clearSession,
    apiFetch,
    getPanelHrefByRole,
    redirectByRole,
    requireAuth,
    escapeHtml,
    formatCurrency,
    formatDate,
    formatDateTime,
    formatLocalDateInput,
    showAlert,
    clearAlert
};
