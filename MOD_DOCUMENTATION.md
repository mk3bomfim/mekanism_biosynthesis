# Mekanism: Bio-Synthesis (`mekanism_biosynthesis`) — Documentação Completa

Documentação técnica e guia completo de mecânicas, blocos, itens, fluidos, químicos, máquinas, multiblocos e configuração do addon **Mekanism: Bio-Synthesis** para **Minecraft 1.21.1 (NeoForge + Mekanism 10.7)**.

> Para um passo-a-passo rápido de survival, veja também o [Guia para Iniciantes](GUIA_INICIANTES.md).

---

## 1. Visão Geral Técnica

| Propriedade | Valor |
| :--- | :--- |
| **Mod ID** | `mekanism_biosynthesis` |
| **Versão** | `1.1.1` (MC `1.21.1` · NeoForge `21.1+` · Mekanism `10.7.19+`) |
| **Pacote Base** | `com.biosynthesis.mekanism_biosynthesis` |
| **Java** | Java 21 LTS |
| **Integrações** | JEI (`jei`), Just Enough Mekanism Multiblocks (`jei_mekanism_multiblocks`), MekaSuit Modules |

---

## 2. Blocos Registrados (`BioBlocks`)

### Solo Vivo
- **`black_dirt` (`BlackDirtBlock`)**: Solo vivo permanentemente hidratado, imune a pisoteio e compatível com qualquer planta (`canSustainPlant` para crops, mudas, flores, fungos, cogumelos, cana-de-açúcar, cacto, bambu e Nether Wart sem necessidade de água adjacente). Acelera o crescimento em coluna até 4 blocos de altura via *random ticks* com multiplicador configurável (**padrão: `3x`**, faixa `1..16`).

### Máquinas (Basic, Advanced, Elite & Ultimate — Upgrade In-World via Tier Installers)
Todas as 4 máquinas abaixo utilizam modelos 3D `neoforge:composite` (`cutout` + LEDs emissivos `15/15`), renderizadores animados em tempo real (`BlockEntityRenderer`) nos tiers `Advanced`/`Elite`/`Ultimate` e upgrade direto em mundo via **`Advanced Tier Installer`**, **`Elite Tier Installer`** e **`Ultimate Tier Installer`**:

- **`pyrolytic_retort` / `advanced_*` / `elite_*` / `ultimate_pyrolytic_retort`**: Retorta pirolítica de `1×1×1` (`1` / `3` / `5` / `7` trilhas paralelas).
- **`microbial_fermenter` / `advanced_*` / `elite_*` / `ultimate_microbial_fermenter`**: Fermentador microbiano de `1×1×1` (`1` / `3` / `5` / `7` trilhas paralelas com Auto-Sort).
- **`hydroponic_chamber` / `advanced_*` / `elite_*` / `ultimate_hydroponic_chamber`**: Câmara hidropônica de **`1×2×1` de altura**, renderizando `1`, `3`, `5` ou `7` cultivos simultâneos (vanilla + modded universal via tags/drops).
- **`nitrogen_fixer` / `advanced_*` / `elite_*` / `ultimate_nitrogen_fixer`**: Fixador de nitrogênio atmosférico de `1×1×1` (`1` / `3` / `5` / `7` núcleos compressores).

### Componentes do Multibloco (`Myco-Bioreactor`)
- **`bioreactor_casing`**: Estrutura principal estilo Steel Casing Mekanism (obrigatória nas **12 arestas e 8 cantos**) com sistema CTM nativo em 4 quadrantes conectando com casings e válvulas adjacentes.
- **`bioreactor_glass`**: Vidro borossilicato em `cutout` com conexão CTM nativa sem dependência de mod externo.
- **`bioreactor_valve`**: Porta I/O de Itens, Fluidos, Químicos e Energia (permitida apenas nas faces), com controle de Redstone integrado e borda conectada aos casings vizinhos.
- **`bioreactor_intake_valve`**: Válvula de captação atmosférica com conexão contínua de borda e visor emissivo para puxar radiação ambiente de chunks no Modo B.

---

## 3. Itens, Lâmpadas & Módulos MekaSuit (`BioItems` & `BioModules`)

### Materiais e Ferramentas
| ID | Nome | Função |
| :--- | :--- | :--- |
| `activated_biochar` | Activated Biochar | Combustível (`3200 ticks` em fornalha) e catalisador industrial/bioremediação. |
| `humic_compost` | Humic Compost | Subproduto rico em húmus do Fixador de Nitrogênio. |
| `alloy_biocarbon` | Biocarbon Alloy | Liga estrutural de biocarbono para máquinas e módulos. |
| `mycelial_fiber` | Mycelial Fiber | Fibra micelial produzida no Modo A do Myco-Bioreactor e usada no Modo B. |
| `bio_polymer_sheet` | Bio-Polymer Sheet | Chapa de biopolímero derivada de `Bio-Resin`. |
| `neutralized_ash` | Neutralized Ash | Cinza nuclear neutralizada resultante da remediação com Biochar. |
| `nutrient_capsule` | Nutrient Capsule | Cápsula portátil recarregável para armazenar/aplicar nutrientes. |
| `botanical_scanner` | Botanical Scanner | Scanner energético portátil para inspeção botânica/solo. |

### Spectrum Grow Bulbs (Paleta Oficial Mekanism `BaseTier`)
| ID | Tier | Cor Oficial (Hex) | Raridade |
| :--- | :--- | :--- | :--- |
| `spectrum_grow_bulb_basic` | Basic | `#5FFF7F` | Common |
| `spectrum_grow_bulb_advanced` | Advanced | `#C9071F` | Uncommon |
| `spectrum_grow_bulb_elite` | Elite | `#30FFF9` | Rare |
| `spectrum_grow_bulb_ultimate` | Ultimate | `#A460FF` | Epic *(bônus de rendimento máximo; cultivo modded dinâmico habilitado na config já funciona em todos os tiers a partir do Basic)* |

### Módulos do MekaSuit
- **`module_photosynthetic_unit`**: Recarrega energia do MekaSuit com luz solar/fotossíntese.
- **`module_myco_detox_unit`**: Unidade de desintoxicação micelial contra radiação/efeitos nocivos.

---

## 4. Fluidos e Químicos (`BioFluids` & `BioChemicals`)

### Fluidos (com Baldes e Blocos Líquidos)
| ID | Viscosidade | Densidade | Uso Principal |
| :--- | :--- | :--- | :--- |
| `wood_vinegar` | `1200` | `1050` | Produzido na `Pyrolytic Retort`; entrada do Modo A do `Myco-Bioreactor`. |
| `microbial_inoculant` | `1000` | `1020` | Produzido no `Microbial Fermenter`; entrada obrigatória nos Modos A e B do `Myco-Bioreactor`. |
| `liquid_npk` | `1500` | `1150` | Produzido no `Microbial Fermenter`; bônus de velocidade e rendimento na `Hydroponic Chamber`. |
| `bio_resin` | `2500` | `1250` | Produzida no Modo A do `Myco-Bioreactor`. |

### Químicos (`Mekanism Chemical`)
| ID | Cor | Tipo | Uso |
| :--- | :--- | :--- | :--- |
| `syngas` | `0xA3E635` | Gás Combustível | Gerado na `Pyrolytic Retort`; queima no Gas-Burning Generator (`120 FE/mB` padrão). |
| `ammonia` | `0xBAE6FD` | Gás | Fixado pelo `Atmospheric Nitrogen Fixer`. |
| `biochar` | `0x27272A` | Infuse Type | Tipo de infusão à base de biocarbono. |

---

## 5. Máquinas & Consumo Energético (`BioConfig`)

| Máquina | Consumo Padrão | Capacidade Interna | Tanques / Mecânica Exclusiva |
| :--- | :--- | :--- | :--- |
| **Pyrolytic Retort (Basic)** | `60 FE/t` | `40.000 FE` | `1` trilha · Pirólise de biomassa/madeira em `Activated Biochar`, `Wood Vinegar` e `Syngas`. |
| **Advanced Pyrolytic Retort** | `180 FE/t` | `120.000 FE` | `3` trilhas · `30.000 mB/L` · Overdrive `> 500 K` (`+50%` velocidade térmica, `+25%` `Wood Vinegar`/`Syngas`). |
| **Elite Pyrolytic Retort** | `300 FE/t` | `250.000 FE` | `5` trilhas · `50.000 mB/L` · Overdrive `> 500 K` (`+100%` velocidade térmica, `+50%` `Wood Vinegar`/`Syngas`). |
| **Ultimate Pyrolytic Retort** | `500 FE/t` | `500.000 FE` | `7` trilhas · `100.000 mB/L` · Overdrive `> 500 K` (`+150%` velocidade térmica, `+100%` `Wood Vinegar`/`Syngas`). |
| **Microbial Fermenter (Basic)** | `40 FE/t` | `24.000 FE` | `1` trilha · Fermentação de nutrientes em `Microbial Inoculant` e `Liquid NPK`. |
| **Advanced Microbial Fermenter** | `120 FE/t` | `72.000 FE` | `3` trilhas · `30.000 mB` · Maturidade `>= 75%` (`-25%` fluido, `+15%` vel., `2x` chance subproduto). |
| **Elite Microbial Fermenter** | `200 FE/t` | `150.000 FE` | `5` trilhas · `50.000 mB` · Maturidade `>= 60%` (`-40%` fluido, `1.35x` vel., `3x` chance subproduto). |
| **Ultimate Microbial Fermenter** | `350 FE/t` | `350.000 FE` | `7` trilhas · `100.000 mB` · Maturidade `>= 45%` (`-50%` fluido, `1.65x` vel., `4x` chance subproduto). |
| **Hydroponic Growth Chamber (Basic)** | `80 FE/t` | `64.000 FE` | `1` cultivo `1×2` · `Water` ou `Liquid NPK` (`4×` vel. + `2×` drops) + `Spectrum Grow Bulb`. |
| **Advanced Hydroponic Chamber** | `240 FE/t` | `192.000 FE` | `3` cultivos · `6` saídas · `30.000 mB` · Recicla `25%` dos ciclos de fluido. |
| **Elite Hydroponic Chamber** | `400 FE/t` | `400.000 FE` | `5` cultivos · `10` saídas · `50.000 mB` · Recicla `50%` dos ciclos de fluido (1 a cada 2). |
| **Ultimate Hydroponic Chamber** | `700 FE/t` | `800.000 FE` | `7` cultivos · `14` saídas · `100.000 mB` · Recicla `75%` dos ciclos de fluido (3 a cada 4). |
| **Atmospheric Nitrogen Fixer (Basic)** | `250 FE/t` | `120.000 FE` | `1` núcleo · Extrai nitrogênio pelas faces abertas gerando `Ammonia`. |
| **Advanced Nitrogen Fixer** | `750 FE/t` | `360.000 FE` | `3` núcleos · `30.000 L` · `100%–200%` admissão (sem penalidade) + `1x Humic Compost` a cada `8` ciclos. |
| **Elite Nitrogen Fixer** | `1.250 FE/t` | `600.000 FE` | `5` núcleos · `50.000 L` · `150%–250%` admissão + `1x Humic Compost` a cada `4` ciclos. |
| **Ultimate Nitrogen Fixer** | `2.000 FE/t` | `1.000.000 FE` | `7` núcleos · `100.000 L` · `200%–300%` admissão + `1x Humic Compost` a cada `2` ciclos. |

---

## 6. Multibloco: Myco-Bioreactor (`3×3×3` a `7×7×7`)

### Regras de Construção (`MycoBioreactorValidator`)
- **Dimensões**: Prisma retangular oco de `3×3×3` até `7×7×7`.
- **Arestas e Cantos (12 arestas, 8 vértices)**: Obrigatório **`bioreactor_casing`**.
- **Faces**: Aceita `bioreactor_casing`, `bioreactor_glass`, `bioreactor_valve` e `bioreactor_intake_valve`.
- **Interior**: Totalmente oco.
- **Escala por Volume Interior ($V_{\text{int}}$)**:
  - Capacidade de cada tanque de fluido/químico: `16.000 mB × V_int`.
  - Operações paralelas por ciclo: `(V_int / 2) + 1`.
  - Capacidade de energia: `max(128.000 J, 32.000 FE × V_int)`.
  - Duração base do ciclo: `100 ticks (5,0 s)`.

### Modo A — `BIO_SYNTHESIS` (`400 FE/t` por op)
- **Entradas**: `500 mB Microbial Inoculant` + `250 mB Wood Vinegar` + `2x` substrato (ex.: toras).
- **Saídas**: `2x Mycelial Fiber` + `500 mB Bio-Resin`.

### Modo B — `MYCO_REMEDIATION` (`800 FE/t` por op)
Consome **`100 mB Spent Nuclear Waste`** (ou **`0,5 Sv` de radiação ambiente** via `bioreactor_intake_valve`) + **`250 mB Microbial Inoculant`** + `2x` catalisador:

| Catalisador (2x) | Saída |
| :--- | :--- |
| `Activated Biochar` | `1x Neutralized Ash` |
| `Fluorite Gem` | `1x Polonium Pellet` |
| `Mycelial Fiber` | `2x Polonium Pellet` |
| `Yellow Cake Uranium` | `1x Plutonium Pellet` |
| `Coal` / `Charcoal` | `1x Plutonium Pellet` |

### Áudio, Redstone & Render 3D
- **Redstone Control**: Aba padrão Mekanism (`High` / `Low` / `Disabled` / `Pulse`) verificada no bloco mestre via `canFunction()`.
- **Áudio Espacial (`BioBioreactorClientAudio`)**: Sons de formação (`bioreactor.form`), troca de modo (`bioreactor.mode_switch`), conclusão de lote (`bioreactor.batch_complete`) e loops contínuos por modo com pitch escalado pelo volume da câmara (`3×3×3` mais agudo, `7×7×7` mais grave).
- **Render 3D (`RenderMycoBioreactor`)**: Itens/blocos flutuantes em órbita 3D dentro da câmara, volume de fluido translúcido com transição de cor entre Modo A e Modo B, e brilho esmeralda nas `Intake Valves`.

---

## 7. Build & Testes

```powershell
# Datagen + Build do .jar (Java 21 LTS)
.\build_mod.bat

# Rodar suíte de GameTests (26 testes automatizados)
$env:JAVA_HOME = 'C:\Users\amadeus\AppData\Roaming\PrismLauncher\java\java-runtime-delta'
.\gradlew.bat runGameTestServer --no-daemon
```

- **Artefato gerado**: `build/libs/mekanism_biosynthesis-1.21.1-1.1.1.jar`
- **Pasta de instalação no Prism Launcher**: `C:\Users\amadeus\AppData\Roaming\PrismLauncher\instances\1.21.1(2)\minecraft\mods\`
