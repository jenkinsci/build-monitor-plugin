import { describe, expect, it } from "vitest";

import {
  getMinimumCellHeight,
  getRowCount,
  getRowsPerPage,
} from "./grid-pagination.ts";

describe("getMinimumCellHeight", () => {
  it("keeps the height at the default text size", () => {
    expect(getMinimumCellHeight(1)).toBe(208);
  });

  it("shrinks cells in proportion to smaller text", () => {
    expect(getMinimumCellHeight(0.4)).toBe(83);
    expect(getMinimumCellHeight(0.5)).toBe(getMinimumCellHeight(1) / 2);
  });

  it("does not let cells collapse at the smallest text size", () => {
    expect(getMinimumCellHeight(0.1)).toBe(32);
  });
});

describe("getRowsPerPage", () => {
  it("fits rows of the default size to the viewport", () => {
    expect(getRowsPerPage({ viewportHeight: 680, textSize: 1 })).toBe(3);
  });

  it("fits more rows on a page when the text is smaller", () => {
    expect(getRowsPerPage({ viewportHeight: 1000, textSize: 0.4 })).toBe(10);
  });

  it("always has at least one row", () => {
    expect(getRowsPerPage({ viewportHeight: 100, textSize: 5 })).toBe(1);
    expect(getRowsPerPage({ viewportHeight: 0, textSize: 1 })).toBe(1);
  });
});

describe("getRowCount", () => {
  it("lays out only the rows needed when every job fits on one page", () => {
    expect(getRowCount({ jobCount: 6, columns: 3, rowsPerPage: 4 })).toBe(2);
  });

  it("lays out the same rows on every page when there are several", () => {
    expect(getRowCount({ jobCount: 30, columns: 3, rowsPerPage: 4 })).toBe(4);
  });
});
