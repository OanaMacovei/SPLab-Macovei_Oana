package org.example.proj.cookbook.view;

import org.example.proj.cookbook.*;
import org.example.proj.cookbook.models.*;

import java.util.List;

@org.springframework.stereotype.Component
public class RecipeViewBuilder {

    public RecipeView build(Recipe recipe, ImageLoader loader) {
        List<ComponentView> components = recipe.getChildren().stream()
                .map(child -> buildComponent((Component) child, loader))
                .toList();

        return new RecipeView(recipe.getName(), recipe.getDescription(), recipe.getServings(), components);
    }

    private ComponentView buildComponent(Component component, ImageLoader loader) {
        List<LeafView> leaves = component.getChildren().stream()
                .map(child -> toLeafView(child, loader))
                .toList();

        return new ComponentView(component.getId(), component.getName(), component.getDescription(), component.getOrderIndex(), leaves);
    }

    private LeafView toLeafView(CookbookNode node, ImageLoader loader) {
        if (node.getNodeType() == NodeType.INSTRUCTION) {
            Instruction instruction = (Instruction) node;
            return new InstructionView(instruction.getId(), instruction.getName(), instruction.getText(), instruction.getOrderIndex());
        }
        else if (node.getNodeType() == NodeType.INGREDIENT) {
            Ingredient ingredient = (Ingredient) node;
            return new IngredientView(ingredient.getId(), ingredient.getName(), ingredient.getGrams());
        }
        else if (node.getNodeType() == NodeType.TIMER) {
            Timer timer = (Timer) node;
            return new TimerView(timer.getId(), timer.getName(), timer.getSeconds(), timer.getLabel());
        }
        else if (node.getNodeType() == NodeType.PHOTO) {
            return new ProxyPhoto(new RealPhoto((Photo) node, loader));
        }
        throw new IllegalArgumentException("Unsupported leaf type: " + node.getNodeType());
    }
}
