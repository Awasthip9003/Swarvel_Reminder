package com.example.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.GoldDarkTertiary
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.HeroEndDark
import com.example.ui.theme.HeroEndLight
import com.example.ui.theme.HeroMidDark
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartDark
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.PeachSpark
import com.example.ui.theme.RubyPrimary
import kotlinx.coroutines.launch

private const val DEV_EMAIL = "awasthip9003@gmail.com"
private const val DEV_GITHUB_HANDLE = "Awasthip9003"
private const val DEV_GITHUB_URL = "https://github.com/Awasthip9003"
private const val DEV_INSTAGRAM_HANDLE = "Awasthip1567"
private const val DEV_INSTAGRAM_URL = "https://www.instagram.com/Awasthip1567"

private val DevAvatarRingBrush =
  Brush.sweepGradient(
    colors =
      listOf(
        CoralAccentStart,
        GoldGlow,
        PeachSpark,
        RubyPrimary,
        AmberAccent,
        CoralAccentEnd,
        CoralAccentStart,
      )
  )
private val DevVerifiedBadgeBrush = Brush.linearGradient(listOf(AmberAccent, RubyPrimary))
private val DevSectionAccentBrush = Brush.verticalGradient(listOf(CoralAccentStart, RubyPrimary))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperContactScreen(
  language: AppLanguage,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val strings = AppStrings.forLanguage(language)
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

  var cardVisible by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { cardVisible = true }

  val heroBrush =
    remember(isDark) {
      Brush.linearGradient(
        colors =
          if (isDark) listOf(HeroStartDark, HeroMidDark, HeroEndDark)
          else listOf(HeroStartLight, HeroMidLight, HeroEndLight)
      )
    }

  fun copyAndNotify(value: String) {
    clipboardManager.setText(AnnotatedString(value))
    scope.launch { snackbarHostState.showSnackbar(strings.copiedLabel(value)) }
  }

  fun openExternalUri(uriString: String, fallbackCopyValue: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString))
    try {
      context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
      copyAndNotify(fallbackCopyValue)
    }
  }

  fun openEmailClient() {
    val mailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$DEV_EMAIL"))
    try {
      context.startActivity(mailIntent)
    } catch (_: ActivityNotFoundException) {
      copyAndNotify(DEV_EMAIL)
    }
  }

  val bgTopGlow =
    if (isDark) AmberAccent.copy(alpha = 0.14f) else RubyPrimary.copy(alpha = 0.08f)
  val bgBottomGlow =
    if (isDark) GoldDarkTertiary.copy(alpha = 0.10f) else PeachSpark.copy(alpha = 0.18f)

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .drawWithCache {
          val topGlowBrush =
            Brush.radialGradient(
              colors = listOf(bgTopGlow, Color.Transparent),
              center = Offset(size.width * 0.85f, size.height * 0.42f),
              radius = 220.dp.toPx(),
            )
          val bottomGlowBrush =
            Brush.radialGradient(
              colors = listOf(bgBottomGlow, Color.Transparent),
              center = Offset(size.width * 0.12f, size.height * 0.88f),
              radius = 200.dp.toPx(),
            )
          onDrawBehind {
            drawCircle(brush = topGlowBrush)
            drawCircle(brush = bottomGlowBrush)
          }
        }
  ) {
    // Top Aurora backdrop banner
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(236.dp)
          .background(
            brush = heroBrush,
            shape = RoundedCornerShape(bottomStart = 42.dp, bottomEnd = 42.dp),
          )
          .drawWithCache {
            val goldSpot =
              Brush.radialGradient(
                colors = listOf(GoldGlow.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(size.width * 0.88f, size.height * 0.20f),
                radius = 136.dp.toPx(),
              )
            val coralSpot =
              Brush.radialGradient(
                colors = listOf(CoralAccentStart.copy(alpha = 0.26f), Color.Transparent),
                center = Offset(size.width * 0.10f, size.height * 0.82f),
                radius = 118.dp.toPx(),
              )
            onDrawBehind {
              drawCircle(brush = goldSpot)
              drawCircle(brush = coralSpot)
            }
          }
    )

    Scaffold(
      containerColor = Color.Transparent,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        TopAppBar(
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = Color.Transparent,
              titleContentColor = Color.White,
              navigationIconContentColor = Color.White,
            ),
          navigationIcon = {
            IconButton(
              onClick = onBack,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("contact_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = strings.cancel,
                tint = Color.White,
              )
            }
          },
          title = {
            Text(
              text = strings.contactPageTitle,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          },
        )
      },
    ) { innerPadding ->
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(
          modifier =
            Modifier.fillMaxSize()
              .widthIn(max = 560.dp)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 18.dp, vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          AnimatedVisibility(
            visible = cardVisible,
            enter =
              fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                slideInVertically(
                  initialOffsetY = { it / 10 },
                  animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
                ),
          ) {
            ElevatedCard(
              shape = RoundedCornerShape(30.dp),
              colors =
                CardDefaults.elevatedCardColors(
                  containerColor = MaterialTheme.colorScheme.surface,
                ),
              elevation = CardDefaults.elevatedCardElevation(defaultElevation = 10.dp),
              modifier = Modifier.fillMaxWidth().testTag("developer_profile_card"),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                // Layered Aurora Studio Cover + Overlapping Framed Portrait Photo
                Box(
                  modifier = Modifier.fillMaxWidth(),
                  contentAlignment = Alignment.TopCenter,
                ) {
                  Box(
                    modifier =
                      Modifier.fillMaxWidth()
                        .height(106.dp)
                        .background(heroBrush)
                        .drawWithCache {
                          val leftSpot =
                            Brush.radialGradient(
                              colors = listOf(GoldGlow.copy(alpha = 0.30f), Color.Transparent),
                              center = Offset(size.width * 0.16f, size.height * 0.25f),
                              radius = 92.dp.toPx(),
                            )
                          val rightSpot =
                            Brush.radialGradient(
                              colors = listOf(PeachSpark.copy(alpha = 0.26f), Color.Transparent),
                              center = Offset(size.width * 0.86f, size.height * 0.35f),
                              radius = 96.dp.toPx(),
                            )
                          onDrawBehind {
                            drawCircle(brush = leftSpot)
                            drawCircle(brush = rightSpot)
                          }
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                  ) {
                    Surface(
                      shape = RoundedCornerShape(999.dp),
                      color = Color.White.copy(alpha = 0.18f),
                      border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                      modifier = Modifier.align(Alignment.TopStart),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.AutoAwesome,
                          contentDescription = null,
                          tint = GoldGlow,
                          modifier = Modifier.size(14.dp),
                        )
                        Text(
                          text = strings.appTitle,
                          style = MaterialTheme.typography.labelSmall,
                          fontWeight = FontWeight.Bold,
                          color = Color.White,
                        )
                      }
                    }

                    Surface(
                      shape = RoundedCornerShape(999.dp),
                      color = Color.Black.copy(alpha = 0.22f),
                      border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                      modifier = Modifier.align(Alignment.TopEnd),
                    ) {
                      Text(
                        text = strings.developerRoleLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                      )
                    }
                  }

                  // Overlapping Multi-Ring Portrait Frame
                  Box(
                    modifier = Modifier.padding(top = 42.dp).size(122.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Box(
                      modifier =
                        Modifier.fillMaxSize()
                          .shadow(elevation = 14.dp, shape = CircleShape)
                          .clip(CircleShape)
                          .background(DevAvatarRingBrush)
                          .padding(3.5.dp)
                          .clip(CircleShape)
                          .background(MaterialTheme.colorScheme.surface)
                          .padding(3.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      Image(
                        painter = painterResource(id = R.drawable.img_developer_pradip),
                        contentDescription = strings.developerName,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier =
                          Modifier.fillMaxSize()
                            .clip(CircleShape)
                            .testTag("developer_avatar_image"),
                      )
                    }

                    // Verified creator badge anchored on bottom-right
                    Surface(
                      shape = CircleShape,
                      color = MaterialTheme.colorScheme.surface,
                      shadowElevation = 4.dp,
                      modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp).size(30.dp),
                    ) {
                      Box(
                        modifier =
                          Modifier.fillMaxSize()
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(DevVerifiedBadgeBrush),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.Verified,
                          contentDescription = strings.developerRoleLabel,
                          tint = Color.White,
                          modifier = Modifier.size(16.dp),
                        )
                      }
                    }
                  }
                }

                // Editorial Name, Role & Bio Body
                Column(
                  modifier =
                    Modifier.fillMaxWidth()
                      .padding(start = 22.dp, end = 22.dp, top = 12.dp, bottom = 20.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Text(
                    text = strings.developerName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("developer_name_text"),
                  )

                  Surface(
                    shape = RoundedCornerShape(999.dp),
                    color =
                      if (isDark) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                      else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                    border =
                      BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                      ),
                  ) {
                    Text(
                      text = "${strings.appTitle} • ${strings.appSubtitle}",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      textAlign = TextAlign.Center,
                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                  }

                  Text(
                    text = strings.contactFooterDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                  )

                  HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                  )

                  // Quick-Connect Tinted Pills inside the Developer Card
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    QuickActionPill(
                      label = strings.emailLabel,
                      icon = Icons.Rounded.Email,
                      accentColor = CoralAccentStart,
                      modifier = Modifier.weight(1f),
                      onClick = ::openEmailClient,
                    )
                    QuickActionPill(
                      label = strings.githubLabel,
                      icon = Icons.Rounded.Code,
                      accentColor = RubyPrimary,
                      modifier = Modifier.weight(1f),
                      onClick = { openExternalUri(DEV_GITHUB_URL, DEV_GITHUB_HANDLE) },
                    )
                    QuickActionPill(
                      label = strings.instagramLabel,
                      icon = Icons.Rounded.PhotoCamera,
                      accentColor = Color(0xFFE11D48),
                      modifier = Modifier.weight(1f),
                      onClick = { openExternalUri(DEV_INSTAGRAM_URL, DEV_INSTAGRAM_HANDLE) },
                    )
                  }
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier =
                Modifier.width(4.dp)
                  .height(18.dp)
                  .clip(RoundedCornerShape(999.dp))
                  .background(DevSectionAccentBrush)
            )
            Text(
              text = strings.contactSectionTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }

          ContactChannelCard(
            label = strings.emailLabel,
            value = DEV_EMAIL,
            icon = Icons.Rounded.Email,
            accentColor = CoralAccentStart,
            badgeColors = listOf(CoralAccentStart, CoralAccentEnd),
            isDark = isDark,
            cardTag = "contact_email_card",
            copyTag = "copy_email_button",
            copyContentDesc = strings.copyBtn,
            onOpen = ::openEmailClient,
            onCopy = { copyAndNotify(DEV_EMAIL) },
          )

          ContactChannelCard(
            label = strings.githubLabel,
            value = DEV_GITHUB_HANDLE,
            icon = Icons.Rounded.Code,
            accentColor = RubyPrimary,
            badgeColors = listOf(HeroStartLight, RubyPrimary),
            isDark = isDark,
            cardTag = "contact_github_card",
            copyTag = "copy_github_button",
            copyContentDesc = strings.copyBtn,
            onOpen = { openExternalUri(DEV_GITHUB_URL, DEV_GITHUB_HANDLE) },
            onCopy = { copyAndNotify(DEV_GITHUB_HANDLE) },
          )

          ContactChannelCard(
            label = strings.instagramLabel,
            value = DEV_INSTAGRAM_HANDLE,
            icon = Icons.Rounded.PhotoCamera,
            accentColor = Color(0xFFE11D48),
            badgeColors = listOf(Color(0xFFF59E0B), Color(0xFFEA580C), Color(0xFFE11D48)),
            isDark = isDark,
            cardTag = "contact_instagram_card",
            copyTag = "copy_instagram_button",
            copyContentDesc = strings.copyBtn,
            onOpen = { openExternalUri(DEV_INSTAGRAM_URL, DEV_INSTAGRAM_HANDLE) },
            onCopy = { copyAndNotify(DEV_INSTAGRAM_HANDLE) },
          )

          Spacer(Modifier.height(18.dp))
        }
      }
    }
  }
}

@Composable
private fun QuickActionPill(
  label: String,
  icon: ImageVector,
  accentColor: Color,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = accentColor.copy(alpha = 0.11f),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .minimumInteractiveComponentSize(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = accentColor,
        modifier = Modifier.size(16.dp),
      )
      Spacer(Modifier.width(5.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = accentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ContactChannelCard(
  label: String,
  value: String,
  icon: ImageVector,
  accentColor: Color,
  badgeColors: List<Color>,
  isDark: Boolean,
  cardTag: String,
  copyTag: String,
  copyContentDesc: String,
  onOpen: () -> Unit,
  onCopy: () -> Unit,
) {
  val cardContainer =
    if (isDark) MaterialTheme.colorScheme.surfaceContainerHigh
    else MaterialTheme.colorScheme.surface
  val rowBgBrush =
    remember(isDark, accentColor) {
      Brush.horizontalGradient(
        colors =
          listOf(
            accentColor.copy(alpha = if (isDark) 0.10f else 0.06f),
            Color.Transparent,
          )
      )
    }
  val verticalBadgeBrush = remember(badgeColors) { Brush.verticalGradient(badgeColors) }
  val iconBadgeBrush = remember(badgeColors) { Brush.linearGradient(badgeColors) }

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = cardContainer,
    border = BorderStroke(1.2.dp, accentColor.copy(alpha = if (isDark) 0.36f else 0.24f)),
    shadowElevation = 4.dp,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .clickable(onClick = onOpen)
        .minimumInteractiveComponentSize()
        .testTag(cardTag),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .background(rowBgBrush)
          .padding(PaddingValues(start = 12.dp, end = 14.dp, top = 14.dp, bottom = 14.dp)),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.width(4.dp)
            .height(34.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(verticalBadgeBrush)
      )

      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(iconBadgeBrush),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = Color.White,
          modifier = Modifier.size(22.dp),
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = accentColor,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = value,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Surface(
        shape = CircleShape,
        color = accentColor.copy(alpha = 0.12f),
      ) {
        IconButton(
          onClick = onCopy,
          modifier = Modifier.minimumInteractiveComponentSize().testTag(copyTag),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = copyContentDesc,
            tint = accentColor,
            modifier = Modifier.size(19.dp),
          )
        }
      }

      Icon(
        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}
