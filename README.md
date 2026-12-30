# Kotlin Utils Toolbox

`toolbox` is a small, dependency-light Kotlin/JVM library of general-purpose utilities. It is the base
module of the `parser` composite build: the SML/XSC parsers and the log-processing modules build on top of it.

It provides:

- history-aware (bidirectional) character readers for hand-written parsers,
- small builders (`ListBuilder`, `MapBuilder`),
- list-to-table / CSV rendering (`listrender`, `table`),
- time measurement helpers (`Stopwatch`, `TimeTool`) and time formats,
- a fixed-capacity ring-like collection (`LinkedArray`),
- property delegates, file/string/collection extension functions, and logger/env/property helpers.

## Coordinates and version

| Item        | Value                                    |
|-------------|------------------------------------------|
| Group       | `org.vib`                                |
| Artifact    | `toolbox`                                |
| Version     | `1.4-SNAPSHOT`                           |
| Root package| `org.vib.toolbox`                        |
| Publication | `maven` (Java component + sources and javadoc jars) |

```kotlin
repositories { mavenLocal(); mavenCentral() }
dependencies { implementation("org.vib:toolbox:1.4-SNAPSHOT") }
```

Runtime dependency: `org.slf4j:slf4j-api:2.0.13` (declared as `implementation`; supply your own SLF4J binding).

## Requirements

- JDK toolchain 11 (`kotlin { jvmToolchain(11) }`); the `foojay-resolver` convention plugin in the composite root can provision it.
- Kotlin Gradle plugin `2.3.20`.
- Gradle 8.14.5 (via the bundled wrapper `gradlew` / `gradlew.bat`).
- Test stack: JUnit 5 (`junit-jupiter` 5.10.1, `junit-jupiter-params`), `kotlin("test")`, Kotest assertions and property testing 5.8.0.

## Place in the composite build

The root `parser/settings.gradle.kts` includes this module via `includeBuild`, so sibling modules that depend on
`org.vib:toolbox` use the local sources instead of a published jar. `toolbox` has no dependencies on other modules.

Direct consumers (per the module table in `parser/AGENTS.md`): `sml`, `logs-processing`, `sml-parser`, `xsc`,
`xsc-parser`, `xml-parser`, `logs-toolbox`.

## Project structure

```
src/main/kotlin/org/vib/toolbox/
  Helpers.kt, PropertyUtils.kt, TSUtil.kt, ...   top-level helpers and extension functions
  IParser, IFilter, ISerializer, Configurable    small shared abstractions
  reader/       HistoryReader, HistoryBufferedReader, IHistoryReader, ReaderWithMemory,
                TextReaderWithMemory, BiDirectionalReader/BiReader (deprecated), HistoryReaderTools, ...
  builders/     Builder, ListBuilder, MapBuilder
  listrender/   AListRender, ListRenderBuilder, CsvListJoiner, ListToTableRender, IListJoiner, ...
  extractor/    IFieldExtractor, GroupFieldExtractor
  table/        TablePrinter, TableReader, TableMarginInfo
  time/         Stopwatch, TimeTool, HasTime, TimeToolMain
  collections/  LinkedArray
  delegates/    DelegateToMap, DelegateConditional
src/test/kotlin/        unit tests (readers, LinkedArray, CharArrayComparator)
src/test/resources/     sample log files used by reader tests/benchmarks
src/benchmark/kotlin/   benchmark source set (reader/collection benchmarks and demos)
```

## Key APIs and examples

### History readers (`org.vib.toolbox.reader`)

`HistoryBufferedReader` is a `java.io.Reader` (via `HistoryReader`) that implements `IHistoryReader`:
you can move forward and back, peek at the current/next/previous char, and read up to delimiters.

```kotlin
val reader = HistoryBufferedReader("first line\nsecond line".reader())
val line = reader.readToLineBreak()      // read up to the line break (extension in HistoryReaderTools.kt)
reader.goBack()                          // step back one char
reader.peekCurrent(); reader.peekNext()  // inspect without consuming
reader.goBackTo("first", matchPosition = MatchPosition.BEFORE, resetOnFail = true)
```

`ReaderWithMemory` / `TextReaderWithMemory` (`@Deprecated`, replaced by `HistoryReader`) and `BiReader` (`@Deprecated`)
are kept for existing consumers. `TextReaderWithMemory(string)` also backs the default `IParser.parse(String)`.

### Builders

```kotlin
val list = listBuilderOf(1, 2).apply(3, 4).applyFromBeginning(0).build()   // [0, 1, 2, 3, 4]
```

### Rendering lists as tables / CSV

`IListJoiner<IN, OUT>.join(entries)` turns a list into a result. `AListRender` extracts columns through
`IFieldExtractor<IN>` (`extract(obj): Map<String, Any?>`); `ListToTableRender` renders a text table via
`TablePrinter`, `CsvListJoiner` renders CSV (`delimiter = ";"` by default). `ListRenderBuilder` configures
columns and extractors fluently (`column(...)`, `columns(...)`, `extractor { ... }`, `numberFormatter(...)`).

`TablePrinter` can also be used directly:

```kotlin
val text = TablePrinter.printTableWithLegend(rows, marginSpaces = 5, printHeader = true) {
    mapOf("name" to it.name, "value" to it.value)
}
```

### Time measurement

```kotlin
val result = Stopwatch.instance.measure("parse") { parse() }
Stopwatch.instance.print()
```

`TimeTool` (object) offers hierarchical measurements (`beginMeasure(context, vararg groups)` /
`endMeasure(...)`, `enableAll()`, `disableAll()`, ...). `TSUtil` defines `DateTimeFormatter`s such as
`TIME_FORMAT_WITH_SPACE` (`dd.MM.yyyy HH:mm:ss`) and `TIME_FORMAT_EQC_EQS_LOG_FILES` (`yyyy/MM/dd HH:mm:ss.SSS`).
`HasTime` + `HasTime.between(from, to)` filter time-stamped objects.

### Helpers

`Helpers.kt` contains, among others: `String.splitAndTrim`, `String.inline`, `Double.round`, `ignoreException { }`,
`waitFor { }` / `waitUntil { }`, `File.child(...)`, `File.createNewFileIfNotExists()`, `File.setExtension(...)`,
`getFiles(path)`, `StringBuilder.newLine/spaces/repeat`, and SLF4J factories `logger(any)`, `logger<T>()`,
`loggerWithId(...)`. `PropertyUtils.kt` provides `env`, `prop`, `envOrProp` (with optional default).
Other types: `MutablePair`, `LinkedArray<E>` (fixed capacity, default 1000), `DelegateToMap`
(`valueToMap`, `notNullValueToMap`), `KeepAliveProcess`.

## Build, test, publish

Run from the repository directory (use `./gradlew` on non-Windows):

```bat
gradlew.bat build                  REM compile + run tests
gradlew.bat test                   REM unit tests only (JUnit Platform)
gradlew.bat benchmark              REM benchmark source set (task group "verification")
gradlew.bat publishToMavenLocal    REM publish org.vib:toolbox:1.4-SNAPSHOT to ~/.m2
```

From the parent `parser` folder, `publishToMavenLocal.bat` and `buildJars.bat` run these steps for all modules.

## Testing notes

- Tests live in `src/test/kotlin` and use JUnit 5 with Kotest matchers (`shouldBe`).
- Reader tests (`BiReaderTest`, `ReaderWithMemoryTest`, `HistoryReaderToolsTest`, `HistoryBufferedReaderRC2Test`, ...)
  exercise buffer boundaries with small buffer sizes; `LinkedArrayTest` and `CharArrayComparatorTest` cover the collections.
- The `benchmark` source set (`src/benchmark/kotlin`, resources in `src/benchmark/resources`) reuses main and test
  output and is run through the dedicated `benchmark` task, not `test`.