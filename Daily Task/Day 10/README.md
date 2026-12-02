# Day 10: JVM Memory Lab

A Core Java laboratory exploring **JVM stack sizing (`-Xss`)**, **heap exhaustion (`-Xmx64m`)**, **`String +=` vs `StringBuilder` allocation & timing**, **unified GC logging (`-Xlog:gc`)**, and the **`Integer` cache `==` identity pitfall**, verified on **Java 27 (G1GC)**.

---

## 1. Recorded Results Tables (Observed on Java 27)

### Experiment 1: `StackOverflowError` Depth Across `-Xss` Values
Each `-Xss` value was executed in an isolated child JVM running `StackDepthExperiment`:

| `-Xss` Flag | Max Recursion Depth | Error Caught | Observation |
|---|---:|---|---|
| `-Xss256k` | 1,850 | `StackOverflowError` | Smallest stack budget; overflows quickly after thread/JVM baseline frames. |
| `-Xss512k` | 5,708 | `StackOverflowError` | ~3.1x deeper than 256k once fixed JVM startup frame overhead is amortized. |
| `-Xss1m` | 14,071 | `StackOverflowError` | ~2.5x deeper than 512k. |
| `-Xss2m` | 34,912 | `StackOverflowError` | ~2.5x deeper than 1m. |

### Experiment 2: `OutOfMemoryError` Under `-Xmx64m`
`HeapOomExperiment` retains `1 MiB` (`1,048,576` byte) arrays in an `ArrayList<byte[]>` until heap exhaustion:

| JVM Flag | Max Heap | Retained Chunks | Allocated Payload | Error Caught |
|---|---:|---:|---:|---|
| `-Xmx64m` | 64 MB | 31 | 31 MB | `OutOfMemoryError: Java heap space` |

> **Why ~31 MiB inside a 64 MiB G1GC heap?** With `-Xmx64m`, G1GC uses small heap regions (1 MiB/2 MiB). Each 1 MiB `byte[]` (plus array header) exceeds 50% of a G1 region and is treated as a **G1 Humongous Allocation**, consuming whole regions alongside live survivor/Eden space and JVM metadata buffers.

### Experiment 3: `String +=` vs `StringBuilder` Timing

| Iterations | `String +=` (ms) | `StringBuilder` (ms) | Speedup | Output Length |
|---:|---:|---:|---:|---:|
| 10,000 | 75.502 | 1.303 | 57.9x | 10,000 |
| 25,000 | 162.151 | 1.937 | 83.7x | 25,000 |
| 50,000 | 720.442 | 3.104 | 232.1x | 50,000 |

- **`String +=` ($O(N^2)$)**: Strings are immutable; every loop iteration allocates a new backing array and copies all prior characters.
- **`StringBuilder` ($O(N)$)**: Mutates an internal resizable `byte[]` buffer in place and performs a single final `toString()` copy.

### Experiment 4: `-Xlog:gc` Output (`-Xmx64m -Xlog:gc`)
Captured live GC events during `GcWorkloadExperiment` (90 × 512 KiB allocations with sliding-window eviction + `System.gc()`):

```text
[0.041s][info][gc] Using G1
[0.130s][info][gc] GC(0) Pause Young (Concurrent Start) (G1 Humongous Allocation) 2M->2M(10M) 2.294ms
[0.130s][info][gc] GC(1) Concurrent Mark Cycle
[0.135s][info][gc] GC(1) Pause Remark 11M->11M(13M) 0.732ms
[0.138s][info][gc] GC(2) Pause Young (Normal) (G1 Evacuation Pause) 12M->12M(15M) 1.600ms
[0.140s][info][gc] GC(1) Pause Cleanup 15M->15M(18M) 0.081ms
[0.140s][info][gc] GC(1) Concurrent Mark Cycle 9.723ms
[0.165s][info][gc] GC(3) Pause Young (Prepare Mixed) (G1 Humongous Allocation) (Evacuation Failure: Allocation) 61M->37M(64M) 1.280ms
[0.168s][info][gc] GC(4) Pause Young (Mixed) (G1 Humongous Allocation) (Evacuation Failure: Allocation) 60M->36M(64M) 1.730ms
[0.170s][info][gc] GC(5) Pause Young (Concurrent Start) (G1 Humongous Allocation) 37M->37M(64M) 1.359ms
[0.170s][info][gc] GC(6) Concurrent Mark Cycle
[0.178s][info][gc] GC(7) Pause Full (System.gc()) 43M->31M(64M) 6.535ms
[0.178s][info][gc] GC(6) Concurrent Mark Cycle 8.291ms
```

| Metric | Observed Value |
|---|---|
| Active Collector | G1 (`Using G1`) |
| Total GC Log Lines | 13 |
| Heap Expansion | `10M` → `13M` → `15M` → `18M` → `64M` |
| Young Mixed Reclamation | `61M -> 37M (64M)` in `1.280ms` |
| Full GC (`System.gc()`) | `43M -> 31M (64M)` in `6.535ms` |

### Experiment 5: `Integer` Cache `==` Pitfall (`-128` to `127`)

| Value | In Cache (`[-128..127]`)? | `a == b` | `a.equals(b)` | Explanation |
|---:|:---:|:---:|:---:|---|
| -129 | `false` | `false` | `true` | Outside cache: distinct heap objects allocated |
| -128 | `true` | `true` | `true` | Cached singleton in `IntegerCache` `[-128..127]` |
| 0 | `true` | `true` | `true` | Cached singleton in `IntegerCache` `[-128..127]` |
| 127 | `true` | `true` | `true` | Cached singleton in `IntegerCache` `[-128..127]` |
| 128 | `false` | `false` | `true` | Outside cache: distinct heap objects allocated |
| 1000 | `false` | `false` | `true` | Outside cache: distinct heap objects allocated |

> **Rule of Thumb**: Always compare boxed primitives (`Integer`, `Long`, etc.) using `.equals()` or `Objects.equals()`, never `==`.

---

## 2. How to Build, Run & Test

From `Daily Task/Day 10`:

```powershell
# 1. Compile main sources
javac -d bin (Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)

# 2. Run the full Memory Lab suite (spawns child JVMs for -Xss, -Xmx64m, -Xlog:gc)
java -cp bin com.memorylab.app.MemoryLabApp

# 3. Compile & run unit tests (6 tests)
$cp = "bin;C:\Users\bhara\.m2\repository\org\junit\jupiter\junit-jupiter-api\5.10.1\junit-jupiter-api-5.10.1.jar;C:\Users\bhara\.m2\repository\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar"
javac -cp $cp -d bin (Get-ChildItem -Path "src\test\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)
java -cp $cp com.memorylab.TestRunner
```
