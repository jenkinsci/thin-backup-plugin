package org.jvnet.hudson.plugins.thinbackup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Files;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlPage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class TestManagementPages {

    @TempDir
    private File backupDir;

    @Test
    void overviewUsesManageJenkinsLayout(JenkinsRule r) throws Exception {
        try (JenkinsRule.WebClient wc = r.createWebClient()) {
            HtmlPage page = wc.goTo("manage/thinBackup/");

            assertManageJenkinsLayout(page, "ThinBackup");
            assertNotNull(page.querySelector("#main-panel form[action='backupManual']"));
            assertNotNull(page.querySelector("#main-panel a[href='restoreOptions']"));
        }
    }

    @Test
    void restoreOptionsUseManageJenkinsLayout(JenkinsRule r) throws Exception {
        Files.createDirectory(backupDir.toPath().resolve("FULL-2026-12-30_10-00"));
        ThinBackupPluginImpl.get().setBackupPath(backupDir.getAbsolutePath());

        try (JenkinsRule.WebClient wc = r.createWebClient()) {
            HtmlPage page = wc.goTo("manage/thinBackup/restoreOptions");

            assertManageJenkinsLayout(page, "Restore Configuration");
            HtmlForm form = page.getFormByName("restoreForm");
            assertEquals(
                    "2026-12-30 10:00",
                    form.getSelectByName("restoreBackupFrom").getOption(0).getText());
            assertNotNull(form.getInputByName("restoreNextBuildNumber"));
            assertNotNull(form.getInputByName("restorePlugins"));
        }
    }

    private static void assertManageJenkinsLayout(HtmlPage page, String heading) {
        assertTrue(page.getTitleText().contains(" - Manage Jenkins"), page.getTitleText());
        assertEquals(
                heading,
                page.querySelector("#main-panel .jenkins-app-bar h1")
                        .getTextContent()
                        .trim());
        assertNull(page.getElementById("executors"), "the dashboard side panel should not be shown");
    }
}
