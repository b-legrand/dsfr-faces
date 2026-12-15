package fr.gouv.dsfr.faces.richfaces;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.application.ResourceDependency;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;
import jakarta.faces.component.behavior.ClientBehaviorHolder;

import java.util.Collection;
import java.util.List;

/**
 * {@code <a4j:push address="news" ondataavailable="…event.rf.data…"><a4j:ajax event="dataavailable" render="x"/></a4j:push>}:
 * receives the messages pushed by the server, over the standard Faces websocket ({@code f:websocket}, child
 * created by {@link A4jPushHandler}): channel = {@code address} (characters other than letters, digits,
 * {@code -}, {@code _} and {@code .} replaced by {@code _}, e.g. {@code sub@topic} becomes {@code sub_topic}),
 * application scope by default ({@code scope}, a dsfr-faces extension: {@code session} or {@code view}, as
 * {@code f:websocket}). The server sends with {@code @Inject @Push(channel = "news") PushContext} (Faces API),
 * instead of the RichFaces {@code TopicsContext}. Needs the context parameter
 * {@code jakarta.faces.ENABLE_WEBSOCKET_ENDPOINT=true}.
 * <p>
 * Each message runs {@code ondataavailable} ({@code event.rf.data}: the message) then the
 * {@code dataavailable} behaviors (default event); {@code onsubscribed}: connection open, {@code onerror}:
 * connection error.
 */
@FacesComponent(A4jPush.COMPONENT_TYPE)
@ResourceDependency(library = "jakarta.faces", name = "faces.js")
public class A4jPush extends UIComponentBase implements ClientBehaviorHolder {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.richfaces.Push";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.richfaces.Push";

    private static final Collection<String> EVENT_NAMES = List.of("dataavailable", "subscribed", "error");

    public A4jPush() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }

    @Override
    public Collection<String> getEventNames() {
        return EVENT_NAMES;
    }

    @Override
    public String getDefaultEventName() {
        return "dataavailable";
    }
}
