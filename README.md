# Uzaygezen

Uzaygezen ("space wanderer" in Turkish) is a Java library for multidimensional
indexing based on space-filling curves. It implements the **compact Hilbert
index** — a Hilbert curve whose dimensions may have different bit precisions —
and uses it to turn multidimensional range queries into a small set of 1-D
index ranges that can be scanned in any sorted key–value store.

Originally written by Daniel Aioanei and hosted on Google Code; this fork is
maintained by the [GrammarViz2](https://github.com/GrammarViz2) organisation,
where it backs the [hilbert](https://github.com/GrammarViz2/hilbert) project.

## What's inside (`uzaygezen-core`)

- `CompactHilbertCurve` — maps points to compact Hilbert indexes and back.
- `BitVector` and its implementations (`LongBitVector`, `LongArrayBitVector`,
  `BitSetBackedBitVector`) for arbitrary-precision coordinates.
- `BacktrackingQueryBuilder`, `RegionInspector` and friends — decompose a
  query region into Hilbert index ranges, with rollups over the index tree.
- `hbase` test example — range queries against an in-memory HBase `Table`.

## Build

Requires JDK 8 or newer (CI runs on JDK 21 and 25) and Maven 3.9+:

```sh
mvn -B verify
```

## Maven

Released artifacts (`0.2`) are on Maven Central:

```xml
<dependency>
  <groupId>com.google.uzaygezen</groupId>
  <artifactId>uzaygezen-core</artifactId>
  <version>0.2</version>
</dependency>
```

`master` is `0.3-SNAPSHOT`: Guava 33, no log4j, HBase 2.x for tests.

## License

Apache License 2.0 — see [COPYING](COPYING).
