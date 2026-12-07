package tantros.ui;

import arc.Core;
import arc.Events;
import arc.scene.Element;
import arc.scene.style.TextureRegionDrawable;
import arc.scene.ui.ButtonGroup;
import arc.scene.ui.ImageButton;
import arc.scene.ui.layout.Table;
import arc.util.Log;
import arc.util.Reflect;
import mindustry.Vars;
import mindustry.game.EventType;
import mindustry.game.Team;
import mindustry.ui.Displayable;
import mindustry.ui.Styles;
import mindustry.ui.fragments.PlacementFragment;
import mindustry.world.Block;
import tantros.content.recipes.TantrosRecipes;
import tantros.type.Recipe;
import tantros.world.blocks.production.RecipeCrafter;

import static mindustry.Vars.*;

public class RecipePlacementFragmentHook {

    public RecipePlacementFragmentHook(){

    }

    public void load(){
        Events.on(EventType.ClientLoadEvent.class, (e)->this.hook());
        Events.on(EventType.WorldLoadEvent.class, (e)->Core.app.post(()->Core.app.post(this::hook)));
        Events.on(EventType.UnlockEvent.class, (e)->{
            if(e.content instanceof Block){
                this.hook();
            }
        });
    }

    public void hook(){
        try {
            Table topTable = Reflect.get(PlacementFragment.class, Vars.ui.hudfrag.blockfrag, "topTable");
            Runnable previous = Reflect.get(Element.class, topTable.getChildren().first(), "update");
            Log.info(topTable);
            topTable.getChildren().first().update(()->{

                try {
                    Displayable hovered = Reflect.get(PlacementFragment.class, Vars.ui.hudfrag.blockfrag, "hover");
                    Block menuHoverBlock = Reflect.get(PlacementFragment.class, Vars.ui.hudfrag.blockfrag, "menuHoverBlock");
                    boolean wasHovered = Reflect.get(PlacementFragment.class, Vars.ui.hudfrag.blockfrag, "wasHovered");
                    Object lastDisplayState = Reflect.get(PlacementFragment.class, Vars.ui.hudfrag.blockfrag, "lastDisplayState");
                    Team lastTeam = Reflect.get(PlacementFragment.class, Vars.ui.hudfrag.blockfrag, "lastTeam");

                    //find current hovered thing
                    Block displayBlock = menuHoverBlock != null ? menuHoverBlock : control.input.block;
                    Object displayState = displayBlock != null ? displayBlock : hovered;
                    boolean isHovered = displayBlock == null; //use hovered thing if displayblock is null

                    previous.run();

                    //don't refresh unnecessarily
                    //refresh only when the hover state changes, or the displayed block changes
                    if(wasHovered == isHovered && lastDisplayState == displayState && lastTeam == player.team()) return;

                    Element element = topTable.getChildren().first();
                    if(element instanceof Table table){
                        table.row();
                        table.collapser((t)->{
                            ButtonGroup<ImageButton> group = new ButtonGroup<>();
                            group.setMinCheckCount(1);
                            if(displayBlock instanceof RecipeCrafter recipeCrafter){
                                int count = 0;
                                for(Recipe recipe: recipeCrafter.recipes){
                                    if(count > 5) t.row();
                                    ImageButton button = t.button(
                                            RecipeCrafter.recipeIcon(recipe),
                                            Styles.selecti,
                                            ()->{
                                                recipeCrafter.lastConfig = recipe;
                                            }
                                    ).size(32f).group(group).get();
                                    button.resizeImage(16f);
                                    button.update(()->{
                                        button.setChecked(recipe == recipeCrafter.lastConfig);
                                    });
                                    count++;
                                }
                                if(recipeCrafter.lastConfig instanceof Recipe recipe && !recipeCrafter.recipes.contains(recipe)) {
                                    if (!recipeCrafter.recipes.isEmpty()) {
                                        recipeCrafter.lastConfig = recipeCrafter.recipes.first();
                                    }
                                }
                            }
                                },
                                ()-> displayBlock instanceof RecipeCrafter && displayBlock == control.input.block
                                );
                    }
                } catch (Exception e){
                    Log.err("Failed to Run Hook in Placement Fragment", e);
                    previous.run();
                }
            });
        } catch (Exception e){
            Log.err("Failed to Hook into Placement Fragment", e);
        }
    }
}
