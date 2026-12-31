import {
  CSSProperties,
  RefObject,
  useLayoutEffect,
  useRef,
  useState,
} from "react";
import { useUserPreferences } from "../../context/user-preference-provider.tsx";
import { Job } from "../../models/job";
import "./job-name.scss";

// How Jenkins joins the names of the folders a job is in
const FOLDER_SEPARATOR = " » ";

// Between the folders and the name, as in job-name.scss
const FOLDERS_GAP_EM = 0.2;

/**
 * The job's own name, such as a branch or a pull request, under a smaller line naming the folders it's in, such as an
 * organisation and a repository. The full name is in the title.
 */
function JobName({ job }: { job: Job }) {
  const { paginated } = useUserPreferences();
  const heading = useRef<HTMLHeadingElement>(null);
  const { lines, showFolders } = useRoomForTheName(heading, paginated);

  const folders = job.folderName ? job.folderName.split(FOLDER_SEPARATOR) : [];
  const name =
    folders.length > 0 && job.displayName ? job.displayName : job.name;

  return (
    <h2 className={"bm-job-name"} title={job.name} ref={heading}>
      {folders.length > 0 && (
        <span
          className={
            "bm-job-name__folders" +
            (showFolders ? "" : " bm-job-name__folders--hidden")
          }
        >
          {folders.map((folder, i) => (
            // Each folder wraps onto a line of its own when the line is too narrow for it,
            // and is shortened only when its name alone is longer than a line
            <span key={i} className={"bm-job-name__folder"}>
              <span className={"bm-job-name__folder-name"}>{folder}</span>
              {i < folders.length - 1 && (
                <span className={"bm-job-name__separator"}>»</span>
              )}
            </span>
          ))}
        </span>
      )}
      <span
        className={"bm-job-name__name"}
        style={{ WebkitLineClamp: lines, lineClamp: lines } as CSSProperties}
      >
        {name}
      </span>
    </h2>
  );
}

/**
 * On a page, the cells are as tall as the page allows, so a long name shows as many lines as fit above the rest
 * of the cell and ends in an ellipsis, rather than being cut off partway through a line. When there isn't room for
 * the folders as well as a line of the name, the folders give way. When the grid scrolls, the cells grow to fit.
 */
function useRoomForTheName(
  heading: RefObject<HTMLHeadingElement | null>,
  enabled: boolean,
): { lines?: number; showFolders: boolean } {
  const [lines, setLines] = useState<number>();
  const [showFolders, setShowFolders] = useState(true);

  useLayoutEffect(() => {
    const h2 = heading.current;
    const body = h2?.parentElement;
    const name = h2?.querySelector<HTMLElement>(".bm-job-name__name");

    if (!enabled || !h2 || !body || !name) {
      setLines(undefined);
      setShowFolders(true);
      return;
    }

    // Measures only what doesn't depend on the outcome, so that it can't go back and forth
    const measure = () => {
      const gap = parseFloat(getComputedStyle(body).rowGap) || 0;
      const rest = [...body.children]
        .filter((child) => child !== h2)
        .map((child) => child.getBoundingClientRect().height)
        .filter((height) => height > 0)
        .reduce((sum, height) => sum + height + gap, 0);
      const room = body.getBoundingClientRect().height - rest;
      const lineHeight = parseFloat(getComputedStyle(name).lineHeight);

      const folders = h2.querySelector<HTMLElement>(".bm-job-name__folders");
      // as tall as the folders are when shown, which depends only on the width of the cell
      const foldersHeight = folders
        ? folders.scrollHeight +
          parseFloat(getComputedStyle(folders).fontSize) * FOLDERS_GAP_EM
        : 0;
      const roomForFolders = room - foldersHeight >= lineHeight;
      const roomForName = roomForFolders ? room - foldersHeight : room;

      setShowFolders(roomForFolders);
      setLines(Math.max(1, Math.floor(roomForName / lineHeight + 0.01)));
    };

    measure();

    const observer = new ResizeObserver(measure);
    observer.observe(body);
    [...body.children].forEach((child) => observer.observe(child));
    return () => observer.disconnect();
  });

  return { lines, showFolders };
}

export default JobName;
