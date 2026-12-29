// O jogo do onboarding: o Brix encontra o número com busca binária, em até 7 palpites.
(() => {
  const el = (nome) => document.querySelector(`[data-${nome}]`);
  const etiqueta = el("etiqueta");
  const pergunta = el("pergunta");
  const restam = el("restam");
  const faixa = el("faixa");
  const respostas = el("respostas");
  const deNovo = el("de-novo");
  const barragens = document.querySelectorAll(".barragem");

  let menor, maior, palpite, tentativa;

  const construir = (partes) =>
    barragens.forEach((parte, i) => parte.classList.toggle("pronta", i === partes - 1));

  const mostrarFaixa = (de, ate) => {
    faixa.style.left = `${de - 1}%`;
    faixa.style.right = `${100 - ate}%`;
  };

  const perguntar = () => {
    palpite = Math.floor((menor + maior) / 2);
    const total = maior - menor + 1;
    etiqueta.textContent = `Palpite ${tentativa}`;
    pergunta.textContent = `É o ${palpite}?`;
    restam.textContent = total === 1 ? "Resta 1 número possível" : `${total} números possíveis`;
    mostrarFaixa(menor, maior);
    // A quinta parte, que fecha a barragem, só entra quando ele acerta.
    construir(Math.min(4, tentativa - 1));
  };

  const terminar = (titulo, frase, tag) => {
    etiqueta.textContent = tag;
    pergunta.textContent = titulo;
    restam.textContent = frase;
    respostas.hidden = true;
    deNovo.hidden = false;
    // O botão usado sumiu: o foco vai para o resultado em vez de se perder.
    pergunta.focus({ preventScroll: true });
  };

  const comecar = () => {
    menor = 1;
    maior = 100;
    tentativa = 1;
    respostas.hidden = false;
    deNovo.hidden = true;
    perguntar();
  };

  respostas.addEventListener("click", (evento) => {
    const resposta = evento.target.closest("button")?.dataset.resposta;
    if (!resposta) return;

    if (resposta === "acertou") {
      mostrarFaixa(palpite, palpite);
      construir(5);
      const vezes = tentativa === 1 ? "1 palpite" : `${tentativa} palpites`;
      terminar(
        `É o ${palpite}!`,
        `Precisei de ${vezes}. O truque é um algoritmo, a busca binária: cada palpite corta as opções pela metade. Entre 1 milhão de números, bastariam 20.`,
        "Achei",
      );
      return;
    }

    if (resposta === "menor") maior = palpite - 1;
    else menor = palpite + 1;

    if (menor > maior) {
      terminar("Essa conta não fechou.", "Alguma resposta não bateu com o seu número. Vamos de novo?", "Ops");
      return;
    }
    tentativa += 1;
    perguntar();
  });

  deNovo.addEventListener("click", () => {
    comecar();
    pergunta.focus({ preventScroll: true });
  });

  comecar();
})();
