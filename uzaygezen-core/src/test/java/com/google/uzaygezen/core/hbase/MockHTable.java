/*
 * Copyright (C) 2012 Daniel Aioanei.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.uzaygezen.core.hbase;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.hbase.Cell;
import org.apache.hadoop.hbase.CellComparator;
import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.Put;
import org.apache.hadoop.hbase.client.RegionLocator;
import org.apache.hadoop.hbase.client.Result;
import org.apache.hadoop.hbase.client.ResultScanner;
import org.apache.hadoop.hbase.client.Scan;
import org.apache.hadoop.hbase.client.Table;
import org.apache.hadoop.hbase.client.TableDescriptor;
import org.apache.hadoop.hbase.client.metrics.ScanMetrics;
import org.apache.hadoop.hbase.util.Bytes;

/**
 * Minimal in-memory HBase {@link Table} for tests: rows are kept sorted by key
 * in a {@link TreeMap}, {@link #put} stores the latest cell per column, and
 * {@link #getScanner(Scan)} returns the rows in the scan's start/stop range.
 * Every other {@code Table} method keeps HBase's default implementation, which
 * throws.
 *
 * <p>
 * Replaces the HBase 0.94 {@code HTableInterface} mock (after
 * http://blog.erdemagaoglu.com/post/1254694314/unit-testing-hbase-applications);
 * HBaseQueryTest only needs put and range scans.
 */
public final class MockHTable implements Table {

  /** row -> cells of that row, sorted by HBase's cell order. */
  private final NavigableMap<byte[], NavigableMap<Cell, Cell>> rows = new TreeMap<>(
    Bytes.BYTES_COMPARATOR);

  private MockHTable() {}

  public static MockHTable create() {
    return new MockHTable();
  }

  @Override
  public TableName getName() {
    return TableName.valueOf("mock");
  }

  @Override
  public Configuration getConfiguration() {
    return null;
  }

  @Override
  public TableDescriptor getDescriptor() {
    throw new UnsupportedOperationException("MockHTable has no descriptor");
  }

  @Override
  public RegionLocator getRegionLocator() {
    throw new UnsupportedOperationException("MockHTable has no regions");
  }

  @Override
  public void put(Put put) throws IOException {
    NavigableMap<Cell, Cell> cells = rows.computeIfAbsent(
      put.getRow(), r -> new TreeMap<>(CellComparator.getInstance()));
    for (List<Cell> familyCells : put.getFamilyCellMap().values()) {
      for (Cell cell : familyCells) {
        // Same row/family/qualifier compares equal regardless of value; keep the latest.
        cells.put(cell, cell);
      }
    }
  }

  @Override
  public void put(List<Put> puts) throws IOException {
    for (Put put : puts) {
      put(put);
    }
  }

  @Override
  public ResultScanner getScanner(Scan scan) throws IOException {
    if (scan.getFilter() != null || scan.hasFamilies()) {
      throw new UnsupportedOperationException("MockHTable supports plain row-range scans only");
    }
    byte[] start = scan.getStartRow();
    byte[] stop = scan.getStopRow();
    NavigableMap<byte[], NavigableMap<Cell, Cell>> range = rows;
    if (start.length > 0 && Bytes.equals(start, stop)) {
      // As in HBase, a scan with startRow == stopRow is a single-row get.
      range = range.subMap(start, true, start, true);
    } else {
      if (start.length > 0) {
        range = range.tailMap(start, scan.includeStartRow());
      }
      if (stop.length > 0) {
        range = range.headMap(stop, scan.includeStopRow());
      }
    }
    final List<Result> results = new ArrayList<>(range.size());
    for (NavigableMap<Cell, Cell> cells : range.values()) {
      results.add(Result.create(new ArrayList<>(cells.keySet())));
    }
    return new ResultScanner() {
      private final Iterator<Result> it = results.iterator();

      @Override
      public Result next() {
        return it.hasNext() ? it.next() : null;
      }

      @Override
      public void close() {}

      @Override
      public boolean renewLease() {
        return true;
      }

      @Override
      public ScanMetrics getScanMetrics() {
        return null;
      }
    };
  }

  @Override
  public void close() {}
}
