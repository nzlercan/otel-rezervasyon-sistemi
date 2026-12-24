document.addEventListener("DOMContentLoaded", () => {
    const {
        saveSession,
        getToken,
        getCurrentUser,
        clearSession,
        apiFetch,
        redirectByRole,
        escapeHtml,
        showAlert,
        clearAlert
    } = window.OtelApi;

    const existingToken = getToken();
    const existingUser = getCurrentUser();
    if (existingToken && existingUser && existingUser.rol) {
        redirectByRole(existingUser.rol);
        return;
    }

    const authAlert = document.getElementById("authAlert");
    const loginForm = document.getElementById("loginForm");
    const registerForm = document.getElementById("registerForm");
    const loginSubmitBtn = document.getElementById("loginSubmitBtn");
    const registerSubmitBtn = document.getElementById("registerSubmitBtn");

    if (loginForm) {
        loginForm.addEventListener("submit", async (event) => {
            event.preventDefault();
            clearAlert(authAlert);

            const kullaniciAdi = document.getElementById("loginKullaniciAdi").value.trim();
            const sifre = document.getElementById("loginSifre").value;

            if (!kullaniciAdi || !sifre) {
                showAlert(authAlert, "warning", "Lütfen kullanıcı adı ve şifre alanlarını doldurun.");
                return;
            }

            setButtonLoading(loginSubmitBtn, true, "Giriş yapılıyor...");
            try {
                const authData = await apiFetch("/api/auth/login", {
                    method: "POST",
                    skipAuth: true,
                    body: JSON.stringify({ kullaniciAdi, sifre })
                });

                saveSession(authData);
                const result = await redirectByRole(authData.rol);
                if (!result.redirected) {
                    showRoleNotice(result.message);
                }
            } catch (error) {
                showAlert(authAlert, "danger", error.message, error.fieldErrors);
            } finally {
                setButtonLoading(loginSubmitBtn, false, "Giriş Yap");
            }
        });
    }

    if (registerForm) {
        registerForm.addEventListener("submit", async (event) => {
            event.preventDefault();
            clearAlert(authAlert);
            clearFieldValidation(registerForm);

            const dogumTarihiRaw = document.getElementById("regDogumTarihi").value;
            const payload = {
                kullaniciAdi: document.getElementById("regKullaniciAdi").value.trim(),
                sifre: document.getElementById("regSifre").value,
                ad: document.getElementById("regAd").value.trim(),
                soyad: document.getElementById("regSoyad").value.trim(),
                tcPasaportNo: document.getElementById("regTcPasaportNo").value.trim(),
                telefon: document.getElementById("regTelefon").value.trim(),
                eposta: document.getElementById("regEposta").value.trim(),
                dogumTarihi: dogumTarihiRaw ? dogumTarihiRaw : null
            };

            setButtonLoading(registerSubmitBtn, true, "Kayıt oluşturuluyor...");
            try {
                const authData = await apiFetch("/api/auth/register", {
                    method: "POST",
                    skipAuth: true,
                    body: JSON.stringify(payload)
                });

                saveSession(authData);
                await redirectByRole(authData.rol || "MISAFIR");
            } catch (error) {
                applyFieldValidation(error.fieldErrors);
                showAlert(authAlert, "danger", error.message, error.fieldErrors);
            } finally {
                setButtonLoading(registerSubmitBtn, false, "Hesap Oluştur");
            }
        });
    }

    function showRoleNotice(message) {
        if (!authAlert) {
            return;
        }
        authAlert.innerHTML =
            "<div class=\"alert alert-info alert-dismissible fade show shadow-sm\" role=\"alert\">" +
            "<div><strong>Giriş Başarılı:</strong> " +
            escapeHtml(message) +
            "</div>" +
            "<div class=\"mt-2 d-flex flex-wrap gap-2\">" +
            "<a href=\"misafir.html\" class=\"btn btn-sm btn-otel-primary\">Misafir Ekranını İncele</a>" +
            "</div>" +
            "<button type=\"button\" class=\"btn-close\" data-bs-dismiss=\"alert\" aria-label=\"Kapat\"></button>" +
            "</div>";
    }

    function setButtonLoading(button, isLoading, text) {
        if (!button) {
            return;
        }
        button.disabled = isLoading;
        if (isLoading) {
            button.innerHTML =
                "<span class=\"spinner-border spinner-border-sm me-2\" role=\"status\" aria-hidden=\"true\"></span>" +
                escapeHtml(text);
        } else {
            button.textContent = text;
        }
    }

    function clearFieldValidation(form) {
        form.querySelectorAll(".is-invalid").forEach((el) => el.classList.remove("is-invalid"));
    }

    function applyFieldValidation(fieldErrors) {
        if (!fieldErrors || typeof fieldErrors !== "object") {
            return;
        }
        const fieldMap = {
            kullaniciAdi: "regKullaniciAdi",
            sifre: "regSifre",
            ad: "regAd",
            soyad: "regSoyad",
            tcPasaportNo: "regTcPasaportNo",
            telefon: "regTelefon",
            eposta: "regEposta",
            dogumTarihi: "regDogumTarihi"
        };
        Object.keys(fieldErrors).forEach((field) => {
            const inputId = fieldMap[field];
            const el = inputId ? document.getElementById(inputId) : null;
            if (el) {
                el.classList.add("is-invalid");
            }
        });
    }
});
