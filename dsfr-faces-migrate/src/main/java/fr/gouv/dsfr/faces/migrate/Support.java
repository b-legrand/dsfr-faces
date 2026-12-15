package fr.gouv.dsfr.faces.migrate;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * What dsfr-faces-richfaces-compat supports, read from its taglibs ({@code rich.taglib.xml},
 * {@code a4j.taglib.xml}), copied into this jar at build time: they are the single source of truth.
 */
final class Support {

    static final String RICH = "http://richfaces.org/rich";
    static final String A4J = "http://richfaces.org/a4j";

    /** Handled by Facelets for every component tag, declared or not. */
    private static final Set<String> COMPONENT_ATTRIBUTES = Set.of("id", "binding", "rendered");

    /** Methods of RichFaces.component(id) / #{rich:component('id')} provided by richfaces.js. */
    static final Set<String> COMPONENT_METHODS = Set.of("show", "hide", "switchToItem", "switchPanel",
            "setValue", "getValue", "enable", "disable", "isEnabled", "add", "addAll", "remove", "removeAll", "up",
            "down", "upTop", "downBottom");

    /** RichFaces.* JavaScript API provided by richfaces.js. */
    static final Set<String> RICHFACES_API = Set.of("component", "$");

    /** uri -> tag -> declared attributes */
    private final Map<String, Map<String, Set<String>>> tags = new HashMap<>();
    /** uri -> tags with a component (not only a handler) */
    private final Map<String, Set<String>> componentTags = new HashMap<>();
    /** uri -> EL functions */
    private final Map<String, Set<String>> functions = new HashMap<>();

    static Support load() {
        Support support = new Support();
        support.read(RICH, "rich.taglib.xml");
        support.read(A4J, "a4j.taglib.xml");
        return support;
    }

    private void read(String uri, String resource) {
        Map<String, Set<String>> byTag = tags.computeIfAbsent(uri, u -> new HashMap<>());
        Set<String> components = componentTags.computeIfAbsent(uri, u -> new HashSet<>());
        Set<String> names = functions.computeIfAbsent(uri, u -> new HashSet<>());
        try (InputStream in = Support.class.getResourceAsStream("support/" + resource)) {
            if (in == null) {
                throw new IllegalStateException("support/" + resource + " absent du jar");
            }
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            org.w3c.dom.Document doc = factory.newDocumentBuilder().parse(in);
            NodeList tagNodes = doc.getElementsByTagNameNS("*", "tag");
            for (int i = 0; i < tagNodes.getLength(); i++) {
                Element tag = (Element) tagNodes.item(i);
                String name = text(tag, "tag-name");
                Set<String> attributes = new HashSet<>();
                for (Node child = tag.getFirstChild(); child != null; child = child.getNextSibling()) {
                    if (child instanceof Element e && "attribute".equals(e.getLocalName())) {
                        attributes.add(text(e, "name"));
                    }
                }
                byTag.put(name, attributes);
                if (tag.getElementsByTagNameNS("*", "component").getLength() > 0) {
                    components.add(name);
                }
            }
            NodeList functionNodes = doc.getElementsByTagNameNS("*", "function");
            for (int i = 0; i < functionNodes.getLength(); i++) {
                names.add(text((Element) functionNodes.item(i), "function-name"));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (Exception e) {
            throw new IllegalStateException("support/" + resource + " illisible", e);
        }
    }

    private static String text(Element parent, String child) {
        NodeList list = parent.getElementsByTagNameNS("*", child);
        return list.getLength() == 0 ? "" : list.item(0).getTextContent().trim();
    }

    static boolean isRichFacesUri(String uri) {
        return RICH.equals(uri) || A4J.equals(uri);
    }

    /** Other RichFaces / Ajax4jsf libraries (sandbox, RichFaces 3.x a4j URI…). */
    static boolean isOtherRichFacesUri(String uri) {
        if (uri == null || isRichFacesUri(uri)) {
            return false;
        }
        String lower = uri.toLowerCase(java.util.Locale.ROOT);
        if (lower.contains("/jsf/composite/")) {
            return false; // composite components of the application
        }
        return lower.matches("https?://richfaces\\.org/.*") || lower.contains("ajax4jsf");
    }

    static String prefixOf(String uri) {
        return A4J.equals(uri) ? "a4j" : "rich";
    }

    boolean hasTag(String uri, String tag) {
        return tags.getOrDefault(uri, Map.of()).containsKey(tag);
    }

    boolean hasAttribute(String uri, String tag, String attribute) {
        Set<String> declared = tags.getOrDefault(uri, Map.of()).getOrDefault(tag, Collections.emptySet());
        return declared.contains(attribute)
                || COMPONENT_ATTRIBUTES.contains(attribute) && componentTags.get(uri).contains(tag);
    }

    boolean hasFunction(String uri, String function) {
        return functions.getOrDefault(uri, Set.of()).contains(function);
    }
}
