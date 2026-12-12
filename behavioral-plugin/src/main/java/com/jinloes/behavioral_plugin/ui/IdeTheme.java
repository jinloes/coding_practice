package com.jinloes.behavioral_plugin.ui;

import com.intellij.ui.ColorUtil;
import com.intellij.ui.JBColor;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.NamedColorUtil;
import com.intellij.util.ui.UIUtil;
import com.jinloes.behavioral_plugin.web.PageState;

import java.awt.Color;
import java.awt.Font;

final class IdeTheme {
    private IdeTheme() {
    }

    static PageState.Theme current() {
        Font font = UIUtil.getLabelFont();
        return new PageState.Theme(
                !JBColor.isBright(),
                css(UIUtil.getPanelBackground()),
                css(UIUtil.getLabelForeground()),
                css(NamedColorUtil.getInactiveTextColor()),
                css(JBColor.border()),
                css(JBUI.CurrentTheme.Link.Foreground.ENABLED),
                "\"" + font.getFamily().replace("\"", "") + "\", system-ui, sans-serif",
                font.getSize());
    }

    private static String css(Color color) {
        return "#" + ColorUtil.toHex(color);
    }
}
