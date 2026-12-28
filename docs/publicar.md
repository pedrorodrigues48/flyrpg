# Publicar o FlyRPG

O site roda no [Render](https://render.com) e o banco no [Neon](https://neon.com), os dois no plano grátis. Um contêiner só entrega a API e as telas: o [Dockerfile](../Dockerfile) monta, e o [render.yaml](../render.yaml) diz ao Render como rodar.

## 1. O banco, no Neon

1. Crie um projeto na região **US East (N. Virginia)**, a mesma do site.
2. Em **Connect**, desligue **Connection pooling** e copie o servidor, o banco, o usuário e a senha.
3. Monte o endereço neste formato, numa linha só:

```
jdbc:postgresql://SERVIDOR/BANCO?user=USUARIO&password=SENHA&sslmode=require
```

O endereço que o Neon mostra começa com `postgresql://` e não serve do jeito que vem. Este endereço tem a senha: não ponha no repositório nem em print.

## 2. O site, no Render

1. **New > Blueprint**, e escolha o repositório `flyrpg`. O Render lê o `render.yaml`.
2. Quando ele pedir `SPRING_DATASOURCE_URL`, cole o endereço do passo 1.
3. Espere o deploy terminar, abra o endereço `https://….onrender.com` e crie a sua conta.
4. Feche o cadastro (abaixo).

As tabelas são criadas sozinhas na primeira vez. Depois disso, cada push na `main` publica de novo.

## 3. Fechar o cadastro

No Render, abra o serviço, **Environment**, troque `FLYRPG_CADASTRO` para `fechado` e salve. O site reinicia, ninguém mais cria conta, e quem já tem entra normalmente.

Troque também no `render.yaml`: se ele mudar um dia, o Render aplica de novo o valor que está lá.

## Variáveis

| Variável | Para quê |
|---|---|
| `SPRING_DATASOURCE_URL` | O endereço do banco, com usuário e senha |
| `FLYRPG_TOKEN_SEGREDO` | Assina os logins. O Render sorteia. Sem ela, todo mundo precisa entrar de novo a cada reinício |
| `FLYRPG_CADASTRO` | `aberto` ou `fechado` |
| `FLYRPG_PROXIES` | Em quem confiar para saber o endereço de quem chama. Já vem pronta |
| `FLYRPG_SWAGGER` | Opcional. `true` abre a documentação da API em `/swagger-ui.html`. Sem ela, fica desligada |
| `JAVA_TOOL_OPTIONS` | Opcional. Troca todas as opções de memória do Java que estão no `Dockerfile` |

O Render define a `PORT` sozinho.

## O que o plano grátis faz

- **O site dorme** depois de 15 minutos sem ninguém usar. A próxima visita acorda, e demora: num teste com a mesma CPU do plano, quase 2 minutos. Depois de acordado, as páginas abrem na hora.
- **O banco dorme** depois de 5 minutos e acorda sozinho.
- São 750 horas por mês no Render. Dormindo, o site não gasta.
- Antes de viajar, abra a ficha uma vez no celular, com internet: ela fica guardada no aparelho e abre para leitura mesmo com o site dormindo ou sem sinal.

## Conferir depois de publicar

- O site abre em `https` e o navegador oferece instalar o app.
- No log do Render não aparece o aviso `FLYRPG_TOKEN_SEGREDO não definido`.
- **O limite de tentativas de login.** Pelo celular, só com os dados móveis, erre a senha 6 vezes: aparece o aviso para esperar. Pelo Wi-Fi do computador, a mesma conta tem que entrar. Se ela também ficar presa, os endereços em `FLYRPG_PROXIES` não são os que o Render usa.
