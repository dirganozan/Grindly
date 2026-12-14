package com.yazilim.grindly.ui.onboarding

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.ui.graphics.vector.ImageVector
import com.yazilim.grindly.R
import com.yazilim.grindly.domain.model.Difficulty
import com.yazilim.grindly.domain.model.QuestType
import com.yazilim.grindly.domain.model.StatCategory

data class StarterQuestTemplate(
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
    val type: QuestType,
    val difficulty: Difficulty,
    val statCategory: StatCategory
)

enum class FocusGoalOption(
    val id: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val subtitleRes: Int,
    val icon: ImageVector,
    val primaryStats: List<StatCategory>,
    val starterQuests: List<StarterQuestTemplate>
) {
    STUDY_CODING(
        id = "study_coding",
        titleRes = R.string.goal_study_code_title,
        subtitleRes = R.string.goal_study_code_subtitle,
        icon = Icons.Rounded.Code,
        primaryStats = listOf(StatCategory.INT, StatCategory.FOC),
        starterQuests = listOf(
            StarterQuestTemplate(
                titleRes = R.string.starter_study_1_title,
                descriptionRes = R.string.starter_study_1_desc,
                type = QuestType.DAILY,
                difficulty = Difficulty.MEDIUM,
                statCategory = StatCategory.INT
            ),
            StarterQuestTemplate(
                titleRes = R.string.starter_study_2_title,
                descriptionRes = R.string.starter_study_2_desc,
                type = QuestType.DAILY,
                difficulty = Difficulty.EASY,
                statCategory = StatCategory.INT
            ),
            StarterQuestTemplate(
                titleRes = R.string.starter_study_3_title,
                descriptionRes = R.string.starter_study_3_desc,
                type = QuestType.ONE_TIME,
                difficulty = Difficulty.HARD,
                statCategory = StatCategory.FOC
            )
        )
    ),
    FITNESS_HEALTH(
        id = "fitness_health",
        titleRes = R.string.goal_fitness_title,
        subtitleRes = R.string.goal_fitness_subtitle,
        icon = Icons.Rounded.FitnessCenter,
        primaryStats = listOf(StatCategory.STR, StatCategory.DIS),
        starterQuests = listOf(
            StarterQuestTemplate(
                titleRes = R.string.starter_fitness_1_title,
                descriptionRes = R.string.starter_fitness_1_desc,
                type = QuestType.DAILY,
                difficulty = Difficulty.MEDIUM,
                statCategory = StatCategory.STR
            ),
            StarterQuestTemplate(
                titleRes = R.string.starter_fitness_2_title,
                descriptionRes = R.string.starter_fitness_2_desc,
                type = QuestType.DAILY,
                difficulty = Difficulty.EASY,
                statCategory = StatCategory.DIS
            ),
            StarterQuestTemplate(
                titleRes = R.string.starter_fitness_3_title,
                descriptionRes = R.string.starter_fitness_3_desc,
                type = QuestType.ONE_TIME,
                difficulty = Difficulty.HARD,
                statCategory = StatCategory.STR
            )
        )
    ),
    DISCIPLINE_ROUTINE(
        id = "discipline_routine",
        titleRes = R.string.goal_discipline_title,
        subtitleRes = R.string.goal_discipline_subtitle,
        icon = Icons.Rounded.SelfImprovement,
        primaryStats = listOf(StatCategory.DIS, StatCategory.FOC),
        starterQuests = listOf(
            StarterQuestTemplate(
                titleRes = R.string.starter_discipline_1_title,
                descriptionRes = R.string.starter_discipline_1_desc,
                type = QuestType.DAILY,
                difficulty = Difficulty.MEDIUM,
                statCategory = StatCategory.DIS
            ),
            StarterQuestTemplate(
                titleRes = R.string.starter_discipline_2_title,
                descriptionRes = R.string.starter_discipline_2_desc,
                type = QuestType.DAILY,
                difficulty = Difficulty.EASY,
                statCategory = StatCategory.DIS
            ),
            StarterQuestTemplate(
                titleRes = R.string.starter_discipline_3_title,
                descriptionRes = R.string.starter_discipline_3_desc,
                type = QuestType.ONE_TIME,
                difficulty = Difficulty.MEDIUM,
                statCategory = StatCategory.FOC
            )
        )
    )
}
