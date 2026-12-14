package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LongevityGuideScreen(modifier: Modifier = Modifier) {
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
        // Hero Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.HealthAndSafety,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Why strength training helps",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Plain-language background on strength training in midlife. Educational only, not medical advice. Talk to your doctor before starting if you have a health condition.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Plain English Clinical Glossary Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text(
                text = "Words you'll see",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Glossary Cards
        GlossaryTermCard(
            term = "Axial Loading",
            category = "Spine Load",
            definition = "Heavy exercises like squats or deadlifts that press down along your spine and hips, signaling bones to become denser."
        )

        Spacer(modifier = Modifier.height(10.dp))

        GlossaryTermCard(
            term = "Load score",
            category = "Bone Stimulus",
            definition = "The app's estimate of how much load a session put through your hips and spine (weight × reps on squats, hinges and carries). It tracks your training, not your bone density."
        )

        Spacer(modifier = Modifier.height(10.dp))

        GlossaryTermCard(
            term = "T-Score",
            category = "Clinical Metric",
            definition = "Your bone density compared to a healthy 30-year-old adult (-1.0 or higher is normal)."
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Pillar 1: Bone Mineral Density
        GuidePillarCard(
            title = "1. Bones need real load",
            subtitle = "Why very light weights don't do much for bone",
            icon = Icons.Default.Shield,
            tag = "Bone Density",
            content = "Bone remodeling (osteoblast stimulation) requires a mechanical strain threshold above daily activities (~1.5–3x bodyweight load or dynamic impact). Multi-joint axial loading (Squats, RDLs, Overhead Press) compresses long bones and vertebrae, signaling calcium deposition and bone mineral density preservation."
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Pillar 2: Sarcopenia Prevention
        GuidePillarCard(
            title = "2. Keeping muscle as you age",
            subtitle = "Why lifting with some speed matters",
            icon = Icons.Default.FitnessCenter,
            tag = "Muscle Mass",
            content = "Age-related muscle loss (sarcopenia) accelerates in midlife, disproportionately targeting explosive Type II muscle fibers. Training compound movements at RPE 7-8 in 6-8 and 10-12 rep zones preserves motor units, insulin sensitivity, joint alignment, and metabolic capacity."
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Pillar 3: Fall Prevention & Single-Leg Stability
        GuidePillarCard(
            title = "3. Balance and fall prevention",
            subtitle = "Single-leg work, hips and feet",
            icon = Icons.Default.AccessibilityNew,
            tag = "Balance",
            content = "Unilateral strength (Step-ups, Split Squats, Single-leg RDLs) trains pelvic alignment and lateral hip stabilizers (Gluteus Medius). Building foot stiffness and ankle proprioception mitigates fall risk and maintains gait confidence for long-term independence."
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Pillar 4: Grip Strength & Longevity Biomarker
        GuidePillarCard(
            title = "4. Grip strength and carries",
            subtitle = "Grip strength is linked with healthy ageing in research",
            icon = Icons.Default.Speed,
            tag = "Grip & Core",
            content = "Grip strength serves as a primary clinical proxy for systemic muscle quality and neuromuscular integrity. Heavy carries (Farmer's Walks, Suitcase Holds) build dense forearm grip, scapular stability, and anti-lateral flexion core endurance."
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Pillar 5: RPE & Joint Safety Protocols
        GuidePillarCard(
            title = "5. How hard to push, and what to do if joints hurt",
            subtitle = "Train hard without flaring up sore joints",
            icon = Icons.Default.Psychology,
            tag = "Joint Safety",
            content = "RPE (Rate of Perceived Exertion) ensures you leave 2-3 reps in reserve while maintaining sufficient load stimulus. If joint strain occurs (pain >3/10), scale range of motion (e.g. Box Squats), shift to neutral grip, or swap to chest-supported variations during deload weeks."
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Sources: so claims can be checked. Educational summary, not medical advice.
        Text(
            text = "Sources",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
        )
        listOf(
            "Bone density: Watson SL et al. The LIFTMOR randomized controlled trial. J Bone Miner Res. 2018;33(2):211–220.",
            "Muscle loss: Cruz-Jentoft AJ et al. Sarcopenia: revised European consensus (EWGSOP2). Age Ageing. 2019;48(1):16–31.",
            "Falls: Sherrington C et al. Exercise for preventing falls in older people living in the community. Cochrane Database Syst Rev. 2019.",
            "Grip strength: Leong DP et al. Prognostic value of grip strength (PURE study). Lancet. 2015;386:266–273."
        ).forEach { ref ->
            Text(
                text = ref,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(150.dp))
        }
    }
}

@Composable
fun GlossaryTermCard(term: String, category: String, definition: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = term,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = definition,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun GuidePillarCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    content: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))
                GoalBadge(goal = tag)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Normal,
                lineHeight = 22.sp
            )
        }
    }
}
