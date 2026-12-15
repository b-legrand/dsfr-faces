package fr.gouv.dsfr.showcase;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.push.Push;
import jakarta.faces.push.PushContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Server side of the a4j:push of richfaces/medias.xhtml: RichFaces TopicsContext replaced by the Faces
 * PushContext of the channel (the address of the a4j:push).
 */
@Named
@ApplicationScoped
public class PushDemo {

    private final AtomicInteger counter = new AtomicInteger();
    private volatile String last = "";

    @Inject
    @Push(channel = "dsfrNews")
    private PushContext news;

    public void publish() {
        last = "Message n° " + counter.incrementAndGet();
        news.send(last);
    }

    public String getLast() {
        return last;
    }
}
