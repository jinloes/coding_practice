package com.jinloes.behavioral_plugin.ui;

import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import org.jetbrains.annotations.NotNull;

public final class BehavioralToolWindowFactory implements ToolWindowFactory, DumbAware {
    @Override
    public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
        BehavioralController controller = new BehavioralController(project);
        Content content = ContentFactory.getInstance().createContent(controller.component(), "", false);
        Disposer.register(content, controller);
        toolWindow.getContentManager().addContent(content);
    }
}
