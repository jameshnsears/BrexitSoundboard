package com.github.jameshnsears.brexitsoundboard.ui.person

import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.github.jameshnsears.brexitsoundboard.ui.home.PersonType
import na.brexitsoundboard.R

@Immutable
data class SoundButtonUiState(
    @param:StringRes val labelResId: Int,
    @param:RawRes val soundResId: Int,
    val testTag: String,
    val durationMillis: Long? = null,
)

/**
 * Button-to-sound mappings for each person screen, in the exact visual order
 * previously used by the `activity_<person>.xml` layouts. The [testTag] is the
 * sound resource name, e.g. `boris_sound_350_million_pounds_a_week`.
 */
@Immutable
object PersonCatalog {
    val soundsByPerson: Map<PersonType, List<SoundButtonUiState>> =
        mapOf(
            PersonType.BORIS to
                listOf(
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_350MillionPoundsAWeek,
                        soundResId = R.raw.boris_sound_350_million_pounds_a_week,
                        testTag = "boris_sound_350_million_pounds_a_week",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_HiggledyPiggledyNations,
                        soundResId = R.raw.boris_sound_higgeldy_piggeldy_nations,
                        testTag = "boris_sound_higgeldy_piggeldy_nations",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_WeExportTvAerials,
                        soundResId = R.raw.boris_sound_we_export_tv_aerials,
                        testTag = "boris_sound_we_export_tv_aerials",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_LittleBenefitFromEU,
                        soundResId = R.raw.boris_sound_little_benefit_from_single_market_and_customs_union,
                        testTag = "boris_sound_little_benefit_from_single_market_and_customs_union",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_AllYourOptionsAreGood,
                        soundResId = R.raw.boris_sound_all_your_options_are_good,
                        testTag = "boris_sound_all_your_options_are_good",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_CostOfGettingOutVirtuallyNil,
                        soundResId = R.raw.boris_sound_cost_of_getting_out_virtually_nil,
                        testTag = "boris_sound_cost_of_getting_out_virtually_nil",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_WeightLiftedFromBritishBusiness,
                        soundResId = R.raw.boris_sound_weight_lifted_from_british_business,
                        testTag = "boris_sound_weight_lifted_from_british_business",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_BrexitHasNotDamagedCountry,
                        soundResId = R.raw.boris_sound_brexit_has_not_damaged_our_country,
                        testTag = "boris_sound_brexit_has_not_damaged_our_country",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_WinWinForAllOfUs,
                        soundResId = R.raw.boris_sound_win_win_for_all_off_us,
                        testTag = "boris_sound_win_win_for_all_off_us",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_UkShapingTheModernWorld,
                        soundResId = R.raw.boris_sound_uk_shaping_the_modern_world,
                        testTag = "boris_sound_uk_shaping_the_modern_world",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_TigerInTheTank,
                        soundResId = R.raw.boris_sound_tiger_in_the_tank,
                        testTag = "boris_sound_tiger_in_the_tank",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_AsLongAsItTakes,
                        soundResId = R.raw.boris_sound_keep_going_for_as_long_as_it_takes,
                        testTag = "boris_sound_keep_going_for_as_long_as_it_takes",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_DoNotUnderestimate,
                        soundResId = R.raw.boris_sound_do_not_underestimate,
                        testTag = "boris_sound_do_not_underestimate",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_VindicatedByHistory,
                        soundResId = R.raw.boris_sound_vindicated_by_history,
                        testTag = "boris_sound_vindicated_by_history",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_DeadInADitch,
                        soundResId = R.raw.boris_sound_dead_in_a_ditch,
                        testTag = "boris_sound_dead_in_a_ditch",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_FriendsAreABitNegative,
                        soundResId = R.raw.boris_sound_friends_are_a_bit_negative,
                        testTag = "boris_sound_friends_are_a_bit_negative",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_LetsGetBrexitDone,
                        soundResId = R.raw.boris_sound_lets_get_brexit_done,
                        testTag = "boris_sound_lets_get_brexit_done",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_NoNIChecks,
                        soundResId = R.raw.boris_sound_no_ni_checks,
                        testTag = "boris_sound_no_ni_checks",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_ProsperMightily,
                        soundResId = R.raw.boris_sound_prosper_mightily,
                        testTag = "boris_sound_prosper_mightily",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_PutItInTheMicrowave,
                        soundResId = R.raw.boris_sound_put_it_in_the_microwave,
                        testTag = "boris_sound_put_it_in_the_microwave",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_WeHaveADeal,
                        soundResId = R.raw.boris_sound_we_have_a_deal,
                        testTag = "boris_sound_we_have_a_deal",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_StunningSuccess,
                        soundResId = R.raw.boris_sound_a_stunning_success,
                        testTag = "boris_sound_a_stunning_success",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_ACakistTreaty,
                        soundResId = R.raw.boris_sound_a_cakist_treaty,
                        testTag = "boris_sound_a_cakist_treaty",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_FantasticDealForAll,
                        soundResId = R.raw.boris_sound_a_fantastic_deal_for_all_of_uk,
                        testTag = "boris_sound_a_fantastic_deal_for_all_of_uk",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_FullControlOfWaters,
                        soundResId = R.raw.boris_sound_full_control_of_our_waters,
                        testTag = "boris_sound_full_control_of_our_waters",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_MoreBusinessWithEU,
                        soundResId = R.raw.boris_sound_more_business_with_eu,
                        testTag = "boris_sound_more_business_with_eu",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_NoNonTariffBarriers,
                        soundResId = R.raw.boris_sound_no_non_tariff_barriers,
                        testTag = "boris_sound_no_non_tariff_barriers",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_no_impediment_to_our_exports,
                        soundResId = R.raw.boris_sound_no_impediment_to_our_exports,
                        testTag = "boris_sound_no_impediment_to_our_exports",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_SandpaperingTheBarnacles,
                        soundResId = R.raw.boris_sound_sandpapering_the_barnicles,
                        testTag = "boris_sound_sandpapering_the_barnicles",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_FacingARealProblem,
                        soundResId = R.raw.boris_sound_ni_facing_a_real_problem,
                        testTag = "boris_sound_ni_facing_a_real_problem",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_IgnoreMerchantsOfGloom,
                        soundResId = R.raw.boris_sound_pessamists_and_merchants_of_gloom,
                        testTag = "boris_sound_pessamists_and_merchants_of_gloom",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_boris_brexit_and_ukraine_similar,
                        soundResId = R.raw.boris_sound_brexit_and_ukraine_similar,
                        testTag = "boris_sound_brexit_and_ukraine_similar",
                    ),
                ),
            PersonType.LIAM to
                listOf(
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_CitizensFirstNotPolitics,
                        soundResId = R.raw.liam_sound_citizens_first_not_politics,
                        testTag = "liam_sound_citizens_first_not_politics",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_EasiestInHumanHistory,
                        soundResId = R.raw.liam_sound_easiest_in_human_history,
                        testTag = "liam_sound_easiest_in_human_history",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_TooLazyAndTooFat,
                        soundResId = R.raw.liam_sound_too_lazy_and_too_fat,
                        testTag = "liam_sound_too_lazy_and_too_fat",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_ThisIsNotJustAboutEurope,
                        soundResId = R.raw.liam_sound_this_is_not_just_about_europe,
                        testTag = "liam_sound_this_is_not_just_about_europe",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_OldMenOfBrussels,
                        soundResId = R.raw.liam_sound_old_men_of_brussels,
                        testTag = "liam_sound_old_men_of_brussels",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_ShockTherapyRequiredForEU,
                        soundResId = R.raw.liam_sound_shock_therapy_required_for_eu,
                        testTag = "liam_sound_shock_therapy_required_for_eu",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_SelfDefeatingPessimists,
                        soundResId = R.raw.liam_sound_self_defeating_pessimist,
                        testTag = "liam_sound_self_defeating_pessimist",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_ChickenObsessedMedia,
                        soundResId = R.raw.liam_sound_chicken_obsessed_media,
                        testTag = "liam_sound_chicken_obsessed_media",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_HaveToMaintainAccessToEU,
                        soundResId = R.raw.liam_sound_we_have_to_maintain_access_to_eu,
                        testTag = "liam_sound_we_have_to_maintain_access_to_eu",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_NotHavingADealWouldBeBad,
                        soundResId = R.raw.liam_sound_not_having_a_deal_would_be_bad,
                        testTag = "liam_sound_not_having_a_deal_would_be_bad",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_FullConfidenceInPM,
                        soundResId = R.raw.liam_sound_full_confidence_in_pm,
                        testTag = "liam_sound_full_confidence_in_pm",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_Sellout,
                        soundResId = R.raw.liam_sound_rule_takers_sellout,
                        testTag = "liam_sound_rule_takers_sellout",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_StealingBrexit,
                        soundResId = R.raw.liam_sound_stealing_brexit,
                        testTag = "liam_sound_stealing_brexit",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_WeCantBeBlackmailed,
                        soundResId = R.raw.liam_sound_we_cant_be_blackmailed,
                        testTag = "liam_sound_we_cant_be_blackmailed",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_liam_ThinkOfTheConsequences,
                        soundResId = R.raw.liam_sound_think_of_the_political_consequences,
                        testTag = "liam_sound_think_of_the_political_consequences",
                    ),
                ),
            PersonType.DAVID to
                listOf(
                    SoundButtonUiState(
                        labelResId = R.string.button_david_no_downside_to_brexit,
                        soundResId = R.raw.david_sounds_no_downside_to_brexit,
                        testTag = "david_sounds_no_downside_to_brexit",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_ConfidentOfAGoodOutcome,
                        soundResId = R.raw.david_sound_confident_of_a_good_outcome,
                        testTag = "david_sound_confident_of_a_good_outcome",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_TheRiskIsWorthIt,
                        soundResId = R.raw.david_sound_the_risk_is_worth_it,
                        testTag = "david_sound_the_risk_is_worth_it",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_IRuleNothingInNothingOut,
                        soundResId = R.raw.david_sound_i_rule_nothing_in_nothing_out,
                        testTag = "david_sound_i_rule_nothing_in_nothing_out",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_DifficultToReadWhatWeIntend,
                        soundResId = R.raw.david_sound_difficult_to_read_what_we_intend,
                        testTag = "david_sound_difficult_to_read_what_we_intend",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_ItsGoingIncrediblyWell,
                        soundResId = R.raw.david_sound_its_going_incredibly_well,
                        testTag = "david_sound_its_going_incredibly_well",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_ItsGettingABitTense,
                        soundResId = R.raw.david_sound_its_getting_a_bit_tense,
                        testTag = "david_sound_its_getting_a_bit_tense",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_VeryGoodLawyers,
                        soundResId = R.raw.david_sound_very_good_lawyers,
                        testTag = "david_sound_very_good_lawyers",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_NobodyPretendedThisWillBeSimpleOrEasy,
                        soundResId = R.raw.david_sound_nobody_pretended_this_will_be_simple_or_easy,
                        testTag = "david_sound_nobody_pretended_this_will_be_simple_or_easy",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_SectorialAnalysis,
                        soundResId = R.raw.david_sound_sectorial_analysis,
                        testTag = "david_sound_sectorial_analysis",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_OnlyLastTwoMonthsMatter,
                        soundResId = R.raw.david_sound_only_last_two_months_matter,
                        testTag = "david_sound_only_last_two_months_matter",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_FollowUs,
                        soundResId = R.raw.david_sound_follow_us,
                        testTag = "david_sound_follow_us",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_DamageWorseForEurope,
                        soundResId = R.raw.david_sound_damage_worse_for_europe,
                        testTag = "david_sound_damage_worse_for_europe",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_AgreementWillFavourTheEU,
                        soundResId = R.raw.david_sound_agreement_will_favour_the_eu,
                        testTag = "david_sound_agreement_will_favour_the_eu",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_TrumpMoment,
                        soundResId = R.raw.david_sound_trump_moment,
                        testTag = "david_sound_trump_moment",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_DoNotBlameMe,
                        soundResId = R.raw.david_sound_not_about_blame,
                        testTag = "david_sound_not_about_blame",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_david_WeCanLookAfterOurselves,
                        soundResId = R.raw.david_sound_we_can_look_after_ourselves,
                        testTag = "david_sound_we_can_look_after_ourselves",
                    ),
                ),
            PersonType.JACOB to
                listOf(
                    SoundButtonUiState(
                        labelResId = R.string.button_jacob_brexit_cheap_food,
                        soundResId = R.raw.mogg_sound_cheaper_food,
                        testTag = "mogg_sound_cheaper_food",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_jacob_PerilsOfForecasting,
                        soundResId = R.raw.mogg_sound_perils_of_forcasting,
                        testTag = "mogg_sound_perils_of_forcasting",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_jacob_FiftyYearTimescale,
                        soundResId = R.raw.mogg_sound_fifty_year_timescale,
                        testTag = "mogg_sound_fifty_year_timescale",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_jacob_HappyBritishFish,
                        soundResId = R.raw.mogg_sound_happy_fish,
                        testTag = "mogg_sound_happy_fish",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_jacob_brexit_daily_prayer,
                        soundResId = R.raw.mogg_sound_daily_prayer_for_brexit,
                        testTag = "mogg_sound_daily_prayer_for_brexit",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_jacob_minister_for_brexit_opportunities,
                        soundResId = R.raw.mogg_sound_minister_for_brexit_opportunities,
                        testTag = "mogg_sound_minister_for_brexit_opportunities",
                    ),
                ),
            PersonType.THERESA to
                listOf(
                    SoundButtonUiState(
                        labelResId = R.string.button_theresa_WeShouldStayInsideEU,
                        soundResId = R.raw.theresa_sound_we_should_stay_inside_eu,
                        testTag = "theresa_sound_we_should_stay_inside_eu",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_theresa_CitizenOfNowhere,
                        soundResId = R.raw.theresa_sound_citizen_of_nowhere,
                        testTag = "theresa_sound_citizen_of_nowhere",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_theresa_APlanForBritain,
                        soundResId = R.raw.theresa_sound_a_plan_for_britain,
                        testTag = "theresa_sound_a_plan_for_britain",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_theresa_BrexitMeansBrexit,
                        soundResId = R.raw.theresa_sound_brexit_means_brexit,
                        testTag = "theresa_sound_brexit_means_brexit",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_theresa_RedWhiteAndBlueBrexit,
                        soundResId = R.raw.theresa_sound_red_white_and_blue_brexit,
                        testTag = "theresa_sound_red_white_and_blue_brexit",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_theresa_CertaintyAndClarity,
                        soundResId = R.raw.theresa_sound_certainty_and_clarity,
                        testTag = "theresa_sound_certainty_and_clarity",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_theresa_NoDealBetterThanABadDeal,
                        soundResId = R.raw.theresa_sound_no_deal_better_than_a_bad_deal,
                        testTag = "theresa_sound_no_deal_better_than_a_bad_deal",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_theresa_NoNeedForAnElection,
                        soundResId = R.raw.theresa_sound_no_need_for_an_election,
                        testTag = "theresa_sound_no_need_for_an_election",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_theresa_StrongAndStableLeadership,
                        soundResId = R.raw.theresa_sound_strong_and_stable_leadership,
                        testTag = "theresa_sound_strong_and_stable_leadership",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_theresa_NIisPartOfTheUK,
                        soundResId = R.raw.theresa_sound_ni_is_part_of_the_uk,
                        testTag = "theresa_sound_ni_is_part_of_the_uk",
                    ),
                    SoundButtonUiState(
                        labelResId = R.string.button_theresa_IWillNeverAgreeTo,
                        soundResId = R.raw.theresa_sound_something_i_will_never_agree_to,
                        testTag = "theresa_sound_something_i_will_never_agree_to",
                    ),
                ),
        )

    val allSoundIds: Set<String> =
        soundsByPerson.values.flatten().mapTo(mutableSetOf()) { it.testTag }

    fun soundsFor(type: PersonType): List<SoundButtonUiState> = soundsByPerson.getValue(type)
}
