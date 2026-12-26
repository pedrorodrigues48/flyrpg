# Etapa E: a escolha do sistema e o OP

O FlyRPG passa a ter mais de um sistema de RPG. Fora de um sistema o site é neutro; dentro, tudo tem a cara dele.
O segundo sistema é o **OP** (RPG de investigação paranormal, 1ª edição: d20 e cinco atributos).

Branch `feat/etapa-e`, saindo de `feat/visual`. Sem merge na `main` até o Pedro testar.

## Blocos

- [x] **E1 · Escolha do sistema e visual neutro.** Tema neutro, tela de escolha, endereços por sistema, menu e listas separadas, botão de sol e lua. O D&D fica com o tema de mapa. O OP aparece "em construção".
- [ ] **E2 · Separar o motor.** Mapa do que é comum e do que é de cada sistema, uma interface pequena, o D&D respondendo por ela. Nada muda para quem joga D&D.
- [ ] **E3 · Regras do OP.** Motor separado, um teste para cada regra e [op-regras.md](op-regras.md) completo.
- [ ] **E4 · Agente.** Criar, ficha, inventário com carga, diário, retrato, subir de NEX com desfazer, três prontos, PDF, duplicar, exportar e importar.
- [ ] **E5 · Dados.** Vários d20, fica o maior ou o menor; a tela mostra todos. O crítico segue a arma.
- [ ] **E6 · Conteúdo próprio, junto de cada coisa.** Origens, poderes, trilhas, rituais, armas, itens e ameaças. O OP sai de "em construção".
- [ ] **E7 · Campanha.** Tudo o que a campanha tem, com as regras do OP. O que é só do D&D some.
- [ ] **E8 · Visual e revisão.** O dossiê em todas as telas do OP, emblema por classe, os três visuais revisados, README e [como-testar.md](como-testar.md).

## Regras do trabalho

- **O banco do Pedro não é tocado.** Tudo roda no ambiente à parte (`./ponta-a-ponta.cmd`). Antes da primeira migração: backup em `D:\Projetos\backups-flyrpg` e ensaio numa cópia, com os personagens e as campanhas de D&D iguais no fim. Backups e bancos de ensaio não se apagam.
- **Privacidade:** o jogador nunca recebe o que é só do mestre, com teste na API. Conteúdo próprio nunca é público.
- **Contas no servidor:** a tela não calcula regra.
- Contraste mínimo de 4,5 nos três visuais, de dia e de noite, medido por teste. Teclado, leitor de tela, tamanhos de letra, "reduzir movimento", app instalado e ficha sem internet valem para os dois sistemas.
- Sem biblioteca nova de interface. As letras ficam no projeto, com a licença.
- Todo bloco termina com as telas olhadas no navegador e o `./testar.cmd` dando OK. No fim de E2, E7 e E8, também o `./ponta-a-ponta.cmd`.
- Teste que cai porque algo mudou de lugar ganha o caminho novo e continua conferindo a mesma coisa.

## Licença do OP

O sistema é usado sob uma licença de comunidade, gratuita, para conteúdo não oficial. O que ela pede e onde está:

| O que ela pede | Onde está |
|---|---|
| Selo oficial, sem alterar, inteiro, com pelo menos 10% da largura da capa | No cartão da escolha e no rodapé do sistema (`SeloDaLicenca.tsx`) |
| Dizer que é não oficial | A frase ao lado do selo |
| Avisar que há material gerado por IA | Junto do selo |
| Avisar de conteúdo sensível | "Contém violência e terror", junto do selo |
| Nenhum texto dos livros | Só contas, nomes gerais e descrições escritas aqui, do zero |
| Nada de nomes próprios da história, logos ou identidade visual oficial | No portal o sistema se chama "OP"; os desenhos são do projeto |

O nome que aparece na tela fica num lugar só (`flyrpg.sistemas.nome-do-op`, em `application.yml`) e pode ser trocado por `FLYRPG_NOME_DO_OP` no `.env`, que não vai para o git. Sem a variável, aparece "OP".

## Decisões tomadas no caminho

Escolhidas pela mais simples e fácil de desfazer.

| Bloco | Decisão | Por quê |
|---|---|---|
| E1 | O endereço do D&D é `/dnd5e` e o do OP, `/op`. Os antigos (`/personagens/7`, `/campanhas/3`) são levados para o D&D, e uma campanha de outro sistema se acerta sozinha | Tudo o que existia era D&D |
| E1 | A tela de entrar usa as tintas do tema do mapa | O desenho é o mesmo de antes, sem mudar nada |
| E1 | O convite que não existe e o carregamento usam o visual neutro | Não pertencem a um sistema |
| E1 | O cartão do OP também avisa "Contém violência e terror" | A licença pede aviso de conteúdo sensível |
| E1 | O nome do OP chega às telas pela API e fica guardado no aparelho | Um lugar só para trocar, e funciona sem internet |
