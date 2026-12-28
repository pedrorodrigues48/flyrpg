<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/img/capa-escura.svg">
    <img src="docs/img/capa-clara.svg" width="100%" alt="FlyRPG: um mapa com montanhas, cidade, castelo, igreja, navio, foguete e serpente do mar">
  </picture>
</p>

<!--
Vídeo de demonstração. Depois de gravar: abra este arquivo no editor do GitHub, arraste o vídeo (.mp4, até 10 MB)
para cá, deixe o endereço que aparecer sozinho numa linha e apague estas marcas de comentário.

https://github.com/user-attachments/assets/COLE-AQUI
-->

# FlyRPG

Site para jogar RPG de mesa: a ficha faz as contas, o mestre prepara a sessão e o grupo joga junto, ao vivo.

[![Testes](https://github.com/pedrorodrigues48/flyrpg/actions/workflows/testes.yml/badge.svg?branch=main)](https://github.com/pedrorodrigues48/flyrpg/actions/workflows/testes.yml)
![Java 21](https://img.shields.io/badge/Java-21-175660)
![Spring Boot 4](https://img.shields.io/badge/Spring_Boot-4-175660)
![React 19](https://img.shields.io/badge/React-19-175660)
![PostgreSQL 18](https://img.shields.io/badge/PostgreSQL-18-175660)
[![Licença MIT](https://img.shields.io/badge/licen%C3%A7a-MIT-175660)](LICENSE)

**[O que faz](#o-que-faz)** · **[Por dentro](#por-dentro)** · **[Como rodar](#como-rodar)**

O site ainda não está no ar: por enquanto, roda no seu computador.

## Dois sistemas, duas caras

- **D&D 5e**, fantasia: a ficha é um pergaminho sobre um mapa, com a roda dos seis atributos.
- **OP 1.3**, investigação paranormal: a ficha é um dossiê, com folhas datilografadas e foto presa com clipe.

<p>
  <picture>
    <source media="(max-width: 600px)" srcset="docs/img/ficha-recorte.png">
    <img src="docs/img/ficha.png" width="376" alt="Ficha de D&D do Borin: vida, Classe de Armadura, iniciativa, atributos, perícias e dados">
  </picture>
  <picture>
    <source media="(max-width: 600px)" srcset="docs/img/op-ficha-recorte.png">
    <img src="docs/img/op-ficha.png" width="423" alt="Ficha de OP 1.3 da Teresa: Vida, Sanidade, Esforço, pentágono de atributos, perícias e dados">
  </picture>
</p>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="frontend/src/sistemas/op/selo-branco.png">
  <img src="frontend/src/sistemas/op/selo-preto.png" width="110" alt="Selo da licença: não oficial, não canônico">
</picture>

Este é um conteúdo não oficial, publicado sob a Licença da Comunidade de Ordem Paranormal.

Contém material gerado por inteligência artificial. Contém violência e terror.

## O que faz

### Para quem joga

- Cria o personagem passo a passo ou começa com um pronto
- A ficha calcula os bônus, a defesa, a vida e a carga
- Um clique rola a perícia, o ataque ou a magia
- Sobe de nível, e dá para desfazer
- Funciona no celular e sai em PDF

<picture>
  <source media="(max-width: 600px)" srcset="docs/img/magias-recorte.png">
  <img src="docs/img/magias.png" width="800" alt="Magias da Elara, com a dificuldade, o ataque e o botão Conjurar em cada uma">
</picture>

### Para quem mestra

- Campanha com convite por link
- 334 monstros de D&D em português, e os que o mestre criar
- Iniciativa, vida, condições e dano numa tela só, com desfazer
- Sessões, wiki, agenda e notas que só o mestre lê
- Lojas, tesouros e calendário do mundo nas campanhas de D&D

<picture>
  <source media="(max-width: 600px)" srcset="docs/img/campanha-mestre-recorte.png">
  <img src="docs/img/campanha-mestre.png" width="800" alt="Tela do mestre: ordem de iniciativa com a vida de cada um, mapa, dados e conversa">
</picture>

### Na mesa ao vivo

- Rolagens, conversa e turnos aparecem para todos na hora
- O mestre revela cartas, pistas e imagens quando quiser
- Mapa com grade, régua e névoa
- Cada jogador move só o próprio personagem
- Se a conexão cair, as telas continuam se atualizando de tempos em tempos

O mesmo mapa, na mesma hora. Primeiro o do mestre, com os goblins G1 e G2 na parte escura; depois o do jogador, que não recebe nada dali:

<p>
  <img src="docs/img/mapa.png" width="396" alt="Mapa do mestre: a parte escondida aparece mais escura, com dois goblins">
  <img src="docs/img/mapa-jogador.png" width="396" alt="Mapa do jogador: só a parte revelada, o resto preto e nenhum goblin">
</p>

## Por dentro

```mermaid
flowchart TB
    T["Telas<br/>React + TypeScript"] -->|"HTTP: pede e muda"| A["API<br/>Spring Boot"]
    A --> R["Regras do jogo<br/>Java puro"]
    A --> B[("PostgreSQL")]
    A --> M["Mesa ao vivo<br/>WebSocket"]
    M -.->|"avisa o que mudou"| T
```

**Regras em Java puro.** Uma ficha tem muitas contas, e testar cada uma com servidor e banco seria lento. As regras ficam num pacote que não importa Spring nem banco: recebem as escolhas do jogador e devolvem os números. [`regras/`](src/main/java/br/com/flyrpg/regras) · [testes](src/test/java/br/com/flyrpg/regras)

**A névoa é cortada no servidor.** Esconder o mapa só na tela não basta: a imagem inteira estaria no navegador do jogador. A API pinta de preto as casas escondidas, grava outro arquivo e manda só esse. Os monstros da parte escondida também não vão. [`ImagemDoMapa.java`](src/main/java/br/com/flyrpg/mapa/ImagemDoMapa.java) · [teste](src/test/java/br/com/flyrpg/mapa/NevoaApiTest.java)

**O WebSocket só avisa.** Mandar os dados pela conexão ao vivo exigiria filtrar cada mensagem para cada pessoa. Aqui o aviso diz só o que mudou, como "combate" ou "mapa", e cada tela busca pela API, que já confere quem pode ver o quê. [`MesaHandler.java`](src/main/java/br/com/flyrpg/mesa/MesaHandler.java) · [teste](src/test/java/br/com/flyrpg/mesa/MesaHandlerTest.java)

**Dois cliques em "Comprar".** Dois cliques rápidos levavam dois itens e pagavam um: a segunda gravação apagava a primeira. Um teste com duas transações ao mesmo tempo provou o erro. Agora quem vai mudar o personagem segura a linha dele no banco, e o segundo clique espera. [`PersonagemRepository.java`](src/main/java/br/com/flyrpg/personagem/PersonagemRepository.java) · [teste](src/test/java/br/com/flyrpg/personagem/DuasAcoesAoMesmoTempoTest.java)

**Um motor por sistema de RPG.** D&D tem Classe de Armadura; OP tem Defesa e Sanidade. Para mostrar um personagem, a campanha não precisa saber de qual sistema ele é: pergunta resumo, vida, defesa, iniciativa e condições por uma interface pequena, e cada sistema responde do seu jeito. [`SistemaDeRpg.java`](src/main/java/br/com/flyrpg/sistema/SistemaDeRpg.java) · [D&D](src/main/java/br/com/flyrpg/personagem/Dnd5eNoPortal.java) · [OP](src/main/java/br/com/flyrpg/op/OpNoPortal.java)

### Testes

São 1.829, todos passando em 28/12/2026:

| Quantos | O que conferem |
|---:|---|
| 805 | As regras dos dois sistemas, sem servidor nem banco |
| 587 | A API com um PostgreSQL de verdade: respostas, permissões e gravação |
| 136 | Outras partes do servidor: dados, imagens, limites e conexões |
| 274 | As telas, e o contraste das cores de dia e de noite |
| 27 | O site inteiro num navegador, com mestre e jogador ao mesmo tempo |

Os quatro primeiros grupos rodam no GitHub a cada push. Os 27 do navegador rodam no computador, com `./ponta-a-ponta.cmd`.

## Como rodar

Precisa de Java 21, Node.js 24 e Docker aberto. No Windows:

```bash
git clone https://github.com/pedrorodrigues48/flyrpg.git
cd flyrpg/frontend
npm install
cd ..
./rodar.cmd
```

O navegador abre em http://localhost:5173. Linux, macOS, testes e o passo a passo de cada tela: [docs/como-testar.md](docs/como-testar.md).

## Mais detalhes

- [Tudo o que o site faz](docs/funcionalidades.md), etapa por etapa, com mais imagens
- [Como publicar](docs/publicar.md) no Render, com o banco no Neon
- [Arquitetura](docs/arquitetura.md): camadas, banco, papéis e [organização das pastas](docs/arquitetura.md#bloco-9--as-pastas-do-código)
- [Regras do OP 1.3](docs/op-regras.md): cada uma com a fonte e o que falta conferir no livro

As imagens usam contas e personagens inventados.

## Licenças

### Código

O código do FlyRPG está sob a licença MIT: veja [LICENSE](LICENSE).

### Imagens

A licença MIT **não vale** para as três imagens da tela de escolha do sistema: a pintura do cartão do D&D está sob a GNU GPL v2 ou posterior, e as duas fotos, sob a CC BY 2.0. Também não vale para os desenhos do [game-icons.net](https://game-icons.net), de Lorc e Delapouite, sob a [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/) e com as cores alteradas, nem para os ícones do [Lucide](https://lucide.dev), sob a ISC. Autores, origens e licenças: [docs/creditos-das-imagens.md](docs/creditos-das-imagens.md).

### Conteúdo de jogo

This work includes material taken from the System Reference Document 5.1 ("SRD 5.1") by Wizards of the Coast LLC and available at https://dnd.wizards.com/resources/systems-reference-document. The SRD 5.1 is licensed under the Creative Commons Attribution 4.0 International License available at https://creativecommons.org/licenses/by/4.0/legalcode.

This work includes material from the System Reference Document 5.2 ("SRD 5.2") by Wizards of the Coast LLC, available at https://www.dndbeyond.com/srd. The SRD 5.2 is licensed under the Creative Commons Attribution 4.0 International License, available at https://creativecommons.org/licenses/by/4.0/legalcode. Dele vem só a tabela de orçamento de XP dos encontros.

Os dados do SRD 5.1 vêm do [5e-database](https://github.com/5e-bits/5e-database), com licença MIT ([cópia](scripts/srd/LICENCA-5e-database.md)).

Os nomes de regras, magias e itens foram traduzidos para o português a partir do SRD 5.1. Nenhum conteúdo dos livros pagos é usado.

O OP 1.3 é conteúdo de comunidade, não oficial, sob uma licença gratuita: o selo e o aviso dela aparecem no cartão do sistema e na ficha em PDF. A maior parte das descrições de classes, origens, poderes, trilhas, condições e itens comuns são textos do livro básico, Conteúdo Open Game sob a [Open Game License 1.0a](docs/licencas/OGL-1.0a.txt): a licença MIT não vale para elas. Os demais são resumos do FlyRPG, fora da OGL: rituais, poderes e itens paranormais e o que mais a página "Licenças e créditos" lista. O que a licença pede e onde está: [docs/etapa-e.md](docs/etapa-e.md).
