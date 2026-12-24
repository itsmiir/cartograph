package com.miir.cartograph.client.screen;

import com.ibm.icu.text.Collator;
import com.miir.cartograph.client.gui.components.PaintableViewportComponent;
import com.mojang.blaze3d.platform.NativeImage;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome.ColorMappingData;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import org.jspecify.annotations.Nullable;

import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;
import java.util.List;

public class WorldPainterScreen extends Screen {

    private static final float LEFT_GUTTER_WIDTH = 0f;
    private static final int LEFT_GUTTER_MIN_WIDTH = 150;

    private static final int BIG_SPACING = 8;
    private static final int SMALL_SPACING = 4;

    private final int LEFT_GUTTER_HEADER_HEIGHT = 36;
    private final int LEFT_GUTTER_FOOTER_HEIGHT = 36;

    private LinearLayout layout;
    private LinearLayout leftGutter;

    private final CreateWorldScreen parent;
    private final WorldCreationContext context;

    private final Registry<Biome> biomes;
    private WorldPainterScreen.BiomeList list;
    private @Nullable Holder<Biome> activeBiome;

    public HashMap<ResourceKey<Biome>, Integer> biomeMapping;


    private PaintableViewportComponent viewport;


    public WorldPainterScreen(CreateWorldScreen parent, WorldCreationContext context) {
        super(Component.translatable("createWorld.customize.cartograph"));
        this.parent = parent;
        this.context = context;
        this.biomes = context.worldgenLoadContext().lookupOrThrow(Registries.BIOME);
        this.activeBiome = this.biomes.get(Biomes.PLAINS).or(() -> this.biomes.listElements().findAny()).orElse(null);
        this.buildBiomeMapping();
    }

    @Override
    protected void init() {
        this.layout = LinearLayout.horizontal().spacing(BIG_SPACING);
        this.layout.defaultCellSetting().alignHorizontallyCenter().alignVerticallyMiddle();
        this.buildLeftGutter();
        this.buildViewport();

        this.layout.visitWidgets(this::addRenderableWidget);
        this.repositionElements();
    }

    protected void buildLeftGutter() {
        LinearLayout leftGutter = this.layout.addChild(LinearLayout.vertical().spacing(SMALL_SPACING));
        leftGutter.defaultCellSetting().alignVerticallyMiddle();
        leftGutter.defaultCellSetting().alignHorizontallyCenter();
        LinearLayout header = leftGutter.addChild(LinearLayout.vertical().spacing(SMALL_SPACING));
        header.defaultCellSetting().alignVerticallyMiddle();
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(this.getLeftGutterWidth(), (this.LEFT_GUTTER_HEADER_HEIGHT) / 2 - SMALL_SPACING, this.getTitle(), this.font));
        EditBox search = header.addChild(new EditBox(this.font, this.getLeftGutterWidth(), (this.LEFT_GUTTER_HEADER_HEIGHT) / 2 - SMALL_SPACING, Component.empty()));

        WorldPainterScreen.BiomeList biomeList = new WorldPainterScreen.BiomeList(LEFT_GUTTER_HEADER_HEIGHT, this.getListHeight());
        search.setResponder(biomeList::filterEntries);
        this.list = leftGutter.addChild(biomeList);
        list.setSelected(this.list.children().stream().filter(e -> Objects.equals(e.biome, this.activeBiome)).findFirst().orElse(null));

        LinearLayout footer = leftGutter.addChild(LinearLayout.vertical().spacing(SMALL_SPACING));
        footer.defaultCellSetting().alignHorizontallyCenter();
        footer.defaultCellSetting().alignVerticallyMiddle();
        footer.addChild(Button.builder(Component.translatable("createWorld.customize.cartograph.generate"), button -> this.generate()).width(this.getLeftGutterWidth()).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).width(this.getLeftGutterWidth()).build());
    }

    protected void buildViewport() {
        PaintableViewportComponent component = new PaintableViewportComponent(this.minecraft, 0, 0, this.getContentHeight());
        this.layout.addChild(component);
        this.viewport = component;
        this.viewport.currentColor = this.biomeMapping.get(this.activeBiome.unwrapKey().get());
    }

    @Override
    protected void repositionElements() {
        this.layout.setX(BIG_SPACING);
        this.layout.arrangeElements();

        this.list.updateSizeAndPosition(this.getLeftGutterWidth(), this.getListHeight(), BIG_SPACING, LEFT_GUTTER_HEADER_HEIGHT);
    }

    protected int getLeftGutterWidth() {
        return Mth.ceil(Math.max(this.width * LEFT_GUTTER_WIDTH, LEFT_GUTTER_MIN_WIDTH)) - BIG_SPACING;
    }
    protected int getContentHeight() {
        return this.height - BIG_SPACING * 2;
    }
    protected int getListHeight() {
        return this.height - LEFT_GUTTER_FOOTER_HEIGHT - SMALL_SPACING * 2 - LEFT_GUTTER_HEADER_HEIGHT - SMALL_SPACING * 2;
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }

    public void generate() {
//        NativeImage image = this.viewport.getPainting();
//        try {
//            image.writeToFile(new File(""));
//        } catch (IOException ioe) {
//            System.err.println("Couldn't write image file.");
//        }
        this.minecraft.gui.setScreen(parent);
    }

    private void buildBiomeMapping() {
//        first use novoatlas biome mappings
        this.biomeMapping = new HashMap<>();
        Registry<ColorMappingData> registry = this.context.worldgenLoadContext().lookupOrThrow(NovoAtlasRegistries.COLOR_MAPPING);
        registry.forEach((data -> data.biomes().forEach(((colorString, biomeHolder) -> {
            if (biomeHolder.isPresent() && biomeHolder.get().unwrapKey().isPresent()) {
                int color = Integer.parseInt(colorString.substring(1), 16);
                ResourceKey<Biome> biomeKey = biomeHolder.get().unwrapKey().get();
                this.biomeMapping.put(biomeKey, 0xFF_000000 | color);
            }
        }))));
//        fill the rest of the biomes
        this.biomes.listElementIds().forEach((biomeKey -> {
            if (!this.biomeMapping.containsKey(biomeKey)) {
                this.biomeMapping.put(biomeKey, 0xFF_000000 | biomeKey.hashCode()); // mask alpha channel
            }
        }));


    }

    private class BiomeList extends ObjectSelectionList<WorldPainterScreen.BiomeList.Entry> {
        private BiomeList(int headerHeight, int contentHeight) {
            super(
                    WorldPainterScreen.this.minecraft,
                    WorldPainterScreen.this.getLeftGutterWidth(),
                    contentHeight,
                    headerHeight,
                    15
            );
            this.filterEntries("");
        }

        @Override
        public int getRowWidth() {
            return this.getWidth();
        }

        @Override
        protected int scrollBarX() {
            return this.getRowRight() - scrollbarWidth();
        }

        private void filterEntries(final String filter) {
            Collator localeCollator = Collator.getInstance(Locale.getDefault());
            String lowercaseFilter = filter.toLowerCase(Locale.ROOT);
            List<WorldPainterScreen.BiomeList.Entry> list = WorldPainterScreen.this.biomes
                    .listElements()
                    .map(Entry::new)
                    .sorted(Comparator.comparing(e -> e.name.getString(), localeCollator))
                    .filter(entry -> filter.isEmpty() || entry.name.getString().toLowerCase(Locale.ROOT).contains(lowercaseFilter))
                    .toList();
            this.replaceEntries(list);
            this.refreshScrollAmount();
        }

        public void setSelected(final WorldPainterScreen.BiomeList.@Nullable Entry selected) {
            super.setSelected(selected);
            if (selected != null) {
                WorldPainterScreen.this.activeBiome = selected.biome;
                if (WorldPainterScreen.this.viewport != null) {
                    WorldPainterScreen.this.viewport.currentColor = WorldPainterScreen.this.biomeMapping.get(selected.biome.key());
                    System.out.println(Integer.toHexString(WorldPainterScreen.this.biomeMapping.get(selected.biome.key())));

                }
            }
        }

        private class Entry extends ObjectSelectionList.Entry<WorldPainterScreen.BiomeList.Entry> {
            private final Holder.Reference<Biome> biome;
            private final Component name;

            public Entry(final Holder.Reference<Biome> biome) {
                this.biome = biome;
                Identifier id = biome.key().identifier();
                String translationKey = id.toLanguageKey("biome");
                if (Language.getInstance().has(translationKey)) {
                    this.name = Component.translatable(translationKey);
                } else {
                    this.name = Component.literal(id.toString());
                }
            }

            @Override
            public Component getNarration() {
                return Component.translatable("narrator.select", this.name);
            }

            @Override
            public void extractContent(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final boolean hovered, final float a) {
                graphics.text(WorldPainterScreen.this.font, this.name, this.getContentX() + 5, this.getContentY() + 2, 0xFF_00_00_00 | WorldPainterScreen.this.biomeMapping.get(this.biome.key()));
            }

            @Override
            public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
                WorldPainterScreen.BiomeList.this.setSelected(this);
                return super.mouseClicked(event, doubleClick);
            }
        }
    }
}
