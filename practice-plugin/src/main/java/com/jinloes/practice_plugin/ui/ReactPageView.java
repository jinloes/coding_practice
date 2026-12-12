package com.jinloes.practice_plugin.ui;

import com.intellij.ide.ui.LafManagerListener;
import com.intellij.ide.ui.UISettingsListener;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.editor.colors.EditorColorsListener;
import com.intellij.openapi.editor.colors.EditorColorsManager;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.jcef.JBCefBrowser;
import com.intellij.ui.jcef.JBCefBrowserBase;
import com.intellij.ui.jcef.JBCefJSQuery;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.handler.CefLoadHandlerAdapter;
import org.cef.handler.CefRequestHandler;
import org.cef.handler.CefRequestHandlerAdapter;

import javax.swing.JComponent;
import java.awt.Component;
import java.awt.GraphicsConfiguration;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseWheelListener;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Renders a {@link PracticePage} with the bundled React app ({@code web/}) in an embedded Chromium browser.
 *
 * <p>The page is one self-contained HTML file. After it loads, this view injects {@code window.practiceSend},
 * which forwards page events to Java through a {@link JBCefJSQuery}, and then calls
 * {@code window.practiceRender} with the {@link PageJson} state. The state is pushed again whenever the
 * page changes or the IDE theme changes.
 */
final class ReactPageView implements PageView {
    static final String PAGE = "/web/index.html";
    private static final Logger LOG = Logger.getInstance(ReactPageView.class);

    private final JBCefBrowser browser;
    private final JBCefJSQuery query;
    private PracticePage shown;
    private boolean loaded;
    private boolean disposed;
    private int loadGeneration;
    private double lastScale = Double.NaN;

    ReactPageView(Disposable parent, Consumer<PageEvent> events) {
        browser = JBCefBrowser.createBuilder().build();
        Disposer.register(parent, browser);
        Disposer.register(browser, () -> disposed = true);
        query = JBCefJSQuery.create((JBCefBrowserBase) browser);
        Disposer.register(browser, query);
        query.addHandler(message -> {
            if ("{\"type\":\"resetZoom\"}".equals(message)) {
                ApplicationManager.getApplication().invokeLater(this::resetView);
                return null;
            }
            try {
                PageEvent event = PageEvent.parse(message);
                ApplicationManager.getApplication().invokeLater(() -> {
                    if (!disposed) {
                        events.accept(event);
                    }
                });
            } catch (IllegalArgumentException exception) {
                LOG.warn(exception.getMessage());
            }
            return null;
        });
        CefBrowser cef = browser.getCefBrowser();
        browser.getJBCefClient().addLoadHandler(new CefLoadHandlerAdapter() {
            @Override
            public void onLoadEnd(CefBrowser loadedCef, CefFrame frame, int httpStatusCode) {
                if (frame.isMain()) {
                    loadedCef.executeJavaScript("var send = function(message) {" + query.inject("message") + "};"
                            + "if (window.practiceAttachSend) { window.practiceAttachSend(send); }"
                            + "else { window.practiceSend = send; }", loadedCef.getURL(), 0);
                    ApplicationManager.getApplication().invokeLater(() -> {
                        if (!disposed) {
                            browser.setZoomLevel(1.0);
                            loaded = true;
                            syncScreenScale(true);
                            push();
                        }
                    });
                }
            }
        }, cef);
        browser.getJBCefClient().addRequestHandler(new CefRequestHandlerAdapter() {
            @Override
            public void onRenderProcessTerminated(
                    CefBrowser terminated,
                    CefRequestHandler.TerminationStatus status,
                    int errorCode,
                    String errorString) {
                LOG.warn("Practice JCEF renderer terminated (" + status + ", code=" + errorCode + "); reloading view.");
                ApplicationManager.getApplication().invokeLater(ReactPageView.this::resetView);
            }
        }, cef);
        // Attach to the inner JBCefOsrComponent (which receives wheel events before the outer MyPanel)
        // as well as the outer wrapper so Ctrl/Meta+Wheel never reaches Chromium's zoom handler.
        MouseWheelListener blockZoomWheel = event -> {
            if (event.isControlDown() || event.isMetaDown()) {
                event.consume();
                resetZoom();
            }
        };
        Component uiComponent = cef.getUIComponent();
        if (uiComponent != null) {
            uiComponent.addMouseWheelListener(blockZoomWheel);
        }
        if (browser.getComponent() != uiComponent) {
            browser.getComponent().addMouseWheelListener(blockZoomWheel);
        }
        JComponent root = browser.getComponent();
        root.addPropertyChangeListener("graphicsConfiguration", event -> syncScreenScale(false));
        root.addHierarchyListener(event -> {
            if ((event.getChangeFlags() & (HierarchyEvent.SHOWING_CHANGED | HierarchyEvent.DISPLAYABILITY_CHANGED)) != 0
                    && root.isShowing()) {
                syncScreenScale(false);
            }
        });
        var connection = ApplicationManager.getApplication().getMessageBus().connect(browser);
        connection.subscribe(LafManagerListener.TOPIC, source -> push());
        connection.subscribe(EditorColorsManager.TOPIC, (EditorColorsListener) scheme -> push());
        connection.subscribe(UISettingsListener.TOPIC, (UISettingsListener) settings -> {
            if (!disposed) {
                syncScreenScale(true);
                push();
            }
        });
        browser.loadHTML(Html.PAGE, nextPageUrl());
    }

    private String nextPageUrl() {
        return "https://practice-plugin.local/page-" + (++loadGeneration) + ".html";
    }

    @Override
    public JComponent component() {
        return browser.getComponent();
    }

    @Override
    public void setActive(boolean active) {
        if (active) {
            syncScreenScale(false);
        }
    }

    @Override
    public void show(PracticePage page) {
        shown = page;
        push();
    }

    @Override
    public void resetView() {
        if (disposed) {
            return;
        }
        loaded = false;
        lastScale = Double.NaN;
        resyncDisplay();
        browser.loadHTML(Html.PAGE, nextPageUrl());
    }

    private void syncScreenScale(boolean force) {
        if (disposed) {
            return;
        }
        GraphicsConfiguration gc = browser.getComponent().getGraphicsConfiguration();
        double scale = gc == null ? Double.NaN : gc.getDefaultTransform().getScaleX();
        boolean changed = !Double.isNaN(scale)
                && (Double.isNaN(lastScale) || Math.abs(scale - lastScale) > 0.01);
        if (!force && !changed) {
            return;
        }
        if (!Double.isNaN(scale)) {
            lastScale = scale;
        }
        resyncDisplay();
        // macOS can finish updating the native surface scale one EDT tick after graphicsConfiguration fires.
        ApplicationManager.getApplication().invokeLater(this::resyncDisplay);
    }

    private void resyncDisplay() {
        if (disposed) {
            return;
        }
        resetZoom();
        JComponent comp = browser.getComponent();
        CefBrowser cef = browser.getCefBrowser();
        cef.notifyScreenInfoChanged();
        cef.wasResized(0, 0);
        comp.revalidate();
        comp.repaint();
        if (loaded) {
            cef.executeJavaScript("window.dispatchEvent(new Event('resize'));", cef.getURL(), 0);
        }
    }

    private void push() {
        if (!loaded || disposed || shown == null) {
            return;
        }
        resetZoom();
        String state = PageJson.toJson(shown, PageJson.Theme.current());
        CefBrowser cef = browser.getCefBrowser();
        cef.executeJavaScript("if (window.practiceRender) { window.practiceRender(" + state + "); }", cef.getURL(), 0);
    }

    private void resetZoom() {
        if (!disposed) {
            // Always set unconditionally: CefBrowser.getZoomLevel() returns 0.0 (1.0x) off the CEF UI thread.
            browser.setZoomLevel(1.0);
        }
    }

    /** The bundled page, read once and shared by every view. */
    private static final class Html {
        static final String PAGE = read();

        private static String read() {
            try (InputStream input = Objects.requireNonNull(
                    ReactPageView.class.getResourceAsStream(ReactPageView.PAGE), ReactPageView.PAGE)) {
                return new String(input.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException exception) {
                throw new UncheckedIOException(exception);
            }
        }
    }
}
