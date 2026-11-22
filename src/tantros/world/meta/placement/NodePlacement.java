package tantros.world.meta.placement;

import arc.math.geom.Intersector;
import arc.math.geom.Point2;
import arc.struct.Seq;
import arc.util.Nullable;
import arc.util.Tmp;
import mindustry.input.Placement;
import mindustry.world.Tile;
import tantros.type.buildingState.logic.signalling.NodeLinkState;
import tantros.type.effect.projector.range.RangeConfig;
import tantros.world.blocks.BlockExtended;

import static mindustry.Vars.tilesize;
import static mindustry.Vars.world;

public class NodePlacement implements TantrosPlacement{

    public RangeConfig rangeConfig;

    public NodePlacement(RangeConfig rangeConfig){
        this.rangeConfig = rangeConfig;
    }

    @Override
    public void changePlacementPath(BlockExtended block, Seq<Point2> points, int rotation, boolean diagonalOn) {
        Placement.calculateNodes(points, block, rotation, (point, other) -> overlaps(block, world.tile(point.x, point.y), world.tile(other.x, other.y)));
    }

    public boolean overlaps(BlockExtended block, @Nullable Tile src, @Nullable Tile other){
        if(src == null || other == null) return true;
        return Intersector.overlaps(Tmp.cr1.set(src.worldx() + block.offset, src.worldy() + block.offset, rangeConfig.maxScale), Tmp.r1.setSize(block.size * tilesize).setCenter(other.worldx() + block.offset, other.worldy() + block.offset));
    }
}
