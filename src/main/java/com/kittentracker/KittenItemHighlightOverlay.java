/*
 * Copyright (c) 2026, DataHoarder6
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.kittentracker;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

/**
 * Outlines feedable food while the kitten is hungry and a ball of wool while it needs attention.
 */
class KittenItemHighlightOverlay extends WidgetItemOverlay
{
    private final KittenPlugin plugin;
    private final KittenConfig config;
    private final ItemManager itemManager;

    @Inject
    KittenItemHighlightOverlay(KittenPlugin plugin, KittenConfig config, ItemManager itemManager)
    {
        this.plugin = plugin;
        this.config = config;
        this.itemManager = itemManager;
        showOnInterfaces(InterfaceID.INVENTORY);
    }

    @Override
    public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem widgetItem)
    {
        final int canonicalItemId = itemManager.canonicalize(itemId);
        final KittenState.CareLevel hungerLevel = plugin.getHungerCareLevel();
        final KittenState.CareLevel attentionLevel = plugin.getAttentionCareLevel();

        final boolean highlightFood = hungerLevel != KittenState.CareLevel.NONE
            && config.highlightFood() && KittenFood.isFeedable(canonicalItemId);
        final boolean highlightWool = attentionLevel != KittenState.CareLevel.NONE
            && config.highlightWool() && canonicalItemId == ItemID.BALL_OF_WOOL;

        if (!highlightFood && !highlightWool)
        {
            return;
        }

        final boolean finalWarning = (highlightFood && hungerLevel == KittenState.CareLevel.FINAL)
            || (highlightWool && attentionLevel == KittenState.CareLevel.FINAL);
        final Color color = finalWarning ? Color.RED : config.highlightColor();

        final BufferedImage outline = itemManager.getItemOutline(itemId, widgetItem.getQuantity(), color);
        final Rectangle bounds = widgetItem.getCanvasBounds();
        graphics.drawImage(outline, bounds.x, bounds.y, null);
    }
}
