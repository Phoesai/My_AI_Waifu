package com.phoesai.projectwaifu.wechat

import com.phoesai.projectwaifu.channel.PreparedInboundImage
import com.phoesai.projectwaifu.channel.prepareInboundImage
import com.phoesai.projectwaifu.core.cap.wechat.WechatDownloadedImage

internal fun prepareWechatImage(image: WechatDownloadedImage): PreparedWechatImage =
    prepareInboundImage(image.bytes, image.extension)
