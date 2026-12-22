# 🦫 Bryqo Android: planejamento

**Projeto:** `bryqo-android-app`
**Base:** [bryqo-app](https://github.com/jenniffermartinsf/bryqo-app) (iOS, SwiftUI, concluído em novembro de 2026)
**Stack:** Kotlin + Jetpack Compose, 100% nativo
**Escrito em:** 11/12/2026

---

## 1. Objetivo

Construir a versão Android nativa do Bryqo, com as mesmas funcionalidades do app iOS, e usar o projeto como peça principal de portfólio Android.

O que o projeto precisa mostrar para quem avalia uma vaga Android:

- Arquitetura moderna recomendada pelo Google: camadas, UDF (fluxo de dados unidirecional), `ViewModel` + `StateFlow`, injeção com Hilt.
- Projeto multimódulo com convention plugins no Gradle.
- Room com migração testada, DataStore, WorkManager, Glance (widget), Navigation Compose com rotas tipadas.
- Interoperabilidade Compose ↔ Views (o equivalente Android da tela em UIKit do iOS).
- Testes em todas as camadas, CI no GitHub Actions, acessibilidade auditada e performance medida (Baseline Profile, Macrobenchmark).

### Não é objetivo (por enquanto)

- Kotlin Multiplatform compartilhando código com o iOS. O iOS já está pronto em Swift; KMP fica como evolução futura (seção 11).
- Conteúdo novo. As 12 unidades e 41 lições são as mesmas.
- Publicar na Play Store logo de saída. A fase final deixa o app pronto para isso, mas publicar é uma decisão separada.

---

## 2. O que já existe e pode ser reaproveitado

O iOS deixou três coisas que o Android usa sem reescrever:

| Ativo | Como o Android usa |
|---|---|
| **Catálogo de conteúdo** (`content/catalog.json`, servido pelo GitHub) | Mesmo endpoint e mesmo formato. O Android baixa o mesmo JSON e leva uma cópia em `assets/` como conteúdo de fallback offline. |
| **Projeto Firebase + `firestore.rules`** | Registrar um app Android no **mesmo projeto Firebase**. O documento `users/{uid}` tem o mesmo formato, então quem entrar com a mesma conta Google tem o mesmo progresso nos dois aparelhos. As regras não mudam. |
| **Regras de negócio e casos de teste** | SM-2, busca binária, níveis, corações, streak, meta diária e conquistas são portados 1:1. As 187 suítes de teste do iOS viram a lista do que testar. |

> ⚠️ **Contrato compartilhado:** como iOS e Android passam a gravar o mesmo documento no Firestore, os nomes dos campos (`xp`, `streakDays`, `hearts`, `heartsUpdatedAt`, `completedLessonIds`, …) e a lógica de merge (`max()` em números e união em listas) precisam ser idênticos nos dois apps. Vale criar um `docs/CONTRATO_FIRESTORE.md` nos dois repositórios.

---

## 3. Mapa iOS → Android

| Tema | iOS (bryqo-app) | Android (bryqo-android-app) |
|---|---|---|
| Linguagem | Swift 6, `async/await`, `@MainActor` | Kotlin, Coroutines + `Flow`, `Dispatchers` injetados |
| UI | SwiftUI | Jetpack Compose + Material 3 (tema próprio) |
| Tela "fora" do framework declarativo | Agenda de revisões em UIKit (View Code, `UICollectionView` + diffable) | Agenda de revisões em **Views** (`RecyclerView` + `ListAdapter`/`DiffUtil`), embutida com `AndroidView` |
| Estado | `@Observable`, `BryqoAppState` central | `ViewModel` + `StateFlow<UiState>` por tela; **repositórios** como fonte da verdade (sem o objeto central) |
| Navegação | `NavigationStack(path:)`, `AppRouter` | Navigation Compose com rotas `@Serializable` (type-safe), pilha salva por aba |
| Abas adaptáveis | `TabView` + `.sidebarAdaptable` | `NavigationSuiteScaffold` (barra inferior no celular, rail/drawer no tablet) |
| Deep links | `bryqo://review`, `bryqo://learn` | Os mesmos, via `intent-filter` + `navDeepLink` |
| Persistência | SwiftData, schema V1 → V6 | **Room** (com `exportSchema` e migrações testadas) + **DataStore** para preferências |
| Rede | `URLSession`, ETag, backoff, `NWPathMonitor` | **Retrofit + OkHttp** + kotlinx.serialization, ETag, backoff, `ConnectivityManager.NetworkCallback` |
| Módulo de domínio puro | Pacote SPM `BryqoDomain`, `swift test` | Módulo Kotlin/JVM `:core:domain`, testes sem emulador |
| Injeção de dependência | Pelo inicializador | **Hilt** (e construtores simples no domínio) |
| Backend | Firebase Auth, Firestore, Analytics, Crashlytics | Os mesmos SDKs Firebase para Android (via BoM) |
| Login | Anônimo → Apple ou Google | Anônimo → **Google** (Credential Manager) e **Apple** (`OAuthProvider("apple.com")` do Firebase) |
| Widget | WidgetKit + App Group | **Glance** lendo um espelho no DataStore |
| Lembrete diário | `UserNotifications` | **WorkManager** (ou `AlarmManager`) + permissão `POST_NOTIFICATIONS` (Android 13+) |
| Foto de perfil | `actor AvatarStore`, ImageIO | Photo Picker + redução em `Dispatchers.Default`, um único dono do arquivo (`Mutex`) |
| Háptica | `.sensoryFeedback` | `LocalHapticFeedback` / `HapticFeedbackConstants` |
| Dynamic Type | `@ScaledMetric` | `sp` + escala de fonte não linear (até 200%) |
| Reduce Motion | `accessibilityReduceMotion` | Escala de animação do sistema (`ANIMATOR_DURATION_SCALE`) |
| Acessibilidade | VoiceOver, `performAccessibilityAudit()` | TalkBack, `semantics`, Accessibility Test Framework nos testes de UI |
| Testes | Swift Testing | JUnit + kotlinx-coroutines-test + Turbine; Compose UI tests; Roborazzi (screenshot) |
| CI | Fastlane + GitHub Actions | Gradle + GitHub Actions (Fastlane só se for publicar) |

---

## 4. Arquitetura

### 4.1 Camadas

```mermaid
flowchart TD
    subgraph UI["🖼️ feature/* (Compose)"]
        S["Screens (stateless)\nLearnScreen · LessonScreen · ReviewScreen …"]
        V["ReviewScheduleView (RecyclerView via AndroidView)"]
        VM["ViewModels\nStateFlow<UiState>"]
    end
    subgraph DOM["📦 core:domain (Kotlin puro)"]
        UC["UseCases\nCompleteLesson · ScheduleReview · SyncProgress"]
        R["Interfaces de repositório"]
        ALG["SM2Scheduler · BinarySearchEngine\nregras de gamificação"]
    end
    subgraph DATA["⚙️ core:data"]
        RI["Repositórios (impl)"]
        DB[("Room")]
        DS[("DataStore")]
        NET["Retrofit/OkHttp\ncatálogo"]
        FB["Firebase\nAuth · Firestore · Analytics · Crashlytics"]
    end
    W["Widget (Glance)"]
    WM["WorkManager\nlembrete diário"]

    S --> VM --> UC
    V --> VM
    UC --> R
    UC --> ALG
    RI -.implementa.-> R
    RI --> DB & DS & NET & FB
    RI --> W
    WM --> RI
```

**Regras:**

- `core:domain` é Kotlin puro: não conhece Android, Room, Compose nem Firebase. Compila e testa na JVM, como o `BryqoDomain`.
- A UI recebe estado e devolve eventos. As telas (`@Composable`) não têm lógica e são testáveis com prévias e screenshots.
- Repositórios expõem `Flow`. Room é a fonte da verdade local; a nuvem é uma camada de backup e sincronização, como no iOS.
- `Clock`, `ZoneId` e os dispatchers são injetados, para que streak, meta diária, corações e lembrete sejam testáveis em qualquer data.

### 4.2 O que muda em relação ao iOS (de propósito)

O README do iOS aponta que o `BryqoAppState` (832 linhas) concentrava tudo e que "o próximo passo é extrair uma camada de repositório". No Android isso já nasce separado:

| iOS | Android |
|---|---|
| `BryqoAppState` faz progresso, gamificação, sync, widget e lembrete | `ProgressRepository`, `ReviewRepository`, `ContentRepository`, `AccountRepository`, `PreferencesRepository` |
| Regras espalhadas entre o estado e as Views | UseCases quando uma ação mexe em vários repositórios. Exemplo: `CompleteLessonUseCase` = XP + corações + streak + meta + revisão SM-2 + conquistas + desbloqueio + widget + sync |
| `UserProgress` / `PersistedUserState` / `FirestoreUserSnapshot` | Igual: modelo de domínio / `Entity` do Room / DTO do Firestore, com mappers explícitos |

### 4.3 Módulos

```
bryqo-android-app/
├── app/                      # Application, MainActivity, NavHost, Hilt, deep links
├── build-logic/              # Convention plugins (application, library, compose, feature, hilt, room, jvm)
├── core/
│   ├── domain/               # Kotlin/JVM: modelos, SM-2, busca binária, regras, interfaces, UseCases
│   ├── data/                 # Room, DataStore, Retrofit, Firebase, repositórios
│   ├── designsystem/         # BryqoTheme, tokens, componentes, Brix
│   ├── ui/                   # (quando necessário) componentes de UI ligados ao domínio, ex.: LessonCard
│   └── testing/              # Fakes, TestClock, regras de teste compartilhadas
├── feature/
│   ├── onboarding/
│   ├── valley/               # Vale do progresso
│   ├── learn/                # Trilha (mapa); grafo que contém lição e revisão
│   ├── lesson/               # Passos, ViewModels de exercício, conclusão
│   ├── review/               # Revisão + agenda (RecyclerView)
│   ├── achievements/
│   ├── backpack/
│   └── profile/
├── widget/                   # Glance (Fase 6)
├── benchmark/                # Macrobenchmark + geração do Baseline Profile (Fase 7)
└── gradle/libs.versions.toml # Version catalog
```

Na fundação foram criados `app`, `build-logic`, `core:domain`, `core:data`, `core:designsystem`, `core:testing` e as oito features; `core:ui`, `widget` e `benchmark` entram quando forem necessários.

Dependências permitidas: `feature → core:domain, core:designsystem, core:ui`; `core:data → core:domain`; `app → tudo`. Nenhuma feature depende de outra; a navegação entre elas fica no `app`.

---

## 5. Stack

| Camada | Escolha | Por quê |
|---|---|---|
| Build | Gradle Kotlin DSL, version catalog, convention plugins | Padrão de projetos Android modernos (Now in Android) |
| UI | Compose + Material 3 com tema próprio | O visual é do Bryqo, não o Material puro; o M3 entra como base de acessibilidade e componentes |
| Navegação | Navigation Compose, rotas `@Serializable` | Rotas tipadas, equivalentes ao `LearnRoute` |
| DI | Hilt | O mais pedido em vagas Android; `@HiltViewModel` e testes com `@TestInstallIn` |
| Assíncrono | Coroutines + Flow | — |
| Rede | Retrofit + OkHttp + kotlinx.serialization | Interceptors para ETag e logging; `ignoreUnknownKeys` para tipos de passo novos |
| Banco | Room | Migrações testadas com `MigrationTestHelper` |
| Preferências | DataStore (Preferences) | Lembrete, espelho do widget, data da última sincronização |
| Imagens | Coil (só para o avatar) | — |
| Background | WorkManager | Lembrete diário e sincronização quando a rede volta |
| Widget | Glance | — |
| Firebase | Auth, Firestore, Analytics, Crashlytics, App Check (Play Integrity) | App Check fecha uma pendência do iOS |
| Qualidade | Detekt + ktlint (ou Spotless), Android Lint | — |
| Testes | JUnit, kotlinx-coroutines-test, Turbine, Robolectric, Compose UI test, Roborazzi | Fakes no lugar de mocks sempre que possível |
| Performance | Baseline Profile, Macrobenchmark, R8 | Medir antes e depois, como no iOS |

> As versões exatas de cada biblioteca são escolhidas na Fase 0, pelas estáveis mais recentes no momento, e ficam travadas no `libs.versions.toml`.

---

## 6. Roadmap por fases

Cada item numerado é **um pull request** (o iOS teve 26). Tamanho: **P** (até 1 dia), **M** (2 a 3 dias), **G** (uma semana).

### Fase 0: Fundação

1. **Setup do projeto** (M): repositório `bryqo-android-app`, `app` + `build-logic`, version catalog, Hilt, Compose, `minSdk`/`targetSdk`, ícone adaptativo, Splash Screen API, `.gitignore` com `google-services.json`.
2. **Qualidade e CI** (P): ktlint, Lint e GitHub Actions (`./gradlew ktlintCheck lintDebug testDebugUnitTest assembleDebug`). O Detekt fica de fora até ter versão compatível com Kotlin 2.5. O `google-services.json` de exemplo em `ci/` entra junto com o Firebase, na Fase 5.

### Fase 1: Domínio (sem UI)

3. **`core:domain` + algoritmos** (M): modelos (`LearningUnit`, `Lesson`, `LessonStep` como `sealed interface` com um tipo por passo, `Exercise`, `UserProgress`), `SM2Scheduler`, `ReviewState`, `BinarySearchEngine`, com os testes do pacote `BryqoDomain` portados.
4. **Regras de gamificação** (M): níveis, corações (máx. 5, +1 a cada 30 min, lição perfeita devolve 1), streak com freeze, meta diária (15/30/50/75 XP), 10 conquistas e desbloqueio da próxima lição. Tudo como funções puras com `Clock` injetado. Inclui os testes de "virada de dia", "virada de mês" e 29 de fevereiro.

### Fase 2: Dados

5. **Conteúdo remoto** (G): DTOs do catálogo, mapeamento com validação (lição inválida descartada, tipo de passo desconhecido ignorado, limites de id e XP), `ContentService` com ETag/304, cache em disco, fallback no `assets/catalog.json` e `NetworkFailure` tipado com backoff, `Retry-After` e espera pela conexão. Teste que garante que o `assets/catalog.json` é igual ao publicado.
6. **Room + DataStore** (M): `UserStateEntity`, `LessonReviewEntity` (`lessonId` único, índice em `nextReviewAt`), DAOs com `Flow`, consultas de revisões vencidas e contagem sem carregar linhas. `exportSchema = true` desde a versão 1. Tratamento do banco que não abre (fallback em memória com aviso), como no iOS.
7. **Repositórios + `CompleteLessonUseCase`** (M): progresso, revisões e preferências, com testes usando Room em memória.

### Fase 3: Design system e navegação

8. **`core:designsystem`** (G): `BryqoTheme` (só tema escuro, com contraste AA para texto, espaçamento, formas), `BryqoPrimaryButton` 3D que afunda ao toque, `BryqoCard`, `BryqoStatPill`, `BryqoProgressBar`, `BrixAvatar` e `BrixSpeechBubble` (com `Shape` próprio), largura de leitura no tablet. Mascote e ilustrações convertidos para WebP/vetor no tamanho em que aparecem. Catálogo de componentes em `@Preview`.
9. **Shell do app** (M): `NavigationSuiteScaffold` com as abas, pilha salva por aba (`saveState`/`restoreState`), barra escondida durante a lição, deep links `bryqo://review` e `bryqo://learn` (só esses são aceitos) e testes de navegação.

### Fase 4: Telas principais

10. **Trilha de aprendizado** (G): mapa em zigue-zague por unidade, nós com estados, coluna reta em fontes muito grandes, aviso discreto após 7 dias sem conteúdo novo e animação de desbloqueio (caminho cresce, cadeado vira estrela, háptica, anúncio ao TalkBack, sem animação se o sistema pedir).
11. **Vale do progresso** (M): cena em `Canvas` que evolui com o progresso, em versão noturna.
12. **Lição: estrutura e passos simples** (G): `LessonViewModel` (seleção, verificação, corações cobrados de uma vez, XP, progressão), história, conceito, escolha única, verdadeiro/falso, ordenação, complete-o-código e bloco de código com destaque.
13. **Lição: passos interativos** (M): "Pense como a máquina" (rastreio de variáveis) e playground de busca binária, cada um com seu ViewModel.
14. **Conclusão e sem corações** (M): tela de conclusão com confete, marco de streak e bottom sheet sem corações.
15. **Revisão + agenda em Views** (M): tela de revisão em Compose e agenda em `RecyclerView` com `ListAdapter`/`DiffUtil`, layout em código, estado vazio, dentro do Compose com `AndroidView`. A montagem das seções é uma função pura e testada.
16. **Onboarding** (G): 8 passos com o Brix (boas-vindas, fundamentos, nome até 40 caracteres, nível, objetivo, mini quiz, meta diária e tudo pronto) e permissão de notificação no passo certo.
17. **Conquistas e mochila** (M).

### Fase 5: Nuvem e conta

18. **Firebase base** (M): Auth anônimo, Analytics (só ids e números), Crashlytics com o `uid` anônimo, App Check.
19. **Sincronização offline-first** (G): leitura com três resultados (encontrado, não existe, indisponível), merge com `max()` e união, corações limitados a 0..5, nada vai para a nuvem antes de reconciliar, sync na abertura e ao voltar para o primeiro plano. Testes iguais aos de "Offline sync" do iOS.
20. **Login Google e Apple + Perfil** (G): Credential Manager para Google, `OAuthProvider("apple.com")` para Apple, `ProfileViewModel` com estados de vínculo (cancelar não é erro, toque duplo ignorado), foto com Photo Picker (quatro estados: vazio, carregando, erro, sucesso).
21. **Excluir conta e trocar de conta** (M): fecha duas pendências do iOS. Botão de excluir conta (o Google Play também exige isso para apps com login) e pergunta antes de mesclar o progresso ao entrar numa conta que já existe. Exige mudar o `firestore.rules`, que é compartilhado com o iOS.

### Fase 6: Fora do app

22. **Lembrete diário** (M): WorkManager às 19h, sem duplicar, permissão negada desliga a opção, concluir uma lição move o lembrete para amanhã. Testes com `Clock` falso, incluindo o "dia 32" que o iOS encontrou.
23. **Widget Glance** (M): streak e meta diária, lê só o espelho no DataStore e abre `bryqo://review`.

### Fase 7: Acabamento

24. **Acessibilidade** (M): rótulos e `semantics` (corações lidos como "Vidas: N de 5"), áreas de toque de 48 dp, fontes até 200% em cinco tamanhos, TalkBack em todas as telas, Accessibility Test Framework ligado nos testes de Compose. Objetivo: zero problemas, como no iOS.
25. **Performance** (M): Baseline Profile, Macrobenchmark de inicialização e da rolagem da trilha, R8 ativado no release, tamanho do AAB medido antes e depois.
26. **Screenshots e README** (M): Roborazzi para as telas principais, README no mesmo padrão do iOS (destaques técnicos, decisões e trade-offs, testes, CI) e série de posts no LinkedIn.
27. **Pronto para a Play** (opcional, M): assinatura, App Bundle, política de privacidade, ficha da loja e faixa de teste interno.

---

## 7. Testes

Meta: cobrir os mesmos cenários dos 187 testes do iOS, com a pirâmide abaixo.

| Nível | Ferramenta | Onde roda | O que cobre |
|---|---|---|---|
| Domínio | JUnit + kotlin.test | JVM, sem Android | SM-2, busca binária, níveis, corações, streak, meta, conquistas, desbloqueio |
| ViewModels | coroutines-test + Turbine + fakes | JVM | `LessonViewModel`, `ProfileViewModel`, onboarding, revisão |
| Dados | Room em memória (Robolectric), MockWebServer, `MigrationTestHelper` | JVM / instrumentado | DAOs, migrações, ETag/304, backoff, merge com a nuvem |
| UI | Compose UI test + Roborazzi | JVM (Robolectric) | Fluxo da lição, navegação, screenshots e fontes grandes |
| Ponta a ponta | Testes instrumentados + Macrobenchmark | Emulador/aparelho | Abertura do app, deep links, desempenho |

Uma tabela no README, como a do iOS, vai mostrar cada suíte e o que ela cobre.

---

## 8. Riscos e cuidados

| Risco | Cuidado |
|---|---|
| **Dois apps gravando o mesmo documento no Firestore** | Contrato de campos documentado; merge idêntico; testes de merge com documentos gravados pelo iOS; qualquer campo novo entra nas regras antes de entrar nos apps. |
| **Login com Apple no Android** | Precisa de um Services ID e de configuração no Apple Developer. Se travar, o Google entra primeiro e a Apple fica para depois. |
| **Disco do Mac apertado** | Um emulador ocupa vários GB e o SSD interno está quase cheio. Usar um único AVD, ou um aparelho físico, e limpar `~/.gradle/caches` quando precisar. |
| **Gamificação com datas** | Tudo que depende do dia usa `Clock` e `ZoneId` injetados; nunca `LocalDate.now()` solto. |
| **Fragmentação de telas** | Testar em celular pequeno, celular grande, tablet e dobrável (o `NavigationSuiteScaffold` cuida da troca de barra). |
| **Escopo grande para um projeto pessoal** | As fases 0 a 4 já entregam um app jogável offline. Nuvem, widget e lembrete vêm depois, e cada PR deixa o app funcionando. |

---

## 9. Definição de pronto (por PR)

- [ ] Compila e passa em `ktlintCheck`, `lintDebug` e nos testes no CI.
- [ ] Testes novos para a regra ou tela que entrou.
- [ ] Funciona no tema escuro, em fonte padrão e em 200%.
- [ ] Textos em pt-BR em `strings.xml` (nada fixo no código).
- [ ] Descrição do PR com o que mudou, por quê e como testar.

---

## 10. Decisões em aberto

| Decisão | Recomendação |
|---|---|
| Hilt ou Koin | **Hilt**: aparece mais em vagas Android. |
| Mesmo projeto Firebase do iOS ou um novo | **Mesmo projeto**: progresso entre plataformas e um bom ponto para contar no portfólio. |
| `minSdk` | **26** (Android 8): permite `java.time` sem desugaring e cobre quase todos os aparelhos ativos. |
| Retrofit ou Ktor | **Retrofit + OkHttp**: mais comum em vagas Android. Ktor faria sentido se o domínio virar KMP. |
| Publicar na Play Store | Decidir ao fim da Fase 7. A fase 27 deixa tudo pronto. |

---

## 11. Depois do MVP

- **Ranking semanal entre amigos** (v2): com pessoas de verdade. Pede convite e aceite de amigos, regras novas no Firestore para ler só o que o amigo aceitou mostrar, e a opção de não participar. O XP por dia já é guardado e sincronizado, então a semana pode ser calculada desde o primeiro dia de uso. A tela com amigos de exemplo saiu da v1; o layout está no histórico do Git.
- **Trilhas novas** (v2): Fundamentos de Cloud Computing e Fundamentos de Cibersegurança. Entram como mais dois braços do rio em Aprender, no mesmo formato das outras trilhas. O conteúdo ainda não foi escrito.
- **Kotlin Multiplatform** para o domínio: mover `core:domain` para KMP e usar o mesmo SM-2 e as mesmas regras no iOS. É uma boa história para LinkedIn, mas só depois do app Android pronto.
- **Material You** opcional (cores dinâmicas) num tema alternativo.
- **Wear OS** com tile da streak.
