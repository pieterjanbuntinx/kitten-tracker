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

import com.google.inject.Provides;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.HashTable;
import net.runelite.api.WidgetNode;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.OverheadTextChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.Notifier;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Text;
import org.apache.commons.lang3.StringUtils;

@Slf4j
@PluginDescriptor(
    name = "Kitten Tracker"
)
public class KittenPlugin extends Plugin
{
    private static final int VAR_PLAYER_FOLLOWER = 447;

    private static final String DIALOG_CAT_BALL_OF_WOOL = "That kitten loves to play with that ball of wool. I think itis its favourite."; // The typo is intentional and how the game reads it...
    private static final String DIALOG_CAT_GROWN = "Your kitten has grown into a healthy cat that can hunt for itself.";
    private static final String DIALOG_CAT_OVERGROWN = "Your cat has grown into a mighty feline, but it will no longer be able to chase vermin.";
    private static final String DIALOG_AFTER_TAKING_A_GOOD_LOOK = "After taking a good look at your kitten you guess that its age is: ";
    private static final String DIALOG_HAND_OVER_CAT_CIVILIAN = "You hand over the cat.You are given";
    private static final String DIALOG_GERTRUDE_GIVES_YOU_ANOTHER_KITTEN = "Gertrude gives you another kitten.";

    private static final String CHAT_STROKE_CAT = "You softly stroke your cat.";
    private static final String CHAT_THE_KITTEN_GOBBLES_UP_THE_FISH = "The kitten gobbles up the fish.";
    private static final String CHAT_THE_KITTEN_LAPS_UP_THE_MILK = "The kitten laps up the milk.";
    private static final String CHAT_YOUR_KITTEN_IS_HUNGRY = "Your kitten is hungry.";
    private static final String CHAT_YOUR_KITTEN_IS_VERY_HUNGRY = "Your kitten is very hungry.";
    private static final String CHAT_YOUR_KITTEN_WANTS_ATTENTION = "Your kitten wants attention.";
    private static final String CHAT_YOUR_KITTEN_REALLY_WANTS_ATTENTION = "Your kitten really wants attention.";
    private static final String CHAT_YOUR_KITTEN_GOT_LONELY_AND_RAN_OFF = "Your kitten got lonely and ran off.";
    private static final String CHAT_THE_CAT_HAS_RUN_AWAY = "The cat has run away.";

    private static final String NOTIFICATION_KITTEN_WILL_RUN_AWAY_HUNGRY = "Kitten will run away in 1 minute from hunger!";
    private static final String NOTIFICATION_KITTEN_WILL_RUN_AWAY_NEGLECTED = "Kitten will run away in 1 minute from lack of attention!";

    /* InterfaceIDs for interfaces that stall kitten growth. This is not all-inclusive: it replaces watching for
       overhead text when the player count is high and the kitten may not be rendered. Rule of thumb: if you cannot
       move around and keep the interface open, it delays kitten growth. */
    private static final List<Integer> UNSAFE_INTERFACE_IDS = Arrays.asList(
        InterfaceID.JOURNALSCROLL,
        InterfaceID.GE_PRICECHECKER, InterfaceID.DEATHKEEP, InterfaceID.COLLECTION,
        InterfaceID.CHAT_RIGHT, InterfaceID.CHAT_LEFT, InterfaceID.CHATMENU,
        InterfaceID.OBJECTBOX_DOUBLE, InterfaceID.OBJECTBOX,
        InterfaceID.QUESTJOURNAL, InterfaceID.HOSIDIUS_SEEDBOX, InterfaceID.RUNE_POUCH,
        InterfaceID.TRAIL_CLUETEXT, InterfaceID.TRAIL_REWARDSCREEN,
        InterfaceID.TRAIL_MAP01, InterfaceID.TRAIL_MAP02, InterfaceID.TRAIL_MAP03,
        InterfaceID.TRAIL_MAP06, InterfaceID.TRAIL_MAP11,
        InterfaceID.EQUIPMENT,
        InterfaceID.CA_OVERVIEW, InterfaceID.CA_TASKS,
        InterfaceID.CA_BOSSES, InterfaceID.CA_REWARDS, InterfaceID.CRM_SURPRISEPOPUP_SIDE,
        InterfaceID.DISPLAYNAME_MENU, // believe it or not this does pause kitten growth
        InterfaceID.FAVOUR_KEYRING,
        InterfaceID.BOOKOFSCROLLS,
        InterfaceID.FORESTRY_KIT_MAIN, InterfaceID.FORESTRY_KIT_SIDE, // forestry main and side simultaneously open
        InterfaceID.GE_OFFERS, InterfaceID.BANK_DEPOSITBOX, InterfaceID.GE_COLLECT,
        InterfaceID.ITEMSETS, InterfaceID.ITEMSETS_SIDE, InterfaceID.GE_HISTORY,
        InterfaceID.SEED_VAULT, InterfaceID.QUESTSCROLL, InterfaceID.LEVELUP_DISPLAY,
        InterfaceID.FAIRYRINGS, InterfaceID.SHOPMAIN, InterfaceID.SLAYER_REWARDS,
        InterfaceID.CONFIRMDESTROY, InterfaceID.BANKPIN_KEYPAD, InterfaceID.BANKMAIN,
        InterfaceID.XPREWARD // same for book of knowledge from dunce random event
    );

    private final List<Instant> growthTimes = new ArrayList<>();
    private KittenState state = new KittenState();
    private KittenStateStore stateStore;
    private Instant lastLoadingTime;
    // the first growth tick can be very early upon login - probably something to do with loading the game or plugin.
    private boolean noGrowthSinceLoggedIn = true;
    private boolean attentionNotificationSend;
    private boolean hungryNotificationSend;

    @Inject
    private Client client;
    @Inject
    private Notifier notifier;
    @Inject
    private KittenConfig config;
    @Inject
    private ConfigManager configManager;
    @Inject
    private ClientThread clientThread;
    @Inject
    private OverlayManager overlayManager;
    @Inject
    private KittenOverlay overlay;
    @Inject
    private KittenHighlightOverlay highlightOverlay;
    @Inject
    private KittenItemHighlightOverlay itemHighlightOverlay;

    @Provides
    KittenConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(KittenConfig.class);
    }

    @Override
    public void startUp()
    {
        stateStore = new KittenStateStore(configManager);
        state = KittenState.fromProgress(stateStore.load());

        lastLoadingTime = null;
        growthTimes.clear();
        noGrowthSinceLoggedIn = true;
        attentionNotificationSend = false;
        hungryNotificationSend = false;

        overlayManager.add(overlay);
        overlayManager.add(highlightOverlay);
        overlayManager.add(itemHighlightOverlay);
        clientThread.invokeLater(this::checkForFollower);
    }

    @Override
    protected void shutDown()
    {
        overlayManager.remove(overlay);
        overlayManager.remove(highlightOverlay);
        overlayManager.remove(itemHighlightOverlay);
        if (state.hasFollower())
        {
            persistState();
            byeFollower();
        }
        growthTimes.clear();
    }

    private void persistState()
    {
        if (stateStore != null)
        {
            stateStore.save(state.toProgress());
        }
    }

    private void checkForFollower()
    {
        if (client.getGameState() != GameState.LOGGED_IN)
        {
            return;
        }

        int followerId = getCurrentFollowerId();
        if (followerId > 0)
        {
            if (!state.hasFollower() || state.getFollowerId() != followerId)
            {
                followerAppeared(followerId);
            }
        }
        else if (state.hasFollower())
        {
            byeFollower();
        }
    }

    @Subscribe
    public void onVarbitChanged(VarbitChanged event)
    {
        if (event.getVarpId() != VAR_PLAYER_FOLLOWER)
        {
            return;
        }

        int followerId = getCurrentFollowerId();
        if (followerId > 0)
        {
            if (!state.hasFollower() || state.getFollowerId() != followerId)
            {
                followerAppeared(followerId);
            }
        }
        else if (state.hasFollower())
        {
            byeFollower();
        }
    }

    private int getCurrentFollowerId()
    {
        int followerVarPlayerValue = client.getVarpValue(VAR_PLAYER_FOLLOWER);
        // followerID is the first 2 bytes
        return followerVarPlayerValue >> 16;
    }

    private void followerAppeared(int followerId)
    {
        attentionNotificationSend = false;
        hungryNotificationSend = false;
        growthTimes.clear();
        Instant now = Instant.now();
        FollowerKind kind = FollowerKind.getFromFollowerId(followerId);

        switch (kind)
        {
            case KITTEN:
            {
                boolean sameKind = state.hasSavedProgress()
                    && FollowerKind.getFromFollowerId(state.getSavedFelineId()) == FollowerKind.KITTEN;
                if (sameKind)
                {
                    state.restoreKitten(followerId, now);
                }
                else
                {
                    state.startNewKitten(followerId, now);
                }
                persistState();
                break;
            }
            case NORMAL_CAT:
            {
                boolean sameKind = state.hasSavedProgress()
                    && FollowerKind.getFromFollowerId(state.getSavedFelineId()) == FollowerKind.NORMAL_CAT;
                if (sameKind)
                {
                    state.restoreCat(followerId, now);
                }
                else
                {
                    state.startNewCat(followerId, now);
                }
                persistState();
                break;
            }
            case LAZY_CAT:
            case WILY_CAT:
            case OVERGROWN_CAT:
            case NON_FELINE:
                state.setOtherFollower(followerId, kind);
                break;
        }
    }

    private void byeFollower()
    {
        if (state.hasFollower())
        {
            if (state.isKitten() || state.isCat())
            {
                persistState();
            }
            state.clearFollower();
        }
        attentionNotificationSend = false;
        hungryNotificationSend = false;
        growthTimes.clear();
    }

    private void checkToProgressGrowthTickOnOverheadText(Instant now)
    {
        int secondsBeforeCheckingForGrowth = noGrowthSinceLoggedIn ? 80 : 87;
        if (state.secondsInTick(now) >= secondsBeforeCheckingForGrowth && client.getPlayers().size() < 200)
        {
            advanceGrowthTick(now);
        }
    }

    @Subscribe
    public void onOverheadTextChanged(OverheadTextChanged event)
    {
        if (event.getActor() == null || !event.getActor().equals(client.getFollower()))
        {
            return;
        }
        if (!state.isKitten() && !state.isCat())
        {
            return;
        }
        checkToProgressGrowthTickOnOverheadText(Instant.now());
    }

    private void checkToProgressGrowthInterfaceMethod(Instant now)
    {
        HashTable<WidgetNode> componentTable = client.getComponentTable();
        boolean stallingInterfaceOpen = false;
        if (componentTable != null)
        {
            for (WidgetNode widgetNode : componentTable)
            {
                for (Integer unsafe : UNSAFE_INTERFACE_IDS)
                {
                    if (widgetNode.getId() == unsafe)
                    {
                        stallingInterfaceOpen = true;
                        break;
                    }
                }
                if (stallingInterfaceOpen)
                {
                    break;
                }
            }
        }
        if (!stallingInterfaceOpen)
        {
            advanceGrowthTick(now);
        }
    }

    private void advanceGrowthTick(Instant now)
    {
        FollowerKind kind = state.getFollowerKind();
        if (kind != FollowerKind.KITTEN && kind != FollowerKind.NORMAL_CAT)
        {
            return;
        }
        state.advanceGrowthTick(now);
        persistState();
        growthTimes.add(now);
        while (growthTimes.size() > 3)
        {
            growthTimes.remove(0);
        }
        noGrowthSinceLoggedIn = false;
    }

    private void checkIfDuplicateGrowthTicks()
    {
        if (growthTimes.size() <= 1)
        {
            return;
        }

        int growthTicksToSubtract = 0;
        for (int i = 0; i < growthTimes.size() - 1; i++)
        {
            if (Duration.between(growthTimes.get(i), growthTimes.get(i + 1)).getSeconds() < 2)
            {
                growthTicksToSubtract += 1;
            }
        }
        while (growthTimes.size() > 1)
        {
            growthTimes.remove(0);
        }
        if (growthTicksToSubtract > 0)
        {
            subtractGrowthTicks(growthTicksToSubtract);
        }
    }

    private void subtractGrowthTicks(int ticks)
    {
        state.subtractGrowthTicks(ticks);
        persistState();
        log.debug("Subtracting kitten growth tick!! (numTicksToRemove: {})", ticks);
    }

    @Subscribe
    public void onChatMessage(ChatMessage event)
    {
        if (event.getType() != ChatMessageType.GAMEMESSAGE)
        {
            return;
        }
        String message = Text.removeTags(event.getMessage());
        Instant now = Instant.now();
        switch (message)
        {
            case CHAT_STROKE_CAT:
                if (state.isKitten())
                {
                    state.stroke(now);
                    persistState();
                }
                break;
            case CHAT_THE_KITTEN_GOBBLES_UP_THE_FISH:
            case CHAT_THE_KITTEN_LAPS_UP_THE_MILK:
                if (state.isKitten())
                {
                    state.feed();
                    persistState();
                }
                break;
            case CHAT_YOUR_KITTEN_IS_HUNGRY:
                if (state.isKitten())
                {
                    if (config.kittenNotifications())
                    {
                        notifier.notify(message);
                    }
                    state.hungryFirstWarning();
                    persistState();
                }
                break;
            case CHAT_YOUR_KITTEN_IS_VERY_HUNGRY:
                if (state.isKitten())
                {
                    if (config.kittenNotifications())
                    {
                        notifier.notify(message);
                    }
                    state.hungryFinalWarning();
                    persistState();
                }
                break;
            case CHAT_YOUR_KITTEN_WANTS_ATTENTION:
                if (state.isKitten())
                {
                    if (config.kittenNotifications())
                    {
                        notifier.notify(message);
                    }
                    state.attentionFirstWarning();
                    persistState();
                }
                break;
            case CHAT_YOUR_KITTEN_REALLY_WANTS_ATTENTION:
                if (state.isKitten())
                {
                    if (config.kittenNotifications())
                    {
                        notifier.notify(message);
                    }
                    state.attentionFinalWarning();
                    persistState();
                }
                break;
            case CHAT_YOUR_KITTEN_GOT_LONELY_AND_RAN_OFF:
            case CHAT_THE_CAT_HAS_RUN_AWAY:
                if (config.kittenNotifications())
                {
                    notifier.notify(message);
                }
                state.resetProgress();
                persistState();
                break;
            default:
                break;
        }
    }

    @Subscribe
    public void onGameTick(GameTick tick)
    {
        Instant now = Instant.now();
        if ((state.isKitten() || state.isCat()) && state.getGrowthTickStartTime() != null)
        {
            int secondsInTick = state.secondsInTick(now);
            Duration timeSinceLastLoad = lastLoadingTime == null ? null : Duration.between(lastLoadingTime, now);
            if (secondsInTick >= 89 && client.getPlayers().size() >= 200)
            {
                checkToProgressGrowthInterfaceMethod(now);
            }
            else if (secondsInTick >= 89 && timeSinceLastLoad != null
                && !timeSinceLastLoad.isNegative() && timeSinceLastLoad.getSeconds() <= 2)
            {
                checkToProgressGrowthInterfaceMethod(now);
            }
        }

        checkIfDuplicateGrowthTicks();

        if (state.isKitten() && state.getGrowthTickStartTime() != null)
        {
            long timeBeforeNeedingAttention = state.remainingAttentionMillis(now);
            if (config.kittenNotifications() && !attentionNotificationSend && timeBeforeNeedingAttention > 0
                && timeBeforeNeedingAttention < KittenState.ATTENTION_TIME_ONE_MINUTE_WARNING_MS)
            {
                notifier.notify(NOTIFICATION_KITTEN_WILL_RUN_AWAY_NEGLECTED);
                attentionNotificationSend = true;
            }

            long timeBeforeHungry = state.remainingHungryMillis(now);
            if (config.kittenNotifications() && !hungryNotificationSend && timeBeforeHungry > 0
                && timeBeforeHungry < KittenState.HUNGRY_TIME_ONE_MINUTE_WARNING_MS)
            {
                notifier.notify(NOTIFICATION_KITTEN_WILL_RUN_AWAY_HUNGRY);
                hungryNotificationSend = true;
            }
        }

        checkDialogs(now);
    }

    private void checkDialogs(Instant now)
    {
        Widget playerDialog = client.getWidget(InterfaceID.ChatRight.TEXT);
        if (playerDialog != null)
        {
            String playerText = Text.removeTags(playerDialog.getText());
            if (DIALOG_CAT_BALL_OF_WOOL.equals(playerText) && state.isKitten())
            {
                state.ballOfWool(now);
                persistState();
            }
        }

        Widget notificationDialog = client.getWidget(InterfaceID.Messagebox.TEXT);
        if (notificationDialog != null)
        {
            String notificationText = Text.removeTags(notificationDialog.getText());
            if (DIALOG_GERTRUDE_GIVES_YOU_ANOTHER_KITTEN.equals(notificationText))
            {
                state.resetProgress();
                persistState();
            }
            else if (DIALOG_CAT_GROWN.equals(notificationText))
            {
                if (state.hasSavedProgress() || state.hasFollower())
                {
                    state.growIntoCat(now);
                    persistState();
                }
            }
            else if (DIALOG_CAT_OVERGROWN.equals(notificationText))
            {
                if (state.hasFollower())
                {
                    state.becomeOvergrown();
                }
            }
            else if (notificationText.startsWith(DIALOG_AFTER_TAKING_A_GOOD_LOOK))
            {
                handleGuessAge(notificationText, now);
            }
        }

        Widget dialog = client.getWidget(InterfaceID.OBJECTBOX, 2);
        if (dialog != null)
        {
            String dialogText = Text.removeTags(dialog.getText());
            if (dialogText.startsWith(DIALOG_HAND_OVER_CAT_CIVILIAN))
            {
                state.resetProgress();
                persistState();
            }
        }
    }

    private void handleGuessAge(String notificationText, Instant now)
    {
        String ageStr = notificationText.substring(DIALOG_AFTER_TAKING_A_GOOD_LOOK.length());
        int end = ageStr.indexOf("And approximate time until");
        if (end < 0)
        {
            return;
        }
        ageStr = ageStr.substring(0, end);
        int hoursIndex = ageStr.indexOf("hours");
        if (hoursIndex < 0)
        {
            hoursIndex = ageStr.indexOf("hour");
        }

        String hoursStr = "";
        if (hoursIndex > 0)
        {
            hoursStr = ageStr.substring(0, hoursIndex).trim();
        }
        int minutesIndex = ageStr.indexOf("minutes");
        if (minutesIndex < 0)
        {
            minutesIndex = ageStr.indexOf("minute");
        }

        String minutesStr = "";
        if (minutesIndex > 0)
        {
            if (hoursIndex > 0)
            {
                minutesStr = ageStr.substring(hoursIndex + "hours".length(), minutesIndex).trim();
            }
            else
            {
                minutesStr = ageStr.substring(0, minutesIndex).trim();
            }
        }

        int hours = 0;
        int minutes = 0;
        if (StringUtils.isNotEmpty(hoursStr))
        {
            try
            {
                hours = Integer.parseInt(hoursStr);
            }
            catch (NumberFormatException ex)
            {
                log.debug(ex.getMessage());
            }
        }

        if (StringUtils.isNotEmpty(minutesStr))
        {
            try
            {
                minutes = Integer.parseInt(minutesStr);
            }
            catch (NumberFormatException ex)
            {
                log.debug(ex.getMessage());
            }
        }

        int ageMinutes = (hours * 60) + minutes;
        int ageSeconds;
        if (ageMinutes / 1.5 != 0)
        {
            // unit given is not an exact number, they truncated it. add 30s to timer
            ageSeconds = ageMinutes * 60 + 30;
        }
        else
        {
            // unit given is an exact number
            ageSeconds = ageMinutes * 60;
        }

        int ticksAliveInDialog = ageSeconds / KittenState.GROWTH_TICK_IN_SECONDS;
        if (state.correctGrowthTicks(ticksAliveInDialog, now))
        {
            log.debug("Kitten's growth ticks alive corrected from dialog to {} ticks", ticksAliveInDialog);
            persistState();
        }
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        GameState gameState = event.getGameState();
        switch (gameState)
        {
            case LOGGING_IN:
                noGrowthSinceLoggedIn = true;
                break;
            case HOPPING:
                noGrowthSinceLoggedIn = true;
                byeFollower();
                break;
            case LOGIN_SCREEN:
                byeFollower();
                break;
            case LOGGED_IN:
                clientThread.invokeLater(this::checkForFollower);
                break;
            case LOADING:
                lastLoadingTime = Instant.now();
                break;
            default:
                break;
        }
    }

    public boolean playerHasFollower()
    {
        return state.hasFollower();
    }

    public boolean isKitten()
    {
        return state.isKitten();
    }

    public boolean isCat()
    {
        return state.isCat();
    }

    public boolean isOverGrown()
    {
        return state.isOvergrown();
    }

    public KittenState.CareLevel getHungerCareLevel()
    {
        return state.hungerCareLevel(Instant.now());
    }

    public KittenState.CareLevel getAttentionCareLevel()
    {
        return state.attentionCareLevel(Instant.now());
    }

    public Long getTimeUntilFullyGrown()
    {
        return state.remainingUntilAdultMillis(Instant.now());
    }

    public Long getTimeUntilOvergrown()
    {
        return state.remainingUntilOvergrownMillis(Instant.now());
    }

    public Long getTimeBeforeHungry()
    {
        return state.remainingHungryMillis(Instant.now());
    }

    public Long getTimeBeforeNeedingAttention()
    {
        return state.remainingAttentionMillis(Instant.now());
    }
}
