package tantros.logic;

import arc.scene.ui.TextField;
import arc.scene.ui.layout.Table;
import arc.util.Strings;

public class NumberInputDisplay extends BaseDisplay{

    public double number = 0;

    public Table hostTable;

    public NumberInputDisplay(Table hostTable){
        this.hostTable = hostTable;
    }

    @Override
    public void build(Table table){
        table.clearChildren();

        table.button("+", ()->{
            number += 10;
            build(table);
        });
        field(table, Double.toString(number), (s)-> number = Strings.parseDouble(s, number)).padRight(3).padLeft(3).get().setFilter(TextField.TextFieldFilter.floatsOnly);
        table.button("-", ()->{
            number -= 10;
            build(table);
        });

    }

    public void rebuild(){
        if(hostTable != null){
            hostTable.clearChildren();
            this.build(hostTable);
        }
    }
}
