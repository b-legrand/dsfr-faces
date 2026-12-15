package fr.gouv.dsfr.showcase;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.push.Push;
import jakarta.faces.push.PushContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Server side of the a4j:push of richfaces/medias.xhtml: RichFaces TopicsContext replaced by the Faces
 * PushContext of the channel (the address of the a4j:push). Request scoped: the PushContext of a channel of
 * session scope belongs to the session of the request.
 */
@Named
@RequestScoped
public class PushDemo {

    private static final AtomicInteger COUNTER = new AtomicInteger();
    private static volatile String last = "";

    @Inject
    @Push(channel = "dsfrNews")
    private PushContext news;

    public void publish() {
        last = "Message n° " + COUNTER.incrementAndGet();
        news.send(last);
    }

    public String getLast() {
        return last;
    }
}
