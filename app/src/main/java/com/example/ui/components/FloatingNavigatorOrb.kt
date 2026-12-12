package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.i18n.SafeGuardianStrings
import com.example.model.SafeGuardianUiState
import com.example.model.ScreenRoute
import com.example.ui.theme.CopperSecondary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusOk
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FloatingNavigatorOrb(
  state: SafeGuardianUiState,
  onNavigateRoute: (ScreenRoute) -> Unit,
  onJumpHomeSection: (Int) -> Unit,
  onSelectSecurityTab: (Int) -> Unit,
  onSelectOperationsTab: (Int) -> Unit,
  onToggleLockPosition: (Boolean) -> Unit,
  onSavePosition: (Float, Float) -> Unit,
  onResetPosition: () -> Unit,
  onTriggerMicrophone: () -> Unit,
  modifier: Modifier = Modifier,
) {
  // peeked = vertical pill revealed from the right edge; false = retracted into slim edge tab (linguetta)
  var peeked by remember { mutableStateOf(false) }
  // drawerOpen = full right-to-left Navigator drawer
  var drawerOpen by remember { mutableStateOf(false) }
  var isDragging by remember { mutableStateOf(false) }
  var offsetX by remember { mutableFloatStateOf(state.navigatorOffsetX) }
  var offsetY by remember { mutableFloatStateOf(state.navigatorOffsetY) }

  LaunchedEffect(state.navigatorOffsetX, state.navigatorOffsetY) {
    if (!isDragging) {
      offsetX = state.navigatorOffsetX
      offsetY = state.navigatorOffsetY
    }
  }

  // Auto-merge back into the right edge linguetta after 5s of idle when peeked (and drawer closed)
  LaunchedEffect(peeked, drawerOpen, isDragging) {
    if (peeked && !drawerOpen && !isDragging) {
      delay(5000L)
      peeked = false
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "navigator_light_360")
  val lightRotation by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "navigator_angle",
  )

  val primaryColor = MaterialTheme.colorScheme.primary
  val haptics = LocalHapticFeedback.current
  val density = LocalDensity.current

  BoxWithConstraints(
    modifier = modifier.fillMaxSize(),
  ) {
    val tabWidthDp = 24.dp
    val tabHeightDp = 88.dp
    val pillWidthDp = 76.dp
    val pillHeightDp = 128.dp
    val edgePadDp = 8.dp
    val maxWidthPx = with(density) { maxWidth.toPx() }
    val maxHeightPx = with(density) { maxHeight.toPx() }
    val activeWPx = with(density) { (if (peeked) pillWidthDp else tabWidthDp).toPx() }
    val activeHPx = with(density) { (if (peeked) pillHeightDp else tabHeightDp).toPx() }
    val padPx = with(density) { edgePadDp.toPx() }

    val minOffsetX = -(maxWidthPx - activeWPx - padPx).coerceAtLeast(0f)
    val halfVertTravel = ((maxHeightPx - activeHPx) / 2f - padPx).coerceAtLeast(0f)
    val minOffsetY = -halfVertTravel
    val maxOffsetY = halfVertTravel

    val clampedX = offsetX.coerceIn(minOffsetX, 0f)
    val clampedY = offsetY.coerceIn(minOffsetY, maxOffsetY)

    // Tap-outside to merge the peeked pill back into the edge linguetta
    if (peeked && !drawerOpen) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
          ) { peeked = false },
      )
    }

    // Anchored floating container at Alignment.CenterEnd (middle-right edge by default)
    Box(
      contentAlignment = Alignment.CenterEnd,
      modifier = Modifier
        .align(Alignment.CenterEnd)
        .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
        .pointerInput(state.navigatorLocked, minOffsetX, minOffsetY, maxOffsetY) {
          if (state.navigatorLocked) {
            detectDragGesturesAfterLongPress(
              onDragStart = {
                isDragging = true
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              },
              onDragEnd = {
                isDragging = false
                onSavePosition(
                  offsetX.coerceIn(minOffsetX, 0f),
                  offsetY.coerceIn(minOffsetY, maxOffsetY),
                )
              },
              onDragCancel = { isDragging = false },
            ) { change, dragAmount ->
              change.consume()
              offsetX = (offsetX + dragAmount.x).coerceIn(minOffsetX, 0f)
              offsetY = (offsetY + dragAmount.y).coerceIn(minOffsetY, maxOffsetY)
            }
          } else {
            detectDragGestures(
              onDragStart = { isDragging = true },
              onDragEnd = {
                isDragging = false
                onSavePosition(
                  offsetX.coerceIn(minOffsetX, 0f),
                  offsetY.coerceIn(minOffsetY, maxOffsetY),
                )
              },
              onDragCancel = { isDragging = false },
            ) { change, dragAmount ->
              change.consume()
              offsetX = (offsetX + dragAmount.x).coerceIn(minOffsetX, 0f)
              offsetY = (offsetY + dragAmount.y).coerceIn(minOffsetY, maxOffsetY)
            }
          }
        }
        .testTag("floating_navigator_orb"),
    ) {
      // 1) Collapsed Edge Linguetta (slim 24dp visual tab on right border with 48dp touch hit area)
      AnimatedVisibility(
        visible = !peeked && !drawerOpen,
        enter = fadeIn() + slideInHorizontally(initialOffsetX = { it }),
        exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it }),
      ) {
        Box(
          contentAlignment = Alignment.CenterEnd,
          modifier = Modifier
            .width(48.dp)
            .height(tabHeightDp)
            .clickable(
              role = Role.Button,
              onClickLabel = "Apri linguetta Navigator",
            ) { peeked = true }
            .testTag("floating_navigator_tab"),
        ) {
          Surface(
            shape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp),
            color = Color(0xEC0E131B),
            tonalElevation = 8.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(
              width = if (isDragging) 2.dp else 1.2.dp,
              color = if (isDragging) StatusOk else GoldPrimary.copy(alpha = 0.85f),
            ),
            modifier = Modifier
              .width(tabWidthDp)
              .height(tabHeightDp),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
              modifier = Modifier.fillMaxSize(),
            ) {
              Box(
                modifier = Modifier
                  .size(6.dp)
                  .clip(CircleShape)
                  .background(if (isDragging) StatusOk else GoldBright),
              )
              Spacer(Modifier.height(6.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Estrai Navigator dal bordo destro",
                tint = GoldBright,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.height(6.dp))
              Box(
                modifier = Modifier
                  .width(3.dp)
                  .height(22.dp)
                  .clip(RoundedCornerShape(999.dp))
                  .background(GoldPrimary.copy(alpha = 0.7f)),
              )
            }
          }
        }
      }

      // 2) Emerged Vertical Navigator Rectangle (Mic icon + App Logo + NAVIGATOR label)
      AnimatedVisibility(
        visible = peeked && !drawerOpen,
        enter = fadeIn() + slideInHorizontally(initialOffsetX = { it }),
        exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it }),
      ) {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = Color(0xF20E131B),
          tonalElevation = 10.dp,
          shadowElevation = 12.dp,
          border = BorderStroke(
            width = if (isDragging) 2.dp else 1.3.dp,
            color = if (isDragging) StatusOk else GoldPrimary.copy(alpha = 0.8f),
          ),
          modifier = Modifier
            .padding(end = 6.dp)
            .width(pillWidthDp)
            .clickable(
              role = Role.Button,
              onClickLabel = "Apri cassetto Navigator",
            ) {
              drawerOpen = true
              peeked = false
            }
            .testTag("floating_navigator_pill"),
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
          ) {
            // Small Microphone icon at top of the vertical rectangle
            IconButton(
              onClick = {
                peeked = false
                onTriggerMicrophone()
              },
              modifier = Modifier
                .size(48.dp)
                .padding(6.dp)
                .clip(CircleShape)
                .background(
                  if (state.voiceListening) StatusOk.copy(alpha = 0.25f)
                  else GoldPrimary.copy(alpha = 0.16f)
                )
                .testTag("navigator_mic_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = SafeGuardianStrings.t(state.lang, "nav_mic_btn"),
                tint = if (state.voiceListening) StatusOk else GoldBright,
                modifier = Modifier.size(18.dp),
              )
            }

            // App Logo inside rotating 360° light halo
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.size(48.dp),
            ) {
              Canvas(modifier = Modifier.fillMaxSize()) {
                rotate(degrees = lightRotation, pivot = center) {
                  drawCircle(
                    brush = Brush.sweepGradient(
                      colors = if (isDragging) {
                        listOf(StatusOk, GoldBright, StatusOk.copy(alpha = 0.35f), GoldPrimary)
                      } else {
                        listOf(GoldBright, StatusOk.copy(alpha = 0.8f), Color.Transparent, CopperSecondary, GoldPrimary)
                      },
                    ),
                    radius = size.minDimension * 0.46f,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                  )
                }
              }
              Image(
                painter = painterResource(id = R.drawable.img_safe_guardian_emblem_1797100642481),
                contentDescription = "Logo Navigator Safe Guardian",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(38.dp)
                  .clip(CircleShape),
              )
            }

            // "NAVIGATOR" label under the app logo
            Text(
              text = "NAVIGATOR",
              fontFamily = MonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 9.sp,
              letterSpacing = 0.6.sp,
              color = GoldBright,
              textAlign = TextAlign.Center,
              maxLines = 1,
            )
          }
        }
      }
    }

    // Backdrop scrim when right-to-left Navigator drawer is open
    AnimatedVisibility(
      visible = drawerOpen,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.48f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
          ) { drawerOpen = false },
      )
    }

    // Right-to-Left Sliding Navigator Drawer
    AnimatedVisibility(
      visible = drawerOpen,
      enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
      exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
      modifier = Modifier.align(Alignment.CenterEnd),
    ) {
      Surface(
        shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 12.dp,
        shadowElevation = 16.dp,
        border = BorderStroke(1.2.dp, primaryColor.copy(alpha = 0.72f)),
        modifier = Modifier
          .fillMaxHeight()
          .widthIn(min = 275.dp, max = 325.dp)
          .testTag("floating_navigator_menu"),
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_safe_guardian_emblem_1797100642481),
                contentDescription = "Safe Guardian",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(30.dp)
                  .clip(CircleShape),
              )
              Text(
                text = "NAVIGATOR",
                style = MaterialTheme.typography.titleMedium,
                color = primaryColor,
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = {
                  drawerOpen = false
                  onTriggerMicrophone()
                },
                modifier = Modifier.size(44.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.Mic,
                  contentDescription = SafeGuardianStrings.t(state.lang, "nav_mic_btn"),
                  tint = if (state.voiceListening) StatusOk else primaryColor,
                )
              }
              IconButton(
                onClick = { onToggleLockPosition(!state.navigatorLocked) },
                modifier = Modifier
                  .size(44.dp)
                  .testTag("navigator_lock_pos_button"),
              ) {
                Icon(
                  imageVector = if (state.navigatorLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                  contentDescription = if (state.navigatorLocked) {
                    SafeGuardianStrings.t(state.lang, "nav_lock_pos")
                  } else {
                    SafeGuardianStrings.t(state.lang, "nav_unlock_pos")
                  },
                  tint = if (state.navigatorLocked) primaryColor else StatusOk,
                )
              }
              IconButton(
                onClick = {
                  offsetX = 0f
                  offsetY = 0f
                  onResetPosition()
                },
                modifier = Modifier
                  .size(44.dp)
                  .testTag("navigator_reset_pos_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Refresh,
                  contentDescription = "Ripristina centro-destra",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              IconButton(
                onClick = { drawerOpen = false },
                modifier = Modifier.size(44.dp),
              ) {
                Icon(Icons.Default.Close, contentDescription = "Chiudi cassetto Navigator")
              }
            }
          }

          Text(
            text = if (state.navigatorLocked) {
              SafeGuardianStrings.t(state.lang, "nav_lock_pos")
            } else {
              SafeGuardianStrings.t(state.lang, "nav_unlock_pos")
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          HorizontalDivider()

          // Quick jump to First-Page Containers
          Text(
            text = SafeGuardianStrings.t(state.lang, "nav_home_sections"),
            style = MaterialTheme.typography.labelMedium,
            color = primaryColor,
          )
          val homeContainers = listOf(
            0 to "Stato Cassaforte",
            1 to "Coda Operativa",
            2 to "5 Check & Merge",
            3 to "Moduli Rapidi",
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            homeContainers.forEach { (idx, label) ->
              FilterChip(
                selected = state.currentScreen == ScreenRoute.HOME && state.homeScrollTargetIndex == idx,
                onClick = {
                  onJumpHomeSection(idx)
                  drawerOpen = false
                },
                label = { Text(label, style = MaterialTheme.typography.bodySmall) },
                modifier = Modifier.testTag("nav_home_sec_$idx"),
              )
            }
          }

          HorizontalDivider()

          // 5 Consolidated Main Pages
          Text(
            text = SafeGuardianStrings.t(state.lang, "nav_all_views"),
            style = MaterialTheme.typography.labelMedium,
            color = primaryColor,
          )
          val mainPages = listOf(
            ScreenRoute.HOME to SafeGuardianStrings.t(state.lang, "nav_home"),
            ScreenRoute.SECURITY to SafeGuardianStrings.t(state.lang, "nav_security"),
            ScreenRoute.OPERATIONS to SafeGuardianStrings.t(state.lang, "nav_operations"),
            ScreenRoute.SETTINGS to SafeGuardianStrings.t(state.lang, "nav_settings"),
            ScreenRoute.WELCOME to SafeGuardianStrings.t(state.lang, "nav_welcome"),
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            mainPages.forEach { (route, label) ->
              FilterChip(
                selected = state.currentScreen == route,
                onClick = {
                  onNavigateRoute(route)
                  drawerOpen = false
                },
                label = { Text(label, style = MaterialTheme.typography.bodySmall) },
                modifier = Modifier.testTag("nav_pop_${route.routeKey}"),
              )
            }
          }

          HorizontalDivider()

          // Quick jump into Sicurezza sub-tabs
          Text(
            text = "Funzioni Sicurezza",
            style = MaterialTheme.typography.labelMedium,
            color = primaryColor,
          )
          val secTabs = listOf(
            0 to "Permessi",
            1 to "Connettori",
            2 to "Patch & Pull",
            3 to "Token",
            4 to "Recupero",
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            secTabs.forEach { (idx, label) ->
              FilterChip(
                selected = state.currentScreen == ScreenRoute.SECURITY && state.securityTabIndex == idx,
                onClick = {
                  onSelectSecurityTab(idx)
                  drawerOpen = false
                },
                label = { Text(label, style = MaterialTheme.typography.bodySmall) },
                modifier = Modifier.testTag("nav_sec_tab_$idx"),
              )
            }
          }

          HorizontalDivider()

          // Quick jump into Operazioni sub-tabs
          Text(
            text = "Funzioni Operazioni",
            style = MaterialTheme.typography.labelMedium,
            color = primaryColor,
          )
          val opsTabs = listOf(
            0 to "Watchdog",
            1 to "Safe Web Plus",
            2 to "Report & Audit",
            3 to "Manuale & Video",
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            opsTabs.forEach { (idx, label) ->
              FilterChip(
                selected = state.currentScreen == ScreenRoute.OPERATIONS && state.operationsTabIndex == idx,
                onClick = {
                  onSelectOperationsTab(idx)
                  drawerOpen = false
                },
                label = { Text(label, style = MaterialTheme.typography.bodySmall) },
                modifier = Modifier.testTag("nav_ops_tab_$idx"),
              )
            }
          }

          Spacer(Modifier.height(12.dp))
        }
      }
    }
  }
}
