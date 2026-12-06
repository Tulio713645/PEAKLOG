# PeakLog 🏋️🏃

<div align="center">
  <h3>Diário de Treino Híbrido com Sistema de Recompensa Instantânea</h3>
  <p>Musculação + Corrida | Feedback Visual e Sonoro ao Quebrar Recordes</p>
</div>

---

## 🎯 Sobre o Projeto

**PeakLog** é um aplicativo Android desenvolvido em **Kotlin + Jetpack Compose** que transforma o registro de treinos em uma experiência motivadora através de **feedback imediato** quando você evolui ou quebra recordes pessoais (PRs).

### ✨ Destaques

- 🚀 **Registro ultra-rápido** de séries e corridas
- 🔔 **Detecção automática** de evolução e PRs
- 🎵 **Feedback sonoro** motivacional (via SoundPool)
- ✨ **Animações fluidas** em Material 3
- 💾 **100% offline** - dados no dispositivo (Room Database)
- 🎨 **Interface limpa** e focada em velocidade

---

## 📱 Funcionalidades (MVP v1.0)

### Musculação
- ✅ Registro de séries (exercício + carga + reps)
- ✅ Exibição do último registro para facilitar progressão
- ✅ Incrementos rápidos (+2.5kg, +1 rep)
- ✅ Detecção de PR de carga e volume

### Corrida
- ✅ Registro de distância e tempo
- ✅ Cálculo automático de pace (min/km)
- ✅ Detecção de maior distância e melhor pace

### Sistema de Recompensa
- ✅ Motor de detecção (`ProgressDetector`)
- ✅ Sons de conquista (ativável/desativável)
- ✅ Animações em Compose

---

## 🛠️ Stack Técnica

| Tecnologia | Uso |
|------------|-----|
| **Kotlin** | Linguagem principal |
| **Jetpack Compose** | UI declarativa (Material 3) |
| **Room Database** | Persistência local |
| **MVVM + StateFlow** | Arquitetura e gerenciamento de estado |
| **Coroutines** | Programação assíncrona |
| **SoundPool** | Efeitos sonoros de baixa latência |

---

## 📂 Estrutura do Projeto

```
com.peaklog.app/
├── data/
│   ├── local/entity/     # ExerciseLog, RunLog
│   ├── local/dao/        # DAOs Room
│   ├── local/database/   # AppDatabase
│   └── repository/       # WorkoutRepository
├── domain/
│   ├── model/            # ProgressResult, PRType
│   └── detector/         # ProgressDetector (motor de PR)
├── ui/
│   ├── theme/            # Material 3 Theme
│   └── screens/          # Telas Compose
└── util/                 # RewardSoundPlayer
```

---

## 🚀 Como Compilar

### Requisitos
- **Android Studio** Hedgehog (2023.1.1) ou superior
- **JDK 17**
- **Android SDK 26+** (target: 35)

### Passos

1. **Clone o repositório:**
```bash
git clone https://github.com/Tulio713645/PEAKLOG.git
cd PEAKLOG
```

2. **Adicione os arquivos de som** (obrigatório):
   - Crie a pasta: `app/src/main/res/raw/`
   - Adicione `progress_sound.ogg` e `pr_sound.ogg`
   - Fontes: [freesound.org](https://freesound.org), [zapsplat.com](https://zapsplat.com)

3. **Sincronize e compile:**
```bash
./gradlew clean assembleDebug
```

4. **Rode no emulador/dispositivo:**
```bash
./gradlew installDebug
```

---

## 📦 Publicação na Play Store

Veja o guia completo em **[NEXT_STEPS.md](NEXT_STEPS.md)**:
- ✅ Gerar keystore de release
- ✅ Configurar assinatura
- ✅ Criar AAB (`./gradlew bundleRelease`)
- ✅ Preencher Store Listing
- ✅ Configurar política de privacidade

---

## 🎨 Screenshots

> 📸 _Screenshots serão adicionados em breve_

---

## 🗺️ Roadmap

### v1.1 (Próxima versão)
- [ ] Navegação completa (Home → Exercícios → Histórico)
- [ ] Gráficos de evolução (LineChart, BarChart)
- [ ] Tela de configurações (toggle de som, tema)
- [ ] Lista customizável de exercícios
- [ ] Exportação de dados (CSV)

### v2.0 (Futuro)
- [ ] Widgets para home screen
- [ ] Templates de treino (Push-Pull-Legs, etc)
- [ ] Integração com Google Fit / Health Connect
- [ ] Backup na nuvem (opcional)
- [ ] Modo social (compartilhar PRs)

---

## 🤝 Contribuindo

Contribuições são bem-vindas! Para mudanças grandes, abra uma issue primeiro para discutir o que você gostaria de mudar.

1. Fork o projeto
2. Crie sua branch (`git checkout -b feature/NovaFuncionalidade`)
3. Commit suas mudanças (`git commit -m 'Adiciona nova funcionalidade'`)
4. Push para a branch (`git push origin feature/NovaFuncionalidade`)
5. Abra um Pull Request

---

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.

---

## 📧 Contato

**Desenvolvedor:** Tulio  
**GitHub:** [@Tulio713645](https://github.com/Tulio713645)  
**Repositório:** [github.com/Tulio713645/PEAKLOG](https://github.com/Tulio713645/PEAKLOG)

---

## 🙏 Agradecimentos

- **Jetpack Compose** pela UI declarativa incrível
- **Room Database** pela persistência confiável
- **Material Design 3** pelas guidelines de UI/UX

---

<div align="center">
  <strong>Feito com 💪 e ☕ por Tulio</strong>
  <br><br>
  ⭐ Dê uma estrela se este projeto te ajudou!
</div>
