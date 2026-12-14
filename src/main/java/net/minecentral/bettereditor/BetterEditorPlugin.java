package net.minecentral.bettereditor;
import com.google.gson.*;
import com.ronanplugins.bettersync.editor.*;
import net.md_5.bungee.api.chat.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.yaml.snakeyaml.nodes.Node;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public final class BetterEditorPlugin extends JavaPlugin {
    private final List<JsonObject> editors=new ArrayList<>();
    private final AtomicBoolean applying=new AtomicBoolean();
    private ExecutorService worker;
    private volatile boolean stopped;
    private String website;
    @Override public void onEnable() {
        saveDefaultConfig(); website=getConfig().getString("website", "https://www.minecentral.net").replaceAll("/+$", "");
        try(InputStream input=getResource("META-INF/bettereditor.editors.json")) {
            if(input==null) throw new IOException("Missing editor catalog; run npm run build before packaging");
            JsonObject catalog=new JsonParser().parse(new InputStreamReader(input,StandardCharsets.UTF_8)).getAsJsonObject();
            if(catalog.get("format").getAsInt()!=1 || !catalog.getAsJsonObject("owner").get("id").getAsString().equals("bettereditor")) throw new IOException("Invalid catalog");
            for(JsonElement entry:catalog.getAsJsonArray("editors")) editors.add(entry.getAsJsonObject());
            worker=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"BetterEditor-http");t.setDaemon(true);return t;});
        } catch(Exception error) { getLogger().severe("Cannot load BetterEditor catalog: "+error.getClass().getSimpleName()); getServer().getPluginManager().disablePlugin(this); }
    }
    @Override public void onDisable() { stopped=true; if(worker!=null) worker.shutdownNow(); }
    private boolean allowed(CommandSender sender,JsonObject editor) {
        return (sender instanceof Player || sender instanceof ConsoleCommandSender) &&
            (sender.isOp() || sender.hasPermission("bettereditor.*") || sender.hasPermission(editor.get("permission").getAsString()));
    }
    private Plugin target(JsonObject editor) {
        Plugin target=getServer().getPluginManager().getPlugin(editor.get("targetPlugin").getAsString());
        if(target==null || !target.isEnabled()) throw new IllegalArgumentException("The target plugin is not installed or enabled.");
        return target;
    }
    private JsonObject profile(JsonObject editor,Plugin target) {
        for(JsonElement item:editor.getAsJsonArray("profiles")) for(JsonElement version:item.getAsJsonObject().getAsJsonArray("targetVersions"))
            if(version.getAsString().equals(target.getDescription().getVersion())) return item.getAsJsonObject();
        throw new IllegalArgumentException("This target plugin version is not supported by the installed editor catalog.");
    }
    private CommandSender recipient(UUID player) { return player==null?getServer().getConsoleSender():getServer().getPlayer(player); }
    private void main(Runnable action) { if(!stopped) getServer().getScheduler().runTask(this,()->{if(!stopped)action.run();}); }
    private void message(UUID player,String message) { main(()->{CommandSender sender=recipient(player);if(sender!=null)sender.sendMessage(message);}); }
    @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args) {
        if(stopped || worker==null) return true;
        String entered="/bettereditor"+(args.length==0?"":" "+String.join(" ",args));
        for(JsonObject editor:editors) {
            JsonObject commands=editor.getAsJsonObject("commands");
            String open=commands.get("open").getAsString(), sync=commands.get("sync").getAsString().replace("{token}","");
            boolean upload=entered.equalsIgnoreCase(open), redeem=entered.startsWith(sync);
            if(!upload && !redeem) continue;
            if(!allowed(sender,editor)) {sender.sendMessage("You do not have permission for this editor.");return true;}
            try {
                Plugin target=target(editor); JsonObject profile=profile(editor,target);
                if(!profile.get("yamlVersion").getAsString().equals("1.1")) throw new IllegalArgumentException("Unsupported YAML dialect in companion catalog.");
                String token=redeem?entered.substring(sync.length()):null;
                if(redeem && !token.matches("[A-Za-z0-9_-]{8}")) throw new IllegalArgumentException("Copy a valid sync command from the editor.");
                if(upload) upload(sender,editor,profile,target); else redeem(sender,editor,profile,target,token);
            } catch(Exception error) {sender.sendMessage("BetterEditor: "+error.getMessage());}
            return true;
        }
        sender.sendMessage("Available editors:");
        for(JsonObject editor:editors) if(allowed(sender,editor)) sender.sendMessage(editor.getAsJsonObject("commands").get("open").getAsString());
        return true;
    }
    private void upload(CommandSender sender,JsonObject editor,JsonObject profile,Plugin target) throws Exception {
        final UUID player=sender instanceof Player?((Player)sender).getUniqueId():null;
        String filename=editor.get("configFile").getAsString();
        Path file=CatalogFile.resolve(target.getDataFolder().toPath(),filename);
        String content=java.nio.file.Files.exists(file)?new String(EditorFiles.read(file),StandardCharsets.UTF_8):profile.get("defaults").getAsString();
        CatalogFile.validate(editor,profile,content);
        EditorSchema schema=new EditorSchema(profile.getAsJsonObject("schema").toString());
        JsonObject body=new JsonObject();body.addProperty("protocol",4);body.addProperty("plugin",schema.id());body.addProperty("schemaVersion",schema.schemaVersion());body.addProperty("version",target.getDescription().getVersion());body.addProperty("configFile",filename);body.addProperty("content",content);
        JsonArray worlds=new JsonArray();for(World world:getServer().getWorlds())worlds.add(new JsonPrimitive(world.getName()));body.add("worlds",worlds);
        sender.sendMessage("Uploading "+filename+" to a temporary private editor session…");
        worker.execute(()->{
            try {
                JsonObject response=new EditorHttp(website,schema.id(),schema.schemaVersion()).request("POST","/api/editor/tokens",body,null);
                String token=response.get("token").getAsString(); if(!token.matches("[A-Za-z0-9_-]{8}"))throw new IOException("Invalid editor response");
                String url=website+CatalogFile.href(editor)+"token="+token;
                main(()->{CommandSender who=recipient(player);if(who==null||!allowed(who,editor))return;
                    who.sendMessage("Private editor link expires in 24 hours. Save online, then run the sync command. Do not share the link.");
                    if(who instanceof Player){TextComponent link=new TextComponent("Open "+editor.get("name").getAsString()+" editor");link.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL,url));((Player)who).spigot().sendMessage(link);}else who.sendMessage(url);
                });
            } catch(Exception error){message(player,"Editor upload failed ("+error.getClass().getSimpleName()+"). Check website availability.");}
        });
    }
    private void redeem(CommandSender sender,JsonObject editor,JsonObject profile,Plugin target,String token) throws Exception {
        final Path file=CatalogFile.resolve(target.getDataFolder().toPath(),editor.get("configFile").getAsString());
        if(!applying.compareAndSet(false,true)){sender.sendMessage("An editor apply is already in progress.");return;}
        final UUID player=sender instanceof Player?((Player)sender).getUniqueId():null;
        final String version=target.getDescription().getVersion();
        final JsonObject definition=profile.getAsJsonObject("schema");
        final EditorSchema schema=new EditorSchema(definition.toString());
        sender.sendMessage("Downloading saved configuration…");
        worker.execute(()->{
            try {
                JsonObject response=new EditorHttp(website,schema.id(),schema.schemaVersion()).request("GET","/api/editor/sync",null,token);
                if(!response.get("configFile").getAsString().equals(editor.get("configFile").getAsString()) || !response.get("schemaVersion").getAsString().equals(schema.schemaVersion()))throw new IOException("Target mismatch");
                String original=response.get("original").getAsString(), edited=response.get("content").getAsString();
                Node before=CatalogFile.validate(editor,profile,original), after=CatalogFile.validate(editor,profile,edited);
                if(before!=null && !ConfigDocument.unknown(before,definition).equals(ConfigDocument.unknown(after,definition)))throw new IOException("Unknown settings were modified");
                long expires=response.get("expiresAt").getAsLong();
                main(()->{
                    try {
                        CommandSender who=recipient(player);
                        if(who==null || !allowed(who,editor) || System.currentTimeMillis()>=expires)throw new IOException("Apply permission or token expired");
                        Plugin current=target(editor);
                        if(current!=target || !version.equals(current.getDescription().getVersion()))throw new IOException("Target changed");
                        CatalogFile.resolve(current.getDataFolder().toPath(),editor.get("configFile").getAsString());
                        Path[] backups=TargetConfigFiles.save(file,getDataFolder().toPath().resolve("backups").resolve(editor.get("slug").getAsString()),edited.getBytes(StandardCharsets.UTF_8));
                        who.sendMessage(backups.length==0?"Configuration created. No previous file existed to back up.":"Configuration saved. Backups: "+backups[0]+" and "+backups[1]);
                        suggest(who,profile,after,backups.length==0?null:backups[0]);
                    } catch(Exception error){message(player,"Apply failed ("+error.getClass().getSimpleName()+"). Any completed backups were retained. Save online again for a new command.");}
                    finally{applying.set(false);}
                });
            } catch(Exception error){applying.set(false);message(player,"Sync failed ("+error.getClass().getSimpleName()+"). Save online again for a new command.");}
        });
    }
    private void suggest(CommandSender sender,JsonObject profile,Node edited,Path backup) {
        JsonObject activation=profile.getAsJsonObject("activation");boolean restart=activation.get("kind").getAsString().equals("restart-required");
        try {
            if(edited!=null && backup!=null && activation.getAsJsonArray("restartRequiredPaths").size()>0) {
            Node previous=ConfigDocument.parse(new String(EditorFiles.read(backup),StandardCharsets.UTF_8));
            for(JsonElement path:activation.getAsJsonArray("restartRequiredPaths")) if(!ConfigDocument.canonical(ConfigDocument.at(previous,path.getAsJsonArray())).equals(ConfigDocument.canonical(ConfigDocument.at(edited,path.getAsJsonArray()))))restart=true;
            }
        }catch(Exception ignored){restart=true;}
        if(restart){sender.sendMessage("Restart the server yourself to activate these changes.");return;}
        String reload=activation.get("command").getAsString(); sender.sendMessage("To activate changes, run "+reload+" yourself. BetterEditor has not reloaded the plugin.");
        if(sender instanceof Player){TextComponent suggestion=new TextComponent("Suggest "+reload);suggestion.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND,reload));((Player)sender).spigot().sendMessage(suggestion);}
    }
}
