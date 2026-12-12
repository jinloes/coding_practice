package com.jinloes.behavioral_plugin.ui;

import com.intellij.openapi.diagnostic.Logger;
import com.jinloes.behavioral_plugin.web.WebAssets;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.callback.CefCallback;
import org.cef.handler.CefLifeSpanHandlerAdapter;
import org.cef.handler.CefRequestHandlerAdapter;
import org.cef.handler.CefResourceHandler;
import org.cef.handler.CefResourceHandlerAdapter;
import org.cef.handler.CefResourceRequestHandler;
import org.cef.handler.CefResourceRequestHandlerAdapter;
import org.cef.misc.BoolRef;
import org.cef.misc.IntRef;
import org.cef.misc.StringRef;
import org.cef.network.CefRequest;
import org.cef.network.CefResponse;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

/**
 * Serves bundled assets on {@link WebAssets#ORIGIN} and blocks every off-origin request or popup.
 */
final class WebAssetHandler extends CefRequestHandlerAdapter {
    private static final Logger LOG = Logger.getInstance(WebAssetHandler.class);
    private final Runnable onRendererTerminated;

    WebAssetHandler(Runnable onRendererTerminated) {
        this.onRendererTerminated = onRendererTerminated;
    }

    @Override
    public void onRenderProcessTerminated(CefBrowser browser, TerminationStatus status,
                                          int errorCode, String errorString) {
        LOG.warn("Behavioral Practice JCEF renderer terminated (" + status + "); reloading.");
        onRendererTerminated.run();
    }

    @Override
    public boolean onBeforeBrowse(CefBrowser browser, CefFrame frame, CefRequest request,
                                  boolean userGesture, boolean isRedirect) {
        return !WebAssets.isOwnOrigin(request.getURL());
    }

    @Override
    public CefResourceRequestHandler getResourceRequestHandler(CefBrowser browser, CefFrame frame, CefRequest request,
                                                               boolean isNavigation, boolean isDownload,
                                                               String requestInitiator, BoolRef disableDefault) {
        disableDefault.set(true);
        Optional<WebAssets.Asset> asset = WebAssets.resolve(request.getURL());
        return new CefResourceRequestHandlerAdapter() {
            @Override
            public CefResourceHandler getResourceHandler(CefBrowser cef, CefFrame cefFrame, CefRequest cefRequest) {
                return asset.<CefResourceHandler>map(AssetResource::new).orElseGet(Blocked::new);
            }
        };
    }

    static final class Popups extends CefLifeSpanHandlerAdapter {
        @Override
        public boolean onBeforePopup(CefBrowser browser, CefFrame frame, String targetUrl, String targetFrameName) {
            return true;
        }
    }

    private static final class Blocked extends CefResourceHandlerAdapter {
        @Override
        public boolean processRequest(CefRequest request, CefCallback callback) {
            return false;
        }
    }

    private static final class AssetResource extends CefResourceHandlerAdapter {
        private final WebAssets.Asset asset;
        private InputStream input;

        AssetResource(WebAssets.Asset asset) {
            this.asset = asset;
        }

        @Override
        public boolean processRequest(CefRequest request, CefCallback callback) {
            input = WebAssetHandler.class.getResourceAsStream(asset.resourcePath());
            if (input == null) {
                return false;
            }
            callback.Continue();
            return true;
        }

        @Override
        public void getResponseHeaders(CefResponse response, IntRef responseLength, StringRef redirectUrl) {
            response.setStatus(200);
            response.setStatusText("OK");
            response.setMimeType(asset.mimeType());
            response.setHeaderByName("Cache-Control", "no-store", true);
            responseLength.set(-1);
        }

        @Override
        public boolean readResponse(byte[] dataOut, int bytesToRead, IntRef bytesRead, CefCallback callback) {
            try {
                int count = input.read(dataOut, 0, bytesToRead);
                if (count <= 0) {
                    bytesRead.set(0);
                    close();
                    return false;
                }
                bytesRead.set(count);
                return true;
            } catch (IOException exception) {
                bytesRead.set(-2);
                close();
                return false;
            }
        }

        @Override
        public void cancel() {
            close();
        }

        private void close() {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException ignored) {
                    // Nothing else to release.
                }
                input = null;
            }
        }
    }
}
