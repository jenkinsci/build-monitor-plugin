// Room for a job's name, a headline and the build details at text size 1
const BASE_CELL_HEIGHT_PX = 160;
const ROW_GAP_ALLOWANCE_PX = 16;
// Only stops a cell from collapsing at the very smallest text sizes, the text
// size is what decides how tall a cell is
const MINIMUM_CELL_HEIGHT_PX = 32;
// The widest the text may be for the width of a column: a column this many rem
// wide takes text size 1, so that a long word still fits in a narrow column
const COLUMN_WIDTH_PER_TEXT_SIZE_REM = 15.5;
const REM_PX = 16;

interface RowsPerPageOptions {
  viewportHeight: number;
  textSize: number;
}

export function getColumnCount(
  jobCount: number,
  maximumNumberOfColumns: number,
) {
  if (jobCount <= 0) {
    return 0;
  }

  const safeMaximumColumns = Number.isFinite(maximumNumberOfColumns)
    ? Math.max(1, Math.floor(maximumNumberOfColumns))
    : 1;

  return Math.min(jobCount, safeMaximumColumns);
}

/**
 * The text size the grid is drawn at: the one chosen, unless the columns are too
 * narrow for it, in which case the text, and the cells with it, shrink to fit
 * their width rather than names breaking every few letters.
 */
export function getEffectiveTextSize({
  textSize,
  columns,
  gridWidth,
}: {
  textSize: number;
  columns: number;
  gridWidth: number;
}) {
  if (gridWidth <= 0 || columns <= 0) {
    return textSize;
  }

  const columnWidthRem = gridWidth / columns / REM_PX;

  return Math.min(textSize, columnWidthRem / COLUMN_WIDTH_PER_TEXT_SIZE_REM);
}

/**
 * The shortest a cell may be at the given text size, in proportion to it, so that
 * smaller text gives smaller cells. Pagination uses it to work out how many rows
 * fit on a page; the scrolling layout uses it as the row height.
 */
export function getMinimumCellHeight(textSize: number) {
  const safeTextSize = Number.isFinite(textSize) ? Math.max(0.1, textSize) : 1;

  return Math.max(
    MINIMUM_CELL_HEIGHT_PX,
    Math.round(BASE_CELL_HEIGHT_PX * safeTextSize),
  );
}

export function getRowsPerPage({
  viewportHeight,
  textSize,
}: RowsPerPageOptions) {
  if (viewportHeight <= 0) {
    return 1;
  }

  const minimumCellHeight = getMinimumCellHeight(textSize);

  return Math.max(
    1,
    Math.floor(
      (viewportHeight + ROW_GAP_ALLOWANCE_PX) /
        (minimumCellHeight + ROW_GAP_ALLOWANCE_PX),
    ),
  );
}

/**
 * How many rows a page lays out. When every job fits on one page, only the rows
 * it needs, so that they share the whole screen; otherwise every page has the
 * same rows, so that cells are the same size on each page.
 */
export function getRowCount({
  jobCount,
  columns,
  rowsPerPage,
}: {
  jobCount: number;
  columns: number;
  rowsPerPage: number;
}) {
  const rowsNeeded = Math.ceil(jobCount / Math.max(1, columns));

  return Math.max(1, Math.min(rowsPerPage, rowsNeeded));
}

export function paginateItems<T>(
  items: T[],
  columns: number,
  rowsPerPage: number,
) {
  const pageSize = Math.max(1, columns * rowsPerPage);
  const pages: T[][] = [];

  for (let index = 0; index < items.length; index += pageSize) {
    pages.push(items.slice(index, index + pageSize));
  }

  return pages;
}
