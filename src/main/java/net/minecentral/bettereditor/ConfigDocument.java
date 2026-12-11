package net.minecentral.bettereditor;
import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.yaml.snakeyaml.*;
import org.yaml.snakeyaml.events.*;
import org.yaml.snakeyaml.nodes.*;

/** Node-only YAML validation; never constructs Bukkit or application objects. */
final class ConfigDocument {
    static Node parse(String text) {
        if (text.getBytes(StandardCharsets.UTF_8).length > 131072) throw new IllegalArgumentException("Config exceeds 128 KiB");
        LoaderOptions options=new LoaderOptions(); options.setCodePointLimit(131072); options.setNestingDepthLimit(32); options.setMaxAliasesForCollections(0); options.setAllowDuplicateKeys(false);
        Yaml yaml=new Yaml(options);
        int documents=0;
        for(Event event:yaml.parse(new StringReader(text))) {
            if(event instanceof AliasEvent || event instanceof NodeEvent && ((NodeEvent)event).getAnchor()!=null) throw new IllegalArgumentException("Aliases and anchors are unsupported");
            if(event instanceof DocumentStartEvent) {
                if(++documents>1) throw new IllegalArgumentException("Only one YAML document is supported");
                DumperOptions.Version v=((DocumentStartEvent)event).getVersion();
                if(v!=null && v!=DumperOptions.Version.V1_1) throw new IllegalArgumentException("Expected YAML 1.1");
            }
        }
        Node node=yaml.compose(new StringReader(text));
        if(!(node instanceof MappingNode)) throw new IllegalArgumentException("Config must be a mapping");
        validate(node,0); return node;
    }
    private static void validate(Node node,int depth) {
        if(node instanceof ScalarNode && node.getTag().equals(Tag.FLOAT) && ((ScalarNode)node).getValue().matches("(?i)[+-]?\\.(inf|nan)")) throw new IllegalArgumentException("Non-finite number");
        if(depth>32) throw new IllegalArgumentException("Config too deep");
        if(node instanceof MappingNode) {
            Set<String> keys=new HashSet<>();
            for(NodeTuple pair:((MappingNode)node).getValue()) {
                if(!(pair.getKeyNode() instanceof ScalarNode) || !pair.getKeyNode().getTag().equals(Tag.STR)) throw new IllegalArgumentException("Use string keys");
                String key=((ScalarNode)pair.getKeyNode()).getValue();
                if(!keys.add(key) || key.equals("==") || key.equals("__proto__") || key.equals("constructor") || key.equals("prototype")) throw new IllegalArgumentException("Duplicate or reserved key");
                validate(pair.getValueNode(),depth+1);
            }
            if(!node.getTag().equals(Tag.MAP)) throw new IllegalArgumentException("Unsupported mapping tag");
        } else if(node instanceof SequenceNode) {
            if(!node.getTag().equals(Tag.SEQ) || ((SequenceNode)node).getValue().size()>1000) throw new IllegalArgumentException("Unsupported list");
            for(Node child:((SequenceNode)node).getValue()) validate(child,depth+1);
        } else if(!(node instanceof ScalarNode) || !Arrays.asList(Tag.STR,Tag.INT,Tag.FLOAT,Tag.BOOL,Tag.NULL).contains(node.getTag())) throw new IllegalArgumentException("Unsupported scalar tag");
    }
    static Node check(String text, JsonObject schema) {
        Node node=parse(text); shape(node,schema); return node;
    }
    private static void shape(Node node,JsonObject schema) {
        if(schema.has("type")) {
            JsonElement declared=schema.get("type");JsonArray types=new JsonArray();
            if(declared.isJsonArray())types=declared.getAsJsonArray();else types.add(declared);
            boolean matches=false;
            for(JsonElement t:types) {
                String type=t.getAsString();Tag tag=node.getTag();
                matches |= type.equals("object")&&node instanceof MappingNode || type.equals("array")&&node instanceof SequenceNode || type.equals("string")&&tag.equals(Tag.STR) || type.equals("null")&&tag.equals(Tag.NULL) || type.equals("boolean")&&tag.equals(Tag.BOOL) || type.equals("number")&&(tag.equals(Tag.INT)||tag.equals(Tag.FLOAT)) || type.equals("integer")&&tag.equals(Tag.INT);
            }
            if(!matches)throw new IllegalArgumentException("Setting type does not match schema");
        }
        if(node instanceof MappingNode) {
            Set<String> present=new HashSet<>();
            JsonObject properties=schema.has("properties")?schema.getAsJsonObject("properties"):new JsonObject();
            for(NodeTuple pair:((MappingNode)node).getValue()) {
                String key=((ScalarNode)pair.getKeyNode()).getValue();present.add(key);
                JsonObject child=properties.has(key)?properties.getAsJsonObject(key):schema.has("additionalProperties")&&schema.get("additionalProperties").isJsonObject()?schema.getAsJsonObject("additionalProperties"):new JsonObject();
                shape(pair.getValueNode(),child);
            }
            if(schema.has("required"))for(JsonElement key:schema.getAsJsonArray("required"))if(!present.contains(key.getAsString()))throw new IllegalArgumentException("Missing required setting");
        } else if(node instanceof SequenceNode) for(Node child:((SequenceNode)node).getValue())shape(child,schema.has("items")?schema.getAsJsonObject("items"):new JsonObject());
    }
    static String canonical(Node node) {
        if(node==null) return "missing";
        if(node instanceof ScalarNode) return node.getTag()+":"+(node.getTag().equals(Tag.NULL)?"null":((ScalarNode)node).getValue());
        if(node instanceof SequenceNode) { List<String> result=new ArrayList<>(); for(Node child:((SequenceNode)node).getValue()) result.add(canonical(child)); return new Gson().toJson(result); }
        Map<String,String> result=new TreeMap<>(); for(NodeTuple pair:((MappingNode)node).getValue()) result.put(((ScalarNode)pair.getKeyNode()).getValue(),canonical(pair.getValueNode())); return new Gson().toJson(result);
    }
    static Node at(Node node,JsonArray path) {
        for(JsonElement segment:path) {
            if(!(node instanceof MappingNode)) return null;
            Node next=null;
            for(NodeTuple pair:((MappingNode)node).getValue()) if(((ScalarNode)pair.getKeyNode()).getValue().equals(segment.getAsString())) next=pair.getValueNode();
            node=next;
        }
        return node;
    }
    static Map<String,String> unknown(Node node,JsonObject schema) { Map<String,String> result=new TreeMap<>(); unknown(node,schema,new ArrayList<String>(),result); return result; }
    private static void unknown(Node node,JsonObject schema,List<String> path,Map<String,String> result) {
        if(schema.has("x-yamlFallback") && schema.get("x-yamlFallback").getAsBoolean()) return;
        if(node instanceof MappingNode) for(NodeTuple pair:((MappingNode)node).getValue()) {
            String key=((ScalarNode)pair.getKeyNode()).getValue(); List<String> child=new ArrayList<>(path); child.add(key);
            JsonObject properties=schema.has("properties")?schema.getAsJsonObject("properties"):new JsonObject();
            JsonObject declared=properties.has(key)?properties.getAsJsonObject(key):schema.has("additionalProperties")&&schema.get("additionalProperties").isJsonObject()?schema.getAsJsonObject("additionalProperties"):null;
            if(declared==null) result.put(new Gson().toJson(child),canonical(pair.getValueNode())); else unknown(pair.getValueNode(),declared,child,result);
        } else if(node instanceof SequenceNode) {
            int i=0; for(Node item:((SequenceNode)node).getValue()) { List<String> child=new ArrayList<>(path); child.add(Integer.toString(i++)); unknown(item,schema.has("items")?schema.getAsJsonObject("items"):new JsonObject(),child,result); }
        }
    }
}
