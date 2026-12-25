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

import javax.inject.Inject;
import net.runelite.client.config.ConfigManager;

/**
 * Reads and writes the tracker's plugin state, not its declared preferences.
 *
 * <p>The keys match the upstream plugin's stored keys so preferences and progress stay wire-compatible if the
 * Plugin Hub plugin is enabled again. New state written here is no longer a declared preference: it is plugin state
 * owned by the same config group.</p>
 */
public final class KittenStateStore
{
    static final String CONFIG_GROUP = "kittenConfig";
    static final String KEY_FELINE_ID = "felineId";
    static final String KEY_GROWTH_TICKS_ALIVE = "growthTicksAlive";
    static final String KEY_NEXT_HUNGRY_TICK = "nextHungryTick";
    static final String KEY_NEXT_ATTENTION_TICK = "nextAttentionTick";
    static final String KEY_LAST_ATTENTION_TYPE = "lastAttentionType";
    static final String KEY_LAST_ATTENTION_GROWTH_SECONDS = "lastAttentionGrowthSeconds";

    private final ConfigManager configManager;

    @Inject
    public KittenStateStore(ConfigManager configManager)
    {
        this.configManager = configManager;
    }

    public KittenState.Progress load()
    {
        final Integer felineId = configManager.getConfiguration(CONFIG_GROUP, KEY_FELINE_ID, Integer.class);
        if (felineId == null || felineId <= 0)
        {
            return null;
        }

        final Integer growthTicksAlive = configManager.getConfiguration(CONFIG_GROUP, KEY_GROWTH_TICKS_ALIVE, Integer.class);
        final Integer nextHungryTick = configManager.getConfiguration(CONFIG_GROUP, KEY_NEXT_HUNGRY_TICK, Integer.class);
        final Integer nextAttentionTick = configManager.getConfiguration(CONFIG_GROUP, KEY_NEXT_ATTENTION_TICK, Integer.class);
        final Long lastAttentionAtGrowthSeconds = configManager.getConfiguration(
            CONFIG_GROUP, KEY_LAST_ATTENTION_GROWTH_SECONDS, Long.class);

        return new KittenState.Progress(
            felineId,
            growthTicksAlive != null ? growthTicksAlive : 0,
            nextHungryTick != null ? nextHungryTick : 0,
            nextAttentionTick != null ? nextAttentionTick : 0,
            parseAttentionType(configManager.getConfiguration(CONFIG_GROUP, KEY_LAST_ATTENTION_TYPE)),
            lastAttentionAtGrowthSeconds != null ? lastAttentionAtGrowthSeconds : -1);
    }

    public void save(KittenState.Progress progress)
    {
        configManager.setConfiguration(CONFIG_GROUP, KEY_FELINE_ID, progress.getFelineId());
        configManager.setConfiguration(CONFIG_GROUP, KEY_GROWTH_TICKS_ALIVE, progress.getGrowthTicksAlive());
        configManager.setConfiguration(CONFIG_GROUP, KEY_NEXT_HUNGRY_TICK, progress.getNextHungryTick());
        configManager.setConfiguration(CONFIG_GROUP, KEY_NEXT_ATTENTION_TICK, progress.getNextAttentionTick());
        configManager.setConfiguration(CONFIG_GROUP, KEY_LAST_ATTENTION_TYPE, progress.getLastAttentionType().name());
        configManager.setConfiguration(CONFIG_GROUP, KEY_LAST_ATTENTION_GROWTH_SECONDS,
            progress.getLastAttentionAtGrowthSeconds());
    }

    private static KittenAttentionType parseAttentionType(String value)
    {
        if (value == null || value.isEmpty())
        {
            return KittenAttentionType.NEW_KITTEN;
        }
        try
        {
            return KittenAttentionType.valueOf(value);
        }
        catch (IllegalArgumentException ex)
        {
            return KittenAttentionType.NEW_KITTEN;
        }
    }
}
