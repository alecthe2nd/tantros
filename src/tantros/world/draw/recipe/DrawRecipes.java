package tantros.world.draw.recipe;

import arc.struct.Seq;
import mindustry.world.draw.DrawBlock;
import mindustry.world.draw.DrawMulti;
import tantros.type.Recipe;

public class DrawRecipes extends DrawMulti {

    public DrawRecipes(Seq<Recipe> recipes){
        super();
        Seq<DrawBlock> drawSeq = new Seq<>();
        for(Recipe recipe: recipes){
            drawSeq.add(new DrawRecipe(recipe));
        }
        this.drawers = drawSeq.toArray(DrawBlock.class);
    }
}
