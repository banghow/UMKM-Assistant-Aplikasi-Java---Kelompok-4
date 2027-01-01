(function () {
  var THEME_KEY = 'umkm_pbo_theme_v2';

  function applyTheme(theme) {
    document.documentElement.setAttribute('data-theme', theme);
    try {
      localStorage.setItem(THEME_KEY, theme);
    } catch (e) {}
    var btn = document.getElementById('themeToggle');
    if (btn) {
      btn.textContent = theme === 'dark' ? 'Mode Terang' : 'Mode Gelap';
    }
  }

  function formatRupiah(angka) {
    var val = Math.round(angka || 0);
    var prefix = val < 0 ? '-Rp ' : 'Rp ';
    return prefix + Math.abs(val).toLocaleString('id-ID');
  }

  function setupSidebar() {
    var sidebar = document.getElementById('appSidebar');
    var backdrop = document.getElementById('sidebarBackdrop');
    var toggle = document.getElementById('sidebarToggle');
    if (!sidebar || !toggle) {
      return;
    }
    function closeNav() {
      sidebar.classList.remove('open');
      if (backdrop) {
        backdrop.classList.remove('open');
      }
    }
    toggle.addEventListener('click', function () {
      sidebar.classList.toggle('open');
      if (backdrop) {
        backdrop.classList.toggle('open');
      }
    });
    if (backdrop) {
      backdrop.addEventListener('click', closeNav);
    }
  }

  function setupKasirPos() {
    // Live filter produk di halaman Kasir (client-side tanpa reload)
    var searchInput = document.getElementById('kasirSearch');
    var filterButtons = document.querySelectorAll('.filter-pill-btn[data-stok-filter]');
    var cards = document.querySelectorAll('.pos-item-card');
    var emptyNotice = document.getElementById('kasirFilterEmpty');
    var activeFilter = 'semua';

    function applyFilter() {
      if (!cards.length) {
        return;
      }
      var query = searchInput ? searchInput.value.trim().toLowerCase() : '';
      var visible = 0;
      cards.forEach(function (card) {
        var name = (card.getAttribute('data-name') || '').toLowerCase();
        var kondisi = card.getAttribute('data-kondisi') || '';
        var matchQuery = !query || name.indexOf(query) !== -1;
        var matchKondisi = activeFilter === 'semua'
          || (activeFilter === 'tersedia' && kondisi !== 'Habis')
          || (activeFilter === 'menipis' && kondisi === 'Menipis');
        var show = matchQuery && matchKondisi;
        card.style.display = show ? '' : 'none';
        if (show) {
          visible++;
        }
      });
      if (emptyNotice) {
        emptyNotice.style.display = visible === 0 ? 'block' : 'none';
      }
    }

    if (searchInput) {
      searchInput.addEventListener('input', applyFilter);
    }
    filterButtons.forEach(function (btn) {
      btn.addEventListener('click', function () {
        filterButtons.forEach(function (b) { b.classList.remove('active'); });
        btn.classList.add('active');
        activeFilter = btn.getAttribute('data-stok-filter') || 'semua';
        applyFilter();
      });
    });

    // Stepper + / - pada kartu menu kasir dan keranjang
    document.querySelectorAll('.qty-stepper').forEach(function (wrap) {
      var input = wrap.querySelector('input[type="number"]');
      var decBtn = wrap.querySelector('[data-step="-1"]');
      var incBtn = wrap.querySelector('[data-step="1"]');
      if (!input) {
        return;
      }
      if (decBtn) {
        decBtn.addEventListener('click', function () {
          var min = parseInt(input.getAttribute('min') || '1', 10);
          var cur = parseInt(input.value || String(min), 10);
          input.value = Math.max(min, cur - 1);
        });
      }
      if (incBtn) {
        incBtn.addEventListener('click', function () {
          var cur = parseInt(input.value || '1', 10);
          input.value = cur + 1;
        });
      }
    });

    // Kalkulator kembalian cepat untuk kasir
    var cashInput = document.getElementById('uangDiterima');
    var changeText = document.getElementById('kembalianTeks');
    var totalEl = document.getElementById('totalTagihanVal');
    if (cashInput && changeText && totalEl) {
      var totalBill = parseFloat(totalEl.getAttribute('data-total') || '0');
      function updateChange() {
        var raw = cashInput.value.trim();
        if (!raw) {
          changeText.textContent = '-';
          changeText.className = 'fw-bold num text-secondary-ink';
          return;
        }
        var paid = parseFloat(raw);
        if (isNaN(paid)) {
          changeText.textContent = '-';
          return;
        }
        var diff = paid - totalBill;
        if (diff < 0) {
          changeText.textContent = 'Kurang ' + formatRupiah(Math.abs(diff));
          changeText.className = 'fw-bold num';
          changeText.style.color = 'var(--bad-text)';
        } else {
          changeText.textContent = formatRupiah(diff);
          changeText.className = 'fw-bold num';
          changeText.style.color = 'var(--ok-text)';
        }
      }
      cashInput.addEventListener('input', updateChange);
      document.querySelectorAll('.cash-chip[data-nominal]').forEach(function (chip) {
        chip.addEventListener('click', function () {
          var nom = chip.getAttribute('data-nominal');
          cashInput.value = nom === 'pas' ? Math.round(totalBill) : nom;
          updateChange();
        });
      });
    }
  }

  document.addEventListener('DOMContentLoaded', function () {
    var saved = 'light';
    try {
      saved = localStorage.getItem(THEME_KEY) || 'light';
    } catch (e) {}
    applyTheme(saved);

    var toggleBtn = document.getElementById('themeToggle');
    if (toggleBtn) {
      toggleBtn.addEventListener('click', function () {
        var cur = document.documentElement.getAttribute('data-theme') || 'light';
        applyTheme(cur === 'dark' ? 'light' : 'dark');
      });
    }

    var dateBadge = document.getElementById('topbarDate');
    if (dateBadge) {
      try {
        dateBadge.textContent = new Date().toLocaleDateString('id-ID', {
          weekday: 'short',
          day: 'numeric',
          month: 'short',
          year: 'numeric'
        });
      } catch (e) {}
    }

    var demoRows = document.querySelectorAll('.demo-accounts tbody tr[data-u]');
    demoRows.forEach(function (row) {
      row.addEventListener('click', function () {
        var uInput = document.getElementById('namaPengguna');
        var pInput = document.getElementById('kataSandi');
        if (uInput && pInput) {
          uInput.value = row.getAttribute('data-u') || '';
          pInput.value = row.getAttribute('data-p') || '';
          uInput.focus();
        }
      });
    });

    setupSidebar();
    setupKasirPos();
  });
})();
