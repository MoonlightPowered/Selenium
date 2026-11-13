package com.moonlightpowered.selenium.configuration.serializer;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.CommentedConfigurationNodeIntermediary;
import org.spongepowered.configurate.ConfigurationNode;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.comments.CommentLine;
import org.yaml.snakeyaml.comments.CommentType;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.SequenceNode;
import org.yaml.snakeyaml.nodes.Tag;
import org.yaml.snakeyaml.representer.Representer;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Writes a configurate node tree as YAML keeping the comments attached to its nodes, which the
 * bundled configurate YAML loader drops. Comments come from {@code @Comment} annotations once a
 * configuration object has been mapped into the node.
 */
@NullMarked
public final class CommentedYamlWriter {
    private CommentedYamlWriter() {
        throw new IllegalStateException();
    }

    public static void write(final ConfigurationNode node, final Path file, final @Nullable String header) throws IOException {
        Files.writeString(file, CommentedYamlWriter.render(node, header));
    }

    public static String render(final ConfigurationNode node, final @Nullable String header) {
        final DumperOptions options = new DumperOptions();
        options.setIndent(2);
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setProcessComments(true);
        options.setWidth(Integer.MAX_VALUE);
        final Representer representer = new Representer(options);

        final Node root = CommentedYamlWriter.toNode(node, representer);
        if (header != null && !header.isBlank()) {
            final List<CommentLine> lines = new ArrayList<>(CommentedYamlWriter.commentLines(header));
            lines.add(new CommentLine(null, null, "", CommentType.BLANK_LINE));
            root.setBlockComments(lines);
        }

        final StringWriter writer = new StringWriter();
        new Yaml(options).serialize(root, writer);
        return writer.toString();
    }

    private static Node toNode(final ConfigurationNode node, final Representer representer) {
        if (node.isMap()) {
            final List<NodeTuple> tuples = new ArrayList<>();
            for (final Map.Entry<Object, ? extends ConfigurationNode> entry : node.childrenMap().entrySet()) {
                final ScalarNode key = new ScalarNode(Tag.STR, String.valueOf(entry.getKey()), null, null, DumperOptions.ScalarStyle.PLAIN);
                final String comment = CommentedYamlWriter.comment(entry.getValue());
                if (comment != null) {
                    key.setBlockComments(CommentedYamlWriter.commentLines(comment));
                }
                tuples.add(new NodeTuple(key, CommentedYamlWriter.toNode(entry.getValue(), representer)));
            }
            return new MappingNode(Tag.MAP, tuples, tuples.isEmpty() ? DumperOptions.FlowStyle.FLOW : DumperOptions.FlowStyle.BLOCK);
        }
        if (node.isList()) {
            final List<Node> items = new ArrayList<>();
            for (final ConfigurationNode child : node.childrenList()) {
                items.add(CommentedYamlWriter.toNode(child, representer));
            }
            return new SequenceNode(Tag.SEQ, items, items.isEmpty() ? DumperOptions.FlowStyle.FLOW : DumperOptions.FlowStyle.BLOCK);
        }
        return representer.represent(node.raw());
    }

    private static @Nullable String comment(final ConfigurationNode node) {
        return node instanceof final CommentedConfigurationNodeIntermediary<?> commented ? commented.comment() : null;
    }

    private static List<CommentLine> commentLines(final String comment) {
        final List<CommentLine> lines = new ArrayList<>();
        for (final String line : comment.split("\n", -1)) {
            lines.add(new CommentLine(null, null, line.isEmpty() ? "" : " " + line, CommentType.BLOCK));
        }
        return lines;
    }

}
