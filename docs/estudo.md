# Roteiro de estudo do FlyRPG

> **Comece pelas 4 partes para dominar**, nesta ordem: Diário, Rolador de dados, Login e Mesa ao vivo. São as que você precisa saber explicar linha por linha. O resto do roteiro vem depois e é opcional.
>
> **Como usar:** uma sessão por vez (20 a 30 minutos). Marque `[x]` quando terminar.
>
> 1. **Prever.** Leia o arquivo e diga o que ele faz *antes* de rodar qualquer coisa.
> 2. **Explicar.** Feche o arquivo e responda com suas palavras. Travou? Releia só aquele trecho.
> 3. **Quebrar de propósito.** Estrague a linha indicada, rode os testes e veja **qual acusa**. Depois desfaça com `git restore <arquivo>`.
>
> Regra da quebra: um arquivo só por vez, e sempre desfaça antes da sessão seguinte. Confira com `git status`: não pode sobrar nada seu.
>
> Para rodar só os testes de uma parte, sem esperar todos: `./mvnw clean test -Dtest=DiarioApiTest`. O Docker precisa estar aberto.
>
> Antes de começar, tenha lido o [mapa geral](arquitetura.md). Para ver o programa funcionando, siga o [passo a passo](como-testar.md).

Nos caminhos abaixo, `J` é `src/main/java/br/com/flyrpg/`, `T` é `src/test/java/br/com/flyrpg/` e `F` é `frontend/src/`.

---

# As 4 partes para dominar

## Parte 1 · Diário

**Por que primeiro:** é o menor caminho completo do projeto, da tela ao banco. Tudo o que vem depois repete este desenho.

- [ ] **Sessão 1.1 · Da tabela ao serviço**
  1. `src/main/resources/db/migration/V7__criar_diario.sql`: a tabela
  2. `J diario/Anotacao`: a linha da tabela, em Java
  3. `J diario/AnotacaoRepository`: as consultas
  4. `J diario/DiarioService`: as regras e a transação
- [ ] **Sessão 1.2 · Do serviço à tela**
  1. `J diario/dto/PedidoDeAnotacao` e `J diario/dto/AnotacaoDto`: o que entra e o que sai
  2. `J diario/DiarioController`: os endereços
  3. `F paginas/personagem/Diario.tsx`: a tela, que salva sozinha
- [ ] **Sessão 1.3 · Testes e quebra**
  - **Os testes:** `T diario/DiarioApiTest` e `F paginas/personagem/Diario.test.tsx`
  - **Quebrar:** em `DiarioService`, no método `buscar`, troque `anotacoes.findByIdAndPersonagemId(anotacaoId, personagemId)` por `anotacoes.findById(anotacaoId)`. Antes de rodar, diga qual teste vai cair e com qual código de resposta.
- [ ] **Sessão 1.4 · Perguntas de banca**
  1. Acompanhe um `PUT` numa anotação: por quais classes ele passa, em ordem, e o que cada uma decide?
  2. O método `reescrever` do serviço nunca chama `save`. Como a mudança chega ao banco?
  3. O que impede uma pessoa de ler o diário de outra? E de ler a própria anotação pelo endereço de outro personagem dela?
  4. Por que existe um `AnotacaoDto`, em vez de devolver a `Anotacao` direto?
  5. Onde o título vazio é recusado, e como o erro chega à tela no campo certo?
  6. O que muda com `@Transactional(readOnly = true)`?
  7. Quem garante que a tabela e a classe combinam, e quando isso é conferido?
  8. A tela salva sozinha. O que acontece se a internet cair no meio?

## Parte 2 · Rolador de dados

**Por que agora:** é regra pura, sem banco nem Spring, e mostra como testar algo que é aleatório.

- [ ] **Sessão 2.1 · A regra**
  1. `J dados/FonteAleatoria` e `J dados/FonteAleatoriaPadrao`: de onde vem o acaso
  2. `J dados/Modo`: normal, vantagem e desvantagem
  3. `J dados/ExpressaoDeDados`: comece pelo método `ler`; `"2d6+3"` vira grupos e bônus. Os outros métodos (`vezes`, `mais`, `media`) servem às magias e podem ficar para depois
  4. `J dados/Rolador` e `J dados/Rolagem`: a conta e o resultado
- [ ] **Sessão 2.2 · O serviço e o histórico**
  1. `src/main/resources/db/migration/V2__criar_rolagem.sql` e `V12__rolagem_na_campanha.sql`
  2. `J dados/RolagemSalva` e `J dados/RolagemSalvaRepository`
  3. `J dados/dto/PedidoDeRolagem`, `J dados/RolagemService` e `J dados/RolagemController`
- [ ] **Sessão 2.3 · A tela**
  1. `F dados/contexto.ts`, `F dados/ProvedorDaBandeja.tsx` e `F dados/Bandeja.tsx`
- [ ] **Sessão 2.4 · Testes e quebra**
  - **Os testes:** `T dados/FonteFixa`, `T dados/RoladorTest`, `T dados/ExpressaoDeDadosTest`, `T dados/RolagemApiTest`, `T dados/RolagensDaMesaApiTest`, `F dados/Bandeja.test.tsx`
  - **Quebrar:** em `Rolador.rolar`, na soma do total, troque `if (!dado.descartado())` por `if (true)`. Só nos testes dos dados caem 4, em dois arquivos. Antes de rodar, diga quais e que total cada um vai mostrar. E por que o teste do 20 natural não cai?
- [ ] **Sessão 2.5 · Perguntas de banca**
  1. Por que o dado é rolado no servidor, e não no navegador?
  2. Como testar uma coisa aleatória sem que o teste falhe às vezes?
  3. Por que `FonteAleatoria` é uma interface? Que princípio é esse?
  4. O que acontece com `1d20+5`, passo a passo, dentro de `ExpressaoDeDados.ler`?
  5. Alguém manda `999999d999999`. Onde isso para, e por que importa?
  6. Por que vantagem em `2d20` é recusada?
  7. Na vantagem com dois números iguais, qual dado é descartado?
  8. Uma rolagem secreta do mestre: quem confere que é o mestre, e o que o jogador recebe?

## Parte 3 · Login

**Por que agora:** é a parte que mais cai em entrevista. Leia linha por linha.

- [ ] **Sessão 3.1 · Criar conta e entrar**
  1. `src/main/resources/db/migration/V1__criar_usuario.sql` e `V34__versao_do_login.sql`
  2. `J conta/Usuario` e `J conta/UsuarioRepository`
  3. `J conta/dto/PedidoDeCadastro` e `J conta/dto/PedidoDeLogin`
  4. `J conta/ContaController` e `J conta/ContaService`: leia `cadastrar` e `entrar`
  5. `J conta/EmissorDeToken` e `J comum/seguranca/PropriedadesDoToken`
- [ ] **Sessão 3.2 · Cada requisição depois do login**
  1. `J comum/seguranca/ConfiguracaoDeSeguranca`: o que é aberto e o que pede token
  2. `J conta/ConferenciaDoLogin`: o login ainda vale?
  3. `J comum/seguranca/UsuarioLogado` e `J comum/seguranca/ResolvedorDeUsuarioLogado`: como o controller recebe quem chamou
- [ ] **Sessão 3.3 · Proteger a conta**
  1. `J conta/LimiteDeTentativas`: 5 erros, 5 minutos
  2. `J conta/ContaService`: agora `trocarSenha`, `conferirSenha` e `embaralhar`
  3. `J conta/ApagarContaService`: leia só para saber o que ele confere antes
- [ ] **Sessão 3.4 · A tela**
  1. `F api/cliente.ts` (o token e o que fazer com um 401), `F sessao/ProvedorDeSessao.tsx`, `F sessao/RotaProtegida.tsx` e `F paginas/acesso/Acesso.tsx`
- [ ] **Sessão 3.5 · Testes e quebra**
  - **Os testes:** `T conta/ContaApiTest`, `T conta/LimiteDeTentativasTest`, `T conta/MinhaContaApiTest`, `F paginas/acesso/Acesso.test.tsx`. O `T comum/seguranca/QuemPodeOQueTest` confere quem pode chamar cada rota da API.
  - **Quebrar:** em `ConferenciaDoLogin`, apague a linha `.filter(usuario -> usuario.getVersaoDoLogin() == versaoDoToken.intValue())`. Só 1 teste cai. Antes de rodar, diga qual, e que perigo real ele evita.
- [ ] **Sessão 3.6 · Perguntas de banca**
  1. O que fica guardado no banco no lugar da senha? Por que BCrypt, e não SHA-256?
  2. O que há dentro do token? Quem tem o token consegue ler? Consegue mudar?
  3. Se a API não guarda sessão, como trocar a senha derruba os outros aparelhos? Quanto isso custa por requisição?
  4. Por que e-mail sem conta e senha errada dão a mesma resposta? O FlyRPG esconde mesmo quais e-mails têm conta? Olhe também o cadastro.
  5. O limite conta por e-mail **e** endereço. O que daria errado contando só por e-mail? E só por endereço?
  6. Por que `contar` vem antes de conferir a senha, e não depois do erro?
  7. Qual a diferença entre 401 e 403? Dê um exemplo de cada no FlyRPG.
  8. Por que o CSRF está desligado, e em que caso isso seria um erro?
  9. O token fica no `localStorage`. Que ataque isso facilita, e qual seria a alternativa?
  10. Se a chave que assina os tokens vazar, o que alguém consegue fazer? O que você faria?

## Parte 4 · Mesa ao vivo

**Por que por último:** junta as outras três. Uma rolagem (parte 2) avisa quem está logado (parte 3) e a tela busca de novo pelo caminho normal (parte 1).

- [ ] **Sessão 4.1 · Quem está na sala**
  1. `J mesa/SalaDaMesa`: só listas e filtros, sem rede
  2. `T mesa/SalaDaMesaTest`
- [ ] **Sessão 4.2 · Entrar na mesa**
  1. `J mesa/ConfiguracaoDoWebSocket`
  2. `J mesa/EntradaNaMesa`: o token e a campanha são conferidos aqui
- [ ] **Sessão 4.3 · Avisar**
  1. `J comum/EventoDaMesa`
  2. `J dados/RolagemService`, no método `salvar`: quem publica o evento
  3. `J mesa/MesaHandler`: quem ouve e manda para as conexões
- [ ] **Sessão 4.4 · A tela**
  1. `F mesa/ProvedorDaMesa.tsx` e `F mesa/contextoDaMesa.ts`
  2. `F paginas/campanha/ChatDaMesa.tsx`: quem usa
- [ ] **Sessão 4.5 · Testes e quebra**
  - **Os testes:** `T mesa/SalaDaMesaTest`, `T mesa/MesaHandlerTest`, `F mesa/mesa.test.tsx`. No navegador, com duas pessoas: `frontend/e2e/mesa.spec.ts`.
  - **Quebrar:** em `SalaDaMesa.destinatarios`, apague a linha `.filter(p -> !soMestre || p.mestre())`. Antes de rodar, diga qual teste cai e o que um jogador passaria a receber.
- [ ] **Sessão 4.6 · Perguntas de banca**
  1. Por que WebSocket, e não perguntar ao servidor a cada segundo? O que cada um custa?
  2. O aviso diz só `{ "tipo": "rolagem" }`. Por que não mandar a rolagem junto?
  3. Por que o aviso só sai depois que a transação grava (`AFTER_COMMIT`)? O que aconteceria sem isso?
  4. Por que o token vai no endereço da conexão, e que risco isso traz?
  5. O mestre tira um jogador da campanha com a tela dele aberta. O que acontece com a conexão, e quem faz isso?
  6. Por que `SalaDaMesa` usa `compute`, e não `get` seguido de `put`?
  7. Para que serve o `synchronized` de `avisarPresenca`? Por que a trava é por campanha?
  8. A conexão caiu por 10 segundos. Como a tela recupera o que perdeu?
  9. Se o FlyRPG rodasse em dois servidores, o que pararia de funcionar na mesa, e o que resolveria?

---

# Opcional · O resto do projeto

As sessões abaixo não são necessárias para apresentar as 4 partes. A ordem é uma sugestão. Leia o teste **antes** do código: ele diz o que a regra promete. As sessões 9 e 13 repetem assuntos das partes 3 e 4: pule se já estudou.

## Opcional A · As regras do jogo (Java puro, sem Spring)

Pasta: `src/main/java/br/com/flyrpg/regras/dnd5e/`. Nada aqui conhece banco, HTTP ou login. É o coração do projeto.

- [ ] **Sessão 1 · Atributos e modificadores**
  - Ler: `ModificadoresTest` → `Modificadores` → `Atributos`
  - Prever: qual o modificador de um atributo 8? E de 15? E de 10 e 11?
  - Pergunta: por que o modificador de 9 é −1 e não 0 (o que a divisão faz com números negativos)?
  - Quebrar: em `Modificadores`, troque o arredondamento para baixo por uma divisão simples. Qual teste acusa, e com qual atributo?

- [ ] **Sessão 2 · Proficiência e perícias**
  - Ler: `ProficienciaTest` → `Proficiencia` → `Pericia`
  - Prever: qual o bônus de proficiência no nível 4? E no 5? E no 9?
  - Pergunta: o que muda na perícia de quem tem **especialização**?
  - Quebrar: mude o nível em que o bônus sobe de +2 para +3. Quais testes caem?

- [ ] **Sessão 3 · A ficha que se calcula sozinha**
  - Ler: `CalculadoraDeFichaTest` → `CalculadoraDeFicha` → `Ficha`
  - Prever: para o Thorin (Anão da Colina, Guerreiro, CON 14 com bônus racial), quantos PV no nível 1? E a CA sem armadura?
  - Pergunta: de onde vêm os dados que a calculadora recebe (`DadosDaFicha`)? Ela guarda alguma coisa?
  - Quebrar: some 1 à CA sem armadura. Que teste acusa e o que ele conferia?

- [ ] **Sessão 4 · Criar personagem e subir de nível**
  - Ler: `CriadorDePersonagemTest` → `CriadorDePersonagem`, depois `SubidaDeNivelTest` → `SubidaDeNivel`
  - Prever: ao subir para o nível 2, o que o Guerreiro ganha? E no nível 4?
  - Pergunta: por que existe `RegraVioladaException`? Quem a transforma em resposta HTTP (dica: `comum/TratadorDeErros`)?
  - Quebrar: remova a validação que impede escolher a mesma perícia duas vezes (ou aceite um atributo fora do conjunto padrão). Qual teste avisa?

- [ ] **Sessão 5 · PV, condições e descansos**
  - Ler: `PontosDeVidaTest` → `PontosDeVida`, `CondicoesTest` → `Condicoes`, `DescansoTest` → `Descanso`
  - Prever: com 5 PV temporários e 8 de dano, quanto sobra de PV temporário e de PV normal?
  - Pergunta: o que um descanso curto recupera e o que só o descanso longo recupera?
  - Quebrar: faça o dano ignorar os PV temporários. Quais testes caem?

- [ ] **Sessão 6 · Magias, espaços e concentração**
  - Ler: `EspacosTest` → `Espacos` → `TabelaDeEspacos`, depois `ConjuracaoTest` → `Conjuracao`, `Concentracao`
  - Prever: um mago de nível 1 quantas magias de nível 1 pode conjurar antes de descansar? E uma magia lançada "como ritual"?
  - Pergunta: ao sofrer dano, qual é a CD da salvaguarda de concentração?
  - Quebrar: faça o ritual gastar espaço de magia. Qual teste acusa?

- [ ] **Sessão 7 · Inventário, peso e moedas**
  - Ler: `InventarioTest`, `BolsaTest`, `CargaTest` → `Inventario`, `Bolsa`, `Carga`, `Moeda`
  - Prever: com FOR 15, qual a capacidade de carga em libras (FOR × 15)? Em que estados o personagem fica ao passar da capacidade e ao passar do limite de empurrar (FOR × 30)?
  - Pergunta: o que a *regra variante* de sobrecarga muda (FOR × 5 e FOR × 10)? Quantas moedas pesam uma libra (veja `Moeda`)?
  - Quebrar: em `Carga`, troque `CAPACIDADE_POR_FORCA` de 15 para 10. Qual teste cai?

## Opcional B · A API (Spring) em volta das regras

- [ ] **Sessão 8 · Uma requisição de ponta a ponta**
  - Ler: `personagem/PersonagemController` → `PersonagemService` → `PersonagemRepository`, e o teste `PersonagemApiTest` (ou o `ApiTest` base, em `src/test/java/br/com/flyrpg/`)
  - Prever: o que acontece, em ordem, quando o navegador faz `GET /api/personagens/1`? (token → controller → service → banco → regra → DTO)
  - Pergunta: por que o controller não calcula nada? E por que o service chama `CalculadoraDeFicha` em vez de ter a conta dentro dele?
  - Quebrar: no service, remova a checagem de que o personagem é do usuário logado. Qual teste de permissão acusa (deve devolver 403/404 e passa a devolver 200)?

- [ ] **Sessão 9 · Login e segurança**
  - Ler: `conta/` (cadastro e login), `comum/seguranca/ConfiguracaoDeSeguranca`, `UsuarioLogado`, `ResolvedorDeUsuarioLogado`
  - Prever: o que o token JWT carrega? Quem confere a assinatura a cada requisição?
  - Pergunta: por que a senha nunca é guardada como texto? Que rotas ficam abertas sem token e por quê (compêndio, `/ws/**`)?
  - Quebrar: em `ConfiguracaoDeSeguranca`, libere `/api/**` sem login. Quais testes de "401 sem token" caem?

- [ ] **Sessão 10 · O banco e as migrações**
  - Ler: `src/main/resources/db/migration/` do `V1` ao `V3`, depois `V10` (campanha) e `V22` (mapa)
  - Prever: quais tabelas nascem em cada migração e quais ligações (`references`) elas têm?
  - Pergunta: o que o Flyway faz que o Hibernate sozinho não faria? Por que `ddl-auto: validate`?
  - Quebrar: renomeie uma coluna numa entidade (não na migração). O que o teste de contexto diz ao subir? (Desfaça depois.)

## Opcional C · Campanha e mestre

- [ ] **Sessão 11 · Papéis: mestre e jogador**
  - Ler: `campanha/CampanhaService` (`membroDe` e `doMestre`), `Membro`, `Papel`, e `CartoesApiTest`
  - Prever: quem pode ver o PV exato de todos? O que o jogador vê no lugar?
  - Pergunta: por que **todo** service começa chamando `membroDe` ou `doMestre`? O que quebra se um esquecer?
  - Quebrar: em `SessaoService.criar`, troque `doMestre` por `membroDe`. Que teste de "jogador não cria sessão" acusa?

- [ ] **Sessão 12 · Encontros e iniciativa**
  - Ler: `OrcamentoDeEncontroTest` → `OrcamentoDeEncontro`, `TurnosTest` → `Turnos`, depois `combate/CombateService`
  - Prever: três goblins contra um grupo de dois personagens de nível 1: qual a dificuldade? Quem age primeiro com iniciativas 15, 12 e 12?
  - Pergunta: como o rastreador esconde o PV dos monstros do jogador mas mostra a faixa ("Ferido")? (veja `FaixaDePv`)
  - Quebrar: troque o desempate da iniciativa. Que teste de `Turnos` acusa?

## Opcional D · A mesa ao vivo

- [ ] **Sessão 13 · O WebSocket: avisar, não transportar**
  - Ler: `comum/EventoDaMesa` → `mesa/SalaDaMesa` (e `SalaDaMesaTest`) → `mesa/EntradaNaMesa` → `mesa/MesaHandler`
  - Prever: um jogador conecta com o token certo mas de **outra** campanha. O que acontece? E a rolagem secreta: quem recebe o aviso?
  - Pergunta: por que o servidor manda só `{ tipo: "rolagem" }` e a tela busca os dados de novo por REST, em vez de mandar a rolagem pelo socket?
  - Quebrar: em `SalaDaMesaTest`, o teste "todos ouvem o evento mas só o mestre ouve o secreto" depende de `destinatarios`. Faça `destinatarios` ignorar `soMestre` e veja o teste acusar.

- [ ] **Sessão 14 · Quem escreve, quem avisa**
  - Ler: `RolagemService.salvar` (onde nasce o evento), `chat/ChatService`, `handout/HandoutService`, e seus testes `ChatApiTest` e `HandoutApiTest`
  - Prever: um handout escondido: o jogador consegue pedir a imagem dele pela URL direta? Qual o código da resposta?
  - Pergunta: por que o evento é publicado dentro da transação mas só enviado depois do commit (`@TransactionalEventListener(AFTER_COMMIT)` no `MesaHandler`)?
  - Quebrar: em `HandoutService.imagem`, remova o `if` que esconde handouts não revelados. Qual teste cai?

- [ ] **Sessão 15 · Agenda e mapa: regras pequenas e puras**
  - Ler: `ResumoDaAgendaTest` → `ResumoDaAgenda`, `GradeDoMapaTest` → `GradeDoMapa`, e `mapa/MapaService`
  - Prever: três pessoas, duas marcam sexta à noite e uma marca sábado à tarde: qual o melhor horário? E se empatar?
  - Pergunta: por que `ResumoDaAgenda` e `GradeDoMapa` não usam banco? Quem decide quem pode mover cada ficha?
  - Quebrar: em `GradeDoMapa`, troque `PADRAO` de 20×15 para 21×15. Quais testes mostram o tamanho certo?

## Opcional E · As telas

- [ ] **Sessão 16 · Como a tela fala com a API**
  - Ler: `frontend/src/api/cliente.ts`, `api/fly.ts`, `util/usarDados.ts` (`useCarregar` e `useAcao`), `testes/apiFalsa.ts`
  - Prever: o que `useCarregar` mostra enquanto recarrega? Para que serve o `valeAinda`?
  - Pergunta: por que as telas não calculam regra nenhuma?
  - Quebrar: em um teste de tela (por exemplo `SessoesDaMesa.test.tsx`), mude uma rota do `apiFalsa`. Que mensagem o teste dá?

- [ ] **Sessão 17 · Temas e o ao vivo na tela**
  - Ler: `frontend/src/styles/tokens.css` e `styles/temas/`, `tema/tema.ts` e `tema.test.tsx`, depois `mesa/contextoDaMesa.ts` e `mesa/ProvedorDaMesa.tsx`
  - Prever: o que o teste de tokens verifica? O que a tela faz quando o WebSocket cai (`useBuscaDeReserva`)?
  - Pergunta: por que nenhum componente usa cor fixa? O que seria preciso para criar um tema novo (um sistema de horror, por exemplo)?
  - Quebrar: use `color: #fff` num `.module.css`... e depois use `var(--ds-inexistente)`. Qual dos dois o `tema.test.tsx` acusa?

---

## Fechando

Quando terminar as 17 sessões, escolha **uma** regra do SRD que ainda não existe no projeto (ideias: dano de queda, cobertura, cargas de itens mágicos), escreva primeiro o teste que a descreve e só depois o código. Se aparecer vontade de inventar funcionalidade nova no meio do estudo, anote em `docs/ideias.md` e volte ao roteiro.
