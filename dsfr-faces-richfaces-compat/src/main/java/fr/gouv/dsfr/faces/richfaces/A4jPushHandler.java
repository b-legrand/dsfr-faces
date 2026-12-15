package fr.gouv.dsfr.faces.richfaces;

import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIWebsocket;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.facelets.ComponentConfig;
import jakarta.faces.view.facelets.ComponentHandler;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.TagAttribute;

/**
 * Tag handler of {@code a4j:push}: adds the standard websocket ({@code UIWebsocket}, as {@code f:websocket})
 * as a child when the view is built, so that the Faces implementation registers its channel as usual.
 */
public class A4jPushHandler extends ComponentHandler {

    /** Standard renderer type of f:websocket. */
    static final String WEBSOCKET_RENDERER_TYPE = "jakarta.faces.Websocket";
    /** Attribute read by the MyFaces websocket renderer. */
    static final String MYFACES_INIT_ID = "org.apache.myfaces.push._WebsocketInitComponentId";

    public A4jPushHandler(ComponentConfig config) {
        super(config);
    }

    @Override
    public void onComponentCreated(FaceletContext ctx, UIComponent c, UIComponent parent) {
        TagAttribute address = getAttribute("address");
        String channel = address == null ? null : address.getValue(ctx);
        if (channel == null || channel.isBlank()) {
            throw new IllegalArgumentException(tag + " : attribut address obligatoire");
        }
        FacesContext context = ctx.getFacesContext();
        // with the standard renderer type, as f:websocket (its @ListenerFor register the channel)
        UIWebsocket websocket = (UIWebsocket) context.getApplication()
                .createComponent(context, UIWebsocket.COMPONENT_TYPE, WEBSOCKET_RENDERER_TYPE);
        websocket.setId(c.getId() + "_ws");
        websocket.setChannel(channel(channel));
        TagAttribute scope = getAttribute("scope");
        String scopeValue = scope == null ? null : scope.getValue(ctx);
        if (scopeValue != null && !scopeValue.isBlank()) {
            websocket.setScope(scopeValue.trim());
        }
        // MyFaces: id of its script component, set by its f:websocket tag handler (ignored by Mojarra)
        websocket.getAttributes().put(MYFACES_INIT_ID, context.getViewRoot().createUniqueId() + "_wsinit");
        c.getChildren().add(websocket);
    }

    /** Faces channel name: letters, digits, '-', '_' and '.' only. */
    static String channel(String address) {
        return address.trim().replaceAll("[^A-Za-z0-9_.-]", "_");
    }
}
