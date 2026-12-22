package com.jenniffermartinsf.bryqo.feature.practice.challenge

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.jenniffermartinsf.bryqo.domain.challenge.CodeProblem
import com.jenniffermartinsf.bryqo.feature.practice.R

/** O que deu errado, na língua de quem está aprendendo. */
@Composable
internal fun CodeProblem.message(): String = when (this) {
    CodeProblem.EmptyProgram -> stringResource(R.string.feature_practice_problem_empty_program)
    CodeProblem.EmptyGap -> stringResource(R.string.feature_practice_problem_empty_gap)
    CodeProblem.EmptyBody -> stringResource(R.string.feature_practice_problem_empty_body)
    CodeProblem.UnexpectedIndent -> stringResource(R.string.feature_practice_problem_indent)
    CodeProblem.ElseWithoutIf -> stringResource(R.string.feature_practice_problem_else)
    CodeProblem.Unreadable -> stringResource(R.string.feature_practice_problem_unreadable)
    CodeProblem.NotFinished -> stringResource(R.string.feature_practice_problem_not_finished)
    CodeProblem.TooManyCalls -> stringResource(R.string.feature_practice_problem_too_many_calls)
    is CodeProblem.UnknownName -> stringResource(R.string.feature_practice_problem_unknown_name, name)
    is CodeProblem.OutOfRange -> when {
        size == 0 -> stringResource(
            if (isText) R.string.feature_practice_problem_empty_text else R.string.feature_practice_problem_empty_list,
        )
        position < 0 -> stringResource(R.string.feature_practice_problem_negative_position, position)
        isText -> pluralStringResource(R.plurals.feature_practice_problem_text_range, size, size, position + 1)
        else -> pluralStringResource(R.plurals.feature_practice_problem_list_range, size, size, position + 1)
    }
    is CodeProblem.MissingKey -> stringResource(R.string.feature_practice_problem_missing_key, key)
    CodeProblem.DivisionByZero -> stringResource(R.string.feature_practice_problem_zero)
    CodeProblem.TypeMismatch -> stringResource(R.string.feature_practice_problem_type)
    CodeProblem.TooBig -> stringResource(R.string.feature_practice_problem_too_big)
}
