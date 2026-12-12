package com.jinloes.behavioral_plugin.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.FormBuilder;
import com.jinloes.behavioral_plugin.state.BehavioralProgress;
import org.jetbrains.annotations.Nullable;

import javax.swing.JComponent;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

final class InterviewerSettingsDialog extends DialogWrapper {
    private final BehavioralProgress progress;
    private final JBTextField cliPathField;
    private final JBTextField modelField;
    private final JSpinner timeoutSpinner;

    InterviewerSettingsDialog(Project project, BehavioralProgress progress) {
        super(project);
        this.progress = progress;
        this.cliPathField = new JBTextField(progress.cliPath());
        this.modelField = new JBTextField(progress.model());
        int currentTimeout = Math.clamp(progress.timeoutSeconds(),
                BehavioralProgress.MIN_TIMEOUT_SECONDS, BehavioralProgress.MAX_TIMEOUT_SECONDS);
        this.timeoutSpinner = new JSpinner(new SpinnerNumberModel(
                currentTimeout, BehavioralProgress.MIN_TIMEOUT_SECONDS, BehavioralProgress.MAX_TIMEOUT_SECONDS, 15));
        setTitle("Behavioral Interviewer Settings");
        init();
    }

    @Override
    protected @Nullable JComponent createCenterPanel() {
        return FormBuilder.createFormBuilder()
                .addLabeledComponent("Copilot CLI path (blank = PATH):", cliPathField, 1, false)
                .addLabeledComponent("Model override (blank = default):", modelField, 1, false)
                .addLabeledComponent("Timeout (seconds):", timeoutSpinner, 1, false)
                .getPanel();
    }

    @Override
    protected void doOKAction() {
        progress.updateInterviewerSettings(cliPathField.getText(), modelField.getText(), (Integer) timeoutSpinner.getValue());
        super.doOKAction();
    }
}
