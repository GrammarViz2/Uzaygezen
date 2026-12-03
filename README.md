# Uzaygezen — multidimensional indexing with compact Hilbert curves

[![Java CI with Maven](https://github.com/GrammarViz2/Uzaygezen/actions/workflows/maven.yml/badge.svg)](https://github.com/GrammarViz2/Uzaygezen/actions/workflows/maven.yml)
[![License](https://img.shields.io/github/license/GrammarViz2/Uzaygezen)](COPYING)

Uzaygezen ("space wanderer" in Turkish) is a Java library for multidimensional indexing
based on space-filling curves. It implements the **compact Hilbert index**, a Hilbert curve
whose dimensions may have different bit precisions, and uses it to turn a multidimensional
range query into a small set of 1-D index ranges that any sorted key–value store can scan.
Daniel Aioanei wrote it and published it on
[Google Code](https://code.google.com/archive/p/uzaygezen/); this repository is the
maintained copy. Released under the Apache License 2.0.

**Used by:** [hilbert](https://github.com/GrammarViz2/hilbert)

## What's inside (`uzaygezen-core`)

- `CompactHilbertCurve` maps points to compact Hilbert indexes and back.
- `BitVector` and its implementations (`LongBitVector`, `LongArrayBitVector`,
  `BitSetBackedBitVector`) hold coordinates and indexes of any precision.
- `BacktrackingQueryBuilder`, `RegionInspector` and related classes decompose a query
  region into Hilbert index ranges, with rollups over the index tree.
- The `hbase` test package runs range queries as HBase scans against an in-memory mock
  `Table`.

## Install

The only release on Maven Central is the original Google release **0.2** (2014), under
`com.google.uzaygezen`:

```xml
<dependency>
  <groupId>com.google.uzaygezen</groupId>
  <artifactId>uzaygezen-core</artifactId>
  <version>0.2</version>
</dependency>
```

Gradle: `implementation("com.google.uzaygezen:uzaygezen-core:0.2")`

0.2 depends on Guava 14.0-rc1, commons-lang3 3.1 and log4j 1.2.17. `master`
(`0.3-SNAPSHOT`, not published) moves to Guava 33 and commons-lang3 3.22 and drops log4j.
To use it, build the jar from source (see [Build](#build)).

## Usage

Index a point in a 2-D space with 3 bits for `x` (0–7) and 2 bits for `y` (0–3), then
map the index back:

```java
import com.google.uzaygezen.core.BitVector;
import com.google.uzaygezen.core.BitVectorFactories;
import com.google.uzaygezen.core.CompactHilbertCurve;

CompactHilbertCurve curve = new CompactHilbertCurve(new int[] {3, 2});

BitVector[] point = {
    BitVectorFactories.OPTIMAL.apply(3), BitVectorFactories.OPTIMAL.apply(2)};
point[0].copyFrom(5L);
point[1].copyFrom(2L);

BitVector index = BitVectorFactories.OPTIMAL.apply(5); // 3 + 2 bits
curve.index(point, 0, index);
System.out.println("index of (5, 2): " + index.toExactLong());

curve.indexInverse(index, point);
System.out.println("back: (" + point[0].toExactLong() + ", " + point[1].toExactLong() + ")");
```

```
index of (5, 2): 23
back: (5, 2)
```

## Build

The library compiles to Java 8 bytecode. The tests use the HBase 3 client, which needs
JDK 17 or newer; CI runs on JDK 21 and 25.

```sh
mvn -B verify
```

The jar is `uzaygezen-core/target/uzaygezen-core-0.3-SNAPSHOT.jar`; it needs Guava and
commons-lang3 on the classpath.

## Reference

Hamilton, C. H., Rau-Chaplin, A., *Compact Hilbert Indices for Multi-Dimensional Data*,
First International Conference on Complex, Intelligent and Software Intensive Systems
(CISIS 2007), pp. 139–146. [doi:10.1109/CISIS.2007.16](https://doi.org/10.1109/CISIS.2007.16)

## License

Apache License 2.0 — see [COPYING](COPYING).
