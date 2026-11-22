package tantros.type.effect.logic;

import arc.struct.Seq;
import tantros.type.blockConfig.logic.BeamLinkConfig;
import tantros.type.blockConfig.logic.SignalInputConfig;
import tantros.type.blockConfig.logic.SignalOutputConfig;
import tantros.type.buildConfig.UpdateSignal;
import tantros.type.buildingState.logic.signalling.SignalInputState;
import tantros.type.buildingState.logic.signalling.SignalOutputState;
import tantros.type.effect.BlockEffect;
import tantros.type.effect.util.BlockEffectHolder;
import tantros.world.blocks.BlockExtended;

import java.util.Objects;

public class ForwardsSignals implements BlockEffect {

    public SendsSignalsToNeighbors sendsSignals;

    public SignalInputConfig inputConfig;

    public ForwardsSignals(BeamLinkConfig beamLinkConfig, SignalOutputConfig outputConfig, SignalInputConfig inputConfig) {
        this.sendsSignals = new SendsSignalsToNeighbors(outputConfig, beamLinkConfig);
        this.inputConfig = inputConfig;
    }

    @Override
    public void applySubEffects(BlockEffectHolder block) {
        block.effect(sendsSignals);
    }

    @Override
    public void apply(BlockExtended block) {
        //timer = block.timers++;
        inputConfig.inputStateName = block.postStateRequest(()->new SignalInputState(inputConfig), "SignalInput", SignalInputState.class, Seq.with(UpdateSignal.class));
    }

    @Override
    public void update(BlockExtended.BuildExtended build) {
        final SignalInputState input = build.getState(SignalInputState.class, inputConfig.inputStateName);
        final SignalOutputState output = build.getState(SignalOutputState.class, sendsSignals.outputConfig.outputStateName);

        if(input == null || output == null) return;

        if(input.dirty){
            input.doOperation(
                    (toPass, layer)->{
                        Object prev = output.get(layer);
                        if(prev == null || !Objects.equals(prev, toPass)) {
                            output.startSignal(build, toPass);
                        }
                    },
                    (layer)->{
                        if(output.get(layer) != null) output.stopSignal(layer);
                    },
                    true
            );
            input.dirty = false;
        }
    }
}
