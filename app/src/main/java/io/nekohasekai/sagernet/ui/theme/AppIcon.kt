package io.nekohasekai.sagernet.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import io.nekohasekai.sagernet.R
import androidx.compose.material.icons.automirrored.filled.AddToHomeScreen as FilledAddToHomeScreen
import androidx.compose.material.icons.automirrored.outlined.AddToHomeScreen as OutlinedAddToHomeScreen
import androidx.compose.material.icons.automirrored.filled.AltRoute as FilledAltRoute
import androidx.compose.material.icons.automirrored.outlined.AltRoute as OutlinedAltRoute
import androidx.compose.material.icons.automirrored.filled.ArrowBack as FilledArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowBack as OutlinedArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward as FilledArrowForward
import androidx.compose.material.icons.automirrored.outlined.ArrowForward as OutlinedArrowForward
import androidx.compose.material.icons.automirrored.filled.ArrowRight as FilledArrowRight
import androidx.compose.material.icons.automirrored.outlined.ArrowRight as OutlinedArrowRight
import androidx.compose.material.icons.automirrored.filled.DriveFileMove as FilledDriveFileMove
import androidx.compose.material.icons.automirrored.outlined.DriveFileMove as OutlinedDriveFileMove
import androidx.compose.material.icons.automirrored.filled.HelpOutline as FilledHelpOutline
import androidx.compose.material.icons.automirrored.outlined.HelpOutline as OutlinedHelpOutline
import androidx.compose.material.icons.automirrored.filled.Input as FilledInput
import androidx.compose.material.icons.automirrored.outlined.Input as OutlinedInput
import androidx.compose.material.icons.automirrored.filled.Login as FilledLogin
import androidx.compose.material.icons.automirrored.outlined.Login as OutlinedLogin
import androidx.compose.material.icons.automirrored.filled.Logout as FilledLogout
import androidx.compose.material.icons.automirrored.outlined.Logout as OutlinedLogout
import androidx.compose.material.icons.automirrored.filled.Rule as FilledRule
import androidx.compose.material.icons.automirrored.outlined.Rule as OutlinedRule
import androidx.compose.material.icons.automirrored.filled.Sort as FilledSort
import androidx.compose.material.icons.automirrored.outlined.Sort as OutlinedSort
import androidx.compose.material.icons.automirrored.filled.TrendingFlat as FilledTrendingFlat
import androidx.compose.material.icons.automirrored.outlined.TrendingFlat as OutlinedTrendingFlat
import androidx.compose.material.icons.filled.AccountTree as FilledAccountTree
import androidx.compose.material.icons.outlined.AccountTree as OutlinedAccountTree
import androidx.compose.material.icons.filled.Add as FilledAdd
import androidx.compose.material.icons.outlined.Add as OutlinedAdd
import androidx.compose.material.icons.filled.AdminPanelSettings as FilledAdminPanelSettings
import androidx.compose.material.icons.outlined.AdminPanelSettings as OutlinedAdminPanelSettings
import androidx.compose.material.icons.filled.Android as FilledAndroid
import androidx.compose.material.icons.outlined.Android as OutlinedAndroid
import androidx.compose.material.icons.filled.Animation as FilledAnimation
import androidx.compose.material.icons.outlined.Animation as OutlinedAnimation
import androidx.compose.material.icons.filled.Apps as FilledApps
import androidx.compose.material.icons.outlined.Apps as OutlinedApps
import androidx.compose.material.icons.filled.ArrowDownward as FilledArrowDownward
import androidx.compose.material.icons.outlined.ArrowDownward as OutlinedArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward as FilledArrowUpward
import androidx.compose.material.icons.outlined.ArrowUpward as OutlinedArrowUpward
import androidx.compose.material.icons.filled.AspectRatio as FilledAspectRatio
import androidx.compose.material.icons.outlined.AspectRatio as OutlinedAspectRatio
import androidx.compose.material.icons.filled.AutoFixHigh as FilledAutoFixHigh
import androidx.compose.material.icons.outlined.AutoFixHigh as OutlinedAutoFixHigh
import androidx.compose.material.icons.filled.AvTimer as FilledAvTimer
import androidx.compose.material.icons.outlined.AvTimer as OutlinedAvTimer
import androidx.compose.material.icons.filled.Badge as FilledBadge
import androidx.compose.material.icons.outlined.Badge as OutlinedBadge
import androidx.compose.material.icons.filled.BarChart as FilledBarChart
import androidx.compose.material.icons.outlined.BarChart as OutlinedBarChart
import androidx.compose.material.icons.filled.BatteryChargingFull as FilledBatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryChargingFull as OutlinedBatteryChargingFull
import androidx.compose.material.icons.filled.Block as FilledBlock
import androidx.compose.material.icons.outlined.Block as OutlinedBlock
import androidx.compose.material.icons.filled.BlurOn as FilledBlurOn
import androidx.compose.material.icons.outlined.BlurOn as OutlinedBlurOn
import androidx.compose.material.icons.filled.Bolt as FilledBolt
import androidx.compose.material.icons.outlined.Bolt as OutlinedBolt
import androidx.compose.material.icons.filled.BookmarkBorder as FilledBookmarkBorder
import androidx.compose.material.icons.outlined.BookmarkBorder as OutlinedBookmarkBorder
import androidx.compose.material.icons.filled.BrightnessMedium as FilledBrightnessMedium
import androidx.compose.material.icons.outlined.BrightnessMedium as OutlinedBrightnessMedium
import androidx.compose.material.icons.filled.Brush as FilledBrush
import androidx.compose.material.icons.outlined.Brush as OutlinedBrush
import androidx.compose.material.icons.filled.BugReport as FilledBugReport
import androidx.compose.material.icons.outlined.BugReport as OutlinedBugReport
import androidx.compose.material.icons.filled.Build as FilledBuild
import androidx.compose.material.icons.outlined.Build as OutlinedBuild
import androidx.compose.material.icons.filled.Cached as FilledCached
import androidx.compose.material.icons.outlined.Cached as OutlinedCached
import androidx.compose.material.icons.automirrored.filled.CallMade as FilledCallMade
import androidx.compose.material.icons.automirrored.outlined.CallMade as OutlinedCallMade
import androidx.compose.material.icons.automirrored.filled.CallSplit as FilledCallSplit
import androidx.compose.material.icons.automirrored.outlined.CallSplit as OutlinedCallSplit
import androidx.compose.material.icons.filled.CallToAction as FilledCallToAction
import androidx.compose.material.icons.outlined.CallToAction as OutlinedCallToAction
import androidx.compose.material.icons.filled.Campaign as FilledCampaign
import androidx.compose.material.icons.outlined.Campaign as OutlinedCampaign
import androidx.compose.material.icons.filled.Category as FilledCategory
import androidx.compose.material.icons.outlined.Category as OutlinedCategory
import androidx.compose.material.icons.filled.Celebration as FilledCelebration
import androidx.compose.material.icons.outlined.Celebration as OutlinedCelebration
import androidx.compose.material.icons.filled.CellTower as FilledCellTower
import androidx.compose.material.icons.outlined.CellTower as OutlinedCellTower
import androidx.compose.material.icons.filled.Check as FilledCheck
import androidx.compose.material.icons.outlined.Check as OutlinedCheck
import androidx.compose.material.icons.filled.Checklist as FilledChecklist
import androidx.compose.material.icons.outlined.Checklist as OutlinedChecklist
import androidx.compose.material.icons.filled.ChevronRight as FilledChevronRight
import androidx.compose.material.icons.outlined.ChevronRight as OutlinedChevronRight
import androidx.compose.material.icons.filled.CleaningServices as FilledCleaningServices
import androidx.compose.material.icons.outlined.CleaningServices as OutlinedCleaningServices
import androidx.compose.material.icons.filled.ClearAll as FilledClearAll
import androidx.compose.material.icons.outlined.ClearAll as OutlinedClearAll
import androidx.compose.material.icons.filled.Close as FilledClose
import androidx.compose.material.icons.outlined.Close as OutlinedClose
import androidx.compose.material.icons.filled.Cloud as FilledCloud
import androidx.compose.material.icons.outlined.Cloud as OutlinedCloud
import androidx.compose.material.icons.filled.CloudDownload as FilledCloudDownload
import androidx.compose.material.icons.outlined.CloudDownload as OutlinedCloudDownload
import androidx.compose.material.icons.filled.CloudOff as FilledCloudOff
import androidx.compose.material.icons.outlined.CloudOff as OutlinedCloudOff
import androidx.compose.material.icons.filled.CloudQueue as FilledCloudQueue
import androidx.compose.material.icons.outlined.CloudQueue as OutlinedCloudQueue
import androidx.compose.material.icons.filled.CloudSync as FilledCloudSync
import androidx.compose.material.icons.outlined.CloudSync as OutlinedCloudSync
import androidx.compose.material.icons.filled.CloudUpload as FilledCloudUpload
import androidx.compose.material.icons.outlined.CloudUpload as OutlinedCloudUpload
import androidx.compose.material.icons.filled.Code as FilledCode
import androidx.compose.material.icons.outlined.Code as OutlinedCode
import androidx.compose.material.icons.filled.ColorLens as FilledColorLens
import androidx.compose.material.icons.outlined.ColorLens as OutlinedColorLens
import androidx.compose.material.icons.filled.Colorize as FilledColorize
import androidx.compose.material.icons.outlined.Colorize as OutlinedColorize
import androidx.compose.material.icons.filled.Construction as FilledConstruction
import androidx.compose.material.icons.outlined.Construction as OutlinedConstruction
import androidx.compose.material.icons.filled.ContentCopy as FilledContentCopy
import androidx.compose.material.icons.outlined.ContentCopy as OutlinedContentCopy
import androidx.compose.material.icons.filled.ContentPaste as FilledContentPaste
import androidx.compose.material.icons.outlined.ContentPaste as OutlinedContentPaste
import androidx.compose.material.icons.filled.Contrast as FilledContrast
import androidx.compose.material.icons.outlined.Contrast as OutlinedContrast
import androidx.compose.material.icons.filled.DarkMode as FilledDarkMode
import androidx.compose.material.icons.outlined.DarkMode as OutlinedDarkMode
import androidx.compose.material.icons.filled.Dashboard as FilledDashboard
import androidx.compose.material.icons.outlined.Dashboard as OutlinedDashboard
import androidx.compose.material.icons.filled.DataObject as FilledDataObject
import androidx.compose.material.icons.outlined.DataObject as OutlinedDataObject
import androidx.compose.material.icons.filled.DataUsage as FilledDataUsage
import androidx.compose.material.icons.outlined.DataUsage as OutlinedDataUsage
import androidx.compose.material.icons.filled.Delete as FilledDelete
import androidx.compose.material.icons.outlined.Delete as OutlinedDelete
import androidx.compose.material.icons.filled.DeleteOutline as FilledDeleteOutline
import androidx.compose.material.icons.outlined.DeleteOutline as OutlinedDeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep as FilledDeleteSweep
import androidx.compose.material.icons.outlined.DeleteSweep as OutlinedDeleteSweep
import androidx.compose.material.icons.filled.Deselect as FilledDeselect
import androidx.compose.material.icons.outlined.Deselect as OutlinedDeselect
import androidx.compose.material.icons.filled.DesignServices as FilledDesignServices
import androidx.compose.material.icons.outlined.DesignServices as OutlinedDesignServices
import androidx.compose.material.icons.filled.DeveloperMode as FilledDeveloperMode
import androidx.compose.material.icons.outlined.DeveloperMode as OutlinedDeveloperMode
import androidx.compose.material.icons.filled.DeviceHub as FilledDeviceHub
import androidx.compose.material.icons.outlined.DeviceHub as OutlinedDeviceHub
import androidx.compose.material.icons.filled.Devices as FilledDevices
import androidx.compose.material.icons.outlined.Devices as OutlinedDevices
import androidx.compose.material.icons.filled.Dialpad as FilledDialpad
import androidx.compose.material.icons.outlined.Dialpad as OutlinedDialpad
import androidx.compose.material.icons.filled.Dns as FilledDns
import androidx.compose.material.icons.outlined.Dns as OutlinedDns
import androidx.compose.material.icons.filled.DoNotDisturbOn as FilledDoNotDisturbOn
import androidx.compose.material.icons.outlined.DoNotDisturbOn as OutlinedDoNotDisturbOn
import androidx.compose.material.icons.filled.Domain as FilledDomain
import androidx.compose.material.icons.outlined.Domain as OutlinedDomain
import androidx.compose.material.icons.filled.Download as FilledDownload
import androidx.compose.material.icons.outlined.Download as OutlinedDownload
import androidx.compose.material.icons.filled.Edit as FilledEdit
import androidx.compose.material.icons.outlined.Edit as OutlinedEdit
import androidx.compose.material.icons.filled.EnhancedEncryption as FilledEnhancedEncryption
import androidx.compose.material.icons.outlined.EnhancedEncryption as OutlinedEnhancedEncryption
import androidx.compose.material.icons.filled.ErrorOutline as FilledErrorOutline
import androidx.compose.material.icons.outlined.ErrorOutline as OutlinedErrorOutline
import androidx.compose.material.icons.filled.ExpandLess as FilledExpandLess
import androidx.compose.material.icons.outlined.ExpandLess as OutlinedExpandLess
import androidx.compose.material.icons.filled.ExpandMore as FilledExpandMore
import androidx.compose.material.icons.outlined.ExpandMore as OutlinedExpandMore
import androidx.compose.material.icons.filled.Extension as FilledExtension
import androidx.compose.material.icons.outlined.Extension as OutlinedExtension
import androidx.compose.material.icons.filled.Favorite as FilledFavorite
import androidx.compose.material.icons.outlined.Favorite as OutlinedFavorite
import androidx.compose.material.icons.filled.FileCopy as FilledFileCopy
import androidx.compose.material.icons.outlined.FileCopy as OutlinedFileCopy
import androidx.compose.material.icons.filled.FileDownload as FilledFileDownload
import androidx.compose.material.icons.outlined.FileDownload as OutlinedFileDownload
import androidx.compose.material.icons.filled.FileOpen as FilledFileOpen
import androidx.compose.material.icons.outlined.FileOpen as OutlinedFileOpen
import androidx.compose.material.icons.filled.FilterAlt as FilledFilterAlt
import androidx.compose.material.icons.outlined.FilterAlt as OutlinedFilterAlt
import androidx.compose.material.icons.filled.FilterList as FilledFilterList
import androidx.compose.material.icons.outlined.FilterList as OutlinedFilterList
import androidx.compose.material.icons.filled.Fingerprint as FilledFingerprint
import androidx.compose.material.icons.outlined.Fingerprint as OutlinedFingerprint
import androidx.compose.material.icons.filled.FlashOff as FilledFlashOff
import androidx.compose.material.icons.outlined.FlashOff as OutlinedFlashOff
import androidx.compose.material.icons.filled.FlashOn as FilledFlashOn
import androidx.compose.material.icons.outlined.FlashOn as OutlinedFlashOn
import androidx.compose.material.icons.filled.Folder as FilledFolder
import androidx.compose.material.icons.outlined.Folder as OutlinedFolder
import androidx.compose.material.icons.filled.FolderCopy as FilledFolderCopy
import androidx.compose.material.icons.outlined.FolderCopy as OutlinedFolderCopy
import androidx.compose.material.icons.filled.FolderOpen as FilledFolderOpen
import androidx.compose.material.icons.outlined.FolderOpen as OutlinedFolderOpen
import androidx.compose.material.icons.filled.FolderZip as FilledFolderZip
import androidx.compose.material.icons.outlined.FolderZip as OutlinedFolderZip
import androidx.compose.material.icons.filled.FormatColorFill as FilledFormatColorFill
import androidx.compose.material.icons.outlined.FormatColorFill as OutlinedFormatColorFill
import androidx.compose.material.icons.filled.FormatListNumbered as FilledFormatListNumbered
import androidx.compose.material.icons.outlined.FormatListNumbered as OutlinedFormatListNumbered
import androidx.compose.material.icons.filled.FormatSize as FilledFormatSize
import androidx.compose.material.icons.outlined.FormatSize as OutlinedFormatSize
import androidx.compose.material.icons.filled.Forum as FilledForum
import androidx.compose.material.icons.outlined.Forum as OutlinedForum
import androidx.compose.material.icons.filled.GppGood as FilledGppGood
import androidx.compose.material.icons.outlined.GppGood as OutlinedGppGood
import androidx.compose.material.icons.filled.GridView as FilledGridView
import androidx.compose.material.icons.outlined.GridView as OutlinedGridView
import androidx.compose.material.icons.filled.Groups as FilledGroups
import androidx.compose.material.icons.outlined.Groups as OutlinedGroups
import androidx.compose.material.icons.filled.Http as FilledHttp
import androidx.compose.material.icons.outlined.Http as OutlinedHttp
import androidx.compose.material.icons.filled.Https as FilledHttps
import androidx.compose.material.icons.outlined.Https as OutlinedHttps
import androidx.compose.material.icons.filled.Hub as FilledHub
import androidx.compose.material.icons.outlined.Hub as OutlinedHub
import androidx.compose.material.icons.filled.Image as FilledImage
import androidx.compose.material.icons.outlined.Image as OutlinedImage
import androidx.compose.material.icons.filled.Info as FilledInfo
import androidx.compose.material.icons.outlined.Info as OutlinedInfo
import androidx.compose.material.icons.filled.Interests as FilledInterests
import androidx.compose.material.icons.outlined.Interests as OutlinedInterests
import androidx.compose.material.icons.filled.Inventory2 as FilledInventory2
import androidx.compose.material.icons.outlined.Inventory2 as OutlinedInventory2
import androidx.compose.material.icons.filled.InvertColors as FilledInvertColors
import androidx.compose.material.icons.outlined.InvertColors as OutlinedInvertColors
import androidx.compose.material.icons.filled.Key as FilledKey
import androidx.compose.material.icons.outlined.Key as OutlinedKey
import androidx.compose.material.icons.filled.KeyboardArrowDown as FilledKeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowDown as OutlinedKeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardDoubleArrowRight as FilledKeyboardDoubleArrowRight
import androidx.compose.material.icons.outlined.KeyboardDoubleArrowRight as OutlinedKeyboardDoubleArrowRight
import androidx.compose.material.icons.filled.Lan as FilledLan
import androidx.compose.material.icons.outlined.Lan as OutlinedLan
import androidx.compose.material.icons.filled.Language as FilledLanguage
import androidx.compose.material.icons.outlined.Language as OutlinedLanguage
import androidx.compose.material.icons.filled.Layers as FilledLayers
import androidx.compose.material.icons.outlined.Layers as OutlinedLayers
import androidx.compose.material.icons.filled.LayersClear as FilledLayersClear
import androidx.compose.material.icons.outlined.LayersClear as OutlinedLayersClear
import androidx.compose.material.icons.filled.LightMode as FilledLightMode
import androidx.compose.material.icons.outlined.LightMode as OutlinedLightMode
import androidx.compose.material.icons.filled.Link as FilledLink
import androidx.compose.material.icons.outlined.Link as OutlinedLink
import androidx.compose.material.icons.automirrored.filled.ListAlt as FilledListAlt
import androidx.compose.material.icons.automirrored.outlined.ListAlt as OutlinedListAlt
import androidx.compose.material.icons.filled.LocationOn as FilledLocationOn
import androidx.compose.material.icons.outlined.LocationOn as OutlinedLocationOn
import androidx.compose.material.icons.filled.Lock as FilledLock
import androidx.compose.material.icons.outlined.Lock as OutlinedLock
import androidx.compose.material.icons.filled.LockOpen as FilledLockOpen
import androidx.compose.material.icons.outlined.LockOpen as OutlinedLockOpen
import androidx.compose.material.icons.filled.Memory as FilledMemory
import androidx.compose.material.icons.outlined.Memory as OutlinedMemory
import androidx.compose.material.icons.filled.MoreVert as FilledMoreVert
import androidx.compose.material.icons.outlined.MoreVert as OutlinedMoreVert
import androidx.compose.material.icons.filled.MyLocation as FilledMyLocation
import androidx.compose.material.icons.outlined.MyLocation as OutlinedMyLocation
import androidx.compose.material.icons.filled.NetworkCheck as FilledNetworkCheck
import androidx.compose.material.icons.outlined.NetworkCheck as OutlinedNetworkCheck
import androidx.compose.material.icons.filled.NetworkPing as FilledNetworkPing
import androidx.compose.material.icons.outlined.NetworkPing as OutlinedNetworkPing
import androidx.compose.material.icons.filled.NewReleases as FilledNewReleases
import androidx.compose.material.icons.outlined.NewReleases as OutlinedNewReleases
import androidx.compose.material.icons.filled.Notifications as FilledNotifications
import androidx.compose.material.icons.outlined.Notifications as OutlinedNotifications
import androidx.compose.material.icons.filled.Numbers as FilledNumbers
import androidx.compose.material.icons.outlined.Numbers as OutlinedNumbers
import androidx.compose.material.icons.filled.Palette as FilledPalette
import androidx.compose.material.icons.outlined.Palette as OutlinedPalette
import androidx.compose.material.icons.filled.Password as FilledPassword
import androidx.compose.material.icons.outlined.Password as OutlinedPassword
import androidx.compose.material.icons.filled.Person as FilledPerson
import androidx.compose.material.icons.outlined.Person as OutlinedPerson
import androidx.compose.material.icons.filled.PhoneAndroid as FilledPhoneAndroid
import androidx.compose.material.icons.outlined.PhoneAndroid as OutlinedPhoneAndroid
import androidx.compose.material.icons.filled.PhotoLibrary as FilledPhotoLibrary
import androidx.compose.material.icons.outlined.PhotoLibrary as OutlinedPhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow as FilledPlayArrow
import androidx.compose.material.icons.outlined.PlayArrow as OutlinedPlayArrow
import androidx.compose.material.icons.filled.Policy as FilledPolicy
import androidx.compose.material.icons.outlined.Policy as OutlinedPolicy
import androidx.compose.material.icons.filled.PowerSettingsNew as FilledPowerSettingsNew
import androidx.compose.material.icons.outlined.PowerSettingsNew as OutlinedPowerSettingsNew
import androidx.compose.material.icons.filled.Public as FilledPublic
import androidx.compose.material.icons.outlined.Public as OutlinedPublic
import androidx.compose.material.icons.filled.PushPin as FilledPushPin
import androidx.compose.material.icons.outlined.PushPin as OutlinedPushPin
import androidx.compose.material.icons.filled.QrCode2 as FilledQrCode2
import androidx.compose.material.icons.outlined.QrCode2 as OutlinedQrCode2
import androidx.compose.material.icons.filled.QrCodeScanner as FilledQrCodeScanner
import androidx.compose.material.icons.outlined.QrCodeScanner as OutlinedQrCodeScanner
import androidx.compose.material.icons.filled.Radar as FilledRadar
import androidx.compose.material.icons.outlined.Radar as OutlinedRadar
import androidx.compose.material.icons.filled.RadioButtonChecked as FilledRadioButtonChecked
import androidx.compose.material.icons.outlined.RadioButtonChecked as OutlinedRadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked as FilledRadioButtonUnchecked
import androidx.compose.material.icons.outlined.RadioButtonUnchecked as OutlinedRadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh as FilledRefresh
import androidx.compose.material.icons.outlined.Refresh as OutlinedRefresh
import androidx.compose.material.icons.filled.Repeat as FilledRepeat
import androidx.compose.material.icons.outlined.Repeat as OutlinedRepeat
import androidx.compose.material.icons.filled.RestartAlt as FilledRestartAlt
import androidx.compose.material.icons.outlined.RestartAlt as OutlinedRestartAlt
import androidx.compose.material.icons.filled.Restore as FilledRestore
import androidx.compose.material.icons.outlined.Restore as OutlinedRestore
import androidx.compose.material.icons.filled.RocketLaunch as FilledRocketLaunch
import androidx.compose.material.icons.outlined.RocketLaunch as OutlinedRocketLaunch
import androidx.compose.material.icons.filled.Route as FilledRoute
import androidx.compose.material.icons.outlined.Route as OutlinedRoute
import androidx.compose.material.icons.filled.Router as FilledRouter
import androidx.compose.material.icons.outlined.Router as OutlinedRouter
import androidx.compose.material.icons.filled.RuleFolder as FilledRuleFolder
import androidx.compose.material.icons.outlined.RuleFolder as OutlinedRuleFolder
import androidx.compose.material.icons.filled.Schedule as FilledSchedule
import androidx.compose.material.icons.outlined.Schedule as OutlinedSchedule
import androidx.compose.material.icons.filled.Search as FilledSearch
import androidx.compose.material.icons.outlined.Search as OutlinedSearch
import androidx.compose.material.icons.filled.SearchOff as FilledSearchOff
import androidx.compose.material.icons.outlined.SearchOff as OutlinedSearchOff
import androidx.compose.material.icons.filled.Security as FilledSecurity
import androidx.compose.material.icons.outlined.Security as OutlinedSecurity
import androidx.compose.material.icons.filled.Settings as FilledSettings
import androidx.compose.material.icons.outlined.Settings as OutlinedSettings
import androidx.compose.material.icons.filled.SettingsCell as FilledSettingsCell
import androidx.compose.material.icons.outlined.SettingsCell as OutlinedSettingsCell
import androidx.compose.material.icons.filled.SettingsEthernet as FilledSettingsEthernet
import androidx.compose.material.icons.outlined.SettingsEthernet as OutlinedSettingsEthernet
import androidx.compose.material.icons.filled.SettingsInputComponent as FilledSettingsInputComponent
import androidx.compose.material.icons.outlined.SettingsInputComponent as OutlinedSettingsInputComponent
import androidx.compose.material.icons.filled.SettingsSuggest as FilledSettingsSuggest
import androidx.compose.material.icons.outlined.SettingsSuggest as OutlinedSettingsSuggest
import androidx.compose.material.icons.filled.Share as FilledShare
import androidx.compose.material.icons.outlined.Share as OutlinedShare
import androidx.compose.material.icons.filled.Shield as FilledShield
import androidx.compose.material.icons.outlined.Shield as OutlinedShield
import androidx.compose.material.icons.automirrored.filled.ShortText as FilledShortText
import androidx.compose.material.icons.automirrored.outlined.ShortText as OutlinedShortText
import androidx.compose.material.icons.filled.Shuffle as FilledShuffle
import androidx.compose.material.icons.outlined.Shuffle as OutlinedShuffle
import androidx.compose.material.icons.filled.SignalCellularAlt as FilledSignalCellularAlt
import androidx.compose.material.icons.outlined.SignalCellularAlt as OutlinedSignalCellularAlt
import androidx.compose.material.icons.filled.SortByAlpha as FilledSortByAlpha
import androidx.compose.material.icons.outlined.SortByAlpha as OutlinedSortByAlpha
import androidx.compose.material.icons.filled.SpaceBar as FilledSpaceBar
import androidx.compose.material.icons.outlined.SpaceBar as OutlinedSpaceBar
import androidx.compose.material.icons.filled.Speed as FilledSpeed
import androidx.compose.material.icons.outlined.Speed as OutlinedSpeed
import androidx.compose.material.icons.filled.Stop as FilledStop
import androidx.compose.material.icons.outlined.Stop as OutlinedStop
import androidx.compose.material.icons.filled.Storage as FilledStorage
import androidx.compose.material.icons.outlined.Storage as OutlinedStorage
import androidx.compose.material.icons.filled.Straighten as FilledStraighten
import androidx.compose.material.icons.outlined.Straighten as OutlinedStraighten
import androidx.compose.material.icons.filled.Stream as FilledStream
import androidx.compose.material.icons.outlined.Stream as OutlinedStream
import androidx.compose.material.icons.filled.Style as FilledStyle
import androidx.compose.material.icons.outlined.Style as OutlinedStyle
import androidx.compose.material.icons.filled.SwapHoriz as FilledSwapHoriz
import androidx.compose.material.icons.outlined.SwapHoriz as OutlinedSwapHoriz
import androidx.compose.material.icons.filled.SwapVert as FilledSwapVert
import androidx.compose.material.icons.outlined.SwapVert as OutlinedSwapVert
import androidx.compose.material.icons.filled.Sync as FilledSync
import androidx.compose.material.icons.outlined.Sync as OutlinedSync
import androidx.compose.material.icons.filled.SyncAlt as FilledSyncAlt
import androidx.compose.material.icons.outlined.SyncAlt as OutlinedSyncAlt
import androidx.compose.material.icons.filled.Tab as FilledTab
import androidx.compose.material.icons.outlined.Tab as OutlinedTab
import androidx.compose.material.icons.filled.Tag as FilledTag
import androidx.compose.material.icons.outlined.Tag as OutlinedTag
import androidx.compose.material.icons.filled.Terminal as FilledTerminal
import androidx.compose.material.icons.outlined.Terminal as OutlinedTerminal
import androidx.compose.material.icons.filled.Timer as FilledTimer
import androidx.compose.material.icons.outlined.Timer as OutlinedTimer
import androidx.compose.material.icons.filled.Title as FilledTitle
import androidx.compose.material.icons.outlined.Title as OutlinedTitle
import androidx.compose.material.icons.filled.Tonality as FilledTonality
import androidx.compose.material.icons.outlined.Tonality as OutlinedTonality
import androidx.compose.material.icons.filled.TouchApp as FilledTouchApp
import androidx.compose.material.icons.outlined.TouchApp as OutlinedTouchApp
import androidx.compose.material.icons.filled.Traffic as FilledTraffic
import androidx.compose.material.icons.outlined.Traffic as OutlinedTraffic
import androidx.compose.material.icons.filled.TravelExplore as FilledTravelExplore
import androidx.compose.material.icons.outlined.TravelExplore as OutlinedTravelExplore
import androidx.compose.material.icons.automirrored.filled.TrendingUp as FilledTrendingUp
import androidx.compose.material.icons.automirrored.outlined.TrendingUp as OutlinedTrendingUp
import androidx.compose.material.icons.filled.Tune as FilledTune
import androidx.compose.material.icons.outlined.Tune as OutlinedTune
import androidx.compose.material.icons.filled.Update as FilledUpdate
import androidx.compose.material.icons.outlined.Update as OutlinedUpdate
import androidx.compose.material.icons.filled.Upload as FilledUpload
import androidx.compose.material.icons.outlined.Upload as OutlinedUpload
import androidx.compose.material.icons.filled.VerifiedUser as FilledVerifiedUser
import androidx.compose.material.icons.outlined.VerifiedUser as OutlinedVerifiedUser
import androidx.compose.material.icons.filled.ViewStream as FilledViewStream
import androidx.compose.material.icons.outlined.ViewStream as OutlinedViewStream
import androidx.compose.material.icons.filled.Visibility as FilledVisibility
import androidx.compose.material.icons.outlined.Visibility as OutlinedVisibility
import androidx.compose.material.icons.filled.VisibilityOff as FilledVisibilityOff
import androidx.compose.material.icons.outlined.VisibilityOff as OutlinedVisibilityOff
import androidx.compose.material.icons.filled.VpnKey as FilledVpnKey
import androidx.compose.material.icons.outlined.VpnKey as OutlinedVpnKey
import androidx.compose.material.icons.filled.VpnLock as FilledVpnLock
import androidx.compose.material.icons.outlined.VpnLock as OutlinedVpnLock
import androidx.compose.material.icons.filled.Warning as FilledWarning
import androidx.compose.material.icons.outlined.Warning as OutlinedWarning
import androidx.compose.material.icons.filled.WarningAmber as FilledWarningAmber
import androidx.compose.material.icons.outlined.WarningAmber as OutlinedWarningAmber
import androidx.compose.material.icons.filled.Wifi as FilledWifi
import androidx.compose.material.icons.outlined.Wifi as OutlinedWifi
import androidx.compose.material.icons.filled.WifiTethering as FilledWifiTethering
import androidx.compose.material.icons.outlined.WifiTethering as OutlinedWifiTethering
import androidx.compose.material.icons.filled.WorkspacePremium as FilledWorkspacePremium
import androidx.compose.material.icons.outlined.WorkspacePremium as OutlinedWorkspacePremium
import androidx.compose.material.icons.filled.ZoomIn as FilledZoomIn
import androidx.compose.material.icons.outlined.ZoomIn as OutlinedZoomIn

enum class IconStyle(
    @StringRes val labelRes: Int,
) {
    FILLED(R.string.ui_icon_style_filled),
    OUTLINED(R.string.ui_icon_style_outlined),
}

val LocalIconStyle = compositionLocalOf { IconStyle.FILLED }

fun resolveThemedIcon(
    icon: ImageVector,
    style: IconStyle,
): ImageVector {
    val shortName = icon.name.substringAfterLast('.')
    return when (style) {
        IconStyle.FILLED -> resolveFilledIcon(shortName) ?: icon
        IconStyle.OUTLINED -> resolveOutlinedIcon(shortName) ?: icon
    }
}

@Composable
fun Icon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    androidx.compose.material3.Icon(
        imageVector = resolveThemedIcon(imageVector, LocalIconStyle.current),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}

@Composable
fun Icon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    androidx.compose.material3.Icon(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}

@Composable
fun Icon(
    bitmap: ImageBitmap,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    androidx.compose.material3.Icon(
        bitmap = bitmap,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}

private fun resolveFilledIcon(name: String): ImageVector? = when (name) {
    "AddToHomeScreen" -> Icons.AutoMirrored.Filled.FilledAddToHomeScreen
    "AltRoute" -> Icons.AutoMirrored.Filled.FilledAltRoute
    "ArrowBack" -> Icons.AutoMirrored.Filled.FilledArrowBack
    "ArrowForward" -> Icons.AutoMirrored.Filled.FilledArrowForward
    "ArrowRight" -> Icons.AutoMirrored.Filled.FilledArrowRight
    "DriveFileMove" -> Icons.AutoMirrored.Filled.FilledDriveFileMove
    "HelpOutline" -> Icons.AutoMirrored.Filled.FilledHelpOutline
    "Input" -> Icons.AutoMirrored.Filled.FilledInput
    "Login" -> Icons.AutoMirrored.Filled.FilledLogin
    "Logout" -> Icons.AutoMirrored.Filled.FilledLogout
    "Rule" -> Icons.AutoMirrored.Filled.FilledRule
    "Sort" -> Icons.AutoMirrored.Filled.FilledSort
    "TrendingFlat" -> Icons.AutoMirrored.Filled.FilledTrendingFlat
    "AccountTree" -> Icons.Filled.FilledAccountTree
    "Add" -> Icons.Filled.FilledAdd
    "AdminPanelSettings" -> Icons.Filled.FilledAdminPanelSettings
    "Android" -> Icons.Filled.FilledAndroid
    "Animation" -> Icons.Filled.FilledAnimation
    "Apps" -> Icons.Filled.FilledApps
    "ArrowDownward" -> Icons.Filled.FilledArrowDownward
    "ArrowUpward" -> Icons.Filled.FilledArrowUpward
    "AspectRatio" -> Icons.Filled.FilledAspectRatio
    "AutoFixHigh" -> Icons.Filled.FilledAutoFixHigh
    "AvTimer" -> Icons.Filled.FilledAvTimer
    "Badge" -> Icons.Filled.FilledBadge
    "BarChart" -> Icons.Filled.FilledBarChart
    "BatteryChargingFull" -> Icons.Filled.FilledBatteryChargingFull
    "Block" -> Icons.Filled.FilledBlock
    "BlurOn" -> Icons.Filled.FilledBlurOn
    "Bolt" -> Icons.Filled.FilledBolt
    "BookmarkBorder" -> Icons.Filled.FilledBookmarkBorder
    "BrightnessMedium" -> Icons.Filled.FilledBrightnessMedium
    "Brush" -> Icons.Filled.FilledBrush
    "BugReport" -> Icons.Filled.FilledBugReport
    "Build" -> Icons.Filled.FilledBuild
    "Cached" -> Icons.Filled.FilledCached
    "CallMade" -> Icons.AutoMirrored.Filled.FilledCallMade
    "CallSplit" -> Icons.AutoMirrored.Filled.FilledCallSplit
    "CallToAction" -> Icons.Filled.FilledCallToAction
    "Campaign" -> Icons.Filled.FilledCampaign
    "Category" -> Icons.Filled.FilledCategory
    "Celebration" -> Icons.Filled.FilledCelebration
    "CellTower" -> Icons.Filled.FilledCellTower
    "Check" -> Icons.Filled.FilledCheck
    "Checklist" -> Icons.Filled.FilledChecklist
    "ChevronRight" -> Icons.Filled.FilledChevronRight
    "CleaningServices" -> Icons.Filled.FilledCleaningServices
    "ClearAll" -> Icons.Filled.FilledClearAll
    "Close" -> Icons.Filled.FilledClose
    "Cloud" -> Icons.Filled.FilledCloud
    "CloudDownload" -> Icons.Filled.FilledCloudDownload
    "CloudOff" -> Icons.Filled.FilledCloudOff
    "CloudQueue" -> Icons.Filled.FilledCloudQueue
    "CloudSync" -> Icons.Filled.FilledCloudSync
    "CloudUpload" -> Icons.Filled.FilledCloudUpload
    "Code" -> Icons.Filled.FilledCode
    "ColorLens" -> Icons.Filled.FilledColorLens
    "Colorize" -> Icons.Filled.FilledColorize
    "Construction" -> Icons.Filled.FilledConstruction
    "ContentCopy" -> Icons.Filled.FilledContentCopy
    "ContentPaste" -> Icons.Filled.FilledContentPaste
    "Contrast" -> Icons.Filled.FilledContrast
    "DarkMode" -> Icons.Filled.FilledDarkMode
    "Dashboard" -> Icons.Filled.FilledDashboard
    "DataObject" -> Icons.Filled.FilledDataObject
    "DataUsage" -> Icons.Filled.FilledDataUsage
    "Delete" -> Icons.Filled.FilledDelete
    "DeleteOutline" -> Icons.Filled.FilledDeleteOutline
    "DeleteSweep" -> Icons.Filled.FilledDeleteSweep
    "Deselect" -> Icons.Filled.FilledDeselect
    "DesignServices" -> Icons.Filled.FilledDesignServices
    "DeveloperMode" -> Icons.Filled.FilledDeveloperMode
    "DeviceHub" -> Icons.Filled.FilledDeviceHub
    "Devices" -> Icons.Filled.FilledDevices
    "Dialpad" -> Icons.Filled.FilledDialpad
    "Dns" -> Icons.Filled.FilledDns
    "DoNotDisturbOn" -> Icons.Filled.FilledDoNotDisturbOn
    "Domain" -> Icons.Filled.FilledDomain
    "Download" -> Icons.Filled.FilledDownload
    "Edit" -> Icons.Filled.FilledEdit
    "EnhancedEncryption" -> Icons.Filled.FilledEnhancedEncryption
    "ErrorOutline" -> Icons.Filled.FilledErrorOutline
    "ExpandLess" -> Icons.Filled.FilledExpandLess
    "ExpandMore" -> Icons.Filled.FilledExpandMore
    "Extension" -> Icons.Filled.FilledExtension
    "Favorite" -> Icons.Filled.FilledFavorite
    "FileCopy" -> Icons.Filled.FilledFileCopy
    "FileDownload" -> Icons.Filled.FilledFileDownload
    "FileOpen" -> Icons.Filled.FilledFileOpen
    "FilterAlt" -> Icons.Filled.FilledFilterAlt
    "FilterList" -> Icons.Filled.FilledFilterList
    "Fingerprint" -> Icons.Filled.FilledFingerprint
    "FlashOff" -> Icons.Filled.FilledFlashOff
    "FlashOn" -> Icons.Filled.FilledFlashOn
    "Folder" -> Icons.Filled.FilledFolder
    "FolderCopy" -> Icons.Filled.FilledFolderCopy
    "FolderOpen" -> Icons.Filled.FilledFolderOpen
    "FolderZip" -> Icons.Filled.FilledFolderZip
    "FormatColorFill" -> Icons.Filled.FilledFormatColorFill
    "FormatListNumbered" -> Icons.Filled.FilledFormatListNumbered
    "FormatSize" -> Icons.Filled.FilledFormatSize
    "Forum" -> Icons.Filled.FilledForum
    "GppGood" -> Icons.Filled.FilledGppGood
    "GridView" -> Icons.Filled.FilledGridView
    "Groups" -> Icons.Filled.FilledGroups
    "Http" -> Icons.Filled.FilledHttp
    "Https" -> Icons.Filled.FilledHttps
    "Hub" -> Icons.Filled.FilledHub
    "Image" -> Icons.Filled.FilledImage
    "Info" -> Icons.Filled.FilledInfo
    "Interests" -> Icons.Filled.FilledInterests
    "Inventory2" -> Icons.Filled.FilledInventory2
    "InvertColors" -> Icons.Filled.FilledInvertColors
    "Key" -> Icons.Filled.FilledKey
    "KeyboardArrowDown" -> Icons.Filled.FilledKeyboardArrowDown
    "KeyboardDoubleArrowRight" -> Icons.Filled.FilledKeyboardDoubleArrowRight
    "Lan" -> Icons.Filled.FilledLan
    "Language" -> Icons.Filled.FilledLanguage
    "Layers" -> Icons.Filled.FilledLayers
    "LayersClear" -> Icons.Filled.FilledLayersClear
    "LightMode" -> Icons.Filled.FilledLightMode
    "Link" -> Icons.Filled.FilledLink
    "ListAlt" -> Icons.AutoMirrored.Filled.FilledListAlt
    "LocationOn" -> Icons.Filled.FilledLocationOn
    "Lock" -> Icons.Filled.FilledLock
    "LockOpen" -> Icons.Filled.FilledLockOpen
    "Memory" -> Icons.Filled.FilledMemory
    "MoreVert" -> Icons.Filled.FilledMoreVert
    "MyLocation" -> Icons.Filled.FilledMyLocation
    "NetworkCheck" -> Icons.Filled.FilledNetworkCheck
    "NetworkPing" -> Icons.Filled.FilledNetworkPing
    "NewReleases" -> Icons.Filled.FilledNewReleases
    "Notifications" -> Icons.Filled.FilledNotifications
    "Numbers" -> Icons.Filled.FilledNumbers
    "Palette" -> Icons.Filled.FilledPalette
    "Password" -> Icons.Filled.FilledPassword
    "Person" -> Icons.Filled.FilledPerson
    "PhoneAndroid" -> Icons.Filled.FilledPhoneAndroid
    "PhotoLibrary" -> Icons.Filled.FilledPhotoLibrary
    "PlayArrow" -> Icons.Filled.FilledPlayArrow
    "Policy" -> Icons.Filled.FilledPolicy
    "PowerSettingsNew" -> Icons.Filled.FilledPowerSettingsNew
    "Public" -> Icons.Filled.FilledPublic
    "PushPin" -> Icons.Filled.FilledPushPin
    "QrCode2" -> Icons.Filled.FilledQrCode2
    "QrCodeScanner" -> Icons.Filled.FilledQrCodeScanner
    "Radar" -> Icons.Filled.FilledRadar
    "RadioButtonChecked" -> Icons.Filled.FilledRadioButtonChecked
    "RadioButtonUnchecked" -> Icons.Filled.FilledRadioButtonUnchecked
    "Refresh" -> Icons.Filled.FilledRefresh
    "Repeat" -> Icons.Filled.FilledRepeat
    "RestartAlt" -> Icons.Filled.FilledRestartAlt
    "Restore" -> Icons.Filled.FilledRestore
    "RocketLaunch" -> Icons.Filled.FilledRocketLaunch
    "Route" -> Icons.Filled.FilledRoute
    "Router" -> Icons.Filled.FilledRouter
    "RuleFolder" -> Icons.Filled.FilledRuleFolder
    "Schedule" -> Icons.Filled.FilledSchedule
    "Search" -> Icons.Filled.FilledSearch
    "SearchOff" -> Icons.Filled.FilledSearchOff
    "Security" -> Icons.Filled.FilledSecurity
    "Settings" -> Icons.Filled.FilledSettings
    "SettingsCell" -> Icons.Filled.FilledSettingsCell
    "SettingsEthernet" -> Icons.Filled.FilledSettingsEthernet
    "SettingsInputComponent" -> Icons.Filled.FilledSettingsInputComponent
    "SettingsSuggest" -> Icons.Filled.FilledSettingsSuggest
    "Share" -> Icons.Filled.FilledShare
    "Shield" -> Icons.Filled.FilledShield
    "ShortText" -> Icons.AutoMirrored.Filled.FilledShortText
    "Shuffle" -> Icons.Filled.FilledShuffle
    "SignalCellularAlt" -> Icons.Filled.FilledSignalCellularAlt
    "SortByAlpha" -> Icons.Filled.FilledSortByAlpha
    "SpaceBar" -> Icons.Filled.FilledSpaceBar
    "Speed" -> Icons.Filled.FilledSpeed
    "Stop" -> Icons.Filled.FilledStop
    "Storage" -> Icons.Filled.FilledStorage
    "Straighten" -> Icons.Filled.FilledStraighten
    "Stream" -> Icons.Filled.FilledStream
    "Style" -> Icons.Filled.FilledStyle
    "SwapHoriz" -> Icons.Filled.FilledSwapHoriz
    "SwapVert" -> Icons.Filled.FilledSwapVert
    "Sync" -> Icons.Filled.FilledSync
    "SyncAlt" -> Icons.Filled.FilledSyncAlt
    "Tab" -> Icons.Filled.FilledTab
    "Tag" -> Icons.Filled.FilledTag
    "Terminal" -> Icons.Filled.FilledTerminal
    "Timer" -> Icons.Filled.FilledTimer
    "Title" -> Icons.Filled.FilledTitle
    "Tonality" -> Icons.Filled.FilledTonality
    "TouchApp" -> Icons.Filled.FilledTouchApp
    "Traffic" -> Icons.Filled.FilledTraffic
    "TravelExplore" -> Icons.Filled.FilledTravelExplore
    "TrendingUp" -> Icons.AutoMirrored.Filled.FilledTrendingUp
    "Tune" -> Icons.Filled.FilledTune
    "Update" -> Icons.Filled.FilledUpdate
    "Upload" -> Icons.Filled.FilledUpload
    "VerifiedUser" -> Icons.Filled.FilledVerifiedUser
    "ViewStream" -> Icons.Filled.FilledViewStream
    "Visibility" -> Icons.Filled.FilledVisibility
    "VisibilityOff" -> Icons.Filled.FilledVisibilityOff
    "VpnKey" -> Icons.Filled.FilledVpnKey
    "VpnLock" -> Icons.Filled.FilledVpnLock
    "Warning" -> Icons.Filled.FilledWarning
    "WarningAmber" -> Icons.Filled.FilledWarningAmber
    "Wifi" -> Icons.Filled.FilledWifi
    "WifiTethering" -> Icons.Filled.FilledWifiTethering
    "WorkspacePremium" -> Icons.Filled.FilledWorkspacePremium
    "ZoomIn" -> Icons.Filled.FilledZoomIn
    else -> null
}

private fun resolveOutlinedIcon(name: String): ImageVector? = when (name) {
    "AddToHomeScreen" -> Icons.AutoMirrored.Outlined.OutlinedAddToHomeScreen
    "AltRoute" -> Icons.AutoMirrored.Outlined.OutlinedAltRoute
    "ArrowBack" -> Icons.AutoMirrored.Outlined.OutlinedArrowBack
    "ArrowForward" -> Icons.AutoMirrored.Outlined.OutlinedArrowForward
    "ArrowRight" -> Icons.AutoMirrored.Outlined.OutlinedArrowRight
    "DriveFileMove" -> Icons.AutoMirrored.Outlined.OutlinedDriveFileMove
    "HelpOutline" -> Icons.AutoMirrored.Outlined.OutlinedHelpOutline
    "Input" -> Icons.AutoMirrored.Outlined.OutlinedInput
    "Login" -> Icons.AutoMirrored.Outlined.OutlinedLogin
    "Logout" -> Icons.AutoMirrored.Outlined.OutlinedLogout
    "Rule" -> Icons.AutoMirrored.Outlined.OutlinedRule
    "Sort" -> Icons.AutoMirrored.Outlined.OutlinedSort
    "TrendingFlat" -> Icons.AutoMirrored.Outlined.OutlinedTrendingFlat
    "AccountTree" -> Icons.Outlined.OutlinedAccountTree
    "Add" -> Icons.Outlined.OutlinedAdd
    "AdminPanelSettings" -> Icons.Outlined.OutlinedAdminPanelSettings
    "Android" -> Icons.Outlined.OutlinedAndroid
    "Animation" -> Icons.Outlined.OutlinedAnimation
    "Apps" -> Icons.Outlined.OutlinedApps
    "ArrowDownward" -> Icons.Outlined.OutlinedArrowDownward
    "ArrowUpward" -> Icons.Outlined.OutlinedArrowUpward
    "AspectRatio" -> Icons.Outlined.OutlinedAspectRatio
    "AutoFixHigh" -> Icons.Outlined.OutlinedAutoFixHigh
    "AvTimer" -> Icons.Outlined.OutlinedAvTimer
    "Badge" -> Icons.Outlined.OutlinedBadge
    "BarChart" -> Icons.Outlined.OutlinedBarChart
    "BatteryChargingFull" -> Icons.Outlined.OutlinedBatteryChargingFull
    "Block" -> Icons.Outlined.OutlinedBlock
    "BlurOn" -> Icons.Outlined.OutlinedBlurOn
    "Bolt" -> Icons.Outlined.OutlinedBolt
    "BookmarkBorder" -> Icons.Outlined.OutlinedBookmarkBorder
    "BrightnessMedium" -> Icons.Outlined.OutlinedBrightnessMedium
    "Brush" -> Icons.Outlined.OutlinedBrush
    "BugReport" -> Icons.Outlined.OutlinedBugReport
    "Build" -> Icons.Outlined.OutlinedBuild
    "Cached" -> Icons.Outlined.OutlinedCached
    "CallMade" -> Icons.AutoMirrored.Outlined.OutlinedCallMade
    "CallSplit" -> Icons.AutoMirrored.Outlined.OutlinedCallSplit
    "CallToAction" -> Icons.Outlined.OutlinedCallToAction
    "Campaign" -> Icons.Outlined.OutlinedCampaign
    "Category" -> Icons.Outlined.OutlinedCategory
    "Celebration" -> Icons.Outlined.OutlinedCelebration
    "CellTower" -> Icons.Outlined.OutlinedCellTower
    "Check" -> Icons.Outlined.OutlinedCheck
    "Checklist" -> Icons.Outlined.OutlinedChecklist
    "ChevronRight" -> Icons.Outlined.OutlinedChevronRight
    "CleaningServices" -> Icons.Outlined.OutlinedCleaningServices
    "ClearAll" -> Icons.Outlined.OutlinedClearAll
    "Close" -> Icons.Outlined.OutlinedClose
    "Cloud" -> Icons.Outlined.OutlinedCloud
    "CloudDownload" -> Icons.Outlined.OutlinedCloudDownload
    "CloudOff" -> Icons.Outlined.OutlinedCloudOff
    "CloudQueue" -> Icons.Outlined.OutlinedCloudQueue
    "CloudSync" -> Icons.Outlined.OutlinedCloudSync
    "CloudUpload" -> Icons.Outlined.OutlinedCloudUpload
    "Code" -> Icons.Outlined.OutlinedCode
    "ColorLens" -> Icons.Outlined.OutlinedColorLens
    "Colorize" -> Icons.Outlined.OutlinedColorize
    "Construction" -> Icons.Outlined.OutlinedConstruction
    "ContentCopy" -> Icons.Outlined.OutlinedContentCopy
    "ContentPaste" -> Icons.Outlined.OutlinedContentPaste
    "Contrast" -> Icons.Outlined.OutlinedContrast
    "DarkMode" -> Icons.Outlined.OutlinedDarkMode
    "Dashboard" -> Icons.Outlined.OutlinedDashboard
    "DataObject" -> Icons.Outlined.OutlinedDataObject
    "DataUsage" -> Icons.Outlined.OutlinedDataUsage
    "Delete" -> Icons.Outlined.OutlinedDelete
    "DeleteOutline" -> Icons.Outlined.OutlinedDeleteOutline
    "DeleteSweep" -> Icons.Outlined.OutlinedDeleteSweep
    "Deselect" -> Icons.Outlined.OutlinedDeselect
    "DesignServices" -> Icons.Outlined.OutlinedDesignServices
    "DeveloperMode" -> Icons.Outlined.OutlinedDeveloperMode
    "DeviceHub" -> Icons.Outlined.OutlinedDeviceHub
    "Devices" -> Icons.Outlined.OutlinedDevices
    "Dialpad" -> Icons.Outlined.OutlinedDialpad
    "Dns" -> Icons.Outlined.OutlinedDns
    "DoNotDisturbOn" -> Icons.Outlined.OutlinedDoNotDisturbOn
    "Domain" -> Icons.Outlined.OutlinedDomain
    "Download" -> Icons.Outlined.OutlinedDownload
    "Edit" -> Icons.Outlined.OutlinedEdit
    "EnhancedEncryption" -> Icons.Outlined.OutlinedEnhancedEncryption
    "ErrorOutline" -> Icons.Outlined.OutlinedErrorOutline
    "ExpandLess" -> Icons.Outlined.OutlinedExpandLess
    "ExpandMore" -> Icons.Outlined.OutlinedExpandMore
    "Extension" -> Icons.Outlined.OutlinedExtension
    "Favorite" -> Icons.Outlined.OutlinedFavorite
    "FileCopy" -> Icons.Outlined.OutlinedFileCopy
    "FileDownload" -> Icons.Outlined.OutlinedFileDownload
    "FileOpen" -> Icons.Outlined.OutlinedFileOpen
    "FilterAlt" -> Icons.Outlined.OutlinedFilterAlt
    "FilterList" -> Icons.Outlined.OutlinedFilterList
    "Fingerprint" -> Icons.Outlined.OutlinedFingerprint
    "FlashOff" -> Icons.Outlined.OutlinedFlashOff
    "FlashOn" -> Icons.Outlined.OutlinedFlashOn
    "Folder" -> Icons.Outlined.OutlinedFolder
    "FolderCopy" -> Icons.Outlined.OutlinedFolderCopy
    "FolderOpen" -> Icons.Outlined.OutlinedFolderOpen
    "FolderZip" -> Icons.Outlined.OutlinedFolderZip
    "FormatColorFill" -> Icons.Outlined.OutlinedFormatColorFill
    "FormatListNumbered" -> Icons.Outlined.OutlinedFormatListNumbered
    "FormatSize" -> Icons.Outlined.OutlinedFormatSize
    "Forum" -> Icons.Outlined.OutlinedForum
    "GppGood" -> Icons.Outlined.OutlinedGppGood
    "GridView" -> Icons.Outlined.OutlinedGridView
    "Groups" -> Icons.Outlined.OutlinedGroups
    "Http" -> Icons.Outlined.OutlinedHttp
    "Https" -> Icons.Outlined.OutlinedHttps
    "Hub" -> Icons.Outlined.OutlinedHub
    "Image" -> Icons.Outlined.OutlinedImage
    "Info" -> Icons.Outlined.OutlinedInfo
    "Interests" -> Icons.Outlined.OutlinedInterests
    "Inventory2" -> Icons.Outlined.OutlinedInventory2
    "InvertColors" -> Icons.Outlined.OutlinedInvertColors
    "Key" -> Icons.Outlined.OutlinedKey
    "KeyboardArrowDown" -> Icons.Outlined.OutlinedKeyboardArrowDown
    "KeyboardDoubleArrowRight" -> Icons.Outlined.OutlinedKeyboardDoubleArrowRight
    "Lan" -> Icons.Outlined.OutlinedLan
    "Language" -> Icons.Outlined.OutlinedLanguage
    "Layers" -> Icons.Outlined.OutlinedLayers
    "LayersClear" -> Icons.Outlined.OutlinedLayersClear
    "LightMode" -> Icons.Outlined.OutlinedLightMode
    "Link" -> Icons.Outlined.OutlinedLink
    "ListAlt" -> Icons.AutoMirrored.Outlined.OutlinedListAlt
    "LocationOn" -> Icons.Outlined.OutlinedLocationOn
    "Lock" -> Icons.Outlined.OutlinedLock
    "LockOpen" -> Icons.Outlined.OutlinedLockOpen
    "Memory" -> Icons.Outlined.OutlinedMemory
    "MoreVert" -> Icons.Outlined.OutlinedMoreVert
    "MyLocation" -> Icons.Outlined.OutlinedMyLocation
    "NetworkCheck" -> Icons.Outlined.OutlinedNetworkCheck
    "NetworkPing" -> Icons.Outlined.OutlinedNetworkPing
    "NewReleases" -> Icons.Outlined.OutlinedNewReleases
    "Notifications" -> Icons.Outlined.OutlinedNotifications
    "Numbers" -> Icons.Outlined.OutlinedNumbers
    "Palette" -> Icons.Outlined.OutlinedPalette
    "Password" -> Icons.Outlined.OutlinedPassword
    "Person" -> Icons.Outlined.OutlinedPerson
    "PhoneAndroid" -> Icons.Outlined.OutlinedPhoneAndroid
    "PhotoLibrary" -> Icons.Outlined.OutlinedPhotoLibrary
    "PlayArrow" -> Icons.Outlined.OutlinedPlayArrow
    "Policy" -> Icons.Outlined.OutlinedPolicy
    "PowerSettingsNew" -> Icons.Outlined.OutlinedPowerSettingsNew
    "Public" -> Icons.Outlined.OutlinedPublic
    "PushPin" -> Icons.Outlined.OutlinedPushPin
    "QrCode2" -> Icons.Outlined.OutlinedQrCode2
    "QrCodeScanner" -> Icons.Outlined.OutlinedQrCodeScanner
    "Radar" -> Icons.Outlined.OutlinedRadar
    "RadioButtonChecked" -> Icons.Outlined.OutlinedRadioButtonChecked
    "RadioButtonUnchecked" -> Icons.Outlined.OutlinedRadioButtonUnchecked
    "Refresh" -> Icons.Outlined.OutlinedRefresh
    "Repeat" -> Icons.Outlined.OutlinedRepeat
    "RestartAlt" -> Icons.Outlined.OutlinedRestartAlt
    "Restore" -> Icons.Outlined.OutlinedRestore
    "RocketLaunch" -> Icons.Outlined.OutlinedRocketLaunch
    "Route" -> Icons.Outlined.OutlinedRoute
    "Router" -> Icons.Outlined.OutlinedRouter
    "RuleFolder" -> Icons.Outlined.OutlinedRuleFolder
    "Schedule" -> Icons.Outlined.OutlinedSchedule
    "Search" -> Icons.Outlined.OutlinedSearch
    "SearchOff" -> Icons.Outlined.OutlinedSearchOff
    "Security" -> Icons.Outlined.OutlinedSecurity
    "Settings" -> Icons.Outlined.OutlinedSettings
    "SettingsCell" -> Icons.Outlined.OutlinedSettingsCell
    "SettingsEthernet" -> Icons.Outlined.OutlinedSettingsEthernet
    "SettingsInputComponent" -> Icons.Outlined.OutlinedSettingsInputComponent
    "SettingsSuggest" -> Icons.Outlined.OutlinedSettingsSuggest
    "Share" -> Icons.Outlined.OutlinedShare
    "Shield" -> Icons.Outlined.OutlinedShield
    "ShortText" -> Icons.AutoMirrored.Outlined.OutlinedShortText
    "Shuffle" -> Icons.Outlined.OutlinedShuffle
    "SignalCellularAlt" -> Icons.Outlined.OutlinedSignalCellularAlt
    "SortByAlpha" -> Icons.Outlined.OutlinedSortByAlpha
    "SpaceBar" -> Icons.Outlined.OutlinedSpaceBar
    "Speed" -> Icons.Outlined.OutlinedSpeed
    "Stop" -> Icons.Outlined.OutlinedStop
    "Storage" -> Icons.Outlined.OutlinedStorage
    "Straighten" -> Icons.Outlined.OutlinedStraighten
    "Stream" -> Icons.Outlined.OutlinedStream
    "Style" -> Icons.Outlined.OutlinedStyle
    "SwapHoriz" -> Icons.Outlined.OutlinedSwapHoriz
    "SwapVert" -> Icons.Outlined.OutlinedSwapVert
    "Sync" -> Icons.Outlined.OutlinedSync
    "SyncAlt" -> Icons.Outlined.OutlinedSyncAlt
    "Tab" -> Icons.Outlined.OutlinedTab
    "Tag" -> Icons.Outlined.OutlinedTag
    "Terminal" -> Icons.Outlined.OutlinedTerminal
    "Timer" -> Icons.Outlined.OutlinedTimer
    "Title" -> Icons.Outlined.OutlinedTitle
    "Tonality" -> Icons.Outlined.OutlinedTonality
    "TouchApp" -> Icons.Outlined.OutlinedTouchApp
    "Traffic" -> Icons.Outlined.OutlinedTraffic
    "TravelExplore" -> Icons.Outlined.OutlinedTravelExplore
    "TrendingUp" -> Icons.AutoMirrored.Outlined.OutlinedTrendingUp
    "Tune" -> Icons.Outlined.OutlinedTune
    "Update" -> Icons.Outlined.OutlinedUpdate
    "Upload" -> Icons.Outlined.OutlinedUpload
    "VerifiedUser" -> Icons.Outlined.OutlinedVerifiedUser
    "ViewStream" -> Icons.Outlined.OutlinedViewStream
    "Visibility" -> Icons.Outlined.OutlinedVisibility
    "VisibilityOff" -> Icons.Outlined.OutlinedVisibilityOff
    "VpnKey" -> Icons.Outlined.OutlinedVpnKey
    "VpnLock" -> Icons.Outlined.OutlinedVpnLock
    "Warning" -> Icons.Outlined.OutlinedWarning
    "WarningAmber" -> Icons.Outlined.OutlinedWarningAmber
    "Wifi" -> Icons.Outlined.OutlinedWifi
    "WifiTethering" -> Icons.Outlined.OutlinedWifiTethering
    "WorkspacePremium" -> Icons.Outlined.OutlinedWorkspacePremium
    "ZoomIn" -> Icons.Outlined.OutlinedZoomIn
    else -> null
}
