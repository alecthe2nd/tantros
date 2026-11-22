package tantros.type.effect.logic;

import mindustry.gen.Building;
import tantros.type.blockConfig.logic.BeamLinkConfig;
import tantros.type.blockConfig.logic.SignalOutputConfig;
import tantros.type.buildingState.logic.signalling.SignalOutputState;
import tantros.type.effect.BlockEffect;
import tantros.type.effect.util.BlockEffectHolder;
import tantros.world.blocks.BlockExtended;

public class SensesBuildings implements BlockEffect {

    public SignalOutputConfig outputConfig;

    public SendsSignalsToNeighbors signalSender;

    public SensesBuildings(BeamLinkConfig beamLinkConfig, SignalOutputConfig outputConfig){
        this.outputConfig = outputConfig;
        this.signalSender = new SendsSignalsToNeighbors(outputConfig, beamLinkConfig);
    }

    @Override
    public void applySubEffects(BlockEffectHolder block) {
        block.effect(this.signalSender);
    }

    @Override
    public void update(BlockExtended.BuildExtended build) {

    }

    @Override
    public void updateAlways(BlockExtended.BuildExtended build) {

        Building subject = build.front();

        SignalOutputState outputState = build.getState(SignalOutputState.class, signalSender.outputConfig.outputStateName);
        if(outputState == null) return;

        if(subject != null){
            if(outputState.get(0) == null || outputState.get(0).getData() != subject) {
                outputState.startSignal(build, subject);
                //Fx.attackCommand.create(build.x, build.y, 0, Color.white, null);
            }
        } else {
            outputState.stopSignal();
            //Fx.freezing.create(build.x, build.y, 0, Color.white, null);
        }
    }
}
