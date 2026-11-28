# Guia para Iniciantes — Mekanism: Bio-Synthesis

Bem-vindo ao **Mekanism: Bio-Synthesis**. Este guia mostra passo a passo como começar do zero no survival até dominar a hidropônica universal e o multibloco **Myco-Bioreactor**.

---

## Mapa Rápido de Progressão

```mermaid
flowchart LR
    P0["1. Bootstrap no PRC<br/>8x Carvão Vegetal + Água + O₂<br/>→ Activated Biochar"] --> P1["2. Liga & Solo Vivo<br/>Metallurgic Infuser → Biocarbon Alloy<br/>PRC → Black Dirt (Solo Vivo 3×)"]
    P1 --> P2["3. Cadeia Química<br/>Pyrolytic Retort (Biochar + Wood Vinegar + Syngas)<br/>Microbial Fermenter (Inoculant + Liquid NPK)<br/>Nitrogen Fixer (Ammonia)"]
    P2 --> P3["4. Cultivo em Escala<br/>Hydroponic Growth Chamber (1×2)<br/>Liquid NPK = 4× velocidade e 2× drops<br/>Suporta TODAS as plantas e mods"]
    P3 --> P4["5. Multibloco Endgame<br/>Myco-Bioreactor (3×3×3 a 7×7×7)<br/>Modo A: Mycelial Fiber + Bio-Resin<br/>Modo B: Remediação Nuclear"]
```

---

## Passo 1 — Seu Primeiro `Activated Biochar` e `Biocarbon Alloy`

Antes de construir as máquinas do mod, você já consegue destravar os materiais iniciais usando máquinas padrão do **Mekanism**:

1. **Activated Biochar (Bootstrap na Pressurized Reaction Chamber — PRC):**
   - **Entrada:** `8x Charcoal` + `500 mB Água` + `100 mB Oxigênio` (`2.000 FE`, `400 ticks`)
   - **Saída:** `1x Activated Biochar` *(queima por `3.200 ticks` em fornalhas — o dobro do carvão comum!)*
2. **Gás/Infusão `Biochar`:**
   - Coloque `1x Activated Biochar` no conversor de infusão (ou slot extra do *Metallurgic Infuser*) para gerar **`20 mB` de `Biochar`**.
3. **Biocarbon Alloy (`alloy_biocarbon`):**
   - No **Metallurgic Infuser**: `1x Steel Ingot` + `20 mB Biochar` → **`1x Biocarbon Alloy`**.

> [!TIP]
> Assim que tiver suas primeiras `Biocarbon Alloy`, faça logo a **Pyrolytic Retort**: nela, cada `4x Troncos` vira `2x Activated Biochar` + `250 mB Wood Vinegar` + `500 mB Syngas` — muito mais barato que a receita de bootstrap no PRC!

---

## Passo 2 — `Black Dirt` (Solo Vivo Universal)

A **Black Dirt** substitui terra arada com vantagens enormes para qualquer fazenda manual ou automática:

- **Receita (no PRC):** `1x Dirt` + `250 mB Microbial Inoculant` + `20 mB Biochar` (`1.000 FE`) → **`1x Black Dirt`**.
- **Por que usar:**
  - **Velocidade `3×` padrão:** multiplica os *random ticks* da planta acima (configurável em `black_dirt.tickMultiplier`).
  - **Nunca resseca nem precisa de água por perto:** trava na umidade máxima (`7`) permanentemente.
  - **Imune a pisoteio:** pular em cima ou cair com mobs não transforma de volta em terra.
  - **Planta qualquer coisa direto em cima:** aceita sementes comuns (`Wheat`, `Carrots`, `Potatoes`, `Melon`, `Pumpkin`), **Cana-de-Açúcar, Cacto, Bambu, Mudas de Árvores (`Saplings`), Flores, Cogumelos, Nether Wart** e cultivos de outros mods — acelerando inclusive plantas altas em coluna até **4 blocos de altura**.

---

## Passo 3 — Ferramentas Úteis no Dia a Dia

### `Botanical Scanner`
- **Craft:** `4x Biocarbon Alloy`, `2x Basic Control Circuit`, `1x Energy Tablet`, `1x Painel de Vidro`, `1x Activated Biochar`.
- **Energia:** armazena `50.000 FE` (`100 FE` por leitura). Recarregue em qualquer *Energetic Infuser* ou cubo de energia do Mekanism.
- **Como usar:**
  - **Clique direito em uma plantação ou solo:** mostra % de crescimento, multiplicador do solo (`3x Black Dirt`, `1x Hydrated`, etc.), radiação no bloco (`Sv/h`) e umidade do bioma.
  - **Clique direito no ar:** lê radiação ambiente e umidade atual do bioma.

### `Nutrient Capsule`
- **Craft:** `2x Biocarbon Alloy`, `1x HDPE Sheet`, `2x Painel de Vidro`, `1x Basic Fluid Tank`.
- **Função:** tanque portátil pressurizado de **`8.000 mB`** que aceita fluidos nutritivos. Cada dose consome **`250 mB`**, restaurando **`6` pontos de fome (`3` perninhos)** com alta saturação e concedendo **Regeneração I por `4 s` (`80 ticks`)**.

---

## Passo 4 — Máquinas Base de Processamento

| Máquina | Entrada Típica | Saída | Energia Padrão | Dica Prática |
| :--- | :--- | :--- | :--- | :--- |
| **Pyrolytic Retort** | Troncos (`4x`), Mudas (`4x`), `Bio-Fuel`, Bambu, Folhas, Trigo | `Activated Biochar` + fluido `Wood Vinegar` + gás `Syngas` | `60 FE/t` | Queime o `Syngas` no **Gas-Burning Generator** (`120 FE/mB`) para gerar energia limpa da sua própria fazenda. |
| **Microbial Fermenter** | `Bio-Fuel` + `Activated Biochar` + Água *(ou `Humic Compost` + `Wood Vinegar`)* | `Microbial Inoculant` *(ou `Liquid NPK Slurry`)* + chance de `Humic Compost` | `40 FE/t` | Receita de arranque para `Humic Compost`: `2x Bone Meal + Activated Biochar + Bio-Fuel` na mesa de craft! |
| **Atmospheric Nitrogen Fixer** | `300 mB Hydrogen` (absorve nitrogênio do ar se houver faces abertas) | `200 mB Ammonia` (`100 ticks`) | `250 FE/t` | Use a `Ammonia` no PRC com `1x Bone Meal + 250 mB Água` para multiplicar em **`4x Humic Compost`**. |

---

## Passo 5 — `Hydroponic Growth Chamber` (Câmara Hidropônica `1×2`)

A Câmara Hidropônica ocupa **2 blocos de altura (`1×2×1`)**: deixe pelo menos 1 bloco livre acima ao posicioná-la.

1. **O que precisa para funcionar:**
   - **Energia:** `80 FE/t` base (capacidade `64.000 FE`).
   - **Semente / Planta (slot superior esquerdo):** **não é consumida** — funciona como matriz infinita!
   - **Spectrum Grow Bulb (slot inferior esquerdo):** obrigatório ter ao menos uma lâmpada instalada (`Basic` → `Ultimate`).
   - **Fluido:**
     - **Água (`250 mB`/ciclo):** velocidade `1×`, rendimento da lâmpada (`1×` na Basic).
     - **`Liquid NPK Slurry` (`100 mB`/ciclo):** multiplica a **velocidade em `4×`** e o **rendimento em `2×`** em cima do multiplicador da lâmpada!
2. **Qual planta funciona?**
   - **Todas!** Além das receitas balanceadas integradas (`Wheat`, `Melon`, `Pumpkin`, `Nether Wart`, `Chorus`, cogumelos, árvores, etc.), ela identifica automaticamente sementes, crops, mudas, flores, cactos, canas e culturas de **qualquer outro mod instalado**, consultando as *loot tables* reais de cada planta.
3. **Configuração de Lados (Side Config padrão):**
   - Entrada de Sementes: `Top` / `Left` / `Front`
   - Entrada da Lâmpada (`Extra`): `Back`
   - Saída dos Colhidos: `Right` / `Bottom` *(com Auto-Eject compatível)*
   - Upgrades aceitos: `Speed`, `Energy`, `Muffling`.

---

## Passo 5B — Evoluindo Máquinas para `Advanced` (3 Trilhas), `Elite` (5 Trilhas) e `Ultimate` (7 Trilhas)

Você não precisa quebrar nem esvaziar suas máquinas para evoluir de tier:

1. **Upgrade direto no mundo:** clique com o botão direito usando o **`Advanced Tier Installer`** em uma máquina `Basic`, **`Elite Tier Installer`** em uma `Advanced`, ou **`Ultimate Tier Installer`** em uma `Elite`. Todos os fluidos, gases, calor, itens, `Side Config` e upgrades (`Speed` / `Energy` / `Muffling`) são preservados.
2. **Craft na bancada:** você também pode cercar a máquina anterior com `Biocarbon Alloy` (ou `Bio-Polymer Sheet` na Hidropônica), circuitos e ligas do tier (`Advanced` = `Infused Alloy` + `Advanced Circuit`; `Elite` = `Reinforced Alloy` + `Elite Circuit`; `Ultimate` = `Atomic Alloy` + `Ultimate Circuit`).

| Tier | Trilhas | Tanques | Bônus por Máquina |
| :--- | :---: | :---: | :--- |
| **Advanced** *(Vermelho `#C9071F`)* | `3` | `30.000 mB/L` | **Retort:** `+50%` vel. / `+25%` fluido+gás `>500 K` · **Fermenter:** `-25%` fluido + `2x` subproduto (`>=75%`) · **Hydroponic:** `25%` reciclo · **Nitrogen:** `100%–200%` vel. + Compost a cada `8` ciclos |
| **Elite** *(Ciano `#2CB7BD`)* | `5` | `50.000 mB/L` | **Retort:** `+100%` vel. / `+50%` fluido+gás `>500 K` · **Fermenter:** `-40%` fluido + `3x` subproduto (`>=60%`) · **Hydroponic:** `50%` reciclo · **Nitrogen:** `150%–250%` vel. + Compost a cada `4` ciclos |
| **Ultimate** *(Roxo `#AB5AAF`)* | `7` | `100.000 mB/L` | **Retort:** `+150%` vel. / `+100%` fluido+gás `>500 K` · **Fermenter:** `-50%` fluido + `4x` subproduto (`>=45%`) · **Hydroponic:** `75%` reciclo · **Nitrogen:** `200%–300%` vel. + Compost a cada `2` ciclos |

> [!TIP]
> Nas variantes **Advanced**, **Elite** e **Ultimate** do `Pyrolytic Retort`, `Microbial Fermenter` e `Hydroponic Chamber`, clique no botão **Auto-Sort** na GUI para dividir os itens de entrada automaticamente entre as 3, 5 ou 7 pistas paralelas.

---

## Passo 6 — Multibloco `Myco-Bioreactor` (`3×3×3` até `7×7×7`)

Quando precisar de **Mycelial Fiber**, **Bio-Resin**, **`Bio-Polymer Sheet`** ou quiser **descontaminar radiação / lixo nuclear**, monte o **Myco-Bioreactor**.

### Regras de Montagem
- **Tamanho:** qualquer prisma retangular **oco** de **`3×3×3`** até **`7×7×7`**.
- **Cantos e 12 Arestas externas:** **obrigatório usar `Bioreactor Casing`** (eles conectam automaticamente entre si sem bordas duplicadas!).
- **Faces planas (paredes, teto e piso internos das faces):** podem usar `Bioreactor Casing`, `Bioreactor Glass` (conectável e transparente para ver o núcleo), `Bioreactor Valve` (I/O de itens, fluidos, gases e energia) ou `Bioreactor Intake Valve` (captação de radiação ambiente).
- **Interior:** totalmente **vazio/oco** (blocos de ar). Quanto maior o volume interno $V_{\text{int}}$, maior a capacidade dos tanques (`16.000 mB × V_int`) e o número de operações paralelas por ciclo (`V_int / 2 + 1`).

### Modos de Operação (botão na GUI)
1. **Modo A — `Bio-Synthesis` (`400 FE/t` base):**
   - **Entradas:** `500 mB Microbial Inoculant` + `250 mB Wood Vinegar` + `2x` substrato orgânico (ex.: troncos/madeira).
   - **Saídas:** `2x Mycelial Fiber` + `500 mB Bio-Resin`.
   - Combine `1x Mycelial Fiber` + `250 mB Bio-Resin` + `50 mB Hydrogen` no **PRC** → **`2x Bio-Polymer Sheet`**!
2. **Modo B — `Myco-Remediation` (`800 FE/t` base):**
   - **Entradas:** **`100 mB Spent Nuclear Waste`** *(ou `0,5 Sv` de radiação ambiente drenada dos chunks próximos se você tiver `Bioreactor Intake Valve` instalada na estrutura)* + `250 mB Microbial Inoculant` + `2x` catalisador:
     - `Activated Biochar` → **`1x Neutralized Ash`** *(que vira **`4x Bone Meal`** na mesa de craft, **`Fluorite Gem`** no Enricher ou **`Lead Dust`** no Crusher!)*
     - `Fluorite Gem` → **`1x Polonium Pellet`**
     - `Mycelial Fiber` → **`2x Polonium Pellet`**
     - `Yellow Cake Uranium` ou `Coal`/`Charcoal` → **`1x Plutonium Pellet`**

### Módulos Endgame do MekaSuit
- **`Photosynthetic Unit`**: recarrega a energia do MekaSuit quando exposto à luz solar (bônus extra em cima de `Grass Block` ou `Black Dirt`).
- **`Myco-Detox Unit`**: neutraliza radiação e efeitos tóxicos no usuário do MekaSuit.
