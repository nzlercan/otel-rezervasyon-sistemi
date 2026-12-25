document.addEventListener("DOMContentLoaded", () => {
    const {
        clearSession,
        apiFetch,
        requireAuth,
        escapeHtml,
        formatCurrency,
        formatDate,
        formatDateTime,
        showAlert,
        clearAlert
    } = window.OtelApi;

    const currentUser = requireAuth(["RESEPSIYON", "YONETICI"]);
    if (!currentUser) {
        window.location.href = "login.html";
        return;
    }

    const pageAlert = document.getElementById("pageAlert");
    const navUserName = document.getElementById("navUserName");
    const navUserRole = document.getElementById("navUserRole");
    const navYoneticiLink = document.getElementById("navYoneticiLink");
    const logoutBtn = document.getElementById("logoutBtn");

    const kpiGiris = document.getElementById("kpiGiris");
    const kpiCikis = document.getElementById("kpiCikis");
    const kpiBosOda = document.getElementById("kpiBosOda");
    const kpiDoluTemizlik = document.getElementById("kpiDoluTemizlik");

    const gunlukBody = document.getElementById("gunlukBody");
    const odaDurumlariBody = document.getElementById("odaDurumlariBody");
    const checkOutSummaryCard = document.getElementById("checkOutSummaryCard");
    const checkOutSummaryBody = document.getElementById("checkOutSummaryBody");

    const checkInModalEl = document.getElementById("checkInModal");
    const hizmetModalEl = document.getElementById("hizmetModal");
    const checkOutModalEl = document.getElementById("checkOutModal");
    const temizlikModalEl = document.getElementById("temizlikModal");

    const checkInModal = new window.bootstrap.Modal(checkInModalEl);
    const hizmetModal = new window.bootstrap.Modal(hizmetModalEl);
    const checkOutModal = new window.bootstrap.Modal(checkOutModalEl);
    const temizlikModal = new window.bootstrap.Modal(temizlikModalEl);

    let gunlukList = [];
    let odaList = [];
    let activeOdaFilter = "TUMU";

    navUserName.textContent = currentUser.kullaniciAdi || "Personel";
    navUserRole.textContent = currentUser.rol || "RESEPSIYON";
    if (currentUser.rol === "YONETICI" && navYoneticiLink) {
        navYoneticiLink.classList.remove("d-none");
    }

    logoutBtn.addEventListener("click", () => {
        clearSession();
        window.location.href = "login.html";
    });

    document.getElementById("closeCheckOutSummaryBtn").addEventListener("click", () => {
        checkOutSummaryCard.classList.add("d-none");
    });

    document.getElementById("yenileGunlukBtn").addEventListener("click", () => loadAllViews());
    document.getElementById("yenileOdalarBtn").addEventListener("click", () => loadAllViews());

    document.getElementById("manuelCheckInBtn").addEventListener("click", () => {
        openCheckInModal("");
    });
    document.getElementById("manuelHizmetBtn").addEventListener("click", () => {
        openHizmetModal("");
    });
    document.getElementById("manuelCheckOutBtn").addEventListener("click", () => {
        openCheckOutModal("");
    });

    document.querySelectorAll("#odaFilterGroup [data-filter]").forEach((btn) => {
        btn.addEventListener("click", () => {
            activeOdaFilter = btn.getAttribute("data-filter") || "TUMU";
            document.querySelectorAll("#odaFilterGroup [data-filter]").forEach((item) => {
                item.classList.remove("active", "btn-otel-primary");
                item.classList.add("btn-outline-secondary");
            });
            btn.classList.add("active", "btn-otel-primary");
            btn.classList.remove("btn-outline-secondary");
            renderOdaDurumlari();
        });
    });

    gunlukBody.addEventListener("click", (event) => {
        const checkInBtn = event.target.closest("[data-action='checkin']");
        if (checkInBtn) {
            const rezId = checkInBtn.getAttribute("data-rez-id");
            openCheckInModal(rezId);
            return;
        }
        const hizmetBtn = event.target.closest("[data-action='hizmet']");
        if (hizmetBtn) {
            const konaklamaId = hizmetBtn.getAttribute("data-konaklama-id");
            openHizmetModal(konaklamaId);
            return;
        }
        const checkOutBtn = event.target.closest("[data-action='checkout']");
        if (checkOutBtn) {
            const konaklamaId = checkOutBtn.getAttribute("data-konaklama-id");
            openCheckOutModal(konaklamaId);
        }
    });

    odaDurumlariBody.addEventListener("click", async (event) => {
        const quickCleanBtn = event.target.closest("[data-action='quick-clean']");
        if (quickCleanBtn) {
            const odaId = Number(quickCleanBtn.getAttribute("data-oda-id"));
            const odaNo = quickCleanBtn.getAttribute("data-oda-no") || "";
            await submitTemizlik({
                odaId,
                personelId: getDefaultKatGorevlisiId(),
                durum: "TAMAMLANDI",
                notlar: "Oda " + odaNo + " temizlendi ve kullanıma hazır"
            });
            return;
        }

        const openCleanModalBtn = event.target.closest("[data-action='temizlik-modal']");
        if (openCleanModalBtn) {
            const odaId = openCleanModalBtn.getAttribute("data-oda-id");
            const odaNo = openCleanModalBtn.getAttribute("data-oda-no") || "";
            openTemizlikModal(odaId, odaNo);
        }
    });

    document.getElementById("checkInForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        clearAlert(pageAlert);

        const rezId = Number(document.getElementById("checkInRezervasyonId").value);
        const notlar = document.getElementById("checkInNotlar").value.trim();
        const btn = document.getElementById("checkInSubmitBtn");
        btn.disabled = true;

        try {
            const res = await apiFetch("/api/resepsiyon/check-in", {
                method: "POST",
                body: JSON.stringify({
                    rezervasyonId: rezId,
                    notlar: notlar || null
                })
            });
            checkInModal.hide();
            showAlert(
                pageAlert,
                "success",
                "Check-in tamamlandı! Konaklama #" + res.id + " açıldı (Oda " + res.odaNo + " - " + res.misafirAdSoyad + ")."
            );
            await loadAllViews();
        } catch (error) {
            showAlert(pageAlert, "danger", error.message, error.fieldErrors);
        } finally {
            btn.disabled = false;
        }
    });

    document.getElementById("hizmetForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        clearAlert(pageAlert);

        const konaklamaId = Number(document.getElementById("hizmetKonaklamaId").value);
        const ekHizmetId = Number(document.getElementById("hizmetEkHizmetId").value);
        const adet = Number(document.getElementById("hizmetAdet").value);
        const btn = document.getElementById("hizmetSubmitBtn");
        btn.disabled = true;

        try {
            const res = await apiFetch("/api/resepsiyon/konaklamalar/" + konaklamaId + "/hizmetler", {
                method: "POST",
                body: JSON.stringify({ ekHizmetId, adet })
            });
            hizmetModal.hide();
            showAlert(
                pageAlert,
                "success",
                "Ek hizmet eklendi: " +
                    res.hizmetAdi +
                    " (" +
                    res.adet +
                    " x " +
                    formatCurrency(res.birimFiyatAnlik) +
                    " = " +
                    formatCurrency(res.satirToplami) +
                    ")."
            );
        } catch (error) {
            showAlert(pageAlert, "danger", error.message, error.fieldErrors);
        } finally {
            btn.disabled = false;
        }
    });

    document.getElementById("checkOutForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        clearAlert(pageAlert);

        const konaklamaId = Number(document.getElementById("checkOutKonaklamaId").value);
        const odemeTuru = document.getElementById("checkOutOdemeTuru").value;
        const tutarRaw = document.getElementById("checkOutTutar").value.trim();
        const aciklama = document.getElementById("checkOutAciklama").value.trim();
        const btn = document.getElementById("checkOutSubmitBtn");
        btn.disabled = true;

        const payload = {
            odemeTuru,
            tutar: tutarRaw ? Number(tutarRaw) : null,
            aciklama: aciklama || null
        };

        try {
            const res = await apiFetch("/api/resepsiyon/konaklamalar/" + konaklamaId + "/check-out", {
                method: "POST",
                body: JSON.stringify(payload)
            });
            checkOutModal.hide();
            renderCheckOutSummary(res);
            showAlert(
                pageAlert,
                "success",
                "Check-out tamamlandı! Oda " + res.odaNo + " için " + formatCurrency(res.odenenTutar) + " tahsil edildi."
            );
            await loadAllViews();
        } catch (error) {
            showAlert(pageAlert, "danger", error.message, error.fieldErrors);
        } finally {
            btn.disabled = false;
        }
    });

    document.getElementById("temizlikForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const btn = document.getElementById("temizlikSubmitBtn");
        btn.disabled = true;
        try {
            const ok = await submitTemizlik({
                odaId: Number(document.getElementById("temizlikOdaId").value),
                personelId: Number(document.getElementById("temizlikPersonelId").value),
                durum: document.getElementById("temizlikDurum").value,
                notlar: document.getElementById("temizlikNotlar").value.trim() || null
            });
            if (ok) {
                temizlikModal.hide();
            }
        } finally {
            btn.disabled = false;
        }
    });

    function openCheckInModal(rezId) {
        document.getElementById("checkInRezervasyonId").value = rezId || "";
        document.getElementById("checkInNotlar").value = "";
        checkInModal.show();
    }

    function openHizmetModal(konaklamaId) {
        document.getElementById("hizmetKonaklamaId").value = konaklamaId || "";
        document.getElementById("hizmetAdet").value = "1";
        hizmetModal.show();
    }

    function openCheckOutModal(konaklamaId) {
        document.getElementById("checkOutKonaklamaId").value = konaklamaId || "";
        document.getElementById("checkOutTutar").value = "";
        document.getElementById("checkOutAciklama").value = "";
        checkOutModal.show();
    }

    function openTemizlikModal(odaId, odaNo) {
        document.getElementById("temizlikOdaId").value = odaId;
        document.getElementById("temizlikOdaLabel").value = "Oda " + odaNo + " (ID: " + odaId + ")";
        document.getElementById("temizlikDurum").value = "TAMAMLANDI";
        document.getElementById("temizlikNotlar").value = "";
        temizlikModal.show();
    }

    function getDefaultKatGorevlisiId() {
        const select = document.getElementById("temizlikPersonelId");
        return select && select.value ? Number(select.value) : 5;
    }

    async function submitTemizlik(payload) {
        clearAlert(pageAlert);
        try {
            const res = await apiFetch("/api/resepsiyon/temizlik", {
                method: "POST",
                body: JSON.stringify(payload)
            });
            showAlert(
                pageAlert,
                "success",
                "Oda " +
                    res.odaNo +
                    " temizlik kaydı oluşturuldu (" +
                    res.durum +
                    "). Güncel oda durumu: " +
                    res.odaDurumu +
                    "."
            );
            await loadAllViews();
            return true;
        } catch (error) {
            showAlert(pageAlert, "danger", error.message, error.fieldErrors);
            return false;
        }
    }

    async function loadAllViews() {
        try {
            const [gunluk, odalar] = await Promise.all([
                apiFetch("/api/resepsiyon/gunluk-giris-cikis"),
                apiFetch("/api/resepsiyon/oda-durumlari")
            ]);
            gunlukList = Array.isArray(gunluk) ? gunluk : [];
            odaList = Array.isArray(odalar) ? odalar : [];
            updateKpis();
            renderGunlukList();
            renderOdaDurumlari();
        } catch (error) {
            showAlert(pageAlert, "danger", error.message, error.fieldErrors);
        }
    }

    async function loadManagerCatalogsIfAuthorized() {
        if (currentUser.rol !== "YONETICI") {
            return;
        }
        try {
            const [hizmetler, personeller] = await Promise.all([
                apiFetch("/api/yonetici/ek-hizmetler"),
                apiFetch("/api/yonetici/personel")
            ]);
            if (Array.isArray(hizmetler) && hizmetler.length > 0) {
                const aktifHizmetler = hizmetler.filter((h) => h.aktif !== false);
                if (aktifHizmetler.length > 0) {
                    const select = document.getElementById("hizmetEkHizmetId");
                    select.innerHTML = aktifHizmetler
                        .map(
                            (h) =>
                                "<option value=\"" +
                                h.id +
                                "\">" +
                                h.id +
                                " - " +
                                escapeHtml(h.hizmetAdi) +
                                " (" +
                                escapeHtml(formatCurrency(h.birimFiyat)) +
                                ")</option>"
                        )
                        .join("");
                }
            }
            if (Array.isArray(personeller) && personeller.length > 0) {
                const katGorevlileri = personeller.filter(
                    (p) => p.aktif !== false && p.gorev === "KAT_GOREVLISI"
                );
                const list = katGorevlileri.length > 0 ? katGorevlileri : personeller.filter((p) => p.aktif !== false);
                if (list.length > 0) {
                    const select = document.getElementById("temizlikPersonelId");
                    select.innerHTML = list
                        .map(
                            (p) =>
                                "<option value=\"" +
                                p.id +
                                "\">" +
                                p.id +
                                " - " +
                                escapeHtml(p.ad + " " + p.soyad) +
                                " (" +
                                escapeHtml(p.gorev) +
                                ")</option>"
                        )
                        .join("");
                }
            }
        } catch (err) {
            // Varsayilan katalog secenekleri korunur.
        }
    }

    function updateKpis() {
        const girisSayisi = gunlukList.filter((item) => item.islemTipi === "GIRIS").length;
        const cikisSayisi = gunlukList.filter((item) => item.islemTipi === "CIKIS").length;
        const bosSayisi = odaList.filter((o) => o.odaDurumu === "BOS").length;
        const doluTemizlikSayisi = odaList.filter(
            (o) => o.odaDurumu === "DOLU" || o.odaDurumu === "TEMIZLIKTE"
        ).length;

        kpiGiris.textContent = String(girisSayisi);
        kpiCikis.textContent = String(cikisSayisi);
        kpiBosOda.textContent = String(bosSayisi);
        kpiDoluTemizlik.textContent = String(doluTemizlikSayisi);
    }

    function formatOdaDurumLabel(durum) {
        if (durum === "BOS") {
            return "BOŞ";
        }
        if (durum === "TEMIZLIKTE") {
            return "TEMİZLİKTE";
        }
        return durum || "-";
    }

    function renderGunlukList() {
        if (gunlukList.length === 0) {
            gunlukBody.innerHTML =
                "<tr><td colspan=\"7\" class=\"text-center text-muted py-4\">Bugün için beklenen giriş veya çıkış bulunmuyor.</td></tr>";
            return;
        }

        gunlukBody.innerHTML = gunlukList
            .map((item) => {
                const islemClass = item.islemTipi === "CIKIS" ? "islem-CIKIS" : "islem-GIRIS";
                const islemLabel = item.islemTipi === "CIKIS" ? "ÇIKIŞ" : "GİRİŞ";
                const odaClass = "oda-" + (item.odaDurumu || "BOS");

                let konaklamaHtml = "<span class=\"text-muted small\">Henüz giriş yok</span>";
                if (item.konaklamaId) {
                    konaklamaHtml =
                        "<div class=\"small\"><strong>#" +
                        item.konaklamaId +
                        "</strong></div>" +
                        "<div class=\"text-muted small\">Giriş: " +
                        escapeHtml(formatDateTime(item.gercekGirisZamani)) +
                        "</div>" +
                        (item.gercekCikisZamani
                            ? "<div class=\"text-success small\">Çıkış: " +
                              escapeHtml(formatDateTime(item.gercekCikisZamani)) +
                              "</div>"
                            : "");
                }

                let actionHtml = "";
                if (!item.konaklamaId && item.rezervasyonDurumu === "ONAYLI") {
                    actionHtml =
                        "<button type=\"button\" class=\"btn btn-sm btn-otel-primary\" data-action=\"checkin\" data-rez-id=\"" +
                        item.rezervasyonId +
                        "\"><i class=\"bi bi-door-open me-1\"></i>Check-in</button>";
                } else if (item.konaklamaId && !item.gercekCikisZamani) {
                    actionHtml =
                        "<div class=\"d-flex justify-content-end gap-1 flex-wrap\">" +
                        "<button type=\"button\" class=\"btn btn-sm btn-otel-outline-gold-dark\" data-action=\"hizmet\" data-konaklama-id=\"" +
                        item.konaklamaId +
                        "\"><i class=\"bi bi-bag-plus me-1\"></i>Hizmet</button>" +
                        "<button type=\"button\" class=\"btn btn-sm btn-otel-gold\" data-action=\"checkout\" data-konaklama-id=\"" +
                        item.konaklamaId +
                        "\"><i class=\"bi bi-cash-coin me-1\"></i>Check-out</button>" +
                        "</div>";
                } else if (item.gercekCikisZamani) {
                    actionHtml = "<span class=\"badge rounded-pill text-bg-success\">Çıkış Yapıldı</span>";
                } else {
                    actionHtml =
                        "<span class=\"status-badge status-" +
                        escapeHtml(item.rezervasyonDurumu) +
                        "\">" +
                        escapeHtml(item.rezervasyonDurumu) +
                        "</span>";
                }

                return (
                    "<tr>" +
                    "<td class=\"fw-semibold\">#" +
                    item.rezervasyonId +
                    "</td>" +
                    "<td><span class=\"status-badge " +
                    islemClass +
                    "\">" +
                    escapeHtml(islemLabel) +
                    "</span></td>" +
                    "<td><div class=\"fw-semibold\">" +
                    escapeHtml(item.misafirAdSoyad) +
                    "</div><div class=\"text-muted small\">" +
                    escapeHtml(item.telefon || item.eposta || "-") +
                    "</div></td>" +
                    "<td><div class=\"fw-semibold\">Oda " +
                    escapeHtml(item.odaNo) +
                    " <span class=\"status-badge " +
                    odaClass +
                    " ms-1\">" +
                    escapeHtml(formatOdaDurumLabel(item.odaDurumu)) +
                    "</span></div><div class=\"text-muted small\">" +
                    escapeHtml(item.tipAdi) +
                    "</div></td>" +
                    "<td class=\"small\">" +
                    escapeHtml(formatDate(item.girisTarihi)) +
                    " - " +
                    escapeHtml(formatDate(item.cikisTarihi)) +
                    "</td>" +
                    "<td>" +
                    konaklamaHtml +
                    "</td>" +
                    "<td class=\"text-end\">" +
                    actionHtml +
                    "</td>" +
                    "</tr>"
                );
            })
            .join("");
    }

    function renderOdaDurumlari() {
        const filtered =
            activeOdaFilter === "TUMU"
                ? odaList
                : odaList.filter((oda) => oda.odaDurumu === activeOdaFilter);

        if (filtered.length === 0) {
            odaDurumlariBody.innerHTML =
                "<tr><td colspan=\"7\" class=\"text-center text-muted py-4\">Seçilen filtrede oda bulunamadı.</td></tr>";
            return;
        }

        odaDurumlariBody.innerHTML = filtered
            .map((oda) => {
                const odaClass = "oda-" + (oda.odaDurumu || "BOS");
                const temizlikBadge = oda.sonTemizlikDurumu
                    ? "<span class=\"status-badge temizlik-" +
                      escapeHtml(oda.sonTemizlikDurumu) +
                      "\">" +
                      escapeHtml(oda.sonTemizlikDurumu) +
                      "</span>"
                    : "<span class=\"text-muted small\">Kayıt yok</span>";

                const quickBtn =
                    oda.odaDurumu === "TEMIZLIKTE"
                        ? "<button type=\"button\" class=\"btn btn-sm btn-success me-1\" data-action=\"quick-clean\" data-oda-id=\"" +
                          oda.odaId +
                          "\" data-oda-no=\"" +
                          escapeHtml(oda.odaNo) +
                          "\"><i class=\"bi bi-check2-circle me-1\"></i>BOŞ Yap</button>"
                        : "";

                return (
                    "<tr>" +
                    "<td><div class=\"fw-bold\">Oda " +
                    escapeHtml(oda.odaNo) +
                    "</div><div class=\"text-muted small\">Kat " +
                    oda.kat +
                    "</div></td>" +
                    "<td><div>" +
                    escapeHtml(oda.tipAdi) +
                    "</div><div class=\"text-muted small\">" +
                    oda.kapasite +
                    " Kişi | " +
                    escapeHtml(formatCurrency(oda.temelFiyat)) +
                    "</div></td>" +
                    "<td><span class=\"status-badge " +
                    odaClass +
                    "\">" +
                    escapeHtml(formatOdaDurumLabel(oda.odaDurumu)) +
                    "</span></td>" +
                    "<td class=\"small\">" +
                    escapeHtml(formatDateTime(oda.sonTemizlikTarihi)) +
                    "</td>" +
                    "<td>" +
                    temizlikBadge +
                    "</td>" +
                    "<td class=\"small\"><div>" +
                    escapeHtml(oda.sonTemizleyenPersonel || "-") +
                    "</div><div class=\"text-muted\">" +
                    escapeHtml(oda.sonTemizlikNotu || "") +
                    "</div></td>" +
                    "<td class=\"text-end\">" +
                    quickBtn +
                    "<button type=\"button\" class=\"btn btn-sm btn-otel-outline-gold-dark\" data-action=\"temizlik-modal\" data-oda-id=\"" +
                    oda.odaId +
                    "\" data-oda-no=\"" +
                    escapeHtml(oda.odaNo) +
                    "\"><i class=\"bi bi-stars me-1\"></i>Temizlik Kaydı</button>" +
                    "</td>" +
                    "</tr>"
                );
            })
            .join("");
    }

    function renderCheckOutSummary(res) {
        const mailBadge = res.mailGonderildi
            ? "<span class=\"badge rounded-pill text-bg-success\">Gönderildi</span>"
            : "<span class=\"badge rounded-pill text-bg-secondary\">E-posta gönderilemedi</span>";

        checkOutSummaryBody.innerHTML =
            "<div class=\"col-6 col-md-3\"><div class=\"small text-muted\">Oda / Konaklama</div><div class=\"fw-bold\">Oda " +
            escapeHtml(res.odaNo) +
            " (#" +
            res.konaklamaId +
            ")</div></div>" +
            "<div class=\"col-6 col-md-3\"><div class=\"small text-muted\">Gece &amp; Oda Tutarı</div><div class=\"fw-bold\">" +
            res.geceSayisi +
            " Gece (" +
            escapeHtml(formatCurrency(res.odaTutari)) +
            ")</div></div>" +
            "<div class=\"col-6 col-md-3\"><div class=\"small text-muted\">Ek Hizmetler</div><div class=\"fw-bold\">" +
            escapeHtml(formatCurrency(res.ekHizmetTutari)) +
            "</div></div>" +
            "<div class=\"col-6 col-md-3\"><div class=\"small text-muted\">Toplam / Ödenen (" +
            escapeHtml(res.odemeTuru) +
            ")</div><div class=\"fw-bold text-success fs-5\">" +
            escapeHtml(formatCurrency(res.odenenTutar)) +
            "</div></div>" +
            "<div class=\"col-12 d-flex flex-wrap align-items-center justify-content-between gap-2 pt-2 border-top small\">" +
            "<span>Çıkış Zamanı: <strong>" +
            escapeHtml(formatDateTime(res.cikisZamani)) +
            "</strong></span>" +
            "<span>Fatura E-postası: " +
            mailBadge +
            "</span>" +
            "</div>";

        checkOutSummaryCard.classList.remove("d-none");
    }

    loadManagerCatalogsIfAuthorized();
    loadAllViews();
});
