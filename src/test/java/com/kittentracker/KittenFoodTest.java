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

import net.runelite.api.gameval.ItemID;
import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class KittenFoodTest
{
    @Test
    public void feedableFishMilkAndExtrasAreRecognised()
    {
        assertTrue(KittenFood.isFeedable(ItemID.RAW_SARDINE));
        assertTrue(KittenFood.isFeedable(ItemID.SARDINE));
        assertTrue(KittenFood.isFeedable(ItemID.RAW_SHARK));
        assertTrue(KittenFood.isFeedable(ItemID.SHARK));
        assertTrue(KittenFood.isFeedable(ItemID.TBWT_RAW_KARAMBWANJI));
        assertTrue(KittenFood.isFeedable(ItemID.TBWT_RAW_KARAMBWAN));
        assertTrue(KittenFood.isFeedable(ItemID.TBWT_POORLY_COOKED_KARAMBWAN));
        assertTrue(KittenFood.isFeedable(ItemID.CAVE_EEL));
        assertTrue(KittenFood.isFeedable(ItemID.MORT_SLIMEY_EEL_COOKED));
        assertTrue(KittenFood.isFeedable(ItemID.BUCKET_MILK));
        assertTrue(KittenFood.isFeedable(ItemID.BOTTOMLESS_MILK_BUCKET_FILLED));
        assertTrue(KittenFood.isFeedable(ItemID.GIANT_FROGSPAWN));
        assertTrue(KittenFood.isFeedable(ItemID.BRUT_CAVIAR));
        assertTrue(KittenFood.isFeedable(ItemID.BRUT_ROE));
        assertTrue(KittenFood.isFeedable(ItemID.BLIGHTED_ANGLERFISH));
        assertTrue(KittenFood.isFeedable(ItemID.BLIGHTED_MANTARAY));
        assertTrue(KittenFood.isFeedable(ItemID.BLIGHTED_KARAMBWAN));
    }

    @Test
    public void excludedFishAndOtherItemsAreNotFeedable()
    {
        // Raw cave eel, raw slimy eel, sacred eel and infernal eel are refused.
        assertFalse(KittenFood.isFeedable(5001));
        assertFalse(KittenFood.isFeedable(3379));
        assertFalse(KittenFood.isFeedable(ItemID.SNAKEBOSS_EEL));
        assertFalse(KittenFood.isFeedable(ItemID.INFERNAL_EEL));
        // Camdozaal fish and fish chunks cannot feed a kitten.
        assertFalse(KittenFood.isFeedable(25652));
        assertFalse(KittenFood.isFeedable(25654));
        assertFalse(KittenFood.isFeedable(ItemID.FISH_CHUNKS));
        // Unrelated inventory items.
        assertFalse(KittenFood.isFeedable(ItemID.BALL_OF_WOOL));
        assertFalse(KittenFood.isFeedable(ItemID.COINS));
    }
}
