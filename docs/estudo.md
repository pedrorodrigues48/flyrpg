# Roteiro de estudo do FlyRPG

> **Como usar:** um pedaço por sessão (20 a 30 minutos). Marque `[x]` quando terminar.
> Em cada sessão a ordem é sempre a mesma:
>
> 1. **Prever.** Leia o arquivo e escreva (ou diga) o que o código faz *antes* de rodar qualquer coisa.
> 2. **Pergunta.** Responda com suas palavras. Se travar, releia só o trecho indicado.
> 3. **Quebrar de propósito.** Estrague uma linha, rode `./testar.cmd` e veja **qual teste acusa**. Depois desfaça com `git restore <arquivo>`.
>
> Antes de começar, tenha lido o [mapa geral](arquitetura.md). Para ver o programa funcionando, siga o [passo a passo](como-testar.md).
> Regra da quebra: mexa num arquivo só por vez e sempre desfaça antes de ir para a sessão seguinte.

Os testes são o seu mapa: cada regra tem um arquivo `*Test.java` com o mesmo nome, em `src/test/java/br/com/flyrpg/...`. Leia o teste **antes** do código: ele diz o que a regra promete.

---

## Parte 1 · As regras do jogo (Java puro, sem Spring)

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

## Parte 2 · A API (Spring) em volta das regras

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

## Parte 3 · Campanha e mestre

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
  - Lembrete honesto: a tabela de orçamento de XP foi digitada de memória a partir do SRD 5.2. Se for usar de verdade, confira com o documento oficial.

## Parte 4 · A mesa ao vivo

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
  - Quebrar: troque `LARGURA` do mapa para 21. Quais testes mostram que a grade é 20×15?

## Parte 5 · As telas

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
