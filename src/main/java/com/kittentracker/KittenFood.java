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

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.runelite.api.gameval.ItemID;

/**
 * Items a kitten accepts as food.
 *
 * <p>The OSRS Wiki allows any raw or cooked fish except fish caught exclusively from Barbarian fishing, Aerial
 * fishing, Neypotzli and the Ruins of Camdozaal. Caviar and roe are allowed; fish offcuts and chunks are not. A
 * kitten also accepts a bucket of milk, a bottomless milk bucket, frog spawn, and blighted food.</p>
 */
public final class KittenFood
{
    private static final Set<Integer> FEEDABLE_ITEM_IDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        // shrimp, anchovies, sardine, salmon, trout, giant carp, cod, herring, pike, mackerel, tuna, bass
        ItemID.RAW_SHRIMP, ItemID.SHRIMP,
        ItemID.RAW_ANCHOVIES, ItemID.ANCHOVIES,
        ItemID.RAW_SARDINE, ItemID.SARDINE,
        ItemID.RAW_SALMON, ItemID.SALMON,
        ItemID.RAW_TROUT, ItemID.TROUT,
        ItemID.RAW_GIANT_CARP, ItemID.GIANT_CARP,
        ItemID.RAW_COD, ItemID.COD,
        ItemID.RAW_HERRING, ItemID.HERRING,
        ItemID.RAW_PIKE, ItemID.PIKE,
        ItemID.RAW_MACKEREL, ItemID.MACKEREL,
        ItemID.RAW_TUNA, ItemID.TUNA,
        ItemID.RAW_BASS, ItemID.BASS,
        // swordfish, lobster, shark, manta ray, sea turtle
        ItemID.RAW_SWORDFISH, ItemID.SWORDFISH,
        ItemID.RAW_LOBSTER, ItemID.LOBSTER,
        ItemID.RAW_SHARK, ItemID.SHARK,
        ItemID.RAW_MANTARAY, ItemID.MANTARAY,
        ItemID.RAW_SEATURTLE, ItemID.SEATURTLE,
        // karambwanji, karambwan and poison karambwan
        ItemID.TBWT_RAW_KARAMBWANJI, ItemID.TBWT_COOKED_KARAMBWANJI,
        ItemID.TBWT_RAW_KARAMBWAN, ItemID.TBWT_COOKED_KARAMBWAN, ItemID.TBWT_POORLY_COOKED_KARAMBWAN,
        // cooked cave eel and cooked slimy eel; their raw forms are refused
        ItemID.CAVE_EEL, ItemID.MORT_SLIMEY_EEL_COOKED,
        // lava eel, rainbow fish, monkfish
        ItemID.RAW_LAVA_EEL, ItemID.LAVA_EEL,
        ItemID.HUNTING_RAW_FISH_SPECIAL, ItemID.HUNTING_FISH_SPECIAL,
        ItemID.RAW_MONKFISH, ItemID.MONKFISH,
        // anglerfish, dark crab
        ItemID.RAW_ANGLERFISH, ItemID.ANGLERFISH,
        ItemID.RAW_DARK_CRAB, ItemID.DARK_CRAB,
        // swordtip squid, jumbo squid
        ItemID.RAW_SWORDTIP_SQUID, ItemID.SWORDTIP_SQUID,
        ItemID.RAW_JUMBO_SQUID, ItemID.JUMBO_SQUID,
        // giant krill, haddock, yellowfin, halibut, bluefin, marlin
        ItemID.RAW_GIANT_KRILL, ItemID.GIANT_KRILL,
        ItemID.RAW_HADDOCK, ItemID.HADDOCK,
        ItemID.RAW_YELLOWFIN, ItemID.YELLOWFIN,
        ItemID.RAW_HALIBUT, ItemID.HALIBUT,
        ItemID.RAW_BLUEFIN, ItemID.BLUEFIN,
        ItemID.RAW_MARLIN, ItemID.MARLIN,
        // gauntlet paddlefish, bream, tempoross harpoonfish
        ItemID.GAUNTLET_RAW_FOOD, ItemID.GAUNTLET_FOOD,
        ItemID.BREAM_FISH_RAW, ItemID.BREAM_FISH_COOKED,
        ItemID.TEMPOROSS_RAW_HARPOONFISH, ItemID.TEMPOROSS_HARPOONFISH,
        // wilderness blighted food
        ItemID.BLIGHTED_ANGLERFISH, ItemID.BLIGHTED_MANTARAY, ItemID.BLIGHTED_KARAMBWAN,
        // caviar, roe, frog spawn, milk
        ItemID.BRUT_CAVIAR, ItemID.BRUT_ROE,
        ItemID.GIANT_FROGSPAWN,
        ItemID.BUCKET_MILK,
        ItemID.BOTTOMLESS_MILK_BUCKET_FILLED)));

    private KittenFood()
    {
    }

    public static boolean isFeedable(int itemId)
    {
        return FEEDABLE_ITEM_IDS.contains(itemId);
    }
}
