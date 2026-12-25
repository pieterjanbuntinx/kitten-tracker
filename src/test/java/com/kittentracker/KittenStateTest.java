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

import java.time.Instant;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class KittenStateTest
{
    private static final Instant T0 = Instant.parse("2026-01-01T00:00:00Z");
    private static final int KITTEN_ID = 5596;
    private static final int CAT_ID = 1624;

    private static void advanceTicks(KittenState state, int ticks)
    {
        for (int i = 0; i < ticks; i++)
        {
            state.advanceGrowthTick(T0.plusSeconds((long) (i + 1) * KittenState.GROWTH_TICK_IN_SECONDS));
        }
    }

    @Test
    public void newKittenStartsWithFreshDeadlines()
    {
        KittenState state = new KittenState();
        state.startNewKitten(KITTEN_ID, T0);

        assertTrue(state.isKitten());
        assertEquals(0, state.getGrowthTicksAlive());
        assertEquals(20, state.getNextHungryTick());
        assertEquals(24, state.getNextAttentionTick());
        assertEquals(120L * 90 * 1000, state.remainingUntilAdultMillis(T0));
        assertEquals(20L * 90 * 1000, state.remainingHungryMillis(T0));
        assertEquals(24L * 90 * 1000, state.remainingAttentionMillis(T0));
        assertEquals(KittenState.CareLevel.NONE, state.hungerCareLevel(T0));
        assertEquals(KittenState.CareLevel.NONE, state.attentionCareLevel(T0));
    }

    @Test
    public void partialTickCountsDownAndPausesAtNinetySeconds()
    {
        KittenState state = new KittenState();
        state.startNewKitten(KITTEN_ID, T0);

        assertEquals(1_800_000L - 30_000L, state.remainingHungryMillis(T0.plusSeconds(30)));
        // A full tick that has not advanced yet waits for the overhead text and stays one tick short.
        assertEquals(19L * 90 * 1000, state.remainingHungryMillis(T0.plusSeconds(90)));
        assertEquals(119L * 90 * 1000, state.remainingUntilAdultMillis(T0.plusSeconds(90)));
    }

    @Test
    public void progressSurvivesLogoutWithPausedTime()
    {
        KittenState state = new KittenState();
        state.startNewKitten(KITTEN_ID, T0);
        advanceTicks(state, 11);

        KittenState.Progress progress = state.toProgress();
        state.clearFollower();

        KittenState restored = KittenState.fromProgress(progress);
        // Five hours later: offline time must not advance the kitten.
        Instant login = T0.plusSeconds(5 * 3600);
        restored.restoreKitten(KITTEN_ID, login);

        assertTrue(restored.isKitten());
        assertEquals(11, restored.getGrowthTicksAlive());
        assertEquals(109L * 90 * 1000, restored.remainingUntilAdultMillis(login));
        assertEquals(9L * 90 * 1000, restored.remainingHungryMillis(login));
        assertEquals(24, restored.getNextAttentionTick());
    }

    @Test
    public void newCatStartsAtAdulthoodSoOvergrownCountdownIsTwoAndAHalfHours()
    {
        KittenState state = new KittenState();
        state.startNewCat(CAT_ID, T0);

        assertTrue(state.isCat());
        assertEquals(120, state.getGrowthTicksAlive());
        assertEquals(100L * 90 * 1000, state.remainingUntilOvergrownMillis(T0));

        state.advanceGrowthTick(T0.plusSeconds(90));
        assertEquals(121, state.getGrowthTicksAlive());
        assertEquals(99L * 90 * 1000, state.remainingUntilOvergrownMillis(T0.plusSeconds(90)));
    }

    @Test
    public void growIntoCatStartsOvergrownCountdown()
    {
        KittenState state = new KittenState();
        state.startNewKitten(KITTEN_ID, T0);
        state.growIntoCat(T0.plusSeconds(100));

        assertTrue(state.isCat());
        assertEquals(120, state.getGrowthTicksAlive());
        assertEquals(100L * 90 * 1000, state.remainingUntilOvergrownMillis(T0.plusSeconds(100)));
    }

    @Test
    public void feedResetsHungerDeadline()
    {
        KittenState state = new KittenState();
        state.startNewKitten(KITTEN_ID, T0);
        advanceTicks(state, 5);
        state.feed();

        assertEquals(25, state.getNextHungryTick());
        assertEquals(20L * 90 * 1000, state.remainingHungryMillis(T0.plusSeconds(5 * 90)));
    }

    @Test
    public void ballOfWoolSetsWoolAttentionWindow()
    {
        KittenState state = new KittenState();
        state.startNewKitten(KITTEN_ID, T0);
        advanceTicks(state, 2);
        Instant now = T0.plusSeconds(2 * 90);
        state.ballOfWool(now);

        assertEquals(KittenAttentionType.BALL_OF_WOOL, state.getLastAttentionType());
        assertEquals(42, state.getNextAttentionTick());
        assertEquals(40L * 90 * 1000, state.remainingAttentionMillis(now));
    }

    @Test
    public void strokeClassificationSurvivesRelogUsingGrowthTime()
    {
        KittenState state = new KittenState();
        state.startNewKitten(KITTEN_ID, T0);

        state.stroke(T0);
        assertEquals(KittenAttentionType.SINGLE_STROKE, state.getLastAttentionType());
        assertEquals(16, state.getNextAttentionTick());

        state.advanceGrowthTick(T0.plusSeconds(90));
        state.stroke(T0.plusSeconds(90));
        assertEquals(KittenAttentionType.MULTIPLE_STROKES, state.getLastAttentionType());
        assertEquals(25, state.getNextAttentionTick());

        advanceTicks(state, 10);
        state.stroke(T0.plusSeconds(990));
        assertEquals(KittenAttentionType.MULTIPLE_STROKES, state.getLastAttentionType());
        assertEquals(35, state.getNextAttentionTick());

        KittenState.Progress progress = state.toProgress();
        state.clearFollower();

        // Much later in wall-clock time, but only one growth tick has passed in game time.
        Instant login = T0.plusSeconds(5000);
        KittenState restored = KittenState.fromProgress(progress);
        restored.restoreKitten(KITTEN_ID, login);
        restored.advanceGrowthTick(login.plusSeconds(90));
        restored.stroke(login.plusSeconds(90));

        assertEquals(KittenAttentionType.MULTIPLE_STROKES, restored.getLastAttentionType());
        assertEquals(12 + 24, restored.getNextAttentionTick());
    }

    @Test
    public void attentionStrokeClassificationIsSingleAfterOfflineWallTime()
    {
        KittenState state = new KittenState();
        state.startNewKitten(KITTEN_ID, T0);
        state.stroke(T0);
        state.advanceGrowthTick(T0.plusSeconds(90));
        state.stroke(T0.plusSeconds(90));
        assertEquals(KittenAttentionType.MULTIPLE_STROKES, state.getLastAttentionType());

        KittenState.Progress progress = state.toProgress();
        state.clearFollower();
        Instant login = T0.plusSeconds(20 * 90);
        KittenState restored = KittenState.fromProgress(progress);
        restored.restoreKitten(KITTEN_ID, login);
        for (int i = 1; i <= 20; i++)
        {
            restored.advanceGrowthTick(login.plusSeconds((long) i * 90));
        }
        restored.stroke(login.plusSeconds(20 * 90));

        // Twenty growth ticks after login (1800s) exceed the 22.5-minute multi-stroke window.
        assertEquals(KittenAttentionType.SINGLE_STROKE, restored.getLastAttentionType());
    }

    @Test
    public void careLevelsFollowWarningThresholds()
    {
        KittenState state = new KittenState();
        state.startNewKitten(KITTEN_ID, T0);

        // 16 ticks: 4 ticks left = 6 minutes (hunger warning threshold).
        advanceTicks(state, 16);
        Instant t = T0.plusSeconds(16 * 90);
        assertEquals(KittenState.CareLevel.WARNING, state.hungerCareLevel(t));
        assertEquals(KittenState.CareLevel.NONE, state.attentionCareLevel(t));

        advanceTicks(state, 5); // 21 ticks: attention has 3 ticks = 4.5 minutes left.
        t = T0.plusSeconds(21 * 90);
        assertEquals(KittenState.CareLevel.FINAL, state.hungerCareLevel(t));
        assertEquals(KittenState.CareLevel.FINAL, state.attentionCareLevel(t));
    }

    @Test
    public void guessAgeCorrectsGrowthTicksAndResetsImpossibleDeadlinesRelativeToNewTick()
    {
        KittenState.Progress progress = new KittenState.Progress(KITTEN_ID, 10, 50, 80,
            KittenAttentionType.MULTIPLE_STROKES, 100);
        KittenState state = KittenState.fromProgress(progress);
        state.restoreKitten(KITTEN_ID, T0);

        assertTrue(state.correctGrowthTicks(5, T0));
        assertEquals(5, state.getGrowthTicksAlive());
        assertEquals(25, state.getNextHungryTick());
        assertEquals(29, state.getNextAttentionTick());
        assertEquals(KittenAttentionType.NEW_KITTEN, state.getLastAttentionType());

        assertFalse(state.correctGrowthTicks(5, T0));
    }

    @Test
    public void emptyProgressStartsWithFreshDefaults()
    {
        KittenState state = KittenState.fromProgress(null);
        assertFalse(state.hasSavedProgress());
        assertEquals(20, state.getNextHungryTick());
        assertEquals(24, state.getNextAttentionTick());
        assertEquals(KittenAttentionType.NEW_KITTEN, state.getLastAttentionType());
    }
}
