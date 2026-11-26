package tantros.type.effect.logic;

import arc.scene.ui.layout.Table;
import mindustry.world.meta.StatUnit;
import tantros.type.blockConfig.logic.BeamLinkConfig;
import tantros.type.blockConfig.logic.SignalInputConfig;
import tantros.type.blockConfig.logic.SignalOutputConfig;
import tantros.type.effect.StatDisplayEffect;
import tantros.world.blocks.BlockExtended;
import tantros.world.meta.TantrosStats;

public class HasReceivesSignalsStat extends StatDisplayEffect {

    public SignalInputConfig inputConfig;

    public BeamLinkConfig beamLinkConfig;

    public HasReceivesSignalsStat(SignalInputConfig inputConfig){
        this.inputConfig = inputConfig;
        this.bundle = "block-ability.receives-signals";
    }

    @Override
    public void update(BlockExtended.BuildExtended build) {

    }

    @Override
    public void addStats(Table t) {
        super.addStats(t);
        TantrosStats.displayStat(t, TantrosStats.bandwidth, inputConfig.bandwidth, StatUnit.none);
    }
}
