# Etapas B (Mestre) e C (Mesa ao vivo)

Este arquivo é a **fonte da verdade do progresso**. Para continuar depois de um `/clear`, diga: **"segue o docs/etapa-b-c.md"**.

## Como trabalhar

- Um bloco por vez, na ordem. Cada bloco: regra/API + testes + tela, `./testar.cmd` com OK, commit (Conventional Commits, em inglês, sem menção a IA).
- A cada 2 ou 3 blocos: marcar aqui, fazer commit e avisar que dá para dar `/clear`.
- Branches: `feat/etapa-b` até o fim da Etapa B (merge na `main`), depois `feat/etapa-c`.
- Sem `git push` sem o Pedro pedir. `docs/estudo-com-claude-chat.md` é dele: não mexer.
- Telas no tema `dnd5e`, com os componentes `.ds-*` de `frontend/src/styles`; nenhuma cor ou fonte fixa fora de `styles/temas/`.
- Só conteúdo do SRD (CC-BY 4.0).
- Se o Docker estiver parado: `%LOCALAPPDATA%\Programs\DockerDesktop\Docker Desktop.exe`.

## Blocos

### Preparação
- [x] 0 · Merge de `feat/design-ficha` e `feat/design-temas` na `main`

### Etapa B · Mestre
- [x] B1 · Campanhas: criar, listar, apagar, papéis de mestre e jogador → tela "Campanhas"
- [x] B2 · Convite por código: entrar com um personagem, trocar de personagem, sair, remover → link de convite
- [x] B3 · Cartões dos personagens na campanha (retrato, nome, PV, CA, condições); PV exato só para o mestre e o dono *(design 3)*
- [x] B4 · Histórico de rolagens compartilhado na campanha, com rolagem secreta do mestre *(design 2)*
- [x] B5 · Rolagens com impacto: animação de 1 s, 20 natural dourado, 1 natural treme, dado descartado riscado *(design 2)*
- [x] B6 · Escudo do Mestre: PV, CA, percepção passiva, CD de magia e condições do grupo; mestre abre a ficha (só leitura) *(design 3)*
- [x] B7 · Sessões: agenda, resumo para todos, notas privadas do mestre
- [x] B8 · Bestiário: monstros do SRD e monstros próprios, com busca
- [x] B9 · Construtor de encontros com dificuldade calculada pelo grupo *(ver "Decisões em aberto")*
- [x] B10 · Rastreador de iniciativa com PV e condições dos monstros, dentro do Escudo *(design 3)*
- [x] B11 · Wiki da campanha: NPCs, lugares, facções e linha do tempo, com o que os jogadores veem
- [x] B12 · Tesouros e recompensas: o mestre distribui e cai no inventário
- [x] B13 · Ferramentas rápidas: tabelas de consulta e geradores (nomes, tavernas, ganchos)
- [x] B14 · Compêndio com busca instantânea em painel lateral, sem sair da ficha *(design 3)*
- [x] B15 · Fechamento: passo a passo para testar, merge na `main`

### Etapa C · Mesa ao vivo (WebSocket)
- [x] C1 · Sala da sessão: quem está na mesa e rolagens aparecendo para todos
- [x] C2 · Chat da sala
- [x] C3 · Iniciativa ao vivo
- [ ] C4 · Handouts (texto e imagem) que o mestre revela na hora
- [ ] C5 · Agenda da mesa: cada um marca quando pode jogar
- [ ] C6 · Mapa simples com as fichas dos personagens
- [ ] C7 · Fechamento: passo a passo para testar, merge na `main`

### Entrega
- [ ] README com prints
- [ ] `docs/estudo.md` com o roteiro de estudo do código

## Decisões em aberto

- **B9, dificuldade do encontro:** o SRD 5.1 não traz a tabela de orçamento de XP por nível (ela é do Livro do Mestre). O SRD 5.2, também CC-BY 4.0, traz uma (baixa, moderada, alta). Proposta: usar a do SRD 5.2 e citar a atribuição. Pedro confirmou ("pode seguir"): usada a tabela do SRD 5.2, valores digitados de memória (conferir com o SRD 5.2 oficial se quiser).
