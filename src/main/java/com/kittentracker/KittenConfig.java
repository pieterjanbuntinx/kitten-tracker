/*
 * Copyright (c) 2018, Nachtmerrie <https://github.com/Nachtmerrie>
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
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(KittenConfig.CONFIG_GROUP)
public interface KittenConfig extends Config
{
    String CONFIG_GROUP = "kittenConfig";

    @ConfigItem(
        keyName = "kittenOverlay",
        name = "Display kitten overlay",
        description = "Displays a countdown for your kitten to grow into a cat",
        position = 1
    )
    default boolean kittenOverlay()
    {
        return true;
    }

    @ConfigItem(
        keyName = "catOverlay",
        name = "Display cat overlay",
        description = "Displays a countdown for your cat to grow into an overgrown cat",
        position = 2
    )
    default boolean catOverlay()
    {
        return true;
    }

    @ConfigItem(
        keyName = "kittenHungryOverlay",
        name = "Display kitten hunger",
        description = "Displays a countdown until your kitten leaves you for being underfed",
        position = 3
    )
    default boolean kittenHungryOverlay()
    {
        return true;
    }

    @ConfigItem(
        keyName = "kittenAttentionOverlay",
        name = "Display kitten attention",
        description = "Displays a countdown until your kitten leaves you for being neglectful",
        position = 4
    )
    default boolean kittenAttentionOverlay()
    {
        return true;
    }

    @ConfigItem(
        keyName = "kittenNotifications",
        name = "Display kitten notifications",
        description = "Displays a notification when your kitten is hungry or requires attention",
        position = 5
    )
    default boolean kittenNotifications()
    {
        return true;
    }

    @ConfigItem(
        keyName = "kittenDisplaySeconds",
        name = "Display seconds in kitten timers",
        description = "Displays seconds in the timers for your kittens",
        position = 6
    )
    default boolean displaySeconds()
    {
        return true;
    }

    @ConfigItem(
        keyName = "highlightFollower",
        name = "Highlight follower",
        description = "Outlines the kitten when it needs attention",
        position = 7
    )
    default boolean highlightFollower()
    {
        return true;
    }

    @ConfigItem(
        keyName = "highlightFood",
        name = "Highlight food",
        description = "Highlights feedable food in the inventory when the kitten is hungry",
        position = 8
    )
    default boolean highlightFood()
    {
        return true;
    }

    @ConfigItem(
        keyName = "highlightWool",
        name = "Highlight ball of wool",
        description = "Highlights a ball of wool in the inventory when the kitten needs attention",
        position = 9
    )
    default boolean highlightWool()
    {
        return true;
    }

    @ConfigItem(
        keyName = "highlightColor",
        name = "Highlight color",
        description = "Colour used for care highlights before the final warning",
        position = 10
    )
    default Color highlightColor()
    {
        return Color.ORANGE;
    }
}
