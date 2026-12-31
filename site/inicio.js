// O jogo do onboarding: o Brix encontra o número com busca binária, em até 7 palpites.
(() => {
  const el = (nome) => document.querySelector(`[data-${nome}]`);
  const etiqueta = el("etiqueta");
  const pergunta = el("pergunta");
  const restam = el("restam");
  const faixa = el("faixa");
  const respostas = el("respostas");
  const deNovo = el("de-novo");
  const cena = document.querySelector(".cena");
  const comMovimento = matchMedia("(prefers-reduced-motion: no-preference)");
  const barragens = document.querySelectorAll(".barragem");

  let menor, maior, palpite, tentativa;

  const construir = (partes) =>
    barragens.forEach((parte, i) => parte.classList.toggle("pronta", i === partes - 1));

  const saltar = () => {
    if (!comMovimento.matches) return;
    pergunta.animate(
      [{ opacity: 0, transform: "translateY(16px) scale(.94)" }, { opacity: 1, transform: "none" }],
      { duration: 320, easing: "cubic-bezier(.2, .8, .2, 1)" },
    );
  };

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
    saltar();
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
    cena.classList.remove("festa");
    perguntar();
  };

  respostas.addEventListener("click", (evento) => {
    const resposta = evento.target.closest("button")?.dataset.resposta;
    if (!resposta) return;

    if (resposta === "acertou") {
      mostrarFaixa(palpite, palpite);
      construir(5);
      cena.classList.add("festa");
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
    saltar();
  });

  deNovo.addEventListener("click", () => {
    comecar();
    pergunta.focus({ preventScroll: true });
  });

  comecar();
})();

// As seções entram quando aparecem na tela.
(() => {
  if (!("IntersectionObserver" in window)) return;
  const grupos = [".jogo", ".treino h2", ".telas article", ".trilhas h2", ".trilhas dl > div", ".obra h2, .obra .apoio, .obra .lista"];
  const observador = new IntersectionObserver(
    (entradas) =>
      entradas.forEach(({ isIntersecting, target }) => {
        if (!isIntersecting) return;
        target.classList.add("visto");
        observador.unobserve(target);
      }),
    { threshold: 0.15 },
  );
  grupos.forEach((seletor) =>
    document.querySelectorAll(seletor).forEach((item, i) => {
      item.classList.add("entra");
      item.style.setProperty("--ordem", i);
      observador.observe(item);
    }),
  );
  observador.observe(document.querySelector(".obra .brix"));
  document.documentElement.classList.add("anima");
})();

// Lista de espera: envia sem sair da página. Sem JavaScript, o formulário funciona do jeito comum.
document.querySelectorAll("[data-lista]").forEach((formulario) => {
  const estado = formulario.querySelector("[data-lista-estado]");
  const botao = formulario.querySelector("button");
  const campo = formulario.querySelector("[type=email]");

  const avisar = (mensagem, erro) => {
    estado.textContent = mensagem;
    estado.classList.toggle("erro", erro);
    campo.setAttribute("aria-invalid", String(erro));
  };

  formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    botao.disabled = true;
    try {
      const resposta = await fetch(formulario.action, {
        method: "POST",
        headers: { Accept: "application/json" },
        body: new URLSearchParams(new FormData(formulario)),
      });
      const { ok, mensagem } = await resposta.json();
      avisar(mensagem, !ok);
      if (ok) {
        formulario.classList.add("pronta");
        estado.tabIndex = -1;
        estado.focus({ preventScroll: true });
      }
    } catch {
      avisar("Não deu certo agora. Confira sua internet e tente de novo.", true);
    } finally {
      botao.disabled = false;
    }
  });
});
