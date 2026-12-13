package tantros.world.meta.recipe;

import arc.struct.Seq;
import mindustry.gen.Building;
import tantros.type.Recipe;
import tantros.world.meta.OutputRules;

public interface RecipeAccess {

    Recipe current(Building build);

    Seq<Recipe> recipes();

    OutputRules outputRules(Recipe recipe);

}
