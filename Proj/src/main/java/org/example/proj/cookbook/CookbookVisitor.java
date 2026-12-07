package org.example.proj.cookbook;

import org.example.proj.cookbook.models.*;

public interface CookbookVisitor {
    void visit(Cookbook cookbook);
    void visit(Recipe recipe);
    void visit(Component component);
    void visit(Instruction instruction);
    void visit(Photo photo);
    void visit(Ingredient ingredient);
    void visit(Timer timer);
}
