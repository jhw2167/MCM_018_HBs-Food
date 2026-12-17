package com.holybuckets.food.client;

import com.holybuckets.food.config.BonusEffect;
import com.holybuckets.food.config.ModConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OverlayFoodPage {

    private static final float ICON_SCALE = 1.5f;
    private static final float TEXT_SCALE = 0.8f;
    private static final int LINE_GAP = 1;
    private static final int ICON_NAME_GAP = 2;
    private static final int SECTION_GAP = 2;
    private static final int NAME_COLOR = 0xFFFFFF;
    private static final int GROUP_COLOR = 0x55FFFF;
    private static final int BONUS_COLOR = 0x55FF55;
    private static final int PENALTY_COLOR = 0xFF5555;
    private static final int NONE_COLOR = 0xAAAAAA;
    private static final String BULLET = "- ";
    private static final String LANG = "journal.hbs_food.";

    private record Line(Component text, int color) {
    }

    private final Item food;
    private final ItemStack stack;

    public OverlayFoodPage(Item food) {
        this.food = food;
        this.stack = new ItemStack(food);
    }

    public Item getFood() {
        return food;
    }

    public int getHeight(Font font) {
        return measureHeight(font, buildLines().size());
    }

    public void draw(GuiGraphics g, Font font, int edgeX, int y, boolean right) {
        List<Line> lines = buildLines();
        int iconSize = Math.round(16 * ICON_SCALE);

        int iconX = right ? edgeX - iconSize : edgeX;
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(iconX, y, 0.0F);
        pose.scale(ICON_SCALE, ICON_SCALE, 1.0F);
        g.renderItem(stack, 0, 0);
        pose.popPose();

        float lineY = y + iconSize + ICON_NAME_GAP;
        drawScaled(g, font, stack.getHoverName(), NAME_COLOR, edgeX, lineY, right);
        lineY += lineStep(font) + SECTION_GAP;

        for (Line line : lines) {
            drawScaled(g, font, line.text(), line.color(), edgeX, lineY, right);
            lineY += lineStep(font);
        }
    }

    private List<Line> buildLines() {
        ModConfig config = ModConfig.getInstance();
        List<Line> lines = new ArrayList<>();
        addGroupLines(lines, config);
        addTagLines(lines, config);
        if (lines.isEmpty()) lines.add(line(Component.translatable(LANG + "none"), NONE_COLOR));
        return lines;
    }

    private void addGroupLines(List<Line> lines, ModConfig config) {
        List<String> groups = config.getFoodGroups(food);
        if (groups.isEmpty()) return;
        if (!config.isEligibleForBonusEffect(food)) {
            lines.add(line(Component.translatable(LANG + "too_light", String.join(", ", groups)), NONE_COLOR));
            return;
        }

        int levelIncrease = config.getRobustLevelIncrease(food);
        for (String group : groups) {
            List<BonusEffect> bonuses = config.getFoodGroupEffects(group);
            if (bonuses.isEmpty()) {
                lines.add(line(Component.literal(group), GROUP_COLOR));
                continue;
            }
            MutableComponent effects = Component.empty();
            for (int i = 0; i < bonuses.size(); i++) {
                if (i > 0) effects.append(", ");
                effects.append(effectName(bonuses.get(i).withLevelIncrease(levelIncrease)));
            }
            lines.add(line(Component.translatable(LANG + "group", group, effects), GROUP_COLOR));
        }
    }

    private void addTagLines(List<Line> lines, ModConfig config) {
        if (config.isRobustFood(food)) {
            lines.add(line(tagLine("robust", config.getRobustLevelIncrease(food)), BONUS_COLOR));
        }
        if (config.isLingeringFood(food)) {
            lines.add(line(tagLine("lingering", formatNumber(config.getLingeringFoodBonusMultiplier())), BONUS_COLOR));
        }
        float regen = config.isFoodRegenCapEnabled() ? config.getHealthRegen(food) : 0f;
        if (regen > 0f) {
            lines.add(line(tagLine("healthful", formatNumber(regen / 2f)), BONUS_COLOR));
        }
        if (config.isQuickFood(food)) {
            lines.add(line(tagLine("quick", formatNumber(config.getEatSpeedModifier(food))), BONUS_COLOR));
        }
        if (config.isSlowFood(food)) {
            lines.add(line(tagLine("slow", formatNumber(1f / config.getEatSpeedModifier(food))), PENALTY_COLOR));
        }
    }

    private static Line line(Component text, int color) {
        return new Line(Component.literal(BULLET).append(text), color);
    }

    private static Component tagLine(String tag, Object value) {
        return Component.translatable(LANG + tag, Component.translatable("tooltip.hbs_food.tag." + tag), value);
    }

    private static Component effectName(BonusEffect bonus) {
        MutableComponent name = Component.translatable(bonus.effect.getDescriptionId());
        int level = bonus.effectLevel + 1;
        if (level > 1) name.append(" ").append(Component.translatable("enchantment.level." + level));
        return name;
    }

    private static int measureHeight(Font font, int lineCount) {
        int iconSize = Math.round(16 * ICON_SCALE);
        return iconSize + ICON_NAME_GAP + SECTION_GAP + (int) Math.ceil((lineCount + 1) * lineStep(font));
    }

    private static float lineStep(Font font) {
        return (font.lineHeight + LINE_GAP) * TEXT_SCALE;
    }

    private static void drawScaled(GuiGraphics g, Font font, Component text, int color, float anchorX, float y, boolean right) {
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(anchorX, y, 200.0F);
        pose.scale(TEXT_SCALE, TEXT_SCALE, 1.0F);
        int x = right ? -font.width(text) : 0;
        g.drawString(font, text, x, 0, color, true);
        pose.popPose();
    }

    private static String formatNumber(float value) {
        String text = String.format(Locale.ROOT, "%.2f", value);
        if (text.contains(".")) text = text.replaceAll("0+$", "").replaceAll("\\.$", "");
        return text;
    }

}
