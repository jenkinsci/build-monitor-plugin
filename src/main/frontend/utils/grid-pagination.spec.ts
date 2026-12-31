import { describe, expect, it } from "vitest";

import {
  getEffectiveTextSize,
  getMinimumCellHeight,
  getRowCount,
  getRowsPerPage,
} from "./grid-pagination.ts";

describe("getEffectiveTextSize", () => {
  it("keeps the chosen text size when the columns are wide enough", () => {
    expect(
      getEffectiveTextSize({ textSize: 1, columns: 4, gridWidth: 1440 }),
    ).toBe(1);
    expect(
      getEffectiveTextSize({ textSize: 0.4, columns: 8, gridWidth: 1440 }),
    ).toBe(0.4);
  });

  it("shrinks the text to fit narrow columns", () => {
    expect(
      getEffectiveTextSize({ textSize: 1, columns: 12, gridWidth: 1920 }),
    ).toBeCloseTo(0.645, 3);
  });

  it("keeps the chosen text size until the width is known", () => {
    expect(
      getEffectiveTextSize({ textSize: 1, columns: 12, gridWidth: 0 }),
    ).toBe(1);
  });
});

describe("getMinimumCellHeight", () => {
  it("keeps the height at the default text size", () => {
    expect(getMinimumCellHeight(1)).toBe(160);
  });

  it("shrinks cells in proportion to smaller text", () => {
    expect(getMinimumCellHeight(0.4)).toBe(64);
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
    expect(getRowsPerPage({ viewportHeight: 1000, textSize: 0.4 })).toBe(12);
  });

  it("fits five rows of the default size on a 1080p screen", () => {
    expect(getRowsPerPage({ viewportHeight: 900, textSize: 1 })).toBe(5);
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
