package tantros.world.draw;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.util.Eachable;
import arc.util.Log;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlock;

public class DrawOptionalRegion extends DrawBlock {

    private String name;

    private TextureRegion region;

    public DrawOptionalRegion(String name){
        this.name = name;
    }

    @Override
    public void draw(Building build) {
        if(region != null && region.found()){
            Draw.rect(region, build.x, build.y);
        }
    }

    @Override
    public void drawPlan(Block block, BuildPlan plan, Eachable<BuildPlan> list) {
        if(region != null && region.found()){
            Draw.rect(region, plan.drawx(), plan.drawy());
        }
    }

    @Override
    public void load(Block block){
        Log.info("Loading " + block.name + "-" + this.name);
        region = Core.atlas.find(block.name + "-" + this.name);
        Log.info("Loaded " + region);
    }
}
