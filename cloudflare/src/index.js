// Lista de espera do lançamento. O resto do site é estático e não passa por aqui.
const EMAIL = /^[^\s@<>"(),;:\\[\]]+@[^\s@.]+(\.[^\s@.]+)*\.[a-z]{2,}$/;
const TAMANHO_MAXIMO = 2048;

export const limparEmail = (valor) => {
  const email = String(valor ?? "").trim().toLowerCase();
  return email.length <= 254 && EMAIL.test(email) ? email : null;
};

const RESPOSTAS = {
  ok: [200, "Pronto! O Brix te avisa quando o app sair."],
  email: [400, "Confira o e-mail: parece que falta alguma coisa."],
  limite: [429, "Muitas tentativas seguidas. Espere um minuto e tente de novo."],
  pedido: [400, "Não entendi o pedido."],
  origem: [403, "Pedido recusado."],
  falha: [500, "Não deu certo agora. Tente de novo daqui a pouco."],
};

const responder = (tipo, querJson) => {
  const [status, mensagem] = RESPOSTAS[tipo];
  const headers = { "Cache-Control": "no-store", "X-Content-Type-Options": "nosniff" };
  if (querJson) return Response.json({ ok: tipo === "ok", mensagem }, { status, headers });
  // Sem JavaScript, o navegador abre a resposta como página.
  return new Response(
    `<!doctype html><html lang="pt-BR"><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>Bryqo</title><link rel="stylesheet" href="/estilo.css"><main><p>${mensagem}</p><p><a href="/">Voltar ao site</a></p></main></html>`,
    { status, headers: { ...headers, "Content-Type": "text/html; charset=utf-8" } },
  );
};

const inscrever = async (request, env) => {
  // Outro site não pode enviar o formulário em nome do visitante.
  const origem = request.headers.get("Origin");
  if (origem !== new URL(request.url).origin) return "origem";
  if (Number(request.headers.get("Content-Length") ?? Infinity) > TAMANHO_MAXIMO) return "pedido";

  // O endereço de internet só conta os envios; ele não é gravado.
  const { success } = await env.LIMITE.limit({ key: request.headers.get("CF-Connecting-IP") ?? "sem-ip" });
  if (!success) return "limite";

  let dados;
  try {
    dados = await request.formData();
  } catch {
    return "pedido";
  }
  // Campo invisível: só robôs preenchem. Eles recebem um "ok" e nada é gravado.
  if (dados.get("site")) return "ok";

  const email = limparEmail(dados.get("email"));
  if (!email) return "email";

  // E-mail repetido também responde "ok", para não revelar quem já está na lista.
  await env.LISTA.prepare("INSERT OR IGNORE INTO lista_de_espera (email) VALUES (?)").bind(email).run();
  return "ok";
};

export default {
  async fetch(request, env) {
    if (new URL(request.url).pathname !== "/api/lista") return new Response("Não encontrado", { status: 404 });
    if (request.method !== "POST") return new Response(null, { status: 405, headers: { Allow: "POST" } });

    const querJson = (request.headers.get("Accept") ?? "").includes("application/json");
    try {
      return responder(await inscrever(request, env), querJson);
    } catch (erro) {
      console.error("lista de espera:", erro.message);
      return responder("falha", querJson);
    }
  },
};
