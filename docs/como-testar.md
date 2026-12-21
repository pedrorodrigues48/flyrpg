# Como rodar e testar o FlyRPG

## 1. Os testes automáticos (o jeito rápido)

1. Abra o **Docker Desktop** e espere a baleia ficar verde.
2. No terminal, na pasta do projeto:

```bash
./testar.cmd
```

Ele diz `OK` ou `QUEBROU`, e mostra qual teste falhou. Os testes da API sobem um PostgreSQL de verdade no Docker (Testcontainers) e apagam tudo no fim.

## 2. Subir a API

```bash
./rodar.cmd
```

- Ele recompila tudo antes de subir (`clean`), igual ao `./testar.cmd`. Assim a API nunca roda com classes velhas que o VS Code compilou sozinho, que fazem tudo responder 400 "Valor inválido".
- Se a porta 8080 já estiver ocupada por uma API antiga, ele para e avisa: feche a antiga (Ctrl + C no terminal dela) e rode de novo.
- Espere aparecer `Started FlyRpgApplication`. A API fica em **http://localhost:8080**.
- O Spring sobe o PostgreSQL do `docker-compose.yml` sozinho. O Flyway cria as tabelas na primeira vez.
- Pra parar: **Ctrl + C** no terminal. O PostgreSQL para junto, e os dados continuam guardados no volume do Docker.
- Pra apagar todos os dados e começar do zero: `docker compose down -v`.

## 3. Testar no navegador (Swagger)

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

## 4. Testar no Postman

1. No Postman: **Import** → escolha `docs/postman/flyrpg-etapa-a.postman_collection.json`.
2. Rode as pastas **na ordem** (1 · Conta, 2 · Compêndio...).
   - "Entrar" guarda o token sozinho. Não precisa copiar nada.
   - "Criar o Thorin" guarda o id do personagem, e as próximas pastas usam esse id.
   - A pasta 8 cria a Elara (maga) e passa a usar o id dela.
3. Se o cadastro der **409**, a conta já existe: siga pro "Entrar".

## 5. O que cada resposta de erro quer dizer

| Código | Quando | Exemplo |
|---|---|---|
| 400 | O pedido veio errado | E-mail inválido, JSON quebrado, `1d0` |
| 401 | Sem token, token vencido ou senha errada | Esqueceu o Authorize |
| 403 | O personagem é de outra pessoa | A Ana tentando ver o Thorin do Pedro |
| 404 | Não existe | Personagem 999 |
| 409 | Já existe | Cadastrar o mesmo e-mail duas vezes |
| 422 | Quebra uma regra do jogo | Escolher 3 perícias de Guerreiro, conjurar sem espaço |

Toda resposta de erro tem `title` e `detail`. As de regra do jogo também têm `erros`, com a lista do que está errado.

## 6. Olhar o banco por dentro (opcional)

Com a API rodando:

```bash
docker compose exec postgres psql -U flyrpg -c "select id, nome, classe, nivel, pv_atual from personagem"
```
