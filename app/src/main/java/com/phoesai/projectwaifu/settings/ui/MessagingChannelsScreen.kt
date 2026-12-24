package com.phoesai.projectwaifu.settings.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import com.phoesai.projectwaifu.R
import com.phoesai.projectwaifu.channel.ChannelConnectionState
import com.phoesai.projectwaifu.discord.DiscordRuntime
import com.phoesai.projectwaifu.discord.ui.DiscordEntryStatus
import com.phoesai.projectwaifu.slack.SlackRuntime
import com.phoesai.projectwaifu.slack.ui.SlackEntryStatus
import com.phoesai.projectwaifu.telegram.ui.TelegramEntryStatus
import com.phoesai.projectwaifu.ui.components.GroupCard
import com.phoesai.projectwaifu.ui.components.GroupLabel
import com.phoesai.projectwaifu.ui.components.ListRow
import com.phoesai.projectwaifu.ui.components.StatusPill
import com.phoesai.projectwaifu.ui.components.PageIntro
import com.phoesai.projectwaifu.ui.components.PageScaffold
import com.phoesai.projectwaifu.ui.components.RowChevron
import com.phoesai.projectwaifu.ui.components.RowValue
import com.phoesai.projectwaifu.ui.theme.MikaIcons
import com.phoesai.projectwaifu.wechat.ui.WechatEntryStatus

/**
 * Hub screen grouping all remote messaging channels (WeChat, Telegram, Discord, Slack)
 * with live connection badges and one-tap navigation into each platform's settings.
 */
@Composable
internal fun MessagingChannelsScreen(
    wechatState: ChannelConnectionState,
    wechatBound: Boolean,
    onOpenWechat: () -> Unit,
    telegramState: ChannelConnectionState,
    telegramBound: Boolean,
    onOpenTelegram: () -> Unit,
    discord: DiscordRuntime?,
    onOpenDiscord: () -> Unit,
    slack: SlackRuntime?,
    onOpenSlack: () -> Unit,
    onBack: () -> Unit,
    scrollState: ScrollState = rememberScrollState(),
) {
    PageScaffold(
        stringResource(R.string.messaging_channels_title),
        onBack = onBack,
        scrollState = scrollState,
    ) {
        PageIntro(stringResource(R.string.messaging_channels_intro))

        GroupLabel(stringResource(R.string.messaging_channels_section))
        GroupCard {
            ListRow(
                MikaIcons.Chats,
                stringResource(R.string.wechat_title),
                subtitle = stringResource(R.string.messaging_wechat_subtitle),
                first = true,
                onClick = onOpenWechat,
            ) {
                WechatEntryStatus(wechatState, wechatBound)
                RowChevron()
            }
            ListRow(
                MikaIcons.Message,
                stringResource(R.string.telegram_title),
                subtitle = stringResource(R.string.messaging_telegram_subtitle),
                onClick = onOpenTelegram,
            ) {
                TelegramEntryStatus(telegramState, telegramBound)
                RowChevron()
            }
            if (discord != null) {
                ListRow(
                    MikaIcons.Message,
                    stringResource(R.string.discord_title),
                    subtitle = stringResource(R.string.discord_entry_subtitle),
                    onClick = onOpenDiscord,
                ) {
                    StatusPill(DiscordEntryStatus(discord))
                    RowChevron()
                }
            }
            if (slack != null) {
                ListRow(
                    MikaIcons.Message,
                    stringResource(R.string.slack_title),
                    subtitle = stringResource(R.string.slack_entry_subtitle),
                    onClick = onOpenSlack,
                ) {
                    StatusPill(SlackEntryStatus(slack))
                    RowChevron()
                }
            }
        }
    }
}

/** Concise live status summary shown on the Settings Home "Messaging channels" row. */
@Composable
internal fun RowScope.MessagingChannelsSummary(
    wechatState: ChannelConnectionState,
    telegramState: ChannelConnectionState,
    discord: DiscordRuntime?,
    slack: SlackRuntime?,
) {
    val discordState = discord?.state?.collectAsState()?.value
    val slackState = slack?.state?.collectAsState()?.value
    val connectedCount = countConnectedChannels(
        wechatConnected = wechatState is ChannelConnectionState.Connected,
        telegramConnected = telegramState is ChannelConnectionState.Connected,
        discordConnected = discordState is ChannelConnectionState.Connected,
        slackConnected = slackState is ChannelConnectionState.Connected,
    )
    // 和设置首页其他行一样用 RowValue:字号、颜色、放不下时省略都跟着行尾的统一规则走
    RowValue(
        if (connectedCount > 0) stringResource(R.string.messaging_channels_connected_count, connectedCount)
        else stringResource(R.string.messaging_channels_none_connected),
    )
}

internal fun countConnectedChannels(
    wechatConnected: Boolean,
    telegramConnected: Boolean,
    discordConnected: Boolean,
    slackConnected: Boolean,
): Int = listOf(wechatConnected, telegramConnected, discordConnected, slackConnected).count { it }
