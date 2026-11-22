package tantros.type.effect;

import mindustry.game.Team;
import mindustry.world.Tile;
import mindustry.world.meta.BlockStatus;
import tantros.type.blockUtil.OnDestroyExplosionContext;
import tantros.type.effect.util.BlockEffectHolder;
import tantros.world.blocks.BlockExtended;

public interface BlockEffect {

    OnDestroyExplosionContext defaultExplosionContext = new OnDestroyExplosionContext();

    void update(BlockExtended.BuildExtended build);

    default void updateAlways(BlockExtended.BuildExtended build){

    }

    default void onPlace(BlockExtended.BuildExtended build){

    }

    default void onRemoved(BlockExtended.BuildExtended build){

    }

    /** The proper time to add subeffects to this block when this effect is added. Initialization has not started yet!*/
    default void applySubEffects(BlockEffectHolder block){

    }

    /** The proper time initialize block configs and post building states. Subeffects should not be added in this step or after, see {@link #applySubEffects} */
    default void apply(BlockExtended block){

    }

    default boolean canBeAppliedTo(BlockExtended block){
        return true;
    }

    /**Ideal timing for setting stats*/
    default void setStats(BlockExtended block){

    }

    default void onDestroyedExplosion(BlockExtended.BuildExtended build, OnDestroyExplosionContext explosionContext){

    }

    default void removeFromProximity(BlockExtended.BuildExtended build){

    }

    default boolean placementAllowed(BlockExtended block, Tile tile, Team team, int rotation){
        return true;
    }

    default float efficiency(){
        return 1f;
    }

    default BlockStatus status(){
        return BlockStatus.active;
    }

}
