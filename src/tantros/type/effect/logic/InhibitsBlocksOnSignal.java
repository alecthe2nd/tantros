package tantros.type.effect.logic;

import arc.math.Mathf;
import arc.struct.Seq;
import mindustry.gen.Building;
import tantros.type.blockConfig.logic.SignalInputConfig;
import tantros.type.buildConfig.UpdateSignal;
import tantros.type.buildingState.logic.signalling.SignalInputState;
import tantros.type.effect.BlockEffect;
import tantros.world.blocks.BlockExtended;

public class InhibitsBlocksOnSignal implements BlockEffect {

    public SignalInputConfig inputConfig;

    public InhibitsBlocksOnSignal(SignalInputConfig inputConfig){
        this.inputConfig = inputConfig;
    }

    @Override
    public void apply(BlockExtended block) {
        //timer = block.timers++;
        block.rotate = true;
        inputConfig.inputStateName = block.postStateRequest(()->new SignalInputState(inputConfig), "SignalInput", SignalInputState.class, Seq.with(UpdateSignal.class));
    }

    @Override
    public void update(BlockExtended.BuildExtended build) {

        final SignalInputState inputState = build.getState(SignalInputState.class, inputConfig.inputStateName);
        if(inputState == null) return;

        if(inputState.dirty){
            final Building front = build.front();
            if(front != null && (build.block.privileged || !front.block.privileged) && build.team == front.team){
            inputState.doOperation(
                (input, layer)->{
                    if((input instanceof Double d) && Math.abs(d) > 0.0001f) {
                        front.enabled = false;
                        front.lastDisabler = build;
                    } else {
                        front.enabled = true;
                    }
            },
                    (layer)->{
                        front.enabled = true;
                    }, true);
        }

            inputState.dirty = false;
        }
    }

    @Override
    public void onRemoved(BlockExtended.BuildExtended build) {
        Building front = build.front();
        if(front != null && !front.enabled && front.lastDisabler == build){
            front.enabled = true;
        }
    }
}
