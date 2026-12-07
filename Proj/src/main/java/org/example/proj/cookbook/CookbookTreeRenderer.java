package org.example.proj.cookbook;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CookbookTreeRenderer {

    public List<String> render(CookbookNode root) {
        if (root == null) {
            throw new IllegalArgumentException("Cannot render a null tree");
        }
        List<String> lines = new ArrayList<>();
        walk(root, 0, lines);
        return lines;
    }

    private void walk(CookbookNode node, int depth, List<String> out) {
        out.add("  ".repeat(depth) + node.getName());
        for (CookbookNode child : node.getChildren()) {
            walk(child, depth + 1, out);
        }
    }
}
