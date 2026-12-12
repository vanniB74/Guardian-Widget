package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Copyright
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CopperSecondary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay

private const val ROI_OFFICIAL_SITE = "https://gbhub-nu.vercel.app/"
private const val ROI_LINKEDIN_COMPANY = "https://www.linkedin.com/company/the-roi-architect%E2%84%A2/?viewAsMember=true"
private const val ROI_LINKEDIN_FOUNDER = "https://www.linkedin.com/in/giovanni-burdi"

/**
 * Fixed (non-movable), retractable right-edge vertical linguetta + right-to-left open/close drawer
 * for "The ROI Architect™" & Giovanni Burdi attribution, copyright, official website, and LinkedIn links.
 */
@Composable
fun RoiArchitectFixedDrawer(
  drawerOpen: Boolean,
  onDrawerOpenChange: (Boolean) -> Unit,
  onLinkLaunchError: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var peeked by remember { mutableStateOf(false) }
  val context = LocalContext.current
  val primaryColor = MaterialTheme.colorScheme.primary

  LaunchedEffect(peeked, drawerOpen) {
    if (peeked && !drawerOpen) {
      delay(5000L)
      peeked = false
    }
  }

  fun openExternalUrl(url: String) {
    try {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    } catch (_: Exception) {
      onLinkLaunchError("Apri nel browser: $url")
    }
  }

  Box(modifier = modifier.fillMaxSize()) {
    // Tap outside to retract the peeked vertical pill back into the fixed right-edge linguetta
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

    // Fixed (non-draggable) retractable container right below Navigator in the mid-right band
    Box(
      contentAlignment = Alignment.CenterEnd,
      modifier = Modifier
        .align(Alignment.CenterEnd)
        .offset(y = 104.dp)
        .testTag("roi_architect_anchor"),
    ) {
      // 1) Collapsed Edge Linguetta
      AnimatedVisibility(
        visible = !peeked && !drawerOpen,
        enter = fadeIn() + slideInHorizontally(initialOffsetX = { it }),
        exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it }),
      ) {
        Box(
          contentAlignment = Alignment.CenterEnd,
          modifier = Modifier
            .width(48.dp)
            .height(82.dp)
            .clickable(
              role = Role.Button,
              onClickLabel = "Apri linguetta The ROI Architect",
            ) { peeked = true }
            .testTag("roi_architect_tab"),
        ) {
          Surface(
            shape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp),
            color = Color(0xEC11151E),
            tonalElevation = 8.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(1.2.dp, CopperSecondary.copy(alpha = 0.85f)),
            modifier = Modifier
              .width(24.dp)
              .height(82.dp),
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
                  .background(CopperSecondary),
              )
              Spacer(Modifier.height(5.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Estrai scheda The ROI Architect",
                tint = CopperSecondary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.height(5.dp))
              Text(
                text = "ROI",
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 7.sp,
                color = GoldBright,
                maxLines = 1,
              )
            }
          }
        }
      }

      // 2) Emerged Vertical Rectangular Pill (The ROI Architect Logo + Title) — Fixed, opens/closes only
      AnimatedVisibility(
        visible = peeked && !drawerOpen,
        enter = fadeIn() + slideInHorizontally(initialOffsetX = { it }),
        exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it }),
      ) {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = Color(0xF211151E),
          tonalElevation = 10.dp,
          shadowElevation = 12.dp,
          border = BorderStroke(1.3.dp, CopperSecondary.copy(alpha = 0.85f)),
          modifier = Modifier
            .padding(end = 6.dp)
            .width(82.dp)
            .clickable(
              role = Role.Button,
              onClickLabel = "Apri cassetto The ROI Architect",
            ) {
              onDrawerOpenChange(true)
              peeked = false
            }
            .testTag("roi_architect_pill"),
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_roi_architect_logo_1797102478159),
              contentDescription = "Logo The ROI Architect",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(46.dp)
                .clip(CircleShape),
            )
            Text(
              text = "THE ROI\nARCHITECT",
              fontFamily = MonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 8.5.sp,
              lineHeight = 10.sp,
              color = GoldBright,
              textAlign = TextAlign.Center,
              maxLines = 2,
            )
          }
        }
      }
    }

    // Scrim behind open drawer
    AnimatedVisibility(
      visible = drawerOpen,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.5f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
          ) { onDrawerOpenChange(false) },
      )
    }

    // Fixed Right-to-Left Open/Close Attribution Drawer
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
        border = BorderStroke(1.2.dp, CopperSecondary.copy(alpha = 0.78f)),
        modifier = Modifier
          .fillMaxHeight()
          .widthIn(min = 280.dp, max = 330.dp)
          .testTag("roi_architect_drawer"),
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          Image(
            painter = painterResource(id = R.drawable.img_roi_architect_logo_1797102478159),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.2f,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.84f)),
          )
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(18.dp)
              .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.img_roi_architect_logo_1797102478159),
                  contentDescription = "Logo The ROI Architect",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape),
                )
                Column {
                  Text(
                    text = "THE ROI ARCHITECT™",
                    style = MaterialTheme.typography.titleMedium,
                    color = primaryColor,
                  )
                  Text(
                    text = "Giovanni Burdi · Founder",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              IconButton(
                onClick = { onDrawerOpenChange(false) },
                modifier = Modifier.size(48.dp).testTag("roi_drawer_close_btn"),
              ) {
                Icon(Icons.Default.Close, contentDescription = "Chiudi cassetto The ROI Architect")
              }
            }

            HorizontalDivider()

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
              border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.Copyright,
                    contentDescription = "Copyright 2026",
                    tint = primaryColor,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "© 2026 · Tutti i diritti riservati",
                    style = MaterialTheme.typography.titleSmall,
                    color = primaryColor,
                  )
                }
                Text(
                  text = "Questa applicazione è stata sviluppata da Giovanni Burdi, fondatore di The ROI Architect™.",
                  style = MaterialTheme.typography.bodySmall,
                )
                Text(
                  text = "Tutti i diritti di proprietà intellettuale e sfruttamento sono attribuibili a Giovanni Burdi — The ROI Architect™.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Text(
              text = "Collegamenti Ufficiali",
              style = MaterialTheme.typography.labelMedium,
              color = primaryColor,
            )

            // Official Website Link
            OutlinedButton(
              onClick = { openExternalUrl(ROI_OFFICIAL_SITE) },
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("roi_official_site_link"),
            ) {
              Icon(
                imageVector = Icons.Default.Language,
                contentDescription = "Sito ufficiale",
                tint = primaryColor,
                modifier = Modifier.size(20.dp),
              )
              Spacer(Modifier.width(10.dp))
              Text("Sito Ufficiale · The ROI Architect™", modifier = Modifier.weight(1f))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            }

            // LinkedIn Company Page Link with LinkedIn Logo
            OutlinedButton(
              onClick = { openExternalUrl(ROI_LINKEDIN_COMPANY) },
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("roi_linkedin_company_link"),
            ) {
              Image(
                painter = painterResource(id = R.drawable.ic_linkedin_logo),
                contentDescription = "Logo LinkedIn The ROI Architect",
                modifier = Modifier.size(20.dp),
              )
              Spacer(Modifier.width(10.dp))
              Text("LinkedIn · The ROI Architect™", modifier = Modifier.weight(1f))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            }

            // LinkedIn Founder Profile Link with LinkedIn Logo
            OutlinedButton(
              onClick = { openExternalUrl(ROI_LINKEDIN_FOUNDER) },
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("roi_linkedin_founder_link"),
            ) {
              Image(
                painter = painterResource(id = R.drawable.ic_linkedin_logo),
                contentDescription = "Logo LinkedIn Giovanni Burdi",
                modifier = Modifier.size(20.dp),
              )
              Spacer(Modifier.width(10.dp))
              Text("LinkedIn · Giovanni Burdi", modifier = Modifier.weight(1f))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            }

            Spacer(Modifier.height(8.dp))
          }
        }
      }
    }
  }
}
