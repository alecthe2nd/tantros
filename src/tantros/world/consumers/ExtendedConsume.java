package tantros.world.consumers;

import arc.scene.ui.layout.Table;
import mindustry.world.consumers.Consume;
import tantros.world.blocks.BlockExtended;

/**
 * An Extension of the Consume class. Compatible with vanilla blocks.
 **/
public abstract class ExtendedConsume extends Consume {

    /** Sets static bars. Preferred performance-wise over displayBars. */
    public void setBars(BlockExtended block){

    }

    /** Displays bars dynamically. If you do not need bars to appear and disappear during gameplay, do not use this.*/
    public void displayBars(BlockExtended.BuildExtended build, Table table){

    }
}
