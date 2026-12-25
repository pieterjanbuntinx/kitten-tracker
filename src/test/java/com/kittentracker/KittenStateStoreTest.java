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

import net.runelite.client.config.ConfigManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class KittenStateStoreTest
{
    @Mock
    private ConfigManager configManager;

    private KittenStateStore store;

    @Before
    public void before()
    {
        store = new KittenStateStore(configManager);
    }

    @Test
    public void loadReturnsNullWhenNoKittenIsSaved()
    {
        assertNull(store.load());
    }

    @Test
    public void loadReadsLegacyProgressKeys()
    {
        when(configManager.getConfiguration("kittenConfig", "felineId", Integer.class)).thenReturn(5596);
        when(configManager.getConfiguration("kittenConfig", "growthTicksAlive", Integer.class)).thenReturn(11);
        when(configManager.getConfiguration("kittenConfig", "nextHungryTick", Integer.class)).thenReturn(15);
        when(configManager.getConfiguration("kittenConfig", "nextAttentionTick", Integer.class)).thenReturn(24);
        when(configManager.getConfiguration("kittenConfig", "lastAttentionType")).thenReturn("MULTIPLE_STROKES");
        when(configManager.getConfiguration("kittenConfig", "lastAttentionGrowthSeconds", Long.class)).thenReturn(900L);

        KittenState.Progress progress = store.load();

        assertEquals(5596, progress.getFelineId());
        assertEquals(11, progress.getGrowthTicksAlive());
        assertEquals(15, progress.getNextHungryTick());
        assertEquals(24, progress.getNextAttentionTick());
        assertEquals(KittenAttentionType.MULTIPLE_STROKES, progress.getLastAttentionType());
        assertEquals(900L, progress.getLastAttentionAtGrowthSeconds());
    }

    @Test
    public void loadDefaultsMissingAndInvalidAttentionFields()
    {
        when(configManager.getConfiguration("kittenConfig", "felineId", Integer.class)).thenReturn(5591);
        when(configManager.getConfiguration("kittenConfig", "growthTicksAlive", Integer.class)).thenReturn(4);
        when(configManager.getConfiguration("kittenConfig", "lastAttentionType")).thenReturn("NOT_A_TYPE");

        KittenState.Progress progress = store.load();

        assertEquals(5591, progress.getFelineId());
        assertEquals(4, progress.getGrowthTicksAlive());
        assertEquals(0, progress.getNextHungryTick());
        assertEquals(0, progress.getNextAttentionTick());
        assertEquals(KittenAttentionType.NEW_KITTEN, progress.getLastAttentionType());
        assertEquals(-1L, progress.getLastAttentionAtGrowthSeconds());
    }

    @Test
    public void saveWritesEveryStateKey()
    {
        KittenState.Progress progress = new KittenState.Progress(5596, 11, 15, 24,
            KittenAttentionType.SINGLE_STROKE, 450L);

        store.save(progress);

        verify(configManager).setConfiguration("kittenConfig", "felineId", 5596);
        verify(configManager).setConfiguration("kittenConfig", "growthTicksAlive", 11);
        verify(configManager).setConfiguration("kittenConfig", "nextHungryTick", 15);
        verify(configManager).setConfiguration("kittenConfig", "nextAttentionTick", 24);
        verify(configManager).setConfiguration("kittenConfig", "lastAttentionType", "SINGLE_STROKE");
        verify(configManager).setConfiguration("kittenConfig", "lastAttentionGrowthSeconds", 450L);
    }
}
