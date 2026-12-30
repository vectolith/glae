package com.vectolith.uiux

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.SouthEast
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Semantic icon names shared by every GLÆ platform, backed by real Material icons.
 *  The same names exist as SF Symbols on Apple and Material Symbols on the web showcase;
 *  the source of truth is specs/icons/icons.json. */
object VLIcons {
    val `add`: ImageVector get() = Icons.Rounded.Add
    val `arrowBack`: ImageVector get() = Icons.Rounded.ArrowBack
    val `arrowDown`: ImageVector get() = Icons.Rounded.ArrowDownward
    val `arrowDownRight`: ImageVector get() = Icons.Rounded.SouthEast
    val `arrowForward`: ImageVector get() = Icons.Rounded.ArrowForward
    val `arrowUp`: ImageVector get() = Icons.Rounded.ArrowUpward
    val `arrowUpRight`: ImageVector get() = Icons.Rounded.NorthEast
    val `attach`: ImageVector get() = Icons.Rounded.AttachFile
    val `backspace`: ImageVector get() = Icons.Rounded.Backspace
    val `barChart`: ImageVector get() = Icons.Rounded.BarChart
    val `bolt`: ImageVector get() = Icons.Rounded.Bolt
    val `bookmark`: ImageVector get() = Icons.Rounded.Bookmark
    val `bookmarkBorder`: ImageVector get() = Icons.Rounded.BookmarkBorder
    val `calendar`: ImageVector get() = Icons.Rounded.CalendarMonth
    val `call`: ImageVector get() = Icons.Rounded.Call
    val `camera`: ImageVector get() = Icons.Rounded.PhotoCamera
    val `cancel`: ImageVector get() = Icons.Rounded.Cancel
    val `cart`: ImageVector get() = Icons.Rounded.ShoppingCart
    val `chat`: ImageVector get() = Icons.Rounded.ChatBubble
    val `check`: ImageVector get() = Icons.Rounded.Check
    val `checkCircle`: ImageVector get() = Icons.Rounded.CheckCircle
    val `chevronDown`: ImageVector get() = Icons.Rounded.KeyboardArrowDown
    val `chevronLeft`: ImageVector get() = Icons.Rounded.ChevronLeft
    val `chevronRight`: ImageVector get() = Icons.Rounded.ChevronRight
    val `chevronUp`: ImageVector get() = Icons.Rounded.KeyboardArrowUp
    val `chevronUpDown`: ImageVector get() = Icons.Rounded.UnfoldMore
    val `clock`: ImageVector get() = Icons.Rounded.Schedule
    val `close`: ImageVector get() = Icons.Rounded.Close
    val `closeCircle`: ImageVector get() = Icons.Rounded.Cancel
    val `copy`: ImageVector get() = Icons.Rounded.ContentCopy
    val `creditCard`: ImageVector get() = Icons.Rounded.CreditCard
    val `delete`: ImageVector get() = Icons.Rounded.Delete
    val `directions`: ImageVector get() = Icons.Rounded.Directions
    val `download`: ImageVector get() = Icons.Rounded.Download
    val `dragHandle`: ImageVector get() = Icons.Rounded.DragIndicator
    val `edit`: ImageVector get() = Icons.Rounded.Edit
    val `error`: ImageVector get() = Icons.Rounded.Error
    val `explore`: ImageVector get() = Icons.Rounded.Explore
    val `favorite`: ImageVector get() = Icons.Rounded.Favorite
    val `favoriteBorder`: ImageVector get() = Icons.Rounded.FavoriteBorder
    val `file`: ImageVector get() = Icons.Rounded.Description
    val `filter`: ImageVector get() = Icons.Rounded.FilterList
    val `flag`: ImageVector get() = Icons.Rounded.Flag
    val `folder`: ImageVector get() = Icons.Rounded.Folder
    val `gridView`: ImageVector get() = Icons.Rounded.GridView
    val `group`: ImageVector get() = Icons.Rounded.Group
    val `help`: ImageVector get() = Icons.Rounded.Help
    val `history`: ImageVector get() = Icons.Rounded.History
    val `home`: ImageVector get() = Icons.Rounded.Home
    val `image`: ImageVector get() = Icons.Rounded.Image
    val `inbox`: ImageVector get() = Icons.Rounded.Inbox
    val `info`: ImageVector get() = Icons.Rounded.Info
    val `keyboard`: ImageVector get() = Icons.Rounded.Keyboard
    val `language`: ImageVector get() = Icons.Rounded.Language
    val `link`: ImageVector get() = Icons.Rounded.Link
    val `lock`: ImageVector get() = Icons.Rounded.Lock
    val `mail`: ImageVector get() = Icons.Rounded.Mail
    val `mapPin`: ImageVector get() = Icons.Rounded.LocationOn
    val `menu`: ImageVector get() = Icons.Rounded.Menu
    val `menuBook`: ImageVector get() = Icons.Rounded.MenuBook
    val `mic`: ImageVector get() = Icons.Rounded.Mic
    val `micOff`: ImageVector get() = Icons.Rounded.MicOff
    val `moreHorizontal`: ImageVector get() = Icons.Rounded.MoreHoriz
    val `moreVertical`: ImageVector get() = Icons.Rounded.MoreVert
    val `musicNote`: ImageVector get() = Icons.Rounded.MusicNote
    val `notifications`: ImageVector get() = Icons.Rounded.Notifications
    val `pause`: ImageVector get() = Icons.Rounded.Pause
    val `person`: ImageVector get() = Icons.Rounded.Person
    val `play`: ImageVector get() = Icons.Rounded.PlayArrow
    val `print`: ImageVector get() = Icons.Rounded.Print
    val `pushPin`: ImageVector get() = Icons.Rounded.PushPin
    val `qrCode`: ImageVector get() = Icons.Rounded.QrCode2
    val `radioOutline`: ImageVector get() = Icons.Rounded.RadioButtonUnchecked
    val `receipt`: ImageVector get() = Icons.Rounded.ReceiptLong
    val `record`: ImageVector get() = Icons.Rounded.FiberManualRecord
    val `refresh`: ImageVector get() = Icons.Rounded.Refresh
    val `remove`: ImageVector get() = Icons.Rounded.Remove
    val `search`: ImageVector get() = Icons.Rounded.Search
    val `send`: ImageVector get() = Icons.Rounded.Send
    val `settings`: ImageVector get() = Icons.Rounded.Settings
    val `share`: ImageVector get() = Icons.Rounded.Share
    val `shield`: ImageVector get() = Icons.Rounded.Shield
    val `shoppingBag`: ImageVector get() = Icons.Rounded.ShoppingBag
    val `sort`: ImageVector get() = Icons.Rounded.Sort
    val `sparkle`: ImageVector get() = Icons.Rounded.AutoAwesome
    val `star`: ImageVector get() = Icons.Rounded.Star
    val `starOutline`: ImageVector get() = Icons.Rounded.StarBorder
    val `stop`: ImageVector get() = Icons.Rounded.Stop
    val `sync`: ImageVector get() = Icons.Rounded.Sync
    val `tag`: ImageVector get() = Icons.Rounded.Sell
    val `timer`: ImageVector get() = Icons.Rounded.Timer
    val `trendingUp`: ImageVector get() = Icons.Rounded.TrendingUp
    val `tune`: ImageVector get() = Icons.Rounded.Tune
    val `upload`: ImageVector get() = Icons.Rounded.Upload
    val `verified`: ImageVector get() = Icons.Rounded.Verified
    val `videocam`: ImageVector get() = Icons.Rounded.Videocam
    val `viewList`: ImageVector get() = Icons.Rounded.ViewList
    val `visibility`: ImageVector get() = Icons.Rounded.Visibility
    val `visibilityOff`: ImageVector get() = Icons.Rounded.VisibilityOff
    val `volumeOff`: ImageVector get() = Icons.Rounded.VolumeOff
    val `volumeUp`: ImageVector get() = Icons.Rounded.VolumeUp
    val `wallet`: ImageVector get() = Icons.Rounded.AccountBalanceWallet
    val `warning`: ImageVector get() = Icons.Rounded.Warning
    val `wifiOff`: ImageVector get() = Icons.Rounded.WifiOff
}

/** Draws a GLÆ semantic icon (real Material icon) tinted with the given colour. */
@Composable
fun VLIconView(
    icon: ImageVector,
    tint: Color,
    size: Dp = VLIcon.medium.dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    Icon(imageVector = icon, contentDescription = contentDescription, tint = tint, modifier = modifier.size(size))
}
