import "./stages.scss";

import { Job } from "../../models/job.ts";

/**
 * The stages each running pipeline build is in, on a line of their own so that
 * long or parallel stage names get the width of the cell rather than squeezing
 * in beside the build number.
 */
export default function Stages({ job }: { job: Job }) {
  const hasCurrentBuilds = job.estimatedDuration && job.progress > 0;
  if (!hasCurrentBuilds) {
    return null;
  }

  const builds = (job.currentBuilds ?? []).filter(
    (build) => build.pipelineStages,
  );
  // Only name the build when there is more than one, to tell their stages apart
  const nameBuilds = builds.length > 1;

  return builds.map((build, index) => (
    <div key={index} className="bm-stages" title={build.pipelineStages}>
      {nameBuilds && build.name && `${build.name} • `}
      {build.pipelineStages}
    </div>
  ));
}
