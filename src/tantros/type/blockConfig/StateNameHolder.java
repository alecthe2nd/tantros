package tantros.type.blockConfig;

import arc.struct.Seq;
import mindustry.gen.Building;
import tantros.type.buildingState.BuildingState;
import tantros.world.blocks.BlockExtended;

public interface StateNameHolder<E extends BuildingState> extends BlockConfig{

    String getName(Class<E> type);

    Class<E> getType();

    default E getState(BlockExtended.BuildExtended build){
        return build.getState(getType(), getName(getType()));
    }

    class PossibleStateHolders{

        public Seq<StateNameHolder<? extends BuildingState>> seq = new Seq<>();

    }

}
