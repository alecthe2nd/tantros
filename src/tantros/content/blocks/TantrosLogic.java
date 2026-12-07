package tantros.content.blocks;

import arc.Events;
import arc.graphics.Color;
import arc.util.Log;
import mindustry.Vars;
import mindustry.content.Items;
import mindustry.entities.part.RegionPart;
import mindustry.game.EventType;
import mindustry.graphics.Layer;
import mindustry.type.Category;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlockParts;
import mindustry.world.draw.DrawDefault;
import mindustry.world.draw.DrawRegion;
import mindustry.world.draw.DrawSideRegion;
import mindustry.world.meta.BuildVisibility;
import mindustry.world.meta.StatUnit;
import tantros.graphics.TantrosPal;
import tantros.logic.SignalGraph;
import tantros.logic.operations.Operations;
import tantros.type.blockConfig.AutolinkConfig;
import tantros.type.blockConfig.logic.*;
import tantros.type.blockConfig.OperationConfig;
import tantros.type.blockInput.LinkStateInput;
import tantros.type.blockInput.NumberInputInput;
import tantros.type.blockInput.OperationDisplayInput;
import tantros.type.blockInput.SignalParserInput;
import tantros.type.buildingState.logic.signalling.NodeLinkState;
import tantros.type.effect.DisplaysStats;
import tantros.type.effect.logic.*;
import tantros.type.effect.projector.range.HasRange;
import tantros.type.effect.projector.range.RangeConfig;
import tantros.type.buildConfig.AddUnitConfig;
import tantros.type.buildingState.logic.OneLink;
import tantros.type.effect.IsBuilding;
import tantros.type.effect.IsWalkable;
import tantros.type.effect.projector.range.RangeState;
import tantros.world.blocks.BlockExtended;
import tantros.world.draw.DrawTeamRegion;
import tantros.world.draw.extended.DrawCommandQueue;
import tantros.world.draw.extended.DrawMessage;
import tantros.world.draw.extended.DrawMultiExtended;
import tantros.world.draw.extended.DrawUnitPointers;
import tantros.world.draw.linking.*;
import tantros.world.meta.stats.TantrosStats;
import tantros.world.meta.placement.NodePlacement;

import java.util.Objects;

import static mindustry.type.ItemStack.with;

public class TantrosLogic {

    public static SignalGraph.Network baseRelayNetwork = new SignalGraph.Network(3);

    public static Block
        numberInput,
        signalDirector,
        signalSplitter,
        signalRelay,
        linkingPad,
        unitInstructor,
        buildingInterface,
        signalParser,
        signalMutator,
        signalMerger,
        inhibitorChip,
        debugSignalDisplay
        ;

    public static void load(){

        numberInput = new BlockExtended("number-input"){{
            requirements(Category.logic, with(Items.copper, 5, Items.lead, 5));

            health = 80;

            size = 1;

            BeamLinkConfig beamLinkConfig = new BeamLinkConfig();
            beamLinkConfig.setAll(true);
            this.putBlockConfig(beamLinkConfig);

            SignalOutputConfig outputConfig = new SignalOutputConfig();
            outputConfig.bandwidth = 1;
            this.putBlockConfig(outputConfig);

            inputs.add(new NumberInputInput());

            rotateDraw = false;
            //regionRotated1 = 1;
            drawer = new DrawMultiExtended(
                    new DrawRegion(),
                    //new DrawSideRegion(),
                    new DrawLinkBeams(beamLinkConfig){{
                        laserColor1 = TantrosPal.logicLight;
                        laserColor2 = TantrosPal.logic;
                    }}
            );

            effect(new IsBuilding());
            effect(new EmitsNumberSetting(beamLinkConfig, outputConfig));
            effect(new HasSendsSignalsStat(outputConfig, beamLinkConfig));
        }};

        signalDirector = new BlockExtended("signal-director"){{
            requirements(Category.logic, with(Items.lead, 10, Items.oxide, 10));

            health = 80;

            size = 1;

            BeamLinkConfig beamLinkConfig = new BeamLinkConfig();
            beamLinkConfig.set(true, false, false, false);
            this.putBlockConfig(beamLinkConfig);

            SignalOutputConfig outputConfig = new SignalOutputConfig();
            outputConfig.bandwidth = 3;
            this.putBlockConfig(outputConfig);

            SignalInputConfig inputConfig = new SignalInputConfig();
            inputConfig.setInv(beamLinkConfig.dir);
            inputConfig.bandwidth = outputConfig.bandwidth;
            this.putBlockConfig(inputConfig);

            rotateDraw = false;
            regionRotated1 = 1;
            drawer = new DrawMultiExtended(
                    new DrawRegion(),
                    new DrawSideRegion(),
                    new DrawLinkBeams(beamLinkConfig){{
                        laserColor1 = TantrosPal.logicLight;
                        laserColor2 = TantrosPal.logic;
                    }}
            );

            effect(new IsBuilding());
            effect(new ForwardsSignals(beamLinkConfig, outputConfig, inputConfig));
            effect(new HasSendsSignalsStat(outputConfig, beamLinkConfig));
            effect(new HasReceivesSignalsStat(inputConfig));
        }};

        signalSplitter = new BlockExtended("signal-splitter"){{
            requirements(Category.logic, with(Items.lead, 15, Items.oxide, 10));

            health = 80;

            size = 1;

            BeamLinkConfig beamLinkConfig = new BeamLinkConfig();
            beamLinkConfig.set(true, true, false, true);
            this.putBlockConfig(beamLinkConfig);

            SignalOutputConfig outputConfig = new SignalOutputConfig();
            outputConfig.bandwidth = 3;
            this.putBlockConfig(outputConfig);

            SignalInputConfig inputConfig = new SignalInputConfig();
            inputConfig.setInv(beamLinkConfig.dir);
            inputConfig.bandwidth = outputConfig.bandwidth;
            this.putBlockConfig(inputConfig);

            rotateDraw = false;
            regionRotated1 = 1;
            drawer = new DrawMultiExtended(
                    new DrawRegion(),
                    new DrawSideRegion(),
                    new DrawLinkBeams(beamLinkConfig){{
                        laserColor1 = TantrosPal.logicLight;
                        laserColor2 = TantrosPal.logic;
                    }}
            );

            effect(new IsBuilding());
            effect(new ForwardsSignals(beamLinkConfig, outputConfig, inputConfig));
            effect(new HasSendsSignalsStat(outputConfig, beamLinkConfig));
            effect(new HasReceivesSignalsStat(inputConfig));
        }};

        signalRelay = new BlockExtended("signal-relay"){{
            requirements(Category.logic, with(Items.lead, 10, Items.oxide, 10));

            health = 80;

            size = 1;

            SignalGraphConfig graphConfig = new SignalGraphConfig(baseRelayNetwork);
            this.putBlockConfig(graphConfig);

            BeamLinkConfig beamLinkConfig = new BeamLinkConfig();
            beamLinkConfig.set(true, false, false, false);
            this.putBlockConfig(beamLinkConfig);

            SignalOutputConfig outputConfig = new SignalOutputConfig();
            outputConfig.bandwidth = baseRelayNetwork.bandwidth;
            this.putBlockConfig(outputConfig);

            SignalInputConfig inputConfig = new SignalInputConfig();
            inputConfig.setInv(beamLinkConfig.dir);
            inputConfig.bandwidth = baseRelayNetwork.bandwidth;
            this.putBlockConfig(inputConfig);

            NodeLinkConfig nodeConfig = new NodeLinkConfig();
            nodeConfig.connections = 2;
            nodeConfig.syncedLink = true;
            this.putBlockConfig(nodeConfig);

            RangeConfig rangeConfig = new RangeConfig(Vars.tilesize * 10);
            this.putBlockConfig(rangeConfig);

            nodeConfig.filter = (build, other)->{
                RangeState range = rangeConfig.getState(build);
                return (range == null || range.inRange(build, other)) && Objects.equals(build.block.name, other.block.name);
            };

            AutolinkConfig autolinkConfig = new AutolinkConfig();
            autolinkConfig.autoLinkValid = nodeConfig::validLinks;
            autolinkConfig.onPlace = true;
            this.putBlockConfig(autolinkConfig);

            inputs.add(new LinkStateInput<>(NodeLinkState.class, nodeConfig));


            effect(new IsBuilding());
            effect(new HasRange(rangeConfig));
            effect(new AutolinksNodes(autolinkConfig, rangeConfig, nodeConfig));
            RelaysSignals relaysSignals = (RelaysSignals) effect(new RelaysSignals(
                    beamLinkConfig,
                    outputConfig,
                    inputConfig,
                    nodeConfig,
                    graphConfig
            ));
            effect(new DisplaysStats("relays-signals", (t)->{
                TantrosStats.displayStat(t, TantrosStats.linkConnections, nodeConfig.connections, StatUnit.none);
                TantrosStats.displayStat(t, TantrosStats.bandwidth, graphConfig.network.bandwidth, StatUnit.none);
                TantrosStats.displayStat(t, TantrosStats.linkRange, rangeConfig.maxScale, StatUnit.blocks);
            }));
            effect(new HasSendsSignalsStat(outputConfig, beamLinkConfig));
            effect(new HasReceivesSignalsStat(inputConfig));

            placement = new NodePlacement(rangeConfig);
            swapDiagonalPlacement = true;

            drawer = new DrawMultiExtended(
                    new DrawRegion(),
                    new DrawSideRegion(),
                    /*new DrawIfElse(
                            new DrawRegion("-in"),
                            new DrawRegion("-out"),
                            relaysSignals::hasLink
                    ),*/
                    new DrawLinkBeams(beamLinkConfig){{
                        laserColor1 = TantrosPal.logicLight;
                        laserColor2 = TantrosPal.logic;
                    }},
                    new DrawNodeLinkBeams(nodeConfig){{
                        laserColor1 = TantrosPal.logicLight;
                        laserColor2 = TantrosPal.logic;
                    }},
                    new DrawLinkStateConfigureRange<>(nodeConfig, rangeConfig),
                    new DrawPlacementRange(){{
                        onSelect = false;
                    }}
            );
        }};

        linkingPad = new BlockExtended("linking-pad"){{
            requirements(Category.logic, BuildVisibility.hidden, with(Items.metaglass, 30, Items.silicon, 10));
            drawer = new DrawMultiExtended(
                    new DrawDefault(),
                    new DrawTeamRegion(),
                    //drawPlace
                    new DrawPlacementRange(),
                    //drawConfig
                    new DrawLinkConfigureRange<>(OneLink.class)
            );
            size = 3;

            effect(
                    new UnitLinkSetter<>(
                            OneLink.class,
                            ()-> new OneLink((b)->b.block.configurations.containsKey(AddUnitConfig.class)),
                            new RangeConfig(4*Vars.tilesize)
                    )
            );
            effect(new IsBuilding());
            effect(new IsWalkable());
        }};

        unitInstructor = new BlockExtended("unit-instructor"){{
            requirements(Category.logic, BuildVisibility.hidden, with(Items.oxide, 20, Items.silicon, 40));
            drawer = new DrawMultiExtended(
                    new DrawRegion("-bottom"),
                    new DrawUnitPointers(),
                    new DrawDefault(),
                    new DrawTeamRegion(),
                    new DrawCommandQueue()
            );
            size = 2;

            effect(new IsBuilding());
            effect(new UnitCommandAssigner());
        }};

        debugSignalDisplay = new BlockExtended("debug-signal-display"){{
            requirements(Category.logic, BuildVisibility.sandboxOnly, with());

            targetable = false;
            privileged = true;

            SignalInputConfig inputConfig = new SignalInputConfig();
            inputConfig.bandwidth = 1;
            inputConfig.setAll(true);
            this.putBlockConfig(inputConfig);

            drawer = new DrawMultiExtended(
                    new DrawDefault(),
                    new DrawMessage()
                    );

            effect(new IsBuilding());
            effect(new DisplaysSignals(inputConfig));
            effect(new HasReceivesSignalsStat(inputConfig));
        }};

        buildingInterface = new BlockExtended("building-interface"){{
            requirements(Category.logic, with(Items.copper, 20, Items.lead, 20));

            health = 80;

            BeamLinkConfig beamLinkConfig = new BeamLinkConfig();
            beamLinkConfig.set(false, true, true, true);
            this.putBlockConfig(beamLinkConfig);

            SignalOutputConfig outputConfig = new SignalOutputConfig();
            outputConfig.bandwidth = 1;
            this.putBlockConfig(outputConfig);


            rotateDraw = false;
            regionRotated1 = 1;
            drawer = new DrawMultiExtended(
                    new DrawRegion(),
                    new DrawSideRegion(),
                    new DrawBlockParts(){{
                        parts.add(new RegionPart("-arm1"){{
                            progress = ((PartProgress)(param)->param.rotation).apply((p)->0f,(a,b)->(a < 180)?1f:0f);
                            color = new Color(1f, 1f, 1f, 0f);
                            colorTo = Color.white;
                            y = 4;
                            outline = false;
                            layer = Layer.blockAdditive;
                        }});
                        parts.add(new RegionPart("-arm2"){{
                            progress = ((PartProgress)(param)->param.rotation).apply((p)->0f,(a,b)->(a < 180)?0f:1f);
                            color = new Color(1f, 1f, 1f, 0f);
                            colorTo = Color.white;
                            y = 4;
                            outline = false;
                            layer = Layer.blockAdditive;
                        }});
                    }},
                    new DrawLinkBeams(beamLinkConfig){{
                        laserColor1 = TantrosPal.logicLight;
                        laserColor2 = TantrosPal.logic;
                    }}
            );
            size = 1;

            effect(new IsBuilding());
            effect(new SensesBuildings(beamLinkConfig, outputConfig));
            effect(new HasSendsSignalsStat(outputConfig, beamLinkConfig));

            rotate  = true;
            rotateDraw = false;
            rotateDrawEditor = false;
            noUpdateDisabled = false;

        }};

        signalParser = new BlockExtended("signal-parser"){{
            requirements(Category.logic, with(Items.copper, 20, Items.lead, 20, Items.silicon, 30));

            health = 80;

            size = 1;

            BeamLinkConfig beamLinkConfig = new BeamLinkConfig();
            beamLinkConfig.set(true, false, false, false);
            this.putBlockConfig(beamLinkConfig);

            SignalOutputConfig outputConfig = new SignalOutputConfig();
            outputConfig.bandwidth = 3;
            this.putBlockConfig(outputConfig);

            SignalInputConfig inputConfig = new SignalInputConfig();
            inputConfig.setInv(beamLinkConfig.dir);
            inputConfig.bandwidth = outputConfig.bandwidth;
            this.putBlockConfig(inputConfig);


            inputs.add(new SignalParserInput());

            rotateDraw = false;
            regionRotated1 = 1;
            drawer = new DrawMultiExtended(
                    new DrawRegion(),
                    new DrawSideRegion(),
                    new DrawLinkBeams(beamLinkConfig){{
                        laserColor1 = TantrosPal.logicLight;
                        laserColor2 = TantrosPal.logic;
                    }}
            );

            effect(new IsBuilding());
            effect(new ParsesSignals(beamLinkConfig, outputConfig, inputConfig));
            effect(new HasSendsSignalsStat(outputConfig, beamLinkConfig));
            effect(new HasReceivesSignalsStat(inputConfig));

            rotate  = true;
            rotateDraw = false;
            rotateDrawEditor = false;
            noUpdateDisabled = false;
        }};

        signalMutator = new BlockExtended("signal-mutator"){{
            requirements(Category.logic, with(Items.copper, 25, Items.lead, 25, Items.silicon, 40));

            health = 80;

            size = 1;

            OperationConfig opsConfig = new OperationConfig();
            opsConfig.add((o)->o.params == 1);
            opsConfig.add(Operations.none);

            BeamLinkConfig beamLinkConfig = new BeamLinkConfig();
            beamLinkConfig.set(true, false, false, false);
            this.putBlockConfig(beamLinkConfig);

            SignalOutputConfig outputConfig = new SignalOutputConfig();
            outputConfig.bandwidth = 3;
            this.putBlockConfig(outputConfig);

            SignalInputConfig inputConfig = new SignalInputConfig();
            inputConfig.setInv(beamLinkConfig.dir);
            inputConfig.bandwidth = outputConfig.bandwidth;
            this.putBlockConfig(inputConfig);

            inputs.add(new OperationDisplayInput(opsConfig, beamLinkConfig));

            rotateDraw = false;
            regionRotated1 = 1;
            drawer = new DrawMultiExtended(
                    new DrawRegion(),
                    new DrawSideRegion(),
                    new DrawLinkBeams(beamLinkConfig){{
                        laserColor1 = TantrosPal.logicLight;
                        laserColor2 = TantrosPal.logic;
                    }}
            );

            effect(new IsBuilding());
            effect(new OperatesOnSignals(beamLinkConfig, outputConfig, inputConfig, opsConfig));
            effect(new HasSendsSignalsStat(outputConfig, beamLinkConfig));
            effect(new HasReceivesSignalsStat(inputConfig));
        }};

        signalMerger = new BlockExtended("signal-merger"){{
            requirements(Category.logic, with(Items.copper, 30, Items.lead, 30, Items.silicon, 50));

            health = 80;

            size = 1;

            OperationConfig opsConfig = new OperationConfig();
            opsConfig.add((o)->o.params == 2);
            opsConfig.add(Operations.none);

            BeamLinkConfig beamLinkConfig = new BeamLinkConfig();
            beamLinkConfig.set(true, false, false, false);
            this.putBlockConfig(beamLinkConfig);

            SignalOutputConfig outputConfig = new SignalOutputConfig();
            outputConfig.bandwidth = 3;
            this.putBlockConfig(outputConfig);

            SignalInputConfig inputConfig = new SignalInputConfig();
            inputConfig.setInv(beamLinkConfig.dir);
            inputConfig.bandwidth = outputConfig.bandwidth;
            this.putBlockConfig(inputConfig);

            inputs.add(new OperationDisplayInput(opsConfig, beamLinkConfig));

            rotateDraw = false;
            regionRotated1 = 1;
            drawer = new DrawMultiExtended(
                    new DrawRegion(),
                    new DrawSideRegion(),
                    new DrawLinkBeams(beamLinkConfig){{
                        laserColor1 = TantrosPal.logicLight;
                        laserColor2 = TantrosPal.logic;
                    }}
            );

            effect(new IsBuilding());
            effect(new OperatesOnSignals(beamLinkConfig, outputConfig, inputConfig, opsConfig));
            effect(new DisplaysStats("sends-signals", (t)->{
                TantrosStats.displayStat(t, TantrosStats.bandwidth, outputConfig.bandwidth, StatUnit.none);
                TantrosStats.displayStat(t, TantrosStats.beamLinkRange, beamLinkConfig.range, StatUnit.blocks);
            }));
            effect(new HasReceivesSignalsStat(inputConfig));
        }};

        inhibitorChip = new BlockExtended("inhibitor-chip"){{
            requirements(Category.logic, with(Items.copper, 20, Items.oxide, 10));

            health = 80;

            SignalInputConfig inputConfig = new SignalInputConfig();
            inputConfig.bandwidth = 1;
            inputConfig.setAll(true);
            this.putBlockConfig(inputConfig);

            rotateDraw = false;
            regionRotated1 = 1;
            drawer = new DrawMultiExtended(
                    new DrawRegion(),
                    new DrawSideRegion()
            );
            size = 1;

            effect(new IsBuilding());
            effect(new InhibitsBlocksOnSignal(inputConfig));
            effect(new HasReceivesSignalsStat(inputConfig));

            rotate  = true;
            rotateDrawEditor = false;
            drawArrow = true;
            noUpdateDisabled = false;
        }};

        //TODO delete this:
        /*Events.on(EventType.ConfigEvent.class, (e)->
                Log.info("Config event detected at '" + e.tile + "' by player '"+ e.player + "' of value " + e.value + " and type " + ((e.value == null) ? "null" : e.value.getClass()))
        );*/


    }
}
