package tantros.world.draw.recipe;

import arc.struct.Seq;
import mindustry.world.draw.DrawBlock;
import mindustry.world.draw.DrawMulti;
import tantros.type.Recipe;
import tantros.world.meta.recipe.RecipeAccess;

public class DrawRecipes extends DrawMulti {

    public DrawRecipes(RecipeAccess access){
        super();
        Seq<DrawBlock> drawSeq = new Seq<>();
        for(Recipe recipe: access.recipes()){
            drawSeq.add(new DrawRecipe(recipe, access));
        }
        this.drawers = drawSeq.toArray(DrawBlock.class);
    }
}
