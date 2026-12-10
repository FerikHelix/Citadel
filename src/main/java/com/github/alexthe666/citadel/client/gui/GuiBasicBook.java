package com.github.alexthe666.citadel.client.gui;

import com.github.alexthe666.citadel.Citadel;
import com.github.alexthe666.citadel.client.gui.data.*;
import com.github.alexthe666.citadel.recipe.SpecialRecipeInGuideBook;
import com.google.gson.JsonParser;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.apache.commons.io.IOUtils;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.io.BufferedReader;
import java.util.*;

public abstract class GuiBasicBook extends Screen {

    private static final Identifier BOOK_PAGE_TEXTURE = Identifier.parse("citadel:textures/gui/book/book_pages.png");
    private static final Identifier BOOK_BINDING_TEXTURE = Identifier.parse("citadel:textures/gui/book/book_binding.png");
    private static final Identifier BOOK_WIDGET_TEXTURE = Identifier.parse("citadel:textures/gui/book/widgets.png");
    private static final Identifier BOOK_BUTTONS_TEXTURE = Identifier.parse("citadel:textures/gui/book/link_buttons.png");
    protected final List<LineData> lines = new ArrayList<>();
    protected final List<LinkData> links = new ArrayList<>();
    protected final List<ItemRenderData> itemRenders = new ArrayList<>();
    protected final List<RecipeData> recipes = new ArrayList<>();
    protected final List<TabulaRenderData> tabulaRenders = new ArrayList<>();
    protected final List<EntityRenderData> entityRenders = new ArrayList<>();
    protected final List<EntityLinkData> entityLinks = new ArrayList<>();
    protected final List<ImageData> images = new ArrayList<>();
    protected final List<Whitespace> yIndexesToSkip = new ArrayList<>();
    private final Map<EntityType<?>, Entity> renderedEntities = new HashMap<>();
    protected ItemStack bookStack;
    protected int xSize = 390;
    protected int ySize = 320;
    protected int currentPageCounter = 0;
    protected int maxPagesFromPrinting = 0;
    protected int linesFromJSON = 0;
    protected int linesFromPrinting = 0;
    protected Identifier prevPageJSON;
    protected Identifier currentPageJSON;
    protected Identifier currentPageText = null;
    protected BookPageButton buttonNextPage;
    protected BookPageButton buttonPreviousPage;
    protected BookPage internalPage = null;
    protected Component writtenTitle = Component.empty();
    protected int preservedPageIndex = 0;
    protected Component entityTooltip;

    public GuiBasicBook(ItemStack bookStack, Component title) {
        super(title);
        this.bookStack = bookStack;
        this.currentPageJSON = getRootPage();
    }

    /**
     * Creates a reusable GUI render state for an entity.
     */
    public static EntityRenderState createEntityRenderState(Entity entity) {
        try {
            entity.getId();
        } catch (IllegalStateException ignored) {
            // Preview entities are created without being added to a level, so
            // vanilla never assigns an ID and 26.4 getId() throws on id 0.
            // Render-state extraction only uses the ID as a seed, so assign a dummy.
            entity.setId(-1);
        }
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        EntityRenderer<? super Entity, ?> renderer = dispatcher.getRenderer(entity);
        EntityRenderState state = renderer.createRenderState(entity, 1.0F);
        state.shadowPieces.clear();
        state.outlineColor = 0;
        if (state instanceof LivingEntityRenderState living) {
            living.boundingBoxWidth = living.boundingBoxWidth / living.scale;
            living.boundingBoxHeight = living.boundingBoxHeight / living.scale;
            living.eyeHeight = living.eyeHeight / living.scale;
            living.scale = 1.0F;
        }
        return state;
    }

    public void extractEntityOnScreen(GuiGraphicsExtractor graphics, int posX, int posY, float scale, boolean follow, double xRot, double yRot, double zRot, float mouseX, float mouseY, Entity entity) {
        EntityRenderState state = createEntityRenderState(entity);
        float xAngle = follow ? (float) Math.atan((posX - mouseX) / 40.0F) : 0.0F;
        float yAngle = follow ? (float) Math.atan((posY - mouseY) / 40.0F) : 0.0F;
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = (float) (180.0F + Math.toDegrees(xRot) + xAngle * 20.0F);
            living.yRot = (float) (Math.toDegrees(yRot) + xAngle * 20.0F);
            living.xRot = (float) (-Math.toDegrees(xRot) + yAngle * 20.0F);
        }
        Vector3f translation = new Vector3f(0.0F, Math.max(1.0F, state.boundingBoxHeight / 2.0F), 0.0F);
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI);
        rotation.rotateX((float) Math.toRadians(zRot));
        graphics.entity(state, scale, translation, rotation, null, posX - 45, posY - 70, posX + 45, posY + 50);
    }

    @Override
    protected void init() {
        super.init();
        playBookOpeningSound();
        addNextPreviousButtons();
        addLinkButtons();
    }

    private void addNextPreviousButtons() {
        int k = (this.width - this.xSize) / 2;
        int l = (this.height - this.ySize + 128) / 2;
        this.buttonPreviousPage = this.addRenderableWidget(new BookPageButton(this, k + 10, l + 180, false, (p_214208_1_) -> this.onSwitchPage(false), true));
        this.buttonNextPage = this.addRenderableWidget(new BookPageButton(this, k + 365, l + 180, true, (p_214205_1_) -> this.onSwitchPage(true), true));
    }

    private void addLinkButtons() {
        this.renderables.clear();
        this.clearWidgets();
        addNextPreviousButtons();
        int k = (this.width - this.xSize) / 2;
        int l = (this.height - this.ySize + 128) / 2;

        for (LinkData linkData : links) {
            if (linkData.page() == this.currentPageCounter) {
                int maxLength = Math.max(100, Minecraft.getInstance().font.width(linkData.titleText()) + 20);
                yIndexesToSkip.add(new Whitespace(linkData.page(), linkData.x() - maxLength / 2, linkData.y(), 100, 20));
                this.addRenderableWidget(new LinkButton(this, k + linkData.x() - maxLength / 2, l + linkData.y(), maxLength, 20, linkData.titleText(), linkData.displayItem(), (p_213021_1_) -> {
                    prevPageJSON = this.currentPageJSON;
                    currentPageJSON = getTextFileDirectory().withSuffix(linkData.linkedPage());
                    preservedPageIndex = this.currentPageCounter;
                    currentPageCounter = 0;
                    addNextPreviousButtons();
                }));
            }
            if (linkData.page() > this.maxPagesFromPrinting) {
                this.maxPagesFromPrinting = linkData.page();
            }
        }

        for (EntityLinkData linkData : entityLinks) {
            if (linkData.page() == this.currentPageCounter) {
                yIndexesToSkip.add(new Whitespace(linkData.page(), linkData.x() - 12, linkData.y(), 100, 20));
                this.addRenderableWidget(new EntityLinkButton(this, linkData, k, l, (p_213021_1_) -> {
                    prevPageJSON = this.currentPageJSON;
                    currentPageJSON = getTextFileDirectory().withSuffix(linkData.linkedPage());
                    preservedPageIndex = this.currentPageCounter;
                    currentPageCounter = 0;
                    addNextPreviousButtons();
                }));
            }
            if (linkData.page() > this.maxPagesFromPrinting) {
                this.maxPagesFromPrinting = linkData.page();
            }
        }
    }

    private void onSwitchPage(boolean next) {
        if (next) {
            if (currentPageCounter < maxPagesFromPrinting) {
                currentPageCounter++;
            }
        } else {
            if (currentPageCounter > 0) {
                currentPageCounter--;
            } else {
                if (this.internalPage != null && this.internalPage.parent().isPresent()) {
                    prevPageJSON = this.currentPageJSON;
                    currentPageJSON = getTextFileDirectory().withSuffix(this.internalPage.parent().orElseThrow());
                    currentPageCounter = preservedPageIndex;
                    preservedPageIndex = 0;
                }
            }
        }
        refreshSpacing();
    }

    @Override
    protected void extractBlurredBackground(GuiGraphicsExtractor graphics) {
        // Do nothing - this prevents the blur effect from being applied
    }

    @Override
    protected void extractMenuBackground(GuiGraphicsExtractor graphics) {
        // Do nothing - this prevents the dark menu background from being rendered
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        int x = guiGraphics.mouseX();
        int y = guiGraphics.mouseY();
        int bindingColor = getBindingColor();
        int bindingR = bindingColor >> 16 & 255;
        int bindingG = bindingColor >> 8 & 255;
        int bindingB = bindingColor & 255;
        int k = (this.width - this.xSize) / 2;
        int l = (this.height - this.ySize + 128) / 2;
        BookBlit.blitWithColor(guiGraphics, getBookBindingTexture(), k, l, 0, 0, xSize, ySize, xSize, ySize, bindingR, bindingG, bindingB, 255);
        BookBlit.blitWithColor(guiGraphics, getBookPageTexture(), k, l, 0, 0, xSize, ySize, xSize, ySize, 255, 255, 255, 255);
        if (internalPage == null || currentPageJSON != prevPageJSON || prevPageJSON == null) {
            internalPage = generatePage(currentPageJSON);
            if (internalPage != null) {
                refreshSpacing();
            }
        }
        if (internalPage != null) {
            writePageText(guiGraphics, x, y);
        }
        super.extractRenderState(guiGraphics);
        prevPageJSON = currentPageJSON;
        if (internalPage != null) {
            renderOtherWidgets(guiGraphics, x, y, internalPage);
        }
        if (this.entityTooltip != null) {
            guiGraphics.setTooltipForNextFrame(font, this.entityTooltip, x, y);
            entityTooltip = null;
        }
    }

    private void refreshSpacing() {
        if (internalPage != null) {
            String lang = Minecraft.getInstance().getLanguageManager().getSelected().toLowerCase();
            currentPageText = Identifier.parse(getTextFileDirectory() + lang + "/" + internalPage.textFileToReadFrom());
            try {
                var is = Minecraft.getInstance().getResourceManager().open(currentPageText);
                is.close();
            } catch (Exception e) {
                Citadel.LOGGER.warn("Could not find language file for translation, defaulting to english");
                currentPageText = Identifier.parse(getTextFileDirectory() + "en_us/" + internalPage.textFileToReadFrom());
            }

            readInPageWidgets(internalPage);
            addWidgetSpacing();
            addLinkButtons();
            readInPageText(currentPageText);
        }
    }

    private Recipe<?> getRecipeByName(Identifier registryName) {
        try {
            if (!Minecraft.getInstance().hasSingleplayerServer()) {
                return null;
            }
            RecipeManager manager = Minecraft.getInstance().getSingleplayerServer().getRecipeManager();
            ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, registryName);
            if (manager.byKey(key).isPresent()) {
                return manager.byKey(key).get().value();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void addWidgetSpacing() {
        yIndexesToSkip.clear();
        for (ItemRenderData itemRenderData : itemRenders) {
            yIndexesToSkip.add(new Whitespace(itemRenderData.page(), itemRenderData.x(), itemRenderData.y(), (int) (itemRenderData.scale() * 17), (int) (itemRenderData.scale() * 15)));
        }
        for (RecipeData recipeData : recipes) {
            Recipe<?> recipe = getRecipeByName(recipeData.recipe());
            if (recipe != null) {
                yIndexesToSkip.add(new Whitespace(recipeData.page(), recipeData.x(), recipeData.y() - (int) (recipeData.scale() * 15), (int) (recipeData.scale() * 35), (int) (recipeData.scale() * 60), true));
            }
        }
        for (ImageData imageData : images) {
            if (imageData != null) {
                yIndexesToSkip.add(new Whitespace(imageData.page(), imageData.x(), imageData.y(), (int) (imageData.scale() * imageData.width()), (int) (imageData.scale() * imageData.height() * 0.8F)));
            }
        }
        if (!writtenTitle.getString().isEmpty()) {
            yIndexesToSkip.add(new Whitespace(0, 20, 5, 70, 15));
        }
    }

    private void renderOtherWidgets(GuiGraphicsExtractor guiGraphics, int x, int y, BookPage page) {
        int k = (this.width - this.xSize) / 2;
        int l = (this.height - this.ySize + 128) / 2;

        for (ImageData imageData : images) {
            if (imageData.page() == this.currentPageCounter) {
                Identifier tex = imageData.texture();
                float scale = (float) imageData.scale();
                guiGraphics.pose().pushMatrix();
                guiGraphics.pose().translate(k + imageData.x(), l + imageData.y());
                guiGraphics.pose().scale(scale, scale);
                guiGraphics.blit(GuiPipeline.TEXTURED, tex, 0, 0, imageData.u(), imageData.v(), imageData.width(), imageData.height(), 256, 256);
                guiGraphics.pose().popMatrix();
            }
        }
        for (RecipeData recipeData : recipes) {
            if (recipeData.page() == this.currentPageCounter) {
                guiGraphics.pose().pushMatrix();
                guiGraphics.pose().translate(k + recipeData.x(), l + recipeData.y());
                float scale = (float) recipeData.scale();
                guiGraphics.pose().scale(scale, scale);
                guiGraphics.blit(GuiPipeline.TEXTURED, getBookWidgetTexture(), 0, 0, 0, 88, 116, 53, 256, 256);
                guiGraphics.pose().popMatrix();
            }
        }

        for (EntityRenderData data : entityRenders) {
            if (data.page() == this.currentPageCounter) {
                Entity model;
                try {
                    model = renderedEntities.computeIfAbsent(data.entity(), entityType -> {
                        return entityType.create(Minecraft.getInstance().level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
                    });
                } catch (Exception e) {
                    Citadel.LOGGER.warn("Failed to create entity '{}' for book rendering, skipping.", data.entity(), e);
                    continue;
                }
                if (model != null) {
                    float scale = (float) data.scale();
                    model.tickCount = Minecraft.getInstance().player.tickCount;
                    extractEntityOnScreen(guiGraphics, k + data.x(), l + data.y(), 30 * scale, data.followCursor(), data.rotX(), data.rotY(), data.rotZ(), x, y, model);
                }
            }
        }
        for (RecipeData recipeData : recipes) {
            if (recipeData.page() == this.currentPageCounter) {
                Recipe<?> recipe = getRecipeByName(recipeData.recipe());
                if (recipe != null) {
                    renderRecipe(guiGraphics, recipe, recipeData, k, l);
                }
            }
        }
        for (ItemRenderData itemRenderData : itemRenders) {
            if (itemRenderData.page() == this.currentPageCounter) {
                Holder<Item> item = itemRenderData.item();
                float scale = (float) itemRenderData.scale();
                ItemStack stack = new ItemStack(item, 1, itemRenderData.components());

                guiGraphics.pose().pushMatrix();
                guiGraphics.pose().translate(k, l);
                guiGraphics.pose().scale(scale, scale);
                guiGraphics.item(stack, itemRenderData.x(), itemRenderData.y());
                guiGraphics.pose().popMatrix();
            }
        }
    }

    protected void renderRecipe(GuiGraphicsExtractor guiGraphics, Recipe<?> recipe, RecipeData recipeData, int k, int l) {
        int playerTicks = Minecraft.getInstance().player.tickCount;
        float scale = (float) recipeData.scale();
        List<ItemStack[]> ingredients = new ArrayList<>();
        NonNullList<ItemStack> displayedStacks = NonNullList.create();
        ItemStack result = ItemStack.EMPTY;
        ContextMap context = SlotDisplayContext.fromLevel(Minecraft.getInstance().level);

        if (recipe instanceof SpecialRecipeInGuideBook special) {
            NonNullList<Ingredient> displayIngredients = special.getDisplayIngredients();
            for (Ingredient ingredient : displayIngredients) {
                ingredients.add(ingredient.getValues().stream().map(holder -> new ItemStack(holder, 1)).toArray(ItemStack[]::new));
            }
            result = special.getDisplayResultFor(displayedStacks);
        } else {
            List<RecipeDisplay> displays = recipe.display();
            if (displays.isEmpty()) {
                return;
            }
            RecipeDisplay display = displays.get(0);
            List<SlotDisplay> slots = switch (display) {
                case ShapedCraftingRecipeDisplay shaped -> shaped.ingredients();
                case ShapelessCraftingRecipeDisplay shapeless -> shapeless.ingredients();
                default -> List.of();
            };
            for (SlotDisplay slot : slots) {
                ingredients.add(slot.resolveForStacks(context).toArray(ItemStack[]::new));
            }
            result = display.result().resolveForFirstStack(context);
        }

        for (int i = 0; i < ingredients.size(); i++) {
            ItemStack[] options = ingredients.get(i);
            ItemStack stack = ItemStack.EMPTY;
            if (options.length > 0) {
                int currentIndex = (int) ((playerTicks / 20F) % options.length);
                stack = options[currentIndex];
            }
            if (!stack.isEmpty()) {
                guiGraphics.pose().pushMatrix();
                guiGraphics.pose().translate(k, l);
                guiGraphics.pose().translate((float) (recipeData.x() + (i % 3) * 20 * scale), (float) (recipeData.y() + (i / 3) * 20 * scale));
                guiGraphics.pose().scale(scale, scale);
                guiGraphics.item(stack, 0, 0);
                guiGraphics.pose().popMatrix();
            }
            displayedStacks.add(i, stack);
        }

        if (recipe instanceof SpecialRecipeInGuideBook special) {
            result = special.getDisplayResultFor(displayedStacks);
        }
        if (!result.isEmpty()) {
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate(k, l);
            float finScale = scale * 1.5F;
            guiGraphics.pose().translate(recipeData.x() + 70 * finScale, recipeData.y() + 10 * finScale);
            guiGraphics.pose().scale(finScale, finScale);
            guiGraphics.item(result, 0, 0);
            guiGraphics.pose().popMatrix();
        }
    }

    protected void writePageText(GuiGraphicsExtractor guiGraphics, int x, int y) {
        Font font = this.font;
        int k = (this.width - this.xSize) / 2;
        int l = (this.height - this.ySize + 128) / 2;
        for (LineData line : this.lines) {
            if (line.page() == this.currentPageCounter) {
                guiGraphics.text(font, line.text(), k + 10 + line.xIndex(), l + 10 + line.yIndex() * 12, getTextColor(), false);
            }
        }
        if (this.currentPageCounter == 0 && !writtenTitle.getString().isEmpty()) {
            guiGraphics.pose().pushMatrix();
            float scale = 2F;
            if (font.width(writtenTitle) > 80) {
                scale = 2.0F - Math.clamp((font.width(writtenTitle) - 80) * 0.011F, 0, 1.95F);
            }
            guiGraphics.pose().translate(k + 10, l + 10);
            guiGraphics.pose().scale(scale, scale);
            guiGraphics.text(font, writtenTitle, 0, 0, getTitleColor(), false);
            guiGraphics.pose().popMatrix();
        }
        this.buttonNextPage.setVisible(currentPageCounter < maxPagesFromPrinting);
        this.buttonPreviousPage.setVisible(currentPageCounter > 0 || !currentPageJSON.equals(this.getRootPage()));
    }

    public boolean isPauseScreen() {
        return false;
    }

    protected void playBookOpeningSound() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F));
    }

    protected void playBookClosingSound() {
    }

    protected abstract int getBindingColor();

    protected int getWidgetColor() {
        return getBindingColor();
    }

    protected int getTextColor() {
        // 26.4 text colors are ARGB: a bare RGB literal has alpha 0 (invisible)
        return 0xFF303030;
    }

    protected int getTitleColor() {
        return 0xFFBAAC98;
    }

    public abstract Identifier getRootPage();

    public abstract Identifier getTextFileDirectory();

    protected Identifier getBookPageTexture() {
        return BOOK_PAGE_TEXTURE;
    }

    protected Identifier getBookBindingTexture() {
        return BOOK_BINDING_TEXTURE;
    }

    protected Identifier getBookWidgetTexture() {
        return BOOK_WIDGET_TEXTURE;
    }

    protected void playPageFlipSound() {
    }

    @Nullable
    protected BookPage generatePage(Identifier res) {
        Optional<Resource> resource;
        BookPage page = null;
        try {
            resource = Minecraft.getInstance().getResourceManager().getResource(res);
            if (resource.isPresent()) {
                BufferedReader inputstream = resource.get().openAsReader();
                page = BookPage.CODEC.decode(JsonOps.INSTANCE, JsonParser.parseReader(inputstream)).getOrThrow().getFirst();
            }
        } catch (Exception e1) {
            e1.printStackTrace();
            return null;
        }
        return page;
    }

    protected void readInPageWidgets(BookPage page) {
        links.clear();
        itemRenders.clear();
        recipes.clear();
        tabulaRenders.clear();
        entityRenders.clear();
        images.clear();
        entityLinks.clear();
        links.addAll(page.linkedButtons());
        entityLinks.addAll(page.linkedEntities());
        itemRenders.addAll(page.itemRenders());
        recipes.addAll(page.recipes());
        tabulaRenders.addAll(page.tabulaRenders());
        entityRenders.addAll(page.entityRenders());
        images.addAll(page.images());
        writtenTitle = page.title();
    }

    protected void readInPageText(Identifier res) {
        Resource resource = null;
        int xIndex = 0;
        int actualTextX = 0;
        int yIndex = 0;
        try {
            BufferedReader bufferedreader = Minecraft.getInstance().getResourceManager().openAsReader(res);
            try {
                List<String> readStrings = IOUtils.readLines(bufferedreader);
                this.linesFromJSON = readStrings.size();
                this.lines.clear();
                List<String> splitBySpaces = new ArrayList<>();
                for (String line : readStrings) {
                    splitBySpaces.addAll(Arrays.asList(line.split(" ")));
                }
                String lineToPrint = "";
                linesFromPrinting = 0;
                int page = 0;
                for (int i = 0; i < splitBySpaces.size(); i++) {
                    String word = splitBySpaces.get(i);
                    int cutoffPoint = xIndex > 100 ? 30 : 35;
                    boolean newline = word.equals("<NEWLINE>");
                    for (Whitespace indexes : yIndexesToSkip) {
                        int indexPage = indexes.page();
                        if (indexPage == page) {
                            int buttonX = indexes.x();
                            int buttonY = indexes.y();
                            int width = indexes.width();
                            int height = indexes.height();
                            if (indexes.down()) {
                                if (yIndex >= (buttonY) / 12F && yIndex <= (buttonY + height) / 12F) {
                                    if (buttonX < 90 && xIndex < 90 || buttonX >= 90 && xIndex >= 90) {
                                        yIndex += 2;
                                    }
                                }
                            } else {
                                if (yIndex >= (buttonY - height) / 12F && yIndex <= (buttonY + height) / 12F) {
                                    if (buttonX < 90 && xIndex < 90 || buttonX >= 90 && xIndex >= 90) {
                                        yIndex++;
                                    }
                                }
                            }
                        }
                    }
                    boolean last = i == splitBySpaces.size() - 1;
                    actualTextX += word.length() + 1;
                    if (lineToPrint.length() + word.length() + 1 >= cutoffPoint || newline) {
                        linesFromPrinting++;
                        if (yIndex > 13) {
                            if (xIndex > 0) {
                                page++;
                                xIndex = 0;
                                yIndex = 0;
                            } else {
                                xIndex = 200;
                                yIndex = 0;
                            }
                        }
                        if (last) {
                            lineToPrint = lineToPrint + " " + word;
                        }
                        this.lines.add(new LineData(xIndex, yIndex, lineToPrint, page));
                        yIndex++;
                        actualTextX = 0;
                        if (newline) {
                            yIndex++;
                        }
                        lineToPrint = word.equals("<NEWLINE>") ? "" : word;
                    } else {
                        lineToPrint = lineToPrint + " " + word;
                        if (last) {
                            linesFromPrinting++;
                            this.lines.add(new LineData(xIndex, yIndex, lineToPrint, page));
                            yIndex++;
                            actualTextX = 0;
                        }
                    }
                }
                maxPagesFromPrinting = page;
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        } catch (Exception e) {
            Citadel.LOGGER.warn("Could not load in page .txt from json from page, page: {}", res);
        }
    }

    public void setEntityTooltip(Component hoverText) {
        this.entityTooltip = hoverText;
    }

    public Identifier getBookButtonsTexture() {
        return BOOK_BUTTONS_TEXTURE;
    }
}
