package com.jinloes.behavioral_plugin.ui;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.jcef.JBCefBrowser;
import com.intellij.ui.jcef.JBCefBrowserBase;
import com.intellij.ui.jcef.JBCefJSQuery;
import com.jinloes.behavioral_plugin.web.WebAssets;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.handler.CefLoadHandlerAdapter;

import javax.swing.JComponent;
import java.util.function.Consumer;

final class BrowserPage implements Disposable {
    private final JBCefBrowser browser;
    private final JBCefJSQuery query;
    private boolean loaded;
    private volatile boolean disposed;
    private String pendingStateJson;

    BrowserPage(Consumer<String> onEvent) {
        this.browser = new JBCefBrowser();
        this.query = JBCefJSQuery.create((JBCefBrowserBase) browser);
        query.addHandler(payload -> {
            ApplicationManager.getApplication().invokeLater(() -> {
                if (!disposed) {
                    onEvent.accept(payload);
                }
            });
            return null;
        });
        browser.getJBCefClient().addRequestHandler(new WebAssetHandler(() ->
                ApplicationManager.getApplication().invokeLater(() -> {
                    if (!disposed) {
                        browser.loadURL(WebAssets.INDEX_URL);
                    }
                })),
                browser.getCefBrowser());
        browser.getJBCefClient().addLifeSpanHandler(new WebAssetHandler.Popups(), browser.getCefBrowser());
        browser.getJBCefClient().addLoadHandler(new CefLoadHandlerAdapter() {
            @Override
            public void onLoadEnd(CefBrowser cefBrowser, CefFrame frame, int httpStatusCode) {
                if (!frame.isMain() || disposed) {
                    return;
                }
                String bridge = "window.behavioralSend = function(msg) { " + query.inject("msg") + " };";
                cefBrowser.executeJavaScript(bridge, cefBrowser.getURL(), 0);
                ApplicationManager.getApplication().invokeLater(() -> {
                    if (!disposed) {
                        loaded = true;
                        if (pendingStateJson != null) {
                            push(pendingStateJson);
                        }
                    }
                });
            }
        }, browser.getCefBrowser());
        browser.loadURL(WebAssets.INDEX_URL);
        Disposer.register(this, query);
        Disposer.register(this, browser);
    }

    JComponent component() {
        return browser.getComponent();
    }

    void render(String stateJson) {
        if (disposed) {
            return;
        }
        pendingStateJson = stateJson;
        if (loaded) {
            push(stateJson);
        }
    }

    private void push(String stateJson) {
        if (disposed) {
            return;
        }
        browser.getCefBrowser().executeJavaScript(
                "if (window.behavioralRender) { window.behavioralRender(" + stateJson + "); }",
                browser.getCefBrowser().getURL(), 0);
    }

    @Override
    public void dispose() {
        disposed = true;
    }
}
