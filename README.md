# Context Priority

Aplicativo Android para organizar e concluir as pendências do dia por contexto, desenvolvido em Kotlin com Jetpack Compose. Cada contexto (estudos e trabalho, casa e pessoal, urgências) tem um limite de pendências abertas ao mesmo tempo, o que evita acumular tarefas inacabadas. O painel mostra em tempo real o progresso de cada contexto e destaca em verde, amarelo e vermelho o que está em dia, perto do prazo ou atrasado.

O projeto segue a arquitetura MVVM com StateFlow, usa o Firebase Authentication para login com e-mail e senha e salva os dados localmente com Room.

Aluno: Augusto Alex Caixeta Silva

## Telas e funcionalidades

### Login

- Entrada com e-mail e senha pelo Firebase Authentication
- Validação do e-mail e do tamanho mínimo da senha antes de chamar o Firebase
- Botão para mostrar ou ocultar a senha
- Mensagens específicas para credenciais incorretas, excesso de tentativas e falta de conexão
- Sessão persistente: com um usuário já autenticado, o app abre direto no painel

<img src="docs/app-login.png" alt="Tela de login" width="300">

### Cadastro

- Criação de conta com nome, e-mail, senha e confirmação de senha
- Validação de nome obrigatório, e-mail válido, senha com pelo menos 6 caracteres e senhas iguais
- Os erros aparecem abaixo de cada campo depois da primeira tentativa e são revalidados a cada edição
- O nome é salvo no perfil do Firebase e usado na saudação do painel

<img src="docs/app-register.png" alt="Tela de cadastro" width="300">

### Painel

- Resumo global com o total de pendências abertas, as concluídas na semana e a taxa de resolução
- Um cartão por contexto com a barra de progresso das concluídas sobre o total registrado
- Vagas em uso de cada contexto, com o aviso "No limite" quando não há vaga livre
- Alertas de prazo por contexto: atrasadas em vermelho, vencendo nas próximas 24 horas em amarelo e "Tudo em dia" em verde
- Lista das pendências que pedem atenção, das atrasadas para as que vencem logo
- Atualização em tempo real: o painel muda a cada alteração no banco e a cada 30 segundos, então as cores acompanham a passagem do tempo sem nenhuma ação do usuário

<img src="docs/app-dashboard.png" alt="Painel" width="300"> <img src="docs/app-attention.png" alt="Pendências que pedem atenção" width="300">

### Pendências

- Filtros rápidos por status (pendente, em andamento, concluída) e por prioridade (alta, média, baixa), que podem ser combinados e são desligados com um segundo toque
- Faixa colorida em cada pendência com o alerta de prazo e o tempo restante ou o atraso em palavras
- Toque no status para avançar a etapa: pendente, em andamento, concluída e de volta a pendente
- Reabrir uma pendência num contexto cheio é bloqueado com um aviso
- Toque longo para apagar, com confirmação
- Ordem de exibição: abertas pelo prazo e pela prioridade, depois as concluídas da mais recente para a mais antiga

<img src="docs/app-tasks.png" alt="Lista de pendências" width="300"> <img src="docs/app-filters.png" alt="Filtro de concluídas" width="300"> <img src="docs/app-blocked.png" alt="Aviso de contexto no limite" width="300">

### Cadastro e edição de pendência

- Título objetivo com até 60 caracteres e contador
- Escolha obrigatória do contexto, com as vagas em uso de cada um
- Prioridade, prazo com data e horário separados e status
- Validação de título vazio ou longo, contexto ausente, prazo ausente ou no passado e contexto sem vaga
- Na edição, uma pendência atrasada pode ser alterada sem trocar o prazo original
- O calendário só permite escolher datas a partir de hoje

<img src="docs/app-editor-errors.png" alt="Validação do formulário" width="300"> <img src="docs/app-editor.png" alt="Formulário preenchido" width="300"> <img src="docs/app-deadline.png" alt="Escolha da data do prazo" width="300">

### Capacidade

- Limite de pendências ativas de cada contexto, de 1 a 10, ajustado com os botões de menos e mais
- Limites iniciais de 3 em estudos e trabalho, 4 em casa e pessoal e 2 em urgências
- Pendências ativas de cada contexto desenhadas como vagas
- Aviso quando um contexto fica acima do limite depois de o limite ser reduzido
- Saída da conta

<img src="docs/app-capacity.png" alt="Tela de capacidade" width="300">

## Regras e conceitos

| Conceito | Regra |
|---|---|
| Contexto | Área da vida à qual a pendência pertence: estudos e trabalho, casa e pessoal ou urgências |
| Pendência ativa | Pendência pendente ou em andamento. Só as ativas ocupam vaga no contexto |
| Capacidade | Quantidade máxima de pendências ativas ao mesmo tempo em um contexto |
| Vaga nova | Uma mudança precisa de vaga quando cria uma pendência aberta, reabre uma concluída ou leva uma aberta para outro contexto |
| Alerta de prazo | Em dia com mais de 24 horas de folga, vence logo dentro das últimas 24 horas e atrasada a partir do prazo |
| Concluídas na semana | Pendências concluídas desde segunda-feira à meia-noite |
| Taxa de resolução | Concluídas sobre o total registrado, arredondada |

## Requisitos

| Item | Versão |
|---|---|
| Android Studio | Versão recente com suporte a AGP 9.5 |
| JDK | 17 ou superior (o JDK embutido no Android Studio funciona) |
| Android mínimo | 8.0 (API 26) |
| compileSdk / targetSdk | 37 |
| Kotlin | 2.2.10 |
| Android Gradle Plugin | 9.5.2 |
| Room | 2.8.5 (com KSP 2.3.14) |
| Navigation Compose | 2.9.7 |
| Firebase BoM | 34.7.0 |

## Build e execução

### 1. Clonar o repositório

```bash
git clone https://github.com/augustocaixeta/context-priority-manager.git
cd context-priority-manager
```

### 2. Configuração do Firebase

O arquivo `app/google-services.json` do projeto Firebase usado no desenvolvimento já está no repositório, então o build funciona sem configuração adicional.

Para usar um projeto Firebase próprio:

1. Crie um projeto no [Console do Firebase](https://console.firebase.google.com/).
2. Adicione um app Android com o nome de pacote `br.edu.iftm.contextpriority`.
3. Baixe o `google-services.json` e substitua o arquivo em `app/`.
4. Em Authentication, na aba Método de login, ative o provedor E-mail/senha.

Sem o arquivo, o app compila e abre normalmente, e as telas de acesso avisam que o Firebase não foi configurado.

### 3. Executar

Pelo Android Studio:

1. Abra a pasta do projeto e aguarde a sincronização do Gradle.
2. Selecione um emulador ou aparelho com Android 8.0 ou superior.
3. Clique em Run.

Pela linha de comando, com um emulador aberto ou aparelho conectado:

```bash
./gradlew installDebug
```

No Windows, use `gradlew.bat installDebug`.

### 4. Testes

```bash
./gradlew test
```

| Comando | Resultado |
|---|---|
| `./gradlew test` | Executa os testes unitários dos dois módulos |
| `./gradlew koverHtmlReport` | Gera o relatório de cobertura em `build/reports/kover` de cada módulo |
| `./gradlew :core:pitest` | Executa os testes de mutação das regras de negócio e gera o relatório em `core/build/reports/pitest` |

## Arquitetura MVVM

### Módulos

| Módulo | Conteúdo |
|---|---|
| `core` | Regras de negócio em Kotlin puro, sem dependência do Android: pendências, capacidade, validação, alertas de prazo, resumo, filtros e credenciais |
| `app` | Aplicativo Android: telas em Compose, ViewModels, Room e Firebase Authentication |

### Estrutura de pastas

```
core/src/main/kotlin/br/edu/iftm/contextpriority/core/
├── Task.kt                 Pendência, contexto, prioridade, etapa, status e título validado
├── Capacity.kt             Limite de cada contexto e regra de vaga
├── Draft.kt                Validação do formulário de pendência
├── Urgency.kt              Alerta de prazo e tempo restante
├── Board.kt                Carga de cada contexto, resumo global e lista de atenção
├── Filter.kt               Filtros rápidos e ordem da lista
└── Credentials.kt          Validação de login e cadastro

app/src/main/java/br/edu/iftm/contextpriority/
├── ContextPriorityApp.kt   Application que guarda as dependências
├── AppContainer.kt         Cria o banco, a autenticação e o relógio uma única vez
├── MainActivity.kt         Ponto de entrada, aplica o tema, o idioma e a navegação
├── data/                   Model
│   ├── Auth.kt             Autenticação pelo Firebase
│   ├── Stores.kt           Repositórios de pendências e de limites
│   ├── Time.kt             Relógio com um pulso a cada 30 segundos
│   └── local/              Room: entidades, DAOs, banco e conversão para o domínio
└── ui/                     View e ViewModel
    ├── BoardFlow.kt        Junta pendências, limites e relógio em um único fluxo
    ├── auth/               Login e cadastro
    ├── dashboard/          Painel
    ├── tasks/              Lista de pendências
    ├── editor/             Cadastro e edição de pendência
    ├── capacity/           Capacidade e saída da conta
    ├── components/         Componentes, nomes, cores e datas compartilhados
    ├── navigation/         Rotas tipadas com @Serializable e barra de abas
    └── theme/              Cores, tipografia e formas
```

Os textos da interface ficam em `res/values/strings.xml`, e o código usa apenas `stringResource`.

### Responsabilidades

| Camada | Responsabilidade | Arquivos |
|---|---|---|
| Model | Representa os dados e as regras de negócio. As regras ficam no módulo `core` em funções puras. Os repositórios são o único ponto de acesso ao Room e ao Firebase. | `core/`, `data/` |
| ViewModel | Mantém o estado da tela em um `StateFlow`, aplica as regras do `core` e chama os repositórios dentro do `viewModelScope`. | `*ViewModel.kt` |
| View | Funções `@Composable` que exibem o estado com `collectAsStateWithLifecycle()` e repassam os eventos do usuário ao ViewModel. Não contêm regra de negócio. | `*Screen.kt` |

O Model devolve apenas tipos do domínio, e a conversão para textos, cores e datas acontece em `ui/components`.

As dependências são criadas uma única vez no `AppContainer`, sem biblioteca de injeção de dependência. Os ViewModels recebem os repositórios pelo construtor, o que permite testá-los com versões em memória.

### Fluxo de estado

O fluxo de dados é unidirecional:

```
  View  ──── evento ────▶  ViewModel  ──── chamada suspend ────▶  Repository  ────▶  Room
   ▲                          │                                       │
   └──── novo estado ─────────┘◀──────── Flow com os dados ───────────┘
```

Exemplo ao tocar no status de uma pendência na lista:

1. O usuário toca em "Pendente" numa linha da `TasksScreen`.
2. A tela chama `viewModel.advance(task)`.
3. O `TasksViewModel` pergunta ao `Workload` se a próxima etapa cabe no limite do contexto. Se não couber, publica o contexto cheio no estado e a tela mostra o aviso.
4. Se couber, o ViewModel grava a pendência na nova etapa pelo `TaskStore`, que salva no Room.
5. O Room emite a lista atualizada. O `boardOf` junta pendências, limites e relógio, e o ViewModel publica o novo `TasksUiState`.
6. A lista, o painel e a capacidade são recompostos com os valores novos.

### Persistência

Room:

| Tabela | Chave | Campos |
|---|---|---|
| `tasks` | `id` (autoincremento) | `ownerId`, `title`, `context`, `priority`, `deadline`, `stage`, `completedAt`, `createdAt` |
| `capacities` | `ownerId` + `context` | `limit` |

- As pendências e os limites são separados por usuário pelo `uid` do Firebase.
- As datas são guardadas em milissegundos e convertidas para o domínio uma única vez, na leitura.
- Um contexto sem linha em `capacities` usa o limite inicial.
- O esquema do banco é exportado em `app/schemas`.

## Integração com o Firebase Authentication

### Dependências

- Plugin `com.google.gms.google-services`, que lê o `google-services.json`
- `firebase-bom` e `firebase-auth`
- `kotlinx-coroutines-play-services`, que permite usar `.await()` nas `Task` do Firebase

### AuthGateway

Os ViewModels dependem da interface `AuthGateway` e não acessam o Firebase diretamente. A implementação `FirebaseAuthGateway` conversa com o Firebase, e a `UnconfiguredAuthGateway` é usada quando o projeto não tem o `google-services.json`.

| Ação | Método do Firebase |
|---|---|
| Cadastro | `createUserWithEmailAndPassword()` seguido de `updateProfile()` para salvar o nome |
| Login | `signInWithEmailAndPassword()` |
| Logout | `signOut()` |
| Verificação de sessão | `currentUser` |

As funções são `suspend` e retornam `Result<Account>`. Quando uma chamada falha, a falha vira uma `AuthException` com o enum `AuthFailure`, e a tela exibe a mensagem correspondente do `strings.xml`.

### Redirecionamento após o login

Quando o login ou o cadastro termina com sucesso, o `AuthViewModel` preenche o campo `account` do estado. A tela observa esse valor e navega para a área logada, removendo as telas de acesso da pilha. Com isso, o botão voltar não retorna ao login.

Ao abrir o app, se `currentUser` não for nulo, o painel é definido como tela inicial.

## Testes e qualidade

> [!NOTE]
> O Context Priority foi desenvolvido com um novo método de habilidades (skills) para trabalhar com o Cowork, seguindo o [ub-mode](https://github.com/unclebob/ub-mode). Foi um teste de produção que fiz por curiosidade, para ver como esse método se sairia num aplicativo completo, das regras de negócio às telas.

### Método

Cada regra passou pelo mesmo ciclo antes de virar commit:

```
1. Teste que falha     escrito antes do código e falhando pelo motivo esperado
2. Menor mudança       só o necessário para o teste passar
3. Portões             cobertura, pontuação CRAP abaixo de 10 e testes de mutação
4. Refatoração         estrutura melhorada com os testes garantindo o comportamento
5. Commit              o que mudou, por que mudou e como foi verificado
```

As regras de negócio ficam em funções puras no módulo `core`, e os estados inválidos não podem ser escritos: uma pendência concluída sempre tem data de conclusão, e título e limite só existem depois de validados.

### Suítes de teste

```
core   52 testes
  TaskTest                  8   título, status e mudança de etapa
  CapacityTest              7   limites e vagas por contexto
  DraftTest                11   validação do formulário e regras da edição
  UrgencyTest               7   alerta de prazo e tempo restante
  BoardTest                 7   carga dos contextos, resumo global e lista de atenção
  FilterTest                7   filtros rápidos e ordem da lista
  CredentialsTest           5   validação de login e cadastro

app    40 testes
  MappersTest               5   conversão entre o Room e o domínio
  AuthTest                  5   Firebase sem configuração e tradução dos erros
  AuthViewModelTest         6   validação e envio do login e do cadastro
  DashboardViewModelTest    3   painel em tempo real acompanhando o relógio
  TasksViewModelTest        5   filtros, avanço de etapa e bloqueio por limite
  EditorViewModelTest       7   cadastro, edição, prazo e exclusão
  CapacityViewModelTest     3   ajuste dos limites e saída da conta
  LabelsTest                6   nomes, cores, mensagens e datas das telas
```

### Portões de qualidade

```
Portão               Ferramenta              Resultado
Testes unitários     JUnit                   92 de 92 passando
Cobertura do core    Kover (motor JaCoCo)    100% das linhas e 97,8% dos desvios
Complexidade         CRAP sobre o Kover      nenhuma função com CRAP 10 ou mais
Mutação do core      PIT                     136 mutantes mortos e 0 sobreviventes reais
```

- A pontuação CRAP considera o Model e os ViewModels. As funções `@Composable` ficam de fora porque o projeto não tem testes de interface.
- Os 33 mutantes restantes vêm de código gerado pelo compilador do Kotlin: métodos de acesso que nada chama, trechos da biblioteca padrão embutidos e checagens de nulo inseridas automaticamente.
- Durante o desenvolvimento, os mutantes sobreviventes apontaram dois testes que passavam por coincidência e uma regra de ordenação que não mudava o resultado, que foi removida.

## Tecnologias

- Kotlin 2.2
- Jetpack Compose com Material 3
- ViewModel e StateFlow
- Navigation Compose com rotas tipadas
- Room com KSP
- Firebase Authentication
- Kotlin Coroutines e Flow
- JUnit e kotlinx-coroutines-test
- Kover e PIT
