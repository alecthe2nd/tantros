package tantros.type.effect.logic;

import arc.scene.ui.layout.Table;
import mindustry.world.meta.StatUnit;
import tantros.type.blockConfig.logic.BeamLinkConfig;
import tantros.type.blockConfig.logic.SignalOutputConfig;
import tantros.type.effect.StatDisplayEffect;
import tantros.world.blocks.BlockExtended;
import tantros.world.meta.stats.TantrosStats;

public class HasSendsSignalsStat extends StatDisplayEffect {

    public SignalOutputConfig outputConfig;

    public BeamLinkConfig beamLinkConfig;

    public HasSendsSignalsStat(SignalOutputConfig outputConfig, BeamLinkConfig beamLinkConfig){
        this.outputConfig = outputConfig;
        this.beamLinkConfig = beamLinkConfig;
        this.bundle = "block-ability.sends-signals";
    }

    @Override
    public void update(BlockExtended.BuildExtended build) {

    }

    @Override
    public void addStats(Table t) {
        super.addStats(t);
        TantrosStats.displayStat(t, TantrosStats.bandwidth, outputConfig.bandwidth, StatUnit.none);
        TantrosStats.displayStat(t, TantrosStats.beamLinkRange, beamLinkConfig.range, StatUnit.blocks);
    }
}
