package tantros.type.effect.logic;

import arc.Core;
import arc.struct.Seq;
import tantros.type.blockConfig.logic.SignalInputConfig;
import tantros.type.buildConfig.UpdateSignal;
import tantros.type.buildingState.logic.MessageState;
import tantros.type.buildingState.logic.signalling.Signal;
import tantros.type.buildingState.logic.signalling.SignalInputState;
import tantros.type.effect.BlockEffect;
import tantros.world.blocks.BlockExtended;

import static mindustry.Vars.net;

public class DisplaysSignals implements BlockEffect {

    public String messageStateName = "";

    public SignalInputConfig inputConfig;

    public DisplaysSignals(SignalInputConfig config){
        this.inputConfig = config;
    }

    @Override
    public void apply(BlockExtended block) {
        messageStateName = block.postStateRequest(MessageState::new, "SignalMessage", MessageState.class, Seq.with(
                String.class
        ));
        inputConfig.inputStateName = block.postStateRequest(()->new SignalInputState(inputConfig), "SignalInput", SignalInputState.class, Seq.with(
                UpdateSignal.class
        ));
    }

    @Override
    public void update(BlockExtended.BuildExtended build) {

    }

    @Override
    public void updateAlways(BlockExtended.BuildExtended build) {

        SignalInputState input = build.getState(SignalInputState.class, inputConfig.inputStateName);
        if(input == null) return;

        if(input.dirty){
            for(int i = 0; i < inputConfig.bandwidth; i++) {
                Signal signal = input.get(i);
                if (net.server() || !net.active()) {
                    if (signal != null) {
                        build.configureAny(Core.bundle.format(
                                        "block-ability.displays-signals.signal",
                                        String.valueOf(signal.layer),
                                        String.valueOf(signal.getSource()),
                                        String.valueOf(signal.getData())
                                )
                        );
                    } else {
                        build.configureAny("");
                    }
                }

                input.dirty = false;
            }
        }

    }
}
