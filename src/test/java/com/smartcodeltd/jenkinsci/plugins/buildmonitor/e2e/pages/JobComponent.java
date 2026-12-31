package com.smartcodeltd.jenkinsci.plugins.buildmonitor.e2e.pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.assertions.LocatorAssertions;
import hudson.model.Result;
import java.util.List;

public class JobComponent {

    private final Locator component;

    public JobComponent(Locator component) {
        this.component = component;
    }

    public static JobComponent from(Locator component) {
        return new JobComponent(component);
    }

    public JobComponent hasStatus(Result result) {
        String expectedClass;

        if (result == Result.SUCCESS) {
            expectedClass = "bm-cell--success";
        } else if (result == Result.FAILURE) {
            expectedClass = "bm-cell--failing";
        } else {
            throw new IllegalArgumentException("Unknown Result: " + result);
        }

        String classAttr = component.getAttribute("class");

        if (classAttr == null || !classAttr.contains(expectedClass)) {
            throw new AssertionError("Expected status class '" + expectedClass + "' not found in: " + classAttr);
        }

        return this;
    }

    public double height() {
        return component.boundingBox().height;
    }

    public JobComponent showsItsNameClearOfTheBuildDetails() {
        String problem = (String) component.evaluate("""
                cell => {
                  const c = cell.getBoundingClientRect();
                  const name = cell.querySelector('h2').getBoundingClientRect();
                  const body = cell.querySelector('.bm-cell__body').getBoundingClientRect();
                  const details = cell.querySelector('.bm-cell__details').getBoundingClientRect();
                  if (name.left < c.left - 0.5 || name.right > c.right + 0.5) {
                    return 'the name runs out of the cell: name ' + name.left + '..' + name.right
                      + ', cell ' + c.left + '..' + c.right;
                  }
                  if (name.bottom > details.top + 0.5) {
                    return 'the build details cover the name: name ends at ' + name.bottom
                      + ', details start at ' + details.top;
                  }
                  if (name.top < body.top - 0.5 || name.bottom > body.bottom + 0.5) {
                    return 'the name is cut off partway through a line: name ' + name.top + '..' + name.bottom
                      + ', room for it ' + body.top + '..' + body.bottom;
                  }
                  return '';
                }
                """);

        if (!problem.isEmpty()) {
            throw new AssertionError("Expected the job name to be readable, but " + problem);
        }

        return this;
    }

    public JobComponent showsItsNameShortened(String fullName) {
        assertThat(component.locator("h2")).hasAttribute("title", fullName);

        String problem = (String) component.evaluate("""
                cell => {
                  const name = cell.querySelector('.bm-job-name__name');
                  const bottom = name.getBoundingClientRect().bottom;
                  // the name is a block, so count the lines of its text
                  const range = document.createRange();
                  range.selectNodeContents(name);
                  const lines = [...range.getClientRects()];
                  const shown = lines.filter(line => line.top < bottom - 0.5).length;
                  if (shown >= lines.length) {
                    return 'all ' + lines.length + ' lines of it are shown';
                  }
                  return '';
                }
                """);

        if (!problem.isEmpty()) {
            throw new AssertionError("Expected the job name to be shortened, but " + problem);
        }

        return this;
    }

    public JobComponent showsItsFoldersAboveItsOwnName(List<String> folders, String name) {
        assertThat(component.locator(".bm-job-name__folder-name")).hasText(folders.toArray(String[]::new));
        assertThat(component.locator(".bm-job-name__name")).hasText(name);
        return this;
    }

    public JobComponent showsFoldersOnLinesOfTheirOwn() {
        Boolean wrapped = (Boolean) component.evaluate("""
                cell => {
                  const tops = [...cell.querySelectorAll('.bm-job-name__folder')]
                    .map(folder => folder.getBoundingClientRect().top);
                  return new Set(tops.map(Math.round)).size === tops.length;
                }
                """);

        if (!wrapped) {
            throw new AssertionError("Expected each folder on a line of its own");
        }
        return this;
    }

    public JobComponent showsFolderInFull(String folder) {
        if (isCutShort(folder)) {
            throw new AssertionError("Expected the folder '" + folder + "' to be shown in full");
        }
        return this;
    }

    private boolean isCutShort(String folder) {
        Locator element =
                component.locator(".bm-job-name__folder-name").filter(new Locator.FilterOptions().setHasText(folder));

        return (Boolean) element.evaluate("folder => folder.scrollWidth > folder.clientWidth");
    }

    public JobComponent showsItsBuildDetailsInsideTheCellAndClearOfTheHeadline() {
        String problem = (String) component.evaluate("""
                cell => {
                  const c = cell.getBoundingClientRect();
                  const body = cell.querySelector('.bm-cell__body');
                  const details = cell.querySelector('.bm-cell__details');
                  const lastOfBody = [...body.children].pop().getBoundingClientRect();
                  for (const detail of details.children) {
                    const d = detail.getBoundingClientRect();
                    if (d.left < c.left - 0.5 || d.right > c.right + 0.5) {
                      return 'the build details run out of the cell: ' + detail.textContent;
                    }
                    if (d.top < lastOfBody.bottom - 0.5) {
                      return 'the build details cover the headline: ' + detail.textContent;
                    }
                  }
                  return '';
                }
                """);

        if (!problem.isEmpty()) {
            throw new AssertionError("Expected the build details to be readable, but " + problem);
        }

        return this;
    }

    public JobComponent showsStageClearOfTheNameAndBuildDetails(String stage) {
        Locator stages = component.getByText(stage, new Locator.GetByTextOptions().setExact(false));
        assertThat(stages.first()).isVisible();

        String problem = (String) stages.first().evaluate("""
                stages => {
                  const cell = stages.closest('.bm-cell');
                  const c = cell.getBoundingClientRect();
                  const s = stages.getBoundingClientRect();
                  const name = cell.querySelector('h2').getBoundingClientRect();
                  const numberLink = cell.querySelector('.bm-cell__details a');
                  const number = numberLink.getBoundingClientRect();
                  const overlaps = (a, b) => a.left < b.right && b.left < a.right
                    && a.top < b.bottom && b.top < a.bottom;
                  if (s.left < c.left - 0.5 || s.right > c.right + 0.5 || s.bottom > c.bottom + 0.5) {
                    return 'the stages run out of the cell';
                  }
                  if (overlaps(s, name)) {
                    return 'the stages cover the job name';
                  }
                  if (stages.contains(numberLink) || overlaps(s, number)) {
                    return 'the stages are squeezed in beside the build number';
                  }
                  return '';
                }
                """);

        if (!problem.isEmpty()) {
            throw new AssertionError("Expected the stages to have room of their own, but " + problem);
        }

        return this;
    }

    public JobComponent hasHeadline(String headline) {
        assertThat(component.getByText(headline)).isVisible();
        return this;
    }

    public JobComponent hasDescription(String badgeName) {
        Locator description = component.getByText(badgeName);
        assertThat(description).isVisible();
        return this;
    }

    public JobComponent hasIdentifiedProblem(String identifiedProblem) {
        assertThat(component).containsText(identifiedProblem);
        return this;
    }

    public JobComponent hasBadge(String badgeName) {
        Locator badge = component.locator(".bm-badge").getByText(badgeName);
        assertThat(badge).isVisible();
        return this;
    }

    public JobComponent hasBuilds(String... builds) {
        for (String build : builds) {
            assertThat(component).containsText(build, new LocatorAssertions.ContainsTextOptions().setTimeout(10000));
        }
        return this;
    }

    public JobComponent hasStage(String stage) {
        assertThat(component).containsText(stage);
        return this;
    }
}
