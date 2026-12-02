// Linhas opcionais exigem todos os dados quando algum campo foi informado.
const equipamentos = document.getElementById('equipamentos');
const adicionar = document.getElementById('adicionar-equipamento');
const aviso = document.getElementById('equipamentos-status');
if (equipamentos && adicionar) {
  const limite = Number(equipamentos.dataset.maxEquipamentos);
  const linhas = () => [...equipamentos.querySelectorAll('.itens-form')];
  const iniciar = (linha) => {
    const campos = [...linha.querySelectorAll('input, select')];
    const validar = () => {
      const preenchida = campos.some((campo) => campo.value.trim() !== '');
      campos.forEach((campo) => {
        campo.required = preenchida;
        campo.setAttribute('aria-required', String(preenchida));
        campo.setCustomValidity(preenchida && campo.value.trim() === ''
          ? 'Preencha este campo do equipamento ou grupo.' : '');
      });
    };
    campos.forEach((campo) => {
      campo.addEventListener('input', validar);
      campo.addEventListener('change', validar);
    });
    validar();
  };
  const atualizar = () => {
    const todas = linhas();
    todas.forEach((linha, indice) => {
      linha.querySelector('legend').textContent = `Equipamento ou grupo ${indice + 1}`;
      [linha, ...linha.querySelectorAll('[name], [id], [for], [aria-describedby]')].forEach((elemento) => {
        ['name', 'id', 'for', 'aria-describedby'].forEach((atributo) => {
          if (!elemento.hasAttribute(atributo)) return;
          elemento.setAttribute(atributo, elemento.getAttribute(atributo)
            .replace(/itens\[\d+\]/g, `itens[${indice}]`)
            .replace(/itens\d+\./g, `itens${indice}.`));
        });
      });
      const remover = linha.querySelector('.remover-equipamento');
      remover.type = 'button';
      remover.value = indice;
      remover.disabled = todas.length === 1;
      remover.setAttribute('aria-label', `Remover equipamento ou grupo ${indice + 1}`);
    });
    adicionar.type = 'button';
    adicionar.disabled = todas.length >= limite;
  };
  linhas().forEach(iniciar);
  adicionar.addEventListener('click', (evento) => {
    evento.preventDefault();
    if (linhas().length >= limite) return;
    const nova = linhas()[0].cloneNode(true);
    nova.removeAttribute('aria-describedby');
    nova.querySelectorAll('input, select').forEach((campo) => {
      campo.value = '';
      if (/\.(pesoKg|quantidade)$/.test(campo.name)) campo.type = 'number';
      campo.removeAttribute('value');
      campo.removeAttribute('aria-invalid');
      campo.removeAttribute('aria-describedby');
    });
    nova.querySelectorAll('.erro').forEach((erro) => erro.remove());
    equipamentos.append(nova);
    iniciar(nova);
    atualizar();
    nova.querySelector('input').focus();
    aviso.textContent = `Equipamento ou grupo adicionado. ${linhas().length} de ${limite} linhas.`;
  });
  equipamentos.addEventListener('click', (evento) => {
    const remover = evento.target.closest('.remover-equipamento');
    if (!remover) return;
    evento.preventDefault();
    if (linhas().length === 1) return;
    const indice = Number(remover.value);
    remover.closest('.itens-form').remove();
    atualizar();
    linhas()[Math.min(indice, linhas().length - 1)].querySelector('input').focus();
    aviso.textContent = `Equipamento ou grupo removido. ${linhas().length} de ${limite} linhas.`;
  });
  atualizar();
}

// Página devolvida com erros: o foco anuncia o resumo ao leitor de tela.
const resumoErros = document.querySelector('form .error-box[tabindex="-1"]');
if (resumoErros) resumoErros.focus();
