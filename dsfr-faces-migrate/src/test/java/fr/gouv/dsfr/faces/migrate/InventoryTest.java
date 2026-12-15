package fr.gouv.dsfr.faces.migrate;

import fr.gouv.dsfr.faces.migrate.Inventory.Category;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryTest {

    private static final String PAGE = """
            <html xmlns="http://www.w3.org/1999/xhtml"
                  xmlns:h="http://xmlns.jcp.org/jsf/html"
                  xmlns:rich="http://richfaces.org/rich"
                  xmlns:a4j="http://richfaces.org/a4j">
            <h:body>
                <h:form id="f">
                    <rich:dataTable id="t" value="#{b.rows}" var="r" style="width:100%" rendered="#{b.ok}">
                        <rich:column filterValue="#{b.filter}">#{r.name}</rich:column>
                    </rich:dataTable>
                    <rich:itemChangeListener id="city" value="#{b.city}"/>
                    <rich:modalPanel id="old"/>
                    <!-- <rich:treeSelectionChangeListener id="commented"/> -->
                    <a4j:commandButton value="Ouvrir" onclick="#{rich:component('p')}.show(); return false;"/>
                    <a4j:commandButton value="Trier" onclick="#{rich:component('t')}.sort('name')"/>
                    <h:outputText value="#{rich:clientId('t')} #{rich:isUserInRole('admin')} #{rich:toto('x')}"/>
                    <div class="rf-dt-c" style="color: #{richSkin.generalTextColor}"/>
                    <script>jQuery('#x').hide(); $('.y').show(); RichFaces.ui.PopupPanel.showPopupPanel('p');</script>
                </h:form>
            </h:body>
            </html>
            """;

    @TempDir
    Path dir;

    private Inventory scan() throws IOException {
        Inventory inventory = new Inventory(Support.load());
        inventory.scan(dir);
        return inventory;
    }

    private void write(String name, String content) throws IOException {
        Path file = dir.resolve(name);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content, StandardCharsets.UTF_8);
    }

    @Test
    void sortsTagsIntoSupportedAndUnsupported() throws IOException {
        write("page.xhtml", PAGE);
        Inventory inventory = scan();

        Map<String, Inventory.Finding> supported = inventory.findings(Category.SUPPORTED_TAG);
        assertTrue(supported.containsKey("rich:dataTable"));
        assertTrue(supported.containsKey("rich:column"));
        assertEquals(2, supported.get("a4j:commandButton").locations.size());

        Map<String, Inventory.Finding> unsupported = inventory.findings(Category.TAG);
        assertEquals(java.util.Set.of("rich:itemChangeListener", "rich:modalPanel"), unsupported.keySet(),
                "commented out rich:treeSelectionChangeListener must be ignored");
        assertEquals(10, unsupported.get("rich:itemChangeListener").locations.get(0).line());
        assertEquals("RichFaces 3.3 : rich:popupPanel", unsupported.get("rich:modalPanel").hint);
        assertTrue(inventory.hasBlocking());
    }

    @Test
    void reportsUndeclaredAttributesButNotFaceletsOnes() throws IOException {
        write("page.xhtml", PAGE);
        Map<String, Inventory.Finding> attributes = scan().findings(Category.ATTRIBUTE);
        assertTrue(attributes.containsKey("rich:dataTable style"));
        assertTrue(attributes.containsKey("rich:column filterValue"));
        assertFalse(attributes.containsKey("rich:dataTable rendered"));
        assertFalse(attributes.containsKey("rich:dataTable id"));
    }

    @Test
    void checksElFunctionsAndJavaScript() throws IOException {
        write("page.xhtml", PAGE);
        Inventory inventory = scan();

        assertEquals(java.util.Set.of("rich:component()", "rich:clientId()", "rich:isUserInRole()"),
                inventory.findings(Category.SUPPORTED_FUNCTION).keySet());
        assertEquals(java.util.Set.of("rich:toto()"), inventory.findings(Category.FUNCTION).keySet());
        assertEquals(java.util.Set.of(".sort()"), inventory.findings(Category.JS_METHOD).keySet());
        assertEquals(java.util.Set.of("RichFaces.ui"), inventory.findings(Category.JS_API).keySet());
        assertEquals(java.util.Set.of("jQuery", "$"), inventory.findings(Category.JQUERY).keySet());
        assertTrue(inventory.findings(Category.CSS).containsKey("rf-dt-c"));
        assertTrue(inventory.findings(Category.SKIN).containsKey("richSkin.generalTextColor"));
    }

    @Test
    void recognizesTagsByNamespaceAfterTheSed() throws IOException {
        write("migrated.xhtml", """
                <html xmlns:dsfr="http://richfaces.org/rich" xmlns:a4j="http://richfaces.org/a4j">
                    <dsfr:panel header="P"><dsfr:itemChangeListener value="#{b.v}"/></dsfr:panel>
                    <a4j:outputPanel>#{dsfr:clientId('x')}</a4j:outputPanel>
                </html>
                """);
        Inventory inventory = scan();
        assertTrue(inventory.findings(Category.SUPPORTED_TAG).containsKey("rich:panel"));
        assertTrue(inventory.findings(Category.TAG).containsKey("rich:itemChangeListener"));
        assertTrue(inventory.findings(Category.SUPPORTED_FUNCTION).containsKey("rich:clientId()"));
    }

    @Test
    void reportsOtherRichFacesLibrariesButNotCompositeComponents() throws IOException {
        write("old.xhtml", """
                <html xmlns:a="https://ajax4jsf.dev.java.net/ajax"
                      xmlns:c="http://java.sun.com/jsf/composite/org.richfaces.app"><a:region/><c:box/></html>
                """);
        assertEquals(java.util.Set.of("https://ajax4jsf.dev.java.net/ajax (region)"),
                scan().findings(Category.LIBRARY).keySet());
    }

    @Test
    void prioritizesWhatWouldUnblockPages() throws IOException {
        write("a.xhtml", "<html xmlns:rich=\"http://richfaces.org/rich\"><rich:panelToggleListener/></html>");
        write("b.xhtml", "<html xmlns:rich=\"http://richfaces.org/rich\"><rich:panelToggleListener/><rich:treeToggleListener/></html>");
        write("c.xhtml", "<html xmlns:rich=\"http://richfaces.org/rich\"><rich:panel/></html>");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        scan().print(new PrintStream(out, true, StandardCharsets.UTF_8), false);
        String report = out.toString(StandardCharsets.UTF_8);
        assertTrue(report.contains("3 page(s) utilisent RichFaces : 1 migrable(s) par le sed seul, 2 bloquée(s)."),
                report);
        assertTrue(report.matches("(?s).*rich:panelToggleListener +2 page\\(s\\) \\(1\\).*rich:treeToggleListener +1 page\\(s\\) \\(0\\).*"),
                report);
    }

    @Test
    void reportsJavaConfigurationAndBuild() throws IOException {
        write("src/main/java/a/Bean.java", """
                package a;
                import org.richfaces.component.UIDataTable;
                import org.richfaces.event.*;
                class Bean { org.richfaces.model.Filter<?> filter; }
                """);
        write("src/main/webapp/WEB-INF/web.xml", """
                <web-app>
                  <context-param><param-name>org.richfaces.skin</param-name><param-value>blueSky</param-value></context-param>
                  <context-param><param-name>org.richfaces.resourceOptimization.enabled</param-name><param-value>true</param-value></context-param>
                  <!-- org.richfaces.commented -->
                </web-app>
                """);
        write("pom.xml", """
                <project><dependencies><dependency>
                  <groupId>org.richfaces</groupId><artifactId>richfaces</artifactId>
                </dependency></dependencies></project>
                """);
        write("target/ignored/Generated.java", "import org.richfaces.Ignored;");
        // an application living in org.richfaces.* (like the RichFaces showcase): its classes are not RichFaces
        write("src/main/java/org/richfaces/demo/Model.java", """
                package org.richfaces.demo;
                import org.richfaces.demo.model.Car;
                public class Model { }
                """);
        write("src/main/java/org/richfaces/demo/model/Car.java", "package org.richfaces.demo.model; class Car { }");
        write("src/main/webapp/css/app.css", ".rf-p-hdr { color: red } .rich-table { }");

        Inventory inventory = scan();
        assertEquals(java.util.Set.of("org.richfaces.component.UIDataTable", "org.richfaces.event.*",
                "org.richfaces.model.Filter"), inventory.findings(Category.JAVA).keySet());
        assertEquals(java.util.Set.of("org.richfaces.resourceOptimization.enabled"),
                inventory.findings(Category.CONFIG).keySet());
        assertTrue(inventory.findings(Category.SKIN).containsKey("org.richfaces.skin"));
        assertEquals(java.util.Set.of("org.richfaces:richfaces"), inventory.findings(Category.BUILD).keySet());
        assertEquals(java.util.Set.of("rf-p-hdr", "rich-table"), inventory.findings(Category.CSS).keySet());
    }

    /** The original RichFaces pages of the showcase must be entirely covered by the compatibility layer. */
    @Test
    void showcaseReferencePagesHaveNoBlockingItem() throws IOException {
        Path showcase = Path.of("..", "dsfr-faces-showcase", "src", "main");
        Inventory inventory = new Inventory(Support.load());
        inventory.scan(showcase.resolve("richfaces"));
        inventory.scan(showcase.resolve("richfaces-fields"));
        ByteArrayOutputStream report = new ByteArrayOutputStream();
        inventory.print(new PrintStream(report, true, StandardCharsets.UTF_8), true);
        assertFalse(inventory.hasBlocking(), report.toString(StandardCharsets.UTF_8));
        assertTrue(inventory.errors().isEmpty(), inventory.errors().toString());
        assertTrue(inventory.findings(Category.SUPPORTED_TAG).size() > 20);
    }

    @Test
    void commandLine() throws IOException {
        write("page.xhtml", PAGE);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        int code = Main.run(new String[] {"--inventory", dir.toString()},
                new PrintStream(out, true, StandardCharsets.UTF_8), new PrintStream(err, true, StandardCharsets.UTF_8));
        String report = out.toString(StandardCharsets.UTF_8);
        assertEquals(0, code, err.toString(StandardCharsets.UTF_8));
        assertTrue(report.contains("== BLOQUANT"), report);
        assertTrue(report.contains("rich:itemChangeListener"), report);
        assertTrue(report.contains("1 page(s) utilisent RichFaces : 0 migrable(s) par le sed seul, 1 bloquée(s)."),
                report);
        assertFalse(Files.readString(dir.resolve("page.xhtml")).contains("dsfr:"), "nothing is modified");

        assertEquals(2, Main.run(new String[] {"--inventory"}, new PrintStream(out), new PrintStream(err)));
    }
}
