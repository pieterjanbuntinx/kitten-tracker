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

import net.runelite.api.NpcID;

public enum FollowerKind
{
    NORMAL_CAT,
    LAZY_CAT,
    WILY_CAT,
    KITTEN,
    OVERGROWN_CAT,
    NON_FELINE;

    public static FollowerKind getFromFollowerId(int followerId)
    {
        if (followerId >= NpcID.CAT_1619 && followerId <= NpcID.HELLCAT)
        {
            return NORMAL_CAT;
        }
        else if (followerId >= NpcID.LAZY_CAT && followerId <= NpcID.LAZY_HELLCAT)
        {
            return LAZY_CAT;
        }
        else if (followerId >= NpcID.WILY_CAT && followerId <= NpcID.WILY_HELLCAT)
        {
            return WILY_CAT;
        }
        else if (followerId >= NpcID.KITTEN_5591 && followerId <= NpcID.HELLKITTEN)
        {
            return KITTEN;
        }
        else if (followerId >= NpcID.OVERGROWN_CAT && followerId <= NpcID.OVERGROWN_HELLCAT)
        {
            return OVERGROWN_CAT;
        }
        else
        {
            return NON_FELINE;
        }
    }
}
