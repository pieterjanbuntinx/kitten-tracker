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

import java.time.Duration;
import java.time.Instant;

/**
 * The kitten tracker's persisted progress and the time derived from it.
 *
 * <p>Kitten growth advances one tick every 90 seconds that the kitten follows the player while logged in.
 * The client's clock only runs while a follower is present, so all countdowns are expressed as growth ticks and
 * a partial tick, never as wall-clock time that keeps running while logged out.</p>
 */
public final class KittenState
{
    public enum CareLevel
    {
        NONE,
        WARNING,
        FINAL
    }

    public static final int GROWTH_TICK_IN_SECONDS = 90;
    public static final int TICKS_TO_ADULTHOOD = 120;
    public static final int TICKS_TO_OVERGROWN = 100;
    public static final int TICKS_TO_HUNGER_RUN_AWAY = 20;
    public static final int TICKS_HUNGER_FIRST_WARNING = 4;
    public static final int TICKS_HUNGER_FINAL_WARNING = 2;
    public static final int TICKS_TO_ATTENTION_RUN_AWAY_MULTIPLE_STROKES = 24;
    public static final int TICKS_TO_ATTENTION_RUN_AWAY_SINGLE_STROKE = 16;
    public static final int TICKS_TO_ATTENTION_RUN_AWAY_BALL_OF_WOOL = 40;
    public static final int TICKS_ATTENTION_FIRST_WARNING = 6;
    public static final int TICKS_ATTENTION_FINAL_WARNING = 3;

    public static final int HUNGRY_FIRST_WARNING_TIME_LEFT_IN_SECONDS = TICKS_HUNGER_FIRST_WARNING * GROWTH_TICK_IN_SECONDS;
    public static final int HUNGRY_FINAL_WARNING_TIME_LEFT_IN_SECONDS = TICKS_HUNGER_FINAL_WARNING * GROWTH_TICK_IN_SECONDS;
    public static final long HUNGRY_TIME_ONE_MINUTE_WARNING_MS = 60_000L;
    public static final int ATTENTION_FIRST_WARNING_TIME_LEFT_IN_SECONDS = TICKS_ATTENTION_FIRST_WARNING * GROWTH_TICK_IN_SECONDS;
    public static final int ATTENTION_FINAL_WARNING_TIME_LEFT_IN_SECONDS = TICKS_ATTENTION_FINAL_WARNING * GROWTH_TICK_IN_SECONDS;
    public static final long ATTENTION_TIME_ONE_MINUTE_WARNING_MS = 60_000L;

    public static final int ATTENTION_TIME_NEW_KITTEN_IN_SECONDS = 17 * GROWTH_TICK_IN_SECONDS;
    public static final int ATTENTION_TIME_SINGLE_STROKE_IN_SECONDS = 18 * 60;
    public static final int ATTENTION_TIME_MULTIPLE_STROKES_IN_SECONDS = 15 * GROWTH_TICK_IN_SECONDS;
    public static final int ATTENTION_TIME_BALL_OF_WOOL_IN_SECONDS = 51 * 60;
    public static final int TIME_TO_ADULTHOOD_IN_SECONDS = 3 * 3600;
    public static final int TIME_TILL_OVERGROWN_IN_SECONDS = (int) (2.5 * 3600);

    private int savedFelineId;
    private int growthTicksAlive;
    private int nextHungryTick;
    private int nextAttentionTick;
    private KittenAttentionType lastAttentionType;
    private long lastAttentionAtGrowthSeconds = -1;

    private int followerId;
    private FollowerKind followerKind = FollowerKind.NON_FELINE;
    private Instant growthTickStartTime;

    public KittenState()
    {
        resetProgress();
    }

    public static KittenState fromProgress(Progress progress)
    {
        KittenState state = new KittenState();
        if (progress == null || progress.getFelineId() <= 0)
        {
            return state;
        }

        state.savedFelineId = progress.getFelineId();
        state.growthTicksAlive = Math.max(0, progress.getGrowthTicksAlive());
        state.nextHungryTick = progress.getNextHungryTick() > 0
            ? progress.getNextHungryTick()
            : state.growthTicksAlive + TICKS_TO_HUNGER_RUN_AWAY;
        state.nextAttentionTick = progress.getNextAttentionTick() > 0
            ? progress.getNextAttentionTick()
            : state.growthTicksAlive + TICKS_TO_ATTENTION_RUN_AWAY_MULTIPLE_STROKES;
        state.lastAttentionType = progress.getLastAttentionType() != null
            ? progress.getLastAttentionType()
            : KittenAttentionType.NEW_KITTEN;
        state.lastAttentionAtGrowthSeconds = progress.getLastAttentionAtGrowthSeconds();
        return state;
    }

    public Progress toProgress()
    {
        return new Progress(savedFelineId, growthTicksAlive, nextHungryTick, nextAttentionTick,
            lastAttentionType, lastAttentionAtGrowthSeconds);
    }

    public boolean hasSavedProgress()
    {
        return savedFelineId > 0;
    }

    public int getSavedFelineId()
    {
        return savedFelineId;
    }

    public boolean hasFollower()
    {
        return followerId > 0;
    }

    public int getFollowerId()
    {
        return followerId;
    }

    public FollowerKind getFollowerKind()
    {
        return followerKind;
    }

    public boolean isKitten()
    {
        return followerKind == FollowerKind.KITTEN;
    }

    public boolean isCat()
    {
        return followerKind == FollowerKind.NORMAL_CAT;
    }

    public boolean isOvergrown()
    {
        return followerKind == FollowerKind.OVERGROWN_CAT;
    }

    public int getGrowthTicksAlive()
    {
        return growthTicksAlive;
    }

    public int getNextHungryTick()
    {
        return nextHungryTick;
    }

    public int getNextAttentionTick()
    {
        return nextAttentionTick;
    }

    public KittenAttentionType getLastAttentionType()
    {
        return lastAttentionType;
    }

    public Instant getGrowthTickStartTime()
    {
        return growthTickStartTime;
    }

    /**
     * The number of seconds since the current growth tick started. Paused growth reports 90 or more.
     */
    public int secondsInTick(Instant now)
    {
        if (growthTickStartTime == null)
        {
            return 0;
        }
        return (int) Math.max(0, Duration.between(growthTickStartTime, now).getSeconds());
    }

    private long growthSeconds(Instant now)
    {
        return (long) growthTicksAlive * GROWTH_TICK_IN_SECONDS + secondsInTick(now);
    }

    public void startNewKitten(int followerId, Instant now)
    {
        this.followerId = followerId;
        this.followerKind = FollowerKind.KITTEN;
        this.savedFelineId = followerId;
        this.growthTicksAlive = 0;
        this.nextHungryTick = TICKS_TO_HUNGER_RUN_AWAY;
        this.nextAttentionTick = TICKS_TO_ATTENTION_RUN_AWAY_MULTIPLE_STROKES;
        this.lastAttentionType = KittenAttentionType.NEW_KITTEN;
        this.lastAttentionAtGrowthSeconds = 0;
        this.growthTickStartTime = now;
    }

    public void restoreKitten(int followerId, Instant now)
    {
        this.followerId = followerId;
        this.followerKind = FollowerKind.KITTEN;
        this.savedFelineId = followerId;
        this.growthTickStartTime = now;
    }

    public void startNewCat(int followerId, Instant now)
    {
        this.followerId = followerId;
        this.followerKind = FollowerKind.NORMAL_CAT;
        this.savedFelineId = followerId;
        this.growthTicksAlive = TICKS_TO_ADULTHOOD;
        this.nextHungryTick = growthTicksAlive + TICKS_TO_HUNGER_RUN_AWAY;
        this.nextAttentionTick = growthTicksAlive + TICKS_TO_ATTENTION_RUN_AWAY_MULTIPLE_STROKES;
        this.lastAttentionType = KittenAttentionType.NEW_KITTEN;
        this.lastAttentionAtGrowthSeconds = -1;
        this.growthTickStartTime = now;
    }

    public void restoreCat(int followerId, Instant now)
    {
        this.followerId = followerId;
        this.followerKind = FollowerKind.NORMAL_CAT;
        this.savedFelineId = followerId;
        this.growthTickStartTime = now;
    }

    public void setOtherFollower(int followerId, FollowerKind kind)
    {
        this.followerId = followerId;
        this.followerKind = kind;
        this.growthTickStartTime = null;
    }

    public void clearFollower()
    {
        this.followerId = 0;
        this.followerKind = FollowerKind.NON_FELINE;
        this.growthTickStartTime = null;
    }

    public void resetProgress()
    {
        this.savedFelineId = 0;
        this.growthTicksAlive = 0;
        this.nextHungryTick = TICKS_TO_HUNGER_RUN_AWAY;
        this.nextAttentionTick = TICKS_TO_ATTENTION_RUN_AWAY_MULTIPLE_STROKES;
        this.lastAttentionType = KittenAttentionType.NEW_KITTEN;
        this.lastAttentionAtGrowthSeconds = -1;
        clearFollower();
    }

    public void growIntoCat(Instant now)
    {
        if (followerKind == FollowerKind.KITTEN && followerId > 0)
        {
            this.savedFelineId = followerId;
        }
        this.followerKind = FollowerKind.NORMAL_CAT;
        this.growthTicksAlive = TICKS_TO_ADULTHOOD;
        this.growthTickStartTime = now;
    }

    public void becomeOvergrown()
    {
        this.followerKind = FollowerKind.OVERGROWN_CAT;
        this.growthTickStartTime = null;
    }

    public void advanceGrowthTick(Instant now)
    {
        this.growthTicksAlive += 1;
        this.growthTickStartTime = now;
    }

    public void subtractGrowthTicks(int ticks)
    {
        this.growthTicksAlive = Math.max(0, growthTicksAlive - ticks);
    }

    public boolean correctGrowthTicks(int ticks, Instant now)
    {
        if (ticks == growthTicksAlive)
        {
            return false;
        }

        this.growthTicksAlive = Math.max(0, ticks);
        if (nextAttentionTick - growthTicksAlive > TICKS_TO_ATTENTION_RUN_AWAY_BALL_OF_WOOL
            || nextHungryTick - growthTicksAlive > TICKS_TO_HUNGER_RUN_AWAY)
        {
            this.nextAttentionTick = growthTicksAlive + TICKS_TO_ATTENTION_RUN_AWAY_MULTIPLE_STROKES;
            this.nextHungryTick = growthTicksAlive + TICKS_TO_HUNGER_RUN_AWAY;
            this.lastAttentionType = KittenAttentionType.NEW_KITTEN;
        }
        this.lastAttentionAtGrowthSeconds = -1;
        return true;
    }

    public void feed()
    {
        this.nextHungryTick = growthTicksAlive + TICKS_TO_HUNGER_RUN_AWAY;
    }

    public void hungryFirstWarning()
    {
        this.nextHungryTick = growthTicksAlive + TICKS_HUNGER_FIRST_WARNING;
    }

    public void hungryFinalWarning()
    {
        this.nextHungryTick = growthTicksAlive + TICKS_HUNGER_FINAL_WARNING;
    }

    public void attentionFirstWarning()
    {
        this.nextAttentionTick = growthTicksAlive + TICKS_ATTENTION_FIRST_WARNING;
    }

    public void attentionFinalWarning()
    {
        this.nextAttentionTick = growthTicksAlive + TICKS_ATTENTION_FINAL_WARNING;
    }

    public void stroke(Instant now)
    {
        final long attentionElapsedSeconds = growthSeconds(now);
        boolean multipleStrokes = false;
        if (lastAttentionAtGrowthSeconds >= 0 && lastAttentionType != null)
        {
            switch (lastAttentionType)
            {
                case SINGLE_STROKE:
                case MULTIPLE_STROKES:
                    multipleStrokes = attentionElapsedSeconds - lastAttentionAtGrowthSeconds
                        < lastAttentionType.getAttentionTime();
                    break;
                default:
                    break;
            }
        }

        if (multipleStrokes)
        {
            this.nextAttentionTick = growthTicksAlive + TICKS_TO_ATTENTION_RUN_AWAY_MULTIPLE_STROKES;
            this.lastAttentionType = KittenAttentionType.MULTIPLE_STROKES;
        }
        else
        {
            this.nextAttentionTick = growthTicksAlive + TICKS_TO_ATTENTION_RUN_AWAY_SINGLE_STROKE;
            this.lastAttentionType = KittenAttentionType.SINGLE_STROKE;
        }
        this.lastAttentionAtGrowthSeconds = attentionElapsedSeconds;
    }

    public void ballOfWool(Instant now)
    {
        this.nextAttentionTick = growthTicksAlive + TICKS_TO_ATTENTION_RUN_AWAY_BALL_OF_WOOL;
        this.lastAttentionType = KittenAttentionType.BALL_OF_WOOL;
        this.lastAttentionAtGrowthSeconds = growthSeconds(now);
    }

    public long remainingUntilAdultMillis(Instant now)
    {
        if (!isKitten() || growthTickStartTime == null)
        {
            return 0L;
        }
        return remainingTicksMillis(TICKS_TO_ADULTHOOD, now);
    }

    public long remainingUntilOvergrownMillis(Instant now)
    {
        if (!isCat() || growthTickStartTime == null)
        {
            return 0L;
        }
        return remainingTicksMillis(TICKS_TO_ADULTHOOD + TICKS_TO_OVERGROWN, now);
    }

    public long remainingHungryMillis(Instant now)
    {
        if (!isKitten() || growthTickStartTime == null)
        {
            return 0L;
        }
        return remainingTicksMillis(nextHungryTick, now);
    }

    public long remainingAttentionMillis(Instant now)
    {
        if (!isKitten() || growthTickStartTime == null)
        {
            return 0L;
        }
        return remainingTicksMillis(nextAttentionTick, now);
    }

    private long remainingTicksMillis(int targetTick, Instant now)
    {
        final int secondsInTick = secondsInTick(now);
        final long ticksRemaining = (long) targetTick - growthTicksAlive;
        final long secondsLeft = secondsInTick >= GROWTH_TICK_IN_SECONDS
            ? (ticksRemaining - 1) * GROWTH_TICK_IN_SECONDS
            : ticksRemaining * GROWTH_TICK_IN_SECONDS - secondsInTick;
        return Math.max(0L, secondsLeft) * 1000L;
    }

    public CareLevel hungerCareLevel(Instant now)
    {
        if (!isKitten() || growthTickStartTime == null)
        {
            return CareLevel.NONE;
        }
        return careLevel(remainingHungryMillis(now),
            HUNGRY_FIRST_WARNING_TIME_LEFT_IN_SECONDS, HUNGRY_FINAL_WARNING_TIME_LEFT_IN_SECONDS);
    }

    public CareLevel attentionCareLevel(Instant now)
    {
        if (!isKitten() || growthTickStartTime == null)
        {
            return CareLevel.NONE;
        }
        return careLevel(remainingAttentionMillis(now),
            ATTENTION_FIRST_WARNING_TIME_LEFT_IN_SECONDS, ATTENTION_FINAL_WARNING_TIME_LEFT_IN_SECONDS);
    }

    private static CareLevel careLevel(long remainingMillis, int firstWarningSeconds, int finalWarningSeconds)
    {
        if (remainingMillis <= finalWarningSeconds * 1000L)
        {
            return CareLevel.FINAL;
        }
        if (remainingMillis <= firstWarningSeconds * 1000L)
        {
            return CareLevel.WARNING;
        }
        return CareLevel.NONE;
    }

    public static final class Progress
    {
        private final int felineId;
        private final int growthTicksAlive;
        private final int nextHungryTick;
        private final int nextAttentionTick;
        private final KittenAttentionType lastAttentionType;
        private final long lastAttentionAtGrowthSeconds;

        public Progress(int felineId, int growthTicksAlive, int nextHungryTick, int nextAttentionTick,
            KittenAttentionType lastAttentionType, long lastAttentionAtGrowthSeconds)
        {
            this.felineId = felineId;
            this.growthTicksAlive = growthTicksAlive;
            this.nextHungryTick = nextHungryTick;
            this.nextAttentionTick = nextAttentionTick;
            this.lastAttentionType = lastAttentionType;
            this.lastAttentionAtGrowthSeconds = lastAttentionAtGrowthSeconds;
        }

        public int getFelineId()
        {
            return felineId;
        }

        public int getGrowthTicksAlive()
        {
            return growthTicksAlive;
        }

        public int getNextHungryTick()
        {
            return nextHungryTick;
        }

        public int getNextAttentionTick()
        {
            return nextAttentionTick;
        }

        public KittenAttentionType getLastAttentionType()
        {
            return lastAttentionType;
        }

        public long getLastAttentionAtGrowthSeconds()
        {
            return lastAttentionAtGrowthSeconds;
        }
    }
}
