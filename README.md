<div align="center">

# 🦫 Bryqo para Android

**Aprenda a pensar como programador, um conceito por vez.**

Versão Android nativa do [Bryqo](https://github.com/jenniffermartinsf/bryqo-app), o app que ensina **fundamentos da ciência da computação** (lógica, algoritmos, estruturas de dados, Big O, redes e mais) com micro-lições gamificadas, em português.

<br/>

> **Status:** em fase final. As telas principais, a conta, o backup na nuvem, o lembrete diário e o widget estão prontos e testados; faltam os preparativos para a Play Store. O roteiro completo está em [`docs/PLANEJAMENTO.md`](docs/PLANEJAMENTO.md).

[Política de privacidade](https://bryqo.com.br/privacidade/) · [Excluir conta](https://bryqo.com.br/excluir-conta/)

<br/>

[![CI](https://github.com/jenniffermartinsf/bryqo-android-app/actions/workflows/ci.yml/badge.svg)](https://github.com/jenniffermartinsf/bryqo-android-app/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-26-3DDC84?logo=android&logoColor=white)
![Hilt](https://img.shields.io/badge/DI-Hilt-FF6F00)
![Room](https://img.shields.io/badge/Persistence-Room%20%2B%20DataStore-blue)

</div>

---

## 📑 Índice

- [Telas](#-telas)
- [Sobre o projeto](#-sobre-o-projeto)
- [O que vem do app iOS](#-o-que-vem-do-app-ios)
- [Arquitetura](#-arquitetura)
- [Módulos](#-módulos)
- [Decisões arquiteturais](#-decisões-arquiteturais)
- [Tecnologias](#-tecnologias)
- [Testes](#-testes)
- [CI](#-ci)
- [Como rodar](#-como-rodar)
- [Roadmap](#-roadmap)
- [Autoria](#-autoria)

---

## 📱 Telas

<div align="center">
<table>
<tr>
<td align="center"><img src="docs/screenshots/onboarding.webp" width="200" alt="Primeira tela: o Brix em frente ao vale e um trecho de código em execução" /></td>
<td align="center"><img src="docs/screenshots/vale.webp" width="200" alt="Vale em construção, próxima lição e meta do dia" /></td>
<td align="center"><img src="docs/screenshots/aprender.webp" width="200" alt="Trilha de lições da unidade de recursão" /></td>
<td align="center"><img src="docs/screenshots/licao.webp" width="200" alt="Questão de múltipla escolha respondida numa lição" /></td>
</tr>
<tr>
<td align="center"><b>Boas-vindas</b></td>
<td align="center"><b>Vale</b></td>
<td align="center"><b>Trilha</b></td>
<td align="center"><b>Lição</b></td>
</tr>
</table>
<table>
<tr>
<td align="center"><img src="docs/screenshots/treino.webp" width="200" alt="Pergunta de entrevista respondida no treino do dia" /></td>
<td align="center"><img src="docs/screenshots/oficina.webp" width="200" alt="Desafio da Oficina: a função montada com blocos, o caso que falhou e a dica do Brix" /></td>
<td align="center"><img src="docs/screenshots/revisoes.webp" width="200" alt="Três revisões para agora e a agenda por dia" /></td>
<td align="center"><img src="docs/screenshots/mochila.webp" width="200" alt="Próximas revisões com a força da memória de cada lição" /></td>
<td align="center"><img src="docs/screenshots/conquistas.webp" width="200" alt="Nível, números e os últimos 35 dias de estudo" /></td>
<td align="center"><img src="widget/src/main/res/drawable-nodpi/widget_preview.png" width="200" alt="Widget da tela inicial com a paisagem do vale" /></td>
</tr>
<tr>
<td align="center"><b>Treino do dia</b></td>
<td align="center"><b>Oficina do Brix</b></td>
<td align="center"><b>Revisões</b></td>
<td align="center"><b>Mochila</b></td>
<td align="center"><b>Conquistas</b></td>
<td align="center"><b>Widget</b></td>
</tr>
</table>
</div>

---

## 🎯 Sobre o projeto

O Bryqo ensina **fundamentos antes de frameworks**: em vez de decorar sintaxe, a pessoa constrói uma base de raciocínio computacional, guiada pelo mascote **Brix**. São **3 trilhas**, com **25 unidades** e **85 lições**: Base da programação, Pensar como engenheiro (requisitos, trade-offs, system design, testes, operação) e Fundamentos de IA (LLMs, RAG, agentes, evals). As lições têm passos curtos (história → conceito → exercício → resumo), e as duas últimas trilhas abrem depois da primeira unidade da base. Depois de concluída, a lição entra na **revisão espaçada** (algoritmo SM-2) e no **Treino do dia**.

**Treino do dia:** quatro perguntas rápidas sobre o que a pessoa já concluiu, com os conceitos vencidos primeiro, e um desafio de código no fim (sem desafio aberto, entra a quinta pergunta). Cada pergunta tem um nível (Entender, Aplicar ou Entrevista), e três acertos em dias diferentes firmam o nível do conceito. O Vale mostra essa firmeza em cada obra. As perguntas ficam em [`exercises.json`](core/data/src/main/assets/exercises.json) e são atualizadas como o catálogo: são 425, cinco para cada lição.

**Oficina do Brix:** desafios de código para resolver com o polegar. A pessoa monta uma função com blocos, completa lacunas e executa: um interpretador próprio, em Kotlin puro e sem internet, roda o código contra casos de teste e aceita qualquer solução correta. Se falhar, mostra a entrada, o esperado e o que veio, ou explica o erro ("A lista tem 3 itens e você pediu o 5º."). Depois de duas falhas há uma dica; depois de quatro, a solução. Os 12 primeiros desafios ficam em [`challenges.json`](core/data/src/main/assets/challenges.json) e abrem com as lições das três primeiras unidades.

Esta é a versão Android, escrita do zero em Kotlin e Jetpack Compose, com as mesmas regras do app iOS e conteúdo próprio, que já passou do dele.

---

## 🔗 O que vem do app iOS

| Ativo | Como o Android usa |
|---|---|
| **Catálogo de lições** ([`catalog.json`](core/data/src/main/assets/catalog.json)) | Mesmo formato do iOS, mas a fonte agora é este repositório: o app baixa o arquivo pelo GitHub e leva uma cópia no APK para abrir sem internet. Um push na `main` atualiza o conteúdo de quem já tem o app. |
| **Regras de negócio** | SM-2, busca binária, níveis, corações, sequência, meta diária e conquistas, portados para o módulo [`core:domain`](core/domain) com os mesmos casos de teste. |
| **Conta** | O mesmo projeto Firebase (`bryqo-app`): e-mail e senha ou conta Google pelo Credential Manager ([`FirebaseAuthRepository`](core/data/src/main/kotlin/com/jenniffermartinsf/bryqo/core/data/cloud/FirebaseAuthRepository.kt)). A conta é obrigatória: ela vem depois do onboarding e antes da assinatura, e o Perfil tem a opção de sair. |
| **Backup na nuvem** | O mesmo documento `users/{uid}` do Firestore, com os mesmos campos e as mesmas regras de segurança ([`FirestoreCloudBackup`](core/data/src/main/kotlin/com/jenniffermartinsf/bryqo/core/data/cloud/FirestoreCloudBackup.kt)): com a mesma conta, o progresso é o mesmo no iPhone e no Android. As revisões agendadas, o histórico por dia e a firmeza dos conceitos também vão; o iOS ignora esses campos e os preserva. As regras ficam em [`firestore.rules`](firestore.rules): campo novo é publicado nelas antes de o app gravar. |

---

## 🏗 Arquitetura

Camadas no padrão recomendado pelo Google: **UI → domínio ← dados**, com fluxo de dados unidirecional. Cada tela recebe um `StateFlow<UiState>` do seu `ViewModel` e devolve eventos; o domínio é Kotlin puro; a camada de dados implementa as interfaces do domínio.

```mermaid
flowchart TD
    subgraph UI["🖼️ feature/* (Compose)"]
        S["Telas (sem lógica)"]
        VM["ViewModels\nStateFlow&lt;UiState&gt;"]
    end
    subgraph DOM["📦 core:domain (Kotlin puro)"]
        UC["Casos de uso\nCompleteLesson · CompleteReview · RefreshDay"]
        R["Interfaces de repositório"]
        ALG["SM2Scheduler · BinarySearchEngine\nGamificationRules · LessonUnlock"]
    end
    subgraph DATA["⚙️ core:data"]
        RI["Repositórios"]
        DB[("Room")]
        DS[("DataStore")]
        NET["Retrofit + OkHttp\ncatálogo com ETag"]
    end
    APP["app\nNavHost · barra de abas · deep links · Hilt"]

    APP --> S
    S --> VM --> UC
    VM --> R
    UC --> R
    UC --> ALG
    RI -. implementa .-> R
    RI --> DB & DS & NET
```

O `BryqoAppState` do iOS (um objeto central de 832 linhas) não tem equivalente aqui: o próprio README do iOS apontava como próximo passo extrair uma camada de repositório. No Android, progresso, revisões, conteúdo e preferências já nascem em repositórios separados, e as ações que mexem em vários deles ficam em casos de uso. Por exemplo, [`CompleteLessonUseCase`](core/domain/src/main/kotlin/com/jenniffermartinsf/bryqo/domain/usecase/CompleteLessonUseCase.kt) cuida de XP, corações, sequência, meta, revisão SM-2, conquistas e desbloqueio.

---

## 🧩 Módulos

```
bryqo-android-app/
├── app/                  # Application, MainActivity, splash, NavHost, abas adaptáveis, deep links
├── build-logic/          # Convention plugins do Gradle (android, compose, feature, hilt, room, jvm)
├── core/
│   ├── domain/           # Kotlin/JVM: modelos, regras, SM-2, busca binária, interpretador dos desafios, repositórios, casos de uso
│   ├── data/             # Room, DataStore, Retrofit, mapeamento e validação do catálogo, Hilt
│   ├── designsystem/     # BryqoTheme (só escuro), botões, campo de texto, linhas, rio, Brix
│   ├── scene/            # O vale em 3D (paisagem, barragem, Brix e vaga-lumes), usado em várias telas
│   └── testing/          # Fakes dos repositórios, relógio controlável, MainDispatcherRule
└── feature/
    ├── onboarding/       # 10 passos com o Brix: demonstração de busca binária, perguntas e plano pessoal
    ├── paywall/          # Planos, compra, restauração e assinatura vencida
    ├── auth/             # Entrada única para entrar ou criar conta (Google e e-mail)
    ├── valley/           # Vale: a obra da unidade atual, a próxima lição, o treino, a meta do dia e a firmeza da base
    ├── learn/            # Trilha pelo rio, por unidade (grafo que contém lição e revisão)
    ├── lesson/           # Lição passo a passo: leitura, exercícios, rastreio, busca binária e conclusão
    ├── practice/         # Treino do dia, Oficina do Brix e revisão de um conceito, sem corações
    ├── review/           # Revisões: o que fazer agora e a agenda por dia (RecyclerView dentro do Compose)
    ├── backpack/         # Mochila: revisões agendadas (SM-2) e notas offline das lições
    ├── achievements/     # Conquistas: nível, números, últimos 35 dias e marcos
    └── profile/          # Perfil: foto, nome, números da conta, assinatura e lembrete diário
widget/                   # Glance: uma janela para o vale, com o Brix subindo na barragem conforme o XP do dia
```

**Regras de dependência:** `feature → core:domain, core:designsystem`; `core:data → core:domain`; `app → tudo`. Nenhuma feature depende de outra: a trilha recebe as telas de lição, treino, Oficina e revisão como parâmetro, e quem as liga é o [`BryqoNavHost`](app/src/main/kotlin/com/jenniffermartinsf/bryqo/navigation/BryqoNavHost.kt).

Cada feature segue o mesmo formato, pronto para receber o layout final:

```
feature/learn/
├── navigation/LearnNavigation.kt   # rota @Serializable + NavGraphBuilder + NavController
├── LearnViewModel.kt               # @HiltViewModel, StateFlow<LearnUiState>
├── LearnScreen.kt                  # LearnScreen (com ViewModel) + LearnContent (sem estado, com @Preview)
└── res/values/strings.xml          # textos em pt-BR
```

---

## 🧭 Decisões arquiteturais

| Decisão | Por quê | Trade-off |
|---|---|---|
| **Domínio em módulo Kotlin/JVM** | As regras compilam e são testadas sem Android nem emulador, como o pacote `BryqoDomain` do iOS | Datas com `java.time` e anotações `javax.inject`, nada de APIs Android |
| **`LessonStep` como `sealed interface`** | Um passo de exercício sempre tem um `Exercise`: o compilador garante, e o `when` das telas fica exaustivo. No iOS eram campos opcionais | O mapeamento do JSON precisa decidir o tipo de cada passo |
| **Relógio injetado (`java.time.Clock`)** | Sequência, meta diária, corações e SM-2 são testados em qualquer data: virada de mês, 29 de fevereiro, meia-noite | Um parâmetro a mais nos casos de uso |
| **Repositórios + casos de uso** | Substituem o objeto central do iOS: cada repositório tem uma responsabilidade, e as ações compostas ficam testáveis com fakes | Mais arquivos |
| **Convention plugins** | Cada módulo declara o que é (`bryqo.android.feature`) em vez de repetir configuração | Uma pasta `build-logic` para manter |
| **Navegação tipada com grafo por aba** | A pilha da aba Aprender (trilha → lição) sobrevive à troca de aba com `saveState`/`restoreState`; as rotas são classes `@Serializable` | Lição e revisão são registradas pelo `app` dentro do grafo da trilha |
| **`NavigationSuiteScaffold`** | Barra inferior no celular e lateral no tablet, como a `TabView` com `.sidebarAdaptable` do iOS; a barra some com animação durante a lição | O visual da barra segue o Material 3 |
| **Conteúdo offline-first com ETag** | Catálogo, perguntas e desafios abrem com o cache ou com a cópia do APK; `304` não baixa nada; um arquivo mais antigo, vazio ou inválido nunca substitui o atual | Cache em arquivo, com troca atômica |
| **Interpretador próprio para os desafios** | [`Interpreter`](core/domain/src/main/kotlin/com/jenniffermartinsf/bryqo/domain/challenge/Interpreter.kt) roda só a linguagem das lições, com limite de 10.000 passos e 100 chamadas aninhadas: laço infinito vira uma mensagem, funciona sem internet e nenhum código externo é executado | Uma linguagem pequena para manter, com testes próprios |
| **Login com Google sem Activity no ViewModel** | O Credential Manager precisa de uma tela para mostrar a escolha da conta; o repositório pega a tela aberta por um [`ForegroundActivity`](core/data/src/main/kotlin/com/jenniffermartinsf/bryqo/core/data/cloud/ForegroundActivity.kt) com referência fraca, e telas e ViewModels continuam sem `Context` | A `Application` precisa criá-lo antes da primeira tela |
| **Loja atrás de uma interface** | [`SubscriptionRepository`](core/domain/src/main/kotlin/com/jenniffermartinsf/bryqo/domain/subscription/SubscriptionRepository.kt) esconde quem cobra. A versão de desenvolvimento usa uma [loja simulada](core/data/src/debug/kotlin/com/jenniffermartinsf/bryqo/core/data/subscription/SimulatedSubscriptionRepository.kt), que percorre compra, pendência, recusa e vencimento sem cobrar nada | Até a cobrança real existir, a versão de loja compila, mas não vende nem libera o app |
| **Falhas de rede tipadas** | [`NetworkFailure`](core/data/src/main/kotlin/com/jenniffermartinsf/bryqo/core/data/content/NetworkFailure.kt) decide o que tenta de novo (5xx, 408, 429 com `Retry-After`, timeout) e o que vale reportar, com espera crescente | Mais tipos do que um "erro genérico" |
| **Nome limitado por code points, sem cortar emoji** | As regras do Firestore contam code points. O `BreakIterator` do JDK 17 separa emojis com ZWJ (👩‍💻), o que o teste pegou; a segmentação ficou no domínio, igual em qualquer JVM | Uma função de segmentação para manter |

---

## 🛠 Tecnologias

| Camada | Tecnologia |
|---|---|
| **Linguagem** | Kotlin 2.5, Coroutines e Flow |
| **UI** | Jetpack Compose, Material 3 com tema próprio, `NavigationSuiteScaffold` |
| **Navegação** | Navigation Compose com rotas `@Serializable` e deep links `bryqo://learn` e `bryqo://review` |
| **Injeção de dependência** | Hilt (KSP) |
| **Persistência** | Room (schema exportado em [`core/data/schemas`](core/data/schemas), migrações testadas no aparelho) e DataStore |
| **Fora do app** | WorkManager (lembrete diário às 19h), widget em Glance, Photo Picker para a foto de perfil |
| **Rede** | Retrofit 3, OkHttp 5, kotlinx.serialization |
| **Build** | Gradle Kotlin DSL, version catalog, convention plugins, AGP 9 |
| **Qualidade** | ktlint, Android Lint, GitHub Actions |
| **Testes** | JUnit, kotlinx-coroutines-test, Turbine, fakes em `core:testing` |

---

## 🧪 Testes

**367 testes** na JVM, sem emulador, e **11 testes no aparelho** (migrações do Room e foto de perfil: `./gradlew :core:data:connectedDebugAndroidTest`).

| Suíte | Cobre |
|---|---|
| `SM2SchedulerTest` | Erros → nota, intervalos 1 → 6 → n dias, lapso, piso do fator de facilidade |
| `BinarySearchEngineTest` | Meio da janela, escolha certa, alvo encontrado, janela esgotada |
| `GamificationRulesTest` | Sequência (incremento, proteção, perda, virada de mês e 29/02), corações (regeneração a cada 30 min, perda de vários de uma vez), XP, meta diária, revisão, XP da semana, níveis e conquistas |
| `DisplayNameTest` · `GraphemesTest` | Nome aparado, limite de code points, emojis com ZWJ, bandeiras, tons de pele e acentos inteiros |
| `LessonUnlockTest` | Próxima lição da unidade, primeira da unidade seguinte, repetição não libera nada, unidades abertas para quem já sabe o básico, trilhas que abrem depois da primeira unidade |
| `StudyPlanTest` · `SubscriptionPlansTest` | Dias da trilha em cada meta, com espaço para o treino; economia e valor por mês do plano anual |
| `PracticeSelectorTest` · `MasteryRulesTest` | Só lições concluídas, no máximo duas perguntas por conceito, vencidos primeiro, nada se repete antes de acabar, erradas voltam antes; três acertos em dois dias, níveis em ordem, dia no fuso da pessoa |
| `PracticeUseCasesTest` · `PracticeViewModelTest` | XP só nos quatro primeiros treinos do dia, sequência garantida, corações intactos, resposta salva uma vez só, desafio no fim do treino (resolvido ou pulado), revisão reagendada e volta para a lição sem perguntas |
| `InterpreterTest` · `ChallengeRunnerTest` | Cada comando da linguagem, laço e recursão sem fim, posição fora da lista, tipos misturados, recuo errado; qualquer solução certa passa, e a execução para no primeiro caso que falha |
| `ChallengeUseCasesTest` · `ChallengeViewModelTest` · `WorkspaceTest` | Desafio abre com as lições, XP uma vez só, dica e solução na hora certa, copiar a solução não resolve; recuo automático, mover, remover e rascunho restaurado |
| `ProgressMergeTest` | Maior valor nos números, união nas coleções (histórico de estudo incluído), maior XP de cada dia, corações da nuvem limitados, meta só do mesmo dia |
| `CompleteLessonUseCaseTest` | Conclusão atualiza progresso, agenda a revisão e libera a próxima; repetir não rende nada |
| `SyncProgressUseCaseTest` | Nuvem fora do ar não muda nem grava nada, mesma conta soma os dois lados, primeiro backup, progresso de quem saiu nunca vai para outra conta, de cada lição vale a última revisão feita, desafio resolvido de um lado vale nos dois |
| `DeleteAccountUseCaseTest` | Nada da conta sobra na nuvem nem no aparelho; senha errada, backup que não apagou ou login que não apagou mantêm o progresso |
| `UserDocumentTest` | Só campos que as regras do Firestore aceitam, ida e volta sem perda, dia de estudo igual em outro fuso, limites das regras, tipos errados viram o padrão, revisões e dias inválidos ficam de fora |
| `CatalogMappingTest` | O catálogo do APK tem as 3 trilhas com todas as lições; lição inválida descartada e reportada; tipo de passo desconhecido; ids válidos para o Firestore; XP e minutos fora da faixa |
| `QuestionMappingTest` | Toda pergunta do APK é válida, tem lição e explicação; divisão de níveis por lição; quebradas, repetidas e de tipo desconhecido descartadas |
| `ChallengeMappingTest` | Todo desafio do APK tem lição, três casos ou mais e um bloco que não serve; a solução passa em todos os casos, trocar qualquer lacuna a quebra, e nada passa vazio ou com uma linha só |
| `NetworkFailureTest` | Status → falha, o que tenta de novo, o que é reportado, espera crescente e `Retry-After` |
| `AchievementsUiStateTest` | Janela de 35 dias a partir do histórico, ordem dos marcos e progresso limitado à meta |
| `ActivityDatesStorageTest` · `MigrationTest` | Histórico de dias de estudo e XP por dia no Room; migrações 1 → 2 (histórico pela sequência atual), 2 → 3 (XP do último dia de estudo), 3 → 4 (tabelas do treino) e 4 → 5 (desafios) |
| `DailyReminderTest` | Próximo lembrete às 19h (hoje ou amanhã, virada de mês e de ano) e aviso só com a sequência em risco |
| `ProfileViewModelTest` · `FileProfilePhotoRepositoryTest` | Nome aparado, foto ilegível vira aviso, seletor fechado não é erro, voltar ao Brix, lembrete ligado e desligado, permissão negada, sair da conta mantendo o progresso, excluir a conta com cada falha explicada, reenvio do e-mail de confirmação (enviado, limite de tentativas, erro); foto reduzida a 384 px, aceita da conta byte a byte e recusada se estiver quebrada |
| `BackpackUiStateTest` | Ordem e data das revisões, revisões vencidas, notas das lições concluídas e força da memória |
| `ValleyUiStateTest` | Obra da unidade atual, troca de unidade e de trilha, vale completo, meta diária, firmeza de cada obra e catálogo vazio |
| `DioramaMotionTest` | Represa cresce a cada lição e só fica completa no fim, câmera nunca passa da borda da paisagem, roda sem saltos, vaga-lumes dentro da cena e revezando o brilho |
| `LessonFlowTest` · `LessonViewModelTest` | Verificar só com resposta, erro custa um coração na hora, ordem exata na ordenação, rastreio que revela o valor certo e cobra os erros no fim, busca binária que estreita a janela, retorno legível com o último coração, lição e revisão salvas no fim |
| `LearnViewModelTest` | Estado das lições e das unidades, lição atual, progresso, desbloqueio da unidade seguinte, estado do treino e da Oficina |
| `AccountRulesTest` · `AuthViewModelsTest` | Formato do e-mail, senha de 8 caracteres, validação antes da nuvem, erros viram aviso, Google cancelado não mostra nada, recuperar senha |
| `AuthErrorsTest` | Senha fraca antes de credencial inválida, senha errada e e-mail sem conta com a mesma mensagem, e-mail em uso, provedor desligado no console, sem internet, tentativas demais, janela do Google fechada |
| `OnboardingViewModelTest` · `NumberGuessTest` | Passos que esperam resposta, voltar, limite do nome, plano só com a base, perfil salvo no fim e escolhas restauradas; de 1 a 100, todo número sai em até 7 palpites, e respostas contraditórias não travam a tela |
| `PaywallViewModelTest` | Anual selecionado ao abrir, sem preço não se compra, desistir não é erro, restaurar sem compra, pagamento pendente, primeiro benefício conforme a trava e total de trilhas |
| `StartDestinationTest` | Onboarding primeiro, conta antes do preço, entrada para quem saiu da conta, paywall para quem não assina e trilha com tudo pronto |
| `ReviewAgendaTest` · `ReviewStateTest` | Revisões agrupadas por dia, resumo do que venceu, próxima revisão quando está tudo em dia, lição fora do catálogo ignorada, força da memória |
| `WidgetStateTest` | Nada antes do onboarding, meta zerada e sequência em risco na virada do dia antes de abrir o app, sequência perdida sem proteção |
| `ValleyMomentTest` | Um tronco com qualquer XP e o último só com a meta, número vazado até garantir o dia, aviso da noite antes das revisões, toque que abre o que a frase pede |
| `DeepLinkTest` | Só `bryqo://learn` e `bryqo://review` são aceitos |

```bash
./gradlew test
```

---

## 🚦 CI

O [workflow](.github/workflows/ci.yml) roda a cada push na `main` e em todo pull request: `ktlintCheck`, `lintDebug`, os testes unitários e o `assembleDebug`. Os relatórios ficam como artefato de cada execução. O `google-services.json` real não vai para o repositório: o CI compila com o de exemplo em [`ci/`](ci/google-services.json).

As páginas públicas (política de privacidade e exclusão de conta) ficam em [`site/`](site) e são publicadas em [bryqo.com.br](https://bryqo.com.br), no Cloudflare, com `npm run deploy` em [`cloudflare/`](cloudflare).

---

## 🚀 Como rodar

**Pré-requisitos:** Android Studio recente, JDK 17 e o Android SDK com a plataforma 37.2 (o Gradle baixa o que faltar).

O app precisa de um `app/google-services.json`. Para só compilar, copie o de exemplo (`cp ci/google-services.json app/`); para entrar de verdade, baixe o do seu projeto Firebase e cadastre a SHA-1 da sua chave de debug.

```bash
git clone https://github.com/jenniffermartinsf/bryqo-android-app.git
cd bryqo-android-app
./gradlew installDebug
```

Deep links, com o app instalado:

```bash
adb shell am start -a android.intent.action.VIEW -d "bryqo://review"
```

> **Assinatura:** o `installDebug` usa uma loja simulada. No paywall, toque em "Assinar" e escolha "Aprovar": nada é cobrado. Em Perfil → "Gerenciar no Google Play" dá para simular o cancelamento e o vencimento.

---

## 🗺 Roadmap

O plano completo, com 27 PRs em 8 fases, está em [`docs/PLANEJAMENTO.md`](docs/PLANEJAMENTO.md).

- [x] **Fundação:** build multimódulo, CI, domínio portado com testes, Room, DataStore, catálogo remoto, design system e navegação
- [x] **Telas principais:** mapa da trilha, Vale, passos da lição, revisão com agenda em `RecyclerView`, onboarding em 10 passos
- [ ] **Nuvem e conta:** ~~Firebase Auth, login com Google e sincronização com o Firestore~~ (feito), ~~excluir conta~~ (feito), login com Apple
- [x] **Fora do app:** lembrete diário com WorkManager e widget com Glance
- [ ] **Assinatura:** ~~onboarding novo e paywall com loja simulada~~ (feito), ~~treino do dia~~ (feito, com perguntas para todas as lições), ~~desafios de código~~ (feito, com 40 desafios) e cobrança real
- [ ] **Acabamento:** acessibilidade auditada, Baseline Profile, screenshots e ícone monocromático
- [ ] **Versão 2:** ranking semanal entre amigos e trilhas de cloud computing e de cibersegurança

---

## 👩‍💻 Autoria

Desenvolvido por **Jenniffer Martins**.

---

## © Direitos autorais

© 2026-2027 Jenniffer Martins. Todos os direitos reservados.

Este projeto **não é de código aberto**: ele usa uma [licença proprietária](LICENSE). O código está visível apenas para consulta e avaliação. Não é permitido copiar, modificar ou distribuir o app, as lições ou a identidade visual sem autorização.
