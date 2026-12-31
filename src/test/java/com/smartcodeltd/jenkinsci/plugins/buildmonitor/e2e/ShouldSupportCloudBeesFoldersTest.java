package com.smartcodeltd.jenkinsci.plugins.buildmonitor.e2e;

import static com.smartcodeltd.jenkinsci.plugins.buildmonitor.e2e.utils.BuildMonitorViewUtils.createBuildMonitorView;
import static com.smartcodeltd.jenkinsci.plugins.buildmonitor.e2e.utils.FolderUtils.createFolder;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import com.smartcodeltd.jenkinsci.plugins.buildmonitor.e2e.config.PlaywrightConfig;
import com.smartcodeltd.jenkinsci.plugins.buildmonitor.e2e.pages.BuildMonitorViewPage;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.Issue;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
@UsePlaywright(PlaywrightConfig.class)
class ShouldSupportCloudBeesFoldersTest {

    @Test
    void test(Page p, JenkinsRule j) {
        createFolder(j, "Search Services")
                .createFreeStyleProject("Librarian")
                .createFolder("Contracts")
                .createFreeStyleProject("Third Party System");
        var view =
                createBuildMonitorView(j, "Build Monitor").displayAllProjects().displayNestedProjectsFromSubfolders();

        BuildMonitorViewPage.from(p, view)
                .goTo()
                .hasJob("Search Services » Librarian")
                .hasJob("Search Services » Contracts » Third Party System");
    }

    @Test
    @Issue("https://github.com/jenkinsci/build-monitor-plugin/issues/1178")
    void showsTheFoldersAJobIsInAboveItsOwnName(Page p, JenkinsRule j) {
        createFolder(j, "jenkinsci").createFolder("slack-plugin").createFreeStyleProject("master");
        var view =
                createBuildMonitorView(j, "Build Monitor").displayAllProjects().displayNestedProjectsFromSubfolders();

        BuildMonitorViewPage.from(p, view)
                .goTo()
                .getJob("jenkinsci » slack-plugin » master")
                .showsItsFoldersAboveItsOwnName(List.of("jenkinsci", "slack-plugin"), "master");
    }

    @Test
    @Issue("https://github.com/jenkinsci/build-monitor-plugin/issues/1178")
    void foldersWrapOntoLinesOfTheirOwnRatherThanBeingCutShort(Page p, JenkinsRule j) {
        createFolder(j, "my-organisation-name")
                .createFolder("slack-plugin-for-teams")
                .createFreeStyleProject("master");
        IntStream.rangeClosed(1, 3).forEach(i -> createFolder(j, "folder-" + i).createFreeStyleProject("main"));
        var view = createBuildMonitorView(j, "Build Monitor")
                .displayAllProjects()
                .displayNestedProjectsFromSubfolders()
                .withMaximumColumns(4);

        BuildMonitorViewPage.from(p, view)
                .goTo()
                .getJob("my-organisation-name » slack-plugin-for-teams » master")
                .showsFoldersOnLinesOfTheirOwn()
                .showsFolderInFull("my-organisation-name")
                .showsFolderInFull("slack-plugin-for-teams");
    }
}
