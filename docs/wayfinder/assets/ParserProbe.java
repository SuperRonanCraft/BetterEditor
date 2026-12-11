// Research probe: compose nodes without constructing application objects.
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.nodes.*;
public class ParserProbe {
  static Yaml parser() {
    LoaderOptions options = new LoaderOptions();
    options.setAllowDuplicateKeys(false);
    options.setMaxAliasesForCollections(0);
    options.setNestingDepthLimit(32);
    options.setCodePointLimit(131072);
    options.setProcessComments(true);
    return new Yaml(options);
  }
  static Node field(MappingNode root, String key) {
    for (NodeTuple pair : root.getValue())
      if (((ScalarNode) pair.getKeyNode()).getValue().equals(key)) return pair.getValueNode();
    return null;
  }
  static void unique(Node node) {
    if (node instanceof MappingNode) {
      Set<String> keys = new HashSet<>();
      for (NodeTuple pair : ((MappingNode) node).getValue()) {
        if (!(pair.getKeyNode() instanceof ScalarNode)) throw new IllegalArgumentException("complex key");
        if (!keys.add(((ScalarNode) pair.getKeyNode()).getValue())) throw new IllegalArgumentException("duplicate key");
        unique(pair.getValueNode());
      }
    } else if (node instanceof SequenceNode) {
      for (Node child : ((SequenceNode) node).getValue()) unique(child);
    }
  }
  static void check(boolean value) { if (!value) throw new AssertionError(); }
  public static void main(String[] args) throws Exception {
    MappingNode root = (MappingNode) parser().compose(new StringReader("# note\nblank:\nquoted: '004'\na.b: keep\nlegacy: yes\n"));
    check(field(root, "missing") == null);
    check(field(root, "blank").getTag().equals(Tag.NULL));
    check(field(root, "quoted").getTag().equals(Tag.STR));
    check(((ScalarNode) field(root, "quoted")).getValue().equals("004"));
    check(field(root, "a.b") != null);
    check(field(root, "legacy").getTag().equals(Tag.BOOL));
    check(!root.getValue().get(0).getKeyNode().getBlockComments().isEmpty());
    Node duplicates = parser().compose(new StringReader("a: 1\na: 2\n"));
    boolean rejected = false;
    try { unique(duplicates); } catch (IllegalArgumentException expected) { rejected = true; }
    check(rejected);
    if (args.length > 0) {
      Node config = parser().compose(new StringReader(new String(Files.readAllBytes(Paths.get(args[0])), StandardCharsets.UTF_8)));
      unique(config);
      System.out.println("Upstream config composed; top-level keys=" + ((MappingNode) config).getValue().size());
    }
    System.out.println("Passed: missing/null distinction, quoted numeric string, dotted key, comments, YAML 1.1 resolution, explicit duplicate-key walk.");
  }
}
