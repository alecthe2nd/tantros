package tantros.world.meta.placement;

import arc.math.geom.Intersector;
import arc.math.geom.Point2;
import arc.struct.Seq;
import arc.util.Nullable;
import arc.util.Tmp;
import mindustry.input.Placement;
import mindustry.world.Tile;
import tantros.world.blocks.BlockExtended;

import static mindustry.Vars.tilesize;
import static mindustry.Vars.world;

public interface TantrosPlacement {

    void changePlacementPath(BlockExtended block, Seq<Point2> points, int rotation, boolean diagonalOn);

}
