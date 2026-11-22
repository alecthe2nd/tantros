package tantros.type.blockInput;

import arc.scene.ui.layout.Table;
import mindustry.gen.Icon;
import mindustry.ui.Styles;
import tantros.Tantros;
import tantros.type.buildingState.logic.NumberSettingState;
import tantros.world.blocks.BlockExtended;

public class NumberInputInput implements BlockInput{

    @Override
    public void apply(BlockExtended block) {
        block.configurable = true;
    }

    @Override
    public void buildConfiguration(BlockExtended.BuildExtended build, Table table) {
        NumberSettingState numberState = build.getState(NumberSettingState.class);
        if(numberState == null) return;

        table.button(Icon.pencil, Styles.cleari, ()->{
            Tantros.numberInputLogicDialog.show(build, numberState.number);
        }).size(40);
    }
}
