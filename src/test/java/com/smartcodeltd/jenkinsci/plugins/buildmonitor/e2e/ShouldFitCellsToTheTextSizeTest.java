package com.smartcodeltd.jenkinsci.plugins.buildmonitor.e2e;

import static com.smartcodeltd.jenkinsci.plugins.buildmonitor.e2e.utils.BuildMonitorViewUtils.createBuildMonitorView;
import static com.smartcodeltd.jenkinsci.plugins.buildmonitor.e2e.utils.FreeStyleProjectUtils.createFreeStyleProject;
import static com.smartcodeltd.jenkinsci.plugins.buildmonitor.e2e.utils.PipelineJobUtils.createPipelineJob;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.lessThan;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import com.smartcodeltd.jenkinsci.plugins.buildmonitor.e2e.config.PlaywrightConfig;
import com.smartcodeltd.jenkinsci.plugins.buildmonitor.e2e.pages.BuildMonitorViewPage;
import hudson.model.Result;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.FailureBuilder;
import org.jvnet.hudson.test.Issue;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
@UsePlaywright(PlaywrightConfig.class)
class ShouldFitCellsToTheTextSizeTest {

    private static final String DOTTED_NAME = "MyOrganization.MyTeam.MyApplication.MyJob-with-dots";
    private static final String HYPHENATED_NAME = "dependabot-npm_and_yarn-eslint-plugin-react-hooks-7.1.0";
    private static final String LONG_NAME =
            "MyOrganization.MyTeam.MyApplication.integration-tests-against-every-supported-database";

    @Test
    @Issue("https://github.com/jenkinsci/build-monitor-plugin/issues/1214")
    void cellsShrinkWithTheTextSize(Page p, JenkinsRule j) {
        IntStream.rangeClosed(1, 8)
                .forEach(i -> createFreeStyleProject(j, "job-" + i).run(Result.SUCCESS));
        var large = createBuildMonitorView(j, "Large text")
                .displayAllProjects()
                .withMaximumColumns(4)
                .withoutPagination();
        var small = createBuildMonitorView(j, "Small text")
                .displayAllProjects()
                .withMaximumColumns(4)
                .withTextScale(0.4)
                .withoutPagination();

        double largeHeight =
                BuildMonitorViewPage.from(p, large).goTo().getJob("job-1").height();
        double smallHeight =
                BuildMonitorViewPage.from(p, small).goTo().getJob("job-1").height();

        // less than half the height for 40% of the text size, rather than held at a fixed minimum
        assertThat(smallHeight, lessThan(largeHeight / 2));
    }

    @Test
    @Issue("https://github.com/jenkinsci/build-monitor-plugin/issues/1214")
    void fitsMoreJobsOnAPageWithSmallerText(Page p, JenkinsRule j) {
        IntStream.rangeClosed(1, 20)
                .forEach(i -> createFreeStyleProject(j, "job-" + i).run(Result.SUCCESS));
        var view = createBuildMonitorView(j, "Build Monitor")
                .displayAllProjects()
                .withMaximumColumns(4)
                .withTextScale(0.4);

        BuildMonitorViewPage.from(p, view)
                .goTo()
                .hasJobsCount(20)
                .hasPageCount(1)
                .hasNoPageControls();
    }

    @Test
    @Issue({
        "https://github.com/jenkinsci/build-monitor-plugin/issues/1178",
        "https://github.com/jenkinsci/build-monitor-plugin/issues/1332"
    })
    void longJobNamesStayInsideTheirCellAndClearOfTheBuildDetails(Page p, JenkinsRule j) {
        createFreeStyleProject(j, DOTTED_NAME).run(Result.SUCCESS);
        createFreeStyleProject(j, HYPHENATED_NAME).run(Result.SUCCESS);
        IntStream.rangeClosed(1, 2)
                .forEach(i -> createFreeStyleProject(j, "job-" + i).run(Result.SUCCESS));
        var view =
                createBuildMonitorView(j, "Build Monitor").displayAllProjects().withMaximumColumns(4);

        var page = BuildMonitorViewPage.from(p, view).goTo().hasJobsCount(4);

        page.getJob(DOTTED_NAME).showsItsNameClearOfTheBuildDetails();
        page.getJob(HYPHENATED_NAME).showsItsNameClearOfTheBuildDetails();
    }

    @Test
    @Issue("https://github.com/jenkinsci/build-monitor-plugin/issues/1178")
    void namesTooLongForTheCellEndInAnEllipsisWithTheFullNameOnHover(Page p, JenkinsRule j) {
        createFreeStyleProject(j, LONG_NAME).run(Result.SUCCESS);
        IntStream.rangeClosed(1, 23)
                .forEach(i -> createFreeStyleProject(j, "job-" + i).run(Result.SUCCESS));
        var view =
                createBuildMonitorView(j, "Build Monitor").displayAllProjects().withMaximumColumns(6);

        BuildMonitorViewPage.from(p, view)
                .goTo()
                .getJob(LONG_NAME)
                .showsItsNameShortened(LONG_NAME)
                .showsItsNameClearOfTheBuildDetails();
    }

    @Test
    @Issue("https://github.com/jenkinsci/build-monitor-plugin/issues/1280")
    void longBuildNamesStayInsideTheirCellAndClearOfTheHeadline(Page p, JenkinsRule j) throws Exception {
        var job = createFreeStyleProject(j, "hotfix").addTask(new FailureBuilder());
        for (int i = 1; i <= 3; i++) {
            job.run(Result.FAILURE)
                    .setDisplayName("Control-Software - #" + i + ", branch hotfix-add_more_debug_statements");
        }
        IntStream.rangeClosed(1, 3)
                .forEach(i -> createFreeStyleProject(j, "job-" + i).run(Result.SUCCESS));
        var view =
                createBuildMonitorView(j, "Build Monitor").displayAllProjects().withMaximumColumns(4);

        BuildMonitorViewPage.from(p, view)
                .goTo()
                .getJob("hotfix")
                .hasHeadline("3 builds have failed")
                .showsItsBuildDetailsInsideTheCellAndClearOfTheHeadline();
    }

    @Test
    @Issue("https://github.com/jenkinsci/build-monitor-plugin/issues/1281")
    void fitsMoreRowsOnAPageWhenThereAreManyColumns(Page p, JenkinsRule j) {
        IntStream.rangeClosed(1, 36)
                .forEach(i -> createFreeStyleProject(j, "job-" + i).run(Result.SUCCESS));
        var view =
                createBuildMonitorView(j, "Build Monitor").displayAllProjects().withMaximumColumns(12);

        // the text shrinks to fit 12 columns, so the 3 rows these jobs need fit on one page
        BuildMonitorViewPage.from(p, view)
                .goTo()
                .hasJobsCount(36)
                .hasPageCount(1)
                .hasNoPageControls();
    }

    @Test
    @Issue("https://github.com/jenkinsci/build-monitor-plugin/issues/1178")
    void longJobNamesFitNarrowColumns(Page p, JenkinsRule j) {
        createFreeStyleProject(j, DOTTED_NAME).run(Result.SUCCESS);
        createFreeStyleProject(j, HYPHENATED_NAME).run(Result.SUCCESS);
        IntStream.rangeClosed(1, 10)
                .forEach(i -> createFreeStyleProject(j, "job-" + i).run(Result.SUCCESS));
        var view =
                createBuildMonitorView(j, "Build Monitor").displayAllProjects().withMaximumColumns(12);

        var page = BuildMonitorViewPage.from(p, view).goTo().hasJobsCount(12);

        page.getJob(DOTTED_NAME).showsItsNameClearOfTheBuildDetails();
        page.getJob(HYPHENATED_NAME).showsItsNameClearOfTheBuildDetails();
    }

    @Test
    @Issue({
        "https://github.com/jenkinsci/build-monitor-plugin/issues/1178",
        "https://github.com/jenkinsci/build-monitor-plugin/issues/401"
    })
    void parallelStagesHaveRoomOfTheirOwn(Page p, JenkinsRule j) {
        createPipelineJob(j, "parallel-pipeline", "parallelStagesWithLongNames.jenkinsfile")
                .run();
        IntStream.rangeClosed(1, 3)
                .forEach(i -> createFreeStyleProject(j, "job-" + i).run(Result.SUCCESS));
        var view =
                createBuildMonitorView(j, "Build Monitor").displayAllProjects().withMaximumColumns(4);

        BuildMonitorViewPage.from(p, view)
                .goTo()
                .getJob("parallel-pipeline")
                .showsStageClearOfTheNameAndBuildDetails("windows: integration tests against mssql");
    }
}
