package net.minecentral.bettereditor;
import com.google.gson.JsonObject;
import com.ronanplugins.bettersync.editor.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Properties;
import org.yaml.snakeyaml.nodes.Node;

/** Only bundled catalog paths can address files inside the target plugin folder. */
final class CatalogFile {
    static Path resolve(Path root, String filename) throws IOException {
        if (!filename.matches("(?:[A-Za-z0-9_-]+/)*[A-Za-z0-9_-]+\\.(?:yml|yaml|txt|properties)")) throw new IOException("Invalid catalog filename");
        Path base=root.toAbsolutePath().normalize(), result=base.resolve(filename).normalize();
        if (!result.startsWith(base)) throw new IOException("Target outside plugin folder");
        for(Path path=result;path!=null;path=path.getParent()) if(Files.isSymbolicLink(path)) throw new IOException("Symlink target not supported");
        return result;
    }
    static Node validate(JsonObject editor, JsonObject profile, String content) throws Exception {
        if(content.getBytes(StandardCharsets.UTF_8).length>EditorFiles.MAX_BYTES || content.indexOf('\0')>=0)throw new IOException("Invalid configuration size or text");
        String format=editor.has("format")?editor.get("format").getAsString():"yaml";
        if(format.equals("yaml")) { ConfigDocument.check(content,profile.getAsJsonObject("schema"));return ConfigDocument.parse(content); }
        if(format.equals("properties"))new Properties().load(new StringReader(content));
        else if(!format.equals("text"))throw new IOException("Unsupported file format");
        return null;
    }
    static String href(JsonObject editor) {
        return "/plugins/bettereditor/editor/"+(editor.has("parent")?editor.get("parent").getAsString():editor.get("slug").getAsString())+"?"+(editor.has("fileSlug")?"file="+editor.get("fileSlug").getAsString()+"&":"");
    }
}
