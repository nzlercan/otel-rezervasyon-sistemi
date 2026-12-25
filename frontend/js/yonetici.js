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

    const currentUser = requireAuth(["YONETICI"]);
    if (!currentUser) {
        window.location.href = "login.html";
        return;
    }

    const AY_ISIMLERI = [
        "",
        "Ocak",
        "Şubat",
        "Mart",
        "Nisan",
        "Mayıs",
        "Haziran",
        "Temmuz",
        "Ağustos",
        "Eylül",
        "Ekim",
        "Kasım",
        "Aralık"
    ];

    const pageAlert = document.getElementById("pageAlert");
    document.getElementById("navUserName").textContent = currentUser.kullaniciAdi || "Yönetici";
    document.getElementById("navUserRole").textContent = currentUser.rol || "YONETICI";

    document.getElementById("logoutBtn").addEventListener("click", () => {
        clearSession();
        window.location.href = "login.html";
    });

    const odaTipiModal = new window.bootstrap.Modal(document.getElementById("odaTipiModal"));
    const odaModal = new window.bootstrap.Modal(document.getElementById("odaModal"));
    const sezonModal = new window.bootstrap.Modal(document.getElementById("sezonModal"));
    const personelModal = new window.bootstrap.Modal(document.getElementById("personelModal"));
    const ekHizmetModal = new window.bootstrap.Modal(document.getElementById("ekHizmetModal"));

    let odaTipleriList = [];
    let odalarList = [];
    let sezonList = [];
    let personelList = [];
    let ekHizmetList = [];

    let dolulukChartInstance = null;
    let gelirChartInstance = null;

    // -------------------------------------------------------------------------
    // Aylik Rapor & Chart.js
    // -------------------------------------------------------------------------

    document.getElementById("raporFilterForm").addEventListener("submit", (event) => {
        event.preventDefault();
        loadRaporlar();
    });

    async function loadRaporlar() {
        clearAlert(pageAlert);
        const yil = Number(document.getElementById("raporYil").value);
        const ay = Number(document.getElementById("raporAy").value);
        const aralik = Number(document.getElementById("raporAralik").value);

        const periods = buildReportPeriods(yil, ay, aralik);
        try {
            const [selectedReport, seriesReports] = await Promise.all([
                apiFetch("/api/yonetici/raporlar/aylik?yil=" + yil + "&ay=" + ay),
                Promise.all(
                    periods.map((p) =>
                        apiFetch("/api/yonetici/raporlar/aylik?yil=" + p.yil + "&ay=" + p.ay)
                    )
                )
            ]);
            renderRaporKpis(selectedReport);
            renderRaporCharts(seriesReports, yil, ay);
            renderRaporTable(seriesReports, yil, ay);
        } catch (error) {
            showAlert(pageAlert, "danger", error.message, error.fieldErrors);
        }
    }

    function buildReportPeriods(yil, ay, aralik) {
        const periods = [];
        if (aralik === 12) {
            for (let m = 1; m <= 12; m++) {
                periods.push({ yil, ay: m });
            }
            return periods;
        }
        for (let offset = aralik - 1; offset >= 0; offset--) {
            let targetAy = ay - offset;
            let targetYil = yil;
            while (targetAy <= 0) {
                targetAy += 12;
                targetYil -= 1;
            }
            periods.push({ yil: targetYil, ay: targetAy });
        }
        return periods;
    }

    function renderRaporKpis(rapor) {
        document.getElementById("raporKpiDoluluk").textContent =
            "%" + Number(rapor.dolulukOraniYuzde || 0).toFixed(2);
        document.getElementById("raporKpiDonem").textContent =
            AY_ISIMLERI[rapor.ay] + " " + rapor.yil;
        document.getElementById("raporKpiGelir").textContent = formatCurrency(rapor.toplamGelir);
        document.getElementById("raporKpiOdaGece").textContent =
            rapor.doluOdaGece + " / " + rapor.kapasiteOdaGece;
        document.getElementById("raporKpiGun").textContent =
            rapor.ayGunSayisi + " günlük dönem";
        document.getElementById("raporKpiRez").textContent =
            rapor.toplamRezervasyonSayisi + " / " + rapor.toplamOdaSayisi + " oda";
    }

    function renderRaporCharts(reports, selectedYil, selectedAy) {
        if (typeof window.Chart !== "function") {
            return;
        }
        const labels = reports.map((r) => AY_ISIMLERI[r.ay] + " " + r.yil);
        const dolulukValues = reports.map((r) => Number(r.dolulukOraniYuzde || 0));
        const gelirValues = reports.map((r) => Number(r.toplamGelir || 0));

        const highlightBg = reports.map((r) =>
            r.yil === selectedYil && r.ay === selectedAy
                ? "rgba(201, 162, 94, 0.92)"
                : "rgba(15, 23, 42, 0.86)"
        );
        const highlightBorder = reports.map((r) =>
            r.yil === selectedYil && r.ay === selectedAy ? "#c9a25e" : "#0f172a"
        );

        const dolulukCtx = document.getElementById("dolulukChart").getContext("2d");
        if (dolulukChartInstance) {
            dolulukChartInstance.destroy();
        }
        dolulukChartInstance = new window.Chart(dolulukCtx, {
            type: "line",
            data: {
                labels,
                datasets: [
                    {
                        label: "Doluluk Oranı (%)",
                        data: dolulukValues,
                        borderColor: "#0f172a",
                        backgroundColor: "rgba(201, 162, 94, 0.2)",
                        pointBackgroundColor: highlightBorder,
                        pointBorderColor: "#c9a25e",
                        pointRadius: 5,
                        pointHoverRadius: 7,
                        borderWidth: 2.5,
                        tension: 0.28,
                        fill: true
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                scales: {
                    x: {
                        grid: {
                            color: "rgba(233, 228, 217, 0.6)"
                        }
                    },
                    y: {
                        beginAtZero: true,
                        suggestedMax: 100,
                        grid: {
                            color: "rgba(233, 228, 217, 0.8)"
                        },
                        ticks: {
                            callback: (val) => "%" + val
                        }
                    }
                }
            }
        });

        const gelirCtx = document.getElementById("gelirChart").getContext("2d");
        if (gelirChartInstance) {
            gelirChartInstance.destroy();
        }
        gelirChartInstance = new window.Chart(gelirCtx, {
            type: "bar",
            data: {
                labels,
                datasets: [
                    {
                        label: "Toplam Gelir (TL)",
                        data: gelirValues,
                        backgroundColor: highlightBg,
                        borderColor: highlightBorder,
                        borderWidth: 1,
                        borderRadius: 8
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                scales: {
                    x: {
                        grid: {
                            display: false
                        }
                    },
                    y: {
                        beginAtZero: true,
                        grid: {
                            color: "rgba(233, 228, 217, 0.8)"
                        }
                    }
                },
                plugins: {
                    tooltip: {
                        callbacks: {
                            label: (ctx) => formatCurrency(ctx.parsed.y)
                        }
                    }
                }
            }
        });
    }

    function renderRaporTable(reports, selectedYil, selectedAy) {
        const tbody = document.getElementById("raporTabloBody");
        tbody.innerHTML = reports
            .map((r) => {
                const isSelected = r.yil === selectedYil && r.ay === selectedAy;
                return (
                    "<tr class=\"" +
                    (isSelected ? "table-warning fw-semibold" : "") +
                    "\">" +
                    "<td>" +
                    escapeHtml(AY_ISIMLERI[r.ay] + " " + r.yil) +
                    "</td>" +
                    "<td>" +
                    r.toplamOdaSayisi +
                    "</td>" +
                    "<td>" +
                    r.ayGunSayisi +
                    "</td>" +
                    "<td>" +
                    r.kapasiteOdaGece +
                    "</td>" +
                    "<td>" +
                    r.doluOdaGece +
                    "</td>" +
                    "<td>%" +
                    Number(r.dolulukOraniYuzde || 0).toFixed(2) +
                    "</td>" +
                    "<td>" +
                    r.toplamRezervasyonSayisi +
                    "</td>" +
                    "<td class=\"text-end\">" +
                    escapeHtml(formatCurrency(r.toplamGelir)) +
                    "</td>" +
                    "</tr>"
                );
            })
            .join("");
    }

    // -------------------------------------------------------------------------
    // Oda Tipleri CRUD
    // -------------------------------------------------------------------------

    async function loadOdaTipleri() {
        odaTipleriList = (await apiFetch("/api/yonetici/oda-tipleri")) || [];
        renderOdaTipleri();
        syncOdaTipiDropdowns();
    }

    function syncOdaTipiDropdowns() {
        const optionsHtml = odaTipleriList
            .map(
                (t) =>
                    "<option value=\"" +
                    t.id +
                    "\">" +
                    t.id +
                    " - " +
                    escapeHtml(t.tipAdi) +
                    " (" +
                    escapeHtml(formatCurrency(t.temelFiyat)) +
                    ")</option>"
            )
            .join("");
        document.getElementById("odaOdaTipiId").innerHTML = optionsHtml;
        document.getElementById("sezonOdaTipiId").innerHTML = optionsHtml;
    }

    function renderOdaTipleri() {
        const tbody = document.getElementById("odaTipleriBody");
        if (odaTipleriList.length === 0) {
            tbody.innerHTML =
                "<tr><td colspan=\"6\" class=\"text-center text-muted py-4\">Oda tipi kaydı bulunamadı.</td></tr>";
            return;
        }
        tbody.innerHTML = odaTipleriList
            .map(
                (item) =>
                    "<tr>" +
                    "<td class=\"fw-semibold\">#" +
                    item.id +
                    "</td>" +
                    "<td class=\"fw-semibold\">" +
                    escapeHtml(item.tipAdi) +
                    "</td>" +
                    "<td>" +
                    item.kapasite +
                    " Kişi</td>" +
                    "<td>" +
                    escapeHtml(formatCurrency(item.temelFiyat)) +
                    "</td>" +
                    "<td class=\"small text-muted\">" +
                    escapeHtml(item.aciklama || "-") +
                    "</td>" +
                    "<td class=\"text-end\">" +
                    actionButtonsHtml("oda-tipi", item.id) +
                    "</td>" +
                    "</tr>"
            )
            .join("");
    }

    document.getElementById("yeniOdaTipiBtn").addEventListener("click", () => {
        document.getElementById("odaTipiModalTitle").textContent = "Yeni Oda Tipi";
        document.getElementById("odaTipiId").value = "";
        document.getElementById("odaTipiForm").reset();
        odaTipiModal.show();
    });

    document.getElementById("odaTipleriBody").addEventListener("click", async (event) => {
        const btn = event.target.closest("button[data-entity='oda-tipi']");
        if (!btn) {
            return;
        }
        const id = Number(btn.getAttribute("data-id"));
        const action = btn.getAttribute("data-action");
        const item = odaTipleriList.find((t) => t.id === id);

        if (action === "edit" && item) {
            document.getElementById("odaTipiModalTitle").textContent = "Oda Tipi Güncelle (#" + id + ")";
            document.getElementById("odaTipiId").value = String(item.id);
            document.getElementById("odaTipiAdi").value = item.tipAdi || "";
            document.getElementById("odaTipiKapasite").value = item.kapasite;
            document.getElementById("odaTipiFiyat").value = item.temelFiyat;
            document.getElementById("odaTipiAciklama").value = item.aciklama || "";
            odaTipiModal.show();
        } else if (action === "delete") {
            await handleDelete("/api/yonetici/oda-tipleri/" + id, "Oda tipi silindi.", async () => {
                await loadOdaTipleri();
                await loadOdalar();
                await loadSezonFiyatlari();
            });
        }
    });

    document.getElementById("odaTipiForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const id = document.getElementById("odaTipiId").value;
        const payload = {
            tipAdi: document.getElementById("odaTipiAdi").value.trim(),
            kapasite: Number(document.getElementById("odaTipiKapasite").value),
            temelFiyat: Number(document.getElementById("odaTipiFiyat").value),
            aciklama: document.getElementById("odaTipiAciklama").value.trim() || null
        };
        await saveCrudEntity(
            id ? "/api/yonetici/oda-tipleri/" + id : "/api/yonetici/oda-tipleri",
            id ? "PUT" : "POST",
            payload,
            odaTipiModal,
            id ? "Oda tipi güncellendi." : "Oda tipi oluşturuldu.",
            async () => {
                await loadOdaTipleri();
                await loadOdalar();
                await loadSezonFiyatlari();
            }
        );
    });

    // -------------------------------------------------------------------------
    // Odalar CRUD
    // -------------------------------------------------------------------------

    async function loadOdalar() {
        odalarList = (await apiFetch("/api/yonetici/odalar")) || [];
        renderOdalar();
    }

    function renderOdalar() {
        const tbody = document.getElementById("odalarBody");
        if (odalarList.length === 0) {
            tbody.innerHTML =
                "<tr><td colspan=\"7\" class=\"text-center text-muted py-4\">Oda kaydı bulunamadı.</td></tr>";
            return;
        }
        tbody.innerHTML = odalarList
            .map(
                (item) => {
                    const durumLabel = item.durum === "BOS"
                        ? "BOŞ"
                        : item.durum === "TEMIZLIKTE"
                        ? "TEMİZLİKTE"
                        : item.durum;
                    return (
                        "<tr>" +
                        "<td class=\"fw-semibold\">#" +
                        item.id +
                        "</td>" +
                        "<td class=\"fw-bold\">Oda " +
                        escapeHtml(item.odaNo) +
                        "</td>" +
                        "<td>Kat " +
                        item.kat +
                        "</td>" +
                        "<td>" +
                        escapeHtml(item.tipAdi) +
                        "</td>" +
                        "<td>" +
                        item.kapasite +
                        " Kişi | " +
                        escapeHtml(formatCurrency(item.temelFiyat)) +
                        "</td>" +
                        "<td><span class=\"status-badge oda-" +
                        escapeHtml(item.durum) +
                        "\">" +
                        escapeHtml(durumLabel) +
                        "</span></td>" +
                        "<td class=\"text-end\">" +
                        actionButtonsHtml("oda", item.id) +
                        "</td>" +
                        "</tr>"
                    );
                }
            )
            .join("");
    }

    document.getElementById("yeniOdaBtn").addEventListener("click", () => {
        document.getElementById("odaModalTitle").textContent = "Yeni Oda";
        document.getElementById("odaId").value = "";
        document.getElementById("odaForm").reset();
        document.getElementById("odaDurum").value = "BOS";
        odaModal.show();
    });

    document.getElementById("odalarBody").addEventListener("click", async (event) => {
        const btn = event.target.closest("button[data-entity='oda']");
        if (!btn) {
            return;
        }
        const id = Number(btn.getAttribute("data-id"));
        const action = btn.getAttribute("data-action");
        const item = odalarList.find((o) => o.id === id);

        if (action === "edit" && item) {
            document.getElementById("odaModalTitle").textContent = "Oda Güncelle (#" + id + ")";
            document.getElementById("odaId").value = String(item.id);
            document.getElementById("odaNo").value = item.odaNo || "";
            document.getElementById("odaKat").value = item.kat;
            document.getElementById("odaOdaTipiId").value = String(item.odaTipiId);
            document.getElementById("odaDurum").value = item.durum || "BOS";
            odaModal.show();
        } else if (action === "delete") {
            await handleDelete("/api/yonetici/odalar/" + id, "Oda silindi.", loadOdalar);
        }
    });

    document.getElementById("odaForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const id = document.getElementById("odaId").value;
        const payload = {
            odaNo: document.getElementById("odaNo").value.trim(),
            kat: Number(document.getElementById("odaKat").value),
            odaTipiId: Number(document.getElementById("odaOdaTipiId").value),
            durum: document.getElementById("odaDurum").value
        };
        await saveCrudEntity(
            id ? "/api/yonetici/odalar/" + id : "/api/yonetici/odalar",
            id ? "PUT" : "POST",
            payload,
            odaModal,
            id ? "Oda güncellendi." : "Oda oluşturuldu.",
            loadOdalar
        );
    });

    // -------------------------------------------------------------------------
    // Sezon Fiyatlari CRUD
    // -------------------------------------------------------------------------

    async function loadSezonFiyatlari() {
        sezonList = (await apiFetch("/api/yonetici/sezon-fiyatlari")) || [];
        renderSezonFiyatlari();
    }

    function renderSezonFiyatlari() {
        const tbody = document.getElementById("sezonBody");
        if (sezonList.length === 0) {
            tbody.innerHTML =
                "<tr><td colspan=\"7\" class=\"text-center text-muted py-4\">Sezon fiyatı bulunamadı.</td></tr>";
            return;
        }
        tbody.innerHTML = sezonList
            .map(
                (item) =>
                    "<tr>" +
                    "<td class=\"fw-semibold\">#" +
                    item.id +
                    "</td>" +
                    "<td class=\"fw-semibold\">" +
                    escapeHtml(item.sezonAdi) +
                    "</td>" +
                    "<td>" +
                    escapeHtml(item.tipAdi) +
                    "</td>" +
                    "<td>" +
                    escapeHtml(formatDate(item.baslangicTarihi)) +
                    "</td>" +
                    "<td>" +
                    escapeHtml(formatDate(item.bitisTarihi)) +
                    "</td>" +
                    "<td>" +
                    escapeHtml(formatCurrency(item.gecelikFiyat)) +
                    "</td>" +
                    "<td class=\"text-end\">" +
                    actionButtonsHtml("sezon", item.id) +
                    "</td>" +
                    "</tr>"
            )
            .join("");
    }

    document.getElementById("yeniSezonBtn").addEventListener("click", () => {
        document.getElementById("sezonModalTitle").textContent = "Yeni Sezon Fiyatı";
        document.getElementById("sezonId").value = "";
        document.getElementById("sezonForm").reset();
        sezonModal.show();
    });

    document.getElementById("sezonBody").addEventListener("click", async (event) => {
        const btn = event.target.closest("button[data-entity='sezon']");
        if (!btn) {
            return;
        }
        const id = Number(btn.getAttribute("data-id"));
        const action = btn.getAttribute("data-action");
        const item = sezonList.find((s) => s.id === id);

        if (action === "edit" && item) {
            document.getElementById("sezonModalTitle").textContent = "Sezon Fiyatı Güncelle (#" + id + ")";
            document.getElementById("sezonId").value = String(item.id);
            document.getElementById("sezonOdaTipiId").value = String(item.odaTipiId);
            document.getElementById("sezonAdi").value = item.sezonAdi || "";
            document.getElementById("sezonBaslangic").value = item.baslangicTarihi || "";
            document.getElementById("sezonBitis").value = item.bitisTarihi || "";
            document.getElementById("sezonFiyat").value = item.gecelikFiyat;
            sezonModal.show();
        } else if (action === "delete") {
            await handleDelete("/api/yonetici/sezon-fiyatlari/" + id, "Sezon fiyatı silindi.", loadSezonFiyatlari);
        }
    });

    document.getElementById("sezonForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const id = document.getElementById("sezonId").value;
        const payload = {
            odaTipiId: Number(document.getElementById("sezonOdaTipiId").value),
            sezonAdi: document.getElementById("sezonAdi").value.trim(),
            baslangicTarihi: document.getElementById("sezonBaslangic").value,
            bitisTarihi: document.getElementById("sezonBitis").value,
            gecelikFiyat: Number(document.getElementById("sezonFiyat").value)
        };
        await saveCrudEntity(
            id ? "/api/yonetici/sezon-fiyatlari/" + id : "/api/yonetici/sezon-fiyatlari",
            id ? "PUT" : "POST",
            payload,
            sezonModal,
            id ? "Sezon fiyatı güncellendi." : "Sezon fiyatı oluşturuldu.",
            loadSezonFiyatlari
        );
    });

    // -------------------------------------------------------------------------
    // Personel CRUD
    // -------------------------------------------------------------------------

    async function loadPersonel() {
        personelList = (await apiFetch("/api/yonetici/personel")) || [];
        renderPersonel();
    }

    function renderPersonel() {
        const tbody = document.getElementById("personelBody");
        if (personelList.length === 0) {
            tbody.innerHTML =
                "<tr><td colspan=\"8\" class=\"text-center text-muted py-4\">Personel kaydı bulunamadı.</td></tr>";
            return;
        }
        tbody.innerHTML = personelList
            .map((item) => {
                const aktifBadge = item.aktif
                    ? "<span class=\"badge text-bg-success\">Aktif</span>"
                    : "<span class=\"badge text-bg-secondary\">Pasif</span>";
                return (
                    "<tr>" +
                    "<td class=\"fw-semibold\">#" +
                    item.id +
                    "</td>" +
                    "<td class=\"fw-semibold\">" +
                    escapeHtml(item.ad + " " + item.soyad) +
                    "</td>" +
                    "<td><span class=\"badge room-type-pill\">" +
                    escapeHtml(item.gorev) +
                    "</span></td>" +
                    "<td class=\"small\">" +
                    escapeHtml(item.telefon || "-") +
                    "</td>" +
                    "<td class=\"small\">" +
                    escapeHtml(item.eposta) +
                    "</td>" +
                    "<td class=\"small\">" +
                    escapeHtml(formatDate(item.iseGirisTarihi)) +
                    "</td>" +
                    "<td>" +
                    aktifBadge +
                    "</td>" +
                    "<td class=\"text-end\">" +
                    actionButtonsHtml("personel", item.id) +
                    "</td>" +
                    "</tr>"
                );
            })
            .join("");
    }

    document.getElementById("yeniPersonelBtn").addEventListener("click", () => {
        document.getElementById("personelModalTitle").textContent = "Yeni Personel";
        document.getElementById("personelId").value = "";
        document.getElementById("personelForm").reset();
        document.getElementById("personelIseGiris").value = formatLocalDateInput(new Date());
        document.getElementById("personelAktif").checked = true;
        personelModal.show();
    });

    document.getElementById("personelBody").addEventListener("click", async (event) => {
        const btn = event.target.closest("button[data-entity='personel']");
        if (!btn) {
            return;
        }
        const id = Number(btn.getAttribute("data-id"));
        const action = btn.getAttribute("data-action");
        const item = personelList.find((p) => p.id === id);

        if (action === "edit" && item) {
            document.getElementById("personelModalTitle").textContent = "Personel Güncelle (#" + id + ")";
            document.getElementById("personelId").value = String(item.id);
            document.getElementById("personelAd").value = item.ad || "";
            document.getElementById("personelSoyad").value = item.soyad || "";
            document.getElementById("personelGorev").value = item.gorev || "RESEPSIYON";
            document.getElementById("personelTelefon").value = item.telefon || "";
            document.getElementById("personelEposta").value = item.eposta || "";
            document.getElementById("personelIseGiris").value = item.iseGirisTarihi || "";
            document.getElementById("personelAktif").checked = item.aktif !== false;
            personelModal.show();
        } else if (action === "delete") {
            await handleDelete("/api/yonetici/personel/" + id, "Personel kaydı silindi.", loadPersonel);
        }
    });

    document.getElementById("personelForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const id = document.getElementById("personelId").value;
        const payload = {
            ad: document.getElementById("personelAd").value.trim(),
            soyad: document.getElementById("personelSoyad").value.trim(),
            gorev: document.getElementById("personelGorev").value,
            telefon: document.getElementById("personelTelefon").value.trim() || null,
            eposta: document.getElementById("personelEposta").value.trim(),
            iseGirisTarihi: document.getElementById("personelIseGiris").value,
            aktif: document.getElementById("personelAktif").checked
        };
        await saveCrudEntity(
            id ? "/api/yonetici/personel/" + id : "/api/yonetici/personel",
            id ? "PUT" : "POST",
            payload,
            personelModal,
            id ? "Personel güncellendi." : "Personel oluşturuldu.",
            loadPersonel
        );
    });

    // -------------------------------------------------------------------------
    // Ek Hizmetler CRUD
    // -------------------------------------------------------------------------

    async function loadEkHizmetler() {
        ekHizmetList = (await apiFetch("/api/yonetici/ek-hizmetler")) || [];
        renderEkHizmetler();
    }

    function renderEkHizmetler() {
        const tbody = document.getElementById("hizmetlerBody");
        if (ekHizmetList.length === 0) {
            tbody.innerHTML =
                "<tr><td colspan=\"6\" class=\"text-center text-muted py-4\">Ek hizmet kaydı bulunamadı.</td></tr>";
            return;
        }
        tbody.innerHTML = ekHizmetList
            .map((item) => {
                const aktifBadge = item.aktif
                    ? "<span class=\"badge text-bg-success\">Aktif</span>"
                    : "<span class=\"badge text-bg-secondary\">Pasif</span>";
                return (
                    "<tr>" +
                    "<td class=\"fw-semibold\">#" +
                    item.id +
                    "</td>" +
                    "<td class=\"fw-semibold\">" +
                    escapeHtml(item.hizmetAdi) +
                    "</td>" +
                    "<td>" +
                    escapeHtml(formatCurrency(item.birimFiyat)) +
                    "</td>" +
                    "<td class=\"small text-muted\">" +
                    escapeHtml(item.aciklama || "-") +
                    "</td>" +
                    "<td>" +
                    aktifBadge +
                    "</td>" +
                    "<td class=\"text-end\">" +
                    actionButtonsHtml("hizmet", item.id) +
                    "</td>" +
                    "</tr>"
                );
            })
            .join("");
    }

    document.getElementById("yeniHizmetBtn").addEventListener("click", () => {
        document.getElementById("ekHizmetModalTitle").textContent = "Yeni Ek Hizmet";
        document.getElementById("ekHizmetId").value = "";
        document.getElementById("ekHizmetForm").reset();
        document.getElementById("ekHizmetAktif").checked = true;
        ekHizmetModal.show();
    });

    document.getElementById("hizmetlerBody").addEventListener("click", async (event) => {
        const btn = event.target.closest("button[data-entity='hizmet']");
        if (!btn) {
            return;
        }
        const id = Number(btn.getAttribute("data-id"));
        const action = btn.getAttribute("data-action");
        const item = ekHizmetList.find((h) => h.id === id);

        if (action === "edit" && item) {
            document.getElementById("ekHizmetModalTitle").textContent = "Ek Hizmet Güncelle (#" + id + ")";
            document.getElementById("ekHizmetId").value = String(item.id);
            document.getElementById("ekHizmetAdi").value = item.hizmetAdi || "";
            document.getElementById("ekHizmetFiyat").value = item.birimFiyat;
            document.getElementById("ekHizmetAciklama").value = item.aciklama || "";
            document.getElementById("ekHizmetAktif").checked = item.aktif !== false;
            ekHizmetModal.show();
        } else if (action === "delete") {
            await handleDelete("/api/yonetici/ek-hizmetler/" + id, "Ek hizmet silindi.", loadEkHizmetler);
        }
    });

    document.getElementById("ekHizmetForm").addEventListener("submit", async (event) => {
        event.preventDefault();
        const id = document.getElementById("ekHizmetId").value;
        const payload = {
            hizmetAdi: document.getElementById("ekHizmetAdi").value.trim(),
            birimFiyat: Number(document.getElementById("ekHizmetFiyat").value),
            aciklama: document.getElementById("ekHizmetAciklama").value.trim() || null,
            aktif: document.getElementById("ekHizmetAktif").checked
        };
        await saveCrudEntity(
            id ? "/api/yonetici/ek-hizmetler/" + id : "/api/yonetici/ek-hizmetler",
            id ? "PUT" : "POST",
            payload,
            ekHizmetModal,
            id ? "Ek hizmet güncellendi." : "Ek hizmet oluşturuldu.",
            loadEkHizmetler
        );
    });

    // -------------------------------------------------------------------------
    // Ortak CRUD Yardimcilari
    // -------------------------------------------------------------------------

    function actionButtonsHtml(entity, id) {
        return (
            "<button type=\"button\" class=\"btn btn-sm btn-outline-primary me-1\" data-entity=\"" +
            entity +
            "\" data-action=\"edit\" data-id=\"" +
            id +
            "\"><i class=\"bi bi-pencil\"></i></button>" +
            "<button type=\"button\" class=\"btn btn-sm btn-outline-danger\" data-entity=\"" +
            entity +
            "\" data-action=\"delete\" data-id=\"" +
            id +
            "\"><i class=\"bi bi-trash\"></i></button>"
        );
    }

    async function saveCrudEntity(endpoint, method, payload, modalInstance, successMessage, reloadFn) {
        clearAlert(pageAlert);
        try {
            await apiFetch(endpoint, {
                method,
                body: JSON.stringify(payload)
            });
            modalInstance.hide();
            showAlert(pageAlert, "success", successMessage);
            await reloadFn();
        } catch (error) {
            showAlert(pageAlert, "danger", error.message, error.fieldErrors);
        }
    }

    async function handleDelete(endpoint, successMessage, reloadFn) {
        if (!window.confirm("Bu kaydı kalıcı olarak silmek istediğinize emin misiniz?")) {
            return;
        }
        clearAlert(pageAlert);
        try {
            await apiFetch(endpoint, { method: "DELETE" });
            showAlert(pageAlert, "success", successMessage);
            await reloadFn();
        } catch (error) {
            showAlert(pageAlert, "danger", error.message, error.fieldErrors);
        }
    }

    async function initDashboard() {
        try {
            await Promise.all([
                loadRaporlar(),
                loadOdaTipleri(),
                loadOdalar(),
                loadSezonFiyatlari(),
                loadPersonel(),
                loadEkHizmetler()
            ]);
        } catch (error) {
            showAlert(pageAlert, "danger", error.message, error.fieldErrors);
        }
    }

    initDashboard();
});
