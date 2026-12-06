package org.example.proj.cookbook;

public interface CookbookVisitor {
    void visit(Cookbook cookbook);
    void visit(Recipe recipe);
    void visit(Component component);
    void visit(Instruction instruction);
    void visit(Photo photo);
    void visit(Ingredient ingredient);
    void visit(Timer timer);
}
