package com.smartcodeltd.jenkinsci.plugins.buildmonitor.facade;

import com.smartcodeltd.jenkinsci.plugins.buildmonitor.BuildMonitorView;
import hudson.Functions;
import hudson.model.Item;
import hudson.model.ItemGroup;
import hudson.model.Job;
import hudson.model.View;
import org.kohsuke.stapler.Ancestor;
import org.kohsuke.stapler.Stapler;
import org.kohsuke.stapler.StaplerRequest2;

public class RelativeLocation {
    private final Job job;

    public static RelativeLocation of(Job job) {
        return new RelativeLocation(job);
    }

    public String name() {
        return Functions.getRelativeDisplayNameFrom(job, viewItemGroup());
    }

    /**
     * The folders the job is in, relative to the view, such as "jenkinsci » slack-plugin" for a branch of a
     * multibranch project in an organisation folder. Empty when the job is not in a folder below the view.
     */
    public String folderName() {
        ItemGroup<?> viewItemGroup = viewItemGroup();
        ItemGroup<?> parent = job.getParent();

        if (parent == viewItemGroup || !(parent instanceof Item folder)) {
            return "";
        }

        return Functions.getRelativeDisplayNameFrom(folder, viewItemGroup);
    }

    private ItemGroup<?> viewItemGroup() {
        ItemGroup<?> ig = null;

        StaplerRequest2 request = Stapler.getCurrentRequest2();
        for (Ancestor a : request.getAncestors()) {
            if (a.getObject() instanceof BuildMonitorView) {
                ig = ((View) a.getObject()).getOwner().getItemGroup();
            }
        }

        return ig;
    }

    public String url() {
        return Functions.getRelativeLinkTo(job);
    }

    private RelativeLocation(Job job) {
        this.job = job;
    }
}
