package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrEventSource;
import fr.gouv.dsfr.faces.event.ItemChangeEvent;
import fr.gouv.dsfr.faces.util.Components;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIParameter;
import jakarta.faces.component.behavior.ClientBehavior;
import jakarta.faces.component.behavior.ClientBehaviorContext;
import jakarta.faces.component.behavior.ClientBehaviorHint;
import jakarta.faces.component.behavior.ClientBehaviorHolder;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.Renderer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Helpers shared by all DSFR renderers.
 * <p>
 * Convention: only the element that should receive Faces pass-through attributes
 * ({@code xmlns:p="jakarta.faces.passthrough"}) is started with the component as second argument of
 * {@link ResponseWriter#startElement}; every other element is started with {@code null}. Both Mojarra
 * and MyFaces write pass-through attributes on elements started with their component.
 */
public abstract class DsfrRendererBase extends Renderer {

    @Override
    public boolean getRendersChildren() {
        return true;
    }

    @Override
    public void encodeChildren(FacesContext context, UIComponent component) throws IOException {
        // children (f:param, ...) are not rendered
    }

    /** Joins non-blank CSS classes. */
    protected static String classes(String... parts) {
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part != null && !part.isBlank()) {
                if (!sb.isEmpty()) {
                    sb.append(' ');
                }
                sb.append(part.trim());
            }
        }
        return sb.toString();
    }

    /** Writes an attribute only when it has a non-empty value. */
    protected static void attr(ResponseWriter w, String name, Object value) throws IOException {
        if (value != null && !"".equals(value)) {
            w.writeAttribute(name, value, null);
        }
    }

    protected static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    /**
     * String attribute or property of a component (evaluated if it is an expression), or {@code null}.
     * Lets components declare no property for simple rendering attributes.
     */
    protected static String str(UIComponent component, String name) {
        Object value = component.getAttributes().get(name);
        return value == null ? null : value.toString();
    }

    /** Boolean attribute or property ({@code true} or {@code "true"}). */
    protected static boolean bool(UIComponent component, String name) {
        Object value = component.getAttributes().get(name);
        return Boolean.TRUE.equals(value) || "true".equals(value);
    }

    /** Heading element name from an attribute (h2..h6, or p), or the default. */
    protected static String headingTag(UIComponent component, String name, String defaultTag) {
        String tag = str(component, name);
        return tag != null && tag.matches("h[1-6]|p") ? tag : defaultTag;
    }

    /** Renders a facet if present and rendered, otherwise the text; returns false if there was neither. */
    protected static boolean facetOrText(FacesContext context, UIComponent component, String facet, String text)
            throws IOException {
        UIComponent f = component.getFacet(facet);
        if (f != null && f.isRendered()) {
            f.encodeAll(context);
            return true;
        }
        if (text != null) {
            context.getResponseWriter().writeText(text, null);
            return true;
        }
        return false;
    }

    /**
     * Inline handler sending a standard Faces ajax request with the element as source (its id is sent as
     * {@code jakarta.faces.source}), e.g. a pagination link. The component must declare
     * {@code @ResourceDependency(library = "jakarta.faces", name = "faces.js")}.
     */
    protected static String ajaxRequest(String execute, String render) {
        return "faces.ajax.request(this,event,{execute:" + jsString(execute) + ",render:" + jsString(render)
                + "});return false";
    }

    /**
     * True if the element with this id triggered the request: the source of an ajax request, or, for a full
     * request only, a submitted button / field named after it. On ajax requests only the source counts:
     * faces.js may send stale fields named after earlier sources.
     */
    protected static boolean isSubmitted(FacesContext context, String elementId) {
        Map<String, String> params = context.getExternalContext().getRequestParameterMap();
        if (context.getPartialViewContext().isAjaxRequest()) {
            return elementId.equals(params.get(ClientBehaviorContext.BEHAVIOR_SOURCE_PARAM_NAME));
        }
        return params.containsKey(elementId);
    }

    // ------------------------------------------------------------------ messages

    /** DSFR modifier for a Faces severity: error, warning or info. */
    protected static String severity(FacesMessage message) {
        FacesMessage.Severity s = message.getSeverity();
        if (s == null || s.compareTo(FacesMessage.SEVERITY_INFO) <= 0) {
            return "info";
        }
        if (s.compareTo(FacesMessage.SEVERITY_WARN) == 0) {
            return "warning";
        }
        return "error";
    }

    protected static boolean hasError(List<FacesMessage> messages) {
        return messages.stream().anyMatch(m -> "error".equals(severity(m)));
    }

    /** Detail if present, otherwise summary. */
    protected static String text(FacesMessage message) {
        return isBlank(message.getDetail()) ? message.getSummary() : message.getDetail();
    }

    /**
     * {@code <div class="fr-messages-group" id=".." aria-live="polite"><p class="fr-message fr-message--error">..</p></div>}
     * <p>
     * Always rendered, even when empty: the live region must exist before its content changes, and the
     * element must exist to be an ajax render target.
     *
     * @param component component receiving pass-through attributes, or {@code null}
     */
    protected static void writeMessagesGroup(ResponseWriter w, UIComponent component, String messagesId,
                                             String styleClass, List<FacesMessage> messages) throws IOException {
        w.startElement("div", component);
        w.writeAttribute("class", classes("fr-messages-group", styleClass), null);
        w.writeAttribute("id", messagesId, null);
        w.writeAttribute("aria-live", "polite", null);
        int i = 0;
        for (FacesMessage message : messages) {
            w.startElement("p", null);
            w.writeAttribute("class", "fr-message fr-message--" + severity(message), null);
            w.writeAttribute("id", messagesId + "-" + i++, null);
            w.writeText(text(message), null);
            w.endElement("p");
            message.rendered();
        }
        w.endElement("div");
    }

    // ------------------------------------------------------------------ client behaviors (f:ajax)

    /**
     * Queues behavior events (e.g. f:ajax listeners) when this component is the source of a behavior request.
     */
    protected static void decodeBehaviors(FacesContext context, UIComponent component) {
        if (!(component instanceof ClientBehaviorHolder holder) || holder.getClientBehaviors().isEmpty()) {
            return;
        }
        Map<String, String> params = context.getExternalContext().getRequestParameterMap();
        String event = params.get(ClientBehaviorContext.BEHAVIOR_EVENT_PARAM_NAME);
        String source = params.get(ClientBehaviorContext.BEHAVIOR_SOURCE_PARAM_NAME);
        if (event == null || !component.getClientId(context).equals(source)) {
            return;
        }
        List<ClientBehavior> behaviors = holder.getClientBehaviors().get(event);
        if (behaviors != null) {
            for (ClientBehavior behavior : behaviors) {
                behavior.decode(context, component);
            }
        }
    }

    /**
     * Writes {@code on<event>} attributes for attached client behaviors.
     *
     * @param sourceId      id of the DOM element sent as {@code jakarta.faces.source}; must exist in the DOM
     *                      and equal the component clientId so that {@code @this} resolves server side
     * @param domEvents     logical event name to DOM event name (e.g. valueChange to change, action to click)
     * @param preventSubmit append {@code return false} when a behavior submits itself (ajax on a submit button)
     */
    protected static void renderBehaviors(FacesContext context, UIComponent component, String sourceId,
                                          Map<String, String> domEvents, boolean preventSubmit) throws IOException {
        renderBehaviors(context, component, sourceId, domEvents, preventSubmit, Map.of());
    }

    /**
     * Same as {@link #renderBehaviors(FacesContext, UIComponent, String, Map, boolean)}, with user scripts
     * (e.g. an {@code onclick} attribute) run before the behaviors. A user script returning {@code false}
     * cancels the behaviors, as with RichFaces ({@code onclick="return confirm('…')"}).
     *
     * @param userScripts DOM event name (click, change...) to user JavaScript
     */
    protected static void renderBehaviors(FacesContext context, UIComponent component, String sourceId,
                                          Map<String, String> domEvents, boolean preventSubmit,
                                          Map<String, String> userScripts) throws IOException {
        Map<String, List<String>> scripts = new LinkedHashMap<>();
        userScripts.forEach((dom, js) -> {
            if (!isBlank(js)) {
                scripts.computeIfAbsent(dom, k -> new ArrayList<>()).add(js);
            }
        });
        Set<String> submitting = new HashSet<>();
        Map<String, List<ClientBehavior>> behaviors = component instanceof ClientBehaviorHolder holder
                ? holder.getClientBehaviors() : Map.of();
        List<ClientBehaviorContext.Parameter> parameters = new ArrayList<>();
        String clientParams = parameters(component, parameters);
        for (Map.Entry<String, List<ClientBehavior>> entry : behaviors.entrySet()) {
            String logical = entry.getKey();
            String dom = domEvents.getOrDefault(logical, logical);
            boolean action = "action".equals(logical);
            ClientBehaviorContext bc = ClientBehaviorContext.createClientBehaviorContext(
                    context, component, logical, sourceId, action ? parameters : Collections.emptyList());
            if (action && clientParams != null) {
                scripts.computeIfAbsent(dom, k -> new ArrayList<>()).add(clientParams);
            }
            for (ClientBehavior behavior : entry.getValue()) {
                String script = behavior.getScript(bc);
                if (!isBlank(script)) {
                    scripts.computeIfAbsent(dom, k -> new ArrayList<>()).add(script);
                    if (behavior.getHints().contains(ClientBehaviorHint.SUBMITTING)) {
                        submitting.add(dom);
                    }
                }
            }
        }
        ResponseWriter w = context.getResponseWriter();
        for (Map.Entry<String, List<String>> entry : scripts.entrySet()) {
            List<String> list = entry.getValue();
            String js = list.size() == 1
                    ? list.get(0)
                    : "faces.util.chain(this,event," + list.stream().map(DsfrRendererBase::jsString)
                            .collect(Collectors.joining(",")) + ")";
            if (preventSubmit && submitting.contains(entry.getKey())) {
                js += ";return false";
            }
            w.writeAttribute("on" + entry.getKey(), js, null);
        }
    }

    /**
     * Scripts of the client behaviors attached to {@code event}, joined, or {@code null}: for events fired by
     * dsfr-faces.js rather than by a DOM attribute (rendered in a data attribute, run with the element as
     * {@code this} and an {@code event} object).
     *
     * @param sourceId id of the element sent as {@code jakarta.faces.source} (the component client id)
     */
    public static String behaviorScript(FacesContext context, UIComponent component, String event, String sourceId) {
        if (!(component instanceof ClientBehaviorHolder holder)) {
            return null;
        }
        List<ClientBehavior> behaviors = holder.getClientBehaviors().get(event);
        if (behaviors == null || behaviors.isEmpty()) {
            return null;
        }
        ClientBehaviorContext bc = ClientBehaviorContext.createClientBehaviorContext(
                context, component, event, sourceId, Collections.emptyList());
        StringBuilder js = new StringBuilder();
        for (ClientBehavior behavior : behaviors) {
            String script = behavior.getScript(bc);
            if (!isBlank(script)) {
                js.append(js.isEmpty() ? "" : ";").append(script);
            }
        }
        return js.isEmpty() ? null : js.toString();
    }

    /**
     * Request parameters of a command's ajax action: its {@code UIParameter} children ({@code f:param},
     * {@code a4j:param}), sent with the request by the Faces implementation.
     * <p>
     * A parameter with the attribute {@code noEscape="true"} (RichFaces {@code a4j:param}) has a JavaScript
     * expression as value, evaluated in the browser on each click: it cannot be a behavior parameter (they are
     * string literals), so it is returned as a script adding it to the form just before the request.
     *
     * @param parameters receives the plain parameters
     * @return the script for the noEscape parameters, or {@code null}
     */
    private static String parameters(UIComponent component, List<ClientBehaviorContext.Parameter> parameters) {
        StringBuilder js = null;
        for (UIComponent child : component.getChildren()) {
            if (!(child instanceof UIParameter param) || param.isDisable() || isBlank(param.getName())) {
                continue;
            }
            Object value = param.getValue();
            if (bool(param, "noEscape")) {
                js = js == null ? new StringBuilder("DsfrFaces.params(this,{") : js.append(',');
                js.append(jsString(param.getName())).append(":(").append(value == null ? "''" : value).append(')');
            } else {
                parameters.add(new ClientBehaviorContext.Parameter(param.getName(), value == null ? "" : value));
            }
        }
        return js == null ? null : js.append("})").toString();
    }

    // ------------------------------------------------------------------ listeners of client-side switches

    /** The child whose name ({@code name} attribute, else id) is {@code name}, or null. */
    protected static UIComponent childNamed(UIComponent parent, String name) {
        if (name == null) {
            return null;
        }
        for (UIComponent child : parent.getChildren()) {
            String childName = str(child, "name");
            if (name.equals(isBlank(childName) ? child.getId() : childName)) {
                return child;
            }
        }
        return null;
    }

    /** Queues an {@link ItemChangeEvent} if the active item changed. */
    protected static void itemChanged(UIComponent panel, String oldName, String newName) {
        if (!Objects.equals(oldName, newName)) {
            DsfrEventSource.queue(panel, new ItemChangeEvent(panel, oldName, childNamed(panel, oldName), newName,
                    childNamed(panel, newName)));
        }
    }

    /**
     * Render ids of the ajax request that notifies the server of a switch done in the browser, or null when
     * not needed: the component has listeners and its {@code switchAttribute} (switchType, toggleType) is
     * not {@code client} (RichFaces default: ajax). The request only decodes the component (see
     * {@code DsfrPartialViewContext}), and renders {@code render} (default: nothing but the ajaxRendered
     * components, such as the messages).
     */
    protected static String notifyRender(FacesContext context, UIComponent component, String switchAttribute,
                                         boolean hasListeners) {
        if (!hasListeners || "client".equals(str(component, switchAttribute))) {
            return null;
        }
        String render = resolveIds(context, component, str(component, "render"));
        return render == null ? "@none" : render;
    }

    /** Script notifying the server of a switch of {@code component}, or null (see {@link #notifyRender}). */
    protected static String notifyScript(FacesContext context, UIComponent component, String switchAttribute,
                                         boolean hasListeners) {
        String render = notifyRender(context, component, switchAttribute, hasListeners);
        return render == null ? null
                : "DsfrFaces.notify(" + jsString(component.getClientId(context)) + "," + jsString(render) + ")";
    }

    /** Ids separated by commas or spaces, resolved as RichFaces does; keywords (@form…) kept. */
    protected static String resolveIds(FacesContext context, UIComponent from, String ids) {
        if (isBlank(ids)) {
            return null;
        }
        List<String> result = new ArrayList<>();
        for (String id : ids.trim().split("[\\s,]+")) {
            if (id.startsWith("@")) {
                result.add(id);
            } else if (!id.isEmpty()) {
                UIComponent found = Components.find(context, from, id);
                result.add(found == null ? id : found.getClientId(context));
            }
        }
        return String.join(" ", result);
    }

    /** Single-quoted JavaScript string literal. */
    protected static String jsString(String s) {
        return "'" + s.replace("\\", "\\\\").replace("'", "\\'").replace("\n", "\\n").replace("\r", "") + "'";
    }
}
