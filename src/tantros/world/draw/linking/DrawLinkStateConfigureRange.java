package tantros.world.draw.linking;

import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import tantros.type.blockConfig.StateNameHolder;
import tantros.type.buildingState.BuildingState;
import tantros.type.buildingState.logic.signalling.LinkState;
import tantros.type.effect.projector.range.RangeConfig;
import tantros.type.effect.projector.range.RangeState;
import tantros.world.blocks.BlockExtended;
import tantros.world.draw.extended.DrawBlockExtended;

import static mindustry.Vars.tilesize;

public class DrawLinkStateConfigureRange<E extends LinkState & BuildingState> extends DrawBlockExtended {

    public StateNameHolder<E> linkNameHolder;
    public RangeConfig rangeConfig;

    public DrawLinkStateConfigureRange(StateNameHolder<E> linkNameHolder, RangeConfig rangeConfig){
        this.linkNameHolder = linkNameHolder;
        this.rangeConfig = rangeConfig;
    }

    @Override
    public void drawConfigure(BlockExtended.BuildExtended build) {
        RangeState rangeState = rangeConfig.getState(build);
        LinkState linkState = linkNameHolder.getState(build);

        if(!build.block.privileged && rangeState != null){
            Drawf.circles(build.x, build.y, rangeState.range());
        }
        if(linkState != null) {
            linkState.forEachLink(
                    (other, dir)->{
                        if (linkState.validLink(build, other)) {
                            Drawf.square(other.x, other.y, other.block.size * tilesize / 2f + 1f, Pal.place);
                        }
                    },
                    build
            );
        }
    }
}
