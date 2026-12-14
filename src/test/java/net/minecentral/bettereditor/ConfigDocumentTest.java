package net.minecentral.bettereditor;
import com.google.gson.*;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.yaml.snakeyaml.nodes.Node;
public class ConfigDocumentTest {
    @Test public void singleLetterCoordinatesAreStringsAsOnTheServer() {
        JsonObject schema=new JsonParser().parse("{\"type\":\"object\",\"properties\":{\"y\":{\"type\":\"number\"},\"name\":{\"type\":\"string\"},\"flag\":{\"type\":\"boolean\"}}}").getAsJsonObject();
        ConfigDocument.check("y: 70\nname: n\nflag: yes\n",schema);
    }
    @Test public void rejectsDuplicateKeysAliasesAndObjectTags() {
        for(String text:Arrays.asList("a: 1\na: 2\n", "a: &x 1\nb: *x\n", "a: !!java.lang.String test\n", "a: 1\n---\nb: 2\n")) {
            try {ConfigDocument.parse(text);fail("Accepted unsupported YAML");}catch(RuntimeException expected) { }
        }
    }
    @Test public void preservesUnknownTypesNullsAndLiteralDottedKeys() {
        JsonObject schema=new JsonParser().parse("{\"properties\":{\"known\":{\"type\":\"number\"}}}").getAsJsonObject();
        Node before=ConfigDocument.parse("known: 0\ncustom.key: '004'\nblank:\n");
        Node edited=ConfigDocument.parse("known: 3\ncustom.key: '004'\nblank: null\n");
        assertEquals(ConfigDocument.unknown(before,schema),ConfigDocument.unknown(edited,schema));
        assertNotEquals(ConfigDocument.unknown(before,schema),ConfigDocument.unknown(ConfigDocument.parse("known: 3\ncustom.key: 4\n"),schema));
    }
    @Test public void packagedCatalogDefaultsPassBothValidators() throws Exception {
        try(InputStream in=getClass().getResourceAsStream("/META-INF/bettereditor.editors.json")) {
            assertNotNull(in);
            JsonObject catalog=new JsonParser().parse(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();
            for(JsonElement editor:catalog.getAsJsonArray("editors")) for(JsonElement version:editor.getAsJsonObject().getAsJsonArray("profiles")) {
                JsonObject profile=version.getAsJsonObject();String defaults=profile.get("defaults").getAsString();
                CatalogFile.validate(editor.getAsJsonObject(),profile,defaults);
            }
        }
    }
    @Test public void unknownCanonicalValuesCannotCollideThroughMapFormatting() {
        JsonObject schema=new JsonObject();
        assertNotEquals(ConfigDocument.unknown(ConfigDocument.parse("x: {a: 'b, c=d'}"),schema),ConfigDocument.unknown(ConfigDocument.parse("x: {a: b, c: d}"),schema));
    }
}
