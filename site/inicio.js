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

// Oficina: o mesmo desafio "Situação do aluno" do app, com os mesmos testes.
(() => {
  const oficina = document.querySelector("[data-oficina]");
  const casos = document.querySelector("[data-casos]");
  const fala = document.querySelector("[data-fala]");
  const humor = document.querySelector("[data-humor]");
  const python = document.querySelector("[data-python]");
  const testes = [[8, "aprovado"], [5, "recuperação"], [3, "reprovado"], [7, "aprovado"], [6.5, "recuperação"]];

  const reagir = (cara, frase) => {
    humor.src = `img/brix_${cara}.webp`;
    humor.classList.remove("reage");
    void humor.offsetWidth; // reinicia a animação
    humor.classList.add("reage");
    fala.textContent = frase;
  };

  const limpar = () => {
    casos.classList.remove("rodou");
    [...casos.children].forEach((linha, i) => {
      linha.className = "";
      linha.textContent = `situação(${testes[i][0]})`;
    });
    python.hidden = true;
  };

  oficina.addEventListener("change", limpar);

  oficina.addEventListener("submit", (evento) => {
    evento.preventDefault();
    const respostas = new FormData(oficina);
    if (!respostas.has("primeira") || !respostas.has("segunda")) {
      reagir("thinking", "Ainda tem lacuna vazia. Escolha uma nota em cada uma.");
      return;
    }
    const primeira = Number(respostas.get("primeira"));
    const segunda = Number(respostas.get("segunda"));
    const situacao = (nota) => (nota >= primeira ? "aprovado" : nota >= segunda ? "recuperação" : "reprovado");

    limpar();
    let falha;
    testes.forEach(([nota, esperado], i) => {
      const veio = situacao(nota);
      const passou = veio === esperado;
      if (!passou) falha ??= { nota, esperado, veio };
      const resultado = document.createElement("b");
      resultado.textContent = passou ? `${veio} ✓` : `${veio} ✗`;
      const linha = casos.children[i];
      linha.className = passou ? "passou" : "falhou";
      linha.style.setProperty("--i", i);
      linha.append(" ", resultado);
    });
    casos.classList.add("rodou");

    if (!falha) {
      reagir("happy", "Todos os testes passaram! A ordem importa: 8 também é maior que 5. Testando 7 primeiro, quem chega ao segundo teste já tem menos de 7.");
      python.hidden = false;
      return;
    }
    const dica = primeira === segunda
      ? "Os dois testes usam a mesma nota, então o segundo nunca é verdadeiro. Qual nota falta?"
      : "As condições são lidas de cima para baixo, e a primeira verdadeira vence. Qual nota precisa ser testada antes?";
    reagir("sad", `Com nota ${falha.nota}, era para dar ${falha.esperado}, mas deu ${falha.veio}. ${dica}`);
  });
})();

// O Brix acompanha o cursor com o olhar e, quando a pessoa vai escrever o e-mail, olha para o campo.
(() => {
  const brix = document.querySelector("[data-brix]");
  if (!matchMedia("(prefers-reduced-motion: no-preference)").matches) return;
  let quadro;
  const olhar = (x, y) => {
    cancelAnimationFrame(quadro);
    quadro = requestAnimationFrame(() => {
      const area = brix.getBoundingClientRect();
      if (area.bottom < 0) return;
      const dx = x - (area.left + area.width * 0.48);
      const dy = y - (area.top + area.height * 0.32);
      const distancia = Math.hypot(dx, dy) || 1;
      const forca = Math.min(1, distancia / 260);
      brix.style.setProperty("--olhar-x", ((dx / distancia) * forca).toFixed(3));
      brix.style.setProperty("--olhar-y", ((dy / distancia) * forca).toFixed(3));
    });
  };
  const campo = document.getElementById("email-topo");
  const olharCampo = () => {
    const area = campo.getBoundingClientRect();
    olhar(area.left + area.width / 2, area.top + area.height / 2);
  };
  addEventListener("pointermove", (evento) => {
    if (document.activeElement !== campo) olhar(evento.clientX, evento.clientY);
  }, { passive: true });
  campo.addEventListener("focus", olharCampo);
})();

// O título passa pelos assuntos uma vez e para em "lógica".
(() => {
  const troca = document.querySelector("[data-troca]");
  if (!matchMedia("(prefers-reduced-motion: no-preference)").matches) return;
  const palavras = ["algoritmos", "recursão", "lógica"];
  const proxima = () => {
    const palavra = palavras.shift();
    if (!palavra) return;
    const atual = troca.lastElementChild;
    const nova = document.createElement("b");
    nova.textContent = palavra;
    nova.className = "vem";
    atual.className = "sai";
    troca.append(nova);
    setTimeout(() => {
      atual.remove();
      setTimeout(proxima, 1000);
    }, 600);
  };
  setTimeout(proxima, 1600);
})();

// Três passos: o celular mostra a tela do passo que está no meio da janela.
(() => {
  if (!("IntersectionObserver" in window)) return;
  const passos = document.querySelector("[data-passos]");
  const doMeio = new IntersectionObserver(
    (entradas) => entradas.forEach(({ isIntersecting, target }) => {
      if (isIntersecting) passos.dataset.passos = target.dataset.passo;
    }),
    { rootMargin: "-50% 0px" },
  );
  passos.querySelectorAll("[data-passo]").forEach((passo) => doMeio.observe(passo));

  // Fim da página: os troncos caem quando aparecem.
  const pilha = document.querySelector(".obra .brix");
  const aoAparecer = new IntersectionObserver(([{ isIntersecting }]) => {
    if (!isIntersecting) return;
    pilha.classList.add("visto");
    aoAparecer.disconnect();
  }, { threshold: 0.15 });
  aoAparecer.observe(pilha);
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
