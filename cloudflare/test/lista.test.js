import assert from "node:assert/strict";
import { test } from "node:test";
import worker, { limparEmail } from "../src/index.js";

const ambiente = ({ permitido = true, quebra = false } = {}) => {
  const gravados = [];
  return {
    gravados,
    LIMITE: { limit: async () => ({ success: permitido }) },
    LISTA: {
      prepare: () => ({
        bind: (email) => ({
          run: async () => {
            if (quebra) throw new Error("banco fora");
            gravados.push(email);
          },
        }),
      }),
    },
  };
};

const enviar = (env, campos, { origem = "https://bryqo.com.br", metodo = "POST" } = {}) => {
  const body = metodo === "POST" ? new URLSearchParams(campos).toString() : undefined;
  return worker.fetch(
    new Request("https://bryqo.com.br/api/lista", {
      method: metodo,
      body,
      headers: {
        Accept: "application/json",
        ...(origem && { Origin: origem }),
        ...(body && { "Content-Type": "application/x-www-form-urlencoded", "Content-Length": String(body.length) }),
      },
    }),
    env,
  );
};

test("grava o e-mail limpo", async () => {
  const env = ambiente();
  const resposta = await enviar(env, { email: "  Bia@Exemplo.com " });
  assert.equal(resposta.status, 200);
  assert.deepEqual(env.gravados, ["bia@exemplo.com"]);
});

test("recusa e-mail inválido", async () => {
  for (const email of ["", "bia", "bia@", "bia@exemplo", "bia @exemplo.com", "a@b..com", `${"a".repeat(250)}@b.com`]) {
    assert.equal(limparEmail(email), null, email);
  }
  const env = ambiente();
  assert.equal((await enviar(env, { email: "bia" })).status, 400);
  assert.deepEqual(env.gravados, []);
});

test("robô que preenche o campo invisível não é gravado", async () => {
  const env = ambiente();
  assert.equal((await enviar(env, { email: "robo@exemplo.com", site: "x" })).status, 200);
  assert.deepEqual(env.gravados, []);
});

test("recusa outra origem, excesso de envios e outros métodos", async () => {
  assert.equal((await enviar(ambiente(), { email: "a@b.com" }, { origem: "https://outro.com" })).status, 403);
  assert.equal((await enviar(ambiente(), { email: "a@b.com" }, { origem: null })).status, 403);
  assert.equal((await enviar(ambiente({ permitido: false }), { email: "a@b.com" })).status, 429);
  assert.equal((await enviar(ambiente(), {}, { metodo: "GET" })).status, 405);
});

test("falha do banco vira mensagem, sem detalhes", async () => {
  const resposta = await enviar(ambiente({ quebra: true }), { email: "a@b.com" });
  assert.equal(resposta.status, 500);
  assert.doesNotMatch(await resposta.text(), /banco fora/);
});
