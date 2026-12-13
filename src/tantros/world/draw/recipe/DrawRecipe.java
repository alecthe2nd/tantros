package tantros.world.draw.recipe;

import arc.struct.Seq;
import arc.util.Eachable;
import mindustry.entities.units.BuildPlan;
import mindustry.type.LiquidStack;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlock;
import mindustry.world.draw.DrawMulti;
import tantros.type.Recipe;
import tantros.world.blocks.production.RecipeCrafter;
import tantros.world.draw.DrawIf;
import tantros.world.draw.DrawOptionalRegion;
import tantros.world.meta.OutputRules;
import tantros.world.meta.recipe.RecipeAccess;

public class DrawRecipe extends DrawIf {
    private final Recipe recipe;
    private final RecipeAccess access;

    public DrawRecipe(Recipe recipe, RecipeAccess access) {
        super();
        this.recipe = recipe;
        this.access = access;
        this.drawIf = init();
        this.condition = (build)-> access.current(build) == this.recipe;
    }

    private DrawMulti init(){
        OutputRules rules = access.outputRules(recipe);
        Seq<DrawBlock> drawBlocks = new Seq<>();
        drawBlocks.add(new DrawOptionalRegion(recipe.name));
        if(rules.liquidOutputDirs.any()){
            for(LiquidStack stack : recipe.output.liquids){
                int side = rules.liquidOutputDirs.get(stack.liquid);
                if(side != -1) {
                    drawBlocks.add(new DrawRecipeLiquidOutput(stack.liquid, side ));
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
