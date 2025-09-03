// Minimal interactions: year in footer, delete modal, export simulation
(function () {
  const yearEl = document.getElementById('year');
  if (yearEl) yearEl.textContent = new Date().getFullYear();

  let rowToDelete = null;
  const deleteModalEl = document.getElementById('confirmDeleteModal');
  const deleteModal = deleteModalEl ? new bootstrap.Modal(deleteModalEl) : null;
  const confirmBtn = document.getElementById('btnConfirmDelete');

  document.addEventListener('click', function (e) {
    const target = e.target;
    if (target && target.classList && target.classList.contains('btn-delete')) {
      // find row
      const tr = target.closest('tr');
      rowToDelete = tr;
      if (deleteModal) deleteModal.show();
    }
  });

  if (confirmBtn) {
    confirmBtn.addEventListener('click', function () {
      if (rowToDelete) {
        rowToDelete.remove();
        rowToDelete = null;
      }
      if (deleteModal) deleteModal.hide();
    });
  }

  // Export simulation for reports page
  function tableToCSV(table) {
    const rows = Array.from(table.querySelectorAll('tr'));
    return rows
      .map(r => Array.from(r.querySelectorAll('th,td'))
        .map(c => '"' + (c.innerText || '').replace(/"/g, '""') + '"')
        .join(','))
      .join('\n');
  }

  function download(filename, content, type) {
    const blob = new Blob([content], { type });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    URL.revokeObjectURL(url);
    a.remove();
  }

  const btnCSV = document.getElementById('btnExportCSV');
  const btnPDF = document.getElementById('btnExportPDF');
  const reportTable = document.getElementById('reportTable');

  if (btnCSV && reportTable) {
    btnCSV.addEventListener('click', function () {
      const csv = tableToCSV(reportTable);
      download('reporte_tickets.csv', csv, 'text/csv');
    });
  }

  if (btnPDF) {
    btnPDF.addEventListener('click', function () {
      alert('Exportación a PDF simulada. ( Pendiente -Integrar librería)');
    });
  }
})();

