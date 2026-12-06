# PeakLog - Próximos Passos Técnicos

## 📋 Checklist Técnico para Compilar e Testar

### 1. **Adicionar Arquivos de Som** ⚠️ OBRIGATÓRIO

Crie a pasta:
```
app/src/main/res/raw/
```

Adicione 2 arquivos de som:
- `progress_sound.ogg` ou `.mp3` (~0.5s, som suave de progresso)
- `pr_sound.ogg` ou `.mp3` (~1s, som de conquista mais enfático)

**Fontes recomendadas:**
- [freesound.org](https://freesound.org) - busque por "achievement", "success", "notification"
- [zapsplat.com](https://zapsplat.com) - seção UI/Game Sounds
- [mixkit.co](https://mixkit.co/free-sound-effects/) - sons gratuitos

**Alternativa temporária (sem som):**
Comente as linhas 29-30 em `RewardSoundPlayer.kt`:
```kotlin
// progressSoundId = soundPool?.load(context, R.raw.progress_sound, 1) ?: 0
// prSoundId = soundPool?.load(context, R.raw.pr_sound, 1) ?: 0
```

---

### 2. **Criar Arquivos XML de Backup (Android 12+)**

Crie `app/src/main/res/xml/backup_rules.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<full-backup-content>
    <include domain="database" path="peaklog_database"/>
</full-backup-content>
```

Crie `app/src/main/res/xml/data_extraction_rules.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<data-extraction-rules>
    <cloud-backup>
        <include domain="database" path="peaklog_database"/>
    </cloud-backup>
</data-extraction-rules>
```

---

### 3. **Configurar `gradle.properties`**

Adicione no arquivo `gradle.properties` (raiz do projeto):
```properties
android.useAndroidX=true
android.enableJetifier=true
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
org.gradle.parallel=true
org.gradle.caching=true
kotlin.code.style=official
```

---

### 4. **Sincronizar e Compilar**

No Android Studio:
```bash
# 1. Sincronizar Gradle
File > Sync Project with Gradle Files

# 2. Limpar e compilar
./gradlew clean assembleDebug

# 3. Rodar em emulador/dispositivo
Run > Run 'app'
```

---

### 5. **Criar Ícone do App**

Android Studio > `Right-click na pasta res` > `New > Image Asset`:
- **Asset Type:** Image
- **Path:** Escolha uma imagem de haltere/montanha (512x512px mínimo)
- **Name:** ic_launcher
- **Shape:** Circle ou Rounded
- **Background Color:** #1976D2 (azul do tema)

Ou use o [Android Asset Studio](https://romannurik.github.io/AndroidAssetStudio/icons-launcher.html).

---

## 🚀 Preparação para Publicação (Play Store)

### A. **Gerar Keystore de Release**

```bash
keytool -genkey -v -keystore ~/peaklog-release.jks \
  -alias peaklog -keyalg RSA -keysize 2048 -validity 10000
```

**Guarde com segurança:**
- O arquivo `.jks`
- A senha do keystore
- A senha da chave (alias)

---

### B. **Configurar Assinatura no `app/build.gradle.kts`**

```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file("caminho/para/peaklog-release.jks")
            storePassword = "SUA_SENHA_KEYSTORE"
            keyAlias = "peaklog"
            keyPassword = "SUA_SENHA_ALIAS"
        }
    }
    
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
```

**⚠️ NUNCA commite o keystore no Git!** Adicione ao `.gitignore`:
```
*.jks
*.keystore
```

---

### C. **Gerar AAB para Play Store**

```bash
./gradlew bundleRelease
```

Arquivo gerado em:
```
app/build/outputs/bundle/release/app-release.aab
```

---

### D. **Configurar ProGuard (Opcional)**

Edite `app/proguard-rules.pro`:
```proguard
# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Compose
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }
```

---

## 🧪 Testes Essenciais Antes de Publicar

### 1. **Teste Manual**
- [ ] Registrar 5+ séries de um exercício
- [ ] Verificar se o último registro aparece corretamente
- [ ] Incrementar peso e confirmar que o PR é detectado
- [ ] Verificar animação e som de feedback
- [ ] Testar com som do dispositivo ativado/desativado
- [ ] Rotacionar tela (verificar se mantém estado)

### 2. **Teste em Diferentes Dispositivos**
- [ ] Android 8 (API 26) - versão mínima
- [ ] Android 14/15 (API 34/35) - versão mais recente
- [ ] Telas pequenas (5") e grandes (6.5"+)
- [ ] Modo claro e escuro

### 3. **Performance**
```bash
# Verificar tempo de inicialização
adb shell am start -W com.peaklog.app/.MainActivity

# Monitorar uso de memória
adb shell dumpsys meminfo com.peaklog.app
```

---

## 📦 Google Play Console - Passo a Passo

### 1. **Criar Conta de Desenvolvedor**
- Acesse: [play.google.com/console](https://play.google.com/console)
- Taxa única: $25
- Preencha dados pessoais/empresa

### 2. **Criar Novo App**
- Nome: **PeakLog**
- Idioma padrão: Português (Brasil)
- App ou Jogo: **App**
- Gratuito ou Pago: **Gratuito**

### 3. **Preencher Informações Obrigatórias**

#### **Privacidade**
- Política de privacidade: URL obrigatória (veja template no README.md)
- Dados de segurança: "O app não coleta dados"
- Declaração de anúncios: "Não contém anúncios"

#### **Store Listing**
- **Descrição curta:** (80 chars)
  > Diário de treino com feedback imediato ao quebrar recordes

- **Descrição completa:** (veja README.md para texto completo)

- **Screenshots:** Mínimo 2 (recomendado 4-8)
  - 1920x1080 ou 1080x1920
  - Tire prints das telas principais

- **Feature Graphic:** 1024x500px
  - Banner promocional (use Canva ou Figma)

- **Ícone:** 512x512px (já criado no passo 5 acima)

#### **Classificação de Conteúdo**
- Responda o questionário
- App de fitness → PEGI 3 / Everyone

#### **Público-Alvo**
- Faixa etária: 13+
- Não direcionado a crianças

### 4. **Enviar para Revisão**
- **Teste Interno:** 5-10 testadores, sem revisão do Google
- **Teste Fechado:** Até 100 testadores, sem revisão
- **Produção:** Revisão completa (1-7 dias)

---

## 🎯 Features para Versão 1.1 (Pós-MVP)

1. **Navegação completa:**
   - Tela Home (escolher entre Musculação/Corrida)
   - Lista de exercícios customizável
   - Histórico com filtros

2. **Gráficos de evolução:**
   - LineChart para peso ao longo do tempo
   - BarChart para volume mensal

3. **Configurações:**
   - Toggle de som
   - Tema claro/escuro manual
   - Unidades (kg/lb, km/mi)

4. **Backup local:**
   - Exportar para CSV
   - Importar dados

5. **Widgets:**
   - Widget de registro rápido na home screen

---

## 🐛 Troubleshooting Comum

### Erro: "Unresolved reference: R"
```bash
./gradlew clean
Build > Clean Project
Build > Rebuild Project
```

### Erro: "Room schema export"
Adicione no `app/build.gradle.kts`:
```kotlin
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}
```

### Erro: "Duplicate class kotlin..."
Verifique versões do Kotlin no `build.gradle.kts` (projeto raiz e módulo app).

### App crasha ao salvar
- Verifique logs: `adb logcat | grep PeakLog`
- Certifique-se que o Room está inicializado corretamente

---

## 📧 Suporte e Contato

Para dúvidas:
- **Email:** [SEU_EMAIL]
- **GitHub:** [SEU_GITHUB]

---

**Última atualização:** 2026-12-06
