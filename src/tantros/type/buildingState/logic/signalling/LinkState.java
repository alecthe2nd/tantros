package tantros.type.buildingState.logic.signalling;

import arc.func.Cons;
import mindustry.gen.Building;
import tantros.type.buildingState.BuildingState;
import tantros.world.blocks.BlockExtended;

public interface LinkState extends BuildingState {

    boolean validLink(BlockExtended.BuildExtended build, Building other);

    boolean containsLink(BlockExtended.BuildExtended build, int other);

    void forEachDirtyLink(DirectedLinkCons doer, BlockExtended.BuildExtended build);

    void forEachLink(DirectedLinkCons doer, BlockExtended.BuildExtended build);

    boolean anyDirty();

    boolean any();

    boolean anyRemoved();

    void forEachAdded(Cons<Building> doer);

    void forEachRemoved(Cons<Building> doer);

    interface DirectedLinkCons{
        void get(Building b, int dir);
    }

}
