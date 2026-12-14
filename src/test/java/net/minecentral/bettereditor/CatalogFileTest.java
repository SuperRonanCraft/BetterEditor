package net.minecentral.bettereditor;
import com.google.gson.*;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
public class CatalogFileTest {
    @Test public void validatesEveryBundledDefaultAndBuildsGroupedLinks() throws Exception {
        JsonObject catalog=new JsonParser().parse(new String(Files.readAllBytes(Paths.get("dist/bettereditor.editors.json")),StandardCharsets.UTF_8)).getAsJsonObject();
        for(JsonElement element:catalog.getAsJsonArray("editors")) {
            JsonObject editor=element.getAsJsonObject();
            CatalogFile.resolve(Paths.get("plugins/Essentials"),editor.get("configFile").getAsString());
            for(JsonElement p:editor.getAsJsonArray("profiles")) CatalogFile.validate(editor,p.getAsJsonObject(),p.getAsJsonObject().get("defaults").getAsString());
            if(editor.get("slug").getAsString().equals("essentialsx-kits"))assertEquals("/plugins/bettereditor/editor/essentialsx?file=kits&",CatalogFile.href(editor));
        }
    }
    @Test public void rejectsPathsOutsideTheCatalogFileContract() throws Exception {
        for(String name:new String[]{"../config.yml","/etc/passwd","messages/../../config.yml","config.jar"}) {
            try {CatalogFile.resolve(Paths.get("plugins/Essentials"),name);fail(name);}catch(java.io.IOException expected){}
        }
    }
}
