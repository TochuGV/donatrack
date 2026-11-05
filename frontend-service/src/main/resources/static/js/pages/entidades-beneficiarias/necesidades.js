function abrirModalNecesidad() {
    document.getElementById('modal-nueva-necesidad').style.display = 'flex';
  }

  function cerrarModalNecesidad() {
    document.getElementById('modal-nueva-necesidad').style.display = 'none';
  }

  function togglePeriodo() {
    const tipo = document.getElementById('nec-tipo').value;
    const selectPeriodo = document.getElementById('nec-periodo');

    if (tipo === 'PERIODICA') {
      selectPeriodo.disabled = false;
      selectPeriodo.required = true;
      selectPeriodo.style.backgroundColor = 'var(--bg-input)';
      if(selectPeriodo.value === '') selectPeriodo.value = 'MENSUAL'; // Default por comodidad
    } else {
      selectPeriodo.disabled = true;
      selectPeriodo.required = false;
      selectPeriodo.value = '';
      selectPeriodo.style.backgroundColor = 'var(--bg-disabled)'; // Asume que tienes un color disabled, o 'rgba(255,255,255,0.1)'
    }
  }
window.abrirModalNecesidad = abrirModalNecesidad;
window.cerrarModalNecesidad = cerrarModalNecesidad;
window.togglePeriodo = togglePeriodo;
