# Nexus

App Android de conocimiento personal: notas enlazadas entre sí y modo de repaso, con un paquete
inicial de logística, almacén y transporte (España / UE).

## Funciones

- **Notas** con categoría, etiquetas, favoritas y búsqueda en título, contenido y etiquetas.
- **Enlaces entre notas** con `[[Título]]` (o `[[Título|texto]]`). Un enlace a una nota inexistente
  permite crearla al pulsarlo. Cada nota muestra en «Mencionada en» las notas que la enlazan.
- **Repaso** tipo fichas: el título es la pregunta y el contenido la respuesta. Nivel de dominio 0–3;
  siempre aparece primero lo menos dominado.
- **Contenido inicial**: 23 conceptos (SGA, picking, FIFO/FEFO/LIFO, ABC, EOQ, OTIF, rotación,
  tiempos de conducción, tacógrafo, LOTT/ROTT, CMR, ADR, cabotaje, Incoterms 2020, DUA…). Es
  editable. La normativa cambia: contrastar con BOE y EUR-Lex antes de citarla.
- Todo se guarda en el dispositivo (Room / SQLite), sin conexión ni cuentas.

## Tecnología

Kotlin · Jetpack Compose (Material 3) · Room · Navigation Compose · ViewModel + Flow.

```
app/src/main/java/com/nexus/knowledge/
├── data/     Note, NoteDao, NexusDatabase, NoteRepository, SeedData
├── ui/       NexusApp (navegación), NexusViewModel, notes/, detail/, edit/, review/, theme/
└── util/     LinkParser (sintaxis [[enlace]])
```

## Compilar

Requiere JDK 17 y Android SDK 35 (Android Studio lo instala).

```
./gradlew testDebugUnitTest   # tests
./gradlew assembleDebug       # APK en app/build/outputs/apk/debug/
```

Cada push ejecuta el workflow **Android CI** de GitHub Actions, que publica el APK como artefacto
`nexus-debug-apk`.
