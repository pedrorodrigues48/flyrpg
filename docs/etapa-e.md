# Etapa E: a escolha do sistema e o OP

O FlyRPG passa a ter mais de um sistema de RPG. Fora de um sistema o site é neutro; dentro, tudo tem a cara dele.
O segundo sistema é o **OP 1.3** (RPG de investigação paranormal, 1ª edição na versão 1.3: d20 e cinco atributos).

Pronta, testada pelo Pedro e na `main` desde 26/12/2026. Foi feita na branch `feat/etapa-e`.

## Blocos

- [x] **E1 · Escolha do sistema e visual neutro.** Tema neutro, tela de escolha, endereços por sistema, menu e listas separadas, botão de sol e lua. O D&D fica com o tema de mapa. O OP aparece "em construção".
- [x] **E2 · Separar o motor.** Mapa do que é comum e do que é de cada sistema, uma interface pequena, o D&D respondendo por ela. Nada muda para quem joga D&D.
- [x] **E3 · Regras do OP.** Motor separado, um teste para cada regra e [op-regras.md](op-regras.md) completo.
- [x] **E4 · Agente.** Criar, ficha, inventário com carga, diário, retrato, subir de NEX com desfazer, três prontos, PDF, duplicar, exportar e importar.
- [x] **E5 · Dados.** Vários d20, fica o maior ou o menor; a tela mostra todos. O crítico segue a arma.
- [x] **E6 · Conteúdo próprio, junto de cada coisa.** Origens, poderes, trilhas, rituais, armas, itens e ameaças. O OP sai de "em construção".
- [x] **E7 · Campanha.** Tudo o que a campanha tem, com as regras do OP. O que é só do D&D some.
- [x] **E8 · Visual e revisão.** O dossiê em todas as telas do OP, emblema por classe, os três visuais revisados, README e [como-testar.md](como-testar.md).

## Regras do trabalho

- **O banco do Pedro não é tocado.** Tudo roda no ambiente à parte (`./ponta-a-ponta.cmd`). Antes da primeira migração: backup em `D:\Projetos\backups-flyrpg` e ensaio numa cópia, com os personagens e as campanhas de D&D iguais no fim. Backups e bancos de ensaio não se apagam.
- **Privacidade:** o jogador nunca recebe o que é só do mestre, com teste na API. Conteúdo próprio nunca é público.
- **Contas no servidor:** a tela não calcula regra.
- Contraste mínimo de 4,5 nos três visuais, de dia e de noite, medido por teste. Teclado, leitor de tela, tamanhos de letra, "reduzir movimento", app instalado e ficha sem internet valem para os dois sistemas.
- Sem biblioteca nova de interface. As letras ficam no projeto, com a licença.
- Todo bloco termina com as telas olhadas no navegador e o `./testar.cmd` dando OK. No fim de E2, E7 e E8, também o `./ponta-a-ponta.cmd`.
- Teste que cai porque algo mudou de lugar ganha o caminho novo e continua conferindo a mesma coisa.

## O que é comum e o que é de cada sistema

```mermaid
flowchart LR
    subgraph Portal["Portal: igual para todos"]
        P["personagem<br/>dono, sistema, nome"]
        C["campanha, membros, convite"]
        O["retrato, diário, sessões, agenda,<br/>handouts, wiki, calendário, conversa,<br/>rolagens, mapa, ordem dos turnos"]
    end
    I{{"SistemaDeRpg<br/>resumo, vida, defesa,<br/>iniciativa, condições"}}
    subgraph D["D&D 5e"]
        D1["personagem_dnd5e<br/>raça, classe, nível, PV, moedas..."]
        D2["regras/dnd5e, magias, loja, baú,<br/>descansos, orçamento de XP, tesouro"]
    end
    subgraph OP["OP"]
        A1["personagem_op<br/>origem, classe, NEX, PV, Sanidade, Esforço"]
        A2["regras/op, rituais, carga,<br/>patente, ameaças"]
    end
    Portal --> I
    I -. "o D&D responde" .-> D
    I -. "o OP responde" .-> OP
```

| Comum | De cada sistema |
|---|---|
| Dono, nome, sistema e data (`personagem`) | Tudo o que está na ficha (`personagem_dnd5e`, `personagem_op`), numa tabela só dele: nenhuma coluna de um sobra vazia no outro |
| Campanha, convite, papéis, "só personagem do mesmo sistema" | O que aparece no cartão de cada personagem |
| Quem pode ver os números: o mestre e o dono. Os outros veem só a faixa | O que são esses números |
| Mapa, conversa, handouts, wiki, sessões, agenda, calendário | Tamanho das ameaças no mapa |
| Rolar, guardar e mostrar os dados | Como um teste é rolado e o que é um crítico |
| Conteúdo próprio: criar, pedir, aprovar, guardar a versão aprovada | Os tipos de conteúdo e os campos de cada um |
| Ordem dos turnos, registro e desfazer do combate | Iniciativa, dano, condições |

O portal só pergunta pela interface `SistemaDeRpg`. O que só um sistema tem não entra nela.

## Licença do OP

O sistema é usado sob uma licença de comunidade, gratuita, para conteúdo não oficial. O que ela pede e onde está:

| O que ela pede | Onde está |
|---|---|
| Selo oficial, sem alterar, inteiro, com pelo menos 10% da largura da capa | Na capa e no equivalente a ela: o cartão da escolha e a ficha em PDF (`SeloDaLicenca.tsx`) |
| Dizer que é não oficial | A frase ao lado do selo e em "Licenças e créditos"; dentro do sistema, uma linha no rodapé leva até lá |
| Avisar que há material gerado por IA | Junto do selo e em "Licenças e créditos" |
| Avisar de conteúdo sensível | "Contém violência e terror", junto do selo e em "Licenças e créditos" |
| Só o texto que é Conteúdo Open Game | Descrições do livro básico sob a [OGL 1.0a](licencas/OGL-1.0a.txt), com a licença inteira em "Licenças e créditos" (`Licencas.tsx`); os demais são resumos do FlyRPG, fora da OGL, com a lista na mesma página |
| Nada de nomes próprios da história, logos ou identidade visual oficial | No portal o sistema se chama "OP 1.3"; os desenhos e a foto do cartão têm [autor e licença](creditos-das-imagens.md) |

O nome que aparece na tela fica num lugar só (`flyrpg.sistemas.nome-do-op`, em `application.yml`) e pode ser trocado por `FLYRPG_NOME_DO_OP` no `.env`, que não vai para o git. A versão das regras fica ao lado do nome, em `NomesDosSistemas.java`, e é somada no fim: sem a variável, aparece "OP 1.3"; com outro nome, aparece ele e "1.3".

## Decisões tomadas no caminho

Escolhidas pela mais simples e fácil de desfazer.

| Bloco | Decisão | Por quê |
|---|---|---|
| E1 | O endereço do D&D é `/dnd5e` e o do OP, `/op`. Os antigos (`/personagens/7`, `/campanhas/3`) são levados para o D&D, e uma campanha de outro sistema se acerta sozinha | Tudo o que existia era D&D |
| E1 | A tela de entrar usa as tintas do tema do mapa | O desenho é o mesmo de antes, sem mudar nada |
| E1 | O convite que não existe e o carregamento usam o visual neutro | Não pertencem a um sistema |
| E1 | O cartão do OP também avisa "Contém violência e terror" | A licença pede aviso de conteúdo sensível |
| E1 | O nome do OP chega às telas pela API e fica guardado no aparelho | Um lugar só para trocar, e funciona sem internet |
| E2 | A ficha de cada sistema fica numa tabela própria (`personagem_dnd5e`, V35), ligada a `personagem` | Nenhuma coluna de um sistema vazia no outro. Ensaiada numa cópia: os 43 personagens e as outras 43 tabelas ficaram idênticos |
| E2 | Quem muda um personagem primeiro segura a linha comum e só depois lê a ficha | Com duas tabelas, ler junto poderia trazer a ficha de antes da espera |
| E3 | O catálogo do OP (26 origens, 67 poderes, 15 trilhas, 85 rituais, 34 armas, 44 itens) vem em arquivos do projeto, não no banco | Corrigir um número é mudar uma linha, sem migração |
| E3 | O que só uma fonte diz entrou mesmo assim, marcado "a conferir" em [op-regras.md](op-regras.md) | O jogo funciona hoje, e você sabe onde olhar no livro |
| E3 | Afinidade, modificações de arma e rajada estão só escritas; o site ainda não calcula | As fontes não dão os detalhes |
| E3 | A origem Patrocinador perdeu o nome de uma organização, e nomes da história ficaram de fora | A licença não deixa |
| E4 | A ficha do agente é um documento só (JSON em `personagem_op`), com uma cópia de antes de cada passo de NEX | Desfazer vira só voltar à cópia, e nenhuma conta se repete |
| E4 | No NEX 50% a pessoa escolhe entre um poder e o começo de outra trilha | As fontes são vagas; é o mais comum entre elas |
| E6 | Criar fica na própria lista (mochila, criação, subir de NEX) e no Compêndio do menu, que também importa e exporta | É onde se dá falta da coisa |
| E6 | O FlyRPG não traz nenhuma ameaça pronta do OP | As dos livros não podem entrar; o mestre cria as dele |
| E6 | Vulnerabilidade só avisa: não muda o dano sozinha. Resistência e imunidade descontam | As fontes não concordam no quanto ela soma |
| E6 | A cópia de algo pronto deixa para trás o efeito que é regra de uma habilidade só | Esses efeitos não têm como ser editados num formulário |
| E6 | Conteúdo do OP só é liberado para campanha do OP, e o do D&D para as de D&D | Um não tem o que fazer no outro |
| E5 | "Dados a mais na próxima" vale para uma rolagem e volta a zero | É como ajuda e penalidade do momento funcionam na mesa |
| E7 | O NEX que o mestre dá fica "liberado", e a pessoa escolhe na ficha. Subir sem liberação continua possível | O mestre não escolhe poder pelos outros, e quem joga sozinho não fica preso |
| E7 | Turnos morrendo e enlouquecendo contam sozinhos quando a vez da pessoa começa, e saem no registro | Ninguém precisa lembrar; o mestre desfaz se quiser |
| E7 | Campanha do OP não tem Lojas nem Tesouros | O equipamento vem da patente, e cada um pega na própria ficha |
| E7 | O encontro do OP não mede dificuldade | O sistema não tem uma conta pública confirmada por duas fontes |
| E7 | O susto de ver a ameaça rola a Vontade do grupo e já marca quem falhou; o mestre confirma | Quem decide se a pessoa viu mesmo é o mestre |
| E7 | A rolagem da ameaça é secreta, a menos que o mestre marque para mostrar | Igual ao D&D |
| E7 | O Escudo do OP é uma lista, não uma tabela | São sete números por agente: a tabela escondia metade do lado |
| E8 | No OP, a campanha é uma pasta parda com abas, igual à ficha do agente | Uma linguagem só; sai trocando um arquivo (`PastaDaCampanha.module.css`) |
| E8 | A trilha das sessões vira um quadro de pistas: papéis com alfinete e barbante. A próxima é o papel amarelo, e não um X vermelho | No OP o vermelho fica só para o perigo |
| E8 | O emblema de cada classe é um carimbo no canto da foto: divisa no combatente, chave no especialista, vela no ocultista | Desenhos do projeto, sem nada da marca oficial |
| E8 | As linhas da trilha ficaram um pouco mais altas nos dois sistemas | Com a data em duas linhas, um nome encostava no de baixo |
| E8 | Entre 721 e 960 px a letra do menu acompanha a largura da tela | O nome do sistema e o da pessoa sumiam num tablet em pé |

## Em aberto

- **33 números a conferir no livro**, marcados em [op-regras.md](op-regras.md).
- Afinidade, modificações de arma e rajada estão só escritas: o site não calcula.
- Vulnerabilidade só avisa, não muda o dano.
- Num combate que já começou, acrescentar um monstro ou uma ameaça só dá pela API: falta o botão na tela.
