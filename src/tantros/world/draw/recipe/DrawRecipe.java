package tantros.world.draw.recipe;

import arc.struct.Seq;
import arc.util.Eachable;
import mindustry.entities.units.BuildPlan;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlock;
import mindustry.world.draw.DrawMulti;
import tantros.type.Recipe;
import tantros.world.blocks.production.RecipeCrafter;
import tantros.world.draw.DrawIf;
import tantros.world.draw.DrawOptionalRegion;

public class DrawRecipe extends DrawIf {
    private final Recipe recipe;

    public DrawRecipe(Recipe recipe) {
        super();
        this.recipe = recipe;
        this.drawIf = init();
        this.condition = (build)-> (build instanceof RecipeCrafter.RecipeCrafterBuild crafter) && (crafter.currentRecipe == this.recipe);
    }

    private DrawMulti init(){
        Seq<DrawBlock> drawBlocks = new Seq<>();
        drawBlocks.add(new DrawOptionalRegion(recipe.name));
        if(!(recipe.liquidOutputDirections.length == 1 && recipe.liquidOutputDirections[0] == -1)){
            for(int i = 0; i < recipe.output.liquids.size; i++){
                int side = i < recipe.liquidOutputDirections.length ? recipe.liquidOutputDirections[i] : -1;
                if(side != -1) {
                    drawBlocks.add(new DrawRecipeLiquidOutput(recipe.output.liquids.get(i).liquid, side ));
                }
            }
        }
        return new DrawMulti(drawBlocks);
    }

    @Override
    public void drawPlan(Block block, BuildPlan plan, Eachable<BuildPlan> list) {
        if(recipe == plan.config){
            super.drawPlan(block, plan, list);
        }
    }
}
