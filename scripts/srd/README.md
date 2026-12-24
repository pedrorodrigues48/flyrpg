# Catálogo do SRD 5.1

`src/main/resources/srd/*.json` é **gerado**: não editar à mão. Para mudar uma tradução, edite `traducao/` e rode, na raiz do projeto:

```bash
node scripts/srd/gerar.mjs
```

| Pasta | O que tem |
|---|---|
| `src/test/resources/srd-fonte/` | os dados originais, em inglês, sem nenhuma mudança |
| `scripts/srd/traducao/` | o português, escrito para o FlyRPG, com a chave igual ao `index` da fonte |
| `src/main/resources/srd/` | o resultado, que o `CarregadorDoSrd` copia para o banco quando a API sobe |

As magias ficam em `traducao/magias/circulo-N.md`, assim:

```
## <index da fonte> · Nome em português
Um parágrafo por linha. "- " faz lista, "|" faz tabela, **isto** é negrito.
+ O texto de "em círculos maiores".
M: O componente material.
```

O que a fonte só diz no meio do texto (quantos ataques, o que rola depois, áreas trocadas) está em `magias-do-texto.mjs`, com o motivo de cada um.

Os monstros ficam em `traducao/monstros`:

| Arquivo | O que tem |
|---|---|
| `nomes.txt` | `index`, nome e como o texto o chama, separados por barra ("o lobo", "a harpia"); os dragões saem do script |
| `trechos.txt` | os nomes dos traços e das ações |
| `textos.md` | a frase em inglês no `## ` e o português embaixo. O script troca o nome por `@o` e cada número por `$1`, `$2`, então cada frase é traduzida uma vez só |
| `macros.txt` | pedaços que se repetem dentro das frases, chamados com `{NOME}` |
| `historias.md` | a descrição dos 45 monstros que têm uma |

No português: `@O`, `d@o`, `n@o`, `a@o`, `pel@o` viram "O lobo", "da harpia"...; `%ele`, `%dele` e `~` seguem o gênero do monstro; `$1m` passa pés para metros, `$1M` milhas para km e `$1in` polegadas para cm; `[fireball]` vira o nome da magia; `¶` é um parágrafo novo. O script para se um número do inglês sumir. Os ataques, a conjuração, os sentidos e os idiomas são montados por `monstros.mjs`, e o que dá para rolar é lido do texto em inglês.

- **De onde vem:** [5e-bits/5e-database](https://github.com/5e-bits/5e-database), pasta `src/2014/en`, commit `a6212beb4b278917c2cff41c2b04c4ef4f3e0d6f`. O texto é do SRD 5.1 (CC-BY 4.0); a organização em JSON é do projeto deles, com licença MIT ([a cópia está aqui](LICENCA-5e-database.md)).
- **Os números** (dado, bônus, CD, preço, peso) saem da fonte. Só os textos vêm da tradução.
- **O script para** se faltar ou sobrar tradução. Os testes conferem a quantidade e os valores com a fonte.
- **Os códigos não mudam nunca**: os personagens guardam o código, não o número da linha.
