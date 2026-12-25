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

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.testing.fieldbinder.Bind;
import com.google.inject.testing.fieldbinder.BoundFieldModule;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.client.Notifier;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.overlay.OverlayManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;

@RunWith(MockitoJUnitRunner.class)
public class KittenTrackerPluginTest
{
    private static final int KITTEN_ID = 5596;
    private static final int OTHER_KITTEN_ID = 5595;
    private static final int HELL_KITTEN_ID = 5597;
    private static final int CAT_ID = 1624;

    @Mock
    @Bind
    private Client client;

    @Mock
    @Bind
    private Notifier notifier;

    @Mock
    @Bind
    private ConfigManager configManager;

    @Mock
    @Bind
    private ClientThread clientThread;

    @Mock
    @Bind
    private OverlayManager overlayManager;

    @Mock
    @Bind
    private KittenConfig config;

    @Mock
    @Bind
    private KittenOverlay overlay;

    @Mock
    @Bind
    private KittenHighlightOverlay highlightOverlay;

    @Mock
    @Bind
    private KittenItemHighlightOverlay itemHighlightOverlay;

    @Inject
    private KittenPlugin plugin;

    private final Map<String, Object> storedState = new HashMap<>();
    private final AtomicInteger followerVarp = new AtomicInteger();

    @Before
    public void before()
    {
        Guice.createInjector(BoundFieldModule.of(this)).injectMembers(this);

        lenient().when(config.kittenNotifications()).thenReturn(true);
        lenient().when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
        lenient().when(client.getVarpValue(447)).thenAnswer(invocation -> followerVarp.get());
        lenient().when(client.getPlayers()).thenReturn(Collections.emptyList());
        lenient().when(client.getItemContainer(anyInt())).thenReturn(null);

        lenient().doAnswer(invocation ->
        {
            ((Runnable) invocation.getArgument(0)).run();
            return null;
        }).when(clientThread).invokeLater(any(Runnable.class));

        lenient().when(configManager.getConfiguration(anyString(), anyString(), any(Type.class)))
            .thenAnswer(invocation -> storedState.get(invocation.getArgument(0) + "." + invocation.getArgument(1)));
        lenient().when(configManager.getConfiguration(anyString(), anyString()))
            .thenAnswer(invocation -> storedState.get(invocation.getArgument(0) + "." + invocation.getArgument(1)));
        lenient().doAnswer(invocation ->
        {
            storedState.put(invocation.getArgument(0) + "." + invocation.getArgument(1), invocation.getArgument(2));
            return null;
        }).when(configManager).setConfiguration(anyString(), anyString(), any(Object.class));
        lenient().doAnswer(invocation ->
        {
            storedState.put(invocation.getArgument(0) + "." + invocation.getArgument(1), invocation.getArgument(2));
            return null;
        }).when(configManager).setConfiguration(anyString(), anyString(), anyString());
    }

    private void startPlugin()
    {
        plugin.startUp();
    }

    private void setFollower(int followerId)
    {
        followerVarp.set(followerId << 16);
        VarbitChanged event = new VarbitChanged();
        event.setVarpId(447);
        plugin.onVarbitChanged(event);
    }

    private void gameState(GameState state)
    {
        GameStateChanged event = new GameStateChanged();
        event.setGameState(state);
        plugin.onGameStateChanged(event);
    }

    private void gameMessage(String message)
    {
        ChatMessage event = new ChatMessage();
        event.setType(ChatMessageType.GAMEMESSAGE);
        event.setMessage(message);
        plugin.onChatMessage(event);
    }

    private static void assertNear(long expected, long actual)
    {
        assertTrue("expected " + expected + " but was " + actual, Math.abs(expected - actual) <= 2000);
    }

    @Test
    public void pluginLoadedWhileLoggedInTracksExistingKitten()
    {
        followerVarp.set(KITTEN_ID << 16);
        startPlugin();

        assertTrue(plugin.playerHasFollower());
        assertTrue(plugin.isKitten());
        assertNear(120L * 90 * 1000, plugin.getTimeUntilFullyGrown());
    }

    @Test
    public void progressAndStrokeDeadlinesSurviveLogoutAndLogin()
    {
        startPlugin();
        setFollower(KITTEN_ID);
        gameMessage("You softly stroke your cat.");

        assertEquals(16, storedState.get("kittenConfig.nextAttentionTick"));
        assertEquals("SINGLE_STROKE", storedState.get("kittenConfig.lastAttentionType"));
        assertNear(16L * 90 * 1000, plugin.getTimeBeforeNeedingAttention());

        gameState(GameState.LOGIN_SCREEN);
        followerVarp.set(0);
        assertFalse(plugin.playerHasFollower());

        gameState(GameState.LOGGED_IN);
        setFollower(KITTEN_ID);

        assertTrue(plugin.isKitten());
        assertEquals(16, storedState.get("kittenConfig.nextAttentionTick"));
        assertNear(16L * 90 * 1000, plugin.getTimeBeforeNeedingAttention());
    }

    @Test
    public void worldHopSavesProgressAndRestoresIt()
    {
        startPlugin();
        setFollower(KITTEN_ID);
        gameMessage("You softly stroke your cat.");

        gameState(GameState.HOPPING);
        assertFalse(plugin.playerHasFollower());
        assertEquals(KITTEN_ID, storedState.get("kittenConfig.felineId"));

        followerVarp.set(0);
        setFollower(KITTEN_ID);
        assertTrue(plugin.isKitten());
        assertNear(16L * 90 * 1000, plugin.getTimeBeforeNeedingAttention());
    }

    @Test
    public void hellKittenTransformationKeepsProgress()
    {
        startPlugin();
        setFollower(KITTEN_ID);
        gameMessage("You softly stroke your cat.");

        setFollower(HELL_KITTEN_ID);

        assertTrue(plugin.isKitten());
        assertEquals(16, storedState.get("kittenConfig.nextAttentionTick"));
        assertNear(16L * 90 * 1000, plugin.getTimeBeforeNeedingAttention());
    }

    @Test
    public void newKittenAfterRunAwayStartsFresh()
    {
        startPlugin();
        setFollower(KITTEN_ID);
        gameMessage("You softly stroke your cat.");
        assertEquals(16, storedState.get("kittenConfig.nextAttentionTick"));

        gameMessage("Your kitten got lonely and ran off.");
        assertEquals(0, storedState.get("kittenConfig.felineId"));

        followerVarp.set(0);
        setFollower(OTHER_KITTEN_ID);
        assertTrue(plugin.isKitten());
        assertEquals(24, storedState.get("kittenConfig.nextAttentionTick"));
        assertNear(24L * 90 * 1000, plugin.getTimeBeforeNeedingAttention());
    }

    @Test
    public void newAdultCatStartsAtAdulthood()
    {
        startPlugin();
        setFollower(KITTEN_ID);
        assertTrue(plugin.isKitten());

        setFollower(CAT_ID);

        assertTrue(plugin.isCat());
        assertEquals(120, storedState.get("kittenConfig.growthTicksAlive"));
        assertNear(100L * 90 * 1000, plugin.getTimeUntilOvergrown());
    }
}
