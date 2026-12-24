document.addEventListener("DOMContentLoaded", () => {
    const {
        clearSession,
        apiFetch,
        requireAuth,
        escapeHtml,
        formatCurrency,
        formatDate,
        formatLocalDateInput,
        showAlert,
        clearAlert
    } = window.OtelApi;

    const currentUser = requireAuth(["MISAFIR", "RESEPSIYON", "YONETICI"]);
    if (!currentUser) {
        return;
    }

    const navUserName = document.getElementById("navUserName");
    const navUserRole = document.getElementById("navUserRole");
    const logoutBtn = document.getElementById("logoutBtn");
    const staffNotice = document.getElementById("staffNotice");
    const pageAlert = document.getElementById("pageAlert");

    const odaAramaForm = document.getElementById("odaAramaForm");
    const girisInput = document.getElementById("girisTarihi");
    const cikisInput = document.getElementById("cikisTarihi");
    const kisiInput = document.getElementById("kisiSayisi");
    const odaTipiSelect = document.getElementById("odaTipiId");
    const araBtn = document.getElementById("araBtn");
    const aramaOzeti = document.getElementById("aramaOzeti");
    const bosOdalarGrid = document.getElementById("bosOdalarGrid");

    const rezervasyonlarBody = document.getElementById("rezervasyonlarBody");
    const yenileRezBtn = document.getElementById("yenileRezBtn");

    if (navUserName) {
        navUserName.textContent = currentUser.kullaniciAdi || "Misafir";
    }
    if (navUserRole) {
        navUserRole.textContent = currentUser.rol || "-";
    }
    if (logoutBtn) {
        logoutBtn.addEventListener("click", () => {
            clearSession();
            window.location.href = "login.html";
        });
    }

    if (currentUser.misafirId == null && staffNotice) {
        staffNotice.classList.remove("d-none");
    }

    setDefaultDates();

    if (odaAramaForm) {
        odaAramaForm.addEventListener("submit", async (event) => {
            event.preventDefault();
            clearAlert(pageAlert);
            await bosOdalariAra();
        });
    }

    if (yenileRezBtn) {
        yenileRezBtn.addEventListener("click", async () => {
            await rezervasyonlarimiYukle();
        });
    }

    bosOdalariAra();
    rezervasyonlarimiYukle();

    function setDefaultDates() {
        const params = new URLSearchParams(window.location.search);
        const queryGiris = params.get("giris");
        const queryCikis = params.get("cikis");
        const queryKisi = params.get("kisi");

        const tomorrow = new Date();
        tomorrow.setDate(tomorrow.getDate() + 1);

        const checkout = new Date(tomorrow);
        checkout.setDate(checkout.getDate() + 3);

        if (girisInput && !girisInput.value) {
            girisInput.value = queryGiris || formatLocalDateInput(tomorrow);
        }
        if (cikisInput && !cikisInput.value) {
            cikisInput.value = queryCikis || formatLocalDateInput(checkout);
        }
        if (kisiInput && queryKisi && Number(queryKisi) >= 1) {
            kisiInput.value = String(Number(queryKisi));
        }
    }

    function calculateNightCount(giris, cikis) {
        const start = new Date(giris + "T00:00:00");
        const end = new Date(cikis + "T00:00:00");
        const diffMs = end.getTime() - start.getTime();
        return Math.round(diffMs / (1000 * 60 * 60 * 24));
    }

    async function bosOdalariAra() {
        const girisTarihi = girisInput.value;
        const cikisTarihi = cikisInput.value;
        const kisiSayisi = Number(kisiInput.value || 1);
        const odaTipiId = odaTipiSelect.value;

        if (!girisTarihi || !cikisTarihi || cikisTarihi <= girisTarihi) {
            showAlert(pageAlert, "warning", "Çıkış tarihi giriş tarihinden sonra olmalıdır.");
            bosOdalarGrid.innerHTML = "";
            aramaOzeti.innerHTML = "";
            return;
        }

        if (Number.isNaN(kisiSayisi) || kisiSayisi < 1) {
            showAlert(pageAlert, "warning", "Kişi sayısı en az 1 olmalıdır.");
            return;
        }

        setSearchLoading(true);
        try {
            const params = new URLSearchParams({
                girisTarihi,
                cikisTarihi
            });
            if (odaTipiId) {
                params.set("odaTipiId", odaTipiId);
            }

            const odalar = await apiFetch("/api/misafir/bos-odalar?" + params.toString(), {
                method: "GET"
            });

            const uygunOdalar = (Array.isArray(odalar) ? odalar : []).filter(
                (oda) => Number(oda.kapasite) >= kisiSayisi
            );

            renderRooms(uygunOdalar, girisTarihi, cikisTarihi, kisiSayisi);
        } catch (error) {
            showAlert(pageAlert, "danger", error.message, error.fieldErrors);
            bosOdalarGrid.innerHTML =
                "<div class=\"col-12\"><div class=\"empty-state\">Odalar yüklenirken hata oluştu.</div></div>";
            aramaOzeti.innerHTML = "";
        } finally {
            setSearchLoading(false);
        }
    }

    function getRoomImageByType(tipAdi) {
        const normalized = (tipAdi || "").toLocaleLowerCase("tr-TR");
        if (normalized.includes("deluxe")) {
            return "img/oda_deluxe.jpeg";
        }
        if (normalized.includes("suit") || normalized.includes("süit") || normalized.includes("aile")) {
            return "img/oda_suit.jpeg";
        }
        return "img/oda_standart.jpeg";
    }

    function renderRooms(odalar, girisTarihi, cikisTarihi, kisiSayisi) {
        const geceSayisi = calculateNightCount(girisTarihi, cikisTarihi);
        aramaOzeti.innerHTML =
            "<span><i class=\"bi bi-moon-stars me-1 text-warning\"></i><strong>" +
            geceSayisi +
            " gece</strong> (" +
            escapeHtml(formatDate(girisTarihi)) +
            " - " +
            escapeHtml(formatDate(cikisTarihi)) +
            ") &middot; " +
            escapeHtml(kisiSayisi) +
            " kişi</span>" +
            "<span><strong>" +
            odalar.length +
            "</strong> uygun oda bulundu</span>";

        if (odalar.length === 0) {
            bosOdalarGrid.innerHTML =
                "<div class=\"col-12\">" +
                "<div class=\"empty-state\">" +
                "<i class=\"bi bi-door-closed fs-2 d-block mb-2\"></i>" +
                "<div class=\"fw-semibold text-dark\">Seçilen kriterlere uygun boş oda bulunamadı.</div>" +
                "<small>Tarih aralığını, oda tipini veya kişi sayısını değiştirip tekrar arayabilirsiniz.</small>" +
                "</div>" +
                "</div>";
            return;
        }

        bosOdalarGrid.innerHTML = odalar
            .map((oda) => {
                const roomImg = getRoomImageByType(oda.tipAdi);
                const disabledAttr = currentUser.misafirId == null ? "disabled" : "";
                return (
                    "<div class=\"col-md-6 col-lg-4\">" +
                    "<div class=\"room-card\">" +
                    "<div class=\"room-card-img-wrap\">" +
                    "<img src=\"" +
                    escapeHtml(roomImg) +
                    "\" alt=\"" +
                    escapeHtml(oda.tipAdi + " - Oda " + oda.odaNo) +
                    "\" class=\"room-card-img\" loading=\"lazy\">" +
                    "</div>" +
                    "<div class=\"p-3 d-flex flex-column flex-grow-1\">" +
                    "<div class=\"mb-2\">" +
                    "<span class=\"badge room-type-pill mb-1\">" +
                    escapeHtml(oda.tipAdi) +
                    "</span>" +
                    "<h3 class=\"h5 font-serif fw-semibold mb-0\">Oda " +
                    escapeHtml(oda.odaNo) +
                    "</h3>" +
                    "</div>" +
                    "<div class=\"text-muted small mb-3 d-flex flex-wrap gap-3\">" +
                    "<span><i class=\"bi bi-layers me-1\"></i>" +
                    escapeHtml(oda.kat) +
                    ". Kat</span>" +
                    "<span><i class=\"bi bi-people me-1\"></i>En fazla " +
                    escapeHtml(oda.kapasite) +
                    " kişi</span>" +
                    "</div>" +
                    "<div class=\"mt-auto pt-3 border-top d-flex align-items-center justify-content-between gap-2\">" +
                    "<div>" +
                    "<div class=\"room-price\">" +
                    escapeHtml(formatCurrency(oda.temelFiyat)) +
                    "</div>" +
                    "<small class=\"text-muted\">gecelik temel fiyat</small>" +
                    "</div>" +
                    "<button type=\"button\" class=\"btn btn-otel-primary btn-sm px-3 reserve-btn\" data-oda-id=\"" +
                    escapeHtml(oda.id) +
                    "\" data-oda-no=\"" +
                    escapeHtml(oda.odaNo) +
                    "\" " +
                    disabledAttr +
                    ">" +
                    "<i class=\"bi bi-calendar-plus me-1\"></i>Rezervasyon Yap" +
                    "</button>" +
                    "</div>" +
                    "</div>" +
                    "</div>" +
                    "</div>"
                );
            })
            .join("");

        bosOdalarGrid.querySelectorAll(".reserve-btn").forEach((btn) => {
            btn.addEventListener("click", async () => {
                const odaId = Number(btn.getAttribute("data-oda-id"));
                const odaNo = btn.getAttribute("data-oda-no") || "";
                await rezervasyonYap(odaId, odaNo, btn);
            });
        });
    }

    async function rezervasyonYap(odaId, odaNo, buttonEl) {
        clearAlert(pageAlert);

        const payload = {
            odaId,
            girisTarihi: girisInput.value,
            cikisTarihi: cikisInput.value,
            kisiSayisi: Number(kisiInput.value || 1)
        };

        const originalHtml = buttonEl.innerHTML;
        buttonEl.disabled = true;
        buttonEl.innerHTML =
            "<span class=\"spinner-border spinner-border-sm me-1\" role=\"status\"></span>İşleniyor...";

        try {
            const created = await apiFetch("/api/misafir/rezervasyonlar", {
                method: "POST",
                body: JSON.stringify(payload)
            });

            showAlert(
                pageAlert,
                "success",
                "Oda " +
                    odaNo +
                    " için #" +
                    created.id +
                    " numaralı rezervasyonunuz oluşturuldu. Tahmini toplam tutar: " +
                    formatCurrency(created.toplamTahminiTutar) +
                    "."
            );
            pageAlert.scrollIntoView({ behavior: "smooth", block: "nearest" });

            await Promise.all([rezervasyonlarimiYukle(), bosOdalariAra()]);
        } catch (error) {
            showAlert(pageAlert, "danger", error.message, error.fieldErrors);
            pageAlert.scrollIntoView({ behavior: "smooth", block: "nearest" });
            buttonEl.disabled = false;
            buttonEl.innerHTML = originalHtml;
        }
    }

    async function rezervasyonlarimiYukle() {
        if (currentUser.misafirId == null) {
            rezervasyonlarBody.innerHTML =
                "<tr><td colspan=\"9\" class=\"text-center text-muted py-4\">" +
                "Personel hesabında misafir rezervasyon listesi bulunmaz." +
                "</td></tr>";
            return;
        }

        rezervasyonlarBody.innerHTML =
            "<tr><td colspan=\"9\" class=\"text-center text-muted py-4\">" +
            "<span class=\"spinner-border spinner-border-sm me-2\" role=\"status\"></span>Rezervasyonlar yükleniyor..." +
            "</td></tr>";

        try {
            const liste = await apiFetch("/api/misafir/rezervasyonlar", {
                method: "GET"
            });
            renderReservations(Array.isArray(liste) ? liste : []);
        } catch (error) {
            rezervasyonlarBody.innerHTML =
                "<tr><td colspan=\"9\" class=\"text-center text-danger py-4\">" +
                escapeHtml(error.message) +
                "</td></tr>";
        }
    }

    function renderReservations(liste) {
        if (liste.length === 0) {
            rezervasyonlarBody.innerHTML =
                "<tr><td colspan=\"9\" class=\"text-center text-muted py-4\">" +
                "Henüz oluşturulmuş bir rezervasyonunuz bulunmuyor." +
                "</td></tr>";
            return;
        }

        rezervasyonlarBody.innerHTML = liste
            .map((rez) => {
                const canCancel = rez.durum === "ONAYLI" || rez.durum === "BEKLEMEDE";
                const statusClass = "status-" + escapeHtml(rez.durum || "ONAYLI");
                const actionHtml = canCancel
                    ? "<button type=\"button\" class=\"btn btn-sm btn-outline-danger cancel-btn\" data-rez-id=\"" +
                      escapeHtml(rez.id) +
                      "\" data-oda-no=\"" +
                      escapeHtml(rez.odaNo) +
                      "\">" +
                      "<i class=\"bi bi-x-circle me-1\"></i>İptal Et</button>"
                    : "<span class=\"text-muted small\">-</span>";

                return (
                    "<tr>" +
                    "<td class=\"fw-semibold\">#" +
                    escapeHtml(rez.id) +
                    "</td>" +
                    "<td><span class=\"fw-semibold\">Oda " +
                    escapeHtml(rez.odaNo) +
                    "</span></td>" +
                    "<td>" +
                    escapeHtml(rez.odaTipi) +
                    "</td>" +
                    "<td>" +
                    escapeHtml(formatDate(rez.girisTarihi)) +
                    "</td>" +
                    "<td>" +
                    escapeHtml(formatDate(rez.cikisTarihi)) +
                    "</td>" +
                    "<td>" +
                    escapeHtml(rez.kisiSayisi) +
                    "</td>" +
                    "<td class=\"fw-semibold\">" +
                    escapeHtml(formatCurrency(rez.toplamTahminiTutar)) +
                    "</td>" +
                    "<td><span class=\"status-badge " +
                    statusClass +
                    "\">" +
                    escapeHtml(rez.durum) +
                    "</span></td>" +
                    "<td class=\"text-end\">" +
                    actionHtml +
                    "</td>" +
                    "</tr>"
                );
            })
            .join("");

        rezervasyonlarBody.querySelectorAll(".cancel-btn").forEach((btn) => {
            btn.addEventListener("click", async () => {
                const rezId = Number(btn.getAttribute("data-rez-id"));
                const odaNo = btn.getAttribute("data-oda-no") || "";
                await rezervasyonIptalEt(rezId, odaNo, btn);
            });
        });
    }

    async function rezervasyonIptalEt(rezervasyonId, odaNo, buttonEl) {
        const onay = window.confirm(
            "Oda " + odaNo + " (#" + rezervasyonId + ") rezervasyonunu iptal etmek istediğinize emin misiniz?"
        );
        if (!onay) {
            return;
        }

        clearAlert(pageAlert);
        const originalHtml = buttonEl.innerHTML;
        buttonEl.disabled = true;
        buttonEl.innerHTML =
            "<span class=\"spinner-border spinner-border-sm me-1\" role=\"status\"></span>İptal...";

        try {
            await apiFetch("/api/misafir/rezervasyonlar/" + rezervasyonId + "/iptal", {
                method: "PUT"
            });

            showAlert(
                pageAlert,
                "success",
                "#" + rezervasyonId + " numaralı rezervasyonunuz başarıyla iptal edildi."
            );
            await Promise.all([rezervasyonlarimiYukle(), bosOdalariAra()]);
        } catch (error) {
            showAlert(pageAlert, "danger", error.message, error.fieldErrors);
            buttonEl.disabled = false;
            buttonEl.innerHTML = originalHtml;
        }
    }

    function setSearchLoading(isLoading) {
        if (araBtn) {
            araBtn.disabled = isLoading;
            araBtn.innerHTML = isLoading
                ? "<span class=\"spinner-border spinner-border-sm me-1\" role=\"status\"></span>Aranıyor..."
                : "<i class=\"bi bi-search me-1\"></i>Boş Odaları Ara";
        }
        if (isLoading) {
            bosOdalarGrid.innerHTML =
                "<div class=\"col-12 text-center py-4 text-muted\">" +
                "<span class=\"spinner-border spinner-border-sm me-2\" role=\"status\"></span>Müsait odalar aranıyor..." +
                "</div>";
        }
    }
});
