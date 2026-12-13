package tantros.world.draw.recipe;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.util.Eachable;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.type.Liquid;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlock;

public class DrawRecipeLiquidOutput extends DrawBlock {

    private final Liquid liquid;

    private final int side;

    private TextureRegion[] shades;

    public DrawRecipeLiquidOutput(Liquid liquid, int side){
        this.liquid = liquid;
        this.side = side;
    }

    @Override
    public void draw(Building build) {
        if(side != -1){
            int realRot = (side + build.rotation) % 4;
            Draw.rect(shades[realRot > 1 ? 1 : 0], build.x, build.y, realRot * 90);
        }
    }

    @Override
    public void drawPlan(Block block, BuildPlan plan, Eachable<BuildPlan> list) {
        if(side != -1){
            int realRot = (side + plan.rotation) % 4;
            Draw.rect(shades[realRot > 1 ? 1 : 0], plan.drawx(), plan.drawy(), realRot * 90);
        }
    }

    @Override
    public void load(Block block){

        shades = new TextureRegion[2];
        for(int i = 1; i <= 2; i++){
            shades[i - 1] = Core.atlas.find(block.name + "-" + liquid.name + "-output" + i);
        }
    }
}
