package tantros.type.effect.logic;

import arc.struct.Seq;
import tantros.type.blockConfig.logic.BeamLinkConfig;
import tantros.type.blockConfig.logic.SignalOutputConfig;
import tantros.type.buildConfig.SetDouble;
import tantros.type.buildingState.logic.NumberSettingState;
import tantros.type.buildingState.logic.signalling.SignalOutputState;
import tantros.type.effect.BlockEffect;
import tantros.type.effect.util.BlockEffectHolder;
import tantros.world.blocks.BlockExtended;

public class EmitsNumberSetting implements BlockEffect {

    String numberStateName = "";

    SendsSignalsToNeighbors sendsSignals;

    public EmitsNumberSetting(BeamLinkConfig beamLinkConfig, SignalOutputConfig config){
        sendsSignals = new SendsSignalsToNeighbors(config, beamLinkConfig);
    }

    @Override
    public void applySubEffects(BlockEffectHolder block) {
        block.effect(sendsSignals);
    }

    @Override
    public void apply(BlockExtended block) {
        numberStateName = block.postStateRequest(NumberSettingState::new, "SignalNumber", NumberSettingState.class, Seq.with(SetDouble.class));
    }

    @Override
    public void update(BlockExtended.BuildExtended build) {
        SignalOutputState outputState = build.getState(SignalOutputState.class, sendsSignals.outputConfig.outputStateName);
        NumberSettingState numberState = build.getState(NumberSettingState.class, numberStateName);

        if(numberState == null || outputState == null) return;

        if(numberState.dirty){
            numberState.dirty = false;
            outputState.startSignal(build, numberState.number);
        }

    }
}
