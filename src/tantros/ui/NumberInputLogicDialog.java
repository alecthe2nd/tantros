package tantros.ui;

import mindustry.gen.Tex;
import mindustry.ui.dialogs.BaseDialog;
import tantros.logic.NumberInputDisplay;
import tantros.logic.SignalParseDisplay;
import tantros.type.buildConfig.BuildConfigurationUnit;
import tantros.type.buildConfig.SetDouble;
import tantros.type.buildConfig.SetParseType;
import tantros.type.buildingState.logic.SignalParserState;
import tantros.world.blocks.BlockExtended;

import static arc.Core.bundle;

public class NumberInputLogicDialog extends BaseDialog {

    BlockExtended.BuildExtended current;

    NumberInputDisplay display;

    public NumberInputLogicDialog(){
        super(bundle.get("ui.logic.number-input.configure", "Configure Number Input"));

        shouldPause = true;
        display = new NumberInputDisplay(
            this.cont.table(Tex.button).get()
        );

        addCloseButton();
        addCloseListener();

        shown(()->{
        });

        hidden(()->{
            if(current == null) return;
            SetDouble access = BuildConfigurationUnit.get(SetDouble.class);
            access.number = display.number;
            current.configureAny(access);
        });
    }


    public void show(BlockExtended.BuildExtended build, double number) {
        current = build;
        display.number = number;
        display.rebuild();
        show();
    }
}
