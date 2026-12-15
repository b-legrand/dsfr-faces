package fr.gouv.dsfr.faces.richfaces;

import jakarta.el.MethodExpression;
import jakarta.faces.application.Resource;
import jakarta.faces.application.ResourceHandler;
import jakarta.faces.application.ResourceHandlerWrapper;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Resources of {@code a4j:mediaOutput}: the page rendering stores, in the session, what produces the content
 * (method expression, data, MIME type) under a key, and renders a resource URL (library
 * {@value #LIBRARY}, parameter {@code k}); this handler answers that URL by calling the method. URLs are built
 * from the one of {@code faces.js}, so they follow the mapping of the {@code FacesServlet}. At most
 * {@value #MAX_ENTRIES} contents per session (the oldest are dropped).
 */
public class MediaResources extends ResourceHandlerWrapper {

    static final String LIBRARY = "dsfr-faces-media";
    private static final String SESSION_KEY = MediaResources.class.getName();
    private static final int MAX_ENTRIES = 500;

    /** What produces a content. */
    record Entry(MethodExpression createContent, Object data, String mimeType, boolean cacheable)
            implements Serializable {
    }

    /** Bounded map of the session (insertion order, oldest dropped). */
    static final class Store extends LinkedHashMap<String, Entry> {
        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Entry> eldest) {
            return size() > MAX_ENTRIES;
        }
    }

    public MediaResources(ResourceHandler wrapped) {
        super(wrapped);
    }

    /** Stores the entry and returns its URL (not encoded); same component and data: same key. */
    static String register(FacesContext context, String clientId, Entry entry) {
        String key = key(context.getViewRoot().getViewId() + '|' + clientId + '|' + Objects.hashCode(entry.data()));
        ExternalContext external = context.getExternalContext();
        Map<String, Object> session = external.getSessionMap();
        synchronized (MediaResources.class) {
            Store store = session.get(SESSION_KEY) instanceof Store s ? s : new Store();
            store.remove(key);
            store.put(key, entry);
            session.put(SESSION_KEY, store); // replicated sessions: put again after a change
        }
        Resource script = context.getApplication().getResourceHandler().createResource("faces.js", "jakarta.faces");
        String path = script.getRequestPath();
        int query = path.indexOf('?');
        String base = query < 0 ? path : path.substring(0, query);
        int name = base.lastIndexOf("faces.js");
        return base.substring(0, name) + LIBRARY + base.substring(name + "faces.js".length())
                + "?ln=" + LIBRARY + "&k=" + URLEncoder.encode(key, StandardCharsets.UTF_8);
    }

    private static String key(String text) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash, 0, 12);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public boolean isResourceRequest(FacesContext context) {
        return isMediaRequest(context) || super.isResourceRequest(context);
    }

    @Override
    public void handleResourceRequest(FacesContext context) throws IOException {
        if (!isMediaRequest(context)) {
            super.handleResourceRequest(context);
            return;
        }
        ExternalContext external = context.getExternalContext();
        String key = external.getRequestParameterMap().get("k");
        Map<String, Object> session = external.getSessionMap();
        Entry entry;
        synchronized (MediaResources.class) {
            entry = key != null && session.get(SESSION_KEY) instanceof Store store ? store.get(key) : null;
        }
        if (entry == null) {
            external.setResponseStatus(404);
            context.responseComplete();
            return;
        }
        if (entry.mimeType() != null && !entry.mimeType().isBlank()) {
            external.setResponseContentType(entry.mimeType());
        }
        if (!entry.cacheable()) {
            external.setResponseHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            external.setResponseHeader("Expires", "0");
        }
        OutputStream out = external.getResponseOutputStream();
        entry.createContent().invoke(context.getELContext(), new Object[] {out, entry.data()});
        out.flush();
        context.responseComplete();
    }

    private static boolean isMediaRequest(FacesContext context) {
        ExternalContext external = context.getExternalContext();
        String path = external.getRequestServletPath() + Objects.toString(external.getRequestPathInfo(), "");
        return path.contains(ResourceHandler.RESOURCE_IDENTIFIER + "/" + LIBRARY)
                && LIBRARY.equals(external.getRequestParameterMap().get("ln"));
    }
}
