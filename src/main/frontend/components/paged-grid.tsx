import { useEffect, useMemo, useRef, useState } from "react";

import { Job } from "../models/job.ts";
import {
  getColumnCount,
  getEffectiveTextSize,
  getMinimumCellHeight,
  getRowCount,
  getRowsPerPage,
  paginateItems,
} from "../utils/grid-pagination.ts";
import Cell from "./cell.tsx";

const getInitialViewportHeight = () =>
  typeof window === "undefined" ? 0 : window.innerHeight;
const getInitialViewportWidth = () =>
  typeof window === "undefined" ? 0 : window.innerWidth;

interface PagedGridProps {
  jobs: Job[];
  textSize: number;
  maximumNumberOfColumns: number;
  paginated: boolean;
}

function PagedGrid({
  jobs,
  textSize,
  maximumNumberOfColumns,
  paginated,
}: PagedGridProps) {
  const viewportRef = useRef<HTMLDivElement>(null);
  const [viewportHeight, setViewportHeight] = useState(
    getInitialViewportHeight,
  );
  const [viewportWidth, setViewportWidth] = useState(getInitialViewportWidth);
  const [currentPage, setCurrentPage] = useState(0);

  const columnCount = getColumnCount(jobs.length, maximumNumberOfColumns);
  const effectiveTextSize = getEffectiveTextSize({
    textSize,
    columns: columnCount,
    gridWidth: viewportWidth,
  });
  const rowsPerPage = getRowsPerPage({
    viewportHeight,
    textSize: effectiveTextSize,
  });
  const rowCount = getRowCount({
    jobCount: jobs.length,
    columns: columnCount,
    rowsPerPage,
  });

  // Without pagination every job goes on a single, vertically scrolled page
  const pages = useMemo(
    () => (paginated ? paginateItems(jobs, columnCount, rowsPerPage) : [jobs]),
    [paginated, jobs, columnCount, rowsPerPage],
  );

  const scrollToPage = (pageIndex: number, behavior: ScrollBehavior = "smooth") => {
    const viewport = viewportRef.current;
    if (!viewport) {
      return;
    }

    viewport.scrollTo({
      left: pageIndex * viewport.clientWidth,
      behavior,
    });
  };

  useEffect(() => {
    const viewport = viewportRef.current;
    if (!viewport) {
      return;
    }

    const updateViewportSize = () => {
      setViewportHeight(viewport.clientHeight);
      setViewportWidth(viewport.clientWidth);
    };

    updateViewportSize();

    if (typeof ResizeObserver === "undefined") {
      window.addEventListener("resize", updateViewportSize);
      return () => window.removeEventListener("resize", updateViewportSize);
    }

    const observer = new ResizeObserver(updateViewportSize);
    observer.observe(viewport);

    return () => observer.disconnect();
  }, []);

  useEffect(() => {
    setCurrentPage((page) => Math.min(page, Math.max(pages.length - 1, 0)));
  }, [pages.length]);

  useEffect(() => {
    if (!paginated || viewportWidth <= 0) {
      return;
    }

    scrollToPage(currentPage, "auto");
  }, [paginated, viewportWidth]);

  useEffect(() => {
    const lastPageIndex = Math.max(pages.length - 1, 0);
    if (currentPage <= lastPageIndex) {
      return;
    }

    setCurrentPage(lastPageIndex);
    scrollToPage(lastPageIndex, "auto");
  }, [currentPage, pages.length]);

  const handleScroll = () => {
    const viewport = viewportRef.current;
    if (!viewport) {
      return;
    }

    const nextPage = Math.max(
      0,
      Math.min(
        pages.length - 1,
        Math.round(viewport.scrollLeft / Math.max(viewport.clientWidth, 1)),
      ),
    );

    if (nextPage !== currentPage) {
      setCurrentPage(nextPage);
    }
  };

  return (
    <div className="bm-grid-shell">
      <div
        ref={viewportRef}
        className={
          "bm-grid-viewport" + (paginated ? "" : " bm-grid-viewport--scrolling")
        }
        onScroll={paginated ? handleScroll : undefined}
      >
        <div className="bm-grid-track">
          {pages.map((pageJobs, pageIndex) => (
            <section
              key={`page-${pageIndex}`}
              className="bm-grid-page"
              aria-label={
                paginated
                  ? `Page ${pageIndex + 1} of ${pages.length}`
                  : undefined
              }
            >
              <div
                className="bm-grid"
                style={{
                  fontSize: effectiveTextSize + "rem",
                  gridTemplateColumns: "minmax(0, 1fr) ".repeat(columnCount),
                  ...(paginated
                    ? {
                        gridTemplateRows: "minmax(0, 1fr) ".repeat(rowCount),
                      }
                    : {
                        gridAutoRows: `minmax(${getMinimumCellHeight(effectiveTextSize)}px, auto)`,
                      }),
                }}
              >
                {pageJobs.map((job) => (
                  <Cell key={job.url} job={job} />
                ))}
              </div>
            </section>
          ))}
        </div>
      </div>

      {pages.length > 1 && (
        <div className="bm-grid-pagination" aria-label="Build monitor pages">
          {pages.map((_, pageIndex) => (
            <button
              key={`page-dot-${pageIndex}`}
              type="button"
              className={
                "bm-grid-pagination__dot" +
                (currentPage === pageIndex ? " bm-grid-pagination__dot--active" : "")
              }
              aria-label={`Go to page ${pageIndex + 1}`}
              aria-current={
                currentPage === pageIndex ? ("page" as const) : undefined
              }
              onClick={() => {
                setCurrentPage(pageIndex);
                scrollToPage(pageIndex);
              }}
            />
          ))}
        </div>
      )}
    </div>
  );
}

export default PagedGrid;
