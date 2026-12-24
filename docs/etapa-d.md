# Etapa D (Ecossistema)

Este arquivo é a **fonte da verdade do progresso**. Para continuar numa conversa nova, diga: **"segue o docs/etapa-d.md"**.
Antes de mexer em qualquer coisa, leia também `docs/arquitetura.md` e a seção [Decisões](#decisões) daqui.

Branch: `feat/etapa-d` (sai da `main`). **Sem merge na `main` até o Pedro testar.** Push da branch liberado ao fim de cada bloco.

## Blocos

### Parte 1 · Base
- [x] 1 · GitHub Actions rodando os testes da API e das telas a cada push
- [x] 2 · Tabela `conteudo` (SRD e conteúdo do usuário: dono, origem, fonte, permissões e efeitos). Migrar o catálogo atual e também os itens próprios e os monstros próprios que já existem, sem quebrar personagens e campanhas, com teste da migração. Componentes únicos de lista e de formulário para todos os tipos

**Parada: fim do bloco 2**

### Parte 2 · Jogar de verdade (cada bloco já entrega o "Criar" do seu tipo)
- [x] 3 · Ataques na ficha: dano e propriedades das armas, bônus calculado, 1 clique rola ataque e dano, crítico, vantagem ou desvantagem vinda das condições. Criar arma
- [x] 4 · Todas as magias do SRD 5.1 (319) com descrição; conjurar já rola ataque, dano ou cura e mostra a CD. Criar magia
- [x] 5 · Todos os monstros do SRD 5.1 (334) com ações; o mestre rola pelo rastreador e aplica o dano no alvo, com resistência, imunidade e vulnerabilidade. Criar monstro

**Parada: fim do bloco 5**

- [x] 6 · Equipamentos que faltam (237 na fonte) e itens mágicos (362 na fonte), com sintonia (máximo 3) e bônus entrando na ficha. Criar item
- [x] 7 · Uma subclasse por classe (as 12 do SRD), descrição das características e contador de usos que volta no descanso certo. Criar subclasse
- [x] 8 · Multiclasse, talentos, inspiração, idiomas, ferramentas, XP ou marcos, e desfazer o último nível. Criar talento

**Parada: fim do bloco 8**

### Parte 3 · Fechar o conteúdo do usuário
- [x] 9 · Criar raça e antecedente dentro da criação de personagem, e revisar para todos os tipos funcionarem igual na criação, na ficha, ao subir de nível, no inventário e nos encontros
- [x] 10 · Liberar para uma campanha, com aprovação do mestre. Importar e exportar em JSON a partir das próprias listas, com modelo pronto e erros claros

**Parada: fim do bloco 10**

### 10b · Lacunas de jogo
- [x] Mestre informado: se um conteúdo aprovado for editado, o mestre vê "editado depois da aprovação", com o que mudou, e pode manter ou tirar. No Escudo do Mestre, aparece quem está usando conteúdo próprio não aprovado. Nada disso trava o jogador
- [x] Equipamento inicial da classe e do antecedente na criação do personagem, com as escolhas do SRD
- [x] Texto dos traços das raças do SRD na ficha, traduzido
- [x] Beber poção pelo inventário: rola a cura, aplica e gasta uma
- [x] Cargas dos itens mágicos, com recarga ao amanhecer (descanso longo, com botão para ajustar)
- [x] Destruição Divina gastando o espaço de magia no ataque
- [x] O mestre dá XP ou inspiração ao grupo pela campanha

### Parte 4 · Mesa e mestre
- [x] 11 · Combate: jogador rola a própria iniciativa, condições com duração em rodadas, aviso de concentração, registro do combate e desfazer
- [x] 12 · Mapa: imagem de fundo, tamanho da grade, fichas de monstros, névoa que o mestre revela, régua e marcar um ponto para todos
- [x] 13 · Loja da campanha, baú do grupo e gerador de tesouro
- [x] 14 · Preparação: tabelas aleatórias próprias, calendário do mundo e resumo "na última sessão..."
- [x] 15 · Personagens prontos para começar em 1 minuto, duplicar personagem, exportar e importar em JSON, ficha em PDF

**Parada: fim do bloco 15**

### 15b · Duas ações ao mesmo tempo no mesmo personagem
- [x] Provar com duas transações de verdade se uma ação grava por cima da outra. Se sim, corrigir em tudo o que muda o personagem, sem travamento mútuo e sem o jogador perder a ação dele

### Parte 5 · Acabamento
- [x] 16 · Conta: trocar senha, limite de tentativas de login, baixar meus dados e apagar conta
- [x] 17 · Instalar no celular como app (PWA), com a ficha abrindo sem internet só para leitura
- [x] 18 · Item 4 "Qualidade" da Evolução do design (instruções locais do projeto): fazer o que faltar
- [x] 19 · Testes de ponta a ponta dos fluxos principais (usar o Edge já instalado, sem baixar navegador) e revisão de segurança e de desempenho
- [x] 20 · README com prints, `docs/como-testar.md` e `docs/estudo.md` atualizados

**Parada: fim do bloco 20**

## Conteúdo do usuário (homebrew ou do livro que a pessoa tem)

- NÃO é uma área separada do site: fica junto de cada coisa, no lugar onde se usa.
- Toda lista ou busca (magias, itens, armas, monstros, raças, subclasses, antecedentes, talentos) tem um botão "Criar" ali mesmo, ex.: "Criar magia" na tela de magias. Ao salvar, já aparece na lista e o usuário continua de onde estava, sem perder o que preencheu.
- SRD e conteúdo próprio aparecem na mesma lista e funcionam igual, com etiqueta discreta ("Meu", "Da campanha" ou o nome da fonte) e filtro por origem.
- Se a busca não achar nada, oferecer "Criar '<o que foi digitado>'".
- Formulário curto: só o essencial aparece, o resto fica em "Mais opções". Campo opcional "fonte" (ex.: nome do livro e página) e opção de duplicar algo do SRD e editar.
- O que muda números é escolhido em campos, numa lista fechada de efeitos (bônus em atributo, CA, ataque, dano, salvaguarda, perícia, PV, deslocamento, resistência, usos por descanso, magia concedida) que a ficha aplica sozinha. O que não couber fica como texto na ficha.
- Editar, duplicar, apagar e "liberar para a campanha" ficam no próprio item.
- Nasce privado e nunca é público: quem não é o dono nem da campanha onde foi liberado recebe 404, com teste.
- Se for apagado ou sair da campanha, personagens que já usam não podem quebrar, com teste.

## Dados e tradução

- Nenhum dado do jogo de memória: usar os JSON de `src/2014/en` do `github.com/5e-bits/5e-database` (só os arquivos necessários), convertidos por um script guardado no repositório. Testes comparam quantidade e valores com a fonte. O que não estiver lá, não inventar: anotar em `docs/ideias.md`.
- Traduzir as descrições completas para português, em lotes com commit. Criar antes `docs/glossario.md` com os termos e nomes que o projeto já usa, e seguir ele sempre. Distâncias em metros e peso em libras, como já é hoje.
- Um teste acusa descrição vazia, ainda em inglês, ou com dado e CD diferentes do original.
- Conferir as licenças e deixar a atribuição certa no README. Nenhum conteúdo de livro pago no repositório, nem em testes ou exemplos: inventar os exemplos.

## Regras

- Regras do jogo em Java puro com JUnit; as telas não calculam regra.
- O jogador nunca recebe da API o que só o mestre pode ver (névoa, PV de monstro, rolagem secreta), com teste.
- Telas no design system que já existe, funcionando no celular. Abrir cada tela nova no navegador e conferir antes de fechar o bloco.
- Migração do Flyway já existente nunca é editada: criar uma nova.
- Durante o bloco, rodar só os testes do que mudou. No fim do bloco, `./testar.cmd` completo em OK, commit e [x] aqui. Nunca apagar nem afrouxar um teste para passar.
- Se um problema resistir a 3 tentativas diferentes: deixar o que funciona commitado, anotar aqui, avisar no fim e seguir para o que não depende dele.
- Seguir de um bloco para o outro sem esperar. Parar só no fim dos blocos 2, 5, 8, 10, 15 e 20, ou se precisar de decisão do Pedro ou de um download acima de 50 MB. Em cada parada, com tudo commitado: o que ficou pronto, problemas em aberto e um roteiro de teste de 5 minutos.
- Ideia nova no caminho vai para `docs/ideias.md`. Ficam de fora: hospedagem (AWS ou qualquer outra) e outros sistemas de RPG.
- `docs/estudo-com-claude-chat.md` é do Pedro: não mexer nem commitar.

## Decisões

O que uma conversa nova precisa saber.

- **Backup do banco local** antes da etapa (23/12/2026): `D:\Projetos\backups-flyrpg\flyrpg-antes-da-etapa-d-2026-12-23.dump`, fora do repositório. Para voltar a ele, com a API parada e o Docker aberto, no Git Bash, na pasta do projeto:
  ```bash
  docker compose up -d
  docker compose exec -T postgres dropdb -U flyrpg --force flyrpg
  docker compose exec -T postgres createdb -U flyrpg flyrpg
  docker compose exec -T postgres pg_restore -U flyrpg -d flyrpg < /d/Projetos/backups-flyrpg/flyrpg-antes-da-etapa-d-2026-12-23.dump
  ```
- **Segundo backup** (24/12/2026), antes de mexer nas tabelas de personagem (blocos 6 a 8): `flyrpg-antes-do-bloco-6-2026-12-24.dump`, na mesma pasta. Para voltar a ele, os mesmos comandos, trocando o nome do arquivo no último. **Não apagar nenhum.**
- **Terceiro backup** (24/12/2026), antes do bloco 10b: `flyrpg-antes-do-bloco-10b-2026-12-24.dump`, na mesma pasta. O banco local ainda estava na V22: as migrações da Etapa D rodam quando o Pedro abrir a API.

### Ajustes do Pedro (24/12/2026)
- **Teste pendente:** os blocos 1 e 2 ainda não foram testados pelo Pedro. O roteiro da próxima parada (fim do bloco 5) inclui o que ficou pendente deles. **Não apagar o backup do banco.**
- **Push:** a `feat/etapa-d` vai para o GitHub ao fim de cada bloco, para ter cópia e ver o GitHub Actions rodar. Se ele falhar, corrigir. Continua sem merge na `main`.
- **Blocos 4, 5 e 6: o catálogo do SRD não vai dentro das classes Java** (são mais de 1.000 entradas). Dados e traduções ficam em arquivos JSON em `src/main/resources`, gerados pelo script, e o `CarregadorDoSrd` lê de lá. Os códigos que já existem são mantidos, para não quebrar personagens antigos.

### Ajustes do Pedro para os blocos 7 e 8 (24/12/2026)
- **Personagem antigo abre com os mesmos números na ficha**, com teste. Se já devia ter escolhido a subclasse, a ficha avisa e deixa escolher.
- **Antes de mexer nas tabelas de personagem**, ensaiar a migração numa cópia do banco. Não apagar os backups.
- **Commits pequenos, e este arquivo atualizado durante o bloco**, não só no fim: o limite de uso pode acabar no meio.
- **Parar no fim do bloco 8**, com o roteiro de teste pendente dos blocos 1 a 8 em até 10 minutos.

### Ajuste do Pedro (24/12/2026, antes do bloco 10b)
- As decisões tomadas até o bloco 10 foram aceitas. Fazer o 10b, depois os blocos 11 a 15, e **parar no fim do 15** com um roteiro de teste de até 15 minutos.
- **Antes de cada migração:** backup do banco e ensaio numa cópia. Só os bancos `ensaio_v26` e `ensaio_v27_b` podem ser apagados; os ensaios novos reaproveitam esses nomes.
- **Névoa do mapa:** o jogador não recebe da API nem o que está escondido nem a imagem inteira.

### Ajuste do Pedro (24/12/2026, antes do bloco 15b)
- Decisões até o bloco 15 aceitas. Fazer o 15b, depois os blocos 16 a 20, e **parar no fim do 20**.
- **16:** trocar a senha pede a atual e derruba os outros logins. O limite de tentativas não pode deixar alguém bloquear a conta de outra pessoa. "Baixar meus dados" não leva dados de outros jogadores nem o hash da senha. Apagar a conta pede a senha, explica antes o que some e não quebra a ficha de quem usa conteúdo dela; se a pessoa mestra campanhas com outros jogadores, avisa e não apaga a mesa deles em silêncio. Login simples e legível: vai ser estudado linha por linha.
- **17:** sair da conta apaga do aparelho a ficha guardada. Testar no navegador do PC em localhost e anotar o que só dá para testar no celular depois de publicar.
- **18:** incluir o botão d100 e a agenda no celular. Não refazer o visual que já existe.
- **19:** os testes de ponta a ponta usam um banco próprio, nunca o do Pedro. Na revisão de segurança, conferir em cada rota se um jogador consegue ver ou mudar o que é de outro ou só do mestre. Corrigir com teste e anotar o que ficar.
- **20:** prints com contas e personagens inventados. No `docs/estudo.md`, 4 partes no começo para dominar por inteiro: Diário, Rolador de dados, Login e Mesa ao vivo (arquivos na ordem, testes, uma quebra de propósito e perguntas de banca sem a resposta). As sessões atuais ficam depois, como opcionais.
- **No fim:** o que ficou pronto, o que foi decidido por ele, problemas em aberto e um roteiro único de teste da Etapa D, em 3 partes de até 10 minutos.

### Bloco 1
- O `testar.cmd` roda a API e as telas ao mesmo tempo. Nos testes a senha usa BCrypt de custo 4 (`SenhasRapidas`); um teste separado confere o custo 10 de verdade.

### Bloco 2
- **Uma tabela só, `conteudo`**: SRD (sem dono) e conteúdo do usuário (com dono). O que é do tipo fica em `dados` (JSONB), os efeitos em `efeitos` e as campanhas onde foi liberado em `conteudo_na_campanha`.
- **A fonte do SRD é o código** (`regras/dnd5e/srd`). O `CarregadorDoSrd` copia para a tabela toda vez que a API sobe e só grava o que mudou.
- **Quem vê:** SRD, o dono, ou quem está na campanha onde foi aprovado. O resto recebe 404. Monstro de campanha só o mestre vê.
- **Apagar esconde, não remove** (`apagado_em`): some das listas, mas quem já usa continua com ele.
- Código do que o usuário cria: `proprio-<nome>`, com um número se repetir.
- **Tipo novo no "Criar":** na API, um `FormatoDeConteudo` (diz como ler e conferir os `dados`); tipo sem formato responde 422. Na tela, uma lista de campos em `componentes/conteudo/campos.ts`. A lista e o formulário são os mesmos para todos.
- Os efeitos já são conferidos e guardados. O campo deles no formulário e a conta na ficha entram com os blocos que os usam.
- Os monstros são criados no bestiário da campanha; no painel do compêndio são só consulta até o bloco 5. Desde o bloco 4 as telas de magia usam `/api/conteudos?tipo=MAGIA`. A tela de liberar para a campanha é do bloco 10.
- Nos testes, o `ApiTest` limpa o banco e devolve o SRD de uma cópia (`copia.srd`), em vez de carregar tudo de novo.
- A migração V23 foi ensaiada numa cópia do banco local antes de valer.

### Bloco 3
- **Caminho dos dados do SRD:** fonte em inglês em `src/test/resources/srd-fonte`, tradução em `scripts/srd/traducao`, resultado gerado em `src/main/resources/srd` (`node scripts/srd/gerar.mjs`). Um catálogo novo é um arquivo a mais em cada lugar e uma linha no `CarregadorDoSrd`.
- **As armas são itens** com a parte `arma` nos `dados`. Os serviços leem da tabela `conteudo`, então arma do SRD e arma própria seguem o mesmo caminho. Equipamentos e armaduras continuam em Java até o bloco 6.
- `Dano` e `ExpressaoDeDados` (dobrar os dados no crítico, somar bônus) valem também para magias e monstros.
- Um pedido só rola o ataque e o dano. 1 natural não rola dano. A vantagem das condições se junta com a da bandeja; uma de cada se anulam.
- Dos efeitos, a ficha já aplica ATAQUE e DANO da própria arma. Estilo de luta, fúria e ataque furtivo ficam para o bloco 7.
- No formulário, um campo pode aparecer só em certos casos (`quando`), e o `EditorDeEfeitos` é o mesmo para todos os tipos.

### Bloco 4
- **As traduções das magias são Markdown**, um arquivo por círculo em `scripts/srd/traducao/magias` (formato em `scripts/srd/README.md`). O catálogo `srd/Magias.java` não existe mais.
- **O que a fonte só diz no texto** (quem rola depois, quantos ataques, áreas erradas) está em `scripts/srd/magias-do-texto.mjs`, com o motivo. Os 46 códigos antigos continuam. Fogo das Fadas segue também com o bardo, como já era; Revivificar passou para Conjuração, que é o que a fonte diz.
- **`rolaDepois`**: a magia que só causa dano mais tarde não rola ao conjurar. "Só rolar" rola de novo sem gastar espaço e aparece nas magias que duram.
- A resposta de conjurar traz a CD, o ataque, os valores e a metade de quem passa. A tela não faz conta: `formas` já traz os dados de cada círculo.
- Uma magia tem uma lista de rolagens; o formulário edita até duas, que é o máximo do SRD.
- Quem já sabe uma magia continua com ela se for apagada ou se sair da campanha, mas não aprende de novo. Na escolha ela aparece como "Só na sua ficha".
- `TextoRico` mostra os textos do compêndio (parágrafos, listas, tabelas e negrito) e serve também para os monstros.

### Bloco 5
- **334 monstros gerados** em `srd/monstros.json` (`scripts/srd/monstros.mjs`). As frases que se repetem são traduzidas por molde e as outras uma a uma, em `scripts/srd/traducao/monstros`. O catálogo `srd/Monstros.java` não existe mais; os códigos antigos continuam.
- **Os danos vêm do texto da fonte**, que diz mais que os campos dela: cada um é SEMPRE, SALVAGUARDA, ALTERNATIVA (duas mãos) ou EXTRA (só em certos casos).
- **Erros da própria fonte**, listados nos testes: o XP de 6 monstros foge da tabela (o FlyRPG usa sempre o do ND) e os dados de vida do Fanático do Culto não batem com a Constituição dele (mantido como no SRD).
- **`combatente.conteudo_id` (V24)** liga o combatente à ficha. Combates começados antes não têm ficha para abrir; o resto funciona.
- **O dano é aplicado em `GolpeService`**: a conta fica em `DanoNoAlvo` (metade, resistência, vulnerabilidade). O sistema conhece as defesas dos monstros e a condição petrificado; o que ele não sabe (fúria, magia) o mestre marca em "Tipo do golpe e ajustes". Serve também para o dano dos jogadores.
- **A rolagem do mestre nasce secreta**; ele escolhe mostrar para a mesa. O jogador não recebe ficha, ação nem números do monstro.
- **Monstro criado no compêndio aparece no bestiário** das campanhas em que a pessoa é mestre. Também dá para criar na busca de Encontros.
- No formulário, "habilidades" e "defesas" são listas (`EditorDeHabilidades`, `EditorDeDefesas`). `FichaDoMonstro` é a mesma nas três telas.
- A ficha do jogador busca o PV a cada 5 segundos, porque agora o mestre mexe nele.
- A API comprime as respostas: a lista de monstros é grande e a internet pode ser lenta.

### Bloco 6
- **599 itens gerados:** `armas.json` (37), `equipamentos.json` (200) e `itens-magicos.json` (362). O que os itens mudam na ficha está em `scripts/srd/itens-do-texto.mjs`. `Armaduras.java` e `Equipamentos.java` só existem nos testes, para provar que os itens antigos não mudaram.
- **O que está em uso mora na linha do item** (`item_inventario.em_uso` e `sintonizado`, V25), não mais no personagem. A migração foi ensaiada numa cópia do banco: os 43 personagens responderam os mesmos números antes e depois.
- **Regras em `Equipamento`:** uma armadura e um escudo por vez, no máximo 3 sintonias, classe e raça conferidas. Sem a sintonia, o item vale só como o item comum de que é feito.
- **Arma ou armadura mágica que serve para várias** ("Arma +1"): o código no inventário junta as duas partes, `arma-1:espada-longa`. Quem monta é o `CatalogoDeItens`. Uma família de itens (Cinto da Força do Gigante) é só para ler; entram as versões dela.
- **Efeitos novos na lista fechada:** atributo mínimo, PV por nível, iniciativa, proficiência, CA sem armadura, ataque e CD de magia. PERICIA sem alvo vale para todas (era recusado), por causa da Pedra da Boa Sorte.
- Ataque e dano de uma arma mágica valem só para ela; os de outro item valem para todas as armas (ou para o grupo escolhido).
- A ficha calcula com `PersonagemService.dadosDaFicha`, que junta as escolhas do personagem com o que ele usa (`FonteDoEquipamento`).
- **Não entra na ficha sozinho:** o que depende de cargas, de uma ação ou da situação. Fica na descrição.
- Correção que veio junto: a CD de magia no Escudo do Mestre agora sai da ficha, com os itens.

### Bloco 7
- **Caminho:** `classes.json` e `subclasses.json`, gerados por `scripts/srd/classes.mjs` a partir de `traducao/classes/*.md`. Características que a fonte repete em vários níveis viram uma só.
- **O que uma característica pode ter:** efeitos por nível, contador de usos, "ativar" (Fúria), dado extra no dano (Ataque Furtivo) e escolhas (estilo de luta, perícias, magias).
- **A regra fica em `CaracteristicasDoPersonagem`** (Java puro): o que ganhou, escolheu e gastou, pela chave `classe/caracteristica`. Três números da tabela da fonte estão adiantados (metamagia no 16º; invocações no 4º e no 6º): vale o SRD, e o teste diz quais são.
- **Personagem antigo:** as características automáticas que mudam números (Movimento Rápido, por exemplo) só entram depois que a pessoa aceita num aviso da ficha. O que ela escolhe de propósito entra na hora.
- **V26 ensaiada numa cópia do banco:** os 43 personagens responderam os mesmos números antes e depois (ficha, estado, inventário, ataques e magias).
- **API pronta** (`br.com.flyrpg.caracteristica`): ver, escolher subclasse, opções, escolher, usar, devolver, encerrar e aplicar.
- **Magias das características** (domínio, círculo, segredos mágicos) ficam sempre preparadas e fora do limite. O Ínfero só aumenta a lista de onde se escolhe. Conjurar com círculo 0 não gasta espaço, para as que são à vontade.
- **O dano a mais** (Ataque Furtivo, Golpe Divino) é marcado antes de atacar e rola separado, com o tipo dele; no crítico, dobra.
- **O dano do mestre já conta as resistências da ficha do jogador** (Fúria, anel). Antes ele marcava à mão.
- Quem cria uma subclasse só cita magias que pode ver: senão, daria para ler a magia privada de outra pessoa.

- **Telas:** aba "Características" (texto, escolhas, subclasse, usos). Na ficha ficam o aviso do que falta escolher e os usos a 1 clique. Mudou uma característica, a tela carrega de novo a ficha, o estado e as magias.
- **Criar subclasse** fica no "Escolher" da classe. O formulário edita o caso simples; o que muda com o nível numa cópia do SRD continua como no original.
- A caixa de marcar do design system é a `ds-marca`: as telas novas usam ela.

### Ajuste do Pedro (24/12/2026, durante o bloco 8)
- **Não parar no fim do bloco 8:** seguir pelos blocos 9 e 10 e parar no fim do 10, com o roteiro de teste dos blocos 1 a 10 em até 15 minutos, em ordem de importância.
- Decisão que seria dele: escolher a opção mais simples e fácil de desfazer, anotar aqui e seguir.

### Bloco 8
- **Classe principal:** `personagem.classe` é a primeira e `personagem.nivel` é o total. As outras ficam em `classe_do_personagem` (V27). Assim quem já existe não muda: ensaiada numa cópia do banco, os 43 personagens responderam os mesmos 10.332 valores.
- **Magias por classe:** cada classe que conjura tem a própria lista (`?classe=` na API). Os espaços são do personagem; os do Bruxo ficam à parte quando ele tem outra classe que conjura.
- **Desfazer o nível:** cada subida guarda como o personagem estava (`nivel_desfazivel`). Volta classes, atributos, perícias, talentos, escolhas e magias. Níveis de antes do bloco 8 não dão para desfazer.
- **Decidi por você:** XP ou marcos é escolha de cada personagem, e quem já existe fica em marcos. No avanço por XP só sobe quando junta a experiência.
- **Talento** entra no lugar do aumento de atributo. O SRD só tem um (Agarrador); os outros a pessoa cria.
- **Idiomas e ferramentas** (`/saberes`): a ficha avisa quantos faltam, mas deixa aprender mais, porque isso acontece na história.
- Os dados de vida da API viraram uma lista, uma linha por tamanho de dado.
- **`ListaComCriar`** junta a lista, o formulário e as ações (duplicar, editar, apagar) de um tipo. Tela nova usa ela em vez de repetir a montagem.
- **Decidi por você:** gastar a inspiração na ficha deixa a bandeja em vantagem para a próxima rolagem. O mestre dar XP ou inspiração pela campanha veio no bloco 10b.

### Bloco 9
- **Raça e antecedente próprios** seguem o caminho dos talentos: o texto, os efeitos e os usos viram uma característica (`raca/...`, `antecedente/...`) e entram na ficha. Quem acha a raça é a `OrigemDoPersonagem`: as do SRD estão no código, as outras na tabela `conteudo`. Não precisou de migração.
- **O bônus de atributo e as perícias entram na criação** e ficam no personagem. Editar a raça depois muda o texto, o deslocamento, os idiomas e os efeitos de quem já usa, mas não esses dois.
- **Copiar uma raça do SRD** leva junto o treino com armas e o crítico do meio-orc, que antes dependiam do código da raça.
- **Decidi por você:** quando a raça e o antecedente já dão quase todas as perícias da lista da classe, dá para escolher qualquer outra (no SRD, quem ganha a mesma proficiência duas vezes troca por outra). Sem isso, alguns antecedentes próprios travariam a criação.
- **O compêndio do topo tem os 7 tipos** (raças, antecedentes, subclasses e talentos são novos), com a mesma lista e as mesmas ações.
- O bestiário e os encontros agora dizem de quem é cada monstro (`origem`).
- **Teste que falhava às vezes:** na API falsa das telas, `/campanhas/3` respondia também por `/campanhas/3/mapa`. A página quebrava logo depois da checagem. Agora a rota falsa compara o caminho até o fim.

### Bloco 10
- **Liberar:** o dono pede em "Liberar para a campanha", no próprio item; o mestre lê e decide em "Conteúdo", no topo da campanha. O que é do mestre entra direto. Sem migração: a tabela `conteudo_na_campanha` já existia.
- **Pedido pendente** só aparece para o dono e na lista do mestre. Monstro aprovado vai para o bestiário, e jogador nunca vê.
- **Decidi por você:** o que foi aprovado continua aprovado se o dono editar depois. Quem sai da campanha leva o que liberou. Nos dois casos, quem já usa continua usando.
- **Decidi por você:** aprovar decide o que a mesa vê, não o que o dono usa. O jogador usa o próprio conteúdo no personagem dele mesmo sem aprovação.
- **Importar e exportar** fica embaixo de cada lista (`ImportarEExportar`), e "Exportar" em cada item meu. O arquivo só leva o que a pessoa criou. Os modelos estão em `src/main/resources/modelos`, e um teste importa cada um.
- **Ou entra tudo, ou nada.** O erro diz a linha (arquivo mal escrito) ou qual conteúdo e campo. Campo que não existe é recusado, em vez de sumir. Nome que a pessoa já tem é pulado e avisado. Até 300 por vez.
- **Magia própria dentro de uma subclasse:** o código muda de uma conta para outra, então a importação procura pelo nome. É preciso importar a magia antes.

### Bloco 10b
- **Mestre informado (V28):** ao aprovar, a campanha guarda um retrato do conteúdo. O aviso é a diferença entre o retrato e o de agora: se o jogador desfaz a mudança, o aviso some. "Manter" aprova a versão nova. O que já estava aprovado conta como aprovado do jeito que está.
- **No Escudo**, item próprio que não muda nada no jogo (uma lembrança, um bilhete) não aparece como "não aprovado".
- **Equipamento inicial** é opcional e fica no pacote `criacao`. Segue a fonte, que é mais curta que o texto do SRD no Acólito (sem livro de orações, incenso e vestes). Armadura e escudo já vêm vestidos. "Se souber usar" é um lembrete: não trava. Antecedente próprio não tem lista.
- **Traços das raças** são só texto (`tracos.json`). O Draconato mostra a tabela inteira de ancestrais, sem escolha guardada.
- **Beber poção** aparece em toda poção com cura, também nas próprias. Funciona com 0 PV, como quando um aliado dá a poção.
- **Cargas (V29):** itens iguais somam as cargas numa linha só. O descanso longo rola a recarga, e ela entra no histórico. O que a fonte não recarrega todo dia só muda pelo botão. Quando o SRD sorteia o total (Lâmina da Sorte, por exemplo), o item começa no máximo.
- **Destruição Divina** aparece depois do golpe corpo a corpo, porque a regra deixa decidir sabendo que acertou. Quem diz em quais golpes cabe é a API.
- **Recompensar o grupo** fica em Tesouros. O XP é para cada um; quem avança por marcos fica sem, e o mestre é avisado. Inspiração não acumula.
- Os testes da API rodam em dois processos ao mesmo tempo, para o `./testar.cmd` levar pouco mais de um minuto.
- V28 e V29 ensaiadas na cópia `ensaio_v27_b`, que foi da V22 à V29 com os 43 personagens.

### Bloco 11
- **O jogador rola a própria iniciativa** no topo da campanha, uma vez, com as condições dele na conta. O "Rolar iniciativa" do mestre só rola para quem falta.
- **Condição com prazo (V30):** o mestre põe em monstro ou personagem; a do personagem vai para a ficha. **Decidi por você:** a conta desce no fim do turno de quem tem a condição, que é o caso mais comum. Quando a magia conta pelo turno de quem lançou, o mestre ajusta.
- **Concentração:** aparece na ordem de iniciativa. A do personagem o servidor já testava sozinho. A do monstro o mestre escreve, e o dano avisa a CD; o jogador nunca recebe.
- **Registro:** cada ação vira uma linha com dois textos, o do mestre (com números) e o da mesa. Fica até o próximo combate começar.
- **Desfazer** volta uma ação por vez, até o começo do combate, a partir de um retrato guardado na linha (`HistoricoDoCombate`). **Decidi por você:** se o jogador mexeu na ficha depois, desfazer não passa por cima e avisa o mestre.
- Quem o mestre tira do combate fica marcado como `fora`, em vez de apagado, para o desfazer poder trazer de volta.

### Bloco 12
- **Névoa (V31): o recorte é feito no servidor.** O jogador recebe outro JPEG, com as casas escondidas pintadas de preto antes de gravar o arquivo; a imagem original nunca sai para ele. Um teste compara dois mapas que só diferem na parte escondida: o arquivo do jogador sai igual, byte a byte. **O custo:** cada revelação faz o jogador baixar a imagem de novo.
- **Decidi por você:** imagem nova entra toda escondida, e mudar a grade esconde tudo de novo. Com imagem, o mestre escolhe só as colunas; as linhas saem da proporção.
- **O que a névoa esconde:** monstros e marcas. Os personagens aparecem sempre. O jogador não entra em casa escondida, e a mensagem é a mesma se houver algo lá ou não.
- **Monstros no mapa** vêm do combate atual, ocupam de 1 a 4 casas de lado conforme o tamanho e somem quando o combate termina.
- **Régua:** cada casa vale 1,5 m e a diagonal conta como uma casa. **Ponto marcado** não fica guardado: só vê quem está com a campanha aberta.
- O Java não abre WebP: a tela converte a imagem para JPEG antes de mandar (até 2048 px de lado).
- No celular o mapa rola dentro da própria janela, para a casa ter tamanho de dedo.

### Bloco 13
- **O SRD não traz as tabelas de tesouro** (são do livro pago, e a fonte não tem). **Decidi por você:** o mestre diz quanto o tesouro vale e quantos itens mágicos quer; o sorteio troca parte do valor por coisas do catálogo e o resto vira moedas, com a soma fechando certinho (`GeradorDeTesouro`). Ele só preenche a entrega: nada é dado até o mestre mandar.
- **Baú (V32):** o mestre põe, tira e divide as moedas; cada jogador guarda e pega com o próprio personagem, sem pedir licença. Tudo vai para o registro de Tesouros, que a mesa lê. Item com cargas gastas não recarrega ao passar pelo baú.
- **Lojas:** nascem fechadas, e fechada o jogador recebe 404. O preço de cada item é o do catálogo ou o que o mestre puser (item mágico quase nunca tem preço no SRD). Dá para encher com um grupo inteiro.
- **Vender para a loja: decidi por você** que cada loja tem a própria porcentagem (começa em 50%; 0 = não compra). Só compra o que tem preço no catálogo, e o vendido sai do jogo, não vai para a prateleira.
- São até 20 unidades por compra.

### Bloco 14
- **Tabelas aleatórias (V33)** são da pessoa, não da campanha: ficam em Ferramentas e valem em qualquer mesa. Um resultado por linha; a faixa do dado na frente ("1-3: nada") é opcional, e o que está entre colchetes é rolado ("[2d4] lobos"). O sorteio só o mestre vê.
- **Calendário do mundo:** meses de qualquer tamanho e semana de quantos dias o mestre quiser. **Decidi por você** que a sugestão inicial é o nosso ano, sem copiar o de nenhum cenário. Não tem ano bissexto nem fases da lua. Descanso longo não passa o dia sozinho: quem passa é o mestre.
- Nota do calendário nasce escondida; o jogador só recebe a revelada. Se o mestre encurtar um mês, a nota vai para o último dia que ainda existe.
- **"Na última sessão..."** abre a página da campanha com o resumo da sessão mais recente que já aconteceu. O botão na edição da sessão junta ao resumo o que o portal registrou no dia (de 2 h antes a 18 h depois da hora marcada): tesouros, handouts e wiki revelados e o tamanho do último combate. Só entra o que a mesa já podia ver, e o mestre edita antes de salvar.

### Bloco 15
- **Sem migração.** Tudo fica no pacote `criacao`.
- **Personagens prontos:** 12, um por classe, de 1º nível (`src/main/resources/prontos.json`), com nomes inventados. Cada um é criado pelas mesmas regras da tela, e um teste confere que nenhum fica com escolha pendente. Todos são acólitos, o único antecedente do SRD.
- **Duplicar** copia tudo, também o diário, o retrato e o desfazer de nível. A cópia começa fora das campanhas. O `ArquivoDoPersonagemApiTest` compara tabela por tabela: uma tabela nova do personagem que ficar de fora faz o teste falhar.
- **O arquivo** leva o personagem e o conteúdo próprio que ele usa, mesmo o que outra pessoa criou e ele já recebeu. Não leva a campanha, as rolagens nem o desfazer de nível.
- **Importar:** arquivo errado não cria nada e diz o que arrumar. O que a regra não aceita (uma magia de outra classe, um item que não existe) fica de fora e vira aviso. Um código próprio que a pessoa não pode ver não puxa o conteúdo dos outros.
- **Decidi por você:** a importação confere limites (atributo de 1 a 30, nível até 20, PV possível), mas não de onde cada número veio. Quem mudar o arquivo à mão consegue um personagem forte demais, como já dava na mesa de papel; o mestre vê a ficha.
- **Ficha em PDF:** é uma página A4 que o navegador salva como PDF. **Decidi por você** não usar biblioteca: nada para baixar, e o texto sai selecionável. Os textos das características e das magias são opcionais.
- **Corrigido no caminho:** a ficha que o mestre lê na campanha mostrava o deslocamento em pés com "m" do lado ("30 m" no lugar de "9 m").

### Bloco 15b
- **A suspeita era verdade.** Os testes provaram: com o dano do mestre e uma compra juntos, a compra saía de graça; dois cliques em "Comprar" levavam dois itens e pagavam um. O Hibernate grava a linha inteira do personagem, então quem gravava por último apagava o que o outro fez.
- **A correção:** quem vai mudar um personagem segura a linha dele no banco até acabar (`PersonagemRepository.paraMudar`). O segundo espera alguns milésimos e lê o que ficou: as duas ações valem. Só ler não espera ninguém. Sem migração.
- **`PersonagemService.doDono` segura sozinho** quando a transação é de mudança. Pela campanha, quem muda usa `paraMudar`; `porIds` é só para mostrar.
- **Sem travamento mútuo:** a ordem é sempre a mesma. Primeiro o combate, depois os personagens (todos de uma vez, pelo id), depois a loja ou o baú. Se um dia o banco ainda desistir de uma ação, a resposta é 409 "tente de novo", e nada foi gravado.
- **O combate também é segurado**, então duas ações do mestre juntas não se apagam.
- **Vigia nos testes** (`GuardaDoPersonagem`): se algum código mudar um personagem que leu sem segurar, o teste da API falha e diz como arrumar.
- **O que continua:** quem digita o total de moedas na ficha grava o total que digitou, mesmo que o mestre tenha dado moedas um instante antes. É troca de valor, não soma.

### Bloco 16
- **Quarto backup desta fase** (24/12/2026): `flyrpg-antes-do-bloco-16-2026-12-24.dump`, na pasta dos outros. A V34 foi ensaiada na cópia `ensaio_v26`, da V22 à V34: os 43 personagens iguais e as 301 leituras de ficha respondendo.
- **Derrubar logins (V34):** a conta tem um número, `versao_do_login`, que também vai no token. Trocar a senha sobe o número, e os tokens antigos param de valer (`ConferenciaDoLogin`). Custa uma consulta rápida por requisição. A mesa ao vivo fecha as conexões antigas. **Na primeira vez que o Pedro abrir a API nova, precisa entrar de novo.**
- **Limite de tentativas** (`LimiteDeTentativas`): 5 erros, espera de 5 minutos, contando por e-mail **e** endereço. Quem erra de propósito a senha de alguém só tranca a si mesmo. Vale também para a senha atual ao trocar a senha e ao apagar a conta. Fica na memória.
- **Sobra conhecida:** duas pessoas na mesma internet têm o mesmo endereço, então uma consegue fazer a outra esperar 5 minutos ali. Quem já entrou não é afetado. Quem usa muitos endereços continua podendo tentar: isso se segura na hospedagem.
- **Baixar meus dados:** um JSON com uma lista por tabela (`MeusDadosService`). Um teste acusa tabela nova que ficar de fora sem motivo. Imagens de mapa e de handout não vão; os retratos vão.
- **Apagar a conta: decidi por você** que quem mestra campanha com outras pessoas precisa apagar cada uma antes, na página dela. A tela lista quais são. O mais completo seria passar a mesa para outro mestre: ficou em `docs/ideias.md`.
- **Conteúdo de quem saiu:** o que outra pessoa usa continua na ficha dela, sem o nome de quem criou. O que ninguém usa é apagado de verdade.
- **Ambiente à parte:** `./ponta-a-ponta.cmd --abrir` sobe banco, API e telas só para teste (portas 5433, 8090 e 5183). Usa o Edge, com o Playwright (5 MB baixados).

### Bloco 17
- **Sem biblioteca:** o `pwa/sw.js` (45 linhas) guarda as telas; o `src/api/guardado.ts` guarda as respostas da ficha. O `vite.config.ts` escreve a lista de arquivos a cada build.
- **O que fica no aparelho:** só a ficha dos personagens que a pessoa abriu, com todas as abas (inclusive o diário e o retrato), a lista de personagens e o nome e o e-mail da conta. Campanha, chat e notas do mestre nunca ficam.
- **Quando some:** ao sair, quando o login vence, ao apagar a conta e ao sair em outra aba. Se ainda estava chegando uma resposta, ela é descartada. Há teste para cada caso.
- **Sem internet é só leitura:** uma faixa avisa de quando é a cópia. Os botões continuam lá, mas a mudança falha na hora com aviso; nada fica na fila para salvar depois.
- **Só funciona no build** (`npm run build`), não no `./rodar.cmd`. Para ver no PC: `./ponta-a-ponta.cmd --abrir` e `http://localhost:5183`.
- **Ícone novo:** o antigo era azul e laranja, de antes do design atual. Agora é o mesmo d20 no grafite e vermelho do tema neutro.
- **Só dá para testar no celular depois de publicar com HTTPS:** instalar no Android e no iPhone, abrir em modo avião, o ícone na tela de início e a tela cheia, e se o iPhone apaga a cópia depois de semanas sem abrir.
- **Para a hospedagem:** servir `/sw.js` e `/` sem cache, e mandar qualquer endereço de tela para o `index.html`.

### Bloco 18
- **Aparência** fica em Minha conta e vale só naquele aparelho: escuro (padrão) ou claro "pergaminho", e três tamanhos de letra (100%, 112,5% e 125%).
- **Modo claro:** troca só as cores nos arquivos de tema (`styles/temas`); nenhuma tela mudou. O `contraste.test.ts` mede as cores dos dois temas, no escuro e no claro: 4,5 para texto e 3 para barras. Ele achou um vermelho fraco no tema escuro do D&D, que ficou um pouco mais claro.
- **Teclado:** `1` a `7` rolam do d4 ao d100; `N`, `V` e `D` trocam o modo; `-` e `+` mudam 1 PV; `[` e `]` mudam 5. Não valem escrevendo, com diálogo aberto nem segurando a tecla. Dá para desligar em Minha conta.
- **Toque:** em tela de toque, botões e linhas têm pelo menos 40 a 44 px. No mouse, nada mudou. As abas da ficha ficam em duas linhas de três, e um botão "Dados" leva à bandeja, que no celular fica no fim da página.
- **d100 e agenda:** corrigidos. Um teste no navegador confere os dois e abre 21 telas no celular, com letra normal e maior, para acusar qualquer uma que role de lado.
- **Carregando** virou um esqueleto que só aparece se demorar. Se uma tela quebrar, a pessoa vê um aviso e dois botões, não uma página em branco. Erro interno e endereço errado respondem em português.

### Bloco 19
- **Quem pode o quê:** o `QuemPodeOQueTest` tem uma tabela com as 208 rotas da API e testa cada uma sem login, com alguém de fora, com um jogador da mesa e com o endereço de outra campanha. Nenhuma deixou passar quem não devia. Uma rota nova que não entre na tabela quebra o teste.
- **Corrigido, com teste:**
  - quem saía ou era tirado da campanha continuava ouvindo a mesa ao vivo até fechar a tela; agora a conexão cai na hora, e também quando a campanha é apagada;
  - dois pedidos iguais no mesmo instante (dois cliques em "Criar conta" ou "Começar combate") davam erro 500; agora o segundo recebe um aviso em português;
  - um pedido gigante era lido inteiro na memória; agora, se passa de 12 MB, é recusado antes;
  - senha com muitos acentos ou emojis (mais de 72 bytes) dava a mensagem em inglês.
- **Navegador:** 16 testes, com o Edge que já vem no Windows. Os novos fazem o caminho inteiro: criar personagem, diário, convite, chat, rolagem e handout ao vivo em dois navegadores, combate e loja. Rodar: `node scripts/ponta-a-ponta.mjs`.
- **Desempenho:** a campanha, o combate e o Escudo do Mestre faziam 7 consultas por jogador. Com `default_batch_fetch_size`, uma mesa de 6 jogadores caiu de 52 para 32 consultas.
- **Ficou para antes de hospedar** (nada disso é problema com o FlyRPG só no PC):
  - o token da mesa ao vivo vai no endereço (o navegador não deixa mandar cabeçalho no WebSocket) e apareceria no log de acesso do servidor;
  - o cadastro diz se um e-mail já existe, e não há limite de contas novas nem de chutes espalhados por várias contas;
  - o Swagger é público; faltam os cabeçalhos de segurança do servidor das telas; e `FLYRPG_PROXIES` precisa do endereço do proxy.
- **Ficou, sem pressa:**
  - o aviso "mudou algo" chega aos jogadores mesmo quando o mestre só mexeu em algo privado (o conteúdo não vai junto);
  - quem é tirado da campanha com a tela aberta continua vendo o que já estava nela até recarregar;
  - 3 consultas pequenas por jogador no Escudo e no combate;
  - as telas são um arquivo só, de 173 KB comprimido. Se crescer muito, dá para dividir por tela.

### Bloco 20
- **Prints** (`docs/img`): tirados no ambiente à parte, com contas e personagens inventados (Marina, Caio e Lia; Borin e Elara). O mapa foi desenhado para isso.
- **`docs/estudo.md`** começa pelas 4 partes para dominar. As quatro quebras de propósito foram feitas de verdade: cada uma derruba os testes que o roteiro diz. As 17 sessões antigas ficaram depois, como opcionais.
- **`docs/como-testar.md`**: a seção 3d testa a Etapa D inteira, em 3 partes de até 10 minutos.

## Problemas em aberto

- **Nada da Etapa D foi testado pelo Pedro ainda**, e o banco dele segue na V22. O roteiro está em `docs/como-testar.md`, seção 3d.
- **Instalar no celular** só dá para testar depois de publicar com HTTPS (lista no bloco 17).
- **Antes de hospedar:** a lista está no bloco 19.
- **Bancos de ensaio antigos** `flyrpg_ensaio_a`, `flyrpg_ensaio_b` e `flyrpg_ensaio_c`: continuam no Docker, porque só `ensaio_v26` e `ensaio_v27_b` podiam ser apagados. O Pedro decide.
