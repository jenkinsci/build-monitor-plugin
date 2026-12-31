package com.smartcodeltd.jenkinsci.plugins.buildmonitor.order;

import hudson.Extension;
import hudson.model.AbstractProject;
import hudson.model.Descriptor;
import hudson.model.Job;
import java.io.Serializable;
import java.util.Comparator;
import org.kohsuke.stapler.DataBoundConstructor;

public class ByEstimatedDuration extends BaseOrder implements Comparator<Job<?, ?>>, Serializable {

    @DataBoundConstructor
    public ByEstimatedDuration() {}

    @Override
    public int compare(Job<?, ?> a, Job<?, ?> b) {
        return Long.compare(getTotalEstimatedDuration(a), getTotalEstimatedDuration(b));
    }

    /**
     * Returns the estimated duration of a job, plus that of all its upstream projects.
     * Only an {@link AbstractProject} has upstream projects, other jobs such as pipelines count on their own.
     *
     * @return time
     */
    private long getTotalEstimatedDuration(Job<?, ?> job) {
        long time = job.getEstimatedDuration();

        if (job instanceof AbstractProject<?, ?> project) {
            for (AbstractProject<?, ?> upstreamProject : project.getUpstreamProjects()) {
                time += getTotalEstimatedDuration(upstreamProject);
            }
        }
        return time;
    }

    @Extension
    public static class ByEstimatedDurationDescriptor extends Descriptor<BaseOrder> {}
}
