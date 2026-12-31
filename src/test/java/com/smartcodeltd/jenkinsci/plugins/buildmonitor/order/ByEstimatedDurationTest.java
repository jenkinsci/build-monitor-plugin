package com.smartcodeltd.jenkinsci.plugins.buildmonitor.order;

import static com.smartcodeltd.jenkinsci.plugins.buildmonitor.e2e.utils.BuildMonitorViewUtils.createBuildMonitorView;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import hudson.model.AbstractProject;
import hudson.model.FreeStyleProject;
import hudson.model.Job;
import java.util.Arrays;
import java.util.List;
import org.jenkinsci.plugins.workflow.job.WorkflowJob;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

class ByEstimatedDurationTest {

    @Test
    @WithJenkins
    void viewWithPipelineAndFreestyleJobsCanBeOrdered(JenkinsRule j) throws Exception {
        j.createProject(WorkflowJob.class, "a-pipeline");
        j.createFreeStyleProject("a-freestyle-job");
        var view = createBuildMonitorView(j, "Build Monitor").displayAllProjects();
        view.get().getConfig().setOrder(new ByEstimatedDuration());

        String jobViews = j.createWebClient()
                .goTo(view.get().getUrl() + "fetchJobViews", "application/json")
                .getWebResponse()
                .getContentAsString();

        assertThat(jobViews, allOf(containsString("a-pipeline"), containsString("a-freestyle-job")));
    }

    @Test
    void ordersPipelineAndFreestyleJobsFromShortestToLongest() {
        Job<?, ?> slowPipeline = job(WorkflowJob.class, 30);
        Job<?, ?> freestyle = job(FreeStyleProject.class, 20);
        Job<?, ?> quickPipeline = job(WorkflowJob.class, 10);

        assertThat(sorted(slowPipeline, freestyle, quickPipeline), contains(quickPipeline, freestyle, slowPipeline));
    }

    @Test
    void addsTheDurationOfUpstreamProjects() {
        AbstractProject<?, ?> upstream = job(FreeStyleProject.class, 30);
        AbstractProject<?, ?> downstream = job(FreeStyleProject.class, 10);
        when(downstream.getUpstreamProjects()).thenReturn(List.of(upstream));
        Job<?, ?> standalone = job(FreeStyleProject.class, 35);

        assertThat(sorted(downstream, standalone, upstream), contains(upstream, standalone, downstream));
    }

    private static List<Job<?, ?>> sorted(Job<?, ?>... jobs) {
        return Arrays.stream(jobs).sorted(new ByEstimatedDuration()).toList();
    }

    private static <T extends Job<?, ?>> T job(Class<T> type, long estimatedDuration) {
        T job = mock(type);
        when(job.getEstimatedDuration()).thenReturn(estimatedDuration);
        return job;
    }
}
