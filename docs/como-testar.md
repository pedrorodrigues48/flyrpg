# Como rodar e testar o FlyRPG

## 1. Os testes automáticos (o jeito rápido)

1. Abra o **Docker Desktop** e espere a baleia ficar verde.
2. No terminal, na pasta do projeto:

```bash
./testar.cmd
```

Ele confere primeiro as telas (TypeScript, ESLint e os testes do Vitest, em segundos) e depois a API. Diz `OK` ou `QUEBROU`, e mostra qual teste falhou. Os testes da API sobem um PostgreSQL de verdade no Docker (Testcontainers) e apagam tudo no fim.

Na primeira vez, baixe as dependências das telas (uns 35 MB de download): `cd frontend`, `npm install` e `cd ..`.

## 2. Subir o FlyRPG

```bash
./rodar.cmd
```

- Ele abre uma janela nova, **FlyRPG - telas**, com as telas (Vite). A API sobe no terminal onde você rodou o comando.
- Quando a API fica pronta, o navegador abre sozinho em **http://localhost:5173**.
- Ele recompila tudo antes de subir (`clean`), igual ao `./testar.cmd`. Assim a API nunca roda com classes velhas que o VS Code compilou sozinho, que fazem tudo responder 400 "Valor inválido".
- Se a porta 8080 (API) ou 5173 (telas) já estiver ocupada por um FlyRPG antigo, ele para e avisa: feche o antigo (Ctrl + C nas janelas dele) e rode de novo.
- No terminal da API, espere aparecer `Started FlyRpgApplication`. A API fica em **http://localhost:8080**.
- O Spring sobe o PostgreSQL do `docker-compose.yml` sozinho. O Flyway cria as tabelas na primeira vez.
- Pra parar: **Ctrl + C** no terminal da API e na janela das telas. O PostgreSQL para junto, e os dados continuam guardados no volume do Docker.
- Pra apagar todos os dados e começar do zero: `docker compose down -v`.

## 3. Usar as telas

Com o `./rodar.cmd` no ar, no navegador em **http://localhost:5173**:

1. **Criar conta:** clique em "Criar conta", preencha nome, e-mail e senha (de 8 a 72 caracteres).
2. **Criar o Thorin:** "Criar personagem". Anão da Colina, Guerreiro, Acólito. Em atributos, "Valores padrão": Força 15, Constituição 14, Sabedoria 13, Carisma 12, Destreza 10, Inteligência 8. Perícias: Atletismo e Percepção. Nome: Thorin.
3. **Ficha:** confira CA 10, PV 14 e Percepção passiva 14. Clique em **Atletismo**: o resultado aparece na bandeja de dados, à direita (no celular, no pé da tela).
4. **Vantagem:** na bandeja, marque "Vantagem" e clique em **Força**. Ela rola dois d20 e risca o menor.
5. **PV e condições:** sofra 20 de dano. O Thorin cai (0 PV) e aparecem os testes contra a morte. Cure 5, adicione "Envenenado", faça um descanso curto.
6. **Inventário:** em "Adicionar itens", busque "cota", abra a Cota de Malha e clique em **Ganhar**. Em "Armadura", vista a Cota de Malha: a CA no topo vira 16. Para criar um item seu, digite um nome que não existe (Concha Azul) e clique em **Criar "Concha Azul"**: ele fica na lista com a etiqueta **Meu**.
7. **Subir de nível:** na aba Ficha, "Subir para o nível 2". No nível 4 ele pede o aumento de atributo.
8. **Magias:** o Guerreiro não conjura. Crie uma maga (Alto Elfo, Mago) e, na aba Magias, clique em "Mudar a lista": escolha 3 truques e as magias preparadas. Conjure Mísseis Mágicos (gasta um espaço) e Detectar Magia "Como ritual" (não gasta).
9. **Diário:** escreva uma anotação da sessão e salve.

Se uma tela disser que "A API não respondeu", a API ainda está subindo: espere o `Started FlyRpgApplication` e tente de novo.

## 3b. Usar a Etapa B (o mestre), nas telas

Você precisa de duas contas para ver os dois lados. Use duas janelas do navegador (uma normal e uma anônima) ou dois navegadores.

1. **Conta do mestre (Ana):** crie a conta e vá em **Campanhas**. Preencha o nome (A Mina Perdida) e clique em **Criar e ser o mestre**.
2. **Conta do jogador (Pedro):** na outra janela, crie a conta e o Thorin (passo 2 acima). Na janela da Ana, em **Convidar jogadores**, clique em **Copiar link** e abra o link na janela do Pedro. Escolha o Thorin e entre.
3. **Escudo do Mestre:** na janela da Ana, a página da campanha mostra no topo uma tabela com PV, CA, iniciativa, percepção passiva, CD de magia e condições de cada personagem. Clique no nome do Thorin: abre a ficha dele **só para leitura**. Na janela do Pedro essa tabela não existe.
4. **Rolagens da mesa:** na janela do Pedro, role um d20 na ficha. A rolagem aparece na hora em "Rolagens da mesa" na janela da Ana (a mesa ao vivo avisa; se ela cair, a tela busca a cada 5 s). Na janela da Ana, marque **Rolagem secreta** e role: o Pedro não vê. O dado gira por 1 segundo; 20 natural brilha dourado e 1 natural treme em vermelho.
5. **Sessões:** na janela da Ana, "Nova sessão": título, data, resumo e **notas privadas**. Na janela do Pedro, a sessão aparece só com o resumo.
6. **Bestiário:** botão **Bestiário** da campanha. Busque "carnical" (sem acento): acha o Carniçal. Abra o Goblin, clique em **Criar variação**, mude o nome para "Goblin Chefe", CA 17, PV 21 e salve. Monstro do zero: **Criar monstro**.
7. **Encontros:** botão **Encontros**. Busque "goblin", adicione 3 e veja a dificuldade para o grupo mudar conforme você muda a quantidade. Dê um nome e salve.
8. **Iniciativa:** de volta à campanha, no Escudo do Mestre: escolha o encontro, deixe marcado "Incluir os personagens da mesa" e **Começar combate**. Use **Rolar iniciativa** e **Próximo turno**. Mude o PV de um goblin com −5/−1/+1/+5 e ponha uma condição. Na janela do Pedro (atualiza na hora pela mesa ao vivo) ele vê a ordem e a faixa do monstro ("Ferido"), nunca o PV exato.
9. **Wiki:** botão **Wiki**. Crie um NPC com segredos e deixe sem revelar: o Pedro não o vê. Clique em **Revelar**: ele aparece, sem os segredos. Na aba **Linha do tempo**, eventos aparecem na ordem da "posição".
10. **Tesouros:** botão **Tesouros**. Marque o Thorin, 50 de ouro, busque "corda" e adicione. **Entregar**. Na ficha do Pedro, o inventário já tem as moedas e a corda.
11. **Ferramentas:** no menu do topo, **Ferramentas**: sorteie nomes, tavernas e ganchos, e consulte as tabelas de CD, cobertura, viagem, tamanho e queda.
12. **Compêndio:** o botão **Compêndio** no topo abre um painel à direita, em qualquer tela (inclusive na ficha). Digite "bola" na aba Magias. Na aba Itens dá para criar, duplicar, editar e apagar os seus. **Esc** fecha.

## 3c. Usar a Etapa C (mesa ao vivo), nas telas

Continue com as duas janelas (Ana mestra, Pedro jogador) na página da campanha, com a API e as telas rodando.

1. **Quem está na mesa:** logo abaixo do nome da campanha aparece a luz verde e "Na mesa agora: Ana (mestre), Pedro". Feche a janela do Pedro: o nome dele some da outra em instantes. Se a luz estiver apagada, a mesa ao vivo caiu e a tela busca de tempos em tempos.
2. **Rolagens e chat ao vivo:** o Pedro rola um dado e escreve no **Chat da mesa**: aparece na janela da Ana sem recarregar. A rolagem secreta da Ana não aparece para o Pedro.
3. **Iniciativa ao vivo:** a Ana começa um combate (passo 8 da seção anterior). No mesmo instante o Pedro vê o rastreador. A cada turno ou mudança de PV, a ordem muda nas duas janelas.
4. **Handouts:** em **Handouts**, a Ana cria uma carta com título, texto e uma imagem (PNG, JPEG ou WebP; a tela reduz para 1024 px). Ela fica **Escondida**: o Pedro não vê nada. Clique em **Revelar**: a carta aparece na hora para o Pedro. **Esconder** tira de novo.
5. **Agenda da mesa:** na grade da semana, cada um marca as caixinhas dos períodos (manhã, tarde, noite) em que pode jogar. O número em cada quadrinho é quantos podem; o contorno vermelho marca os melhores horários e o texto abaixo diz quais são.
6. **Mapa:** no **Mapa da mesa**, o Pedro clica em **Pôr Thorin**; a Ana vê a ficha aparecer. Para mover: toque na ficha e depois numa casa vazia (ou use as setas do teclado). O Pedro só move o Thorin; a Ana move tudo e pode pôr marcas (monstros, NPCs) pelo campo "Nova marca". Duas fichas não ficam na mesma casa.

Para ver o WebSocket por dentro: a conexão é `ws://localhost:5173/ws/mesa?campanha=ID&token=...` (o Vite repassa para a API). Sem token válido ou sem ser da campanha, o servidor recusa.

## 4. Testar a API no navegador (Swagger)

Abra **http://localhost:8080/swagger-ui.html**. Cada endpoint tem um botão **Try it out**.

1. **Cadastrar:** `POST /api/contas` com:
   ```json
   { "email": "pedro@flyrpg.dev", "senha": "dado-de-vinte", "nome": "Pedro" }
   ```
2. **Entrar:** `POST /api/contas/login` com o mesmo e-mail e senha. Copie o valor de `token` da resposta.
3. **Authorize:** clique no cadeado lá em cima, cole o token e confirme. A partir daqui, toda chamada leva o token.
4. **Criar o Thorin:** `POST /api/personagens` com:
   ```json
   { "nome": "Thorin", "raca": "anao-da-colina", "classe": "guerreiro", "antecedente": "acolito",
     "metodo": "VALORES_PADRAO",
     "atributos": { "forca": 15, "destreza": 10, "constituicao": 14,
                    "inteligencia": 8, "sabedoria": 13, "carisma": 12 },
     "periciasDaClasse": ["ATLETISMO", "PERCEPCAO"] }
   ```
   Anote o `id` da resposta.
5. **Ver a ficha:** `GET /api/personagens/{id}/ficha`. Confira: PV máximo 14, CA 10, Atletismo +4.
6. **Vestir uma armadura:**
   - `POST /api/personagens/{id}/inventario/itens` com `{ "codigo": "cota-de-malha" }`.
   - `PUT /api/personagens/{id}/inventario/equipamento` com `{ "armadura": "cota-de-malha" }`.
   - Veja a ficha de novo: a CA virou 16.
7. **Rolar dados:** `POST /api/rolagens` com `{ "expressao": "1d20+5", "modo": "VANTAGEM" }`. O histórico fica em `GET /api/rolagens`.

Os códigos de raças, classes, itens e magias estão no compêndio, que abre sem login: `GET /api/compendio/racas`, `/classes`, `/itens`, `/magias?classe=mago`.

## 5. Testar no Postman

1. No Postman: **Import** → escolha `docs/postman/flyrpg-etapa-a.postman_collection.json`.
2. Rode as pastas **na ordem** (1 · Conta, 2 · Compêndio...).
   - "Entrar" guarda o token sozinho. Não precisa copiar nada.
   - "Criar o Thorin" guarda o id do personagem, e as próximas pastas usam esse id.
   - A pasta 8 cria a Elara (maga) e passa a usar o id dela.
3. Se o cadastro der **409**, a conta já existe: siga pro "Entrar".

## 6. O que cada resposta de erro quer dizer

| Código | Quando | Exemplo |
|---|---|---|
| 400 | O pedido veio errado | E-mail inválido, JSON quebrado, `1d0` |
| 401 | Sem token, token vencido ou senha errada | Esqueceu o Authorize |
| 403 | O personagem é de outra pessoa | A Ana tentando ver o Thorin do Pedro |
| 404 | Não existe | Personagem 999 |
| 409 | Já existe | Cadastrar o mesmo e-mail duas vezes |
| 422 | Quebra uma regra do jogo | Escolher 3 perícias de Guerreiro, conjurar sem espaço |

Toda resposta de erro tem `title` e `detail`. As de regra do jogo também têm `erros`, com a lista do que está errado.

## 7. Olhar o banco por dentro (opcional)

Com a API rodando:

```bash
docker compose exec postgres psql -U flyrpg -c "select id, nome, classe, nivel, pv_atual from personagem"
```
